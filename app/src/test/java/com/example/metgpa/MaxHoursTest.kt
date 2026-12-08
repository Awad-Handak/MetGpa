package com.example.metgpa

import org.junit.Assert.assertEquals
import org.junit.Test

class MaxHoursTest {

    private fun course(code: String, term: String, score: Int?, hours: Int = 3) =
        Course(code = code, name = code, creditHours = hours, termId = term, score = score)

    // ---------- حد الساعات حسب المعدل ----------

    @Test
    fun gpaTiersMatchTheRule() {
        assertEquals(12, maxHoursForGpa(0.0))
        assertEquals(12, maxHoursForGpa(0.99))
        assertEquals(15, maxHoursForGpa(1.0))
        assertEquals(15, maxHoursForGpa(1.99))
        assertEquals(18, maxHoursForGpa(2.0))
        assertEquals(18, maxHoursForGpa(2.99))
        assertEquals(21, maxHoursForGpa(3.0))
        assertEquals(21, maxHoursForGpa(4.0))
    }

    @Test
    fun firstTermHasNoGpaSoItGetsSixteenHours() {
        assertEquals(16, maxRegistrationHours(emptyList(), "L1-T1"))
    }

    @Test
    fun limitFollowsTheGpaBeforeTheTerm() {
        // 40 ← 0.0، 55 ← 1.5، 60 ← 2.0، 80 ← 3.0
        assertEquals(12, maxRegistrationHours(listOf(course("CS 111", "L1-T1", 40)), "L1-T2"))
        assertEquals(15, maxRegistrationHours(listOf(course("CS 111", "L1-T1", 55)), "L1-T2"))
        assertEquals(18, maxRegistrationHours(listOf(course("CS 111", "L1-T1", 60)), "L1-T2"))
        assertEquals(21, maxRegistrationHours(listOf(course("CS 111", "L1-T1", 80)), "L1-T2"))
    }

    @Test
    fun gradesInTheCurrentTermDoNotChangeTheLimit() {
        val courses = listOf(
            course("CS 111", "L1-T1", 40),
            course("CS 123", "L1-T2", 96)
        )
        assertEquals(12, maxRegistrationHours(courses, "L1-T2"))
    }

    @Test
    fun summerLimitIsSixBelowThreeAndNineFromThree() {
        assertEquals(6, maxRegistrationHours(listOf(course("CS 111", "L1-T1", 76)), "L1-S"))
        assertEquals(9, maxRegistrationHours(listOf(course("CS 111", "L1-T1", 80)), "L1-S"))
    }

    @Test
    fun termHoursCountsOnlyThatTerm() {
        val courses = listOf(
            course("CS 111", "L1-T1", 70),
            course("CS 123", "L1-T2", null),
            course("HU 126", "L1-T2", null, hours = 2)
        )
        assertEquals(5, termHours(courses, "L1-T2"))
        assertEquals(0, termHours(courses, "L2-T1"))
    }
}