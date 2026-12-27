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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.data.HandbookMetaData
import com.example.model.BookPart
import com.example.model.PdfGenerationState
import com.example.model.UserRole
import com.example.ui.theme.LatinDisplayFont
import com.example.ui.theme.NamiRose
import com.example.ui.theme.NamiRoseDeep
import com.example.ui.theme.NamiSuccess
import com.example.ui.theme.NamiSuccessContainer
import com.example.ui.theme.NamiTeal
import com.example.ui.theme.NamiTealDeep
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    vm: MainViewModel,
    isDark: Boolean,
    selectedRole: UserRole,
    fontScale: Float,
    bookmarksCount: Int,
    checkedCount: Int,
    totalChecklist: Int,
    pdfState: PdfGenerationState,
    onExportFullPdf: () -> Unit
) {
    val repo = vm.repository
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showGuideDialog by remember { mutableStateOf(false) }
    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { targetUri ->
        val src = pdfState.lastGeneratedPath
        if (targetUri != null && src != null) {
            scope.launch {
                val ok = vm.copyPdfToUri(src, targetUri)
                Toast.makeText(
                    context,
                    if (ok) "کتێبی PDF بە سەرکەوتوویی پاشەکەوت کرا" else "هەڵە لە پاشەکەوتکردن",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Hero Banner Card with real Nami logo & official colors
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(NamiTealDeep, NamiTeal)
                                )
                            )
                    ) {
                        // Subtle decorative circles echoing the circular logo
                        Box(
                            modifier = Modifier
                                .size(140.dp)
                                .align(Alignment.TopStart)
                                .padding(0.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    NamiLogoBadge(size = 64.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "NAMI ENGLISH BASIC SCHOOL",
                                            fontFamily = LatinDisplayFont,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.88f),
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "قوتابخانەی بنەڕەتیی نامی",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White
                                        )
                                        Text(
                                            text = HandbookMetaData.BOOK_EDITION,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFE1F4F5)
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { showGuideDialog = true },
                                        modifier = Modifier.testTag("app_guide_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Info,
                                            contentDescription = "ڕێنماییی بەکارهێنان و ڕێکخستن",
                                            tint = Color.White
                                        )
                                    }
                                    IconButton(
                                        onClick = { vm.toggleDarkMode(isDark) },
                                        modifier = Modifier.testTag("theme_toggle_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                            contentDescription = "گۆڕینی دۆخی ڕووناکی",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "ڕێبەری گشتگیری سیستەم و دیسپلینی قوتابخانەی نموونەیی",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "هەموو سێکتەرەکانی قوتابخانە، ٢٥ دۆخی ADHD، ٣٣ ستراتیژیی فینلەندی و ١٩ وانە بە ١٩٠ میتۆدی زێڕین و نموونەی کرداری.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            // Bottom Rose accent CTA row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onExportFullPdf,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NamiRose,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_export_pdf_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PictureAsPdf,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "دەرکردنی کتێبی PDF",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = { vm.selectTab(MainTab.BOOK) },
                                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.85f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("home_read_book_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoStories,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("خوێندنەوە")
                                }
                            }
                        }
                    }
                }
            }

            // Quick Search Entry + Personalized Role Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                vm.setBookPartFilter(null)
                                vm.selectTab(MainTab.BOOK)
                            }
                            .testTag("home_quick_search_bar"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "گەڕانی خێرا: ADHD، فایۆل، KiVa، میتۆد، AI...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Text(
                        text = "ڕۆڵی خۆت هەڵبژێرە بۆ دەستڕاگەیشتنی خێرا:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UserRole.entries.forEach { role ->
                            FilterChip(
                                selected = selectedRole == role,
                                onClick = { vm.setUserRole(role) },
                                label = { Text(role.label) },
                                modifier = Modifier.testTag("role_chip_${role.id}")
                            )
                        }
                    }

                    RoleQuickShortcuts(
                        role = selectedRole,
                        onOpenChapter = { chId, topicId -> vm.openChapter(chId, topicId) },
                        onOpenSubjects = { vm.selectTab(MainTab.SUBJECTS) },
                        onOpenRoadmap = { vm.selectTab(MainTab.ROADMAP) },
                        onOpenPdf = { vm.selectTab(MainTab.PDF) }
                    )
                }
            }

            // Instant Full PDF Status / Actions Bar
            if (pdfState.isGenerating || pdfState.lastGeneratedPath != null) {
                item {
                    if (pdfState.isGenerating) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = pdfState.statusText.ifBlank { "دروستکردنی کتێبی تەواوی PDF..." },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { pdfState.progress.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = NamiRose,
                                    trackColor = Color.White
                                )
                            }
                        }
                    } else if (pdfState.lastGeneratedPath != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = NamiSuccessContainer),
                            border = BorderStroke(1.dp, NamiSuccess.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = NamiSuccess)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "کتێبی تەواوی PDF ئامادەیە!",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = NamiTealDeep
                                        )
                                        Text(
                                            text = "${pdfState.lastPageCount} لاپەڕەی A4 • ${pdfState.lastFileSizeKb} KB",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF285C4B)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            vm.openPdfPreview(
                                                pdfState.lastGeneratedPath,
                                                pdfState.lastGeneratedName ?: "Nami_Handbook.pdf"
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("home_preview_pdf_btn")
                                    ) {
                                        Icon(Icons.Rounded.Preview, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("پێشبینین", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            savePdfLauncher.launch(pdfState.lastGeneratedName ?: "Nami_Handbook.pdf")
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("home_save_pdf_btn")
                                    ) {
                                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("پاشەکەوت", maxLines = 1)
                                    }
                                    IconButton(
                                        onClick = {
                                            vm.buildShareIntent(pdfState.lastGeneratedPath)?.let { intent ->
                                                context.startActivity(
                                                    android.content.Intent.createChooser(intent, "ناردنی کتێبی PDF")
                                                )
                                            }
                                        },
                                        modifier = Modifier.testTag("home_share_pdf_btn")
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = "هاوبەشکردنی PDF", tint = NamiTealDeep)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Key Metrics 4-card strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        value = "${repo.chapters.size}",
                        label = "فەسڵی تەواو",
                        icon = Icons.Rounded.MenuBook,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                        onClick = { vm.selectTab(MainTab.BOOK) }
                    )
                    StatCard(
                        value = "${repo.subjects.size}",
                        label = "وانەی فەرمی",
                        icon = Icons.Rounded.School,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                        onClick = { vm.selectTab(MainTab.SUBJECTS) }
                    )
                    StatCard(
                        value = "${repo.totalMethodsCount}",
                        label = "میتۆدی زێڕین",
                        icon = Icons.Rounded.Star,
                        tint = NamiTealDeep,
                        modifier = Modifier.weight(1f),
                        onClick = { vm.selectTab(MainTab.SUBJECTS) }
                    )
                    StatCard(
                        value = "$checkedCount/$totalChecklist",
                        label = "ئامادەکاری",
                        icon = Icons.Rounded.CheckCircle,
                        tint = NamiRoseDeep,
                        modifier = Modifier.weight(1f),
                        onClick = { vm.selectTab(MainTab.ROADMAP) }
                    )
                }
            }

            // Direct answer card: Priority Semester 2 Topics
            item {
                SectionHeader(
                    title = "کام بابەتانە لە پێشترن؟",
                    subtitle = "وەڵامی لیژنەی پسپۆڕ بۆ دەستپێکی وەرزی دووەم",
                    accentColor = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    repo.priorityRoadmap.take(3).forEach { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { vm.openChapter(item.targetChapterId) }
                                .testTag("priority_quick_${item.orderNumber}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${item.orderNumber}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PillBadge(
                                            text = item.priorityLevel,
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Text(
                                            text = item.targetWeek,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "کردنەوە",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { vm.selectTab(MainTab.ROADMAP) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("see_full_roadmap_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("بینینی تەواوی نەخشەڕێگای ٩ هەنگاوی و لیستی پشکنین")
                    }
                }
            }

            // Two Parts overview cards
            item {
                SectionHeader(
                    title = "دوو بەشی سەرەکیی کتێبەکە",
                    subtitle = "${repo.totalTopicsCount} بابەتی تەواو ڕێکخراو",
                    accentColor = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BookPartCard(
                        part = BookPart.PART_1,
                        chapterCount = repo.chaptersByPart(BookPart.PART_1).size,
                        topicCount = repo.chaptersByPart(BookPart.PART_1).sumOf { it.topics.size },
                        modifier = Modifier.weight(1f),
                        onClick = {
                            vm.setBookPartFilter(BookPart.PART_1)
                            vm.selectTab(MainTab.BOOK)
                        }
                    )
                    BookPartCard(
                        part = BookPart.PART_2,
                        chapterCount = repo.chaptersByPart(BookPart.PART_2).size,
                        topicCount = repo.chaptersByPart(BookPart.PART_2).sumOf { it.topics.size },
                        modifier = Modifier.weight(1f),
                        onClick = {
                            vm.setBookPartFilter(BookPart.PART_2)
                            vm.selectTab(MainTab.BOOK)
                        }
                    )
                }
            }

            // Bookmarks quick strip if any
            if (bookmarksCount > 0) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                vm.setBookPartFilter(null)
                                vm.toggleBookmarksOnly()
                                vm.selectTab(MainTab.BOOK)
                            },
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "$bookmarksCount بابەتی دڵخوازت نیشان کردووە — بۆ بینینیان کرتە بکە",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Expert Committee Horizontal Row
            item {
                SectionHeader(
                    title = "دەستەی لیژنەی پسپۆڕ",
                    subtitle = "٩ پسپۆڕ و مامۆستای نموونەیی",
                    accentColor = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(repo.committee, key = { it.id }) { member ->
                        Card(
                            modifier = Modifier.width(228.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.Groups,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = member.roleTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = member.expertise,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGuideDialog) {
        AppGuideDialog(
            isDark = isDark,
            fontScale = fontScale,
            onDismiss = { showGuideDialog = false },
            onToggleDark = { vm.toggleDarkMode(isDark) },
            onFontScaleChange = vm::changeFontScale,
            onShareAppSummary = {
                val summary = "ڕێبەری گشتگیری سیستەم و دیسپلینی قوتابخانەی بنەڕەتیی نامیی ئینگلیزی (٢٠٢٦–٢٠٢٧)\n" +
                    "١٠ فەسڵ + ٢٥ دۆخی ADHD + ٣٣ ستراتیژیی فینلەندی + ١٩ وانە و ١٩٠ میتۆدی زێڕین + چاپی تەواوی PDF."
                val share = vm.buildTextShareIntent("ڕێبەری قوتابخانەی نامی", summary)
                context.startActivity(android.content.Intent.createChooser(share, "هاوبەشکردنی ڕێبەری نامی"))
                showGuideDialog = false
            }
        )
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BookPartCard(
    part: BookPart,
    chapterCount: Int,
    topicCount: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isPart2 = part == BookPart.PART_2
    val container = if (isPart2) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
    val onContainer = if (isPart2) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = container
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = part.numberKu,
                style = MaterialTheme.typography.labelLarge,
                color = onContainer
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = part.title,
                style = MaterialTheme.typography.titleSmall,
                color = onContainer,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$chapterCount فەسڵ • $topicCount بابەت",
                style = MaterialTheme.typography.labelSmall,
                color = onContainer.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun RoleQuickShortcuts(
    role: UserRole,
    onOpenChapter: (String, String?) -> Unit,
    onOpenSubjects: () -> Unit,
    onOpenRoadmap: () -> Unit,
    onOpenPdf: () -> Unit
) {
    data class QuickLink(val title: String, val subtitle: String, val action: () -> Unit)
    val links = when (role) {
        UserRole.PRINCIPAL -> listOf(
            QuickLink("KPI و کۆبوونەوەکان", "٨ پێوەری دامەزراوەیی") { onOpenChapter("p2_ch1", "p2_t1") },
            QuickLink("لێپرسینەوەی ستاف", "پەیژەی ٤ قۆناغی") { onOpenChapter("p1_ch2", "p1_t12") },
            QuickLink("نەخشەڕێگا و پشکنین", "٩ هەنگاوی پێشینە") { onOpenRoadmap() }
        )
        UserRole.TEACHER -> listOf(
            QuickLink("١٩ وانە و ١٩٠ میتۆد", "نموونەی وانەی ئامادە") { onOpenSubjects() },
            QuickLink("٢٥ دۆخی ADHD", "مامەڵەی ناو پۆل") { onOpenChapter("p1_ch4", "p1_t29") },
            QuickLink("پێوەری چاودێریی پۆل", "Rubric و فیدباک") { onOpenChapter("p2_ch2", "p2_t8") }
        )
        UserRole.COUNSELOR -> listOf(
            QuickLink("پاراستنی منداڵ", "پرۆتۆکۆڵی DSL") { onOpenChapter("p2_ch4", "p2_t22") },
            QuickLink("KiVa و PBIS", "ڕەفتاری ئەرێنی") { onOpenChapter("p2_ch4", "p2_t21") },
            QuickLink("١٢ خۆڕێکخستن", "مۆدێلی CBT") { onOpenChapter("p1_ch4", "p1_t28") }
        )
        UserRole.PARENT -> listOf(
            QuickLink("ڕێبەری بەخێوکار", "پەیماننامەی سێقۆڵی") { onOpenChapter("p2_ch5", "p2_t28") },
            QuickLink("ئەرکی ماڵەوە", "هاوسەنگیی کات") { onOpenChapter("p2_ch3", "p2_t18") },
            QuickLink("چاپی کتێبی PDF", "دابەزاندن و خوێندنەوە") { onOpenPdf() }
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "کورتەڕێگای تایبەت بە «${role.label}» — ${role.subtitle}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                links.forEach { link ->
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = link.action),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = link.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = link.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppGuideDialog(
    isDark: Boolean,
    fontScale: Float,
    onDismiss: () -> Unit,
    onToggleDark: () -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onShareAppSummary: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "دەربارە و ڕێکخستنی ئەپ",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "ئەم ئەپە بۆ هەموو بەڕێوەبەر، مامۆستا، ڕێنماییکار و بەخێوکارانی قوتابخانەی بنەڕەتیی (نامی)ی ئینگلیزی دروست کراوە. هەموو بابەتەکان بێ ئەنتەرنێت کار دەکەن.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("• لە سەرەتادا ڕۆڵی خۆت هەڵبژێرە بۆ کورتەڕێگای خێرا.", style = MaterialTheme.typography.bodySmall)
                        Text("• لە هەر بابەت یان میتۆدێک دوگمەی هاوبەشکردن دابگرە بۆ ناردن.", style = MaterialTheme.typography.bodySmall)
                        Text("• لە بەشی چاپی PDF تەواوی کتێبەکە وەک A4 ئامادەیە.", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("قەبارەی فۆنت (${(fontScale * 100).toInt()}٪)", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { onFontScaleChange(-0.1f) }) { Text("A-") }
                        OutlinedButton(onClick = { onFontScaleChange(0.1f) }) { Text("A+") }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("دۆخی شەو / ڕۆژ", style = MaterialTheme.typography.labelLarge)
                    OutlinedButton(onClick = onToggleDark) {
                        Text(if (isDark) "ڕۆژ بکەرەوە" else "شەو بکەرەوە")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onShareAppSummary) {
                Text("هاوبەشکردن")
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("باشە")
            }
        }
    )
}
