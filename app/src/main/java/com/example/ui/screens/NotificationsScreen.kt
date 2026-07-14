package com.example.ui.screens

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NotificationEntity
import com.example.ui.GameViewModel
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun NotificationsScreen(viewModel: GameViewModel) {
    val locale by viewModel.locale.collectAsState()
    val notifications by viewModel.allNotifications.collectAsState()

    val isArabic = locale == "ar"
    fun loc(en: String, ar: String) = if (isArabic) ar else en

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .statusBarsPadding()
    ) {
        // --- SCREEN HEADER ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = NeonPurple,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = loc("System Notifications", "الإشعارات والتنبيهات"),
                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                )
            }

            if (notifications.isNotEmpty()) {
                TextButton(
                    onClick = { viewModel.clearAllNotifications() },
                    colors = ButtonDefaults.textButtonColors(contentColor = NeonCyan),
                    modifier = Modifier.testTag("clear_notifications_button")
                ) {
                    Icon(imageVector = Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = loc("Mark All Read", "قراءة الكل"), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // --- EMPTY STATE ---
        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.NotificationsNone,
                        contentDescription = "Empty",
                        tint = TextMuted,
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = loc("Your Inbox is Clean!", "صندوق الإشعارات فارغ!"),
                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = loc(
                            "We will alert you here whenever a new video game releases, when someone replies to your critique reviews, or when game sales trigger discounts.",
                            "سنقوم بتنبيهك هنا فور صدور ألعاب جديدة في الكتالوج، أو عندما يتفاعل الأعضاء الآخرون مع مراجعاتك وتقييماتك بالردود والإعجابات."
                        ),
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
            return
        }

        // --- NOTIFICATION TIMELINE LIST ---
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp)
        ) {
            items(notifications) { alert ->
                NotificationRowItem(alert = alert, isArabic = isArabic)
            }
        }
    }
}

@Composable
fun NotificationRowItem(
    alert: NotificationEntity,
    isArabic: Boolean
) {
    val (icon, tint, bg) = when(alert.type) {
        "new_game" -> Triple(Icons.Default.SportsEsports, AlertGreen, AlertGreen.copy(alpha = 0.15f))
        "discount" -> Triple(Icons.Default.LocalOffer, NeonPink, NeonPink.copy(alpha = 0.15f))
        "reply" -> Triple(Icons.Default.Forum, NeonPurple, NeonPurple.copy(alpha = 0.15f))
        "like" -> Triple(Icons.Default.ThumbUp, NeonCyan, NeonCyan.copy(alpha = 0.15f))
        else -> Triple(Icons.Default.Notifications, Color.White, GlassBg)
    }

    fun loc(en: String, ar: String) = if (isArabic) ar else en

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .then(
                if (!alert.isRead) {
                    Modifier.border(1.dp, tint.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                } else Modifier
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Badge
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(bg, CircleShape)
                    .border(1.dp, tint, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = loc(alert.title, alert.arabicTitle),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = loc(alert.description, alert.arabicDescription),
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }

            // Unread neon dot indicator
            if (!alert.isRead) {
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(tint, CircleShape)
                )
            }
        }
    }
}
