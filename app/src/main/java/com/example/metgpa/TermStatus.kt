package com.example.metgpa

enum class TermStatus { LOCKED, OPEN, COMPLETED }

// الفصل بيكتمل لو فيه مواد وكلها ليها درجات
fun canCompleteTerm(term: String, courses: List<Course>): Boolean {
    val termCourses = courses.filter { it.termId == term }
    return termCourses.isNotEmpty() && termCourses.all { it.score != null }
}

// الصيفي اللي اتعلّم إنه مش هيتسجل، بيتحسب مكتمل. لو اتضاف فيه مواد بعد كده لازم يخلص زي أي فصل
private fun isTermCompleted(term: String, courses: List<Course>, completedTerms: Set<String>): Boolean {
    if (term !in completedTerms) return false
    if (canCompleteTerm(term, courses)) return true
    return term.endsWith("-S") && courses.none { it.termId == term }
}

fun termStatuses(courses: List<Course>, completedTerms: Set<String>): Map<String, TermStatus> {
    val completed = ALL_TERMS.filter { isTermCompleted(it, courses, completedTerms) }.toSet()

    val statuses = LinkedHashMap<String, TermStatus>()
    for ((i, term) in ALL_TERMS.withIndex()) {
        val reachable = when {
            i == 0 -> true
            // أول فصل في سنة جديدة: التاني والصيفي اللي قبلها لازم يكونوا مكتملين
            term.endsWith("-T1") -> ALL_TERMS[i - 2] in completed && ALL_TERMS[i - 1] in completed
            // الفصل التاني والصيفي بيتفتحوا لما اللي قبلهم يكتمل
            else -> ALL_TERMS[i - 1] in completed
        }
        statuses[term] = when {
            term in completed -> TermStatus.COMPLETED
            reachable -> TermStatus.OPEN
            else -> TermStatus.LOCKED
        }
    }
    return statuses
}

// الفصل الحالي: أول فصل مفتوح، والصيفي الفاضي بيتحسب عشان الطالب يجاوب على السؤال
fun currentTerm(courses: List<Course>, statuses: Map<String, TermStatus>): String? =
    statuses.entries.firstOrNull { it.value == TermStatus.OPEN }?.key