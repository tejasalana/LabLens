package com.codesudoku.lablens.ui.util

import androidx.compose.ui.graphics.Color
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val AVATAR_COLORS = listOf(
    "#6650A4", "#E53935", "#1E88E5", "#43A047",
    "#FB8C00", "#00ACC1", "#8E24AA", "#F4511E"
)

fun String.toComposeColor(): Color {
    return try {
        val hex = this.trimStart('#')
        val argb = hex.toLong(16)
        when (hex.length) {
            6 -> Color(0xFF000000 or argb)
            8 -> Color(argb)
            else -> Color(0xFF6650A4)
        }
    } catch (e: Exception) {
        Color(0xFF6650A4)
    }
}

fun Long.toDisplayDate(): String =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(this))

fun Long.toShortDate(): String =
    SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date(this))

