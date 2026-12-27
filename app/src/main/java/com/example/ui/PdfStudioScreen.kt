package com.example.ui

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.GeneratedPdfInfo
import com.example.model.PartId
import com.example.model.PdfExportScope
import com.example.ui.theme.NamiRoseDeep
import com.example.ui.theme.NamiTealDeep

@Composable
fun PdfStudioScreen(
    state: NamiUiState,
    formatFileSize: (Long) -> String,
    onGeneratePdf: (PdfExportScope) -> Unit,
    onPreviewPdf: (GeneratedPdfInfo) -> Unit,
    onSharePdf: (GeneratedPdfInfo) -> Unit,
    onSavePdf: (GeneratedPdfInfo) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val exportOptions: List<PdfExportScope> = remember {
        listOf(
            PdfExportScope.FullBook,
            PdfExportScope.CommitteeAndPriority,
            PdfExportScope.SinglePart(PartId.PART_1),
            PdfExportScope.SinglePart(PartId.PART_2),
            PdfExportScope.AllSubjects
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MiniatureBookCover(
                    titleKu = "ڕێبەری گشتگیری قوتابخانەی نامی",
                    subtitleKu = "تەواوی بەشی ١، بەشی ٢، ١٩ وانە و لیستی ئامادەکاری"
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "ستۆدیۆی چاپ و دروستکردنی PDF",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "بە فۆنتی کوردی، دیزاینی لۆگۆی نامی و پێڕستی ڕێکوپێک",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (state.pdfState.isGenerating) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(state.pdfState.statusText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { state.pdfState.progress },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        state.pdfState.errorText?.let { err ->
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(err, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(onClick = onClearError) { Text("داخستن") }
                    }
                }
            }
        }

        state.pdfState.lastGenerated?.let { latest ->
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, NamiTealDeep.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("دوایین فایلی ئامادەکراو", style = MaterialTheme.typography.labelMedium, color = NamiTealDeep, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(latest.titleKu, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "${latest.pageCount} لاپەڕە • ${formatFileSize(latest.sizeBytes)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onPreviewPdf(latest) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("studio_preview_button")
                            ) {
                                Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("بینین")
                            }
                            OutlinedButton(
                                onClick = { onSavePdf(latest) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("studio_save_button")
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("پاشەکەوت")
                            }
                            OutlinedButton(
                                onClick = { onSharePdf(latest) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("studio_share_button")
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("هاوبەش")
                            }
                        }
                    }
                }
            }
        }

        item { SectionHeader(title = "هەڵبژاردنی بەشی چاپکردن") }

        items(exportOptions, key = { it.key }) { scope ->
            val isFull = scope is PdfExportScope.FullBook
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (isFull) NamiRoseDeep.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.PictureAsPdf,
                        contentDescription = null,
                        tint = if (isFull) NamiRoseDeep else NamiTealDeep
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(scope.titleKu, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(scope.subtitleKu, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onGeneratePdf(scope) },
                        enabled = !state.pdfState.isGenerating,
                        colors = ButtonDefaults.buttonColors(containerColor = if (isFull) NamiRoseDeep else NamiTealDeep),
                        modifier = Modifier.testTag("generate_${scope.key}_button")
                    ) {
                        Text("دروستکردن")
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
fun PdfPreviewScreen(
    pdfInfo: GeneratedPdfInfo,
    loadPage: suspend (String, Int) -> Bitmap?,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var currentPage by remember { mutableIntStateOf(0) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(pdfInfo.filePath, currentPage) {
        loading = true
        bitmap = loadPage(pdfInfo.filePath, currentPage)
        loading = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("preview_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "گەڕانەوە")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(pdfInfo.titleKu, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text("لاپەڕە ${currentPage + 1} لە ${pdfInfo.pageCount}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onSave) {
                    Icon(Icons.Filled.Download, contentDescription = "پاشەکەوتکردن")
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Filled.Share, contentDescription = "هاوبەشکردن", tint = NamiRoseDeep)
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            if (loading) {
                CircularProgressIndicator(color = NamiTealDeep)
            } else {
                bitmap?.let { bmp ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        shadowElevation = 6.dp,
                        color = Color.White
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "لاپەڕەی ${currentPage + 1}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } ?: Text("نەتوانرا لاپەڕە بکرێتەوە")
            }
        }

        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { if (currentPage > 0) currentPage -= 1 },
                    enabled = currentPage > 0,
                    modifier = Modifier.testTag("preview_prev_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = null)
                    Text("پێشوو")
                }
                Text("${currentPage + 1} / ${pdfInfo.pageCount}", fontWeight = FontWeight.Bold)
                OutlinedButton(
                    onClick = { if (currentPage < pdfInfo.pageCount - 1) currentPage += 1 },
                    enabled = currentPage < pdfInfo.pageCount - 1,
                    modifier = Modifier.testTag("preview_next_button")
                ) {
                    Text("دواتر")
                    Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = null)
                }
            }
        }
    }
}
