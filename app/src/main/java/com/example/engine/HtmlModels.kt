package com.example.engine

enum class Severity {
    ERROR,
    WARNING,
    TIP
}

enum class IssueCategory(val label: String) {
    SPACING("Spasi Tag"),
    QUOTES("Tanda Kutip"),
    BRACKETS("Kurung Sudut"),
    CLOSING_TAG("Tag Penutup"),
    NESTING("Urutan Tag"),
    ATTRIBUTES("Atribut"),
    STRUCTURE("Struktur HTML")
}

sealed interface FixOperation {
    data class ReplaceRange(
        val startOffset: Int,
        val endOffset: Int,
        val replacement: String
    ) : FixOperation

    data class InsertAt(
        val offset: Int,
        val text: String
    ) : FixOperation
}

data class HtmlIssue(
    val id: String,
    val line: Int,
    val column: Int,
    val severity: Severity,
    val category: IssueCategory,
    val title: String,
    val explanation: String,
    val howBrowserReadsIt: String,
    val badSnippet: String,
    val fixedSnippet: String,
    val fixOperation: FixOperation? = null
) {
    val canAutoFix: Boolean get() = fixOperation != null
}

data class HtmlAttr(
    val name: String,
    val value: String?
)

sealed interface HtmlToken {
    val line: Int

    data class Doctype(
        val raw: String,
        override val line: Int
    ) : HtmlToken

    data class OpenTag(
        val name: String,
        val raw: String,
        val attributes: List<HtmlAttr>,
        val selfClosing: Boolean,
        override val line: Int,
        val startOffset: Int,
        val endOffset: Int
    ) : HtmlToken

    data class CloseTag(
        val name: String,
        val raw: String,
        override val line: Int,
        val startOffset: Int,
        val endOffset: Int
    ) : HtmlToken

    data class Text(
        val content: String,
        override val line: Int
    ) : HtmlToken

    data class Comment(
        val content: String,
        override val line: Int
    ) : HtmlToken

    data class BrokenTag(
        val raw: String,
        val reason: String,
        override val line: Int
    ) : HtmlToken
}

data class DomNode(
    val tagName: String,
    val attrsSummary: String = "",
    val textPreview: String = "",
    val children: List<DomNode> = emptyList(),
    val line: Int = 1,
    val hasError: Boolean = false
)

data class HtmlAnalysisResult(
    val tokens: List<HtmlToken>,
    val issues: List<HtmlIssue>,
    val domRoots: List<DomNode>
) {
    val errorCount: Int get() = issues.count { it.severity == Severity.ERROR }
    val warningCount: Int get() = issues.count { it.severity == Severity.WARNING }
    val tipCount: Int get() = issues.count { it.severity == Severity.TIP }
    val fixableCount: Int get() = issues.count { it.canAutoFix }
    val isClean: Boolean get() = issues.none { it.severity != Severity.TIP }
}
