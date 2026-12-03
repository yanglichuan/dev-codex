package com.devcodex.app.ui.screens.settings

import com.devcodex.app.domain.model.CodeFontScale
import com.devcodex.app.domain.model.ThemeMode

/**
 * Immutable UI state rendered by [SettingsScreen].
 */
data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val isHapticsEnabled: Boolean = true,
    val codeFontScale: CodeFontScale = CodeFontScale.STANDARD,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)
