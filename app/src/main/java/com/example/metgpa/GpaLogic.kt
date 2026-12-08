package com.example.metgpa

import kotlin.math.floor

data class Course(
    val code: String,
    val name: String,
    val creditHours: Int,
    val termId: String,
    val score: Int? = null,
    val isRetake: Boolean = false,
    val id: Int = 0
)

// كل الترمات بالترتيب، وكل ترم هو الفصل اللي اتسجلت فيه المادة
val ALL_TERMS = listOf(
    "L1-T1", "L1-T2", "L1-S",
    "L2-T1", "L2-T2", "L2-S",
    "L3-T1", "L3-T2", "L3-S",
    "L4-T1", "L4-T2", "L4-S"
)

const val PASS_SCORE = 50
const val MIN_GPA_FOR_SUGGESTIONS = 2.0
const val SUMMER_GPA_THRESHOLD = 3.0

// جدول الكلية، متأكد منه من ورقة النتيجة
private val gradeTable = listOf(
    96 to 4.0, 92 to 3.7, 88 to 3.4, 84 to 3.2, 80 to 3.0,
    76 to 2.8, 72 to 2.6, 68 to 2.4, 64 to 2.2, 60 to 2.0,
    55 to 1.5, 50 to 1.0
)

fun scoreToPoints(score: Int): Double {
    for ((minScore, points) in gradeTable) {
        if (score >= minScore) return points
    }
    return 0.0
}

// الكلية بتقطع الرقم بعد الفاصلة ولا تقربه
fun truncate2(value: Double): Double = floor(value * 100 + 1e-9) / 100

// آخر محاولة لكل مادة هي اللي بتتحسب
private fun countedAttempts(courses: List<Course>): List<Course> =
    courses.filter { it.score != null }
        .groupBy { it.code }
        .values
        .map { attempts -> attempts.maxBy { ALL_TERMS.indexOf(it.termId) } }

fun gpaOf(courses: List<Course>): Double {
    val counted = countedAttempts(courses)
    val totalHours = counted.sumOf { it.creditHours }
    if (totalHours == 0) return 0.0
    val totalPoints = counted.sumOf { scoreToPoints(it.score ?: 0) * it.creditHours }
    return truncate2(totalPoints / totalHours)
}

fun cumulativeGpa(courses: List<Course>): Double = gpaOf(courses)

// المعدل الفصلي بيتحسب على المحاولات اللي اتعملت في الترم ده بس
fun termGpa(courses: List<Course>, termId: String): Double {
    val inTerm = courses.filter { it.termId == termId && it.score != null }
    val totalHours = inTerm.sumOf { it.creditHours }
    if (totalHours == 0) return 0.0
    val totalPoints = inTerm.sumOf { scoreToPoints(it.score ?: 0) * it.creditHours }
    return truncate2(totalPoints / totalHours)
}

// الساعات المكتسبة: المواد اللي آخر محاولة فيها ناجحة
fun earnedHours(courses: List<Course>): Int =
    countedAttempts(courses)
        .filter { (it.score ?: -1) >= PASS_SCORE }
        .sumOf { it.creditHours }

// المستوى بيتحدد بالساعات المكتسبة مش بالسنين
fun levelFromEarnedHours(hours: Int): Int = when {
    hours >= 102 -> 4
    hours >= 66 -> 3
    hours >= 33 -> 2
    else -> 1
}

// المادة ناجحة لو آخر محاولة فيها ناجحة (زي الساعات المكتسبة)
fun passedCodes(courses: List<Course>): Set<String> =
    countedAttempts(courses).filter { (it.score ?: -1) >= PASS_SCORE }.map { it.code }.toSet()

// الترمات اللي الطالب يقدر يسجل فيها: من أول ترم لحد الترم الحالي
fun registrableTerms(currentTerm: String): List<String> {
    val index = ALL_TERMS.indexOf(currentTerm)
    return if (index < 0) emptyList() else ALL_TERMS.subList(0, index + 1)
}

