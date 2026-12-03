package com.devcodex.app.ui.screens.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcodex.app.domain.model.CodeFontScale
import com.devcodex.app.domain.model.ThemeMode
import com.devcodex.app.domain.repository.PreferencesRepository
import com.devcodex.app.domain.repository.UserProgressRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val STATE_SUBSCRIPTION_TIMEOUT_MS = 5_000L
private const val LOG_TAG = "SettingsViewModel"

/**
 * Coordinates preference mutations, code font scaling, and progress reset on [SettingsScreen].
 */
class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val userProgressRepository: UserProgressRepository? = null
) : ViewModel() {

    private val errorMessageState = MutableStateFlow<String?>(null)
    private val statusMessageState = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesRepository.preferencesFlow,
        statusMessageState,
        errorMessageState
    ) { preferences, statusMessage, errorMessage ->
        SettingsUiState(
            themeMode = preferences.themeMode,
            isHapticsEnabled = preferences.isHapticsEnabled,
            codeFontScale = preferences.codeFontScale,
            statusMessage = statusMessage,
            errorMessage = errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_SUBSCRIPTION_TIMEOUT_MS),
        initialValue = SettingsUiState()
    )

    /** Persists a newly chosen [ThemeMode]. */
    fun onThemeModeSelected(themeMode: ThemeMode) {
        launchMutation("保存主题设置失败，请重试") {
            preferencesRepository.updateThemeMode(themeMode)
        }
    }

    /** Persists tactile feedback toggle state. */
    fun onHapticsToggled(isEnabled: Boolean) {
        launchMutation("保存触感设置失败，请重试") {
            preferencesRepository.updateHapticsEnabled(isEnabled)
        }
    }

    /** Persists the selected [CodeFontScale] for syntax code blocks. */
    fun onCodeFontScaleSelected(scale: CodeFontScale) {
        launchMutation("保存代码字号失败，请重试") {
            preferencesRepository.updateCodeFontScale(scale)
        }
    }

    /** Clears all stored XP, mastered topics, bookmarks, and personal snippets. */
    fun onResetProgress() {
        val progressRepo = userProgressRepository ?: return
        viewModelScope.launch {
            try {
                progressRepo.resetProgress()
                errorMessageState.value = null
                statusMessageState.value = "学习进度与收藏已重置"
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Unable to reset user progress", exception)
                errorMessageState.value = "重置进度失败，请重试"
            }
        }
    }

    /** Dismisses the currently visible error message. */
    fun onDismissError() {
        errorMessageState.value = null
    }

    /** Dismisses the transient confirmation banner. */
    fun onDismissStatus() {
        statusMessageState.value = null
    }

    private fun launchMutation(errorText: String, block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
                errorMessageState.value = null
            } catch (exception: IOException) {
                Log.e(LOG_TAG, errorText, exception)
                errorMessageState.value = errorText
            }
        }
    }
}
