package com.devcodex.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devcodex.app.domain.syntax.SyntaxTokenType
import com.devcodex.app.domain.syntax.SyntaxTokenizer
import com.devcodex.app.ui.theme.AppColors
import com.devcodex.app.ui.theme.LocalAppColors
import com.devcodex.app.ui.theme.LocalCodeFontScale
import kotlinx.coroutines.delay

private const val COPY_BADGE_DURATION_MS = 1_500L
private val CODE_BASE_INK = Color(0xFFE2E8F0)
private val CODE_HEADER_BG = Color(0xFF0D131F)

/**
 * IDE-inspired syntax-highlighted code viewer with line numbers, language pill, and clipboard copy.
 */
@Composable
fun SyntaxCodeBlock(
    code: String,
    languageId: String,
    modifier: Modifier = Modifier,
    languageLabel: String = languageId.uppercase(),
    accentColor: Color = LocalAppColors.current.accent,
    showLineNumbers: Boolean = true
) {
    val colors = LocalAppColors.current
    val fontSizeSp = LocalCodeFontScale.current.fontSizeSp
    val lineHeightSp = fontSizeSp + 6
    val clipboard = LocalClipboardManager.current
    val haptics = LocalHapticFeedback.current
    var isCopied by remember(code) { mutableStateOf(false) }

    LaunchedEffect(isCopied) {
        if (isCopied) {
            delay(COPY_BADGE_DURATION_MS)
            isCopied = false
        }
    }

    val highlightedText = remember(code, languageId, colors) {
        buildHighlightedCode(code = code, languageId = languageId, colors = colors)
    }
    val lines = remember(code) { code.lines() }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.codeBackground,
        border = BorderStroke(1.dp, colors.codeBorder)
    ) {
        Column {
            CodeBlockHeader(
                languageLabel = languageLabel,
                lineCount = lines.size,
                accentColor = accentColor,
                isCopied = isCopied,
                onCopyClick = {
                    clipboard.setText(AnnotatedString(code))
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    isCopied = true
                }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                if (showLineNumbers) {
                    LineNumberGutter(
                        lineCount = lines.size,
                        fontSizeSp = fontSizeSp,
                        lineHeightSp = lineHeightSp,
                        gutterColor = colors.inkMuted
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    Text(
                        text = highlightedText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = fontSizeSp.sp,
                        lineHeight = lineHeightSp.sp,
                        color = CODE_BASE_INK
                    )
                }
            }
        }
    }
}

@Composable
private fun CodeBlockHeader(
    languageLabel: String,
    lineCount: Int,
    accentColor: Color,
    isCopied: Boolean,
    onCopyClick: () -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CODE_HEADER_BG)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Text(
                text = languageLabel,
                style = MaterialTheme.typography.labelMedium,
                color = CODE_BASE_INK,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${lineCount}L",
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkMuted
            )
        }
        CopyCodeChip(isCopied = isCopied, onClick = onCopyClick)
    }
}

@Composable
private fun CopyCodeChip(
    isCopied: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    val chipColor = if (isCopied) colors.success.copy(alpha = 0.20f) else Color(0xFF1E293B)
    val contentColor = if (isCopied) colors.success else colors.inkSecondary

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = chipColor
    ) {
        AnimatedContent(targetState = isCopied, label = "copy_badge") { copied ->
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                    contentDescription = "复制代码",
                    modifier = Modifier.size(13.dp),
                    tint = contentColor
                )
                Text(
                    text = if (copied) "已复制" else "复制",
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor
                )
            }
        }
    }
}

@Composable
private fun LineNumberGutter(
    lineCount: Int,
    fontSizeSp: Int,
    lineHeightSp: Int,
    gutterColor: Color
) {
    val gutterText = remember(lineCount) {
        (1..lineCount).joinToString("\n")
    }
    Text(
        text = gutterText,
        fontFamily = FontFamily.Monospace,
        fontSize = fontSizeSp.sp,
        lineHeight = lineHeightSp.sp,
        color = gutterColor.copy(alpha = 0.7f)
    )
}

private fun buildHighlightedCode(
    code: String,
    languageId: String,
    colors: AppColors
): AnnotatedString {
    val tokens = SyntaxTokenizer.tokenize(code, languageId)
    return buildAnnotatedString {
        tokens.forEach { token ->
            val tokenColor = resolveTokenColor(token.type, colors)
            val weight = if (token.type == SyntaxTokenType.KEYWORD) FontWeight.SemiBold else FontWeight.Normal
            pushStyle(SpanStyle(color = tokenColor, fontWeight = weight))
            append(token.text)
            pop()
        }
    }
}

private fun resolveTokenColor(type: SyntaxTokenType, colors: AppColors): Color = when (type) {
    SyntaxTokenType.KEYWORD -> colors.syntaxKeyword
    SyntaxTokenType.TYPE -> colors.syntaxType
    SyntaxTokenType.STRING -> colors.syntaxString
    SyntaxTokenType.COMMENT -> colors.syntaxComment
    SyntaxTokenType.NUMBER -> colors.syntaxNumber
    SyntaxTokenType.ANNOTATION -> colors.syntaxAnnotation
    SyntaxTokenType.OPERATOR -> colors.syntaxOperator
    SyntaxTokenType.PLAIN -> CODE_BASE_INK
}
