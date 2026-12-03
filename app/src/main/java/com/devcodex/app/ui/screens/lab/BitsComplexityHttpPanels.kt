package com.devcodex.app.ui.screens.lab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.devcodex.app.domain.lab.BitwiseOperator
import com.devcodex.app.domain.lab.BitwiseValue
import com.devcodex.app.domain.lab.ChmodPermissions
import com.devcodex.app.ui.components.AccentTagPill
import com.devcodex.app.ui.components.AppSectionCard
import com.devcodex.app.ui.theme.LocalAppColors
import kotlin.math.log2
import kotlin.math.pow

/**
 * Interactive Big-O complexity curve plotter paired with a 16-bit bitwise and Unix chmod calculator.
 */
@Composable
fun BitsAndComplexityPanel(
    uiState: LabUiState,
    onToggleBit: (Int) -> Unit,
    onDecimalInputChanged: (String) -> Unit,
    onBitwiseOperandChanged: (String) -> Unit,
    onApplyOperator: (BitwiseOperator) -> Unit,
    onToggleChmodBit: (Int) -> Unit,
    onComplexityNChanged: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BigOChartCard(
            nValue = uiState.complexityN,
            onNChanged = onComplexityNChanged
        )
        BitwiseCalculatorCard(
            bitwiseValue = uiState.bitwiseValue,
            operand = uiState.bitwiseOperand,
            selectedOperator = uiState.bitwiseOperator,
            onToggleBit = onToggleBit,
            onDecimalInputChanged = onDecimalInputChanged,
            onOperandChanged = onBitwiseOperandChanged,
            onApplyOperator = onApplyOperator
        )
        ChmodCalculatorCard(
            permissions = uiState.chmodPermissions,
            onToggleBit = onToggleChmodBit
        )
    }
}

@Composable
private fun BigOChartCard(
    nValue: Int,
    onNChanged: (Int) -> Unit
) {
    val colors = LocalAppColors.current
    val nFloat = nValue.toFloat()
    val logN = log2(nFloat).coerceAtLeast(1f)
    val nLogN = nFloat * logN
    val nSq = nFloat * nFloat
    val expN = 2.0.pow(nValue.coerceAtMost(18)).toInt()

    AppSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Big-O 复杂度增长曲线",
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary
            )
            AccentTagPill(text = "N = $nValue", accentColor = colors.accent)
        }
        Spacer(modifier = Modifier.height(8.dp))
        BigOCurvesCanvas(nLimit = nValue)
        Slider(
            value = nValue.toFloat(),
            onValueChange = { onNChanged(it.toInt()) },
            valueRange = 2f..64f
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            AccentTagPill("O(1): 1", colors.success)
            AccentTagPill("O(log n): ${"%.1f".format(logN)}", colors.accent)
            AccentTagPill("O(n log n): ${nLogN.toInt()}", colors.warning)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            AccentTagPill("O(n): $nValue", colors.syntaxOperator)
            AccentTagPill("O(n²): ${nSq.toInt()}", colors.violetAccent)
            AccentTagPill(
                text = if (nValue > 18) "O(2ⁿ): > 26万+" else "O(2ⁿ): $expN",
                accentColor = colors.danger
            )
        }
    }
}

