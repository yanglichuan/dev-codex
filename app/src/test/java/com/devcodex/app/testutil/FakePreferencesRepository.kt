package com.devcodex.app.testutil

import com.devcodex.app.domain.model.AppPreferences
import com.devcodex.app.domain.model.CodeFontScale
import com.devcodex.app.domain.model.ThemeMode
import com.devcodex.app.domain.repository.PreferencesRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * In-memory [PreferencesRepository] test double with configurable write-failure injection.
 */
class FakePreferencesRepository(
    initialPreferences: AppPreferences = AppPreferences()
) : PreferencesRepository {

    private val backingFlow = MutableStateFlow(initialPreferences)
    var shouldThrowOnWrite: Boolean = false

    override val preferencesFlow: Flow<AppPreferences> = backingFlow

    override suspend fun updateThemeMode(themeMode: ThemeMode) {
        if (shouldThrowOnWrite) {
            throw IOException("Simulated write failure for themeMode")
        }
        backingFlow.update { current -> current.copy(themeMode = themeMode) }
    }

    override suspend fun updateHapticsEnabled(isEnabled: Boolean) {
        if (shouldThrowOnWrite) {
            throw IOException("Simulated write failure for haptics")
        }
        backingFlow.update { current -> current.copy(isHapticsEnabled = isEnabled) }
    }

    override suspend fun updateCodeFontScale(scale: CodeFontScale) {
        if (shouldThrowOnWrite) {
            throw IOException("Simulated write failure for codeFontScale")
        }
        backingFlow.update { current -> current.copy(codeFontScale = scale) }
    }
}
