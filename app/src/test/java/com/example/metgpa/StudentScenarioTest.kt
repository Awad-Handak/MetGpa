package com.example.metgpa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// سيناريو طالب تجريبي (بيانات مش حقيقية) بيغطي الحساب كله من أول فصل لحد الصيفي
class StudentScenarioTest {

    private fun c(code: String, term: String, score: Int?) =
        Course(code = code, name = code, creditHours = creditHoursOf(code), termId = term, score = score)

    // الفصل الأول: 4 مواد ب 3 ساعات + مادتين ب ساعتين = 16 ساعة
    private val firstTerm = listOf(
        c("CS 111", "L1-T1", 80),  // 3.0
        c("CS 112", "L1-T1", 70),  // 2.4
        c("BS 113", "L1-T1", 60),  // 2.0
        c("BS 114", "L1-T1", 55),  // 1.5
        c("HU 115", "L1-T1", 90),  // 3.4 (ساعتين)
        c("HU 116", "L1-T1", 50)   // 1.0 (ساعتين)
    )

    @Test
    fun firstTermGpaIsTruncated() {
        // (9 + 7.2 + 6 + 4.5 + 6.8 + 2) / 16 = 2.21875 ← 2.21
        assertEquals(2.21, termGpa(firstTerm, "L1-T1"), 0.0)
        assertEquals(2.21, cumulativeGpa(firstTerm), 0.0)
        assertEquals(16, earnedHours(firstTerm))
    }

    @Test
    fun firstTermHasSixteenHoursLimit() {
        assertEquals(16, maxRegistrationHours(emptyList(), "L1-T1"))
    }

    @Test
    fun secondTermLimitFollowsFirstTermGpa() {
        assertEquals(18, maxRegistrationHours(firstTerm, "L1-T2")) // معدل 2.21
        assertEquals(6, maxRegistrationHours(firstTerm, "L1-S"))   // أقل من 3
    }

    @Test
    fun failedAndRetakenCourseUsesLastAttempt() {
        val l = firstTerm + listOf(c("CS 111", "L1-T2", 40))  // رسب في الإعادة
        // CS 111 بقت 0.0 بدل 3.0: (0 + 7.2 + 6 + 4.5 + 6.8 + 2) / 16 = 1.65625 ← 1.65
        assertEquals(1.65, cumulativeGpa(l), 0.0)
        assertEquals(13, earnedHours(l))
        assertEquals(15, maxRegistrationHours(l, "L2-T1")) // معدل 1.65
    }

    @Test
    fun failedCourseComesBackAsRetakeAndLocksItsDependent() {
        // رسب في CS 111 في الفصل الأول: بترجع للإعادة، وCS 123 (متطلبها CS 111) مقفولة
        val l = firstTerm.map { if (it.code == "CS 111") c("CS 111", "L1-T1", 40) else it }
        val items = registrationItems("L1-T2", l, CourseCatalog.all()).associateBy { it.code }
        assertTrue(items.getValue("CS 111").isRetake)
        assertTrue(items.getValue("CS 123").isLocked)
        assertFalse(items.containsKey("CS 112")) // ناجح فيها
    }

    @Test
    fun levelFollowsEarnedHours() {
        assertEquals(1, levelFromEarnedHours(earnedHours(firstTerm)))
    }

    @Test
    fun scoreBoundaries() {
        assertEquals(1.0, scoreToPoints(50), 0.0)
        assertEquals(0.0, scoreToPoints(49), 0.0)
        assertEquals(4.0, scoreToPoints(96), 0.0)
        assertEquals(3.7, scoreToPoints(95), 0.0)
    }
}