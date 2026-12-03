package com.devcodex.app.ui.screens.lab

import com.devcodex.app.domain.lab.AlgorithmStep
import com.devcodex.app.domain.lab.AlgorithmType
import com.devcodex.app.domain.lab.BitwiseOperator
import com.devcodex.app.domain.lab.BitwiseValue
import com.devcodex.app.domain.lab.ChmodPermissions
import com.devcodex.app.domain.lab.RegexEvaluationResult
import com.devcodex.app.domain.model.LabCatalog
import com.devcodex.app.domain.model.RosettaCatalog

/**
 * Interactive developer tools available inside [LabScreen].
 */
enum class LabTool(val title: String) {
    ALGO_VIZ("算法动画"),
    ROSETTA("多语对比"),
    REGEX("正则沙盒"),
    BITS_BIG_O("进制与Big-O"),
    HTTP_REF("HTTP与复杂度")
}

/**
 * Playback speed presets for step-by-step algorithm animation.
 */
enum class PlaybackSpeed(val label: String, val delayMs: Long) {
    SLOW("0.5x", 700L),
    NORMAL("1x", 360L),
    FAST("2x", 150L)
}

/**
 * Immutable UI state backing all five interactive Dev Lab tools.
 */
data class LabUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val activeTool: LabTool = LabTool.ALGO_VIZ,
    // Algorithm visualizer
    val algorithmType: AlgorithmType = AlgorithmType.QUICK_SORT,
    val algoSteps: List<AlgorithmStep> = emptyList(),
    val algoStepIndex: Int = 0,
    val isAlgoPlaying: Boolean = false,
    val playbackSpeed: PlaybackSpeed = PlaybackSpeed.NORMAL,
    val searchTarget: Int = 0,
    // Rosetta comparator
    val rosettaCatalog: RosettaCatalog = RosettaCatalog(),
    val leftLanguageId: String = "kotlin",
    val rightLanguageId: String = "rust",
    val selectedConceptId: String = "async",
    // Regex playground
    val regexPattern: String = "",
    val regexSampleText: String = "",
    val isRegexIgnoreCase: Boolean = false,
    val isRegexMultiline: Boolean = false,
    val regexResult: RegexEvaluationResult = RegexEvaluationResult(isValid = true),
    // Bitwise, chmod & Big-O
    val bitwiseValue: BitwiseValue = BitwiseValue(42),
    val bitwiseOperand: Int = 15,
    val bitwiseOperator: BitwiseOperator = BitwiseOperator.XOR,
    val chmodPermissions: ChmodPermissions = ChmodPermissions(),
    val complexityN: Int = 16,
    // HTTP & Complexity table
    val labCatalog: LabCatalog = LabCatalog(),
    val httpFilterCategory: String = "全部"
) {
    val currentAlgoStep: AlgorithmStep?
        get() = algoSteps.getOrNull(algoStepIndex)
}
