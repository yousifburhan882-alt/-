package com.example.data

import com.example.model.BookPart
import com.example.model.ChecklistItem
import com.example.model.CommitteeMember
import com.example.model.HandbookChapter
import com.example.model.HandbookTopic
import com.example.model.PriorityRoadmapItem
import com.example.model.SubjectCategory
import com.example.model.SubjectGuide

class HandbookRepository {

    val chapters: List<HandbookChapter> =
        Part1PhilosophyHrData.chapters +
        Part1CurriculumPsychData.chapters +
        Part2AdminStaffData.chapters +
        Part2QualityStudentFamilyData.chapters

    val subjects: List<SubjectGuide> =
        SubjectGuidesLanguagesData.subjects +
        SubjectGuidesStemData.subjects +
        SubjectGuidesArtsSportsData.subjects

    val committee: List<CommitteeMember> = HandbookMetaData.committeeMembers
    val priorityRoadmap: List<PriorityRoadmapItem> = HandbookMetaData.priorityRoadmap
    val checklist: List<ChecklistItem> = HandbookMetaData.readinessChecklist

    val totalTopicsCount: Int get() = chapters.sumOf { it.topics.size }
    val totalMethodsCount: Int get() = subjects.sumOf { it.methods.size }

    fun chaptersByPart(part: BookPart): List<HandbookChapter> =
        chapters.filter { it.part == part }

    fun findChapter(chapterId: String): HandbookChapter? =
        chapters.firstOrNull { it.id == chapterId }

    fun findTopic(topicId: String): Pair<HandbookChapter, HandbookTopic>? {
        for (chapter in chapters) {
            val topic = chapter.topics.firstOrNull { it.id == topicId }
            if (topic != null) return chapter to topic
        }
        return null
    }

    fun findSubject(subjectId: String): SubjectGuide? =
        subjects.firstOrNull { it.id == subjectId }

    fun subjectsByCategory(category: SubjectCategory): List<SubjectGuide> =
        if (category == SubjectCategory.ALL) subjects
        else subjects.filter { it.category == category }

    fun searchTopics(query: String): List<Pair<HandbookChapter, HandbookTopic>> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val matches = mutableListOf<Pair<HandbookChapter, HandbookTopic>>()
        for (chapter in chapters) {
            for (topic in chapter.topics) {
                val hit = topic.title.lowercase().contains(q) ||
                    topic.summary.lowercase().contains(q) ||
                    topic.tag.lowercase().contains(q) ||
                    topic.blocks.any { b ->
                        (b.heading?.lowercase()?.contains(q) == true) ||
                        (b.paragraph?.lowercase()?.contains(q) == true) ||
                        (b.calloutTitle?.lowercase()?.contains(q) == true) ||
                        (b.calloutBody?.lowercase()?.contains(q) == true) ||
                        b.bullets.any { it.lowercase().contains(q) } ||
                        b.tableRows.any { it.first.lowercase().contains(q) || it.second.lowercase().contains(q) } ||
                        b.numberedItems.any { it.first.lowercase().contains(q) || it.second.lowercase().contains(q) }
                    }
                if (hit) matches.add(chapter to topic)
            }
        }
        return matches
    }

    fun searchSubjects(query: String): List<SubjectGuide> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return subjects
        return subjects.filter { s ->
            s.title.lowercase().contains(q) ||
                s.englishSubtitle.lowercase().contains(q) ||
                s.overview.lowercase().contains(q) ||
                s.methods.any { m ->
                    m.name.lowercase().contains(q) ||
                    m.purpose.lowercase().contains(q) ||
                    m.lessonExample.lowercase().contains(q)
                }
        }
    }
}
