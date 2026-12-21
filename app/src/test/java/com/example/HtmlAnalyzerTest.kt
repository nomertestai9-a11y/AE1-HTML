package com.example

import com.example.data.LearningContent
import com.example.engine.HtmlAnalyzer
import com.example.engine.IssueCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HtmlAnalyzerTest {

    @Test
    fun detectsAndFixesSpaceAfterOpenBracket() {
        val bad = "< head><title>Tes</title></head>"
        val result = HtmlAnalyzer.analyze(bad)
        assertTrue(result.issues.any { it.category == IssueCategory.SPACING && it.title.contains("< head>") })

        val fixed = HtmlAnalyzer.applyAllFixes(bad)
        assertTrue(fixed.startsWith("<head>"))
        assertEquals(0, HtmlAnalyzer.analyze(fixed).errorCount)
    }

    @Test
    fun detectsAndFixesTrailingSpaceInHeadTag() {
        val bad = "<!DOCTYPE html>\n<html>\n<head >\n  <title>Web</title>\n</head>\n<body><p>Halo</p></body>\n</html>"
        val result = HtmlAnalyzer.analyze(bad)
        assertTrue(result.issues.any { it.category == IssueCategory.SPACING && it.title.contains("<head >") })

        val fixed = HtmlAnalyzer.applyAllFixes(bad)
        val after = HtmlAnalyzer.analyze(fixed)
        assertTrue(after.isClean)
    }

    @Test
    fun detectsAndFixesMissingSpaceBetweenAttributes() {
        val bad = "<a href=\"https://example.com\"target=\"_blank\">Link</a>"
        val result = HtmlAnalyzer.analyze(bad)
        assertTrue(result.issues.any { it.category == IssueCategory.SPACING })

        val fixed = HtmlAnalyzer.applyAllFixes(bad)
        assertTrue(fixed.contains("\" target=\""))
        assertEquals(0, HtmlAnalyzer.analyze(fixed).errorCount)
    }

    @Test
    fun detectsAndFixesUnclosedQuoteBeforeClosingBracket() {
        val bad = "<p class=\"merah>Halo</p>"
        val result = HtmlAnalyzer.analyze(bad)
        assertTrue(result.issues.any { it.category == IssueCategory.QUOTES })

        val fixed = HtmlAnalyzer.applyAllFixes(bad)
        assertTrue(fixed.contains("class=\"merah\""))
        assertEquals(0, HtmlAnalyzer.analyze(fixed).errorCount)
    }

    @Test
    fun detectsAndFixesForgottenSlashInClosingTag() {
        val bad = "<h1>Judul<h1>"
        val result = HtmlAnalyzer.analyze(bad)
        assertTrue(result.issues.any { it.category == IssueCategory.CLOSING_TAG })

        val fixed = HtmlAnalyzer.applyAllFixes(bad)
        assertEquals("<h1>Judul</h1>", fixed)
        assertTrue(HtmlAnalyzer.analyze(fixed).isClean)
    }

    @Test
    fun detectsAndFixesWrongNestingOrder() {
        val bad = "<b><i>Teks</b></i>"
        val result = HtmlAnalyzer.analyze(bad)
        assertTrue(result.issues.any { it.category == IssueCategory.NESTING || it.category == IssueCategory.CLOSING_TAG })

        val fixed = HtmlAnalyzer.applyAllFixes(bad)
        assertEquals(0, HtmlAnalyzer.analyze(fixed).errorCount)
    }

    @Test
    fun brokenPracticeTemplateCanBeAutoFixedCleanly() {
        val broken = LearningContent.playgroundTemplates.first { it.isBrokenDemo }.code
        val before = HtmlAnalyzer.analyze(broken)
        assertTrue("Expected issues in broken demo", before.issues.size >= 4)

        val fixed = HtmlAnalyzer.applyAllFixes(broken)
        val after = HtmlAnalyzer.analyze(fixed)
        assertEquals("Expected zero errors after auto-fix, remaining: ${after.issues}", 0, after.errorCount)
        assertEquals("Expected zero warnings after auto-fix, remaining: ${after.issues}", 0, after.warningCount)
    }

    @Test
    fun validDefaultPlaygroundCodeIsClean() {
        val result = HtmlAnalyzer.analyze(LearningContent.defaultPlaygroundCode)
        assertTrue("Expected default code to be clean, got: ${result.issues}", result.isClean)
    }
}
