package com.example.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HandbookRepository
import com.example.model.BlockStyle
import com.example.model.ContentBlock
import com.example.model.HandbookChapter
import com.example.model.HandbookTopic
import com.example.model.PartId
import com.example.model.PdfExportScope
import com.example.ui.theme.NamiMauve
import com.example.ui.theme.NamiRoseDeep
import com.example.ui.theme.NamiTealDeep

@Composable
fun BookBrowserScreen(
    partId: PartId,
    bookmarkedIds: Set<String>,
    onOpenChapter: (String) -> Unit,
    onExportPartPdf: (PartId) -> Unit,
    modifier: Modifier = Modifier
) {
    val chapters = HandbookRepository.chaptersForPart(partId)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (partId == PartId.PART_1) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(partId.titleKu, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(partId.subtitleKu, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onExportPartPdf(partId) },
                        modifier = Modifier.testTag("export_part_${partId.number}_pdf")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("PDFی تەنیا ${partId.shortTitleKu}")
                    }
                }
            }
        }

        items(chapters, key = { it.id }) { chapter ->
            val accent = Color(chapter.accentHex)
            val savedInChapter = chapter.topics.count { bookmarkedIds.contains(it.id) }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenChapter(chapter.id) }
                    .testTag("chapter_card_${chapter.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = accent,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                "${chapter.number}",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(chapter.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(2.dp))
                        Text(chapter.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PillBadge(
                                text = "${chapter.topics.size} بابەت",
                                containerColor = accent.copy(alpha = 0.12f),
                                contentColor = accent
                            )
                            if (savedInChapter > 0) {
                                PillBadge(
                                    text = "$savedInChapter نیشانەکراو",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = NamiRoseDeep
                                )
                            }
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@Composable
fun ChapterReaderScreen(
    chapter: HandbookChapter,
    initialTopicId: String?,
    bookmarkedIds: Set<String>,
    fontScale: Float,
    onBack: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onAdjustFontScale: (Float) -> Unit,
    onExportChapterPdf: (PdfExportScope.SingleChapter) -> Unit,
    onShareTopic: (HandbookChapter, HandbookTopic) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val listState = rememberLazyListState()
    val accent = Color(chapter.accentHex)

    LaunchedEffect(initialTopicId) {
        if (initialTopicId != null) {
            val idx = chapter.topics.indexOfFirst { it.id == initialTopicId }
            if (idx >= 0) listState.animateScrollToItem(idx + 1)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Reader toolbar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "گەڕانەوە")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "فەسڵی ${chapter.number}: ${chapter.title}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        chapter.partId.shortTitleKu,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { onAdjustFontScale(-0.1f) }) {
                    Icon(Icons.Filled.TextDecrease, contentDescription = "بچووککردنەوەی فۆنت")
                }
                IconButton(onClick = { onAdjustFontScale(0.1f) }) {
                    Icon(Icons.Filled.TextIncrease, contentDescription = "گەورەکردنەوەی فۆنت")
                }
                IconButton(
                    onClick = {
                        onExportChapterPdf(
                            PdfExportScope.SingleChapter(chapter.id, chapter.title, chapter.partId.titleKu)
                        )
                    },
                    modifier = Modifier.testTag("reader_pdf_button")
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = "PDFی ئەم فەسڵە", tint = NamiRoseDeep)
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = accent
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            "فەسڵی ${chapter.number}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            chapter.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            chapter.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            items(chapter.topics, key = { it.id }) { topic ->
                val isSaved = bookmarkedIds.contains(topic.id)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PillBadge(
                                text = topic.code,
                                containerColor = accent.copy(alpha = 0.14f),
                                contentColor = accent
                            )
                            Spacer(Modifier.weight(1f))
                            IconButton(
                                onClick = { onShareTopic(chapter, topic) },
                                modifier = Modifier.testTag("share_topic_${topic.id}")
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = "هاوبەشکردنی بابەت", tint = NamiTealDeep)
                            }
                            IconButton(
                                onClick = { onToggleBookmark(topic.id) },
                                modifier = Modifier.testTag("bookmark_topic_${topic.id}")
                            ) {
                                Icon(
                                    if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = "نیشانەکردن",
                                    tint = if (isSaved) NamiRoseDeep else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            topic.title,
                            fontSize = (17f * fontScale).sp,
                            lineHeight = (25f * fontScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            topic.summary,
                            fontSize = (13.5f * fontScale).sp,
                            lineHeight = (21f * fontScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(Modifier.height(10.dp))
                        topic.blocks.forEach { block ->
                            ContentBlockView(block = block, fontScale = fontScale)
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun ContentBlockView(block: ContentBlock, fontScale: Float) {
    val bodySize = (14.5f * fontScale).sp
    val bodyLine = (23f * fontScale).sp

    when (block.style) {
        BlockStyle.TEXT -> {
            Column {
                block.title?.let {
                    Text(it, fontSize = (14.5f * fontScale).sp, fontWeight = FontWeight.Bold, color = NamiTealDeep)
                    Spacer(Modifier.height(3.dp))
                }
                Text(block.body, fontSize = bodySize, lineHeight = bodyLine, color = MaterialTheme.colorScheme.onSurface)
            }
        }
        BlockStyle.BULLETS, BlockStyle.NUMBERED -> {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                block.title?.let {
                    Text(it, fontSize = (14.5f * fontScale).sp, fontWeight = FontWeight.Bold, color = NamiTealDeep)
                }
                block.items.forEach { item ->
                    val prefix = if (block.style == BlockStyle.BULLETS) "• " else ""
                    Text(
                        "$prefix$item",
                        fontSize = bodySize,
                        lineHeight = bodyLine,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        BlockStyle.CALLOUT_INFO, BlockStyle.CALLOUT_WARNING, BlockStyle.CALLOUT_ACTION -> {
            val (bg, fg, icon) = when (block.style) {
                BlockStyle.CALLOUT_WARNING -> Triple(MaterialTheme.colorScheme.secondaryContainer, NamiRoseDeep, Icons.Filled.Warning)
                BlockStyle.CALLOUT_ACTION -> Triple(MaterialTheme.colorScheme.tertiaryContainer, NamiMauve, Icons.Filled.Lightbulb)
                else -> Triple(MaterialTheme.colorScheme.primaryContainer, NamiTealDeep, Icons.Filled.Info)
            }
            Surface(shape = RoundedCornerShape(14.dp), color = bg, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    block.title?.let {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(it, fontSize = (14f * fontScale).sp, fontWeight = FontWeight.Bold, color = fg)
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                    if (block.body.isNotBlank()) {
                        Text(block.body, fontSize = (13.8f * fontScale).sp, lineHeight = (22f * fontScale).sp)
                    }
                    block.items.forEach { item ->
                        Text("• $item", fontSize = (13.8f * fontScale).sp, lineHeight = (22f * fontScale).sp)
                    }
                }
            }
        }
        BlockStyle.TABLE -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                block.title?.let {
                    Text(
                        it,
                        fontSize = (14f * fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = NamiTealDeep,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NamiTealDeep)
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    block.tableHeaders.forEach { h ->
                        Text(
                            h,
                            color = Color.White,
                            fontSize = (12.5f * fontScale).sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                block.tableRows.forEachIndexed { rIdx, row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (rIdx % 2 == 0) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        row.forEach { cell ->
                            Text(
                                cell,
                                fontSize = (12.5f * fontScale).sp,
                                lineHeight = (18f * fontScale).sp,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
