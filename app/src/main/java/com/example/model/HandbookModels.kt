package com.example.model

enum class BookPart(
    val id: String,
    val numberKu: String,
    val title: String,
    val subtitle: String,
    val accentHex: Long
) {
    PART_1(
        id = "part_1",
        numberKu = "بەشی یەکەم",
        title = "بناغەی پەروەردەیی، کارگێڕی و دەروونی",
        subtitle = "هەموو ئەو بابەتانەی بناغەی سیستەمی قوتابخانەی نامی پێک دەهێنن",
        accentHex = 0xFF23666D
    ),
    PART_2(
        id = "part_2",
        numberKu = "بەشی دووەم",
        title = "سیستەم و دیسپلینی نوێی وەرزی دووەم",
        subtitle = "ستاندارد، پێوەر و ڕێکارە کارپێکراوەکانی دامەزراوەییبوون",
        accentHex = 0xFFC2305C
    )
}

data class CommitteeMember(
    val id: String,
    val roleTitle: String,
    val expertise: String,
    val keyContribution: String
)

data class PriorityRoadmapItem(
    val id: String,
    val orderNumber: Int,
    val phase: String,
    val title: String,
    val rationale: String,
    val targetChapterId: String,
    val targetWeek: String,
    val priorityLevel: String // زۆر بەپەلە / پێویست / بەردەوام
)

data class ContentBlock(
    val heading: String? = null,
    val paragraph: String? = null,
    val bullets: List<String> = emptyList(),
    val calloutTitle: String? = null,
    val calloutBody: String? = null,
    val tableRows: List<Pair<String, String>> = emptyList(),
    val numberedItems: List<Pair<String, String>> = emptyList()
)

data class HandbookTopic(
    val id: String,
    val chapterId: String,
    val title: String,
    val summary: String,
    val tag: String,
    val blocks: List<ContentBlock>
)

data class HandbookChapter(
    val id: String,
    val part: BookPart,
    val numberKu: String,
    val title: String,
    val subtitle: String,
    val leadExpert: String,
    val topics: List<HandbookTopic>
)

enum class SubjectCategory(val title: String) {
    ALL("هەمووان"),
    LANGUAGES("زمانەکان"),
    STEM("زانست و تەکنەلۆژیا"),
    HUMANITIES("کۆمەڵایەتی و بەها"),
    CREATIVE_SPORTS("هونەر، وەرزش و یاری")
}

data class TeachingMethod(
    val number: Int,
    val name: String,
    val purpose: String,
    val howToUse: String,
    val timeAndAge: String,
    val lessonExample: String
)

data class SubjectGuide(
    val id: String,
    val title: String,
    val englishSubtitle: String,
    val category: SubjectCategory,
    val expertRole: String,
    val overview: String,
    val semesterRule: String,
    val playIntegrationTip: String,
    val methods: List<TeachingMethod>
)

data class ChecklistItem(
    val id: String,
    val group: String,
    val text: String,
    val owner: String
)

sealed interface PdfExportScope {
    data object FullBook : PdfExportScope
    data class SinglePart(val part: BookPart) : PdfExportScope
    data class SingleChapter(val chapterId: String, val title: String) : PdfExportScope
    data object AllSubjects : PdfExportScope
    data class SingleSubject(val subjectId: String, val title: String) : PdfExportScope
    data object CommitteeAndPriority : PdfExportScope
}

data class PdfGenerationState(
    val isGenerating: Boolean = false,
    val progress: Float = 0f,
    val statusText: String = "",
    val lastGeneratedPath: String? = null,
    val lastGeneratedName: String? = null,
    val lastPageCount: Int = 0,
    val lastFileSizeKb: Long = 0,
    val errorMessage: String? = null
)

enum class UserRole(val id: String, val label: String, val subtitle: String) {
    PRINCIPAL("principal", "بەڕێوەبەر", "سیستەم، KPI و نەخشەڕێگا"),
    TEACHER("teacher", "مامۆستا", "١٩٠ میتۆد، ADHD و پۆل"),
    COUNSELOR("counselor", "ڕێنماییکار", "دەروونناسی، KiVa و پاراستن"),
    PARENT("parent", "بەخێوکار", "ڕێبەر، ئەرکی ماڵەوە و پەیوەندی");

    companion object {
        fun fromId(id: String?): UserRole =
            entries.firstOrNull { it.id == id } ?: PRINCIPAL
    }
}
