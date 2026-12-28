package com.example.model

enum class PartId(val number: Int, val titleKu: String, val shortTitleKu: String, val subtitleKu: String) {
    PART_1(
        number = 1,
        titleKu = "بەشی یەکەم: بناغەی سیستەم و بەڕێوەبردن",
        shortTitleKu = "بەشی یەکەم",
        subtitleKu = "فەلسەفە، سەرچاوەی مرۆیی، کەسایەتی، پرۆگرام، ستراتیژی فینلەندی، ڕێنماییکاری، ADHD و کەرتە پاڵپشتییەکان"
    ),
    PART_2(
        number = 2,
        titleKu = "بەشی دووەم: ستانداردە نێودەوڵەتییەکان و تەواوکاری",
        shortTitleKu = "بەشی دووەم",
        subtitleKu = "KPI، بەڕێوەبردنی قەیران، چاودێری وانە، کواڵیتی ئەکادیمی، AI، پاراستنی منداڵ و هاوبەشی خێزان"
    )
}

enum class BlockStyle {
    TEXT,
    BULLETS,
    NUMBERED,
    CALLOUT_INFO,
    CALLOUT_WARNING,
    CALLOUT_ACTION,
    TABLE
}

data class ContentBlock(
    val style: BlockStyle,
    val title: String? = null,
    val body: String = "",
    val items: List<String> = emptyList(),
    val tableHeaders: List<String> = emptyList(),
    val tableRows: List<List<String>> = emptyList()
)

data class HandbookTopic(
    val id: String,
    val code: String,
    val title: String,
    val summary: String,
    val tags: List<String> = emptyList(),
    val blocks: List<ContentBlock>
)

data class HandbookChapter(
    val id: String,
    val partId: PartId,
    val number: Int,
    val title: String,
    val subtitle: String,
    val accentHex: Long,
    val topics: List<HandbookTopic>
)

enum class SubjectCategory(val titleKu: String) {
    LANGUAGES("زمانەکان"),
    STEM("زانست و تەکنەلۆژیا"),
    HUMANITIES_ARTS("کۆمەڵایەتی، هونەر و وەرزش")
}

data class TeachingMethod(
    val number: Int,
    val title: String,
    val explanation: String,
    val practicalExample: String
)

data class SubjectGuide(
    val id: String,
    val number: Int,
    val titleKu: String,
    val titleEn: String,
    val category: SubjectCategory,
    val overview: String,
    val playTherapyTip: String,
    val methods: List<TeachingMethod>
)

data class CommitteeMember(
    val id: String,
    val roleTitle: String,
    val expertiseSummary: String,
    val focusChapterHint: String
)

enum class PriorityTier(val labelKu: String, val badgeOrder: Int) {
    URGENT("زۆر پەلە و یەکەم هەنگاو", 1),
    NEEDED("پێویست لە سەرەتای وەرزدا", 2),
    ONGOING("بەردەوام و ستراتیژی", 3)
}

data class PriorityStep(
    val id: String,
    val order: Int,
    val title: String,
    val tier: PriorityTier,
    val timeframe: String,
    val targetChapterId: String,
    val reason: String,
    val actionSummary: String
)

data class ChecklistItem(
    val id: String,
    val title: String,
    val category: String,
    val ownerRole: String
)

sealed interface PdfExportScope {
    val key: String
    val fileSlug: String
    val titleKu: String
    val subtitleKu: String

    data object FullBook : PdfExportScope {
        override val key = "full_book"
        override val fileSlug = "nami_handbook_full_2026_2027"
        override val titleKu = "تەواوی کتێب و ڕێبەری قوتابخانە"
        override val subtitleKu = "بەرگ + لیژنە + نەخشەڕێگا + بەشی ١ + بەشی ٢ + ١٩ وانە + لیستی ئامادەکاری"
    }

