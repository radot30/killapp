package com.killone.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SlateBg = Color(0xFF0B1120)
val SlateSurface = Color(0xFF131C31)
val SlateSurfaceVariant = Color(0xFF1E293B)
val SlateBorder = Color(0xFF334155)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val CrimsonPrimary = Color(0xFFEF4444)
val CrimsonDark = Color(0xFF991B1B)
val EmeraldAccent = Color(0xFF10B981)
val AmberWarning = Color(0xFFF59E0B)

private val KillOneDarkColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF450A0A),
    onPrimaryContainer = Color(0xFFFECACA),
    secondary = EmeraldAccent,
    onSecondary = Color(0xFF022C22),
    background = SlateBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = SlateBorder
)

@Composable
fun KillOneTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KillOneDarkColorScheme,
        content = content
    )
}
