package com.lifeos.ui.theme

import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Modern LifeOS Color Palette — M3 Expressive 2026
// Light: Teal/Emerald primary (#14A89A), cool neutral surfaces
// Dark: True black base (#000000), elevated surfaces with teal accents

// Light color scheme - Modern teal/emerald primary with refined neutrals
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF14A89A),           // Teal 600 - vibrant, accessible primary
    onPrimary = Color(0xFFFFFFFF),         // White
    primaryContainer = Color(0xFFCDEBF2),  // Teal 100 - light container
    onPrimaryContainer = Color(0xFF002128), // Teal 900 - dark on container
    secondary = Color(0xFF4A656E),         // Muted blue-gray secondary
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD6E4EB),
    onSecondaryContainer = Color(0xFF061F24),
    tertiary = Color(0xFF6C5CE7),          // Violet tertiary for accents
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEDE8FF),
    onTertiaryContainer = Color(0xFF221A4C),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFAFDFC),        // Off-white with teal tint
    onBackground = Color(0xFF191C1D),
    surface = Color(0xFFFAFDFC),
    onSurface = Color(0xFF191C1D),
    surfaceVariant = Color(0xFFDBE5E8),    // Elevated surface
    onSurfaceVariant = Color(0xFF42494A),
    outline = Color(0xFF737A7B),
    outlineVariant = Color(0xFFC2C9CA),
    surfaceContainerLow = Color(0xFFF2F8F9),
    surfaceContainer = Color(0xFFEBF3F4),
    surfaceContainerHigh = Color(0xFFE0E8EA),
    surfaceContainerHighest = Color(0xFFD5DDDF),
    inverseSurface = Color(0xFF2E3132),
    inverseOnSurface = Color(0xFFF0F4F4),
    inversePrimary = Color(0xFF81D8CE)
)

// Dark color scheme - True black base with elevated teal surfaces
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF81D8CE),           // Teal 300 - vibrant on dark
    onPrimary = Color(0xFF002128),
    primaryContainer = Color(0xFF004C53),  // Teal 800 - deep container
    onPrimaryContainer = Color(0xFFCDEBF2),
    secondary = Color(0xFFB0C5CC),
    onSecondary = Color(0xFF061F24),
    secondaryContainer = Color(0xFF334D53),
    onSecondaryContainer = Color(0xFFD6E4EB),
    tertiary = Color(0xFFD0BCFF),          // Violet 300
    onTertiary = Color(0xFF221A4C),
    tertiaryContainer = Color(0xFF4F418E),
    onTertiaryContainer = Color(0xFFEDE8FF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF000000),        // True black for OLED
    onBackground = Color(0xFFEFF2F2),
    surface = Color(0xFF000000),           // True black surface
    onSurface = Color(0xFFEFF2F2),
    surfaceVariant = Color(0xFF42494A),
    onSurfaceVariant = Color(0xFFC2C9CA),
    surfaceContainerLow = Color(0xFF0F1415),   // Near-black elevation 1
    surfaceContainer = Color(0xFF191E1F),      // Elevation 2
    surfaceContainerHigh = Color(0xFF23292A),  // Elevation 3
    surfaceContainerHighest = Color(0xFF2E3536), // Elevation 4
    outline = Color(0xFF8C9394),
    outlineVariant = Color(0xFF42494A),
    inverseSurface = Color(0xFFEFF2F2),
    inverseOnSurface = Color(0xFF2E3132),
    inversePrimary = Color(0xFF14A89A)
)

// Custom typography
val LifeOSTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = -0.25.sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)

// Custom shapes
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LifeOSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    // Use dynamic color schemes on Android S+ when enabled, otherwise fall back to custom schemes
    val colorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (darkTheme) DarkColorScheme else LightColorScheme
    }

    SideEffect {
        (context as? Activity)?.let { activity ->
            val window = activity.window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, activity.window.decorView).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, activity.window.decorView).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LifeOSTypography,
        shapes = Shapes,
        content = content
    )
}
