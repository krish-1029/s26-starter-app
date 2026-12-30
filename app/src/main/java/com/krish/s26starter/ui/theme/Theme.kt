package com.krish.s26starter.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

val LocalIsLaylaDark = staticCompositionLocalOf { false }

private val LaylaLightColorScheme = lightColorScheme(
    primary = Color(0xFF566E61),
    onPrimary = Color(0xFFF6F3EE),
    primaryContainer = Color(0xFFD8E3DC),
    onPrimaryContainer = Color(0xFF203128),
    secondary = Color(0xFFA67862),
    onSecondary = Color(0xFFF8F5F0),
    secondaryContainer = Color(0xFFEEDCD2),
    onSecondaryContainer = Color(0xFF3D271D),
    tertiary = Color(0xFF776F8E),
    onTertiary = Color(0xFFF7F5F9),
    tertiaryContainer = Color(0xFFE5E1EE),
    onTertiaryContainer = Color(0xFF2C263B),
    background = Color(0xFFF4F1EA),
    onBackground = Color(0xFF2D2A26),
    surface = Color(0xFFF4F1EA),
    onSurface = Color(0xFF2D2A26),
    surfaceVariant = Color(0xFFE8E2D7),
    onSurfaceVariant = Color(0xFF6B655D),
    surfaceContainerLowest = Color(0xFFFAF7F2),
    surfaceContainerLow = Color(0xFFEFECE4),
    surfaceContainer = Color(0xFFE9E3D9),
    surfaceContainerHigh = Color(0xFFE2DBCF),
    surfaceContainerHighest = Color(0xFFDAD2C4),
    outline = Color(0xFF9A9287),
    outlineVariant = Color(0xFFDAD3C7),
    error = Color(0xFFB55D53),
    onError = Color(0xFFFBF7F6),
)

private val LaylaDarkColorScheme = darkColorScheme(
    primary = Color(0xFF95B1A1),
    onPrimary = Color(0xFF1A2820),
    primaryContainer = Color(0xFF2E4036),
    onPrimaryContainer = Color(0xFFD6E4DB),
    secondary = Color(0xFFD2A088),
    onSecondary = Color(0xFF2E1E16),
    secondaryContainer = Color(0xFF47332A),
    onSecondaryContainer = Color(0xFFF0DED5),
    tertiary = Color(0xFFB3ABC9),
    onTertiary = Color(0xFF252033),
    tertiaryContainer = Color(0xFF3B354A),
    onTertiaryContainer = Color(0xFFE7E2F2),
    background = Color(0xFF1F1E1C),
    onBackground = Color(0xFFE6E0D6),
    surface = Color(0xFF1F1E1C),
    onSurface = Color(0xFFE6E0D6),
    surfaceVariant = Color(0xFF2F2D29),
    onSurfaceVariant = Color(0xFFA69E93),
    surfaceContainerLowest = Color(0xFF1A1917),
    surfaceContainerLow = Color(0xFF252320),
    surfaceContainer = Color(0xFF2C2A26),
    surfaceContainerHigh = Color(0xFF34312C),
    surfaceContainerHighest = Color(0xFF3D3934),
    outline = Color(0xFF756E65),
    outlineVariant = Color(0xFF3C3833),
    error = Color(0xFFD9877E),
    onError = Color(0xFF331815),
)

private val LaylaTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 21.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 23.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    ),
)

data class LaylaPaperTint(
    val id: String,
    val label: String,
    val lightColor: Color,
    val darkColor: Color,
)

val LaylaPaperTints = listOf(
    LaylaPaperTint("default", "Linen", Color(0xFFFAF7F2), Color(0xFF282623)),
    LaylaPaperTint("sand", "Sand", Color(0xFFF3EBDD), Color(0xFF312C24)),
    LaylaPaperTint("sage", "Sage", Color(0xFFE8EFE9), Color(0xFF242E28)),
    LaylaPaperTint("mist", "Mist", Color(0xFFE7EEF2), Color(0xFF232B30)),
    LaylaPaperTint("clay", "Blush", Color(0xFFF4E8E3), Color(0xFF332724)),
    LaylaPaperTint("lavender", "Iris", Color(0xFFECE9F3), Color(0xFF2B2833)),
)

fun resolvePaperTint(id: String, isDark: Boolean): Color {
    val tint = LaylaPaperTints.find { it.id == id } ?: LaylaPaperTints.first()
    return if (isDark) tint.darkColor else tint.lightColor
}

data class LaylaInkSwatch(
    val id: String,
    val label: String,
    val lightColor: Color,
    val darkColor: Color,
)

val LaylaInkSwatches = listOf(
    LaylaInkSwatch("default", "Ink", Color(0xFF2D2A26), Color(0xFFE6E0D6)),
    LaylaInkSwatch("sage", "Sage", Color(0xFF476957), Color(0xFF93B8A3)),
    LaylaInkSwatch("clay", "Clay", Color(0xFFA85E46), Color(0xFFE09A82)),
    LaylaInkSwatch("ocean", "Ocean", Color(0xFF3F6885), Color(0xFF8BB7D6)),
    LaylaInkSwatch("amber", "Amber", Color(0xFF9E7432), Color(0xFFE0BA77)),
    LaylaInkSwatch("plum", "Plum", Color(0xFF725482), Color(0xFFC2A3D4)),
    LaylaInkSwatch("rose", "Rose", Color(0xFFA65369), Color(0xFFE094A8)),
    LaylaInkSwatch("stone", "Stone", Color(0xFF756E65), Color(0xFFA69E93)),
)

fun resolveInkColor(id: String, isDark: Boolean): Color {
    val swatch = LaylaInkSwatches.find { it.id == id } ?: LaylaInkSwatches.first()
    return if (isDark) swatch.darkColor else swatch.lightColor
}

val LaylaFolderColors = listOf(
    "sage" to Color(0xFF6B8A79),
    "clay" to Color(0xFFB88068),
    "ocean" to Color(0xFF638AA6),
    "amber" to Color(0xFFC29A57),
    "plum" to Color(0xFF8D749E),
    "rose" to Color(0xFFB87285),
)

fun resolveFolderDotColor(colorId: String): Color {
    return LaylaFolderColors.find { it.first == colorId }?.second ?: Color(0xFF6B8A79)
}

@Composable
fun LaylaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    val colorScheme = if (isDark) LaylaDarkColorScheme else LaylaLightColorScheme

    CompositionLocalProvider(LocalIsLaylaDark provides isDark) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LaylaTypography,
            content = content,
        )
    }
}
