package com.example.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit
import kotlin.math.max

data class InvoiceData(
    val customerName: String? = null,
    val paidAmount: Double? = null,
    val balanceDue: Double? = null,
    val totalAmountDue: Double? = null,
    val dateStr: String? = null,
    val monthStr: String? = null,
    val receiptNo: String? = null,
    val note: String? = null,
    val rawResponse: String? = null
)

object InvoiceScannerHelper {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun scanInvoiceImage(context: Context, imageUri: Uri): Result<InvoiceData> = withContext(Dispatchers.IO) {
        try {
            val base64Image = getBase64FromUri(context, imageUri)
                ?: return@withContext Result.failure(Exception("تعذر قراءة ملف الصورة المختارة."))

            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
                return@withContext Result.failure(
                    Exception("مفتاح API الخاص بـ Gemini غير مهيأ. يرجى إضافة GEMINI_API_KEY في لوحة الأسرار (Secrets) أو إدخال البيانات يدوياً أدناه.")
                )
            }

            val promptText = """
                أنت خبير في قراءة وتحليل الفواتير وإيصالات القبض والسندات المالية العربية والإنجليزية.
                يرجى استخراج البيانات المالية التالية من الصورة المرفقة بكل دقة.
                أرجع الإجابة فقط ككائن JSON صالح ومستقل بدون أي نص خارجي.

                صيغة الـ JSON المطلوبة:
                {
                  "customerName": "اسم العميل أو المستلم منه أو السادة",
                  "paidAmount": 50000.0,
                  "balanceDue": 12000.0,
                  "totalAmountDue": 62000.0,
                  "dateStr": "29/07/2026",
                  "monthStr": "تموز / 07 / 2026",
                  "receiptNo": "12907",
                  "note": "أي ملاحظات أو بيان مكتوب في الفاتورة"
                }

                قواعد الاستخراج:
                - paidAmount: المبلغ المدفوع فعلياً (المدفوع / Amount Paid).
                - balanceDue: المبلغ المتبقي المستحق أو الحساب الحالي (Balance Due / الحساب الحالي).
                - totalAmountDue: الحساب السابق أو الإجمالي الكلي (Total Amount Due / الحساب السابق).
                - customerName: اسم الشخص أو الشركة.
                - monthStr: حدد اسم أو رقم الشهر بدقة من التاريخ الموجود بالفاتورة.
                - إذا لم تجد قيمة لأحد الحقول ضع القيمة null.
            """.trimIndent()

            val requestJson = JSONObject().apply {
                val contents = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val parts = JSONArray().apply {
                            put(JSONObject().apply { put("text", promptText) })
                            put(JSONObject().apply {
                                put("inlineData", JSONObject().apply {
                                    put("mimeType", "image/jpeg")
                                    put("data", base64Image)
                                })
                            })
                        }
                        put("parts", parts)
                    }
                    put(contentObj)
                }
                put("contents", contents)
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.1)
                    put("responseMimeType", "application/json")
                })
            }

            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = requestJson.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(url)
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                val responseBodyStr = response.body?.string()

                if (!response.isSuccessful || responseBodyStr.isNullOrEmpty()) {
                    return@withContext Result.failure(Exception("خطأ في الاتصال بخدمة الذكاء الاصطناعي (${response.code})"))
                }

                val responseJson = JSONObject(responseBodyStr)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates == null || candidates.length() == 0) {
                    return@withContext Result.failure(Exception("لم يتم إرجاع أي نتائج من تحليل الفاتورة."))
                }

                val textResult = candidates.getJSONObject(0)
                    .optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text") ?: ""

                val cleanedJson = textResult
                    .replace("```json", "")
                    .replace("```", "")
                    .trim()

                val extractedObj = JSONObject(cleanedJson)
                val parsedData = InvoiceData(
                    customerName = extractedObj.optString("customerName").takeIf { it.isNotBlank() && it != "null" },
                    paidAmount = extractedObj.optDouble("paidAmount").takeIf { !it.isNaN() && it >= 0 },
                    balanceDue = extractedObj.optDouble("balanceDue").takeIf { !it.isNaN() && it >= 0 },
                    totalAmountDue = extractedObj.optDouble("totalAmountDue").takeIf { !it.isNaN() && it > 0 },
                    dateStr = extractedObj.optString("dateStr").takeIf { it.isNotBlank() && it != "null" },
                    monthStr = extractedObj.optString("monthStr").takeIf { it.isNotBlank() && it != "null" },
                    receiptNo = extractedObj.optString("receiptNo").takeIf { it.isNotBlank() && it != "null" },
                    note = extractedObj.optString("note").takeIf { it.isNotBlank() && it != "null" },
                    rawResponse = textResult
                )

                Result.success(parsedData)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun getBase64FromUri(context: Context, uri: Uri): String? {
        return try {
            val originalBitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return null

            val maxDimension = 1200
            val width = originalBitmap.width
            val height = originalBitmap.height
            val resizedBitmap = if (width > maxDimension || height > maxDimension) {
                val scale = maxDimension.toFloat() / max(width, height)
                Bitmap.createScaledBitmap(originalBitmap, (width * scale).toInt(), (height * scale).toInt(), true)
            } else {
                originalBitmap
            }

            ByteArrayOutputStream().use { outputStream ->
                resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
                if (resizedBitmap !== originalBitmap) originalBitmap.recycle()
                Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
            }
        } catch (e: Exception) {
            null
        }
    }
}
