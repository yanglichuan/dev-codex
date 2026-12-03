package com.devcodex.app.ui.screens.settings

import com.devcodex.app.domain.model.ThemeMode
import com.devcodex.app.testutil.FakePreferencesRepository
import com.devcodex.app.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `theme and haptics updates persist into uiState`() = runTest {
        val repository = FakePreferencesRepository()
        val viewModel = SettingsViewModel(repository)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onThemeModeSelected(ThemeMode.DARK)
        viewModel.onHapticsToggled(false)

        assertEquals(ThemeMode.DARK, viewModel.uiState.value.themeMode)
        assertFalse(viewModel.uiState.value.isHapticsEnabled)
        assertNull(viewModel.uiState.value.errorMessage)
        collectJob.cancel()
    }

    @Test
    fun `storage failure surfaces error message and can be dismissed`() = runTest {
        val repository = FakePreferencesRepository().apply {
            shouldThrowOnWrite = true
        }
        val viewModel = SettingsViewModel(repository)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        viewModel.onThemeModeSelected(ThemeMode.LIGHT)
        assertNotNull(viewModel.uiState.value.errorMessage)

        viewModel.onDismissError()
        assertNull(viewModel.uiState.value.errorMessage)
        collectJob.cancel()
    }
}
