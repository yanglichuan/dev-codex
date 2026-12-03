package com.devcodex.app.ui.screens

import com.devcodex.app.domain.lab.AlgorithmType
import com.devcodex.app.domain.lab.BitwiseOperator
import com.devcodex.app.domain.model.LabCatalog
import com.devcodex.app.domain.model.RegexPreset
import com.devcodex.app.domain.model.RosettaCatalog
import com.devcodex.app.domain.model.RosettaConcept
import com.devcodex.app.domain.model.RosettaLanguage
import com.devcodex.app.testutil.FakeHandbookRepository
import com.devcodex.app.testutil.FakeUserProgressRepository
import com.devcodex.app.testutil.MainDispatcherRule
import com.devcodex.app.ui.screens.detail.LanguageDetailViewModel
import com.devcodex.app.ui.screens.lab.LabTool
import com.devcodex.app.ui.screens.lab.LabViewModel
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
class LabAndDetailViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `language detail toggles bookmark and mastery xp`() = runTest {
        val handbookRepo = FakeHandbookRepository()
        val progressRepo = FakeUserProgressRepository()
        val viewModel = LanguageDetailViewModel("kotlin", "kt_coroutines", handbookRepo, progressRepo)
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        assertNotNull(viewModel.uiState.value.manual)
        viewModel.onToggleBookmark("kt_coroutines")
        viewModel.onToggleMastered("kt_coroutines")

        assertTrue("kt_coroutines" in viewModel.uiState.value.progress.bookmarkedTopicIds)
        assertEquals(25, viewModel.uiState.value.progress.totalXp)

        viewModel.onCategorySelected("并发异步")
        assertEquals(1, viewModel.uiState.value.visibleTopics.size)
        job.cancel()
    }

    @Test
    fun `lab viewModel drives algo stepping regex testing bitwise and chmod`() = runTest {
        val rosetta = RosettaCatalog(
            languages = listOf(RosettaLanguage("kotlin", "Kotlin"), RosettaLanguage("rust", "Rust")),
            concepts = listOf(RosettaConcept("var", "Variables", "Desc", mapOf("kotlin" to "val x=1", "rust" to "let x=1;")))
        )
        val lab = LabCatalog(
            regexPresets = listOf(RegexPreset("rx", "Digits", "\\d+", "id 42", "digits"))
        )
        val repo = FakeHandbookRepository(rosetta = rosetta, labCatalog = lab)
        val viewModel = LabViewModel(repo)

        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.regexResult.matches.isNotEmpty())

        viewModel.onSelectAlgorithm(AlgorithmType.MERGE_SORT)
        viewModel.onStepForward()
        assertEquals(1, viewModel.uiState.value.algoStepIndex)
        viewModel.onStepBackward()
        assertEquals(0, viewModel.uiState.value.algoStepIndex)

        viewModel.onSelectTool(LabTool.REGEX)
        viewModel.onRegexPatternChanged("[invalid")
        assertFalse(viewModel.uiState.value.regexResult.isValid)

        viewModel.onDecimalInputChanged("12")
        viewModel.onBitwiseOperandChanged("10")
        viewModel.onApplyBitwiseOperator(BitwiseOperator.AND)
        assertEquals(8, viewModel.uiState.value.bitwiseValue.masked)

        viewModel.onToggleChmodBit(0)
        assertEquals("0754", viewModel.uiState.value.chmodPermissions.toOctalString())
    }
}
