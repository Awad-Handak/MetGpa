package com.example.metgpa

// ترم كل مادة إجبارية من الخريطة الرسمية.
// المواد اللي مش هنا مش هتظهر في القايمة الرئيسية لشاشة التسجيل، وبتطلع بس في "مواد أخرى"
val COURSE_TERMS: Map<String, String> = mapOf(
    "CS 111" to "L1-T1", "CS 112" to "L1-T1", "BS 113" to "L1-T1",
    "BS 114" to "L1-T1", "HU 115" to "L1-T1", "HU 116" to "L1-T1",
    "CS 123" to "L1-T2", "BS 122" to "L1-T2", "BS 124" to "L1-T2",
    "BS 125" to "L1-T2", "HU 126" to "L1-T2", "CS 121" to "L1-T2",
    "BS 211" to "L2-T1", "CS 212" to "L2-T1", "CS 213" to "L2-T1",
    "BS 214" to "L2-T1", "HU 215" to "L2-T1", "HU 216" to "L2-T1",
    "CS 221" to "L2-T2", "CS 222" to "L2-T2", "CS 223" to "L2-T2",
    "CS 224" to "L2-T2", "BS 225" to "L2-T2", "HU 226" to "L2-T2",
    "CS 311" to "L3-T1", "CS 312" to "L3-T1", "CS 313" to "L3-T1", "CS 314" to "L3-T1",
    "CS 321" to "L3-T2", "CS 322" to "L3-T2", "CS 323" to "L3-T2", "CS 324" to "L3-T2",
    "CS 411" to "L4-T1", "CS 412" to "L4-T1", "CS 413" to "L4-T1", "CS 414" to "L4-T1",
    "CS 421" to "L4-T2", "CS 422" to "L4-T2", "CS 423" to "L4-T2"
)

// المقررات الاختيارية: كل مادة ومستواها. الخريطة مش بتحدد فصل معين ليها،
// فبتظهر في القايمة الرئيسية في الفصل الأول والتاني من المستوى ده (مش في الصيفي)
// CS 339 و CS 430 هما "موضوعات مختارة" في المستوى التالت والرابع
val ELECTIVE_LEVELS: Map<String, Int> = mapOf(
    "CS 331" to 3, "CS 332" to 3, "CS 333" to 3, "CS 334" to 3, "CS 335" to 3,
    "CS 336" to 3, "CS 337" to 3, "CS 338" to 3, "CS 339" to 3,
    "CS 430" to 4, "CS 431" to 4, "CS 432" to 4, "CS 433" to 4, "CS 434" to 4,
    "CS 435" to 4, "CS 436" to 4, "CS 437" to 4, "CS 438" to 4, "CS 439" to 4
)

// رقم المستوى من اسم الفصل، مثلاً "L3-T2" ← 3
fun levelOfTerm(term: String): Int? =
    if (term.startsWith("L")) term.drop(1).takeWhile { it.isDigit() }.toIntOrNull() else null

// المتطلبات السابقة، متراجعة على خطوط الخريطة الرسمية.
// المفتاح هو المادة التابعة، والقيمة هي المواد الأساسية اللي لازم تنجحها الأول
val COURSE_PREREQUISITES: Map<String, List<String>> = mapOf(
    // المستوى الأول والتاني
    "CS 121" to listOf("CS 112"),
    "CS 123" to listOf("CS 111"),
    "BS 122" to listOf("BS 113"),
    "BS 124" to listOf("BS 114"),
    "BS 125" to listOf("BS 114"),
    "BS 214" to listOf("BS 114"),
    "BS 232" to listOf("BS 114"),
    "BS 211" to listOf("BS 122"),
    "BS 225" to listOf("BS 124"),
    "BS 231" to listOf("BS 124"),
    "CS 212" to listOf("CS 112"),
    "CS 213" to listOf("CS 112"),
    "CS 221" to listOf("CS 112"),
    "CS 222" to listOf("CS 112"),
    "CS 223" to listOf("CS 112"),
    "CS 224" to listOf("CS 123"),
    // المستوى التالت
    "CS 311" to listOf("CS 223"),
    "CS 312" to listOf("CS 121"),
    "CS 313" to listOf("CS 224"),
    "CS 314" to listOf("CS 212"),
    "CS 321" to listOf("CS 112"),
    "CS 322" to listOf("CS 311"),
    "CS 323" to listOf("CS 213"),
    "CS 324" to listOf("CS 311"),
    // اختياري المستوى التالت
    "CS 331" to listOf("CS 123"),
    "CS 332" to listOf("CS 123"),
    "CS 333" to listOf("CS 222"),
    "CS 334" to listOf("CS 322"),
    "CS 335" to listOf("BS 214"),
    "CS 336" to listOf("CS 321"),
    "CS 337" to listOf("BS 214"),
    "CS 338" to listOf("CS 314"),
    // المستوى الرابع
    "CS 411" to listOf("CS 321"),
    "CS 412" to listOf("CS 222"),
    "CS 413" to listOf("CS 323"),
    "CS 414" to listOf("CS 313"),
    "CS 421" to listOf("CS 322"),
    "CS 422" to listOf("CS 311"),
    "CS 423" to listOf("CS 414"),
    // اختياري المستوى الرابع
    "CS 431" to listOf("CS 311"),
    "CS 432" to listOf("CS 413"),
    "CS 433" to listOf("CS 411"),
    "CS 434" to listOf("CS 311"),
    "CS 435" to listOf("CS 311"),
    "CS 436" to listOf("BS 214"),
    "CS 437" to listOf("CS 314"),
    "CS 438" to listOf("CS 322"),
    "CS 439" to listOf("CS 314")
)

// المواد اللي بتبدأ بـ HU ساعتين، والباقي 3 ساعات
fun creditHoursOf(code: String): Int = if (code.startsWith("HU")) 2 else 3

// أسماء قديمة بتستخدمها الحاسبة (CalculatorScreen): مربوطة بنفس البيانات فوق من غير تكرار
// مستوى مادة الاختيار بالشكل "L3"
val ELECTIVE_LEVEL: Map<String, String> = ELECTIVE_LEVELS.mapValues { "L${it.value}" }

// متطلبات مواد الاختيار بس
val ELECTIVE_PREREQUISITES: Map<String, List<String>> =
    COURSE_PREREQUISITES.filterKeys { it in ELECTIVE_LEVELS }