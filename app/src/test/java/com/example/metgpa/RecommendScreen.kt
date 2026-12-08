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
private val Gold = Color(0xFFC8921A)
private val GoldBg = Color(0xFFFFF6E0)
private val Cream = Color(0xFFFBF8F1)
private val Grey = Color(0xFF4A5366)

@Composable
fun RecommendScreen(
    allCourses: List<Course>,
    currentTerm: String?,
    catalog: List<CatalogCourse>
) {
    val gpa = cumulativeGpa(allCourses)
    val retakes = retakeSuggestions(allCourses)
    val currentCourses = if (currentTerm == null) emptyList() else allCourses.filter { it.termId == currentTerm }
    val available = if (currentTerm == null) emptyList() else
        registrationItems(currentTerm, allCourses, catalog)
            .filter { !it.isLocked }
            .map { Course(code = it.code, name = it.name, creditHours = it.creditHours, termId = it.termId) }
    val threeHour = threeHourSuggestions(currentCourses, available)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("الترشيح", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text("اقتراحات بناءً على معدلك ومواد الفصل الحالي", fontSize = 14.sp, color = Grey)

        if (gpa < MIN_GPA_FOR_SUGGESTIONS) {
            Text("معدلك التراكمي أقل من 2", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Navy)
            Text("ممكن ترفعه بإعادة المواد اللي جبت فيها بين 50 و 59", fontSize = 13.sp, color = Grey)
            if (retakes.isEmpty()) {
                Text("مفيش مواد بين 50 و 59 تقترح إعادتها", color = Grey)
            } else {
                retakes.forEach { course ->
                    SuggestionCard(
                        badge = "إعادة",
                        title = "${course.code} · ${course.name}",
                        subtitle = "درجتك: ${course.score ?: "-"} من 100"
                    )
                }
            }
        }

        Text("مواد بـ 3 ساعات تقدر تضيفها", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Navy)
        if (threeHour.isEmpty()) {
            Text("مفيش اقتراحات دلوقتي", color = Grey)
        } else {
            Text("عندك أكتر من مادتين بساعتين، والمواد دي متاحة ليك في الفصل ده", fontSize = 13.sp, color = Grey)
            threeHour.forEach { course ->
                SuggestionCard(
                    badge = "اقتراح",
                    title = "${course.code} · ${course.name}",
                    subtitle = "${course.creditHours} ساعات"
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = GoldBg)
        ) {
            Text(
                "ده اقتراح بس، والقرار النهائي ليك ولمرشدك الأكاديمي.",
                fontSize = 13.sp,
                color = Grey,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
private fun SuggestionCard(badge: String, title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(badge, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Gold)
            Text(title, fontWeight = FontWeight.Bold, color = Navy)
            Text(subtitle, fontSize = 13.sp, color = Grey)
        }
    }
}