    data object CommitteeAndPriority : PdfExportScope {
        override val key = "committee_priority"
        override val fileSlug = "nami_priority_roadmap_2026_2027"
        override val titleKu = "ڕاپۆرتی لیژنەی پسپۆڕان و پێشینەکان"
        override val subtitleKu = "دەستەی پسپۆڕان، ڕیزبەندی کارە پەلەکان و لیستی چاودێری ئامادەکاری"
    }

    data class SinglePart(val partId: PartId) : PdfExportScope {
        override val key = "part_${partId.number}"
        override val fileSlug = "nami_part_${partId.number}_2026_2027"
        override val titleKu = partId.titleKu
        override val subtitleKu = partId.subtitleKu
    }

    data class SingleChapter(val chapterId: String, val chapterTitle: String, val partTitle: String) : PdfExportScope {
        override val key = "chapter_$chapterId"
        override val fileSlug = "nami_chapter_$chapterId"
        override val titleKu = chapterTitle
        override val subtitleKu = partTitle
    }

    data object AllSubjects : PdfExportScope {
        override val key = "all_subjects"
        override val fileSlug = "nami_all_19_subjects_methods"
        override val titleKu = "ڕێبەری ١٩ وانە و ١٩٠ ڕێگەی فێرکردن"
        override val subtitleKu = "بۆ هەر وانەیەک ١٠ ڕێگەی جیاواز بە نموونەی کرداری و چارەسەر بە یاری"
    }

    data class SingleSubject(val subjectId: String, val subjectTitle: String) : PdfExportScope {
        override val key = "subject_$subjectId"
        override val fileSlug = "nami_subject_$subjectId"
        override val titleKu = "ڕێبەری وانەی $subjectTitle"
        override val subtitleKu = "١٠ ڕێگەی وانەوتنەوەی جیاواز، نموونەی کرداری و بەستنەوە بە یاری"
    }
}

data class GeneratedPdfInfo(
    val scopeKey: String,
    val titleKu: String,
    val filePath: String,
    val pageCount: Int,
    val sizeBytes: Long,
    val createdAtMillis: Long
)

enum class AppTab(val labelKu: String) {
    HOME("سەرەکی"),
    PART_1("بەشی ١"),
    PART_2("بەشی ٢"),
    SUBJECTS("وانەکان"),
    ROADMAP("پێشینە"),
    PDF("PDF")
}

enum class UserRole(
    val id: String,
    val titleKu: String,
    val shortDescKu: String
) {
    PRINCIPAL(
        id = "principal",
        titleKu = "بەڕێوەبەر",
        shortDescKu = "بەڕێوەبردن، KPI، لیژنەکان و نەخشەڕێگای پەلە"
    ),
    TEACHER(
        id = "teacher",
        titleKu = "مامۆستا",
        shortDescKu = "١٩٠ ڕێگەی وانەوتنەوە، فینلەندی و ئاستی وانە"
    ),
    COUNSELOR(
        id = "counselor",
        titleKu = "ڕێنماییکار",
        shortDescKu = "ADHD، CBT، پاراستنی منداڵ و ڕێکخستنی خود"
    ),
    PARENT(
        id = "parent",
        titleKu = "بەخێوکار",
        shortDescKu = "هاوبەشی خێزان، ڕێبەری دایک و باوک و ئەرکی ماڵ"
    )
}

enum class StaffDepartment(val titleKu: String) {
    MANAGEMENT("بەڕێوەبردن و سەرپەرشتی"),
    COUNSELING("ڕێنماییکاری"),
    LANGUAGES("زمانەکان"),
    MATH_SCIENCE("بیرکاری و زانست"),
    HUMANITIES_ARTS("ئایین، کۆمەڵایەتی، هونەر و وەرزش")
}

data class StaffMemberInfo(
    val id: String,
    val order: Int,
    val fullName: String,
    val roleTitle: String,
    val department: StaffDepartment,
    val subjectHint: String
)
