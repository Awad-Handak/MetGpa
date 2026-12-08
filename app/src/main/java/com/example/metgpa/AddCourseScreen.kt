package com.example.metgpa

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
private val Gold = Color(0xFFC8921A)
private val Cream = Color(0xFFFBF8F1)
private val ErrorRed = Color(0xFFB3261E)
private val Grey = Color(0xFF4A5366)

// الساعات اللي بيختارها الطالب للمواد اللي مش في الخريطة
private val ALLOWED_HOURS = listOf(2, 3)

// الفصول اللي الطالب ممكن يضيف فيها مادة سابقة: كل الفصول اللي قبل الفصل الحالي
fun historyTerms(currentTerm: String?): List<String> {
    val index = if (currentTerm == null) ALL_TERMS.size else ALL_TERMS.indexOf(currentTerm)
    return if (index <= 0) emptyList() else ALL_TERMS.subList(0, index)
}

@Composable
fun AddCourseScreen(
    defaultTerm: String,
    existing: Course? = null,
    allowedTerms: List<String> = ALL_TERMS,
    warnOnSave: Boolean = false,
    onSave: (Course) -> Unit,
    onDelete: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var selectedCode by remember {
        mutableStateOf(existing?.let { e -> e.code.takeIf { it != e.name } })
    }
    var showSuggestions by remember { mutableStateOf(false) }
    var hours by remember { mutableStateOf(existing?.creditHours ?: 0) }
    var termId by remember { mutableStateOf(existing?.termId ?: "") }
    var score by remember { mutableStateOf(existing?.score?.toString() ?: "") }
    var formError by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditWarning by remember { mutableStateOf(false) }
    var pendingCourse by remember { mutableStateOf<Course?>(null) }

    val suggestions = remember(name) { CourseCatalog.search(name) }
    // لو المادة من الخريطة، الساعات بتتحدد تلقائي
    val catalogHours: Int? = selectedCode?.let { creditHoursOf(it) }

    // حفظ التعديل: لو مطلوب تنبيه، بيظهر قبل ما يتحفظ
    val saveWithCheck: (Course) -> Unit = { course ->
        if (existing != null && warnOnSave) {
            pendingCourse = course
            showEditWarning = true
        } else {
            onSave(course)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 52.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("رجوع", color = Gold, fontWeight = FontWeight.Bold)
        }
        Text(
            if (existing == null) "إضافة مادة سابقة" else "تعديل مادة",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Navy
        )
        Text("اكتب اسم المادة وهتظهرلك الاقتراحات", fontSize = 15.sp, color = Grey)

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                selectedCode = null
                showSuggestions = true
            },
            label = { Text("اسم المادة") },
            supportingText = {
                Text(
                    if (selectedCode != null) "تم اختيار المادة من القايمة" else "اختار المادة من الاقتراحات",
                    color = Grey
                )
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (showSuggestions && suggestions.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column {
                    suggestions.forEach { item ->
                        Text(
                            "${item.code} · ${item.name}",
                            color = Navy,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    name = item.name
                                    selectedCode = item.code
                                    showSuggestions = false
                                }
                                .padding(14.dp)
                        )
                    }
                }
            }
        }

        if (catalogHours != null) {
            Text(
                "عدد الساعات: $catalogHours ساعات",
                color = Navy,
                fontWeight = FontWeight.Bold
            )
            Text("الساعات محددة من لائحة الكلية للمادة دي", fontSize = 13.sp, color = Grey)
        } else {
            Text("عدد الساعات", color = Navy, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ALLOWED_HOURS.forEach { option ->
                    FilterChip(
                        selected = hours == option,
                        onClick = { hours = option },
                        label = { Text(if (option == 2) "ساعتين" else "3 ساعات") }
                    )
                }
            }
        }

        Text("الفصل", color = Navy, fontWeight = FontWeight.Bold)
        if (allowedTerms.isEmpty()) {
            Text("مفيش فصول سابقة تقدر تضيف فيها", color = Grey)
        } else {
            allowedTerms.forEach { term ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { termId = term },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = termId == term, onClick = { termId = term })
                    Text(termLabel(term), color = Navy)
                }
            }
        }

        OutlinedTextField(
            value = score,
            onValueChange = { score = it },
            label = { Text("المجموع من 100") },
            supportingText = { Text("المجموع اللي حصلت عليه في المادة", color = Grey) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        formError?.let { message ->
            Text(message, color = ErrorRed, fontSize = 14.sp, modifier = Modifier.fillMaxWidth())
        }

        Button(
            onClick = {
                val scoreValue = if (score.isBlank()) null else score.toIntOrNull()
                val finalHours = catalogHours ?: hours
                formError = when {
                    name.isBlank() -> "املا اسم المادة"
                    termId !in allowedTerms -> "اختار الفصل اللي المادة فيه"
                    finalHours !in ALLOWED_HOURS -> "اختار ساعتين أو 3 ساعات"
                    score.isNotBlank() && (scoreValue == null || scoreValue !in 0..100) ->
                        "المجموع لازم يكون رقم بين 0 و 100"
                    else -> null
                }
                if (formError == null) {
                    saveWithCheck(
                        Course(
                            id = existing?.id ?: 0,
                            code = selectedCode ?: name.trim(),
                            name = name.trim(),
                            creditHours = finalHours,
                            termId = termId,
                            score = scoreValue
                        )
                    )
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Navy),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                if (existing == null) "حفظ المادة" else "حفظ التعديل",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        if (existing != null && onDelete != null) {
            OutlinedButton(
                onClick = { showDeleteDialog = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("حذف المادة", color = ErrorRed, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("حذف المادة") },
            text = { Text("المادة هتتشال من المعدل وقايمة المواد، ومش هينفع ترجعها") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDelete?.invoke()
                }) {
                    Text("حذف", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("إلغاء", color = Navy)
                }
            }
        )
    }

    if (showEditWarning && pendingCourse != null) {
        AlertDialog(
            onDismissRequest = { showEditWarning = false },
            title = { Text("تنبيه") },
            text = {
                Text(
                    "المادة دي خارج الفصل الحالي، أو تابعة لمادة أساسية. التعديل عليها لازم تراجع المرشد الأكاديمي وإدارة المعهد عشان تتأكد من الدرجة."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val course = pendingCourse
                    showEditWarning = false
                    if (course != null) onSave(course)
                }) {
                    Text("فهمت، عدّل", color = Navy, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditWarning = false }) {
                    Text("رجوع", color = Grey)
                }
            }
        )
    }
}