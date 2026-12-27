package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.PdfExportScope
import com.example.ui.theme.NamiTheme

@Composable
fun NamiApp(vm: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val darkPref by vm.darkModeEnabled.collectAsStateWithLifecycle()
    val isDark = darkPref ?: systemDark

    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val destination by vm.destination.collectAsStateWithLifecycle()
    val bookPartFilter by vm.bookPartFilter.collectAsStateWithLifecycle()
    val bookSearch by vm.bookSearchQuery.collectAsStateWithLifecycle()
    val bookmarksOnly by vm.showBookmarksOnly.collectAsStateWithLifecycle()
    val bookmarks by vm.bookmarkedTopics.collectAsStateWithLifecycle()
    val subjectCategory by vm.subjectCategory.collectAsStateWithLifecycle()
    val subjectSearch by vm.subjectSearchQuery.collectAsStateWithLifecycle()
    val checkedIds by vm.checkedChecklistIds.collectAsStateWithLifecycle()
    val pdfState by vm.pdfState.collectAsStateWithLifecycle()
    val fontScale by vm.readerFontScale.collectAsStateWithLifecycle()
    val selectedRole by vm.selectedRole.collectAsStateWithLifecycle()

    NamiTheme(darkTheme = isDark) {
        Crossfade(targetState = destination, label = "app_dest") { dest ->
            when (dest) {
                is AppDestination.ChapterReader -> {
                    val chapter = vm.repository.findChapter(dest.chapterId)
                    if (chapter != null) {
                        ChapterReaderScreen(
                            chapter = chapter,
                            highlightTopicId = dest.highlightTopicId,
                            fontScale = fontScale,
                            bookmarks = bookmarks,
                            onBack = vm::navigateBack,
                            onToggleBookmark = vm::toggleBookmark,
                            onFontScaleChange = vm::changeFontScale,
                            onExportChapterPdf = {
                                vm.generatePdf(
                                    PdfExportScope.SingleChapter(chapter.id, chapter.title),
                                    openAfterGenerate = true
                                )
                            },
                            onShareTopic = { topic ->
                                val text = buildString {
                                    appendLine("قوتابخانەی بنەڕەتیی نامیی ئینگلیزی (٢٠٢٦–٢٠٢٧)")
                                    appendLine("${chapter.part.numberKu} • ${chapter.title}")
                                    appendLine("بابەت: ${topic.title}")
                                    appendLine(topic.summary)
                                    topic.blocks.forEach { b ->
                                        b.heading?.let { appendLine("\n$it") }
                                        b.paragraph?.let { appendLine(it) }
                                        b.bullets.forEach { appendLine("• $it") }
                                        b.numberedItems.forEach { (k, v) -> appendLine("$k — $v") }
                                        b.tableRows.forEach { (k, v) -> appendLine("$k: $v") }
                                        if (b.calloutTitle != null || b.calloutBody != null) {
                                            appendLine("${b.calloutTitle.orEmpty()}: ${b.calloutBody.orEmpty()}")
                                        }
                                    }
                                }
                                val intent = vm.buildTextShareIntent(topic.title, text)
                                context.startActivity(android.content.Intent.createChooser(intent, "هاوبەشکردنی بابەت"))
                            }
                        )
                    } else {
                        vm.navigateBack()
                    }
                }

                is AppDestination.SubjectDetail -> {
                    val subject = vm.repository.findSubject(dest.subjectId)
                    if (subject != null) {
                        SubjectDetailScreen(
                            subject = subject,
                            onBack = vm::navigateBack,
                            onExportSubjectPdf = {
                                vm.generatePdf(
                                    PdfExportScope.SingleSubject(subject.id, subject.title),
                                    openAfterGenerate = true
                                )
                            },
                            onShareMethod = { method ->
                                val intent = vm.buildMethodShareIntent(subject.title, method)
                                context.startActivity(android.content.Intent.createChooser(intent, "هاوبەشکردنی میتۆد"))
                            }
                        )
                    } else {
                        vm.navigateBack()
                    }
                }

                is AppDestination.PdfPreview -> {
                    PdfPreviewScreen(
                        vm = vm,
                        filePath = dest.filePath,
                        title = dest.title,
                        onBack = vm::navigateBack
                    )
                }

                AppDestination.RootTabs -> {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 600.dp
                        Scaffold(
                            contentWindowInsets = WindowInsets.safeDrawing,
                            containerColor = MaterialTheme.colorScheme.background,
                            bottomBar = {
                                if (!useRail) {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ) {
                                        MainTab.entries.forEach { tab ->
                                            val selected = selectedTab == tab
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { vm.selectTab(tab) },
                                                icon = {
                                                    Icon(
                                                        imageVector = tabIcon(tab, selected),
                                                        contentDescription = tab.label
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = tab.label,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                },
                                                modifier = Modifier.testTag("nav_${tab.route}")
                                            )
                                        }
                                    }
                                }
                            }
                        ) { padding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(padding)
                            ) {
                                if (useRail) {
                                    NavigationRail(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ) {
                                        MainTab.entries.forEach { tab ->
                                            val selected = selectedTab == tab
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { vm.selectTab(tab) },
                                                icon = {
                                                    Icon(
                                                        imageVector = tabIcon(tab, selected),
                                                        contentDescription = tab.label
                                                    )
                                                },
                                                label = { Text(tab.label, maxLines = 1) },
                                                modifier = Modifier.testTag("rail_${tab.route}")
                                            )
                                        }
                                    }
                                }
                                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                    when (selectedTab) {
                                        MainTab.HOME -> HomeScreen(
                                            vm = vm,
                                            isDark = isDark,
                                            selectedRole = selectedRole,
                                            fontScale = fontScale,
                                            bookmarksCount = bookmarks.size,
                                            checkedCount = checkedIds.count { id -> vm.repository.checklist.any { it.id == id } },
                                            totalChecklist = vm.repository.checklist.size,
                                            pdfState = pdfState,
                                            onExportFullPdf = {
                                                val existing = pdfState.lastGeneratedPath
                                                if (!pdfState.isGenerating && existing != null) {
                                                    vm.openPdfPreview(
                                                        existing,
                                                        pdfState.lastGeneratedName ?: "Nami_Handbook.pdf"
                                                    )
                                                } else {
                                                    vm.selectTab(MainTab.PDF)
                                                    vm.generatePdf(PdfExportScope.FullBook)
                                                }
                                            }
                                        )
                                        MainTab.BOOK -> BookBrowserScreen(
                                            vm = vm,
                                            partFilter = bookPartFilter,
                                            searchQuery = bookSearch,
                                            bookmarksOnly = bookmarksOnly,
                                            bookmarks = bookmarks
                                        )
                                        MainTab.SUBJECTS -> SubjectsScreen(
                                            vm = vm,
                                            selectedCategory = subjectCategory,
                                            searchQuery = subjectSearch
                                        )
                                        MainTab.ROADMAP -> RoadmapScreen(
                                            vm = vm,
                                            checkedIds = checkedIds
                                        )
                                        MainTab.PDF -> PdfStudioScreen(
                                            vm = vm,
                                            pdfState = pdfState
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    MainTab.BOOK -> if (selected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
    MainTab.SUBJECTS -> if (selected) Icons.Rounded.School else Icons.Outlined.School
    MainTab.ROADMAP -> if (selected) Icons.Rounded.Checklist else Icons.Outlined.Checklist
    MainTab.PDF -> if (selected) Icons.Rounded.PictureAsPdf else Icons.Outlined.PictureAsPdf
}
