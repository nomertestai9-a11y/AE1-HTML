package com.example.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.ui.theme.SyntaxAttrName
import com.example.ui.theme.SyntaxAttrValue
import com.example.ui.theme.SyntaxBracket
import com.example.ui.theme.SyntaxComment
import com.example.ui.theme.SyntaxDoctype
import com.example.ui.theme.SyntaxTag

class HtmlSyntaxVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(highlightHtml(text.text), OffsetMapping.Identity)
    }
}

fun highlightHtml(source: String): AnnotatedString {
    return buildAnnotatedString {
        append(source)
        val n = source.length
        var i = 0

        while (i < n) {
            if (source[i] == '<') {
                if (source.startsWith("<!--", i)) {
                    val end = source.indexOf("-->", i + 4)
                    val stop = if (end == -1) n else end + 3
                    addStyle(
                        SpanStyle(color = SyntaxComment, fontStyle = FontStyle.Italic),
                        i,
                        stop
                    )
                    i = stop
                    continue
                }

                if (source.startsWith("<!DOCTYPE", i, ignoreCase = true)) {
                    val end = source.indexOf('>', i)
                    val stop = if (end == -1) n else end + 1
                    addStyle(
                        SpanStyle(color = SyntaxDoctype, fontWeight = FontWeight.SemiBold),
                        i,
                        stop
                    )
                    i = stop
                    continue
                }

                val isClosing = i + 1 < n && source[i + 1] == '/'
                val bracketEnd = if (isClosing) i + 2 else i + 1
                addStyle(SpanStyle(color = SyntaxBracket), i, minOf(n, bracketEnd))

                var j = bracketEnd
                while (j < n && (source[j].isLetterOrDigit() || source[j] == '-' || source[j] == '_')) {
                    j++
                }
                if (j > bracketEnd) {
                    addStyle(
                        SpanStyle(color = SyntaxTag, fontWeight = FontWeight.SemiBold),
                        bracketEnd,
                        j
                    )
                }

                // Highlight attributes until '>' or '<'
                while (j < n && source[j] != '>' && source[j] != '<') {
                    val c = source[j]
                    if (c == '"' || c == '\'') {
                        val quote = c
                        val startQ = j
                        j++
                        while (j < n && source[j] != quote && source[j] != '\n') {
                            j++
                        }
                        val endQ = if (j < n && source[j] == quote) j + 1 else j
                        addStyle(SpanStyle(color = SyntaxAttrValue), startQ, endQ)
                        j = endQ
                    } else if (c.isLetter() || c == '-' || c == '_') {
                        val startAttr = j
                        while (j < n && (source[j].isLetterOrDigit() || source[j] == '-' || source[j] == '_')) {
                            j++
                        }
                        addStyle(SpanStyle(color = SyntaxAttrName), startAttr, j)
                    } else {
                        if (c == '=' || c == '/') {
                            addStyle(SpanStyle(color = SyntaxBracket), j, j + 1)
                        }
                        j++
                    }
                }

                if (j < n && source[j] == '>') {
                    addStyle(SpanStyle(color = SyntaxBracket), j, j + 1)
                    i = j + 1
                } else {
                    i = maxOf(i + 1, j)
                }
            } else {
                i++
            }
        }
    }
}
