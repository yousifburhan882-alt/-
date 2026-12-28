package com.example.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserHandbookState(
    val userId: String = "",
    val displayName: String? = null,
    val selectedRoleId: String = "principal",
    val darkMode: Boolean = false,
    val readerFontScale: Double = 1.0,
    val bookmarkedTopicIds: List<String> = emptyList(),
    val completedChecklistIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val topicId: String? = null,
    val title: String = "",
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserStaffProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val roleTitle: String = "",
    val department: String = "",
    val qualification: String = "",
    val experienceYears: String = "",
    val gradesTaught: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val bio: String = "",
    val responsibilities: String = "",
    val achievements: String = "",
    val goals: String = "",
    val officeHours: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
