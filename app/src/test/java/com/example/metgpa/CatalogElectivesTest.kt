package com.example.metgpa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogElectivesTest {

    private fun course(code: String, term: String, score: Int?, hours: Int = 3) =
        Course(code = code, name = code, creditHours = hours, termId = term, score = score)

    // طالب نجح في كل مواد المستوى الأول والتاني
    private fun passedLevelsOneAndTwo(): List<Course> =
        COURSE_TERMS.filterValues { it.startsWith("L1") || it.startsWith("L2") }
            .map { (code, term) -> course(code, term, 70, creditHoursOf(code)) }

    private fun codesOf(items: List<RegistrationItem>) = items.map { it.code }

    // ---------- الكتالوج والخريطة ----------

    @Test
    fun levelOfTermReadsTheLevel() {
        assertEquals(1, levelOfTerm("L1-T1"))
        assertEquals(3, levelOfTerm("L3-T2"))
        assertEquals(4, levelOfTerm("L4-S"))
        assertEquals(null, levelOfTerm("X"))
    }

    @Test
    fun everyCodeInTheMapDataExistsInTheCatalog() {
        val catalogCodes = CourseCatalog.all().map { it.code }.toSet()
        val used = COURSE_TERMS.keys + ELECTIVE_LEVELS.keys +
                COURSE_PREREQUISITES.keys + COURSE_PREREQUISITES.values.flatten()
        assertTrue("missing from catalog: ${used - catalogCodes}", catalogCodes.containsAll(used))
    }

    @Test
    fun catalogHasNoDuplicatesAndAllTermsAreValid() {
        val codes = CourseCatalog.all().map { it.code }
        assertEquals(codes.size, codes.toSet().size)
        assertTrue(ALL_TERMS.containsAll(COURSE_TERMS.values))
    }

    @Test
    fun aPrerequisiteIsAlwaysInAnEarlierTerm() {
        for ((code, prereqs) in COURSE_PREREQUISITES) {
            val term = COURSE_TERMS[code] ?: continue
            for (p in prereqs) {
                val prereqTerm = COURSE_TERMS[p] ?: continue
                assertTrue(
                    "$p must come before $code",
                    ALL_TERMS.indexOf(prereqTerm) < ALL_TERMS.indexOf(term)
                )
            }
        }
    }

    // ---------- التسجيل في المستوى التالت والرابع ----------

    @Test
    fun levelThreeFirstTermShowsCoreThenElectives() {
        val items = registrationItems("L3-T1", passedLevelsOneAndTwo(), CourseCatalog.all())
        val codes = codesOf(items)
        assertEquals(listOf("CS 311", "CS 312", "CS 313", "CS 314"), codes.take(4))
        assertTrue(codes.containsAll(ELECTIVE_LEVELS.filterValues { it == 3 }.keys))
        assertFalse(codes.any { ELECTIVE_LEVELS[it] == 4 })
        // الاختياري كله بعد الإجباري
        val firstElective = items.indexOfFirst { it.isElective }
        assertTrue(items.drop(firstElective).all { it.isElective })
    }

    @Test
    fun electivesAreLockedUntilTheirPrerequisiteIsPassed() {
        val items = registrationItems("L3-T1", passedLevelsOneAndTwo(), CourseCatalog.all())
            .associateBy { it.code }
        assertFalse(items.getValue("CS 331").isLocked)
        assertFalse(items.getValue("CS 335").isLocked)
        assertTrue(items.getValue("CS 334").isLocked) // محتاج CS 322
        assertTrue(items.getValue("CS 338").isLocked) // محتاج CS 314
        assertFalse(items.getValue("CS 339").isLocked) // موضوعات مختارة من غير متطلب
    }

    @Test
    fun levelFourSecondTermShowsItsCoreAndLevelFourElectives() {
        val codes = codesOf(registrationItems("L4-T2", passedLevelsOneAndTwo(), CourseCatalog.all()))
        assertTrue(codes.containsAll(listOf("CS 421", "CS 422", "CS 423")))
        assertTrue(codes.containsAll(ELECTIVE_LEVELS.filterValues { it == 4 }.keys))
        assertFalse(codes.any { ELECTIVE_LEVELS[it] == 3 })
    }

    @Test
    fun electivesDoNotAppearInLevelTwoOrInSummer() {
        val courses = passedLevelsOneAndTwo()
        assertFalse(registrationItems("L2-T2", courses, CourseCatalog.all()).any { it.isElective })
        assertFalse(registrationItems("L3-S", courses, CourseCatalog.all()).any { it.isElective })
    }

    @Test
    fun graduationProjectNeedsItsPrerequisites() {
        val items = registrationItems("L4-T1", passedLevelsOneAndTwo(), CourseCatalog.all())
            .associateBy { it.code }
        assertTrue(items.getValue("CS 414").isLocked) // محتاج CS 313
        assertEquals(listOf("CS 313"), items.getValue("CS 414").missingPrereqs)
    }
}