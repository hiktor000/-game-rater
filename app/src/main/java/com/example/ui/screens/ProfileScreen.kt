package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.AchievementEntity
import com.example.ui.GameViewModel
import com.example.ui.components.DeveloperSignature
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(viewModel: GameViewModel) {
    val locale by viewModel.locale.collectAsState()
    val profile by viewModel.userProfile.collectAsState()
    val achievements by viewModel.allAchievements.collectAsState()

    val isArabic = locale == "ar"
    fun loc(en: String, ar: String) = if (isArabic) ar else en

    if (profile == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = NeonPurple)
        }
        return
    }

    val user = profile!!

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAvatarPicker by remember { mutableStateOf(false) }

    // Avatar lists
    val avatars = listOf("avatar_1", "avatar_2", "avatar_3", "avatar_4", "avatar_5")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // --- PROFILE HEADER CORE CARD ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(NeonIndigo.copy(alpha = 0.5f), DarkBg)
                        )
                    )
                    .statusBarsPadding()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Profile Image
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(GlassBg, CircleShape)
                            .border(2.dp, Brush.horizontalGradient(listOf(NeonPurple, NeonCyan)), CircleShape)
                            .clickable { showAvatarPicker = true },
                        contentAlignment = Alignment.Center
                    ) {
                        // Display avatar initials
                        Text(
                            text = user.username.take(2).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 32.sp
                        )

                        // Floating camera edit icon
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(30.dp)
                                .background(NeonPink, CircleShape)
                                .border(1.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = "Edit Avatar", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = user.username,
                        style = MaterialTheme.typography.headlineMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = loc(user.bio, user.arabicBio),
                        color = TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Edit Bio Button
                        Button(
                            onClick = { showEditProfileDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = loc("Edit Profile", "تعديل الحساب"), fontSize = 12.sp)
                        }

                        // Toggle Language Button
                        Button(
                            onClick = { viewModel.setLocale(if (isArabic) "en" else "ar") },
                            colors = ButtonDefaults.buttonColors(containerColor = GlassBg),
                            border = BorderStroke(1.dp, GlassBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("locale_toggle")
                        ) {
                            Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = if (isArabic) "English UI" else "الواجهة العربية", color = NeonCyan, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // --- RPG LEVEL & XP METRIC PROGRESS CARD ---
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.MilitaryTech, contentDescription = null, tint = StarGold, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = loc("Gamer Ranking Profile", "المستوى والترتيب"),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = loc("CRITIC LEVEL ${user.level}", "مستوى الناقد: ${user.level}"),
                                color = NeonCyan,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }

                        // XP Gauge Indicator
                        Text(
                            text = "${user.xp} / ${user.nextLevelXp} XP",
                            color = NeonPink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val progress = user.xp.toFloat() / user.nextLevelXp.toFloat()
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = NeonPink,
                        trackColor = GlassBorder
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Player Stats counters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatCounter(label = loc("Completed Games", "ألعاب منتهية"), count = user.completedCount)
                        StatCounter(label = loc("Critique Reviews", "مراجعات مكتوبة"), count = user.reviewsCount)
                        StatCounter(label = loc("Trophies Unlocked", "إنجازات مفتوحة"), count = achievements.count { it.isUnlocked })
                    }
                }
            }
        }

        // --- TROPHY ACHIEVEMENT CABINET CABINET ---
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = loc("Achievement Trophy Cabinet", "خزانة الإنجازات والبطولات"),
                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (achievements.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(GlassBg, RoundedCornerShape(12.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = loc("No achievements registered.", "لا توجد إنجازات مسجلة."), color = TextMuted)
                    }
                }
            }
        }

        // Symmetrical Trophy list items
        items(achievements) { ach ->
            AchievementCabinetItem(ach = ach, isArabic = isArabic)
        }

        // --- ABOUT THE APPLICATION INFO ---
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Spacer(modifier = Modifier.height(20.dp))
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = loc("About Nexus Games", "حول منصة Nexus Games"),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = loc(
                            "Nexus Games is a next-generation decentralized video game review and critique platform built exclusively for core gamers. Formulate reviews, unlock Achievements, gain XP levels, compare specifications side-by-side, and explore upcoming launches in real-time.",
                            "منصة Nexus Games هي وجهة متكاملة لعشاق الألعاب واللاعبين المحترفين لتقييم ومراجعة الألعاب، واكتساب نقاط الخبرة (XP)، وفتح الإنجازات الكبرى، ومقارنة متطلبات تشغيل الحاسب الشخصي ومتابعة صفقات ومبيعات الألعاب."
                        ),
                        color = TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // --- VIOLET GLOWING DEVELOPER SIGNATURE ---
        item {
            Spacer(modifier = Modifier.height(20.dp))
            DeveloperSignature(isLarge = true)
            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // --- BIO EDITOR DIALOG ---
    if (showEditProfileDialog) {
        var editUsername by remember { mutableStateOf(user.username) }
        var editBio by remember { mutableStateOf(user.bio) }
        var editArabicBio by remember { mutableStateOf(user.arabicBio) }

        Dialog(onDismissRequest = { showEditProfileDialog = false }) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            ) {
                Column(modifier = Modifier.padding(4.dp)) {
                    Text(
                        text = loc("Edit Gamer Profile", "تعديل الملف الشخصي"),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = editUsername,
                        onValueChange = { editUsername = it },
                        label = { Text(text = loc("Username", "اسم المستخدم"), color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = GlassBg,
                            unfocusedContainerColor = GlassBg
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = editBio,
                        onValueChange = { editBio = it },
                        label = { Text(text = loc("Bio (English)", "السيرة الذاتية (بالإنجليزي)"), color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = GlassBg,
                            unfocusedContainerColor = GlassBg
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = editArabicBio,
                        onValueChange = { editArabicBio = it },
                        label = { Text(text = loc("Bio (Arabic)", "السيرة الذاتية (بالعربي)"), color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = GlassBg,
                            unfocusedContainerColor = GlassBg
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showEditProfileDialog = false }) {
                            Text(text = loc("Cancel", "إلغاء"), color = TextMuted)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = {
                                if (editUsername.trim().isNotEmpty()) {
                                    viewModel.updateUserProfile(
                                        username = editUsername.trim(),
                                        bio = editBio.trim(),
                                        arabicBio = editArabicBio.trim(),
                                        avatar = user.profilePic
                                    )
                                    showEditProfileDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                        ) {
                            Text(text = loc("Save", "حفظ"))
                        }
                    }
                }
            }
        }
    }

    // --- AVATAR CHIPS SELECTION DIALOG ---
    if (showAvatarPicker) {
        Dialog(onDismissRequest = { showAvatarPicker = false }) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = loc("Select Gamer Avatar Symbol", "اختر رمز الهوية الخاص بك"),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    avatars.forEach { av ->
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(NeonPurple.copy(alpha = 0.2f), CircleShape)
                                .border(
                                    2.dp,
                                    if (user.profilePic == av) NeonCyan else Color.Transparent,
                                    CircleShape
                                )
                                .clickable {
                                    viewModel.updateUserProfile(
                                        username = user.username,
                                        bio = user.bio,
                                        arabicBio = user.arabicBio,
                                        avatar = av
                                    )
                                    showAvatarPicker = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = av.takeLast(1), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = { showAvatarPicker = false }, modifier = Modifier.align(Alignment.End)) {
                    Text(text = loc("Close", "إغلاق"), color = TextMuted)
                }
            }
        }
    }
}

@Composable
fun StatCounter(label: String, count: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$count",
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp
        )
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 11.sp
        )
    }
}

