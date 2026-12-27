package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Toys
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HandbookRepository
import com.example.model.PdfExportScope
import com.example.model.SubjectCategory
import com.example.model.SubjectGuide
import com.example.model.TeachingMethod
import com.example.ui.theme.NamiRoseDeep
import com.example.ui.theme.NamiTealDeep

@Composable
fun SubjectsScreen(
    onOpenSubject: (String) -> Unit,
    onExportAllSubjectsPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<SubjectCategory?>(null) }

    val subjects = remember(query, selectedCategory) {
        HandbookRepository.searchSubjects(query).filter {
            selectedCategory == null || it.category == selectedCategory
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "١٩ وانە × ١٠ ڕێگە = ١٩٠ ڕێگەی فێرکردن",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "هەر وانەیەک ١٠ ڕێگەی جیاواز بە نموونەی کرداری و پێشنیاری چارەسەر بە یاری.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onExportAllSubjectsPdf,
                        modifier = Modifier.testTag("export_all_subjects_pdf")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("PDFی هەموو ١٩ وانەکە")
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("گەڕان لە وانە یان ڕێگەی فێرکردن...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "سڕینەوە")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("هەمووی (${HandbookRepository.allSubjects.size})") }
                    )
                }
                items(SubjectCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.titleKu) }
                    )
                }
            }
        }

        items(subjects, key = { it.id }) { subject ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenSubject(subject.id) }
                    .testTag("subject_card_${subject.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (subject.category == SubjectCategory.LANGUAGES) NamiTealDeep else NamiRoseDeep,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("${subject.number}", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(subject.titleKu, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(subject.titleEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        PillBadge(
                            text = "${subject.methods.size} ڕێگە • ${subject.category.titleKu}",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}

@Composable
fun SubjectDetailScreen(
    subject: SubjectGuide,
    fontScale: Float,
    onBack: () -> Unit,
    onExportSubjectPdf: (PdfExportScope.SingleSubject) -> Unit,
    onShareMethod: (SubjectGuide, TeachingMethod) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Column(modifier = modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("subject_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "گەڕانەوە")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(subject.titleKu, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(subject.titleEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(
                    onClick = { onExportSubjectPdf(PdfExportScope.SingleSubject(subject.id, subject.titleKu)) },
                    modifier = Modifier.testTag("subject_pdf_button")
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = "PDFی ئەم وانەیە", tint = NamiRoseDeep)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    subject.overview,
                    fontSize = (14.5f * fontScale).sp,
                    lineHeight = (23f * fontScale).sp
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.Toys, contentDescription = null, tint = NamiRoseDeep)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("چارەسەر بە یاری (Play Therapy)", style = MaterialTheme.typography.titleSmall, color = NamiRoseDeep, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text(subject.playTherapyTip, fontSize = (13.5f * fontScale).sp, lineHeight = (21f * fontScale).sp)
                        }
                    }
                }
            }

            items(subject.methods, key = { it.number }) { method ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PillBadge(
                                text = "ڕێگەی ${method.number}",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = NamiTealDeep
                            )
                            Spacer(Modifier.weight(1f))
                            IconButton(
                                onClick = { onShareMethod(subject, method) },
                                modifier = Modifier.testTag("share_method_${subject.id}_${method.number}")
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = "هاوبەشکردنی ڕێگە", tint = NamiTealDeep)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            method.title,
                            fontSize = (15.5f * fontScale).sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            method.explanation,
                            fontSize = (14f * fontScale).sp,
                            lineHeight = (22f * fontScale).sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "نموونەی کرداری: ${method.practicalExample}",
                                fontSize = (13f * fontScale).sp,
                                lineHeight = (20f * fontScale).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
