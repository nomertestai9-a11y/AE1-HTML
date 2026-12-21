package com.example.data

import com.example.engine.DomNode
import com.example.engine.HtmlAnalysisResult
import com.example.engine.HtmlToken
import com.example.engine.IssueCategory

data class LessonChapter(
    val number: Int,
    val title: String,
    val shortTitle: String,
    val description: String
)

data class LessonRequirement(
    val id: String,
    val label: String,
    val check: (source: String, analysis: HtmlAnalysisResult) -> Boolean
)

data class HtmlLesson(
    val id: String,
    val number: Int,
    val chapter: Int,
    val title: String,
    val subtitle: String,
    val durationLabel: String,
    val conceptSummary: String,
    val howSystemReadsIt: String,
    val watchOutTip: String,
    val starterCode: String,
    val hint: String,
    val requirements: List<LessonRequirement>
)

data class PitfallItem(
    val id: String,
    val number: Int,
    val title: String,
    val category: IssueCategory,
    val summary: String,
    val whySystemFails: String,
    val badCode: String,
    val goodCode: String,
    val ruleShortcut: String
)

data class PlaygroundTemplate(
    val id: String,
    val title: String,
    val description: String,
    val isBrokenDemo: Boolean = false,
    val code: String
)

internal object LessonRequirementHelpers {

    fun cleanSyntax(label: String = "Tidak ada kesalahan sintaks HTML"): LessonRequirement =
        LessonRequirement("clean_syntax", label) { _, res -> res.isClean }

    fun tagPair(tag: String, label: String = "Gunakan tag pembuka & penutup <$tag>...</$tag>"): LessonRequirement =
        LessonRequirement("pair_$tag", label) { _, res -> hasClosedPair(res, tag) }

    fun anyTagPair(vararg tags: String, label: String): LessonRequirement =
        LessonRequirement("any_pair_${tags.joinToString("_")}", label) { _, res ->
            tags.any { hasClosedPair(res, it) }
        }

    fun voidTag(tag: String, label: String = "Gunakan tag tunggal <$tag>"): LessonRequirement =
        LessonRequirement("void_$tag", label) { _, res ->
            res.tokens.any { it is HtmlToken.OpenTag && it.name == tag } &&
                res.tokens.none { it is HtmlToken.CloseTag && it.name == tag }
        }

    fun tagWithAttr(
        tag: String,
        attr: String,
        expectedValuePrefix: String? = null,
        label: String = "Tag <$tag> memiliki atribut $attr"
    ): LessonRequirement =
        LessonRequirement("attr_${tag}_$attr", label) { _, res ->
            res.tokens.filterIsInstance<HtmlToken.OpenTag>().any { open ->
                open.name == tag && open.attributes.any { a ->
                    a.name.equals(attr, ignoreCase = true) &&
                        !a.value.isNullOrBlank() &&
                        (expectedValuePrefix == null || a.value.startsWith(expectedValuePrefix, ignoreCase = true))
                }
            }
        }

    fun tagInside(parent: String, child: String, label: String = "Letakkan <$child> di dalam <$parent>"): LessonRequirement =
        LessonRequirement("inside_${parent}_$child", label) { _, res ->
            hasNodeInside(res.domRoots, parent, child, false)
        }

    fun tagCountAtLeast(tag: String, minCount: Int, label: String = "Minimal $minCount tag <$tag>"): LessonRequirement =
        LessonRequirement("count_${tag}_$minCount", label) { _, res ->
            res.tokens.count { it is HtmlToken.OpenTag && it.name == tag } >= minCount
        }

    fun hasDoctype(label: String = "Awali dokumen dengan <!DOCTYPE html>"): LessonRequirement =
        LessonRequirement("has_doctype", label) { _, res ->
            res.tokens.any { it is HtmlToken.Doctype }
        }

    fun hasComment(label: String = "Tambahkan komentar HTML <!-- ... -->"): LessonRequirement =
        LessonRequirement("has_comment", label) { _, res ->
            res.tokens.any { it is HtmlToken.Comment && it.content.isNotBlank() }
        }

    fun regexMatch(id: String, pattern: String, label: String): LessonRequirement {
        val regex = Regex(pattern, setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        return LessonRequirement(id, label) { source, _ -> regex.containsMatchIn(source) }
    }

    fun hasClosedPair(res: HtmlAnalysisResult, tagName: String): Boolean {
        val hasOpen = res.tokens.any { it is HtmlToken.OpenTag && it.name == tagName }
        val hasClose = res.tokens.any { it is HtmlToken.CloseTag && it.name == tagName }
        return hasOpen && hasClose
    }

    private fun hasNodeInside(
        nodes: List<DomNode>,
        parentTag: String,
        childTag: String,
        insideParent: Boolean
    ): Boolean {
        for (node in nodes) {
            if (insideParent && node.tagName == childTag) return true
            if (hasNodeInside(node.children, parentTag, childTag, insideParent || node.tagName == parentTag)) {
                return true
            }
        }
        return false
    }
}
