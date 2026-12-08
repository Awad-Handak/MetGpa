package com.example.metgpa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RetakeTest {
    private fun c(code: String, term: String, score: Int?) =
        Course(code = code, name = code, creditHours = creditHoursOf(code), termId = term, score = score)

    private fun items(term: String, courses: List<Course>) =
        registrationItems(term, courses, CourseCatalog.all())

    @Test
    fun failedCourseAppearsNextTermAsRetakeAtTheTop() {
        val l = listOf(c("CS 111", "L1-T1", 40))
        val list = items("L1-T2", l)
        val item = list.first { it.code == "CS 111" }
        assertTrue(item.isRetake)
        assertEquals("CS 111", list.first().code)
    }

    @Test
    fun scoreFortyNineIsRetakeButFiftyIsNot() {
        assertTrue(items("L1-T2", listOf(c("CS 111", "L1-T1", 49))).any { it.code == "CS 111" })
        assertFalse(items("L1-T2", listOf(c("CS 111", "L1-T1", 50))).any { it.code == "CS 111" })
    }

    @Test
    fun retakeStaysAvailableInLaterTerms() {
        val l = listOf(c("CS 111", "L1-T1", 40), c("CS 123", "L1-T2", 70))
        assertTrue(items("L2-T1", l).any { it.code == "CS 111" && it.isRetake })
    }

    @Test
    fun passedOnRetakeNoLongerAppears() {
        val l = listOf(c("CS 111", "L1-T1", 40), c("CS 111", "L1-T2", 70))
        assertFalse(items("L2-T1", l).any { it.code == "CS 111" })
    }

    @Test
    fun retakeAlreadyRegisteredWithoutScoreIsNotOfferedAgain() {
        val l = listOf(c("CS 111", "L1-T1", 40), c("CS 111", "L1-T2", null))
        assertFalse(items("L1-T2", l).any { it.code == "CS 111" })
    }

    @Test
    fun failedAfterPassingCountsAsRetake() {
        val l = listOf(c("CS 111", "L1-T1", 70), c("CS 111", "L1-T2", 40))
        assertTrue(items("L2-T1", l).any { it.code == "CS 111" && it.isRetake })
    }

    @Test
    fun retakeWithFailedPrerequisiteIsLocked() {
        val l = listOf(c("CS 111", "L1-T1", 40), c("CS 123", "L1-T2", 30))
        val item = items("L2-T1", l).first { it.code == "CS 123" }
        assertTrue(item.isRetake); assertTrue(item.isLocked)
    }

    @Test
    fun summerMarksFailedCoursesAsRetake() {
        val l = listOf(c("CS 111", "L1-T1", 40), c("CS 112", "L1-T1", 90))
        val list = items("L1-S", l)
        assertTrue(list.first { it.code == "CS 111" }.isRetake)
        assertFalse(list.any { it.code == "CS 112" })
    }

    @Test
    fun firstTermHasNoRetakes() {
        assertTrue(items("L1-T1", emptyList()).none { it.isRetake })
    }
}