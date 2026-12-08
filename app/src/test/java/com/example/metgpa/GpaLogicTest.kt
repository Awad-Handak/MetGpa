package com.example.metgpa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GpaLogicTest {

    @Test
    fun scoreMapsToPoints() {
        assertEquals(4.0, scoreToPoints(96), 0.001)
        assertEquals(1.0, scoreToPoints(50), 0.001)
        assertEquals(0.0, scoreToPoints(49), 0.001)
    }

    @Test
    fun ungradedCoursesAreIgnored() {
        val courses = listOf(
            Course("CS 111", "مقدمة", 3, "L1-T1", score = 96),
            Course("CS 112", "برمجة", 3, "L1-T2", score = null)
        )
        assertEquals(4.0, cumulativeGpa(courses), 0.001)
    }

    @Test
    fun retakeOnlyWhenGpaIsLow() {
        val good = listOf(Course("CS 111", "مقدمة", 3, "L1-T1", score = 96))
        assertTrue(retakeSuggestions(good).isEmpty())

        val low = listOf(
            Course("BS 114", "تفاضل", 3, "L1-T1", score = 55),
            Course("CS 111", "مقدمة", 3, "L1-T1", score = 40)
        )
        val suggestions = retakeSuggestions(low)
        assertEquals(1, suggestions.size)
        assertEquals("BS 114", suggestions[0].code)
    }

    @Test
    fun threeHourSuggestionsOnlyWhenTooManyTwoHourCourses() {
        val available = listOf(Course("CS 213", "وسائط", 3, "L2-T1"))

        val fewTwoHour = listOf(
            Course("HU 115", "إنجليزي", 2, "L2-T1"),
            Course("HU 126", "حقوق", 2, "L2-T1")
        )
        assertTrue(threeHourSuggestions(fewTwoHour, available).isEmpty())

        val manyTwoHour = fewTwoHour + Course("BS 125", "رياضة", 2, "L2-T1")
        assertEquals(1, threeHourSuggestions(manyTwoHour, available).size)
    }
}