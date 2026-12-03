package com.devcodex.app.data.preferences

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.devcodex.app.domain.model.AppPreferences
import com.devcodex.app.domain.model.CodeFontScale
import com.devcodex.app.domain.model.ThemeMode
import com.devcodex.app.domain.repository.PreferencesRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private const val PREFERENCES_STORE_NAME = "app_preferences"
private const val LOG_TAG = "PreferencesRepo"

private val Context.appPreferencesStore: DataStore<Preferences> by preferencesDataStore(
    name = PREFERENCES_STORE_NAME
)

/**
 * Jetpack DataStore implementation of [PreferencesRepository].
 */
class DataStorePreferencesRepository(
    private val context: Context
) : PreferencesRepository {

    override val preferencesFlow: Flow<AppPreferences> = context.appPreferencesStore.data
        .catch { exception ->
            if (exception is IOException) {
                Log.w(LOG_TAG, "Failed reading preferences; falling back to defaults.", exception)
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { storedPreferences ->
            val storedTheme = storedPreferences[KEY_THEME_MODE]
            AppPreferences(
                themeMode = if (storedTheme == null) ThemeMode.DARK else ThemeMode.fromStorageKey(storedTheme),
                isHapticsEnabled = storedPreferences[KEY_IS_HAPTICS_ENABLED] ?: true,
                codeFontScale = CodeFontScale.fromStorageKey(storedPreferences[KEY_CODE_FONT_SCALE])
            )
        }

    override suspend fun updateThemeMode(themeMode: ThemeMode) {
        updateKey(KEY_THEME_MODE, themeMode.storageKey, "theme mode")
    }

    override suspend fun updateHapticsEnabled(isEnabled: Boolean) {
        updateKey(KEY_IS_HAPTICS_ENABLED, isEnabled, "haptics enabled flag")
    }

    override suspend fun updateCodeFontScale(scale: CodeFontScale) {
        updateKey(KEY_CODE_FONT_SCALE, scale.storageKey, "code font scale")
    }

    private suspend fun <T> updateKey(
        key: Preferences.Key<T>,
        value: T,
        fieldLabel: String
    ) {
        try {
            context.appPreferencesStore.edit { mutablePreferences ->
                mutablePreferences[key] = value
            }
        } catch (exception: IOException) {
            Log.e(LOG_TAG, "Failed persisting $fieldLabel: $value", exception)
            throw exception
        }
    }

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_IS_HAPTICS_ENABLED = booleanPreferencesKey("is_haptics_enabled")
        val KEY_CODE_FONT_SCALE = stringPreferencesKey("code_font_scale")
    }
}
