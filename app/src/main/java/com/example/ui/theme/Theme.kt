package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

object NexusColors {
    val ObsidianBg = Color(0xFF04060A)
    val DeepSurface = Color(0xFF070B11)
    val GraphiteSurface = Color(0xFF0A0F18)
    val ElevatedGraphite = Color(0xFF111826)
    val BorderSubtle = Color(0x2494A3B8)
    val BorderStrong = Color(0x3D94A3B8)
    val CyanPrimary = Color(0xFF06B6D4)
    val CyanBright = Color(0xFF22D3EE)
    val CyanMuted = Color(0xFF0E7490)
    val SpectralBlue = Color(0xFF3B82F6)
    val EmeraldOk = Color(0xFF10B981)
    val AmberWarn = Color(0xFFF59E0B)
    val RoseError = Color(0xFFEF4444)
    val TextPrimary = Color(0xFFE6EDF3)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
}

val DisplayFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val BodyFontFamily = FontFamily(
    Font(R.font.dm_sans, FontWeight.Normal),
    Font(R.font.dm_sans, FontWeight.Medium),
    Font(R.font.dm_sans, FontWeight.Bold)
)

val MonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold)
)

private val NexusDarkScheme = darkColorScheme(
    primary = NexusColors.CyanPrimary,
    onPrimary = Color(0xFF001F26),
    primaryContainer = Color(0xFF083344),
    onPrimaryContainer = NexusColors.CyanBright,
    secondary = NexusColors.SpectralBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF172554),
    onSecondaryContainer = Color(0xFF93C5FD),
    tertiary = NexusColors.EmeraldOk,
    onTertiary = Color(0xFF022C22),
    background = NexusColors.ObsidianBg,
    onBackground = NexusColors.TextPrimary,
    surface = NexusColors.GraphiteSurface,
    onSurface = NexusColors.TextPrimary,
    surfaceVariant = NexusColors.ElevatedGraphite,
    onSurfaceVariant = NexusColors.TextSecondary,
    outline = NexusColors.BorderStrong,
    outlineVariant = NexusColors.BorderSubtle,
    error = NexusColors.RoseError,
    onError = Color.White
)

val NexusTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    titleSmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = MonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontFamily = MonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp
    )
)

@Composable
fun NexusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NexusDarkScheme,
        typography = NexusTypography,
        content = content
    )
}