// الحد الأقصى للساعات في الصيفي، بيتحسب على المعدل قبل الصيفي
fun summerMaxHours(courses: List<Course>): Int =
    if (cumulativeGpa(courses) < SUMMER_GPA_THRESHOLD) 6 else 9

// الحد الأقصى للساعات في الفصل العادي حسب المعدل التراكمي:
// أقل من 1 ← 12، من 1 لـ 1.99 ← 15، من 2 لـ 2.99 ← 18، و3 أو أكتر ← 21
// المعدل بيتقطع عشرتين بعد الفاصلة، فالمقارنة بـ 1.0 و2.0 و3.0 كفاية
const val MAX_HOURS_NO_HISTORY = 16

fun maxHoursForGpa(gpa: Double): Int = when {
    gpa < 1.0 -> 12
    gpa < 2.0 -> 15
    gpa < 3.0 -> 18
    else -> 21
}

// المواد اللي اتعملت في الفصول اللي قبل الفصل ده (المعدل بيتحسب عليها بس)
fun coursesBeforeTerm(courses: List<Course>, term: String): List<Course> {
    val termIndex = ALL_TERMS.indexOf(term)
    return courses.filter { ALL_TERMS.indexOf(it.termId) in 0 until termIndex }
}

// الساعات اللي الطالب مسجلها فعلاً في الفصل ده
fun termHours(courses: List<Course>, term: String): Int =
    courses.filter { it.termId == term }.sumOf { it.creditHours }

// الحد الأقصى لساعات الفصل: الصيفي 6 أو 9 (حسب 3.0)، والعادي حسب المعدل قبل الفصل.
// لو مفيش أي درجات قبل الفصل (أول فصل)، مفيش معدل نبني عليه، فالحد 16 ساعة (أول ترم في أولى)
fun maxRegistrationHours(courses: List<Course>, term: String): Int {
    val before = coursesBeforeTerm(courses, term)
    if (term.endsWith("-S")) {
        return if (gpaOf(before) < SUMMER_GPA_THRESHOLD) 6 else 9
    }
    if (before.none { it.score != null }) return MAX_HOURS_NO_HISTORY
    return maxHoursForGpa(gpaOf(before))
}

enum class WarningStatus { NONE, PENDING, WARNING }

// lastFinishedTerm: آخر ترم خلص. summerEnded: هل الصيفي بتاع نفس المستوى خلص
fun warningStatus(
    courses: List<Course>,
    lastFinishedTerm: String,
    summerEnded: Boolean
): WarningStatus {
    if (cumulativeGpa(courses) >= MIN_GPA_FOR_SUGGESTIONS) return WarningStatus.NONE
    val isSecondTerm = lastFinishedTerm.endsWith("-T2")
    if (isSecondTerm && !summerEnded) return WarningStatus.PENDING
    return WarningStatus.WARNING
}

fun missingPrerequisites(prerequisites: List<String>, passed: Set<String>): List<String> =
    prerequisites.filter { it !in passed }

// لو المعدل أقل من 2، نرشح المواد اللي جاب فيها بين 50 و59 يعيدها
fun retakeSuggestions(courses: List<Course>): List<Course> {
    if (cumulativeGpa(courses) >= MIN_GPA_FOR_SUGGESTIONS) return emptyList()
    return countedAttempts(courses).filter { (it.score ?: -1) in 50..59 }
}

// لو الطالب مسجل أكتر من مادتين بساعتين، نقترح مواد 3 ساعات متاحة ليه
fun threeHourSuggestions(
    currentTermCourses: List<Course>,
    availableCourses: List<Course>
): List<Course> {
    val twoHourCount = currentTermCourses.count { it.creditHours == 2 }
    if (twoHourCount <= 2) return emptyList()
    val registeredCodes = currentTermCourses.map { it.code }.toSet()
    return availableCourses.filter { it.creditHours == 3 && it.code !in registeredCodes }
}