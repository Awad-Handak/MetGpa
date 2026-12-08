package com.example.metgpa

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

private fun scoreColor(score: Int?): Color = when {
    score == null -> Grey
    score < 50 -> ScoreRed
    score < 60 -> ScoreOrange
    else -> ScoreBlue
}

@Composable
fun HomeScreen(
    userName: String,
    allCourses: List<Course>,
    currentTerm: String?,
    completedTerms: Set<String>,
    onAddCourseClick: () -> Unit,
    onCourseClick: (Course) -> Unit,
    onCompleteTermClick: () -> Unit,
    onSkipSummerClick: () -> Unit,
    onGoToRegister: () -> Unit
) {
    var showConfirm by remember { mutableStateOf(false) }
    var showSkipConfirm by remember { mutableStateOf(false) }
    // لما الطالب يضغط "سجلت" في سؤال الصيفي
    var summerSelected by remember { mutableStateOf(false) }

    val termCourses = if (currentTerm == null) emptyList() else allCourses.filter { it.termId == currentTerm }
    val canComplete = currentTerm != null && canCompleteTerm(currentTerm, allCourses)
    val isSummerQuestion = currentTerm != null && currentTerm.endsWith("-S") && termCourses.isEmpty()
    val finishedTerms = ALL_TERMS
        .filter { it in completedTerms && allCourses.any { c -> c.termId == it } }
        .reversed()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("أهلاً $userName", fontSize = 14.sp, color = Grey)
        Text("الرئيسية", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Navy)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Navy)
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text("المعدل التراكمي", fontSize = 14.sp, color = Color.White)
                Text(
                    "%.2f".format(cumulativeGpa(allCourses)),
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldLight
                )
                if (currentTerm != null) {
                    Text(
                        "المعدل الفصلي: %.2f".format(termGpa(allCourses, currentTerm)),
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }
        }

        if (currentTerm == null) {
            Text("خلصت كل الفصول المتاحة", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Navy)
        } else {
            Text(
                "الفصل الحالي: ${termLabel(currentTerm)}",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            if (isSummerQuestion) {
                if (summerSelected) {
                    SummerRegisterCard(onGoToRegister = onGoToRegister)
                } else {
                    SummerQuestionCard(
                        onSkip = { showSkipConfirm = true },
                        onRegistered = { summerSelected = true }
                    )
                }
            } else {
                if (termCourses.isEmpty()) {
                    Text("مفيش مواد في الفصل ده لسه", color = Grey)
                } else {
                    Text("اضغط على أي مادة عشان تعدّلها أو تحذفها", fontSize = 13.sp, color = Grey)
                    termCourses.forEach { CourseCard(it, onCourseClick) }
                }

                Button(
                    onClick = { showConfirm = true },
                    enabled = canComplete,
                    colors = ButtonDefaults.buttonColors(containerColor = Navy),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("إنهاء الفصل", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                if (!canComplete) {
                    Text(
                        if (termCourses.isEmpty()) "ضيف مواد الفصل من تسجيل مواد جديدة عشان تقدر تنهيه"
                        else "لازم كل مادة في الفصل يكون ليها درجة قبل ما تنهيه",
                        fontSize = 13.sp,
                        color = Grey
                    )
                }
            }
        }

        if (completedTerms.isNotEmpty()) {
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

        if (finishedTerms.isNotEmpty()) {
            Text("الفصول اللي خلصتها", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Navy)
            Text(
                "اضغط على أي مادة عشان تعدّل درجتها. الأحمر أقل من 50، والبرتقالي من 50 لـ 59، والأزرق 60 وأكتر",
                fontSize = 13.sp,
                color = Grey
            )
            finishedTerms.forEach { term ->
                Text(termLabel(term), fontWeight = FontWeight.Bold, color = Navy)
                Text(
                    "المعدل الفصلي: %.2f".format(termGpa(allCourses, term)),
                    fontSize = 13.sp,
                    color = Grey
                )
                allCourses
                    .filter { it.termId == term }
                    .sortedBy { it.code }
                    .forEach { CourseCard(it, onCourseClick) }
            }
        }
    }

    if (showConfirm && currentTerm != null) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("إنهاء الفصل") },
            text = {
                Text(
                    "هتنهي ${termLabel(currentTerm)}؟ الفصل هيتنقل للفصول اللي خلصتها، وتقدر تعدّل درجاته بعد كده، والفصل اللي بعده هيتفتح."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showConfirm = false
                    onCompleteTermClick()
                }) {
                    Text("أيوه، أنهي الفصل", color = Navy, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) {
                    Text("لأ، رجوع", color = Grey)
                }
            }
        )
    }

    if (showSkipConfirm && currentTerm != null) {
        AlertDialog(
            onDismissRequest = { showSkipConfirm = false },
            title = { Text("ما سجلتش صيفي") },
            text = {
                Text(
                    "هنعتبر إن الصيفي ما اتسجلش، والسنة اللي بعدها هتتفتح. لو سجلت مواد صيفي بعد كده، لازم تدخل درجاتها."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showSkipConfirm = false
                    onSkipSummerClick()
                }) {
                    Text("أيوه، كمل", color = Navy, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSkipConfirm = false }) {
                    Text("لأ، رجوع", color = Grey)
                }
            }
        )
    }
}

@Composable
private fun SummerQuestionCard(onSkip: () -> Unit, onRegistered: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("هل سجلت ترم صيفي؟", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Navy)
            Text(
                "لو سجلت صيفي، اضغط سجلت. ولو ما سجلتش، اضغط الزرار ده.",
                fontSize = 13.sp,
                color = Grey
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onSkip,
                    colors = ButtonDefaults.buttonColors(containerColor = Navy),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("لأ، ما سجلتش صيفي", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Button(
                    onClick = onRegistered,
                    colors = ButtonDefaults.buttonColors(containerColor = Gold),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("سجلت", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Navy)
                }
            }
        }
    }
}

@Composable
private fun SummerRegisterCard(onGoToRegister: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("اضغط لتسجيل مواد جديدة", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Navy)
            Text(
                "سجّل مواد الترم الصيفي، وبعد ما تدخل درجاتها وتنهيه، السنة اللي بعدها هتتفتح.",
                fontSize = 13.sp,
                color = Grey
            )
            Button(
                onClick = onGoToRegister,
                colors = ButtonDefaults.buttonColors(containerColor = Navy),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("تسجيل مواد جديدة", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun CourseCard(course: Course, onClick: (Course) -> Unit) {
    Card(
        onClick = { onClick(course) },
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