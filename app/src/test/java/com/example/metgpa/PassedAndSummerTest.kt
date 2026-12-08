package com.example.metgpa

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PassedAndSummerTest {
    private fun c(code: String, term: String, score: Int?) =
        Course(code = code, name = code, creditHours = creditHoursOf(code), termId = term, score = score)

    private fun codes(term: String, courses: List<Course>) =
        registrationItems(term, courses, CourseCatalog.all()).map { it.code }

    @Test
    fun passedThenFailedOnRetakeIsNotPassed() {
        val l = listOf(c("CS 111", "L1-T1", 70), c("CS 111", "L1-T2", 40))
        assertFalse("CS 111" in passedCodes(l))
    }

    @Test
    fun failedThenPassedOnRetakeIsPassed() {
        val l = listOf(c("CS 111", "L1-T1", 40), c("CS 111", "L1-T2", 70))
        assertTrue("CS 111" in passedCodes(l))
    }

    @Test
    fun failedThenPassedPrerequisiteUnlocksDependent() {
        val l = listOf(c("CS 111", "L1-T1", 40), c("CS 111", "L1-T2", 70))
        val item = registrationItems("L1-T2", l, CourseCatalog.all()).first { it.code == "CS 123" }
        assertFalse(item.isLocked)
    }

    @Test
    fun summerOffersFailedButNotPassedCourses() {
        val l = listOf(c("CS 111", "L1-T1", 40), c("CS 112", "L1-T1", 90))
        val offered = codes("L1-S", l)
        assertTrue("CS 111" in offered)
        assertFalse("CS 112" in offered)
    }

    @Test
    fun summerStillOffersTwoHourCoursesNotYetPassed() {
        val l = listOf(c("HU 115", "L1-T1", 90))
        val offered = codes("L1-S", l)
        assertFalse("HU 115" in offered)
        assertTrue("HU 116" in offered)
    }

    @Test
    fun dependentOfAFailedRetakeIsLockedAgain() {
        // نجح في CS 111 ثم رسب في الإعادة: CS 123 لازم تتقفل
        val l = listOf(c("CS 111", "L1-T1", 70), c("CS 111", "L1-T2", 40))
        val item = registrationItems("L1-T2", l, CourseCatalog.all()).first { it.code == "CS 123" }
        assertTrue(item.isLocked)
    }
}