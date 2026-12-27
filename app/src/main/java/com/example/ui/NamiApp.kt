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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.HandbookRepository
import com.example.model.AppTab
import com.example.model.GeneratedPdfInfo
import com.example.model.PartId
import com.example.model.PdfExportScope
import com.example.ui.theme.NamiTheme
import kotlinx.coroutines.launch

@Composable
fun NamiApp(vm: MainViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var openChapterId by remember { mutableStateOf<String?>(null) }
    var openTopicId by remember { mutableStateOf<String?>(null) }
    var openSubjectId by remember { mutableStateOf<String?>(null) }
    var pendingSavePdf by remember { mutableStateOf<GeneratedPdfInfo?>(null) }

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
        openChapterId = chId
        openTopicId = topicId
    }

    val onSelectTab: (AppTab) -> Unit = { tab ->
        currentTab = tab
        openChapterId = null
        openTopicId = null
        openSubjectId = null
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
            val inSubScreen = state.previewPdf != null || openChapterId != null || openSubjectId != null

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
                                onToggleBookmark = vm::toggleBookmark,
                                onAdjustFontScale = vm::adjustFontScale,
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
                                AppTab.HOME -> HomeScreen(
                                    state = state,
                                    onToggleDarkMode = vm::toggleDarkMode,
                                    onSelectRole = vm::selectRole,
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
                                    onSharePdf = sharePdf
                                )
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
                                    onToggleChecklistItem = vm::toggleChecklistItem,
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
