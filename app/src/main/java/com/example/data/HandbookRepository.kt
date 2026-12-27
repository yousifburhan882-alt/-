package com.example.data

import com.example.model.ChecklistItem
import com.example.model.CommitteeMember
import com.example.model.HandbookChapter
import com.example.model.HandbookTopic
import com.example.model.PartId
import com.example.model.PriorityStep
import com.example.model.SubjectGuide

object HandbookRepository {

    val chaptersPart1: List<HandbookChapter> =
        Part1PhilosophyHrData.chapters + Part1CurriculumPsychData.chapters

    val chaptersPart2: List<HandbookChapter> =
        Part2AdminStaffData.chapters + Part2QualityStudentFamilyData.chapters

    val allChapters: List<HandbookChapter> = chaptersPart1 + chaptersPart2

    val allSubjects: List<SubjectGuide> =
        SubjectGuidesLanguagesData.subjects +
            SubjectGuidesStemData.subjects +
            SubjectGuidesArtsSportsData.subjects

    val committeeMembers: List<CommitteeMember> = HandbookMetaData.committeeMembers
    val prioritySteps: List<PriorityStep> = HandbookMetaData.prioritySteps
    val readinessChecklist: List<ChecklistItem> = HandbookMetaData.readinessChecklist

    val totalTopicsCount: Int get() = allChapters.sumOf { it.topics.size }
    val totalMethodsCount: Int get() = allSubjects.sumOf { it.methods.size }

    fun chaptersForPart(partId: PartId): List<HandbookChapter> =
        when (partId) {
            PartId.PART_1 -> chaptersPart1
            PartId.PART_2 -> chaptersPart2
        }

    fun findChapter(chapterId: String): HandbookChapter? =
        allChapters.firstOrNull { it.id == chapterId }

    fun findTopic(topicId: String): Pair<HandbookChapter, HandbookTopic>? {
        for (chapter in allChapters) {
            val topic = chapter.topics.firstOrNull { it.id == topicId }
            if (topic != null) return chapter to topic
        }
        return null
    }

    fun findSubject(subjectId: String): SubjectGuide? =
        allSubjects.firstOrNull { it.id == subjectId }

    fun searchTopics(query: String, partId: PartId? = null): List<Pair<HandbookChapter, HandbookTopic>> {
        val q = query.trim().lowercase()
        val chapters = if (partId == null) allChapters else chaptersForPart(partId)
        if (q.isEmpty()) return emptyList()
        val results = mutableListOf<Pair<HandbookChapter, HandbookTopic>>()
        for (chapter in chapters) {
            for (topic in chapter.topics) {
                val matched = topic.title.lowercase().contains(q) ||
                    topic.summary.lowercase().contains(q) ||
                    topic.tags.any { it.lowercase().contains(q) } ||
                    topic.blocks.any { b ->
                        b.title?.lowercase()?.contains(q) == true ||
                            b.body.lowercase().contains(q) ||
                            b.items.any { it.lowercase().contains(q) }
                    }
                if (matched) results.add(chapter to topic)
            }
        }
        return results
    }

    fun searchSubjects(query: String): List<SubjectGuide> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return allSubjects
        return allSubjects.filter { s ->
            s.titleKu.lowercase().contains(q) ||
                s.titleEn.lowercase().contains(q) ||
                s.overview.lowercase().contains(q) ||
                s.methods.any { m ->
                    m.title.lowercase().contains(q) || m.explanation.lowercase().contains(q)
                }
        }
    }
}
