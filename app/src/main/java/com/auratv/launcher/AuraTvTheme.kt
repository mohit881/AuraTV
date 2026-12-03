package com.auratv.launcher

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

enum class AuraTheme(
    val id: String,
    val label: String,
    val bgTop: Color,
    val bgBottom: Color,
    val cardBg: Color,
    val cardFocusedBg: Color,
    val accent: Color
) {
    OLED_BLACK(
        id = "oled",
        label = "OLED Pure Black",
        bgTop = Color(0xFF000000),
        bgBottom = Color(0xFF000000),
        cardBg = Color(0xFF0F1115),
        cardFocusedBg = Color(0xFF1A1E26),
        accent = Color(0xFFFFFFFF)
    ),
    MIDNIGHT(
        id = "midnight",
        label = "Midnight Ambient",
        bgTop = Color(0xFF0B1120),
        bgBottom = Color(0xFF05070E),
        cardBg = Color(0xFF111827),
        cardFocusedBg = Color(0xFF1E293B),
        accent = Color(0xFF38BDF8)
    ),
    WARM_SLATE(
        id = "slate",
        label = "Warm Slate",
        bgTop = Color(0xFF1C1917),
        bgBottom = Color(0xFF0C0A09),
        cardBg = Color(0xFF231F1D),
        cardFocusedBg = Color(0xFF2E2926),
        accent = Color(0xFFF59E0B)
    ),
    DEEP_FOREST(
        id = "forest",
        label = "Deep Forest",
        bgTop = Color(0xFF071A14),
        bgBottom = Color(0xFF030B08),
        cardBg = Color(0xFF0E241D),
        cardFocusedBg = Color(0xFF15362B),
        accent = Color(0xFF34D399)
    );

    fun backgroundBrush(): Brush = Brush.verticalGradient(listOf(bgTop, bgBottom))

    companion object {
        fun fromId(id: String?): AuraTheme = entries.firstOrNull { it.id == id } ?: OLED_BLACK
    }
}

enum class CardStyle(val id: String, val label: String) {
    WIDE_16_9("wide", "Wide Cards (16:9)"),
    COMPACT_SQUARE("square", "Compact Squares"),
    PURE_TEXT("text", "Pure Text");

    companion object {
        fun fromId(id: String?): CardStyle = entries.firstOrNull { it.id == id } ?: WIDE_16_9
    }
}