@Composable
private fun BigOCurvesCanvas(nLimit: Int) {
    val colors = LocalAppColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.codeBackground)
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxN = nLimit.toFloat().coerceAtLeast(4f)
            val maxY = (maxN * maxN).coerceAtLeast(16f)

            drawCurve(colors.success, maxN, maxY) { 1f }
            drawCurve(colors.accent, maxN, maxY) { n -> log2(n.coerceAtLeast(1f)) }
            drawCurve(colors.syntaxOperator, maxN, maxY) { n -> n }
            drawCurve(colors.warning, maxN, maxY) { n -> n * log2(n.coerceAtLeast(1f)) }
            drawCurve(colors.violetAccent, maxN, maxY) { n -> n * n }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCurve(
    color: Color,
    maxN: Float,
    maxY: Float,
    fn: (Float) -> Float
) {
    val path = Path()
    val samples = 24
    for (step in 0..samples) {
        val ratio = step.toFloat() / samples.toFloat()
        val n = 1f + ratio * (maxN - 1f)
        val x = ratio * size.width
        val yRatio = (fn(n) / maxY).coerceIn(0f, 1f)
        val y = size.height * (1f - yRatio)
        if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(path = path, color = color, style = Stroke(width = 3.dp.toPx()))
}

@Composable
private fun BitwiseCalculatorCard(
    bitwiseValue: BitwiseValue,
    operand: Int,
    selectedOperator: BitwiseOperator,
    onToggleBit: (Int) -> Unit,
    onDecimalInputChanged: (String) -> Unit,
    onOperandChanged: (String) -> Unit,
    onApplyOperator: (BitwiseOperator) -> Unit
) {
    val colors = LocalAppColors.current
    var decText by remember(bitwiseValue.masked) { mutableStateOf(bitwiseValue.masked.toString()) }
    var opText by remember(operand) { mutableStateOf(operand.toString()) }

    AppSectionCard {
        Text(
            text = "16-Bit 位运算与多进制转换器",
            style = MaterialTheme.typography.titleMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AccentTagPill("HEX ${bitwiseValue.toHex()}", colors.accent)
            AccentTagPill("DEC ${bitwiseValue.masked}", colors.success)
            AccentTagPill("OCT ${bitwiseValue.toOctal()}", colors.violetAccent)
        }
        Spacer(modifier = Modifier.height(10.dp))
        BitToggleRow(range = 15 downTo 8, bitwiseValue = bitwiseValue, onToggleBit = onToggleBit)
        Spacer(modifier = Modifier.height(6.dp))
        BitToggleRow(range = 7 downTo 0, bitwiseValue = bitwiseValue, onToggleBit = onToggleBit)
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = decText,
                onValueChange = {
                    decText = it
                    onDecimalInputChanged(it)
                },
                label = { Text("十进制输入") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = opText,
                onValueChange = {
                    opText = it
                    onOperandChanged(it)
                },
                label = { Text("右操作数") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BitwiseOperator.entries.forEach { op ->
                Button(
                    onClick = { onApplyOperator(op) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(op.symbol, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        Text(
            text = "当前运算符号：${selectedOperator.symbol} · 二进制 ${bitwiseValue.toGroupedBinary16()}",
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.labelSmall,
            color = colors.inkSecondary,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun BitToggleRow(
    range: IntProgression,
    bitwiseValue: BitwiseValue,
    onToggleBit: (Int) -> Unit
) {
    val colors = LocalAppColors.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (bit in range) {
            val isSet = bitwiseValue.isBitSet(bit)
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onToggleBit(bit) },
                shape = RoundedCornerShape(6.dp),
                color = if (isSet) colors.accentSoft else colors.elevatedSurface,
                border = BorderStroke(1.dp, if (isSet) colors.accent else colors.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isSet) "1" else "0",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = if (isSet) colors.accent else colors.inkMuted
                    )
                    Text(
                        text = "$bit",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun ChmodCalculatorCard(
    permissions: ChmodPermissions,
    onToggleBit: (Int) -> Unit
) {
    val colors = LocalAppColors.current
    val roles = listOf("Owner" to listOf(8, 7, 6), "Group" to listOf(5, 4, 3), "Other" to listOf(2, 1, 0))
    val permLabels = listOf("R", "W", "X")

    AppSectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Linux Chmod 权限计算", style = MaterialTheme.typography.titleMedium, color = colors.inkPrimary)
            AccentTagPill(
                text = "${permissions.toOctalString()} · ${permissions.toSymbolicString()}",
                accentColor = colors.success
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            roles.forEach { (roleName, bitPositions) ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(roleName, style = MaterialTheme.typography.labelSmall, color = colors.inkSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        bitPositions.forEachIndexed { idx, bitPos ->
                            val active = permissions.isPermissionBitSet(bitPos)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onToggleBit(bitPos) },
                                shape = RoundedCornerShape(6.dp),
                                color = if (active) colors.success.copy(alpha = 0.2f) else colors.elevatedSurface,
                                border = BorderStroke(1.dp, if (active) colors.success else colors.cardBorder)
                            ) {
                                Text(
                                    text = permLabels[idx],
                                    textAlign = TextAlign.Center,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) colors.success else colors.inkMuted,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Filterable HTTP status code debugger and Data Structure Big-O reference table.
 */
@Composable
fun HttpAndComplexityRefPanel(
    uiState: LabUiState,
    onCategorySelected: (String) -> Unit
) {
    val colors = LocalAppColors.current
    val categories = listOf("全部", "2xx 成功", "3xx 重定向", "4xx 客户端", "5xx 服务端")
    val filteredCodes = if (uiState.httpFilterCategory == "全部") {
        uiState.labCatalog.httpStatusCodes
    } else {
        uiState.labCatalog.httpStatusCodes.filter { it.category == uiState.httpFilterCategory }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { category ->
                FilterChip(
                    selected = uiState.httpFilterCategory == category,
                    onClick = { onCategorySelected(category) },
                    label = { Text(category, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        filteredCodes.forEach { entry ->
            val badgeColor = when {
                entry.code < 300 -> colors.success
                entry.code < 400 -> colors.accent
                entry.code < 500 -> colors.warning
                else -> colors.danger
            }
            AppSectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${entry.code} ${entry.title}",
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.titleMedium,
                        color = badgeColor
                    )
                    AccentTagPill(entry.category, badgeColor)
                }
                Text(
                    text = entry.meaning,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkPrimary,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Text(
                    text = "排查建议：${entry.fixTip}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        AppSectionCard {
            Text(
                text = "数据结构与排序复杂度速查表",
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            uiState.labCatalog.complexityEntries.forEach { row ->
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(row.name, style = MaterialTheme.typography.labelMedium, color = colors.accent)
                        Text(
                            text = "查 ${row.search} · 增 ${row.insert} · 空 ${row.space}",
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkPrimary
                        )
                    }
                    Text(row.note, style = MaterialTheme.typography.labelSmall, color = colors.inkMuted)
                }
            }
        }
    }
}
