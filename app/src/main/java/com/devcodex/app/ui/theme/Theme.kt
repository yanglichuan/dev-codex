package com.devcodex.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.devcodex.app.domain.model.CodeFontScale
import com.devcodex.app.domain.model.ThemeMode

val LocalAppColors = staticCompositionLocalOf { AppPalette.Dark }
val LocalCodeFontScale = staticCompositionLocalOf { CodeFontScale.STANDARD }

private val LightMaterialScheme = lightColorScheme(
    primary = AppPalette.Light.accent,
    onPrimary = AppPalette.Light.cardSurface,
    secondary = AppPalette.Light.violetAccent,
    background = AppPalette.Light.canvasBackground,
    onBackground = AppPalette.Light.inkPrimary,
    surface = AppPalette.Light.cardSurface,
    onSurface = AppPalette.Light.inkPrimary,
    surfaceVariant = AppPalette.Light.elevatedSurface,
    onSurfaceVariant = AppPalette.Light.inkSecondary,
    outline = AppPalette.Light.cardBorder,
    error = AppPalette.Light.danger
)

private val DarkMaterialScheme = darkColorScheme(
    primary = AppPalette.Dark.accent,
    onPrimary = AppPalette.Dark.canvasBackground,
    secondary = AppPalette.Dark.violetAccent,
    background = AppPalette.Dark.canvasBackground,
    onBackground = AppPalette.Dark.inkPrimary,
    surface = AppPalette.Dark.cardSurface,
    onSurface = AppPalette.Dark.inkPrimary,
    surfaceVariant = AppPalette.Dark.elevatedSurface,
    onSurfaceVariant = AppPalette.Dark.inkSecondary,
    outline = AppPalette.Dark.cardBorder,
    error = AppPalette.Dark.danger
)

/**
 * Resolves whether dark mode should be active for a given [ThemeMode].
 */
@Composable
fun rememberIsDarkTheme(themeMode: ThemeMode): Boolean {
    return when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
}

/**
 * Root Compose theme providing Material 3 colors, typography, [LocalAppColors], and [LocalCodeFontScale].
 */
@Composable
fun AppTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    codeFontScale: CodeFontScale = CodeFontScale.STANDARD,
    content: @Composable () -> Unit
) {
    val isDarkTheme = rememberIsDarkTheme(themeMode)
    val extendedColors = if (isDarkTheme) AppPalette.Dark else AppPalette.Light
    val materialScheme = if (isDarkTheme) DarkMaterialScheme else LightMaterialScheme

    CompositionLocalProvider(
        LocalAppColors provides extendedColors,
        LocalCodeFontScale provides codeFontScale
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = AppTypography,
            content = content
        )
    }
}
