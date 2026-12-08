package com.example.metgpa

data class RegistrationItem(
    val code: String,
    val name: String,
    val termId: String,
    val creditHours: Int,
    val missingPrereqs: List<String>,
    val outsideTerm: Boolean = false,
    val isElective: Boolean = false,
    val isRetake: Boolean = false
) {
    val isLocked: Boolean
        get() = missingPrereqs.isNotEmpty()
}

// اسم المادة من كودها، عشان الطالب يشوف الاسم مش الكود
fun courseNameOf(code: String): String =
    CourseCatalog.all().firstOrNull { it.code == code }?.name ?: code

// المستوى من اسم الفصل، زي "L3-T2" -> "L3"
private fun levelOf(termId: String): String = termId.substringBefore("-")

// الحد الأقصى لساعات الفصل حسب المعدل قبل الفصل (12/15/18/21، والصيفي 6 أو 9)
// الاسم القديم متحفظ عليه عشان MainActivity بينادي عليه
fun regularMaxHours(courses: List<Course>, currentTerm: String): Int =
    maxRegistrationHours(courses, currentTerm)

// المتطلب بيتحسب متحقق بس لو الطالب ناجح فيه
private fun toItem(
    code: String,
    name: String,
    displayTerm: String,
    passed: Set<String>,
    outside: Boolean,
    relaxed: Boolean,
    retake: Boolean = false
): RegistrationItem {
    val hours = creditHoursOf(code)
    // المواد ب ساعتين مفيهاش متطلبات، وفي المواد الأخرى (للمحولين) المتطلبات مش بتقفل
    val prereqs: List<String> = when {
        relaxed || hours == 2 -> emptyList()
        else -> COURSE_PREREQUISITES[code] ?: ELECTIVE_PREREQUISITES[code] ?: emptyList()
    }
    return RegistrationItem(
        code = code,
        name = name,
        termId = displayTerm,
        creditHours = hours,
        missingPrereqs = missingPrerequisites(prereqs, passed),
        outsideTerm = outside,
        isElective = code in ELECTIVE_LEVEL,
        isRetake = retake
    )
}

// المواد اللي آخر محاولة فيها رسوب (درجة أقل من 50): بتظهر للإعادة في الفصول اللي بعد كده
private fun failedCodes(courses: List<Course>): Set<String> =
    courses.filter { it.score != null }
        .groupBy { it.code }
        .filterValues { attempts -> (attempts.maxBy { ALL_TERMS.indexOf(it.termId) }.score ?: 0) < PASS_SCORE }
        .keys

// القايمة الرئيسية:
// أول ترم في أولى: مواد الترم بس
// الصيفي: المواد اللي الطالب دخلها قبل كده (اللي لسه ناجح فيها لأ)، وكل مواد الساعتين
// باقي الفصول: مواد الفصل الحالي، ومواد الاختيار بتاعة المستوى، وكل مواد الساعتين
fun registrationItems(
    currentTerm: String,
    courses: List<Course>,
    catalog: List<CatalogCourse>
): List<RegistrationItem> {
    if (currentTerm.isEmpty()) return emptyList()
    val passed: Set<String> = passedCodes(courses)
    val failed: Set<String> = failedCodes(courses)
    val attempted: Set<String> = courses.map { it.code }.toSet()
    val pending: Set<String> = courses.filter { it.score == null }.map { it.code }.toSet()
    val summer = currentTerm.endsWith("-S")
    val firstTermOfFirstYear = currentTerm == "L1-T1"
    val level = levelOf(currentTerm)

    val result = mutableListOf<RegistrationItem>()
    for (course in catalog) {
        if (course.code in pending) continue
        val isTwoHour = creditHoursOf(course.code) == 2
        val electiveOfThisLevel = ELECTIVE_LEVEL[course.code] == level
        val isRetake = course.code in failed
        val displayTerm = if (electiveOfThisLevel) currentTerm else (COURSE_TERMS[course.code] ?: "")
        val allowed = when {
            summer -> (course.code in attempted || isTwoHour) && course.code !in passed
            firstTermOfFirstYear -> COURSE_TERMS[course.code] == currentTerm && course.code !in passed
            else -> (COURSE_TERMS[course.code] == currentTerm || electiveOfThisLevel || isTwoHour || isRetake) &&
                    course.code !in passed
        }
        if (allowed) {
            result.add(toItem(course.code, course.name, displayTerm, passed, outside = false, relaxed = false, retake = isRetake))
        }
    }
    // الإعادة الأول، وبعدها الإجباري بترتيب الفصول، والاختياري في الآخر
    return result.sortedWith(
        compareBy<RegistrationItem> { it.isElective }
            .thenBy { !it.isRetake }
            .thenBy { ALL_TERMS.indexOf(it.termId) }
            .thenBy { it.code }
    )
}

// نتايج زرار "مواد أخرى": أي مادة مش في القايمة الرئيسية
// في أول ترم في أولى المتطلبات مش بتقفل ومفيش تنبيه (للمحولين من جامعات تانية)
fun registrationSearch(
    currentTerm: String,
    courses: List<Course>,
    query: String
): List<RegistrationItem> {
    val q = query.trim()
    if (q.isEmpty() || currentTerm.isEmpty()) return emptyList()
    val passed: Set<String> = passedCodes(courses)
    val pending: Set<String> = courses.filter { it.score == null }.map { it.code }.toSet()
    // أول ترم في أولى: مفيش قفل متطلبات ولا تنبيه (للمحولين من جامعات تانية)
    val firstTerm = currentTerm == "L1-T1"
    val mainCodes: Set<String> = registrationItems(currentTerm, courses, CourseCatalog.all())
        .map { it.code }
        .toSet()

    return CourseCatalog.search(q, limit = 20)
        .filter { it.code !in pending && it.code !in mainCodes }
        .map { toItem(it.code, it.name, COURSE_TERMS[it.code] ?: "", passed, outside = !firstTerm, relaxed = firstTerm) }
}