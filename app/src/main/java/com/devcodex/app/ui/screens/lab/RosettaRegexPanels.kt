package com.devcodex.app.ui.screens.lab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devcodex.app.domain.lab.RegexMatchSpan
import com.devcodex.app.domain.model.RegexPreset
import com.devcodex.app.domain.model.RosettaLanguage
import com.devcodex.app.ui.components.AccentTagPill
import com.devcodex.app.ui.components.AppSectionCard
import com.devcodex.app.ui.components.SyntaxCodeBlock
import com.devcodex.app.ui.theme.LocalAppColors

/**
 * Side-by-side Rosetta Stone syntax comparator for any two of the 10 supported languages.
 */
@Composable
fun RosettaComparePanel(
    uiState: LabUiState,
    onSelectLanguages: (String, String) -> Unit,
    onSelectConcept: (String) -> Unit
) {
    val colors = LocalAppColors.current
    val catalog = uiState.rosettaCatalog
    val concept = catalog.concepts.firstOrNull { it.id == uiState.selectedConceptId }
        ?: catalog.concepts.firstOrNull()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AppSectionCard {
            Text(
                text = "对比语言 A",
                style = MaterialTheme.typography.labelMedium,
                color = colors.accent
            )
            LanguageChipStrip(
                languages = catalog.languages,
                selectedId = uiState.leftLanguageId,
                accentColor = colors.accent,
                onSelect = { onSelectLanguages(it, uiState.rightLanguageId) }
            )
            Text(
                text = "对比语言 B",
                style = MaterialTheme.typography.labelMedium,
                color = colors.violetAccent,
                modifier = Modifier.padding(top = 6.dp)
            )
            LanguageChipStrip(
                languages = catalog.languages,
                selectedId = uiState.rightLanguageId,
                accentColor = colors.violetAccent,
                onSelect = { onSelectLanguages(uiState.leftLanguageId, it) }
            )
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(catalog.concepts, key = { it.id }) { item ->
                FilterChip(
                    selected = item.id == concept?.id,
                    onClick = { onSelectConcept(item.id) },
                    label = { Text(item.title, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.accentSoft,
                        selectedLabelColor = colors.accent
                    )
                )
            }
        }

        if (concept != null) {
            Text(
                text = concept.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary
            )
            val leftLabel = catalog.languages.firstOrNull { it.id == uiState.leftLanguageId }?.label
                ?: uiState.leftLanguageId
            val rightLabel = catalog.languages.firstOrNull { it.id == uiState.rightLanguageId }?.label
                ?: uiState.rightLanguageId

            SyntaxCodeBlock(
                code = concept.snippets[uiState.leftLanguageId].orEmpty(),
                languageId = uiState.leftLanguageId,
                languageLabel = "A · $leftLabel",
                accentColor = colors.accent
            )
            SyntaxCodeBlock(
                code = concept.snippets[uiState.rightLanguageId].orEmpty(),
                languageId = uiState.rightLanguageId,
                languageLabel = "B · $rightLabel",
                accentColor = colors.violetAccent
            )
        }
    }
}

@Composable
private fun LanguageChipStrip(
    languages: List<RosettaLanguage>,
    selectedId: String,
    accentColor: Color,
    onSelect: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(languages, key = { it.id }) { lang ->
            FilterChip(
                selected = lang.id == selectedId,
                onClick = { onSelect(lang.id) },
                label = { Text(lang.label, style = MaterialTheme.typography.labelSmall) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accentColor.copy(alpha = 0.18f),
                    selectedLabelColor = accentColor
                )
            )
        }
    }
}

/**
 * Live regular expression sandbox with preset templates, flags, highlighted matches, and capture groups.
 */
@Composable
fun RegexPlaygroundPanel(
    uiState: LabUiState,
    onPatternChanged: (String) -> Unit,
    onSampleChanged: (String) -> Unit,
    onToggleFlags: (Boolean, Boolean) -> Unit,
    onApplyPreset: (RegexPreset) -> Unit
) {
    val colors = LocalAppColors.current
    val result = uiState.regexResult

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(uiState.labCatalog.regexPresets, key = { it.id }) { preset ->
                FilterChip(
                    selected = uiState.regexPattern == preset.pattern,
                    onClick = { onApplyPreset(preset) },
                    label = { Text(preset.name, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        AppSectionCard {
            OutlinedTextField(
                value = uiState.regexPattern,
                onValueChange = onPatternChanged,
                label = { Text("正则表达式 Pattern") },
                modifier = Modifier.fillMaxWidth(),
                isError = !result.isValid,
                supportingText = result.errorMessage?.let { err ->
                    { Text(text = err, color = colors.danger) }
                },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlagToggle(
                    label = "忽略大小写 (i)",
                    checked = uiState.isRegexIgnoreCase,
                    onCheckedChange = { onToggleFlags(it, uiState.isRegexMultiline) }
                )
                FlagToggle(
                    label = "多行模式 (m)",
                    checked = uiState.isRegexMultiline,
                    onCheckedChange = { onToggleFlags(uiState.isRegexIgnoreCase, it) }
                )
            }
            OutlinedTextField(
                value = uiState.regexSampleText,
                onValueChange = onSampleChanged,
                label = { Text("测试文本 Sample Text") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                minLines = 2,
                maxLines = 4
            )
        }

        RegexMatchPreviewCard(
            sampleText = uiState.regexSampleText,
            matches = result.matches
        )
    }
}

@Composable
private fun FlagToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = LocalAppColors.current.inkSecondary
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun RegexMatchPreviewCard(
    sampleText: String,
    matches: List<RegexMatchSpan>
) {
    val colors = LocalAppColors.current
    val highlighted = remember(sampleText, matches, colors) {
        buildAnnotatedString {
            append(sampleText)
            matches.forEach { span ->
                if (span.start >= 0 && span.end <= sampleText.length) {
                    addStyle(
                        style = SpanStyle(
                            background = colors.success.copy(alpha = 0.28f),
                            color = colors.success,
                            fontWeight = FontWeight.Bold
                        ),
                        start = span.start,
                        end = span.end
                    )
                }
            }
        }
    }

    AppSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "实时匹配高亮",
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary
            )
            AccentTagPill(
                text = "${matches.size} 处命中",
                accentColor = if (matches.isNotEmpty()) colors.success else colors.inkMuted
            )
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            shape = RoundedCornerShape(10.dp),
            color = colors.codeBackground,
            border = BorderStroke(1.dp, colors.codeBorder)
        ) {
            Text(
                text = highlighted,
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE2E8F0),
                modifier = Modifier.padding(12.dp)
            )
        }
        matches.take(6).forEachIndexed { idx, match ->
            val groupText = if (match.groups.isEmpty()) {
                ""
            } else {
                " · 分组: " + match.groups.mapIndexed { g, v -> "$$g=$v" }.joinToString(", ")
            }
            Text(
                text = "#${idx + 1} [${match.start}..${match.end}] \"${match.fullMatch}\"$groupText",
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkSecondary,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}
