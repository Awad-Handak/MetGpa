package com.example.metgpa

data class CatalogCourse(val code: String, val name: String)

object CourseCatalog {

    // القايمة مأخوذة من الخريطة الرسمية. لو فيه مادة ناقصة، ضيفها هنا بنفس الشكل
    private val courses = listOf(
        CatalogCourse("CS 111", "مقدمة في الحاسبات"),
        CatalogCourse("CS 112", "برمجة الحاسبات"),
        CatalogCourse("BS 113", "فيزياء"),
        CatalogCourse("BS 114", "التفاضل والتكامل"),
        CatalogCourse("HU 115", "اللغة الإنجليزية"),
        CatalogCourse("HU 116", "مقدمة في علوم البيئة"),
        CatalogCourse("CS 121", "البرمجة الشيئية"),
        CatalogCourse("CS 123", "مقدمة في قواعد البيانات"),
        CatalogCourse("BS 122", "الإلكترونيات"),
        CatalogCourse("BS 124", "الجبر الخطي"),
        CatalogCourse("BS 125", "الرياضيات غير المتصلة"),
        CatalogCourse("HU 126", "حقوق الإنسان"),
        CatalogCourse("BS 211", "تصميم منطقي"),
        CatalogCourse("CS 212", "هياكل البيانات"),
        CatalogCourse("CS 213", "أساسيات الوسائط"),
        CatalogCourse("BS 214", "احتمالات وإحصاء"),
        CatalogCourse("HU 215", "إدارة الأعمال"),
        CatalogCourse("HU 216", "ضبط وتوكيد الجودة"),
        CatalogCourse("CS 221", "معالجة الملفات"),
        CatalogCourse("CS 222", "برمجة الويب"),
        CatalogCourse("CS 223", "لغة التجميع"),
        CatalogCourse("CS 224", "تحليل وتصميم النظم"),
        CatalogCourse("BS 225", "بحوث العمليات"),
        CatalogCourse("HU 226", "مناقشات العمل"),
        CatalogCourse("BS 231", "معادلات تفاضلية"),
        CatalogCourse("BS 232", "تحليل عددي"),
        CatalogCourse("CS 311", "بناء الحاسب"),
        CatalogCourse("CS 312", "تطوير تطبيقات الجوال"),
        CatalogCourse("CS 313", "هندسة البرمجيات"),
        CatalogCourse("CS 314", "تحليل الخوارزميات"),
        CatalogCourse("CS 321", "البرمجة المنطقية"),
        CatalogCourse("CS 322", "شبكات الحاسب"),
        CatalogCourse("CS 323", "الرسم بالحاسب"),
        CatalogCourse("CS 324", "نظرية وتصميم المترجمات"),
        CatalogCourse("CS 331", "نظم المعلومات الجغرافية"),
        CatalogCourse("CS 332", "إدارة البيانات الضخمة"),
        CatalogCourse("CS 333", "طرق اتصال الإنسان بالحاسب"),
        CatalogCourse("CS 334", "أمن المعلومات"),
        CatalogCourse("CS 335", "الشبكات العصبية والتعلم العميق"),
        CatalogCourse("CS 336", "النظم الخبيرة"),
        CatalogCourse("CS 337", "معالجة الإشارات الرقمية"),
        CatalogCourse("CS 338", "النمذجة والمحاكاة"),
        CatalogCourse("CS 339", "موضوعات مختارة في علوم الحاسب - مستوى 3"),
        CatalogCourse("CS 411", "الذكاء الاصطناعي"),
        CatalogCourse("CS 412", "اللغات الديناميكية"),
        CatalogCourse("CS 413", "معالجة الصور الرقمية"),
        CatalogCourse("CS 414", "مشروع التخرج 1"),
        CatalogCourse("CS 421", "اتصال البيانات"),
        CatalogCourse("CS 422", "نظريات نظم التشغيل"),
        CatalogCourse("CS 423", "مشروع التخرج 2"),
        CatalogCourse("CS 430", "موضوعات مختارة في علوم الحاسب - مستوى 4"),
        CatalogCourse("CS 431", "النظم المتضمنة وإنترنت الأشياء"),
        CatalogCourse("CS 432", "نظم الرؤية بالحاسب"),
        CatalogCourse("CS 433", "روبوتات"),
        CatalogCourse("CS 434", "المعالجة المتوازية"),
        CatalogCourse("CS 435", "الأنظمة الموزعة"),
        CatalogCourse("CS 436", "تعلم الآلة"),
        CatalogCourse("CS 437", "الواقع الافتراضي"),
        CatalogCourse("CS 438", "الشبكات اللاسلكية"),
        CatalogCourse("CS 439", "تعريب الحاسبات")
    )

    // بتشيل الفروق في كتابة الحروف العربية، عشان "الالكترونيات" و"الإلكترونيات" يتلاقوا
    private fun normalize(text: String): String =
        text.replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace(" ", "")
            .lowercase()
    fun all(): List<CatalogCourse> = courses
    fun search(query: String, limit: Int = 6): List<CatalogCourse> {
        val q = normalize(query)
        if (q.isEmpty()) return emptyList()
        return courses
            .filter { normalize(it.name).contains(q) || normalize(it.code).contains(q) }
            .take(limit)
    }
}