package com.you1mak.ds4light.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.you1mak.ds4light.data.ThemeMode

// Palette inspired directly by assets/icon.png (neon cyan -> blue -> violet -> magenta on AMOLED black)
val NeonCyan = Color(0xFF33E6FF)
val ElectricBlue = Color(0xFF4D8DFF)
val ElectricViolet = Color(0xFF8C5CFF)
val NeonMagenta = Color(0xFFFF3DA5)
val StatusGreen = Color(0xFF00E676)
val StatusAmber = Color(0xFFFFB300)
val StatusRed = Color(0xFFFF4D67)

private val AmoledNeonColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color(0xFF002026),
    primaryContainer = Color(0xFF0D2E3A),
    onPrimaryContainer = Color(0xFFB7F6FF),

    secondary = ElectricViolet,
    onSecondary = Color(0xFF190040),
    secondaryContainer = Color(0xFF26194D),
    onSecondaryContainer = Color(0xFFE3D8FF),

    tertiary = NeonMagenta,
    onTertiary = Color(0xFF38001E),
    tertiaryContainer = Color(0xFF471230),
    onTertiaryContainer = Color(0xFFFFD6EA),

    background = Color(0xFF000000),
    onBackground = Color(0xFFF0F3FF),

    surface = Color(0xFF07080D),
    onSurface = Color(0xFFF0F3FF),
    surfaceVariant = Color(0xFF151824),
    onSurfaceVariant = Color(0xFFA2ABC2),

    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0C0E15),
    surfaceContainer = Color(0xFF121520),
    surfaceContainerHigh = Color(0xFF191D2B),
    surfaceContainerHighest = Color(0xFF23283A),

    outline = Color(0xFF2F364C),
    outlineVariant = Color(0xFF1D2232),
    error = StatusRed,
    onError = Color(0xFF35000D)
)

private val ExpressiveLightColorScheme = lightColorScheme(
    primary = Color(0xFF4A3AFF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE3E0FF),
    onPrimaryContainer = Color(0xFF110068),

    secondary = Color(0xFF007E9B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD0F3FF),
    onSecondaryContainer = Color(0xFF002630),

    tertiary = Color(0xFFC21872),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD8EA),
    onTertiaryContainer = Color(0xFF3B001E),

    background = Color(0xFFF4F6FB),
    onBackground = Color(0xFF11131A),

    surface = Color(0xFFF4F6FB),
    onSurface = Color(0xFF11131A),
    surfaceVariant = Color(0xFFE4E7F2),
    onSurfaceVariant = Color(0xFF4E556B),

    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8F9FD),
    surfaceContainer = Color(0xFFEEF1F8),
    surfaceContainerHigh = Color(0xFFE6E9F3),
    surfaceContainerHighest = Color(0xFFDDE1EE),

    outline = Color(0xFFBFC5D8),
    outlineVariant = Color(0xFFDCE0EC)
)

val Ds4Typography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp
    )
)

@Composable
fun Ds4LightTheme(
    themeMode: ThemeMode = ThemeMode.AMOLED_NEON,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val useDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val colorScheme = when (themeMode) {
        ThemeMode.AMOLED_NEON -> AmoledNeonColorScheme
        ThemeMode.DYNAMIC -> if (useDynamic) {
            if (systemDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (systemDark) AmoledNeonColorScheme else ExpressiveLightColorScheme
        }
        ThemeMode.SYSTEM -> if (systemDark) AmoledNeonColorScheme else ExpressiveLightColorScheme
        ThemeMode.LIGHT -> ExpressiveLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Ds4Typography,
        content = content
    )
}
