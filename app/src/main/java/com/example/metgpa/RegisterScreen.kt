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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF0E1B35)
private val Cream = Color(0xFFFBF8F1)
private val Grey = Color(0xFF4A5366)
private val ErrorRed = Color(0xFFB3261E)
private val LockedBg = Color(0xFFF1EFEA)
private val OutsideBg = Color(0xFFFFF6E0)

@Composable
fun RegisterScreen(
    currentTerm: String?,
    items: List<RegistrationItem>,
    maxHours: Int? = null,
    registeredHours: Int = 0,
    searchCourses: (String) -> List<RegistrationItem>,
    onConfirm: (List<RegistrationItem>) -> Unit
) {
    var selected by remember { mutableStateOf(setOf<String>()) }
    var extraItems by remember { mutableStateOf(mapOf<String, RegistrationItem>()) }
    var showOthers by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var showWarning by remember { mutableStateOf(false) }
    // بيمنع الضغط على التأكيد مرتين وتتسجل المواد مرتين
    var confirmed by remember { mutableStateOf(false) }

    val chosen: List<RegistrationItem> = (items + extraItems.values)
        .distinctBy { it.code }
        .filter { it.code in selected && !it.isLocked }
    val totalHours = chosen.sumOf { it.creditHours }
    val hasOutside = chosen.any { it.outsideTerm }
    val searchResults: List<RegistrationItem> = if (showOthers) searchCourses(query) else emptyList()

    fun canSelect(item: RegistrationItem): Boolean {
        if (item.isLocked) return false
        if (item.code in selected) return true
        // الساعات المسجلة قبل كده في الفصل بتتحسب مع المختارة
        return maxHours == null || registeredHours + totalHours + item.creditHours <= maxHours
    }

    fun toggle(item: RegistrationItem, checked: Boolean) {
        selected = if (checked) selected + item.code else selected - item.code
        if (checked && item.outsideTerm) {
            extraItems = extraItems + (item.code to item)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("تسجيل مواد جديدة", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text(
            if (currentTerm == null) "مفيش فصل حالي دلوقتي" else "الفصل الحالي: ${termLabel(currentTerm)}",
            fontSize = 14.sp,
            color = Grey
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "الساعات المختارة: $totalHours",
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )
                if (registeredHours > 0) {
                    Text("مسجل قبل كده في الفصل ده: $registeredHours ساعات", fontSize = 13.sp, color = Grey)
                }
                if (maxHours != null) {
                    val limitName = if (currentTerm?.endsWith("-S") == true) "للترم الصيفي" else "للفصل"
                    Text("الحد الأقصى $limitName: $maxHours ساعات", fontSize = 13.sp, color = Grey)
                    if (registeredHours + totalHours >= maxHours) {
                        Text("وصلت للحد الأقصى للساعات", fontSize = 13.sp, color = ErrorRed)
                    }
                }
            }
        }

        if (items.isEmpty()) {
            Text("مفيش مواد متاحة في القايمة دي دلوقتي", color = Grey)
        }

        items.forEach { item ->
            CourseRow(
                item = item,
                checked = item.code in selected,
                enabled = canSelect(item),
                outside = false,
                onToggle = { toggle(item, it) }
            )
        }

        OutlinedButton(
            onClick = { showOthers = !showOthers },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                if (showOthers) "إخفاء البحث" else "مواد أخرى",
                fontWeight = FontWeight.Bold,
                color = Navy
            )
        }

        if (showOthers) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("ابحث عن أي مادة") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (query.isNotBlank() && searchResults.isEmpty()) {
                Text("مفيش مادة بالاسم ده", color = Grey)
            }
            searchResults.forEach { item ->
                CourseRow(
                    item = item,
                    checked = item.code in selected,
                    enabled = canSelect(item),
                    outside = true,
                    onToggle = { toggle(item, it) }
                )
            }
        }

        Button(
            onClick = {
                if (hasOutside) {
                    showWarning = true
                } else {
                    confirmed = true
                    onConfirm(chosen)
                }
            },
            enabled = chosen.isNotEmpty() && currentTerm != null && !confirmed,
            colors = ButtonDefaults.buttonColors(containerColor = Navy),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("تأكيد التسجيل", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }

    if (showWarning) {
        AlertDialog(
            onDismissRequest = { showWarning = false },
            title = { Text("تنبيه") },
            text = {
                Text(
                    "المواد دي عادةً مش بتتسجل في الترم الحالي، إلا في حالات ضيقة. لازم تراجع المرشد الأكاديمي وإدارة المعهد عشان تتأكد إن المادة هتتضاف في الفصل ده."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showWarning = false
                    confirmed = true
                    onConfirm(chosen)
                }) {
                    Text("فهمت، سجّل", color = Navy, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWarning = false }) {
                    Text("رجوع", color = Grey)
                }
            }
        )
    }
}

@Composable
private fun CourseRow(
    item: RegistrationItem,
    checked: Boolean,
    enabled: Boolean,
    outside: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val background = when {
        item.isLocked -> LockedBg
        outside -> OutsideBg
        else -> Color.White
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = checked, enabled = enabled, onCheckedChange = onToggle)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${item.code} · ${item.name}",
                    fontWeight = FontWeight.Bold,
                    color = if (item.isLocked) Grey else Navy
                )
                val details = buildString {
                    append("${item.creditHours} ساعات")
                    if (outside && item.termId.isNotEmpty() && !item.isElective) {
                        append(" · ${termLabel(item.termId)}")
                    }
                    if (item.isRetake) append(" · إعادة")
                    if (item.isElective) append(" · مقرر اختياري")
                }
                Text(details, fontSize = 13.sp, color = Grey)
                if (item.isLocked) {
                    Text(
                        "يتطلب النجاح في: " + item.missingPrereqs.joinToString("، ") { courseNameOf(it) },
                        fontSize = 13.sp,
                        color = ErrorRed
                    )
                }
            }
        }
    }
}