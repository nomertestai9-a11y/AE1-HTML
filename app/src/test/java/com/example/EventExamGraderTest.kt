package com.example

import com.example.data.event.EventExamData
import com.example.data.event.formatCountdownMillis
import com.example.data.event.formatDurationSeconds
import org.junit.Assert.assertEquals
import org.junit.Test

class EventExamGraderTest {

    @Test
    fun brokenHtmlScoresZeroOfTwenty() {
        val result = EventExamData.gradeBab1Exam(EventExamData.BAB1_BROKEN_HTML)
        val passedNames = result.checks.filter { it.passed }.map { "#${it.number} ${it.title}" }
        assertEquals("Expected 0 passed on broken starter code, got: $passedNames", 0, result.fixedCount)
        assertEquals(0, result.score)
        assertEquals(20, result.totalBugs)
    }

    @Test
    fun referenceHtmlScoresPerfectTwentyOfTwenty() {
        val result = EventExamData.gradeBab1Exam(EventExamData.BAB1_REFERENCE_HTML)
        val failedNames = result.checks.filter { !it.passed }.map { "#${it.number} ${it.title}" }
        assertEquals("Expected 20 passed on reference code, failed: $failedNames", 20, result.fixedCount)
        assertEquals(100, result.score)
    }

    @Test
    fun formattersProduceCleanIndonesianTimeLabels() {
        assertEquals("03m 05d", formatDurationSeconds(185L))
        assertEquals("1j 02m 03d", formatDurationSeconds(3723L))
        assertEquals("01:05:10", formatCountdownMillis((3600 + 300 + 10) * 1000L))
        assertEquals("2h 01:00:00", formatCountdownMillis((2 * 86400 + 3600) * 1000L))
    }
}
