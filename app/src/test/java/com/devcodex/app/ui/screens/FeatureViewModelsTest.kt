package com.devcodex.app.ui.screens

import com.devcodex.app.domain.model.CodeFontScale
import com.devcodex.app.domain.model.DeveloperRank
import com.devcodex.app.domain.model.HandbookGroup
import com.devcodex.app.testutil.FakeHandbookRepository
import com.devcodex.app.testutil.FakePreferencesRepository
import com.devcodex.app.testutil.FakeUserProgressRepository
import com.devcodex.app.testutil.MainDispatcherRule
import com.devcodex.app.ui.screens.arena.ArenaMode
import com.devcodex.app.ui.screens.arena.ArenaViewModel
import com.devcodex.app.ui.screens.codex.CodexViewModel
import com.devcodex.app.ui.screens.settings.SettingsViewModel
import com.devcodex.app.ui.screens.vault.VaultTab
import com.devcodex.app.ui.screens.vault.VaultViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeatureViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `codex filters groups searches topics and cycles spotlight`() = runTest {
        val handbookRepo = FakeHandbookRepository()
        val progressRepo = FakeUserProgressRepository()
        val viewModel = CodexViewModel(handbookRepo, progressRepo)
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(2, viewModel.uiState.value.filteredManuals.size)

        viewModel.onGroupSelected(HandbookGroup.SYSTEMS_BACKEND)
        assertEquals(listOf("rust"), viewModel.uiState.value.filteredManuals.map { it.id })

        viewModel.onSearchQueryChanged("Coroutines")
        assertTrue(viewModel.uiState.value.isSearching)
        assertEquals(1, viewModel.uiState.value.searchHits.size)

        val firstSpotlight = viewModel.uiState.value.spotlightHit?.topic?.id
        viewModel.onCycleSpotlight()
        val secondSpotlight = viewModel.uiState.value.spotlightHit?.topic?.id
        assertTrue(firstSpotlight != secondSpotlight)
        job.cancel()
    }

    @Test
    fun `arena tracks streaks bonus xp round completion and flashcards`() = runTest {
        val handbookRepo = FakeHandbookRepository()
        val progressRepo = FakeUserProgressRepository()
        val viewModel = ArenaViewModel(handbookRepo, progressRepo)
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.onSelectOption(0) // correct (+30 XP)
        assertEquals(1, viewModel.uiState.value.currentStreak)
        assertEquals(30, viewModel.uiState.value.sessionEarnedXp)

        viewModel.onNextQuestion()
        viewModel.onSelectOption(1) // correct streak 2 (+40 + 5 = +45 XP)
        assertEquals(2, viewModel.uiState.value.roundBestStreak)
        assertEquals(75, viewModel.uiState.value.sessionEarnedXp)

        viewModel.onNextQuestion() // finish round
        assertTrue(viewModel.uiState.value.isRoundFinished)
        assertEquals(75, viewModel.uiState.value.progress.totalXp)

        viewModel.onSelectMode(ArenaMode.FLASHCARD)
        viewModel.onFlipFlashcard()
        assertTrue(viewModel.uiState.value.isFlashcardFlipped)
        job.cancel()
    }

    @Test
    fun `vault manages bookmarks and custom snippets`() = runTest {
        val handbookRepo = FakeHandbookRepository()
        val progressRepo = FakeUserProgressRepository()
        progressRepo.toggleBookmark("kt_coroutines")
        val viewModel = VaultViewModel(handbookRepo, progressRepo)
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        assertEquals(1, viewModel.uiState.value.bookmarkedHits.size)
        viewModel.onSelectTab(VaultTab.SNIPPETS)
        viewModel.onSaveSnippet("Hello", "kotlin", "fun main() {}", "sample")
        assertEquals(1, viewModel.uiState.value.customSnippets.size)

        val snippetId = viewModel.uiState.value.customSnippets.first().id
        viewModel.onDeleteSnippet(snippetId)
        assertTrue(viewModel.uiState.value.customSnippets.isEmpty())
        job.cancel()
    }

    @Test
    fun `settings updates code font scale and resets progress`() = runTest {
        val prefsRepo = FakePreferencesRepository()
        val progressRepo = FakeUserProgressRepository()
        progressRepo.toggleMastered("kt_coroutines", 200)
        assertEquals(DeveloperRank.STACK_APPRENTICE, DeveloperRank.fromXp(200))

        val viewModel = SettingsViewModel(prefsRepo, progressRepo)
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.onCodeFontScaleSelected(CodeFontScale.LARGE)
        assertEquals(CodeFontScale.LARGE, viewModel.uiState.value.codeFontScale)

        viewModel.onResetProgress()
        assertNotNull(viewModel.uiState.value.statusMessage)
        job.cancel()
    }
}
