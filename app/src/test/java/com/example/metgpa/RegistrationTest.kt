package com.example.metgpa

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.Assert.assertEquals

class RegistrationTest {

    @Test
    fun regularTermShowsCurrentTermCourses() {
        val items = registrationItems("L1-T2", emptyList(), CourseCatalog.all())
        assertTrue(items.any { it.code == "CS 123" })
        assertTrue(items.any { it.code == "BS 122" })
        assertFalse(items.any { it.code == "CS 111" })
    }

    @Test
    fun twoHourCoursesAreOpenToEveryoneInRegularTerm() {
        val items = registrationItems("L1-T2", emptyList(), CourseCatalog.all())
        assertTrue(items.any { it.code == "HU 215" })
        assertTrue(items.filter { creditHoursOf(it.code) == 2 }.none { it.isLocked })
    }

    @Test
    fun firstTermOfFirstYearShowsOnlyFirstTermCourses() {
        val items = registrationItems("L1-T1", emptyList(), CourseCatalog.all())
        assertTrue(items.isNotEmpty())
        assertTrue(items.all { it.termId == "L1-T1" })
        assertFalse(items.any { it.code == "HU 215" })
    }

    @Test
    fun passedCourseIsHiddenInRegularTerm() {
        val courses = listOf(Course("CS 123", "مقدمة في قواعد البيانات", 3, "L1-T2", 60))
        val items = registrationItems("L1-T2", courses, CourseCatalog.all())
        assertFalse(items.any { it.code == "CS 123" })
    }

    @Test
    fun failedEarlierCourseAppearsInMainListAsRetake() {
        // المادة اللي رسب فيها بتظهر في القايمة الرئيسية للفصل اللي بعده، وعليها علامة إعادة
        val courses = listOf(Course("CS 111", "مقدمة في الحاسبات", 3, "L1-T1", 40))
        val main = registrationItems("L1-T2", courses, CourseCatalog.all())
        assertTrue(main.any { it.code == "CS 111" && it.isRetake })
        // وما بتتكررش في نتايج البحث
        val found = registrationSearch("L1-T2", courses, "مقدمة في الحاسبات")
        assertFalse(found.any { it.code == "CS 111" })
    }

    @Test
    fun summerShowsFailedCoursesAndTwoHourCoursesButNotPassedOnes() {
        val courses = listOf(
            Course("CS 111", "مقدمة في الحاسبات", 3, "L1-T1", 40),
            Course("CS 112", "برمجة الحاسبات", 3, "L1-T1", 60)
        )
        val items = registrationItems("L1-S", courses, CourseCatalog.all())
        assertTrue(items.any { it.code == "CS 111" })   // راسب فيها
        assertFalse(items.any { it.code == "CS 112" })  // ناجح فيها
        assertTrue(items.any { it.code == "HU 115" })   // مادة ساعتين
        assertFalse(items.any { it.code == "BS 113" })
    }

    @Test
    fun dependentCourseLockedUntilPrerequisitePassed() {
        val items = registrationItems("L2-T1", emptyList(), CourseCatalog.all())
        assertTrue(items.first { it.code == "CS 213" }.isLocked)
    }

    @Test
    fun dependentCourseOpensAfterPrerequisitePassed() {
        val courses = listOf(Course("CS 112", "برمجة الحاسبات", 3, "L1-T1", 60))
        val items = registrationItems("L2-T1", courses, CourseCatalog.all())
        assertFalse(items.first { it.code == "CS 213" }.isLocked)
    }
    @Test
    fun regularMaxHoursFollowsGpa() {
        assertEquals(12, regularMaxHours(listOf(Course("CS 111", "x", 3, "L1-T1", 40)), "L2-T1"))
        assertEquals(15, regularMaxHours(listOf(Course("CS 111", "x", 3, "L1-T1", 55)), "L2-T1"))
        assertEquals(18, regularMaxHours(listOf(Course("CS 111", "x", 3, "L1-T1", 72)), "L2-T1"))
        assertEquals(21, regularMaxHours(listOf(Course("CS 111", "x", 3, "L1-T1", 96)), "L2-T1"))
    }

    @Test
    fun firstTermOfFirstYearIsAlways16() {
        assertEquals(16, regularMaxHours(emptyList(), "L1-T1"))
    }

    @Test
    fun firstTermOfFirstYearSearchHasNoLockOrWarning() {
        val found = registrationSearch("L1-T1", emptyList(), "إدارة الأعمال")
        assertTrue(found.any { it.code == "HU 215" && !it.outsideTerm && !it.isLocked })
    }
}