@Composable
fun AchievementCabinetItem(
    ach: AchievementEntity,
    isArabic: Boolean
) {
    val alpha = if (ach.isUnlocked) 1.0f else 0.4f
    val glowColor = if (ach.isUnlocked) NeonCyan else Color.Transparent

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .border(
                1.dp,
                if (ach.isUnlocked) NeonCyan.copy(alpha = 0.4f) else GlassBorder.copy(alpha = 0.1f),
                RoundedCornerShape(16.dp)
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Trophy Cup icon representing achievement
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(
                        if (ach.isUnlocked) NeonCyan.copy(alpha = 0.15f) else GlassBg,
                        CircleShape
                    )
                    .border(
                        1.dp,
                        if (ach.isUnlocked) NeonCyan else GlassBorder,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = if (ach.isUnlocked) StarGold else TextMuted,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabic) ach.arabicTitle else ach.title,
                    color = if (ach.isUnlocked) Color.White else TextMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = if (isArabic) ach.arabicDescription else ach.description,
                    color = TextSecondary.copy(alpha = alpha),
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // XP badge reward
            Box(
                modifier = Modifier
                    .background(
                        if (ach.isUnlocked) NeonPink.copy(alpha = 0.15f) else GlassBg,
                        RoundedCornerShape(6.dp)
                    )
                    .border(
                        1.dp,
                        if (ach.isUnlocked) NeonPink else GlassBorder,
                        RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "+${ach.xpReward} XP",
                    color = if (ach.isUnlocked) NeonPink else TextMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
        }
    }
}
