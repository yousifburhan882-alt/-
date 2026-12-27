package com.example.ui

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BookPart
import com.example.model.PdfExportScope
import com.example.model.PdfGenerationState
import com.example.ui.theme.NamiRose
import com.example.ui.theme.NamiSuccess
import com.example.ui.theme.NamiSuccessContainer
import com.example.ui.theme.NamiTealDeep
import kotlinx.coroutines.launch

@Composable
fun PdfStudioScreen(
    vm: MainViewModel,
    pdfState: PdfGenerationState
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val saveDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { targetUri ->
        val src = pdfState.lastGeneratedPath
        if (targetUri != null && src != null) {
            scope.launch {
                val ok = vm.copyPdfToUri(src, targetUri)
                Toast.makeText(
                    context,
                    if (ok) "فایلی PDF بە سەرکەوتوویی پاشەکەوت کرا" else "پاشەکەوتکردن سەرکەوتوو نەبوو",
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionHeader(
                    title = "چاپخانەی کتێبی PDFی نامی",
                    subtitle = "دروستکردنی کتێبی فەرمی بە لۆگۆ و ڕەنگەکانی قوتابخانەی نامی",
                    accentColor = MaterialTheme.colorScheme.secondary
                )
            }

            // Cover Preview + Main Export CTA
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MiniatureBookCover()
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "چاپی گشتگیری کتێبەکە (PDF)",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "بەرگی فەرمی + لیژنەی پسپۆڕ + نەخشەڕێگای پێشینەکان + پێڕست + بەشی یەکەم و دووەم + هەموو ١٩ وانەکە (١٩٠ میتۆد و نموونەی وانە).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { vm.generatePdf(PdfExportScope.FullBook) },
                            enabled = !pdfState.isGenerating,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NamiRose,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("generate_full_pdf_button")
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (pdfState.isGenerating) "لە دروستکردندایە..." else "دروستکردنی کتێبی تەواوی PDF",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Live Generation Progress Card
            if (pdfState.isGenerating) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.5.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = pdfState.statusText,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { pdfState.progress.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = NamiRose,
                                trackColor = Color.White
                            )
                        }
                    }
                }
            }

            // Error Card
            pdfState.errorMessage?.let { err ->
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // Generated File Actions Card
            if (!pdfState.isGenerating && pdfState.lastGeneratedPath != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = NamiSuccessContainer),
                        border = BorderStroke(1.dp, NamiSuccess.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = NamiSuccess
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "فایلی PDF ئامادەیە بۆ چاپ و هاوبەشکردن!",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NamiTealDeep
                                    )
                                    Text(
                                        text = "${pdfState.lastPageCount} لاپەڕەی A4 • ${pdfState.lastFileSizeKb} KB",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF285C4B)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        vm.openPdfPreview(
                                            pdfState.lastGeneratedPath,
                                            pdfState.lastGeneratedName ?: "کتێبی نامی"
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("preview_pdf_button")
                                ) {
                                    Icon(Icons.Rounded.Preview, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("پێشبینین", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        saveDocLauncher.launch(
                                            pdfState.lastGeneratedName ?: "Nami_Handbook.pdf"
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("save_pdf_button")
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("پاشەکەوت", maxLines = 1)
                                }
                                IconButton(
                                    onClick = {
                                        val share = vm.buildShareIntent(pdfState.lastGeneratedPath)
                                        if (share != null) {
                                            context.startActivity(
                                                android.content.Intent.createChooser(share, "ناردنی PDF")
                                            )
                                        }
                                    },
                                    modifier = Modifier.testTag("share_pdf_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.Share,
                                        contentDescription = "هاوبەشکردنی PDF",
                                        tint = NamiTealDeep
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Partial Export Options
            item {
                SectionHeader(
                    title = "چاپی بەش بە بەش (بۆ ستاف و کۆبوونەوە)",
                    subtitle = "هەر بەشێک یان هەر وانەیەک بە جیا بۆ چاپکردنی ئاسان",
                    accentColor = MaterialTheme.colorScheme.primary
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExportOptionRow(
                        title = "بەشی یەکەم بە تەنیا",
                        subtitle = "فەلسەفە، HR، فینلەندی، ADHD (٢٥ دۆخ) و سێکتەرە پشتیوانەکان",
                        icon = Icons.Rounded.MenuBook,
                        enabled = !pdfState.isGenerating,
                        onClick = { vm.generatePdf(PdfExportScope.SinglePart(BookPart.PART_1)) }
                    )
                    ExportOptionRow(
                        title = "بەشی دووەم بە تەنیا",
                        subtitle = "KPIs، پاراستنی منداڵ، PBIS، RTI، AI و هاوبەشیی بەخێوکار",
                        icon = Icons.Rounded.AutoStories,
                        enabled = !pdfState.isGenerating,
                        onClick = { vm.generatePdf(PdfExportScope.SinglePart(BookPart.PART_2)) }
                    )
                    ExportOptionRow(
                        title = "کتێبچەی هەموو ١٩ وانەکە (١٩٠ میتۆد)",
                        subtitle = "بۆ دابەشکردن بەسەر تەواوی مامۆستایانی قوتابخانەدا",
                        icon = Icons.Rounded.School,
                        enabled = !pdfState.isGenerating,
                        onClick = { vm.generatePdf(PdfExportScope.AllSubjects) }
                    )
                    ExportOptionRow(
                        title = "پوختەی لیژنە و پێشینەکانی وەرزی دووەم",
                        subtitle = "بۆ کۆبوونەوەی بەڕێوەبەر و دەستەی کارگێڕی",
                        icon = Icons.Rounded.Star,
                        enabled = !pdfState.isGenerating,
                        onClick = { vm.generatePdf(PdfExportScope.CommitteeAndPriority) }
                    )
                }
            }

            item {
                Text(
                    text = "ڕێبەری چاپکردنی تاکە وانە (١٠ میتۆد):",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            items(vm.repository.subjects, key = { "pdf_${it.id}" }) { subject ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !pdfState.isGenerating) {
                            vm.generatePdf(PdfExportScope.SingleSubject(subject.id, subject.title))
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${subject.title} — ١٠ میتۆد",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = "دروستکردنی PDF",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExportOptionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick),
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
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Rounded.PictureAsPdf,
                contentDescription = "چاپکردن",
                tint = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfPreviewScreen(
    vm: MainViewModel,
    filePath: String,
    title: String,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pageIndex by remember { mutableIntStateOf(0) }
    var pageCount by remember { mutableIntStateOf(0) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val saveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = vm.copyPdfToUri(filePath, uri)
                Toast.makeText(
                    context,
                    if (ok) "PDF پاشەکەوت کرا" else "هەڵە لە پاشەکەوتکردن",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    LaunchedEffect(filePath, pageIndex) {
        isLoading = true
        val (count, bmp) = vm.loadPdfPreviewPage(filePath, pageIndex)
        pageCount = count
        bitmap = bmp
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "پێشبینینی کتێبی PDF",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (pageCount > 0) "لاپەڕە ${pageIndex + 1} لە $pageCount" else title,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("pdf_preview_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "گەڕانەوە")
                    }
                },
                actions = {
                    IconButton(onClick = { saveLauncher.launch(title.ifBlank { "Nami_Handbook.pdf" }) }) {
                        Icon(Icons.Rounded.Download, contentDescription = "پاشەکەوتکردن")
                    }
                    IconButton(onClick = {
                        vm.buildShareIntent(filePath)?.let { intent ->
                            context.startActivity(android.content.Intent.createChooser(intent, "هاوبەشکردن"))
                        }
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = "هاوبەشکردن")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator()
                } else {
                    val bmp = bitmap
                    if (bmp != null) {
                        Surface(
                            modifier = Modifier
                                .widthIn(max = 560.dp)
                                .aspectRatio(595f / 842f),
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            shadowElevation = 6.dp
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "لاپەڕەی ${pageIndex + 1} لە PDF",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        Text("نەتوانرا لاپەڕەکە پیشان بدرێت.")
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = { if (pageIndex > 0) pageIndex -= 1 },
                        enabled = pageIndex > 0,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("پێشوو")
                    }
                    Text(
                        text = if (pageCount > 0) "${pageIndex + 1} / $pageCount" else "—",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Button(
                        onClick = { if (pageIndex < pageCount - 1) pageIndex += 1 },
                        enabled = pageIndex < pageCount - 1,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("دواتر")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
