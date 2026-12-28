package com.example.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserState(userId: String): Flow<UserHandbookState?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserHandbookState::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveUserState(
        userId: String,
        displayName: String?,
        selectedRoleId: String,
        darkMode: Boolean,
        readerFontScale: Double,
        bookmarkedTopicIds: List<String>,
        completedChecklistIds: List<String>
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val safeRole = if (selectedRoleId in ALLOWED_ROLES) selectedRoleId else "principal"
            val safeScale = readerFontScale.coerceIn(0.85, 1.35)
            val safeBookmarks = bookmarkedTopicIds.take(100)
            val safeChecklist = completedChecklistIds.take(50)
            val safeDisplayName = displayName?.trim()?.take(120)?.takeIf { it.isNotEmpty() }

            val docRef = db.collection("users").document(uid)
            val existingSnap = docRef.get().await()

            if (!existingSnap.exists()) {
                val createPayload = buildMap<String, Any> {
                    put("userId", uid)
                    if (safeDisplayName != null) put("displayName", safeDisplayName)
                    put("selectedRoleId", safeRole)
                    put("darkMode", darkMode)
                    put("readerFontScale", safeScale)
                    put("bookmarkedTopicIds", safeBookmarks)
                    put("completedChecklistIds", safeChecklist)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(createPayload).await()
            } else {
                val updatePayload = buildMap<String, Any> {
                    if (safeDisplayName != null) put("displayName", safeDisplayName)
                    put("selectedRoleId", safeRole)
                    put("darkMode", darkMode)
                    put("readerFontScale", safeScale)
                    put("bookmarkedTopicIds", safeBookmarks)
                    put("completedChecklistIds", safeChecklist)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeNotes(userId: String): Flow<List<UserNote>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/notes"
        emitAll(
            db.collection("users").document(uid).collection("notes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addNote(
        userId: String,
        title: String,
        body: String,
        topicId: String? = null
    ): Result<Unit> {
        val basePath = "users/$userId/notes"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val cleanTitle = title.trim()
            val cleanBody = body.trim()
            val cleanTopicId = topicId?.trim()?.take(128)?.takeIf { it.isNotEmpty() }
            require(cleanTitle.length in 1..120) { "Title must be 1 to 120 characters." }
            require(cleanBody.length in 1..2000) { "Note body must be 1 to 2000 characters." }

            val docRef = db.collection("users").document(uid).collection("notes").document()
            val payload = buildMap<String, Any> {
                put("userId", uid)
                if (cleanTopicId != null) put("topicId", cleanTopicId)
                put("title", cleanTitle)
                put("body", cleanBody)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, basePath)
            Result.failure(e)
        }
    }

    suspend fun updateNote(
        userId: String,
        noteId: String,
        title: String,
        body: String,
        topicId: String? = null
    ): Result<Unit> {
        val docPath = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(noteId.isNotBlank()) { "Note ID must not be blank." }
            val cleanTitle = title.trim()
            val cleanBody = body.trim()
            val cleanTopicId = topicId?.trim()?.take(128)?.takeIf { it.isNotEmpty() }
            require(cleanTitle.length in 1..120) { "Title must be 1 to 120 characters." }
            require(cleanBody.length in 1..2000) { "Note body must be 1 to 2000 characters." }

            val payload = buildMap<String, Any> {
                if (cleanTopicId != null) put("topicId", cleanTopicId)
                put("title", cleanTitle)
                put("body", cleanBody)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).collection("notes").document(noteId)
                .update(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(userId: String, noteId: String): Result<Unit> {
        val docPath = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user delete." }
            require(noteId.isNotBlank()) { "Note ID must not be blank." }
            db.collection("users").document(uid).collection("notes").document(noteId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeStaffProfiles(userId: String): Flow<Map<String, UserStaffProfile>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/staff_profiles"
        emitAll(
            db.collection("users").document(uid).collection("staff_profiles")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserStaffProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .associateBy { it.id }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveStaffProfile(
        userId: String,
        staffId: String,
        profile: UserStaffProfile
    ): Result<Unit> {
        val docPath = "users/$userId/staff_profiles/$staffId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(staffId.isNotBlank()) { "Staff ID must not be blank." }
            val cleanName = profile.fullName.trim().take(120)
            val cleanRole = profile.roleTitle.trim().take(160)
            require(cleanName.isNotEmpty()) { "Staff name is required." }
            require(cleanRole.isNotEmpty()) { "Staff role title is required." }

            val fields = buildMap<String, Any> {
                put("fullName", cleanName)
                put("roleTitle", cleanRole)
                put("department", profile.department.trim().take(120))
                put("qualification", profile.qualification.trim().take(300))
                put("experienceYears", profile.experienceYears.trim().take(80))
                put("gradesTaught", profile.gradesTaught.trim().take(200))
                put("phoneNumber", profile.phoneNumber.trim().take(60))
                put("email", profile.email.trim().take(120))
                put("bio", profile.bio.trim().take(1500))
                put("responsibilities", profile.responsibilities.trim().take(1000))
                put("achievements", profile.achievements.trim().take(1000))
                put("goals", profile.goals.trim().take(1000))
                put("officeHours", profile.officeHours.trim().take(200))
                put("updatedAt", FieldValue.serverTimestamp())
            }

            val docRef = db.collection("users").document(uid).collection("staff_profiles").document(staffId)
            val existingSnap = docRef.get().await()
            if (!existingSnap.exists()) {
                val createPayload = fields.toMutableMap().apply {
                    put("userId", uid)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                docRef.set(createPayload).await()
            } else {
                docRef.update(fields).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private companion object {
        val ALLOWED_ROLES = setOf("principal", "teacher", "counselor", "parent")
    }
}
