package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.GameViewModel
import com.example.ui.components.DeveloperSignature
import com.example.ui.components.GlassCard
import com.example.ui.screens.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: GameViewModel by viewModels()
                val currentScreen by viewModel.currentScreen.collectAsState()
                val locale by viewModel.locale.collectAsState()
                val notifications by viewModel.allNotifications.collectAsState()

                val isArabic = locale == "ar"
                fun loc(en: String, ar: String) = if (isArabic) ar else en

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DarkBg)
                ) {
                    // --- SWITCH SCREEN ANIMATION ---
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(400))
                        },
                        label = "screen_transition"
                    ) { screen ->
                        when (screen) {
                            "splash" -> SplashScreen(viewModel)
                            else -> {
                                Scaffold(
                                    modifier = Modifier.fillMaxSize(),
                                    containerColor = DarkBg,
                                    bottomBar = {
                                        // Floating Bottom Bar
                                        FloatingBottomNavigation(
                                            currentScreen = screen,
                                            onNavigate = { viewModel.navigateTo(it) },
                                            unreadCount = notifications.count { !it.isRead },
                                            isArabic = isArabic
                                        )
                                    }
                                ) { innerPadding ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(innerPadding)
                                    ) {
                                        when (screen) {
                                            "home" -> HomeScreen(viewModel)
                                            "details" -> DetailsScreen(viewModel)
                                            "compare" -> CompareScreen(viewModel)
                                            "news" -> NewsScreen(viewModel)
                                            "notifications" -> NotificationsScreen(viewModel)
                                            "profile" -> ProfileScreen(viewModel)
                                            "admin" -> AdminDashboard(viewModel)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- NEON SPLASH SCREEN ---
@Composable
fun SplashScreen(viewModel: GameViewModel) {
    val context = LocalContext.current
    val logoId = context.resources.getIdentifier("img_app_logo_1783958465198", "drawable", context.packageName)

    val infiniteTransition = rememberInfiniteTransition(label = "splash_logo_pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Smooth logo fade-in
        alphaAnim.animateTo(1f, animationSpec = tween(1200))
        delay(2200) // Keep splash visible for 2.2s
        viewModel.navigateTo("home")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentAlignment = Alignment.Center
    ) {
        // Cosmic radial glow background
        Box(
            modifier = Modifier
                .size(300.dp)
                .blur(80.dp)
                .background(NeonPurple.copy(alpha = 0.25f), CircleShape)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer { alpha = alphaAnim.value }
        ) {
            // App Logo
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .background(GlassBg, CircleShape)
                    .border(2.dp, Brush.sweepGradient(listOf(NeonPurple, NeonCyan, NeonPink, NeonPurple)), CircleShape)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = if (logoId != 0) logoId else android.R.drawable.ic_lock_power_off,
                    contentDescription = "Nexus Games Logo",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "NEXUS GAMES",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 4.sp,
                    fontSize = 28.sp
                )
            )

            Text(
                text = "Next-Gen Critic & Specs Portal",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary,
                    letterSpacing = 1.5.sp
                )
            )

            Spacer(modifier = Modifier.height(60.dp))

            // Signature of the Developer (By Ahmed Grairi) with violet neon glow
            DeveloperSignature(isLarge = true)
        }
    }
}

// --- FLOATING GLASSMORPHIC BOTTOM BAR ---
@Composable
fun FloatingBottomNavigation(
    currentScreen: String,
    onNavigate: (String) -> Unit,
    unreadCount: Int,
    isArabic: Boolean
) {
    fun loc(en: String, ar: String) = if (isArabic) ar else en

    val items = listOf(
        NavigationItem("home", loc("Explore", "الرئيسية"), Icons.Default.SportsEsports),
        NavigationItem("compare", loc("Compare", "مقارنة"), Icons.Default.CompareArrows),
        NavigationItem("news", loc("News", "الأخبار"), Icons.Default.Campaign),
        NavigationItem("notifications", loc("Alerts", "تنبيهات"), Icons.Default.Notifications, badgeCount = unreadCount),
        NavigationItem("profile", loc("Profile", "حسابي"), Icons.Default.Person),
        NavigationItem("admin", loc("Admin", "المطور"), Icons.Default.AdminPanelSettings)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding() // Safe margin above bottom device gesture pill
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GlassBorder, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            borderStroke = null
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val active = currentScreen == item.route || (item.route == "home" && currentScreen == "details")
                    val color = if (active) NeonCyan else TextMuted

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .testTag("nav_btn_${item.route}")
                            .clickable { onNavigate(item.route) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = color,
                                modifier = Modifier.size(24.dp)
                            )

                            // Badge count for unread notification alerts
                            if (item.badgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 6.dp, y = (-6).dp)
                                        .background(NeonPink, CircleShape)
                                        .border(1.dp, Color.White, CircleShape)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "${item.badgeCount}",
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = item.label,
                            color = color,
                            fontSize = 9.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

data class NavigationItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val badgeCount: Int = 0
)
