package com.example

import com.example.data.LearningContent
import com.example.engine.HtmlAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumTest {

    @Test
    fun curriculumHasExactly100OrderedLessonsAcross10Chapters() {
        val lessons = LearningContent.lessons
        assertEquals(100, lessons.size)
        assertEquals(10, LearningContent.chapters.size)

        val numbers = lessons.map { it.number }
        assertEquals((1..100).toList(), numbers)

        val uniqueIds = lessons.map { it.id }.toSet()
        assertEquals(100, uniqueIds.size)

        lessons.forEach { lesson ->
            assertTrue("Chapter out of bounds for ${lesson.id}", lesson.chapter in 1..10)
            assertTrue("Blank title for ${lesson.id}", lesson.title.isNotBlank())
            assertTrue("Blank concept for ${lesson.id}", lesson.conceptSummary.isNotBlank())
            assertTrue("Blank starterCode for ${lesson.id}", lesson.starterCode.isNotBlank())
            assertTrue("No requirements for ${lesson.id}", lesson.requirements.isNotEmpty())
            // Verify analyzer runs cleanly on every starter code
            HtmlAnalyzer.analyze(lesson.starterCode)
        }
    }

    @Test
    fun sequentialLockingUnlocksNextLessonOnlyAfterCompletingPrevious() {
        val emptyProgress = emptySet<String>()
        assertTrue(LearningContent.isLessonUnlocked(1, emptyProgress))
        assertFalse(LearningContent.isLessonUnlocked(2, emptyProgress))
        assertFalse(LearningContent.isLessonUnlocked(100, emptyProgress))
        assertEquals(1, LearningContent.getNextFrontierLesson(emptyProgress).number)

        val afterLesson1 = setOf("lesson_001")
        assertTrue(LearningContent.isLessonUnlocked(1, afterLesson1))
        assertTrue(LearningContent.isLessonUnlocked(2, afterLesson1))
        assertFalse(LearningContent.isLessonUnlocked(3, afterLesson1))
        assertEquals(2, LearningContent.getNextFrontierLesson(afterLesson1).number)

        val afterLesson2 = setOf("lesson_001", "lesson_002")
        assertTrue(LearningContent.isLessonUnlocked(3, afterLesson2))
        assertFalse(LearningContent.isLessonUnlocked(4, afterLesson2))
        assertEquals(3, LearningContent.getNextFrontierLesson(afterLesson2).number)
    }

    @Test
    fun openingLessonsAndChapterCountsRemainPermanentlyFixed() {
        val lessons = LearningContent.lessons
        for (chapter in 1..10) {
            assertEquals(
                "Chapter $chapter should always have 10 lessons",
                10,
                lessons.count { it.chapter == chapter }
            )
        }

        val expectedOpening = listOf(
            "lesson_001" to "Anatomi Tag HTML",
            "lesson_002" to "Rahasia <head> vs <body>",
            "lesson_003" to "Deklarasi <!DOCTYPE html>",
            "lesson_004" to "Judul Tab dengan <title>",
            "lesson_005" to "Atribut Bahasa <html lang=\"id\">",
            "lesson_006" to "Karakter UTF-8 dengan <meta>",
            "lesson_007" to "Komentar Kode <!-- ... -->",
            "lesson_008" to "Pindah Baris dengan <br>"
        )
        expectedOpening.forEachIndexed { idx, (expectedId, expectedTitle) ->
            val lesson = lessons[idx]
            assertEquals(idx + 1, lesson.number)
            assertEquals(expectedId, lesson.id)
            assertEquals(expectedTitle, lesson.title)
        }
    }
}
