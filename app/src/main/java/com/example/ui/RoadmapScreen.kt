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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.model.PdfExportScope
import com.example.ui.theme.NamiGold
import com.example.ui.theme.NamiGoldContainer
import com.example.ui.theme.NamiRoseDeep
import com.example.ui.theme.NamiTealDeep

@Composable
fun RoadmapScreen(
    vm: MainViewModel,
    checkedIds: Set<String>
) {
    val repo = vm.repository
    val total = repo.checklist.size.coerceAtLeast(1)
    val done = checkedIds.count { id -> repo.checklist.any { it.id == id } }
    val progress = done.toFloat() / total.toFloat()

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
                    title = "نەخشەڕێگای پێشینەکانی وەرزی دووەم",
                    subtitle = "وەڵامی لیژنەی پسپۆڕ: سەرەتا لە کام بابەتەوە دەست پێ بکەین؟",
                    accentColor = MaterialTheme.colorScheme.secondary,
                    trailing = {
                        OutlinedButton(
                            onClick = {
                                vm.generatePdf(PdfExportScope.CommitteeAndPriority, openAfterGenerate = true)
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PDF")
                        }
                    }
                )
            }

            // Interactive Checklist Progress Banner
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ئاستی ئامادەکاریی وەرزی دووەم",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "$done لە $total (${(progress * 100).toInt()}٪)",
                                style = MaterialTheme.typography.titleSmall,
                                color = NamiTealDeep,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.surface
                        )
                    }
                }
            }

            // 9 Priority Steps
            items(repo.priorityRoadmap, key = { it.id }) { item ->
                val isUrgent = item.priorityLevel == "زۆر بەپەلە"
                val isNeeded = item.priorityLevel == "پێویست"
                val badgeBg = when {
                    isUrgent -> MaterialTheme.colorScheme.secondaryContainer
                    isNeeded -> MaterialTheme.colorScheme.primaryContainer
                    else -> NamiGoldContainer
                }
                val badgeFg = when {
                    isUrgent -> NamiRoseDeep
                    isNeeded -> NamiTealDeep
                    else -> NamiGold
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { vm.openChapter(item.targetChapterId) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(badgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${item.orderNumber}",
                                style = MaterialTheme.typography.titleSmall,
                                color = badgeFg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PillBadge(item.priorityLevel, badgeBg, badgeFg)
                                Text(
                                    text = item.targetWeek,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = item.rationale,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Readiness Checklist
            item {
                Spacer(modifier = Modifier.height(6.dp))
                SectionHeader(
                    title = "لیستی پشکنینی جێبەجێکردن",
                    subtitle = "تیک لە هەر خاڵێک بدە کە تەواوت کردووە — خۆکارانە پاشەکەوت دەبێت",
                    accentColor = MaterialTheme.colorScheme.primary
                )
            }

            items(repo.checklist, key = { it.id }) { chk ->
                val isChecked = chk.id in checkedIds
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { vm.toggleChecklistItem(chk.id) }
                        .testTag("checklist_${chk.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isChecked)
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { vm.toggleChecklistItem(chk.id) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = chk.text,
                                style = MaterialTheme.typography.bodyMedium,
                                textDecoration = if (isChecked) TextDecoration.LineThrough else null,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${chk.group} • بەرپرس: ${chk.owner}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Expert Committee Roster
            item {
                Spacer(modifier = Modifier.height(6.dp))
                SectionHeader(
                    title = "ئەندامانی لیژنەی پسپۆڕ",
                    subtitle = "دەستەی سەرپەرشتیار و داڕێژەری ئەم کتێبە",
                    accentColor = MaterialTheme.colorScheme.secondary
                )
            }

            items(repo.committee, key = { it.id }) { member ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = member.roleTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = member.expertise,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = member.keyContribution,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
