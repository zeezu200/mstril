package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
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

@Composable
fun SettingsScreen(
    settingsMap: Map<String, String>,
    onSaveSetting: (key: String, value: String) -> Unit,
    onLockAppNow: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    BackHandler { onBack() }

    val isDarkMode = settingsMap["dark_mode"] == "true"
    val isPinEnabled = settingsMap["pin_enabled"] == "true"
    val noFridayReminders = settingsMap["no_friday_reminders"] == "true"

    var pinCodeInput by remember { mutableStateOf(settingsMap["pin_code"] ?: "") }
    var goldPriceInput by remember { mutableStateOf(settingsMap["default_gold_price"] ?: "85") }
    var exchangeRateInput by remember { mutableStateOf(settingsMap["default_exchange_rate"] ?: "1500") }

    // Keep text fields synchronized with settingsMap (e.g., after backup restore)
    LaunchedEffect(settingsMap["pin_code"], settingsMap["default_gold_price"], settingsMap["default_exchange_rate"]) {
        pinCodeInput = settingsMap["pin_code"] ?: ""
        goldPriceInput = settingsMap["default_gold_price"] ?: "85"
        exchangeRateInput = settingsMap["default_exchange_rate"] ?: "1500"
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "الإعدادات العامة",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Appearance Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "الوضع الليلي (الداكن)",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "تغيير مظهر التطبيق إلى الألوان الداكنة",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = { checked ->
                            onSaveSetting("dark_mode", if (checked) "true" else "false")
                        },
                        modifier = Modifier.testTag("dark_mode_switch")
                    )
                }
            }

            // Security / PIN Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "قفل التطبيق برمز PIN",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "طلب رمز مكوّن من 4 أرقام عند فتح التطبيق",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isPinEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    val cleanPin = pinCodeInput.filter { it.isDigit() }.take(4)
                                    val pinToUse = if (cleanPin.length == 4) cleanPin else "1234"
                                    pinCodeInput = pinToUse
                                    onSaveSetting("pin_code", pinToUse)
                                    onSaveSetting("pin_enabled", "true")
                                    if (cleanPin.length != 4) {
                                        Toast.makeText(
                                            context,
                                            "تم تفعيل القفل برمز افتراضي (1234)، يمكنك تغييره أدناه",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                } else {
                                    onSaveSetting("pin_enabled", "false")
                                }
                            },
                            modifier = Modifier.testTag("pin_lock_switch")
                        )
                    }

                    OutlinedTextField(
                        value = pinCodeInput,
                        onValueChange = { raw ->
                            val filtered = raw.filter { it.isDigit() }.take(4)
                            pinCodeInput = filtered
                            if (filtered.length == 4) {
                                onSaveSetting("pin_code", filtered)
                            }
                        },
                        label = { Text("رمز القفل (4 أرقام)") },
                        supportingText = {
                            Text(
                                if (pinCodeInput.length == 4) "الرمز جاهز ومحفوظ"
                                else "أدخل 4 أرقام لحفظ الرمز"
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pin_code_setting_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (isPinEnabled) {
                        OutlinedButton(
                            onClick = onLockAppNow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("lock_now_btn"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("قفل التطبيق الآن")
                        }
                    }
                }
            }

            // Financial Defaults Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "القيم المالية الافتراضية",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = exchangeRateInput,
                        onValueChange = { raw ->
                            exchangeRateInput = raw
                            val v = raw.trim().toDoubleOrNull()
                            if (v != null && v > 0) {
                                onSaveSetting("default_exchange_rate", raw.trim())
                            }
                        },
                        label = { Text("سعر صرف الدولار الافتراضي (د.ع)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("default_exchange_rate_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = goldPriceInput,
                        onValueChange = { raw ->
                            goldPriceInput = raw
                            val v = raw.trim().toDoubleOrNull()
                            if (v != null && v > 0) {
                                onSaveSetting("default_gold_price", raw.trim())
                            }
                        },
                        label = { Text("سعر غرام الذهب الافتراضي (دولار)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("default_gold_price_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // Cultural & Reminders Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "احترام يوم الجمعة",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "تأجيل التنبيهات وتنبيه المرسل عند حلول يوم الجمعة",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = noFridayReminders,
                        onCheckedChange = { checked ->
                            onSaveSetting("no_friday_reminders", if (checked) "true" else "false")
                        },
                        modifier = Modifier.testTag("friday_switch")
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
