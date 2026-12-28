package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firebase.CloudSyncRepository
import com.example.firebase.UserHandbookState
import com.example.firebase.UserNote
import com.example.firebase.UserStaffProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

class CloudSyncViewModel(
    private val repository: CloudSyncRepository,
    val currentUserId: String,
    val displayName: String?
) : ViewModel() {

    val cloudPrefsState: StateFlow<CloudUiState<UserHandbookState?>> = repository.observeUserState(currentUserId)
        .map<UserHandbookState?, CloudUiState<UserHandbookState?>> { CloudUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing user state", rootError)
            emit(CloudUiState.Error(rootError.message ?: "Failed to sync preferences"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CloudUiState.Loading
        )

    val notesState: StateFlow<CloudUiState<List<UserNote>>> = repository.observeNotes(currentUserId)
        .map<List<UserNote>, CloudUiState<List<UserNote>>> { CloudUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing notes", rootError)
            emit(CloudUiState.Error(rootError.message ?: "Failed to load notes"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CloudUiState.Loading
        )

    val staffProfilesState: StateFlow<CloudUiState<Map<String, UserStaffProfile>>> = repository.observeStaffProfiles(currentUserId)
        .map<Map<String, UserStaffProfile>, CloudUiState<Map<String, UserStaffProfile>>> { CloudUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing staff profiles", rootError)
            emit(CloudUiState.Error(rootError.message ?: "Failed to load staff profiles"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CloudUiState.Loading
        )

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun syncPreferences(
        selectedRoleId: String,
        darkMode: Boolean,
        readerFontScale: Float,
        bookmarkedTopicIds: Set<String>,
        completedChecklistIds: Set<String>
    ) {
        viewModelScope.launch {
            val result = repository.saveUserState(
                userId = currentUserId,
                displayName = displayName,
                selectedRoleId = selectedRoleId,
                darkMode = darkMode,
                readerFontScale = readerFontScale.toDouble(),
                bookmarkedTopicIds = bookmarkedTopicIds.toList(),
                completedChecklistIds = completedChecklistIds.toList()
            )
            result.onFailure {
                _statusMessage.value = "نەتوانرا گۆڕانکارییەکان لە هەوردا پاشەکەوت بکرێن"
            }
        }
    }

    fun addNote(title: String, body: String, topicId: String? = null) {
        viewModelScope.launch {
            val result = repository.addNote(currentUserId, title, body, topicId)
            _statusMessage.value = if (result.isSuccess) "تێبینییەکە پاشەکەوت کرا" else "هەڵە لە پاشەکەوتکردنی تێبینی"
        }
    }

    fun updateNote(noteId: String, title: String, body: String, topicId: String? = null) {
        viewModelScope.launch {
            val result = repository.updateNote(currentUserId, noteId, title, body, topicId)
            _statusMessage.value = if (result.isSuccess) "تێبینییەکە نوێکرایەوە" else "هەڵە لە نوێکردنەوەی تێبینی"
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            val result = repository.deleteNote(currentUserId, noteId)
            _statusMessage.value = if (result.isSuccess) "تێبینییەکە سڕایەوە" else "هەڵە لە سڕینەوەی تێبینی"
        }
    }

    fun saveStaffProfile(staffId: String, profile: UserStaffProfile) {
        viewModelScope.launch {
            val result = repository.saveStaffProfile(currentUserId, staffId, profile)
            _statusMessage.value = if (result.isSuccess) "پرۆفایلی مامۆستا پاشەکەوت کرا" else "هەڵە لە پاشەکەوتکردنی پرۆفایل"
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    private companion object {
        const val TAG = "CloudSyncVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
