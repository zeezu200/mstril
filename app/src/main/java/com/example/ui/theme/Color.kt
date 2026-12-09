package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// --- Light Mode Ledger Craft Palette ---
val HighDensityBg = Color(0xFFF6F8FB)           // Alabaster Ledger canvas
val HighDensitySurface = Color(0xFFFFFFFF)      // Crisp ledger paper
val HighDensitySurfaceVariant = Color(0xFFEEF2F7)
val HighDensityContainer = Color(0xFFE2E8F0)
val HighDensityOutline = Color(0xFFCBD5E1)

// Brand Colors — Cobalt Sapphire
val HighDensityPrimary = Color(0xFF1565C0)
val HighDensityOnPrimaryContainer = Color(0xFF0A2E5C)

// --- Domain Accent Colors ---
val DiwaniTeal = Color(0xFF0F9D58) // Emerald for "credit / إعطاء الدين" (لنا)
val DiwaniGold = Color(0xFFD97706) // Amber Gold for Zakat & Collateral
val DiwaniRed = Color(0xFFE11D48)  // Coral-Crimson for "debit / تسديد / حذف" (علينا)

// --- Theme-Aware Semantic Aliases ---
val DarkBg: Color
    @Composable get() = MaterialTheme.colorScheme.background

val DarkSurface: Color
    @Composable get() = MaterialTheme.colorScheme.surface

val DarkSurfaceVariant: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceVariant

val DarkOutline: Color
    @Composable get() = MaterialTheme.colorScheme.outline

val DiwaniBlue: Color
    @Composable get() = MaterialTheme.colorScheme.primary

val TextPrimary: Color
    @Composable get() = MaterialTheme.colorScheme.onSurface

val TextSecondary: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

val TextMuted: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
