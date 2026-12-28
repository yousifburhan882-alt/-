package com.example.ui

import android.content.Intent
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkHistory
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HandbookMetaData
import com.example.data.SchoolStaffData
import com.example.firebase.UserStaffProfile
import com.example.model.StaffDepartment
import com.example.model.StaffMemberInfo
import com.example.ui.theme.NamiMauve
import com.example.ui.theme.NamiRoseDeep
import com.example.ui.theme.NamiTeal
import com.example.ui.theme.NamiTealDeep
import com.example.ui.theme.NamiTealInk

private fun departmentColor(dept: StaffDepartment): Color = when (dept) {
    StaffDepartment.MANAGEMENT -> NamiTealInk
    StaffDepartment.COUNSELING -> NamiMauve
    StaffDepartment.LANGUAGES -> NamiTealDeep
    StaffDepartment.MATH_SCIENCE -> NamiRoseDeep
    StaffDepartment.HUMANITIES_ARTS -> NamiTeal
}

private fun isProfileFilled(profile: UserStaffProfile?): Boolean {
    if (profile == null) return false
    return profile.qualification.isNotBlank() ||
        profile.bio.isNotBlank() ||
        profile.experienceYears.isNotBlank() ||
        profile.gradesTaught.isNotBlank() ||
        profile.phoneNumber.isNotBlank() ||
        profile.responsibilities.isNotBlank() ||
        profile.achievements.isNotBlank() ||
        profile.goals.isNotBlank()
}

