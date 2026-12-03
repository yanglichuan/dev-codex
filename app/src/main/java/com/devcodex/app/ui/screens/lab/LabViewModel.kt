package com.devcodex.app.ui.screens.lab

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devcodex.app.domain.lab.AlgorithmEngine
import com.devcodex.app.domain.lab.AlgorithmType
import com.devcodex.app.domain.lab.BitwiseOperator
import com.devcodex.app.domain.lab.BitwiseValue
import com.devcodex.app.domain.lab.RegexTesterEngine
import com.devcodex.app.domain.model.RegexPreset
import com.devcodex.app.domain.repository.HandbookRepository
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException

private const val LOG_TAG = "LabViewModel"
private const val ALGO_BAR_COUNT = 10

/**
 * Coordinates interactive Dev Lab tools: Algorithm Visualizer, Rosetta Comparator,
 * Regex Playground, Bitwise/Chmod/Big-O Explorer, and HTTP/Complexity Lookup.
 */
class LabViewModel(
    private val handbookRepository: HandbookRepository,
    initialTool: LabTool = LabTool.ALGO_VIZ
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(LabUiState(activeTool = initialTool))
    val uiState: StateFlow<LabUiState> = mutableUiState.asStateFlow()

    private var playbackJob: Job? = null
    private var baseArray: List<Int> = AlgorithmEngine.generateSampleArray(ALGO_BAR_COUNT, seed = 42L)

    init {
        rebuildAlgorithmSteps(AlgorithmType.QUICK_SORT)
        loadCatalogs()
    }

    /** Switches active interactive Dev Lab tool and pauses running algorithm playback. */
    fun onSelectTool(tool: LabTool) {
        if (tool != LabTool.ALGO_VIZ) stopPlayback()
        mutableUiState.update { it.copy(activeTool = tool) }
    }

    /** Retries loading bundled Dev Lab presets. */
    fun onRetryLoad() {
        loadCatalogs()
    }

    /** Selects a sorting or searching algorithm and regenerates step frames. */
    fun onSelectAlgorithm(type: AlgorithmType) {
        stopPlayback()
        if (type == AlgorithmType.BINARY_SEARCH) {
            baseArray = AlgorithmEngine.generateSampleArray(ALGO_BAR_COUNT, sorted = true)
        }
        rebuildAlgorithmSteps(type)
    }

    /** Randomizes a fresh array for the algorithm visualizer. */
    fun onShuffleArray() {
        stopPlayback()
        val currentType = mutableUiState.value.algorithmType
        baseArray = AlgorithmEngine.generateSampleArray(
            count = ALGO_BAR_COUNT,
            sorted = currentType == AlgorithmType.BINARY_SEARCH
        )
        rebuildAlgorithmSteps(currentType)
    }

    /** Toggles automatic step-by-step algorithm playback. */
    fun onTogglePlay() {
        if (mutableUiState.value.isAlgoPlaying) {
            stopPlayback()
            return
        }
        val state = mutableUiState.value
        if (state.algoStepIndex >= state.algoSteps.lastIndex) {
            mutableUiState.update { it.copy(algoStepIndex = 0) }
        }
        startPlayback()
    }

    /** Advances algorithm animation by one discrete step. */
    fun onStepForward() {
        stopPlayback()
        mutableUiState.update { current ->
            val next = (current.algoStepIndex + 1).coerceAtMost(current.algoSteps.lastIndex.coerceAtLeast(0))
            current.copy(algoStepIndex = next)
        }
    }

    /** Rewinds algorithm animation by one discrete step. */
    fun onStepBackward() {
        stopPlayback()
        mutableUiState.update { current ->
            current.copy(algoStepIndex = (current.algoStepIndex - 1).coerceAtLeast(0))
        }
    }

    /** Cycles animation playback speed preset. */
    fun onCycleSpeed() {
        val speeds = PlaybackSpeed.entries
        val next = speeds[(speeds.indexOf(mutableUiState.value.playbackSpeed) + 1) % speeds.size]
        mutableUiState.update { it.copy(playbackSpeed = next) }
    }

    /** Updates left or right language in Rosetta Stone comparison. */
    fun onSelectRosettaLanguages(leftId: String, rightId: String) {
        mutableUiState.update { it.copy(leftLanguageId = leftId, rightLanguageId = rightId) }
    }

    /** Selects a programming concept in Rosetta Stone comparison. */
    fun onSelectRosettaConcept(conceptId: String) {
        mutableUiState.update { it.copy(selectedConceptId = conceptId) }
    }

    /** Updates regex pattern and re-evaluates matches safely. */
    fun onRegexPatternChanged(pattern: String) {
        mutableUiState.update { current ->
            evaluateRegexState(current.copy(regexPattern = pattern))
        }
    }

    /** Updates regex sample text and re-evaluates matches. */
    fun onRegexSampleChanged(sample: String) {
        mutableUiState.update { current ->
            evaluateRegexState(current.copy(regexSampleText = sample))
        }
    }

    /** Toggles regex case-insensitive or multiline flags. */
    fun onToggleRegexFlags(ignoreCase: Boolean, multiline: Boolean) {
        mutableUiState.update { current ->
            evaluateRegexState(current.copy(isRegexIgnoreCase = ignoreCase, isRegexMultiline = multiline))
        }
    }

    /** Applies a curated [RegexPreset] into the live Regex Playground. */
    fun onApplyRegexPreset(preset: RegexPreset) {
        mutableUiState.update { current ->
            evaluateRegexState(
                current.copy(
                    regexPattern = preset.pattern,
                    regexSampleText = preset.sampleText
                )
            )
        }
    }

    /** Toggles bit [bitIndex] in the 16-bit interactive binary grid. */
    fun onToggleBit(bitIndex: Int) {
        mutableUiState.update { it.copy(bitwiseValue = it.bitwiseValue.toggleBit(bitIndex)) }
    }

    /** Applies a decimal integer string directly to the bitwise calculator. */
    fun onDecimalInputChanged(decimalInput: String) {
        val parsed = BitwiseValue.parseOrNull(decimalInput, 10) ?: return
        mutableUiState.update { it.copy(bitwiseValue = parsed) }
    }

    /** Updates selected bitwise operator and applies it using current operand. */
    fun onApplyBitwiseOperator(operator: BitwiseOperator) {
        mutableUiState.update { current ->
            current.copy(
                bitwiseOperator = operator,
                bitwiseValue = current.bitwiseValue.applyOperator(operator, current.bitwiseOperand)
            )
        }
    }

    /** Updates bitwise secondary operand. */
    fun onBitwiseOperandChanged(operandText: String) {
        val parsed = operandText.trim().toIntOrNull()?.coerceIn(0, 65_535) ?: 0
        mutableUiState.update { it.copy(bitwiseOperand = parsed) }
    }

    /** Toggles Unix chmod permission bit `0..8`. */
    fun onToggleChmodBit(bitPosition: Int) {
        mutableUiState.update { it.copy(chmodPermissions = it.chmodPermissions.togglePermissionBit(bitPosition)) }
    }

    /** Updates input size N on the Big-O complexity curve chart. */
    fun onComplexityNChanged(nValue: Int) {
        mutableUiState.update { it.copy(complexityN = nValue.coerceIn(2, 64)) }
    }

    /** Updates HTTP status category filter chip. */
    fun onHttpCategorySelected(category: String) {
        mutableUiState.update { it.copy(httpFilterCategory = category) }
    }

    private fun loadCatalogs() {
        viewModelScope.launch {
            mutableUiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val rosetta = handbookRepository.getRosettaCatalog()
                val labCatalog = handbookRepository.getLabCatalog()
                val firstPreset = labCatalog.regexPresets.firstOrNull()
                mutableUiState.update { current ->
                    val next = current.copy(
                        isLoading = false,
                        rosettaCatalog = rosetta,
                        labCatalog = labCatalog,
                        selectedConceptId = rosetta.concepts.firstOrNull()?.id ?: current.selectedConceptId,
                        regexPattern = firstPreset?.pattern.orEmpty(),
                        regexSampleText = firstPreset?.sampleText.orEmpty()
                    )
                    evaluateRegexState(next)
                }
            } catch (exception: IOException) {
                Log.e(LOG_TAG, "Failed loading lab assets", exception)
                mutableUiState.update { it.copy(isLoading = false, errorMessage = "实验室资源读取失败") }
            } catch (exception: SerializationException) {
                Log.e(LOG_TAG, "Failed parsing lab assets", exception)
                mutableUiState.update { it.copy(isLoading = false, errorMessage = "实验室数据解析异常") }
            }
        }
    }

    private fun rebuildAlgorithmSteps(type: AlgorithmType) {
        val target = if (type == AlgorithmType.BINARY_SEARCH && baseArray.isNotEmpty()) {
            baseArray[(baseArray.size * 2) / 3]
        } else {
            0
        }
        val steps = AlgorithmEngine.buildSteps(type, baseArray, target)
        mutableUiState.update {
            it.copy(
                algorithmType = type,
                algoSteps = steps,
                algoStepIndex = 0,
                searchTarget = target
            )
        }
    }

    private fun startPlayback() {
        playbackJob?.cancel()
        mutableUiState.update { it.copy(isAlgoPlaying = true) }
        playbackJob = viewModelScope.launch {
            while (true) {
                delay(mutableUiState.value.playbackSpeed.delayMs)
                val current = mutableUiState.value
                if (!current.isAlgoPlaying || current.algoStepIndex >= current.algoSteps.lastIndex) {
                    mutableUiState.update { it.copy(isAlgoPlaying = false) }
                    break
                }
                mutableUiState.update { it.copy(algoStepIndex = it.algoStepIndex + 1) }
            }
        }
    }

    private fun stopPlayback() {
        playbackJob?.cancel()
        playbackJob = null
        mutableUiState.update { it.copy(isAlgoPlaying = false) }
    }

    private fun evaluateRegexState(state: LabUiState): LabUiState {
        val result = RegexTesterEngine.evaluate(
            pattern = state.regexPattern,
            sampleText = state.regexSampleText,
            isCaseInsensitive = state.isRegexIgnoreCase,
            isMultiline = state.isRegexMultiline
        )
        return state.copy(regexResult = result)
    }

    override fun onCleared() {
        stopPlayback()
        super.onCleared()
    }
}
