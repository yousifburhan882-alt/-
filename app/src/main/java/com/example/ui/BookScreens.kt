package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BookPart
import com.example.model.ContentBlock
import com.example.model.HandbookChapter
import com.example.model.HandbookTopic
import com.example.model.PdfExportScope

@Composable
fun BookBrowserScreen(
    vm: MainViewModel,
    partFilter: BookPart?,
    searchQuery: String,
    bookmarksOnly: Boolean,
    bookmarks: Set<String>
) {
    val repo = vm.repository
    val searchResults = if (searchQuery.isNotBlank()) repo.searchTopics(searchQuery) else emptyList()
    val bookmarkedItems = if (bookmarksOnly) {
        repo.chapters.flatMap { ch -> ch.topics.filter { it.id in bookmarks }.map { ch to it } }
    } else emptyList()
    val chapters = if (partFilter == null) repo.chapters else repo.chaptersByPart(partFilter)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(
                    title = "کتێبی سیستەم و دیسپلین",
                    subtitle = "${repo.chapters.size} فەسڵ • ${repo.totalTopicsCount} بابەتی زانستی و کارگێڕی",
                    accentColor = MaterialTheme.colorScheme.primary
                )
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = vm::setBookSearchQuery,
                    placeholder = { Text("گەڕان لە هەموو بابەتەکاندا (وەک: ADHD، فایۆل، KiVa، AI)...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { vm.setBookSearchQuery("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "سڕینەوەی گەڕان")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("book_search_input")
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = partFilter == null && !bookmarksOnly,
                        onClick = { vm.setBookPartFilter(null) },
                        label = { Text("هەموو فەسڵەکان") }
                    )
                    FilterChip(
                        selected = partFilter == BookPart.PART_1 && !bookmarksOnly,
                        onClick = { vm.setBookPartFilter(BookPart.PART_1) },
                        label = { Text("بەشی یەکەم") }
                    )
                    FilterChip(
                        selected = partFilter == BookPart.PART_2 && !bookmarksOnly,
                        onClick = { vm.setBookPartFilter(BookPart.PART_2) },
                        label = { Text("بەشی دووەم") }
                    )
                    FilterChip(
                        selected = bookmarksOnly,
                        onClick = vm::toggleBookmarksOnly,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("دڵخوازەکان (${bookmarks.size})") }
                    )
                }
            }

            if (searchQuery.isNotBlank()) {
                if (searchResults.isEmpty()) {
                    item {
                        EmptyInfoCard("هیچ بابەتێک بۆ «$searchQuery» نەدۆزرایەوە.")
                    }
                } else {
                    items(searchResults, key = { it.second.id }) { (ch, topic) ->
                        TopicSearchResultCard(ch, topic, onClick = {
                            vm.openChapter(ch.id, topic.id)
                        })
                    }
                }
            } else if (bookmarksOnly) {
                if (bookmarkedItems.isEmpty()) {
                    item {
                        EmptyInfoCard("هێشتا هیچ بابەتێکت وەک دڵخواز نیشان نەکردووە. لە کاتی خوێندنەوەدا نیشانەی بوکمارک دابگرە.")
                    }
                } else {
                    items(bookmarkedItems, key = { it.second.id }) { (ch, topic) ->
                        TopicSearchResultCard(ch, topic, onClick = {
                            vm.openChapter(ch.id, topic.id)
                        })
                    }
                }
            } else {
                items(chapters, key = { it.id }) { chapter ->
                    ChapterSummaryCard(
                        chapter = chapter,
                        onOpen = { vm.openChapter(chapter.id) },
                        onExportPdf = {
                            vm.generatePdf(
                                PdfExportScope.SingleChapter(chapter.id, chapter.title),
                                openAfterGenerate = true
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyInfoCard(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(20.dp)
        )
    }
}

@Composable
private fun ChapterSummaryCard(
    chapter: HandbookChapter,
    onOpen: () -> Unit,
    onExportPdf: () -> Unit
) {
    val isPart2 = chapter.part == BookPart.PART_2
    val badgeBg = if (isPart2) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
    val badgeFg = if (isPart2) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("chapter_card_${chapter.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    PillBadge(chapter.part.numberKu, badgeBg, badgeFg)
                    PillBadge(chapter.numberKu, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onExportPdf) {
                    Icon(
                        imageVector = Icons.Rounded.PictureAsPdf,
                        contentDescription = "دەرکردنی PDFی ئەم فەسڵە",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = chapter.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = chapter.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${chapter.topics.size} بابەت • ${chapter.leadExpert}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "خوێندنەوە",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun TopicSearchResultCard(
    chapter: HandbookChapter,
    topic: HandbookTopic,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillBadge(
                    text = "${chapter.part.numberKu} • ${chapter.numberKu}",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                PillBadge(
                    text = topic.tag,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = topic.title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = topic.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterReaderScreen(
    chapter: HandbookChapter,
    highlightTopicId: String?,
    fontScale: Float,
    bookmarks: Set<String>,
    onBack: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onExportChapterPdf: () -> Unit,
    onShareTopic: (HandbookTopic) -> Unit
) {
    BackHandler { onBack() }

    val listState = rememberLazyListState()
    LaunchedEffect(highlightTopicId) {
        if (highlightTopicId != null) {
            val idx = chapter.topics.indexOfFirst { it.id == highlightTopicId }
            if (idx >= 0) listState.animateScrollToItem(idx + 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "${chapter.part.numberKu} • ${chapter.numberKu}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "گەڕانەوە")
                    }
                },
                actions = {
                    IconButton(onClick = { onFontScaleChange(-0.1f) }) {
                        Icon(Icons.Rounded.TextDecrease, contentDescription = "بچووککردنەوەی فۆنت")
                    }
                    IconButton(onClick = { onFontScaleChange(0.1f) }) {
                        Icon(Icons.Rounded.TextIncrease, contentDescription = "گەورەکردنەوەی فۆنت")
                    }
                    IconButton(onClick = onExportChapterPdf) {
                        Icon(
                            Icons.Rounded.PictureAsPdf,
                            contentDescription = "چاپی PDF",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = if (chapter.part == BookPart.PART_2)
                            MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "سەرپەرشتیاری زانستی: ${chapter.leadExpert}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = chapter.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = chapter.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(chapter.topics, key = { it.id }) { topic ->
                    val isBookmarked = topic.id in bookmarks
                    val isHighlighted = topic.id == highlightTopicId
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            width = if (isHighlighted) 2.dp else 1.dp,
                            color = if (isHighlighted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                PillBadge(
                                    text = topic.tag,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onShareTopic(topic) },
                                        modifier = Modifier.testTag("share_topic_${topic.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = "هاوبەشکردنی بابەت",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = { onToggleBookmark(topic.id) },
                                        modifier = Modifier.testTag("bookmark_${topic.id}")
                                    ) {
                                        Icon(
                                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                            contentDescription = "دڵخواز",
                                            tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Text(
                                text = topic.title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = (17 * fontScale).sp,
                                    lineHeight = (26 * fontScale).sp
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = topic.summary,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = (13 * fontScale).sp,
                                    lineHeight = (21 * fontScale).sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(10.dp))

                            topic.blocks.forEach { block ->
                                RenderContentBlock(block = block, fontScale = fontScale)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderContentBlock(block: ContentBlock, fontScale: Float) {
    val bodyStyle = MaterialTheme.typography.bodyMedium.copy(
        fontSize = (14.5f * fontScale).sp,
        lineHeight = (25f * fontScale).sp
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
        block.heading?.let { h ->
            Text(
                text = h,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = (15.5f * fontScale).sp
                ),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        block.paragraph?.let { p ->
            Text(text = p, style = bodyStyle, color = MaterialTheme.colorScheme.onSurface)
        }
        if (block.bullets.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                block.bullets.forEach { b ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = "•",
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 8.dp, top = 1.dp)
                        )
                        Text(text = b, style = bodyStyle, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
        if (block.numberedItems.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                block.numberedItems.forEach { (k, v) ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Column(modifier = Modifier.padding(11.dp)) {
                            Text(
                                text = k,
                                style = MaterialTheme.typography.titleSmall.copy(fontSize = (14 * fontScale).sp),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = v,
                                style = bodyStyle,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
        if (block.tableRows.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    block.tableRows.forEachIndexed { idx, (k, v) ->
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                            Text(
                                text = k,
                                style = MaterialTheme.typography.titleSmall.copy(fontSize = (13.8f * fontScale).sp),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = v,
                                style = bodyStyle,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (idx < block.tableRows.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
        if (block.calloutTitle != null || block.calloutBody != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(40.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.secondary)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    block.calloutTitle?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = (14.5f * fontScale).sp),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    block.calloutBody?.let {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = it,
                            style = bodyStyle,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
