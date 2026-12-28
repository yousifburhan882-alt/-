package com.example.ui

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.HandbookRepository
import com.example.data.SchoolStaffData
import com.example.firebase.CloudSyncRepository
import com.example.firebase.authStateFlow
import com.example.firebase.signOutUser
import com.example.model.AppTab
import com.example.model.GeneratedPdfInfo
import com.example.model.PartId
import com.example.model.PdfExportScope
import com.example.model.StaffMemberInfo
import com.example.ui.theme.NamiTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@Composable
fun NamiApp() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    NamiTheme(darkTheme = false) {
        if (user == null) {
            AuthScreen(
                onAuthSuccess = { /* authStateFlow updates automatically */ }
            )
        } else {
            key(user.uid) {
                AuthenticatedNamiApp(
                    currentUserId = user.uid,
                    displayName = user.displayName,
                    userEmail = user.email
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedNamiApp(
    currentUserId: String,
    displayName: String?,
    userEmail: String?,
    vm: MainViewModel = viewModel()
) {
    val cloudVm: CloudSyncViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                CloudSyncViewModel(
                    repository = CloudSyncRepository(db),
                    currentUserId = currentUserId,
                    displayName = displayName
                )
            }
        }
    )

    val state by vm.uiState.collectAsStateWithLifecycle()
    val cloudPrefsState by cloudVm.cloudPrefsState.collectAsStateWithLifecycle()
    val notesState by cloudVm.notesState.collectAsStateWithLifecycle()
    val staffProfilesState by cloudVm.staffProfilesState.collectAsStateWithLifecycle()
    val statusMessage by cloudVm.statusMessage.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var hasHydratedCloudPrefs by remember(currentUserId) { mutableStateOf(false) }

    LaunchedEffect(cloudPrefsState) {
        val loaded = cloudPrefsState
        if (!hasHydratedCloudPrefs && loaded is CloudUiState.Success) {
            val remote = loaded.data
            if (remote != null) {
                vm.applyCloudPreferences(
                    roleId = remote.selectedRoleId,
                    darkMode = remote.darkMode,
                    readerFontScale = remote.readerFontScale.toFloat(),
                    bookmarks = remote.bookmarkedTopicIds.toSet(),
                    checklist = remote.completedChecklistIds.toSet()
                )
            }
            hasHydratedCloudPrefs = true
        }
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            cloudVm.clearStatusMessage()
        }
    }

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var openChapterId by remember { mutableStateOf<String?>(null) }
    var openTopicId by remember { mutableStateOf<String?>(null) }
    var openSubjectId by remember { mutableStateOf<String?>(null) }
    var openNotes by remember { mutableStateOf(false) }
    var openStaff by remember { mutableStateOf(false) }
    var selectedStaffId by remember { mutableStateOf<String?>(null) }
    var pendingSavePdf by remember { mutableStateOf<GeneratedPdfInfo?>(null) }

    val pushPrefsToCloud: (
        roleId: String,
        darkMode: Boolean,
        fontScale: Float,
        bookmarks: Set<String>,
        checklist: Set<String>
    ) -> Unit = { roleId, darkMode, fontScale, bookmarks, checklist ->
        if (hasHydratedCloudPrefs) {
            cloudVm.syncPreferences(roleId, darkMode, fontScale, bookmarks, checklist)
        }
    }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val info = pendingSavePdf
        pendingSavePdf = null
        if (uri != null && info != null) {
            coroutineScope.launch {
                val ok = vm.copyPdfToUri(info, uri)
                Toast.makeText(
                    context,
                    if (ok) "PDF بە سەرکەوتوویی پاشەکەوت کرا" else "نەتوانرا PDF پاشەکەوت بکرێت",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val sharePdf: (GeneratedPdfInfo) -> Unit = { info ->
        runCatching {
            val intent = vm.buildShareIntent(info)
            context.startActivity(Intent.createChooser(intent, info.titleKu))
        }
    }

    val savePdf: (GeneratedPdfInfo) -> Unit = { info ->
        pendingSavePdf = info
        savePdfLauncher.launch("${info.scopeKey}.pdf")
    }

    val navigateToChapter: (String, String?) -> Unit = { chId, topicId ->
        openSubjectId = null
        openNotes = false
        openStaff = false
        selectedStaffId = null
        openChapterId = chId
        openTopicId = topicId
    }

    val onSelectTab: (AppTab) -> Unit = { tab ->
        currentTab = tab
        openChapterId = null
        openTopicId = null
        openSubjectId = null
        openNotes = false
        openStaff = false
        selectedStaffId = null
        vm.closePreview()
    }

    val tabIcon: (AppTab) -> androidx.compose.ui.graphics.vector.ImageVector = { tab ->
        when (tab) {
            AppTab.HOME -> Icons.Filled.Home
            AppTab.PART_1 -> Icons.AutoMirrored.Filled.MenuBook
            AppTab.PART_2 -> Icons.Filled.AutoStories
            AppTab.SUBJECTS -> Icons.Filled.LibraryBooks
            AppTab.ROADMAP -> Icons.Filled.PriorityHigh
            AppTab.PDF -> Icons.Filled.PictureAsPdf
        }
    }

    NamiTheme(darkTheme = state.prefs.darkMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 680.dp
            val inSubScreen = state.previewPdf != null || openChapterId != null || openSubjectId != null || openNotes || openStaff || selectedStaffId != null

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail && !inSubScreen) {
                        NavigationBar {
                            AppTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = currentTab == tab,
                                    onClick = { onSelectTab(tab) },
                                    icon = { Icon(tabIcon(tab), contentDescription = tab.labelKu) },
                                    label = { Text(tab.labelKu, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && !inSubScreen) {
                        NavigationRail {
                            AppTab.entries.forEach { tab ->
                                NavigationRailItem(
                                    selected = currentTab == tab,
                                    onClick = { onSelectTab(tab) },
                                    icon = { Icon(tabIcon(tab), contentDescription = tab.labelKu) },
                                    label = { Text(tab.labelKu, maxLines = 1) }
                                )
                            }
                        }
                    }

                    val previewInfo = state.previewPdf
                    val activeChapter = openChapterId?.let { HandbookRepository.findChapter(it) }
                    val activeSubject = openSubjectId?.let { HandbookRepository.findSubject(it) }
                    val activeStaff: StaffMemberInfo? = selectedStaffId?.let { SchoolStaffData.findStaff(it) }
                    val staffProfilesMap = (staffProfilesState as? CloudUiState.Success)?.data ?: emptyMap()

                    when {
                        previewInfo != null -> {
                            PdfPreviewScreen(
                                pdfInfo = previewInfo,
                                loadPage = { path, idx -> vm.loadPdfPreviewPage(path, idx) },
                                onBack = { vm.closePreview() },
                                onShare = { sharePdf(previewInfo) },
                                onSave = { savePdf(previewInfo) }
                            )
                        }
                        activeStaff != null -> {
                            StaffProfileDetailScreen(
                                member = activeStaff,
                                savedProfile = staffProfilesMap[activeStaff.id],
                                onBack = { selectedStaffId = null },
                                onSaveProfile = { updated -> cloudVm.saveStaffProfile(activeStaff.id, updated) }
                            )
                        }
                        openStaff -> {
                            StaffDirectoryScreen(
                                profilesMap = staffProfilesMap,
                                onBack = { openStaff = false },
                                onOpenStaffProfile = { selectedStaffId = it.id }
                            )
                        }
                        openNotes -> {
                            NotesScreen(
                                notesState = notesState,
                                onBack = { openNotes = false },
                                onAddNote = { t, b -> cloudVm.addNote(t, b) },
                                onUpdateNote = { id, t, b -> cloudVm.updateNote(id, t, b) },
                                onDeleteNote = { id -> cloudVm.deleteNote(id) }
                            )
                        }
                        activeChapter != null -> {
                            ChapterReaderScreen(
                                chapter = activeChapter,
                                initialTopicId = openTopicId,
                                bookmarkedIds = state.prefs.bookmarkedTopicIds,
                                fontScale = state.prefs.readerFontScale,
                                onBack = {
                                    openChapterId = null
                                    openTopicId = null
                                },
                                onToggleBookmark = { topicId ->
                                    val nextBookmarks = if (state.prefs.bookmarkedTopicIds.contains(topicId))
                                        state.prefs.bookmarkedTopicIds - topicId else state.prefs.bookmarkedTopicIds + topicId
                                    vm.toggleBookmark(topicId)
                                    pushPrefsToCloud(
                                        state.prefs.selectedUserRoleId,
                                        state.prefs.darkMode,
                                        state.prefs.readerFontScale,
                                        nextBookmarks,
                                        state.prefs.completedChecklistIds
                                    )
                                },
                                onAdjustFontScale = { delta ->
                                    val nextScale = (state.prefs.readerFontScale + delta).coerceIn(0.85f, 1.35f)
                                    vm.adjustFontScale(delta)
                                    pushPrefsToCloud(
                                        state.prefs.selectedUserRoleId,
                                        state.prefs.darkMode,
                                        nextScale,
                                        state.prefs.bookmarkedTopicIds,
                                        state.prefs.completedChecklistIds
                                    )
                                },
                                onExportChapterPdf = { scope ->
                                    currentTab = AppTab.PDF
                                    openChapterId = null
                                    vm.generatePdf(scope, openPreviewWhenDone = true)
                                },
                                onShareTopic = { ch, topic ->
                                    runCatching {
                                        val intent = vm.buildTopicShareIntent(ch, topic)
                                        context.startActivity(Intent.createChooser(intent, topic.title))
                                    }
                                }
                            )
                        }
                        activeSubject != null -> {
                            SubjectDetailScreen(
                                subject = activeSubject,
                                fontScale = state.prefs.readerFontScale,
                                onBack = { openSubjectId = null },
                                onExportSubjectPdf = { scope ->
                                    currentTab = AppTab.PDF
                                    openSubjectId = null
                                    vm.generatePdf(scope, openPreviewWhenDone = true)
                                },
                                onShareMethod = { subj, method ->
                                    runCatching {
                                        val intent = vm.buildMethodShareIntent(subj, method)
                                        context.startActivity(Intent.createChooser(intent, method.title))
                                    }
                                }
                            )
                        }
                        else -> {
                            when (currentTab) {
                                AppTab.HOME -> {
                                    val notesCount = (notesState as? CloudUiState.Success)?.data?.size ?: 0
                                    val staffCompletedCount = staffProfilesMap.values.count {
                                        it.qualification.isNotBlank() || it.bio.isNotBlank() ||
                                            it.experienceYears.isNotBlank() || it.gradesTaught.isNotBlank() ||
                                            it.phoneNumber.isNotBlank() || it.responsibilities.isNotBlank() ||
                                            it.achievements.isNotBlank() || it.goals.isNotBlank()
                                    }
                                    HomeScreen(
                                        state = state,
                                        onToggleDarkMode = {
                                            val nextDark = !state.prefs.darkMode
                                            vm.toggleDarkMode()
                                            pushPrefsToCloud(
                                                state.prefs.selectedUserRoleId,
                                                nextDark,
                                                state.prefs.readerFontScale,
                                                state.prefs.bookmarkedTopicIds,
                                                state.prefs.completedChecklistIds
                                            )
                                        },
                                        onSelectRole = { role ->
                                            vm.selectRole(role)
                                            pushPrefsToCloud(
                                                role.id,
                                                state.prefs.darkMode,
                                                state.prefs.readerFontScale,
                                                state.prefs.bookmarkedTopicIds,
                                                state.prefs.completedChecklistIds
                                            )
                                        },
                                        onOpenPart = { part ->
                                            currentTab = if (part == PartId.PART_1) AppTab.PART_1 else AppTab.PART_2
                                        },
                                        onOpenChapter = navigateToChapter,
                                        onOpenSubjects = { currentTab = AppTab.SUBJECTS },
                                        onOpenRoadmap = { currentTab = AppTab.ROADMAP },
                                        onOpenPdfStudio = { currentTab = AppTab.PDF },
                                        onGenerateFullPdf = {
                                            vm.generatePdf(PdfExportScope.FullBook, openPreviewWhenDone = false)
                                        },
                                        onPreviewPdf = vm::openPreview,
                                        onSharePdf = sharePdf,
                                        userDisplayName = displayName,
                                        userEmail = userEmail,
                                        notesCount = notesCount,
                                        staffCompletedCount = staffCompletedCount,
                                        onOpenNotes = { openNotes = true },
                                        onOpenStaff = { openStaff = true },
                                        onSignOut = {
                                            signOutUser(credentialManager, coroutineScope)
                                        }
                                    )
                                }
                                AppTab.PART_1 -> BookBrowserScreen(
                                    partId = PartId.PART_1,
                                    bookmarkedIds = state.prefs.bookmarkedTopicIds,
                                    onOpenChapter = { navigateToChapter(it, null) },
                                    onExportPartPdf = { part ->
                                        currentTab = AppTab.PDF
                                        vm.generatePdf(PdfExportScope.SinglePart(part), openPreviewWhenDone = true)
                                    }
                                )
                                AppTab.PART_2 -> BookBrowserScreen(
                                    partId = PartId.PART_2,
                                    bookmarkedIds = state.prefs.bookmarkedTopicIds,
                                    onOpenChapter = { navigateToChapter(it, null) },
                                    onExportPartPdf = { part ->
                                        currentTab = AppTab.PDF
                                        vm.generatePdf(PdfExportScope.SinglePart(part), openPreviewWhenDone = true)
                                    }
                                )
                                AppTab.SUBJECTS -> SubjectsScreen(
                                    onOpenSubject = { openSubjectId = it },
                                    onExportAllSubjectsPdf = {
                                        currentTab = AppTab.PDF
                                        vm.generatePdf(PdfExportScope.AllSubjects, openPreviewWhenDone = true)
                                    }
                                )
                                AppTab.ROADMAP -> RoadmapScreen(
                                    completedChecklistIds = state.prefs.completedChecklistIds,
                                    onToggleChecklistItem = { itemId ->
                                        val nextChecklist = if (state.prefs.completedChecklistIds.contains(itemId))
                                            state.prefs.completedChecklistIds - itemId else state.prefs.completedChecklistIds + itemId
                                        vm.toggleChecklistItem(itemId)
                                        pushPrefsToCloud(
                                            state.prefs.selectedUserRoleId,
                                            state.prefs.darkMode,
                                            state.prefs.readerFontScale,
                                            state.prefs.bookmarkedTopicIds,
                                            nextChecklist
                                        )
                                    },
                                    onOpenChapter = { navigateToChapter(it, null) },
                                    onExportCommitteePdf = {
                                        currentTab = AppTab.PDF
                                        vm.generatePdf(PdfExportScope.CommitteeAndPriority, openPreviewWhenDone = true)
                                    }
                                )
                                AppTab.PDF -> PdfStudioScreen(
                                    state = state,
                                    formatFileSize = vm::formatFileSize,
                                    onGeneratePdf = { vm.generatePdf(it, openPreviewWhenDone = false) },
                                    onPreviewPdf = vm::openPreview,
                                    onSharePdf = sharePdf,
                                    onSavePdf = savePdf,
                                    onClearError = vm::clearPdfError
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
