package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.GameEntity
import com.example.data.ReviewEntity
import com.example.ui.GameViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailsScreen(viewModel: GameViewModel) {
    val context = LocalContext.current
    val locale by viewModel.locale.collectAsState()
    val game by viewModel.selectedGame.collectAsState()
    val reviews by viewModel.selectedGameReviews.collectAsState()
    val isFav by viewModel.isSelectedGameFavorite.collectAsState()

    val isArabic = locale == "ar"
    fun loc(en: String, ar: String) = if (isArabic) ar else en

    if (game == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = NeonPurple)
        }
        return
    }

    val activeGame = game!!
    val bannerId = context.resources.getIdentifier(activeGame.bannerResId, "drawable", context.packageName)

    // Review Submission state
    var showReviewDialog by remember { mutableStateOf(false) }
    var showTrailerDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Description, 1 = Specs, 2 = Ratings

    // Interactive image zoom state
    var zoomedImageId by remember { mutableStateOf<Int?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // --- HEADER BANNER WITH GRADIENT ---
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    AsyncImage(
                        model = if (bannerId != 0) bannerId else android.R.drawable.ic_menu_gallery,
                        contentDescription = activeGame.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        DarkBg.copy(alpha = 0.6f),
                                        DarkBg
                                    )
                                )
                            )
                    )

                    // Toolbar overlay
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.navigateTo("home") },
                            modifier = Modifier.background(DarkBg.copy(alpha = 0.6f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { viewModel.toggleFavorite(activeGame.id) },
                                modifier = Modifier.background(DarkBg.copy(alpha = 0.6f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (isFav) NeonPink else Color.White
                                )
                            }

                            // Share game button
                            IconButton(
                                onClick = {
                                    val sendIntent: Intent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, "Check out ${activeGame.title} on Nexus Games! Rating: ${activeGame.scoreAverage}/10")
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, null)
                                    context.startActivity(shareIntent)
                                },
                                modifier = Modifier.background(DarkBg.copy(alpha = 0.6f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    // Floating Play Trailer Button
                    if (activeGame.trailerUrl.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(64.dp)
                                .background(NeonPurple.copy(alpha = 0.8f), CircleShape)
                                .border(2.dp, Color.White, CircleShape)
                                .clickable { showTrailerDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Play Trailer",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
            }

            // --- TITLE & CORE METRICS CARD ---
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = loc(activeGame.title, activeGame.arabicTitle),
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 24.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = activeGame.developer,
                                    color = NeonCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(text = "•", color = TextMuted)
                                Text(
                                    text = activeGame.publisher,
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        RatingGauge(score = activeGame.scoreAverage, size = 68.dp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Story Duration, Complete, size Specs Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SpecBlock(
                            icon = Icons.Default.MenuBook,
                            label = loc("Story Campaign", "طور القصة"),
                            value = "${activeGame.durationStory}h"
                        )
                        SpecBlock(
                            icon = Icons.Default.EmojiEvents,
                            label = loc("100% Completion", "إنجاز 100%"),
                            value = "${activeGame.durationComplete}h"
                        )
                        SpecBlock(
                            icon = Icons.Default.Save,
                            label = loc("Install Size", "حجم اللعبة"),
                            value = "${activeGame.sizeGb} GB"
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Complete state toggler
                    Button(
                        onClick = { viewModel.markGameAsCompleted(activeGame.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activeGame.isCompleted) AlertGreen.copy(alpha = 0.2f) else GlassBg,
                            contentColor = if (activeGame.isCompleted) AlertGreen else NeonPurple
                        ),
                        border = BorderStroke(1.dp, if (activeGame.isCompleted) AlertGreen else NeonPurple),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("complete_toggle")
                    ) {
                        Icon(
                            imageVector = if (activeGame.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = "Completed",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (activeGame.isCompleted) {
                                loc("You Completed this Game! (+1000 XP)", "لقد أكملت هذه اللعبة! (+1000 XP)")
                            } else {
                                loc("Mark as Completed (+1000 XP)", "ضع علامة: تم الإكمال (+1000 XP)")
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // --- TABS SECTION ---
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .background(GlassBg, RoundedCornerShape(10.dp))
                        .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                        .padding(4.dp)
                ) {
                    val tabs = listOf(
                        loc("Details", "التفاصيل"),
                        loc("System Specs", "المواصفات"),
                        loc("Ratings Breakdown", "التقييمات")
                    )
                    tabs.forEachIndexed { index, title ->
                        val active = selectedTab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) NeonPurple else Color.Transparent)
                                .clickable { selectedTab = index }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = if (active) Color.White else TextSecondary,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // --- TAB CONTENT ---
            when (selectedTab) {
                0 -> {
                    // --- DETAILS TAB (Description, Story, Awards, Pros/Cons, Screenshot Gallery) ---
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            // Description text
                            Text(
                                text = loc("Overview", "لمحة عامة"),
                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = loc(activeGame.description, activeGame.arabicDescription),
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary, lineHeight = 22.sp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Story and narrative
                            Text(
                                text = loc("Storyline", "قصة اللعبة"),
                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = loc(activeGame.story, activeGame.arabicStory),
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary, lineHeight = 22.sp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Awards block if exists
                            if (activeGame.awards.isNotEmpty()) {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.EmojiEvents,
                                            contentDescription = "Awards",
                                            tint = StarGold,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Column {
                                            Text(
                                                text = loc("Awards Won", "الجوائز والترشيحات"),
                                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                            )
                                            Text(
                                                text = loc(activeGame.awards, activeGame.arabicAwards).split(",").joinToString(" • "),
                                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            // Screenshot Gallery (Using game banners & logo placeholders)
                            Text(
                                text = loc("Gameplay Screenshot Gallery", "معرض صور اللعب"),
                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Dynamic collection of 3-4 shots
                                val shots = listOf(bannerId, bannerId, bannerId)
                                shots.forEachIndexed { i, shot ->
                                    Box(
                                        modifier = Modifier
                                            .size(160.dp, 100.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                                            .clickable { zoomedImageId = shot }
                                    ) {
                                        AsyncImage(
                                            model = if (shot != 0) shot else android.R.drawable.ic_menu_gallery,
                                            contentDescription = "Gameplay Shot",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.2f))
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // PROS & CONS GRID
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Pros Card
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.ThumbUp, contentDescription = "Pros", tint = AlertGreen, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = loc("Pros", "الإيجابيات"), style = MaterialTheme.typography.titleMedium.copy(color = AlertGreen, fontWeight = FontWeight.Bold))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    val prosList = loc(activeGame.pros, activeGame.arabicPros).split("|")
                                    prosList.forEach { pro ->
                                        if (pro.trim().isNotEmpty()) {
                                            Row(modifier = Modifier.padding(bottom = 6.dp)) {
                                                Text(text = "•", color = AlertGreen, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(text = pro, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                                            }
                                        }
                                    }
                                }

                                // Cons Card
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.ThumbDown, contentDescription = "Cons", tint = NeonPink, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = loc("Cons", "السلبيات"), style = MaterialTheme.typography.titleMedium.copy(color = NeonPink, fontWeight = FontWeight.Bold))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    val consList = loc(activeGame.cons, activeGame.arabicCons).split("|")
                                    consList.forEach { con ->
                                        if (con.trim().isNotEmpty()) {
                                            Row(modifier = Modifier.padding(bottom = 6.dp)) {
                                                Text(text = "•", color = NeonPink, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(text = con, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    // --- SPECIFICATIONS TAB ---
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text(
                                text = loc("PC Hardware Requirements", "متطلبات تشغيل الحاسب الشخصي"),
                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Minimum Requirements
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = loc("MINIMUM REQUIREMENTS", "الحد الأدنى لمتطلبات التشغيل"),
                                    color = NeonCyan,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                SpecInfoRow(label = "CPU", value = activeGame.minCpu)
                                SpecInfoRow(label = "GPU", value = activeGame.minGpu)
                                SpecInfoRow(label = "RAM", value = activeGame.minRam)
                                SpecInfoRow(label = "Storage", value = activeGame.minStorage)
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Recommended Requirements
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = loc("RECOMMENDED REQUIREMENTS", "متطلبات التشغيل الموصى بها"),
                                    color = NeonPink,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                SpecInfoRow(label = "CPU", value = activeGame.recCpu)
                                SpecInfoRow(label = "GPU", value = activeGame.recGpu)
                                SpecInfoRow(label = "RAM", value = activeGame.recRam)
                                SpecInfoRow(label = "Storage", value = activeGame.recStorage)
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Meta Specifications
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = loc("ADDITIONAL SPECIFICATIONS", "خصائص إضافية"),
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                SpecInfoRow(label = loc("Game Engine", "محرك اللعبة"), value = activeGame.engine)
                                SpecInfoRow(label = loc("Supported Platforms", "المنصات المدعومة"), value = activeGame.platforms)
                                SpecInfoRow(label = loc("Languages", "اللغات المدعومة"), value = activeGame.languages)
                                SpecInfoRow(label = loc("Age Rating", "التصنيف العمري"), value = activeGame.ratingAge)
                                SpecInfoRow(label = loc("Release Year", "سنة الإصدار"), value = "${activeGame.releaseYear}")
                            }
                        }
                    }
                }
                2 -> {
                    // --- MULTI-METRIC RATINGS BREAKDOWN TAB ---
                    item {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text(
                                text = loc("Gamer Breakdown Metrics", "تفاصيل تقييم ميكانيكيات اللعبة"),
                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            MetricSliderIndicator(label = loc("Graphics & Ray Tracing", "الرسومات والمؤثرات"), score = activeGame.scoreGraphics, color = NeonCyan)
                            MetricSliderIndicator(label = loc("Story & Lore Narrative", "القصة والحبكة والسيناريو"), score = activeGame.scoreStory, color = NeonPurple)
                            MetricSliderIndicator(label = loc("Gameplay Mechanics", "أسلوب اللعب والتحكم"), score = activeGame.scoreGameplay, color = NeonPink)
                            MetricSliderIndicator(label = loc("Musical Score & Audio Design", "الموسيقى والتأثيرات الصوتية"), score = activeGame.scoreSound, color = NeonBlue)
                            MetricSliderIndicator(label = loc("Optimization & Frame Rate Performance", "الأداء الفني واستقرار الإطارات"), score = activeGame.scorePerformance, color = AlertGreen)
                            MetricSliderIndicator(label = loc("Artificial Intelligence (AI)", "الذكاء الاصطناعي للأعداء"), score = activeGame.scoreAi, color = StarGold)
                            MetricSliderIndicator(label = loc("Replay Value & Post-Game content", "قيمة إعادة اللعب والمحتوى الإضافي"), score = activeGame.scoreReplayValue, color = NeonPink)
                        }
                    }
                }
            }

            // --- REVIEWS & COMMENTS TIMELINE ---
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = loc("Critiques & User Reviews (${reviews.size})", "مراجعات وتعليقات اللاعبين (${reviews.size})"),
                            style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                        )

                        TextButton(
                            onClick = { showReviewDialog = true },
                            colors = ButtonDefaults.textButtonColors(contentColor = NeonCyan),
                            modifier = Modifier.testTag("write_review_button")
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = loc("Write Review", "اكتب مراجعة"), fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (reviews.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(GlassBg, RoundedCornerShape(12.dp))
                                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = loc("No reviews written yet. Be the first to critic!", "لا توجد مراجعات حتى الآن. كن أول من يكتب تقييماً للعبة!"),
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            items(reviews) { review ->
                ReviewItemCard(review = review, viewModel = viewModel, isArabic = isArabic)
            }
        }

        // --- SUBMIT REVIEW FORM DIALOG ---
        if (showReviewDialog) {
            AddReviewDialog(
                gameId = activeGame.id,
                viewModel = viewModel,
                onDismiss = { showReviewDialog = false },
                isArabic = isArabic
            )
        }

        // --- TRAILER PLAYER POPUP DIALOG ---
        if (showTrailerDialog) {
            Dialog(onDismissRequest = { showTrailerDialog = false }) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Text(
                            text = loc("Watch Official Cinematic Trailer", "شاهد العرض الدعائي الرسمي للعبة"),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Icon(
                            imageVector = Icons.Filled.LiveTv,
                            contentDescription = "Trailer",
                            tint = NeonPink,
                            modifier = Modifier.size(64.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = loc(
                                "To watch the full trailer, we will redirect you to YouTube.",
                                "لمشاهدة العرض الكامل للعبة، سنقوم بنقلك وتوجيهك إلى تطبيق يوتيوب."
                            ),
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            TextButton(onClick = { showTrailerDialog = false }) {
                                Text(text = loc("Cancel", "إلغاء"), color = TextMuted)
                            }

                            Button(
                                onClick = {
                                    showTrailerDialog = false
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(activeGame.trailerUrl))
                                    context.startActivity(intent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                            ) {
                                Text(text = loc("Open YouTube", "افتح يوتيوب"))
                            }
                        }
                    }
                }
            }
        }

        // --- SCREENSHOT ZOOM LIGHTBOX ---
        if (zoomedImageId != null) {
            Dialog(onDismissRequest = { zoomedImageId = null }) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { zoomedImageId = null },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = zoomedImageId!!,
                        contentDescription = "Zoomed screenshot",
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun SpecBlock(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Box(
        modifier = Modifier
            .width(105.dp)
            .background(GlassBg, RoundedCornerShape(12.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = label, tint = NeonCyan, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label, color = TextMuted, fontSize = 10.sp, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
fun SpecInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextMuted, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(text = value, color = Color.White, fontSize = 13.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1f).padding(start = 16.dp))
    }
}

@Composable
fun MetricSliderIndicator(
    label: String,
    score: Double,
    color: Color
) {
    val progress = score.toFloat() / 10f
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = TextSecondary, fontSize = 13.sp)
            Text(text = "$score/10", color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = GlassBorder
        )
    }
}

@Composable
fun ReviewItemCard(
    review: ReviewEntity,
    viewModel: GameViewModel,
    isArabic: Boolean
) {
    var isReplying by remember { mutableStateOf(false) }
    var replyText by remember { mutableStateOf("") }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            // User profile circle avatar placeholder with custom character representation
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(NeonPurple.copy(alpha = 0.3f), CircleShape)
                    .border(1.dp, NeonPurple, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = review.username.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = review.username,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    // Average rating given out of 10
                    Box(
                        modifier = Modifier
                            .background(NeonCyan.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                            .border(1.dp, NeonCyan, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${review.scoreAverage}/10",
                            color = NeonCyan,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = review.reviewText,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                // Sub-Pros and Cons of the specific review if exist
                if (review.pros.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = AlertGreen, modifier = Modifier.size(14.dp))
                        Text(text = review.pros.split("|").joinToString(", "), style = MaterialTheme.typography.bodySmall.copy(color = AlertGreen, fontSize = 11.sp))
                    }
                }
                if (review.cons.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = null, tint = NeonPink, modifier = Modifier.size(14.dp))
                        Text(text = review.cons.split("|").joinToString(", "), style = MaterialTheme.typography.bodySmall.copy(color = NeonPink, fontSize = 11.sp))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Review Actions (Like, Reply, Report)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.clickable { viewModel.toggleLikeReview(review) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (review.isLikedByUser) Icons.Filled.ThumbUp else Icons.Filled.ThumbUp,
                            contentDescription = "Like",
                            tint = if (review.isLikedByUser) NeonCyan else TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${review.likesCount}",
                            color = if (review.isLikedByUser) NeonCyan else TextMuted,
                            fontSize = 12.sp
                        )
                    }

                    Row(
                        modifier = Modifier.clickable { isReplying = !isReplying },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Filled.Comment, contentDescription = "Reply", tint = TextMuted, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = if (isArabic) "ردود" else "Reply", color = TextMuted, fontSize = 12.sp)
                    }

                    Row(
                        modifier = Modifier.clickable { viewModel.reportReview(review) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Filled.Report, contentDescription = "Report", tint = TextMuted, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = if (isArabic) "إبلاغ" else "Report", color = TextMuted, fontSize = 12.sp)
                    }
                }

                // Replies list
                if (review.repliesJson.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkBg.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        review.repliesJson.split(";").forEach { reply ->
                            val parts = reply.split(":", limit = 2)
                            if (parts.size == 2) {
                                Row(modifier = Modifier.padding(vertical = 3.dp)) {
                                    Text(text = parts[0].trim() + ": ", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(text = parts[1].trim(), color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Interactive Reply Input Field
                AnimatedVisibility(visible = isReplying) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = replyText,
                            onValueChange = { replyText = it },
                            placeholder = { Text(text = if (isArabic) "اكتب رداً..." else "Write reply...", color = TextMuted, fontSize = 12.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            textStyle = TextStyle(fontSize = 12.sp, color = Color.White),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = NeonPurple,
                                unfocusedBorderColor = GlassBorder,
                                focusedContainerColor = GlassBg,
                                unfocusedContainerColor = GlassBg
                            ),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (replyText.trim().isNotEmpty()) {
                                    viewModel.addReplyToReview(review, replyText.trim())
                                    replyText = ""
                                    isReplying = false
                                }
                            },
                            modifier = Modifier.background(NeonPurple, CircleShape)
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddReviewDialog(
    gameId: Int,
    viewModel: GameViewModel,
    onDismiss: () -> Unit,
    isArabic: Boolean
) {
    fun loc(en: String, ar: String) = if (isArabic) ar else en

    var score by remember { mutableStateOf(8.0) }
    var reviewText by remember { mutableStateOf("") }
    var proText by remember { mutableStateOf("") }
    var conText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .verticalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.padding(4.dp)) {
                Text(
                    text = loc("Write Video Game Critique", "كتابة مراجعة ونقد للعبة"),
                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Score Selector
                Text(text = loc("Overall Score (out of 10):", "التقييم الشامل للعبة (من 10):"), color = TextSecondary, fontSize = 14.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Slider(
                        value = score.toFloat(),
                        onValueChange = { score = Math.round(it * 10.0) / 10.0 },
                        valueRange = 1.0f..10.0f,
                        steps = 89,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan, inactiveTrackColor = GlassBorder)
                    )
                    Text(text = String.format("%.1f/10", score), color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Review written text
                OutlinedTextField(
                    value = reviewText,
                    onValueChange = { reviewText = it },
                    label = { Text(text = loc("Critique Review Text", "نص المراجعة والتعليق"), color = TextMuted) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .testTag("review_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = GlassBg,
                        unfocusedContainerColor = GlassBg
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Pros
                OutlinedTextField(
                    value = proText,
                    onValueChange = { proText = it },
                    placeholder = { Text(text = loc("Key Pro (e.g., Stunning graphics)", "أبرز إيجابية (مثال: رسومات مبهرة)"), color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AlertGreen,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = GlassBg,
                        unfocusedContainerColor = GlassBg
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Cons
                OutlinedTextField(
                    value = conText,
                    onValueChange = { conText = it },
                    placeholder = { Text(text = loc("Key Con (e.g., Shorter narrative)", "أبرز سلبية (مثال: قصة قصيرة)"), color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = NeonPink,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = GlassBg,
                        unfocusedContainerColor = GlassBg
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(text = loc("Cancel", "إلغاء"), color = TextMuted)
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = {
                            if (reviewText.trim().isNotEmpty()) {
                                viewModel.submitReview(
                                    gameId = gameId,
                                    score = score,
                                    text = reviewText.trim(),
                                    pros = proText.trim(),
                                    cons = conText.trim()
                                )
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                    ) {
                        Text(text = loc("Post Review", "انشر التقييم"))
                    }
                }
            }
        }
    }
}
