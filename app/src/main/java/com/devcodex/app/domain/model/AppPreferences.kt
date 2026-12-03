package com.devcodex.app.domain.model

/**
 * Immutable user preferences controlling appearance, code typography, and interaction feedback.
 */
data class AppPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val isHapticsEnabled: Boolean = true,
    val codeFontScale: CodeFontScale = CodeFontScale.STANDARD
)
