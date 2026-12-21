package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.HtmlIssue
import com.example.engine.Severity
import com.example.ui.theme.CodeFontFamily
import com.example.ui.theme.EditorBorder
import com.example.ui.theme.EditorGutter
import com.example.ui.theme.EditorLineNumber
import com.example.ui.theme.EditorLineNumberError
import com.example.ui.theme.EditorSurface
import com.example.ui.theme.EditorTextDefault
import com.example.ui.theme.SyntaxTag

data class QuickSnippetChip(
    val label: String,
    val insertText: String,
    val cursorOffsetFromInsertEnd: Int = 0
)

private val defaultQuickChips = listOf(
    QuickSnippetChip("<", "<"),
    QuickSnippetChip(">", ">"),
    QuickSnippetChip("</", "</"),
    QuickSnippetChip("=", "="),
    QuickSnippetChip("\"", "\"\"", cursorOffsetFromInsertEnd = -1),
    QuickSnippetChip("<h1>", "<h1></h1>", cursorOffsetFromInsertEnd = -5),
    QuickSnippetChip("<p>", "<p></p>", cursorOffsetFromInsertEnd = -4),
    QuickSnippetChip("<a>", "<a href=\"\"></a>", cursorOffsetFromInsertEnd = -6),
    QuickSnippetChip("<img>", "<img src=\"\" alt=\"\">", cursorOffsetFromInsertEnd = -9),
    QuickSnippetChip("<div>", "<div>\n  \n</div>", cursorOffsetFromInsertEnd = -7),
    QuickSnippetChip("Tab", "  ")
)

@Composable
fun HtmlCodeEditor(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    issues: List<HtmlIssue>,
    modifier: Modifier = Modifier,
    minHeightDp: Int = 200,
    fillAvailableHeight: Boolean = true,
    showQuickBar: Boolean = true
) {
    val lines = remember(value.text) { value.text.split('\n').size.coerceAtLeast(1) }
    val errorLines = remember(issues) {
        issues.filter { it.severity == Severity.ERROR }.map { it.line }.toSet()
    }
    val warningLines = remember(issues) {
        issues.filter { it.severity == Severity.WARNING }.map { it.line }.toSet()
    }

    val verticalScroll = rememberScrollState()
    val horizontalScroll = rememberScrollState()
    val syntaxTransformation = remember { HtmlSyntaxVisualTransformation() }

    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    var viewportHeightPx by remember { mutableIntStateOf(0) }
    var viewportWidthPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val paddingPx = with(density) { 12.dp.roundToPx() }
    val marginPx = with(density) { 24.dp.roundToPx() }

    LaunchedEffect(value.selection, value.text, viewportHeightPx, viewportWidthPx, textLayoutResult) {
        val layout = textLayoutResult ?: return@LaunchedEffect
        if (viewportHeightPx <= 0 || viewportWidthPx <= 0) return@LaunchedEffect

        val safeOffset = value.selection.end.coerceIn(0, layout.layoutInput.text.length)
        val rect = layout.getCursorRect(safeOffset)

        val cursorTop = (rect.top + paddingPx).toInt()
        val cursorBottom = (rect.bottom + paddingPx).toInt()
        val currentY = verticalScroll.value
        val targetY = when {
            cursorTop - marginPx < currentY -> (cursorTop - marginPx).coerceAtLeast(0)
            cursorBottom + marginPx > currentY + viewportHeightPx ->
                (cursorBottom + marginPx - viewportHeightPx).coerceAtLeast(0)
            else -> currentY
        }
        if (targetY != currentY) {
            verticalScroll.animateScrollTo(targetY.coerceIn(0, verticalScroll.maxValue))
        }

        val cursorLeft = (rect.left + paddingPx).toInt()
        val cursorRight = (rect.right + paddingPx).toInt()
        val currentX = horizontalScroll.value
        val targetX = when {
            cursorLeft - marginPx < currentX -> (cursorLeft - marginPx).coerceAtLeast(0)
            cursorRight + marginPx > currentX + viewportWidthPx ->
                (cursorRight + marginPx - viewportWidthPx).coerceAtLeast(0)
            else -> currentX
        }
        if (targetX != currentX) {
            horizontalScroll.animateScrollTo(targetX.coerceIn(0, horizontalScroll.maxValue))
        }
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(EditorSurface)
            .border(1.dp, EditorBorder, RoundedCornerShape(16.dp))
    ) {
        val codeAreaModifier = if (fillAvailableHeight) {
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .heightIn(min = 80.dp)
                .onSizeChanged { viewportHeightPx = it.height }
                .verticalScroll(verticalScroll)
        } else {
            Modifier
                .fillMaxWidth()
                .heightIn(min = minHeightDp.dp, max = (minHeightDp + 100).dp)
                .onSizeChanged { viewportHeightPx = it.height }
                .verticalScroll(verticalScroll)
        }

        Box(modifier = codeAreaModifier) {
            Row(modifier = Modifier.fillMaxWidth()) {
                // Line number gutter
                Column(
                    modifier = Modifier
                        .background(EditorGutter)
                        .padding(horizontal = 8.dp, vertical = 12.dp)
                        .width(30.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    for (lineNum in 1..lines) {
                        val lineColor = when {
                            lineNum in errorLines -> EditorLineNumberError
                            lineNum in warningLines -> Color(0xFFFBBF24)
                            else -> EditorLineNumber
                        }
                        Text(
                            text = lineNum.toString(),
                            style = TextStyle(
                                fontFamily = CodeFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 20.sp,
                                fontWeight = if (lineNum in errorLines) FontWeight.Bold else FontWeight.Normal,
                                color = lineColor
                            )
                        )
                    }
                }

                // Editable code field
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .onSizeChanged { viewportWidthPx = it.width }
                        .horizontalScroll(horizontalScroll)
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("html_code_editor"),
                        onTextLayout = { textLayoutResult = it },
                        textStyle = TextStyle(
                            fontFamily = CodeFontFamily,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            color = EditorTextDefault
                        ),
                        cursorBrush = SolidColor(SyntaxTag),
                        visualTransformation = syntaxTransformation
                    )
                }
            }
        }

        if (showQuickBar) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EditorGutter)
                    .border(width = 1.dp, color = EditorBorder)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                defaultQuickChips.forEach { chip ->
                    Surface(
                        color = Color(0xFF23304A),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val updated = insertSnippetAtCursor(value, chip)
                                onValueChange(updated)
                            }
                            .testTag("quick_chip_${chip.label}")
                    ) {
                        Text(
                            text = chip.label,
                            style = TextStyle(
                                fontFamily = CodeFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFE2E8F0)
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun insertSnippetAtCursor(
    current: TextFieldValue,
    chip: QuickSnippetChip
): TextFieldValue {
    val text = current.text
    val start = current.selection.min.coerceIn(0, text.length)
    val end = current.selection.max.coerceIn(start, text.length)
    val newText = text.substring(0, start) + chip.insertText + text.substring(end)
    val targetCursor = (start + chip.insertText.length + chip.cursorOffsetFromInsertEnd)
        .coerceIn(0, newText.length)
    return TextFieldValue(
        text = newText,
        selection = TextRange(targetCursor)
    )
}
