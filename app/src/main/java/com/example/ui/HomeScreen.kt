package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HandbookMetaData
import com.example.data.HandbookRepository
import com.example.model.GeneratedPdfInfo
import com.example.model.PartId
import com.example.model.PdfExportScope
import com.example.model.UserRole
import com.example.ui.theme.LatinDisplayFont
import com.example.ui.theme.NamiRose
import com.example.ui.theme.NamiRoseDeep
import com.example.ui.theme.NamiTeal
import com.example.ui.theme.NamiTealDeep
import com.example.ui.theme.NamiTealInk

@Composable
fun HomeScreen(
    state: NamiUiState,
    onToggleDarkMode: () -> Unit,
    onSelectRole: (UserRole) -> Unit,
    onOpenPart: (PartId) -> Unit,
    onOpenChapter: (String, String?) -> Unit,
    onOpenSubjects: () -> Unit,
    onOpenRoadmap: () -> Unit,
    onOpenPdfStudio: () -> Unit,
    onGenerateFullPdf: () -> Unit,
    onPreviewPdf: (GeneratedPdfInfo) -> Unit,
    onSharePdf: (GeneratedPdfInfo) -> Unit,
    userDisplayName: String? = null,
    userEmail: String? = null,
    notesCount: Int = 0,
    staffCompletedCount: Int = 0,
    onOpenNotes: () -> Unit = {},
    onOpenStaff: () -> Unit = {},
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showGuideDialog by remember { mutableStateOf(false) }

    val searchResults = remember(searchQuery) {
        if (searchQuery.trim().length >= 2) HandbookRepository.searchTopics(searchQuery).take(8) else emptyList()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero banner
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(NamiTealInk, NamiTealDeep, NamiTeal)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                NamiLogoBadge(size = 58.dp)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = HandbookMetaData.SCHOOL_NAME_EN,
                                        fontFamily = LatinDisplayFont,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFD7EFF1),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "ڕێبەری نامی",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "وەرزی دووەم • ٢٠٢٦–٢٠٢٧",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFFFD8E5)
                                    )
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = { showGuideDialog = true },
                                    modifier = Modifier.testTag("home_info_button")
                                ) {
                                    Icon(
                                        Icons.Filled.Info,
                                        contentDescription = "دەربارەی ئەپ و ڕێبەر",
                                        tint = Color.White
                                    )
                                }
                                IconButton(
                                    onClick = onToggleDarkMode,
                                    modifier = Modifier.testTag("home_theme_toggle")
                                ) {
                                    Icon(
                                        if (state.prefs.darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                        contentDescription = "گۆڕینی ڕەنگی شاشە",
                                        tint = Color.White
                                    )
                                }
                                IconButton(
                                    onClick = onSignOut,
                                    modifier = Modifier.testTag("home_sign_out_button")
                                ) {
                                    Icon(
                                        Icons.Filled.Logout,
                                        contentDescription = "چوونەدەرەوە",
                                        tint = Color.White
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        val accountLabel = userDisplayName?.takeIf { it.isNotBlank() } ?: userEmail ?: ""
                        if (accountLabel.isNotBlank()) {
                            Text(
                                text = "هەژمار: $accountLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFCDECEF),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                        }
                        Text(
                            text = "سیستەمی گشتگیری پەروەردەیی، کارگێڕی، دەروونی، ٣٣ ستراتیژی فینلەندی، ٢٥ دۆخی ADHD و ١٩٠ ڕێگەی وانەوتنەوە.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFEBF7F8)
                        )
                    }
                }
            }
        }

        // Quick search
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("گەڕان لە هەموو بابەتەکان (نموونە: ADHD، فایۆل، AI)") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "سڕینەوەی گەڕان")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_input")
            )
            if (searchResults.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        searchResults.forEach { (chapter, topic) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenChapter(chapter.id, topic.id) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PillBadge(
                                    text = topic.code,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(topic.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(chapter.title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Role selector
        item {
            SectionHeader(
                title = "ڕۆڵی من چییە؟",
                subtitle = state.selectedRole.shortDescKu
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(UserRole.entries) { role ->
                    FilterChip(
                        selected = state.selectedRole == role,
                        onClick = { onSelectRole(role) },
                        label = { Text(role.titleKu) },
                        modifier = Modifier.testTag("role_chip_${role.id}")
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            RoleQuickShortcuts(
                role = state.selectedRole,
                onOpenChapter = { onOpenChapter(it, null) },
                onOpenSubjects = onOpenSubjects,
                onOpenRoadmap = onOpenRoadmap
            )
        }

        // Instant PDF bar
        item {
            val cachedFull = state.pdfState.lastGenerated?.takeIf { it.scopeKey == PdfExportScope.FullBook.key }
                ?: state.generatedHistory.firstOrNull { it.scopeKey == PdfExportScope.FullBook.key }
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                border = BorderStroke(1.dp, NamiRose.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = NamiRoseDeep, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (cachedFull != null) "کتێبی PDF ئامادەیە (${cachedFull.pageCount} لاپەڕە)" else "دروستکردنی کتێبی PDFی تەواو",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (cachedFull != null) "بە دیزاینی لۆگۆی نامی و لیستی چاپکراوی ئامادەکاری" else "بەرگ + لیژنە + بەشی ١ و ٢ + ١٩ وانە + لیستی واژوو",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (state.pdfState.isGenerating) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = NamiRoseDeep)
                            Spacer(Modifier.width(10.dp))
                            Text(state.pdfState.statusText, style = MaterialTheme.typography.bodySmall)
                        }
                    } else if (cachedFull != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onPreviewPdf(cachedFull) },
                                colors = ButtonDefaults.buttonColors(containerColor = NamiRoseDeep),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_pdf_preview_button")
                            ) {
                                Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("بینین")
                            }
                            OutlinedButton(
                                onClick = { onSharePdf(cachedFull) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_pdf_share_button")
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("هاوبەش")
                            }
                            TextButton(
                                onClick = onOpenPdfStudio,
                                modifier = Modifier.testTag("home_pdf_studio_button")
                            ) {
                                Text("بەشەکان")
                            }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onGenerateFullPdf,
                                colors = ButtonDefaults.buttonColors(containerColor = NamiRoseDeep),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_pdf_generate_button")
                            ) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("دروستکردنی PDF")
                            }
                            OutlinedButton(onClick = onOpenPdfStudio) {
                                Text("ستۆدیۆی PDF")
                            }
                        }
                    }
                }
            }
        }

        // School Staff card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, NamiTealDeep.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenStaff)
                    .testTag("home_staff_card")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NamiTealDeep,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Groups, contentDescription = null, tint = Color.White)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ستافی قوتابخانە", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "٢٠ ئەندامی کارگێڕی و مامۆستا • $staffCompletedCount پرۆفایل پڕکراوەتەوە",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }

        // Cloud Notes card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenNotes)
                    .testTag("home_notes_card")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.NoteAlt, contentDescription = null, tint = NamiTealDeep)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("تێبینییە هەورییەکانم", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            if (notesCount > 0) "$notesCount تێبینی هاوکاتکراو لەگەڵ هەژمارەکەت" else "تێبینی تایبەت بنووسە و لە هەموو ئامێرەکانت بیبینە",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }

        // 4 Stats
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    value = "${HandbookRepository.allChapters.size}",
                    label = "فەسڵ",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = "${HandbookRepository.totalTopicsCount}",
                    label = "بابەت",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = "${HandbookRepository.allSubjects.size}",
                    label = "وانە",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = "${HandbookRepository.totalMethodsCount}",
                    label = "ڕێگەی فێرکردن",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Part 1 & Part 2 cards
        item {
            SectionHeader(title = "بەشەکانی ڕێبەرەکە")
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PartEntryCard(
                    partId = PartId.PART_1,
                    chapterCount = HandbookRepository.chaptersPart1.size,
                    accentColor = NamiTealDeep,
                    onClick = { onOpenPart(PartId.PART_1) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_part1_card")
                )
                PartEntryCard(
                    partId = PartId.PART_2,
                    chapterCount = HandbookRepository.chaptersPart2.size,
                    accentColor = NamiRoseDeep,
                    onClick = { onOpenPart(PartId.PART_2) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_part2_card")
                )
            }
        }

        // Bookmarks banner if any
        if (state.prefs.bookmarkedTopicIds.isNotEmpty()) {
            item {
                val firstId = state.prefs.bookmarkedTopicIds.first()
                val pair = HandbookRepository.findTopic(firstId)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (pair != null) onOpenChapter(pair.first.id, pair.second.id)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Bookmark, contentDescription = null, tint = NamiTealDeep)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "نیشانەکراوەکانم (${state.prefs.bookmarkedTopicIds.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = NamiTealInk
                            )
                            if (pair != null) {
                                Text(
                                    "دوایین: ${pair.second.title}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
            }
        }

        // Top 3 Urgent Priorities
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(title = "٣ کاری زۆر پەلە پێش وەرزی دووەم", modifier = Modifier.weight(1f))
                TextButton(
                    onClick = onOpenRoadmap,
                    modifier = Modifier.testTag("home_see_roadmap_button")
                ) {
                    Text("هەمووی")
                }
            }
            Spacer(Modifier.height(6.dp))
            HandbookRepository.prioritySteps.take(3).forEach { step ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onOpenChapter(step.targetChapterId, null) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    "${step.order}",
                                    color = NamiRoseDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(step.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                step.timeframe,
                                style = MaterialTheme.typography.labelSmall,
                                color = NamiRoseDeep
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Committee Carousel
        item {
            SectionHeader(
                title = "دەستەی پسپۆڕانی ئامادەکار",
                subtitle = "٩ پسپۆڕی پەروەردە، کارگێڕی، دەروونی و مێشک و دەمار"
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(HandbookRepository.committeeMembers) { member ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.width(230.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Groups, contentDescription = null, tint = NamiTealDeep, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    member.roleTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                member.expertiseSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(8.dp))
                            PillBadge(
                                text = member.focusChapterHint,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showGuideDialog) {
        AppGuideDialog(
            onDismiss = { showGuideDialog = false },
            checklistDone = state.prefs.completedChecklistIds.size,
            checklistTotal = HandbookRepository.readinessChecklist.size
        )
    }
}

@Composable
private fun RoleQuickShortcuts(
    role: UserRole,
    onOpenChapter: (String) -> Unit,
    onOpenSubjects: () -> Unit,
    onOpenRoadmap: () -> Unit
) {
    val shortcuts = when (role) {
        UserRole.PRINCIPAL -> listOf(
            "KPI و قەیران" to { onOpenChapter("p2_ch1") },
            "فایۆل و ٩ کەرت" to { onOpenChapter("p1_ch1") },
            "پێشینەکان" to onOpenRoadmap
        )
        UserRole.TEACHER -> listOf(
            "١٩٠ ڕێگە" to onOpenSubjects,
            "٣٣ فینلەندی" to { onOpenChapter("p1_ch3") },
            "مامۆستای جێگر" to { onOpenChapter("p2_ch2") }
        )
        UserRole.COUNSELOR -> listOf(
            "٢٥ دۆخی ADHD" to { onOpenChapter("p1_ch4") },
            "پاراستنی منداڵ" to { onOpenChapter("p2_ch4") },
            "پێشینەکان" to onOpenRoadmap
        )
        UserRole.PARENT -> listOf(
            "میثاقی خێزان" to { onOpenChapter("p2_ch5") },
            "کەرتە پاڵپشتەکان" to { onOpenChapter("p1_ch5") },
            "ئەرکی ماڵ و AI" to { onOpenChapter("p2_ch3") }
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        shortcuts.forEach { (label, action) ->
            OutlinedButton(
                onClick = action,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                color = NamiTealDeep,
                fontWeight = FontWeight.Bold
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PartEntryCard(
    partId: PartId,
    chapterCount: Int,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accentColor.copy(alpha = 0.12f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (partId == PartId.PART_1) Icons.AutoMirrored.Filled.MenuBook else Icons.Filled.AutoStories,
                            contentDescription = null,
                            tint = accentColor
                        )
                    }
                }
                PillBadge(
                    text = "$chapterCount فەسڵ",
                    containerColor = accentColor.copy(alpha = 0.12f),
                    contentColor = accentColor
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(partId.shortTitleKu, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                partId.subtitleKu,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AppGuideDialog(
    onDismiss: () -> Unit,
    checklistDone: Int,
    checklistTotal: Int
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.School, contentDescription = null, tint = NamiTealDeep) },
        title = { Text("دەربارەی ڕێبەری نامی") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    HandbookMetaData.FOREWORD_KU,
                    style = MaterialTheme.typography.bodySmall
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NamiTealDeep, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("ئامادەکاری وەرزی دووەم: $checklistDone لە $checklistTotal تەواوبووە", style = MaterialTheme.typography.labelMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Psychology, contentDescription = null, tint = NamiRoseDeep, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("تەواو ئۆفلاین کار دەکات بەبێ پێویستی بە ئینتەرنێت", style = MaterialTheme.typography.labelMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PriorityHigh, contentDescription = null, tint = NamiTealDeep, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("فۆنتی کوردی: Noto Sans Arabic (بەردەست لە Google Fonts)", style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("باشە") }
        }
    )
}
