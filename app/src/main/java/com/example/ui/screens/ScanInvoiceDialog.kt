package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Party
import com.example.ui.theme.DiwaniGold
import com.example.ui.theme.DiwaniRed
import com.example.ui.theme.DiwaniTeal
import com.example.utils.InvoiceData
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ScanInvoiceDialog(
    parties: List<Party>,
    isScanning: Boolean,
    scannedData: InvoiceData?,
    scanError: String?,
    defaultExchangeRate: Double,
    onDismiss: () -> Unit,
    onScanImage: (Uri) -> Unit,
    onSaveToExistingParty: (
        partyId: Int,
        partyName: String,
        amount: Double,
        currency: String,
        note: String,
        dateMillis: Long?
    ) -> Unit,
    onSaveAsNewParty: (
        name: String,
        amount: Double,
        currency: String,
        note: String,
        dateMillis: Long?
    ) -> Unit
) {
    val context = LocalContext.current

    var customerName by remember { mutableStateOf("") }
    var paidAmountText by remember { mutableStateOf("") }
    var balanceDueText by remember { mutableStateOf("") }
    var totalAmountText by remember { mutableStateOf("") }
    var dateStr by remember { mutableStateOf("") }
    var monthStr by remember { mutableStateOf("") }
    var noteStr by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf("IQD") }

    LaunchedEffect(scannedData) {
        if (scannedData != null) {
            customerName = scannedData.customerName ?: ""
            paidAmountText = scannedData.paidAmount?.let { formatNum(it) } ?: ""
            balanceDueText = scannedData.balanceDue?.let { formatNum(it) } ?: ""
            totalAmountText = scannedData.totalAmountDue?.let { formatNum(it) } ?: ""
            dateStr = scannedData.dateStr ?: ""
            monthStr = scannedData.monthStr ?: ""
            val autoNote = buildString {
                if (!scannedData.note.isNullOrBlank()) append(scannedData.note)
                if (!scannedData.receiptNo.isNullOrBlank()) {
                    if (isNotEmpty()) append(" | ")
                    append("وصل رقم: ${scannedData.receiptNo}")
                }
            }
            noteStr = autoNote
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onScanImage(uri)
        }
    }

    val paidVal = paidAmountText.trim().toDoubleOrNull() ?: 0.0
    val balanceVal = balanceDueText.trim().toDoubleOrNull() ?: 0.0
    val totalVal = totalAmountText.trim().toDoubleOrNull() ?: 0.0

    val computedRemainingDebt = when {
        balanceVal > 0 -> balanceVal
        totalVal > 0 && paidVal == 0.0 -> totalVal
        totalVal > paidVal -> (totalVal - paidVal).coerceAtLeast(0.0)
        else -> 0.0
    }
    val isFullyPaidReceipt = balanceDueText.isNotBlank() && balanceVal == 0.0 && paidVal > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "مسح فاتورة / إيصال",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isScanning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("pick_invoice_image_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isScanning) "جاري تحليل الصورة..." else "اختيار صورة الفاتورة")
                }

                if (isScanning) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                if (!scanError.isNullOrBlank()) {
                    Surface(
                        color = DiwaniRed.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = scanError,
                            fontSize = 12.sp,
                            color = DiwaniRed,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (isFullyPaidReceipt) {
                    Surface(
                        color = DiwaniGold.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "تشير بيانات الفاتورة إلى أنها مدفوعة بالكامل (المتبقي 0). إذا أردت تسجيل مبلغ كدين، أدخله في حقل (المتبقي المستحق).",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text("اسم العميل / الجهة *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("invoice_customer_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = currency == "USD",
                        onClick = { currency = "USD" },
                        label = { Text("دولار ($)") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = currency == "IQD",
                        onClick = { currency = "IQD" },
                        label = { Text("دينار (د.ع)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = paidAmountText,
                        onValueChange = { paidAmountText = it },
                        label = { Text("المدفوع") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("invoice_paid_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = balanceDueText,
                        onValueChange = { balanceDueText = it },
                        label = { Text("المتبقي المستحق *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("invoice_balance_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                OutlinedTextField(
                    value = totalAmountText,
                    onValueChange = { totalAmountText = it },
                    label = { Text("الإجمالي الكلي") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("invoice_total_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dateStr,
                        onValueChange = { dateStr = it },
                        label = { Text("التاريخ") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("invoice_date_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = monthStr,
                        onValueChange = { monthStr = it },
                        label = { Text("الشهر") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("invoice_month_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                OutlinedTextField(
                    value = noteStr,
                    onValueChange = { noteStr = it },
                    label = { Text("ملاحظات / البيان") },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("invoice_note_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Text(
                    text = "صافي الدين الذي سيتم تسجيله: ${formatNum(computedRemainingDebt)} $currency",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (computedRemainingDebt > 0) DiwaniTeal else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = customerName.trim()
                    if (cleanName.isEmpty()) {
                        Toast.makeText(context, "يرجى إدخال اسم العميل", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (computedRemainingDebt <= 0.0) {
                        Toast.makeText(
                            context,
                            "يرجى إدخال مبلغ متبقي مستحق أكبر من صفر لحفظه كدين",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@Button
                    }

                    val parsedDate = parseInvoiceDate(dateStr)
                    val fullNote = buildString {
                        if (noteStr.isNotBlank()) append(noteStr.trim())
                        if (monthStr.isNotBlank()) {
                            if (isNotEmpty()) append(" • ")
                            append("الشهر: ${monthStr.trim()}")
                        }
                        if (paidVal > 0) {
                            if (isNotEmpty()) append(" • ")
                            append("المدفوع مسبقاً: ${formatNum(paidVal)}")
                        }
                    }

                    val matched = parties.find { it.name.trim().equals(cleanName, ignoreCase = true) }
                    if (matched != null) {
                        onSaveToExistingParty(
                            matched.id,
                            matched.name,
                            computedRemainingDebt,
                            currency,
                            fullNote,
                            parsedDate
                        )
                    } else {
                        onSaveAsNewParty(
                            cleanName,
                            computedRemainingDebt,
                            currency,
                            fullNote,
                            parsedDate
                        )
                    }
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_scanned_invoice_btn")
            ) {
                Text("حفظ كدين")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("إلغاء")
            }
        }
    )
}

private fun formatNum(value: Double): String {
    return if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
}

private fun parseInvoiceDate(raw: String): Long? {
    val clean = raw.trim()
    if (clean.isEmpty()) return null
    val patterns = listOf("dd/MM/yyyy", "yyyy-MM-dd", "yyyy/MM/dd", "dd-MM-yyyy")
    for (p in patterns) {
        try {
            val parsed = SimpleDateFormat(p, Locale.US).parse(clean)
            if (parsed != null) return parsed.time
        } catch (_: Exception) {
        }
    }
    return null
}