@Composable
fun StaffDirectoryScreen(
    profilesMap: Map<String, UserStaffProfile>,
    onBack: () -> Unit,
    onOpenStaffProfile: (StaffMemberInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var searchQuery by remember { mutableStateOf("") }
    var selectedDept by remember { mutableStateOf<StaffDepartment?>(null) }

    val filteredStaff = remember(searchQuery, selectedDept) {
        val q = searchQuery.trim().lowercase()
        SchoolStaffData.staffMembers.filter { member ->
            val deptOk = selectedDept == null || member.department == selectedDept
            val queryOk = q.isEmpty() ||
                member.fullName.lowercase().contains(q) ||
                member.roleTitle.lowercase().contains(q) ||
                member.subjectHint.lowercase().contains(q)
            deptOk && queryOk
        }
    }

    val completedCount = remember(profilesMap) {
        SchoolStaffData.staffMembers.count { isProfileFilled(profilesMap[it.id]) }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("staff_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "گەڕانەوە")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("ستافی قوتابخانەی نامی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "${SchoolStaffData.staffMembers.size} ئەندام • $completedCount پرۆفایل پڕکراوەتەوە",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .background(Brush.linearGradient(listOf(NamiTealInk, NamiTealDeep, NamiTeal)))
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(
                                "دەستەی کارگێڕی و مامۆستایان",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "کلیک لەسەر ناوی هەر ستافێک بکە بۆ بینین و نووسینی پرۆفایلی وردی زانستی، ئەزموون، بەرپرسیارێتی و ئامانجەکان.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE7F5F6)
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("گەڕان بەپێی ناو یان پسپۆڕی...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "سڕینەوە")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("staff_search_input")
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedDept == null,
                            onClick = { selectedDept = null },
                            label = { Text("هەمووی (${SchoolStaffData.staffMembers.size})") }
                        )
                    }
                    items(StaffDepartment.entries) { dept ->
                        val count = SchoolStaffData.staffMembers.count { it.department == dept }
                        FilterChip(
                            selected = selectedDept == dept,
                            onClick = { selectedDept = dept },
                            label = { Text("${dept.titleKu} ($count)") }
                        )
                    }
                }
            }

            items(filteredStaff, key = { it.id }) { member ->
                val saved = profilesMap[member.id]
                val hasProfile = isProfileFilled(saved)
                val accent = departmentColor(member.department)

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, if (hasProfile) accent.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenStaffProfile(member) }
                        .testTag("staff_card_${member.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = member.fullName.firstOrNull()?.toString() ?: "ن",
                                color = accent,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = member.fullName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (hasProfile) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = "پرۆفایل تۆمارکراوە",
                                        tint = NamiTealDeep,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = member.roleTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                PillBadge(
                                    text = member.subjectHint,
                                    containerColor = accent.copy(alpha = 0.12f),
                                    contentColor = accent
                                )
                                if (hasProfile) {
                                    PillBadge(
                                        text = "پرۆفایل ئامادەیە",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = NamiTealInk
                                    )
                                }
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun StaffProfileDetailScreen(
    member: StaffMemberInfo,
    savedProfile: UserStaffProfile?,
    onBack: () -> Unit,
    onSaveProfile: (UserStaffProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val accent = departmentColor(member.department)

    var fullName by remember(member.id, savedProfile) {
        mutableStateOf(savedProfile?.fullName?.takeIf { it.isNotBlank() } ?: member.fullName)
    }
    var roleTitle by remember(member.id, savedProfile) {
        mutableStateOf(savedProfile?.roleTitle?.takeIf { it.isNotBlank() } ?: member.roleTitle)
    }
    var qualification by remember(member.id, savedProfile) { mutableStateOf(savedProfile?.qualification ?: "") }
    var experienceYears by remember(member.id, savedProfile) { mutableStateOf(savedProfile?.experienceYears ?: "") }
    var gradesTaught by remember(member.id, savedProfile) { mutableStateOf(savedProfile?.gradesTaught ?: "") }
    var phoneNumber by remember(member.id, savedProfile) { mutableStateOf(savedProfile?.phoneNumber ?: "") }
    var email by remember(member.id, savedProfile) { mutableStateOf(savedProfile?.email ?: "") }
    var bio by remember(member.id, savedProfile) { mutableStateOf(savedProfile?.bio ?: "") }
    var responsibilities by remember(member.id, savedProfile) { mutableStateOf(savedProfile?.responsibilities ?: "") }
    var achievements by remember(member.id, savedProfile) { mutableStateOf(savedProfile?.achievements ?: "") }
    var goals by remember(member.id, savedProfile) { mutableStateOf(savedProfile?.goals ?: "") }
    var officeHours by remember(member.id, savedProfile) { mutableStateOf(savedProfile?.officeHours ?: "") }

    val canSave = fullName.trim().isNotEmpty() && roleTitle.trim().isNotEmpty()

    val shareProfile: () -> Unit = {
        val text = buildString {
            appendLine(HandbookMetaData.SCHOOL_NAME_KU)
            appendLine("پرۆفایلی ستاف: $fullName")
            appendLine("پلە و پسپۆڕی: $roleTitle")
            appendLine("بەش: ${member.department.titleKu}")
            if (qualification.isNotBlank()) appendLine("بڕوانامە: $qualification")
            if (experienceYears.isNotBlank()) appendLine("ئەزموون: $experienceYears")
            if (gradesTaught.isNotBlank()) appendLine("پۆلەکان: $gradesTaught")
            if (phoneNumber.isNotBlank()) appendLine("تەلەفۆن: $phoneNumber")
            if (email.isNotBlank()) appendLine("ئیمەیڵ: $email")
            if (officeHours.isNotBlank()) appendLine("کاتی فەرمی پەیوەندی: $officeHours")
            if (bio.isNotBlank()) appendLine("\nپوختە و فەلسەفەی وانەوتنەوە:\n$bio")
            if (responsibilities.isNotBlank()) appendLine("\nئەرک و بەرپرسیارێتییەکان:\n$responsibilities")
            if (achievements.isNotBlank()) appendLine("\nدەستکەوت و خولەکان:\n$achievements")
            if (goals.isNotBlank()) appendLine("\nئامانجەکانی وەرزی دووەم:\n$goals")
        }
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "پرۆفایلی $fullName")
                putExtra(Intent.EXTRA_TEXT, text.trim())
            }
            context.startActivity(Intent.createChooser(intent, "هاوبەشکردنی پرۆفایل"))
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("staff_profile_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "گەڕانەوە")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(member.department.titleKu, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = shareProfile, modifier = Modifier.testTag("staff_profile_share_button")) {
                    Icon(Icons.Filled.Share, contentDescription = "هاوبەشکردنی پرۆفایل", tint = NamiTealDeep)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Profile header
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = accent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(fullName, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(roleTitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.92f))
                            Spacer(Modifier.height(4.dp))
                            PillBadge(
                                text = member.department.titleKu,
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White
                            )
                        }
                    }
                }
            }

            // Section 1: Basic Info
            item {
                ProfileFormSection(title = "١. زانیاری سەرەکی و پەیوەندی", icon = Icons.Filled.Badge) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { if (it.length <= 120) fullName = it },
                        label = { Text("ناوی تەواو") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("staff_field_name")
                    )
                    OutlinedTextField(
                        value = roleTitle,
                        onValueChange = { if (it.length <= 160) roleTitle = it },
                        label = { Text("پلە / پسپۆڕی وانە") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("staff_field_role")
                    )
                    OutlinedTextField(
                        value = gradesTaught,
                        onValueChange = { if (it.length <= 200) gradesTaught = it },
                        label = { Text("پۆل و بەشەکان (نموونە: پۆلی ٤–٦)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { if (it.length <= 60) phoneNumber = it },
                        label = { Text("ژمارەی مۆبایل") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { if (it.length <= 120) email = it },
                        label = { Text("ئیمەیڵی فەرمی") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = officeHours,
                        onValueChange = { if (it.length <= 200) officeHours = it },
                        label = { Text("کاتی فەرمی پەیوەندی لەگەڵ بەخێوکار") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Section 2: Academic & Experience
            item {
                ProfileFormSection(title = "٢. ئاستی زانستی و ئەزموون", icon = Icons.Filled.School) {
                    OutlinedTextField(
                        value = qualification,
                        onValueChange = { if (it.length <= 300) qualification = it },
                        label = { Text("بڕوانامە و زانکۆ / پسپۆڕی ورد") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth().testTag("staff_field_qualification")
                    )
                    OutlinedTextField(
                        value = experienceYears,
                        onValueChange = { if (it.length <= 80) experienceYears = it },
                        label = { Text("ساڵانی ئەزموون و شوێنەکانی پێشوو") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { if (it.length <= 1500) bio = it },
                        label = { Text("پوختەی کەسی و فەلسەفەی وانەوتنەوە") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth().testTag("staff_field_bio")
                    )
                }
            }

            // Section 3: Responsibilities & Achievements
            item {
                ProfileFormSection(title = "٣. ئەرک، لیژنەکان و دەستکەوتەکان", icon = Icons.Filled.Star) {
                    OutlinedTextField(
                        value = responsibilities,
                        onValueChange = { if (it.length <= 1000) responsibilities = it },
                        label = { Text("ئەرکە سەرەکییەکان و ئەندامێتی لیژنەکان") },
                        minLines = 2,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = achievements,
                        onValueChange = { if (it.length <= 1000) achievements = it },
                        label = { Text("خول، بڕوانامەی ڕاهێنان و دەستکەوتەکان") },
                        minLines = 2,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Section 4: Semester Goals
            item {
                ProfileFormSection(title = "٤. ئامانجەکانی وەرزی دووەم (IDP)", icon = Icons.Filled.WorkHistory) {
                    OutlinedTextField(
                        value = goals,
                        onValueChange = { if (it.length <= 1000) goals = it },
                        label = { Text("ئامانجەکانی گەشەپێدانی کەسی بۆ ٢٠٢٦–٢٠٢٧") },
                        minLines = 2,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Save button
            item {
                Button(
                    onClick = {
                        onSaveProfile(
                            UserStaffProfile(
                                id = member.id,
                                fullName = fullName.trim(),
                                roleTitle = roleTitle.trim(),
                                department = member.department.titleKu,
                                qualification = qualification.trim(),
                                experienceYears = experienceYears.trim(),
                                gradesTaught = gradesTaught.trim(),
                                phoneNumber = phoneNumber.trim(),
                                email = email.trim(),
                                bio = bio.trim(),
                                responsibilities = responsibilities.trim(),
                                achievements = achievements.trim(),
                                goals = goals.trim(),
                                officeHours = officeHours.trim()
                            )
                        )
                    },
                    enabled = canSave,
                    colors = ButtonDefaults.buttonColors(containerColor = NamiTealDeep),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("staff_save_profile_button")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("پاشەکەوتکردنی پرۆفایل لە هەوردا", style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ProfileFormSection(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = NamiTealDeep, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NamiTealInk)
            }
            content()
        }
    }
}
