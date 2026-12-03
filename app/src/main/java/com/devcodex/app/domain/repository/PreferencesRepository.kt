package com.devcodex.app.domain.repository

import com.devcodex.app.domain.model.AppPreferences
import com.devcodex.app.domain.model.CodeFontScale
import com.devcodex.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/**
 * Contract for observing and persisting user-level application preferences.
 */
interface PreferencesRepository {
    val preferencesFlow: Flow<AppPreferences>

    /** Persists the selected [themeMode]. */
    suspend fun updateThemeMode(themeMode: ThemeMode)

    /** Persists whether tactile haptic feedback is active. */
    suspend fun updateHapticsEnabled(isEnabled: Boolean)

    /** Persists the preferred [CodeFontScale] for syntax-highlighted blocks. */
    suspend fun updateCodeFontScale(scale: CodeFontScale)
}
