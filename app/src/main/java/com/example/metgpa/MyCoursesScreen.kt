package com.example.metgpa

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF0E1B35)
private val GoldLight = Color(0xFFE8B04A)
private val Gold = Color(0xFFC8921A)
private val Cream = Color(0xFFFBF8F1)
private val Grey = Color(0xFF4A5366)
private val ScoreRed = Color(0xFFB3261E)
private val ScoreOrange = Color(0xFFE07B00)
private val ScoreBlue = Color(0xFF1565C0)

private val levelNames = listOf("الأول", "الثاني", "الثالث", "الرابع")

// بيحوّل "L2-T1" لـ "المستوى الثاني - الفصل الأول"، و"L2-S" لـ "المستوى الثاني - الفصل الصيفي"
fun termLabel(termId: String): String {
    val match = Regex("""L(\d)-(T\d|S)""").matchEntire(termId) ?: return termId
    val level = match.groupValues[1].toIntOrNull() ?: return termId
    val levelName = levelNames.getOrNull(level - 1) ?: return termId
    val partName = when (match.groupValues[2]) {
        "T1" -> "الفصل الأول"
        "T2" -> "الفصل الثاني"
        "S" -> "الفصل الصيفي"
        else -> return termId
    }
    return "المستوى $levelName - $partName"
}

private fun scoreColor(score: Int?): Color = when {
    score == null -> Grey
    score < 50 -> ScoreRed
    score < 60 -> ScoreOrange
    else -> ScoreBlue
}

@Composable
fun MyCoursesScreen(
    allCourses: List<Course>,
    onAddCourseClick: () -> Unit,
    onCourseClick: (Course) -> Unit
) {
    // الترتيب بيتبع ترتيب الدراسة: الأول، ثم التاني، ثم الصيفي، ثم السنة اللي بعدها
    val terms = allCourses.map { it.termId }.distinct().sortedBy { ALL_TERMS.indexOf(it) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Navy)
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text("المعدل التراكمي الكلي", fontSize = 14.sp, color = Color.White)
                Text(
                    "%.2f".format(cumulativeGpa(allCourses)),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldLight
                )
            }
        }

        if (terms.isEmpty()) {
            Text("لسه ما سجلتش أي مادة", color = Grey)
        }

        terms.forEach { termId ->
            Text(termLabel(termId), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Navy)
            Text(
                "المعدل الفصلي: %.2f".format(termGpa(allCourses, termId)),
                fontSize = 14.sp,
                color = Grey
            )

            allCourses
                .filter { it.termId == termId }
                .sortedBy { it.code }
                .forEach { course ->
                    Card(
                        onClick = { onCourseClick(course) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("${course.code} · ${course.name}", fontWeight = FontWeight.Bold, color = Navy)
                                Text("${course.creditHours} ساعات", fontSize = 13.sp, color = Grey)
                            }
                            Text(
                                course.score?.toString() ?: "-",
                                fontWeight = FontWeight.Bold,
                                color = scoreColor(course.score)
                            )
                        }
                    }
                }
        }

        Button(
            onClick = onAddCourseClick,
            colors = ButtonDefaults.buttonColors(containerColor = Gold),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("+ إضافة مادة سابقة", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Navy)
        }
    }
}