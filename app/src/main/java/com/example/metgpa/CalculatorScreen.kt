package com.example.metgpa

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF0E1B35)
private val GoldLight = Color(0xFFE8B04A)
private val Cream = Color(0xFFFBF8F1)
private val Grey = Color(0xFF4A5366)
private val ErrorRed = Color(0xFFB3261E)
private val TargetGreen = Color(0xFF6FCF97)

private val YEAR_LABELS = listOf("سنة أولى", "سنة تانية", "سنة تالتة", "سنة رابعة")

// رقم السنة للمادة، من المستوى بتاعها في الخريطة
private fun yearOf(code: String): Int? {
    val level = ELECTIVE_LEVEL[code] ?: COURSE_TERMS[code]?.substringBefore("-") ?: return null
    return level.removePrefix("L").toIntOrNull()
}

// متطلبات المادة (المواد ب ساعتين مفيهاش متطلبات)
private fun prerequisitesOf(code: String): List<String> =
    if (creditHoursOf(code) == 2) {
        emptyList()
    } else {
        COURSE_PREREQUISITES[code] ?: ELECTIVE_PREREQUISITES[code] ?: emptyList()
    }

// آخر محاولة لكل مادة الطالب أخدها (الفصل الأحدث)، سواء ليها درجة أو لسه
fun lastAttemptsByCode(courses: List<Course>): Map<String, Course> =
    courses.groupBy { it.code }
        .mapValues { (_, attempts) -> attempts.maxBy { ALL_TERMS.indexOf(it.termId) } }

@Composable
fun CalculatorScreen(
    courses: List<Course>,
    activeTerm: String?,
    catalog: List<CatalogCourse>
) {
    var selectedYear by remember { mutableStateOf<Int?>(null) }
    var scores by remember { mutableStateOf(mapOf<String, String>()) }

    val passed: Set<String> = passedCodes(courses)
    val lastAttempts: Map<String, Course> = remember(courses) { lastAttemptsByCode(courses) }

    // المواد اللي الطالب دخل لها مجموع في الحاسبة بس، وكلها بتتحسب في الترم المستهدف
    val entered: List<Course> = if (activeTerm == null) {
        emptyList()
    } else {
        catalog.mapNotNull { item ->
            val value = scores[item.code]?.toIntOrNull()
            if (value == null || value !in 0..100) {
                null
            } else {
                Course(
                    code = item.code,
                    name = item.name,
                    creditHours = creditHoursOf(item.code),
                    termId = activeTerm,
                    score = value
                )
            }
        }
    }

    val actualCumulative = cumulativeGpa(courses)
    val targetSemester = gpaOf(entered)
    val targetCumulative = cumulativeGpa(courses + entered)
    // الساعات اللي خلصتها (ناجح فيها) على مدار السنين، وساعات المواد اللي دخلت لها مجموع في الحاسبة
    val earnedTotal = earnedHours(courses)
    val calculatorHours = entered.sumOf { it.creditHours }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("الحاسبة", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text(
            "اختار السنة وادخل المجموع اللي عايز تجيبه، وشوف معدلك المستهدف",
            fontSize = 14.sp,
            color = Grey
        )

        if (activeTerm == null) {
            Text("مفيش فصل حالي دلوقتي", color = Grey)
        } else {
            Text("الترم المستهدف: ${termLabel(activeTerm)}", fontSize = 14.sp, color = Grey)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Navy)
        ) {
            Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("المعدل التراكمي\nالحالي", fontSize = 14.sp, color = Color.White)
                        Text(
                            "%.2f".format(actualCumulative),
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldLight
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("المعدل التراكمي\nالمستهدف", fontSize = 14.sp, color = Color.White)
                        Text(
                            "%.2f".format(targetCumulative),
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = TargetGreen
                        )
                    }
                }
                Text(
                    "المعدل الفصلي المستهدف: %.2f".format(targetSemester),
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HoursBox("الساعات المكتسبة", earnedTotal, Modifier.weight(1f))
            HoursBox("ساعات الحاسبة", calculatorHours, Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            YEAR_LABELS.forEachIndexed { index, label ->
                val year = index + 1
                val on = selectedYear == year
                Button(
                    onClick = { selectedYear = if (on) null else year },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (on) Navy else Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (on) Color.White else Navy
                    )
                }
            }
        }

        val year = selectedYear
        if (year != null) {
            // كل مواد السنة دي من الخريطة
            val yearItems = catalog.filter { yearOf(it.code) == year }
            if (yearItems.isEmpty()) {
                Text("لا توجد مواد في هذه السنة", color = Grey)
            } else {
                yearItems.forEach { item ->
                    val missing = missingPrerequisites(prerequisitesOf(item.code), passed)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${item.code} · ${item.name}",
                                    fontWeight = FontWeight.Bold,
                                    color = Navy
                                )
                                Text(
                                    "${creditHoursOf(item.code)} ساعات",
                                    fontSize = 13.sp,
                                    color = Grey
                                )
                                val last = lastAttempts[item.code]
                                if (last != null) {
                                    // الدرجة بتظهر بس لو موجودة، ولو المادة في الفصل الحالي من غير درجة بتفضل فاضية
                                    val scoreText = last.score?.let { " · درجتك: $it" } ?: ""
                                    Text(
                                        "سجلتها في: ${termLabel(last.termId)}$scoreText",
                                        fontSize = 12.sp,
                                        color = Grey
                                    )
                                }
                                if (missing.isNotEmpty()) {
                                    Text(
                                        "يتطلب النجاح في: " + missing.joinToString("، ") { courseNameOf(it) },
                                        fontSize = 12.sp,
                                        color = ErrorRed
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = scores[item.code] ?: "",
                                onValueChange = { raw ->
                                    val digits = raw.filter { it.isDigit() }.take(3)
                                    scores = scores + (item.code to digits)
                                },
                                label = { Text("المجموع") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(110.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// خانة صغيرة بتعرض عدد ساعات
@Composable
private fun HoursBox(label: String, hours: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 13.sp, color = Grey)
            Text("$hours", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Navy)
            Text("ساعة", fontSize = 12.sp, color = Grey)
        }
    }
}