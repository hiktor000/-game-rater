package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameEntity
import com.example.ui.GameViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonButton
import com.example.ui.theme.*

@Composable
fun AdminDashboard(viewModel: GameViewModel) {
    val locale by viewModel.locale.collectAsState()
    val allGames by viewModel.allGames.collectAsState()
    val newsList by viewModel.allNews.collectAsState()

    val isArabic = locale == "ar"
    fun loc(en: String, ar: String) = if (isArabic) ar else en

    var selectedPanel by remember { mutableIntStateOf(0) } // 0 = Telemetry, 1 = Add Game, 2 = Add News, 3 = Catalog Manager

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // --- DASHBOARD HEADER ---
        item {
            Column(modifier = Modifier.padding(16.dp).statusBarsPadding()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin",
                        tint = NeonPurple,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = loc("Game Studio Admin Console", "لوحة التحكم للمطورين"),
                        style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Panel Selector Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val panels = listOf(
                        loc("Telemetry", "الإحصائيات"),
                        loc("+ Game", "أضف لعبة"),
                        loc("+ News", "أضف خبر"),
                        loc("Catalog", "الكتالوج")
                    )
                    panels.forEachIndexed { i, title ->
                        val active = selectedPanel == i
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (active) NeonPurple else GlassBg, RoundedCornerShape(8.dp))
                                .border(1.dp, if (active) NeonPink else GlassBorder, RoundedCornerShape(8.dp))
                                .clickable { selectedPanel = i }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // --- ACTIVE SELECTED SUBPANEL ---
        when (selectedPanel) {
            0 -> {
                // --- TELEMETRY SUBPANEL ---
                item {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = loc("App Analytics Telemetry", "البيانات والتحليلات الفنية للمنصة"),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Stats Grid Cards
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Box(modifier = Modifier.weight(1f)) {
                                TelemetryMetricCard(
                                    label = loc("TOTAL REGISTERED GAMES", "مجموع الألعاب"),
                                    value = "${allGames.size}",
                                    icon = Icons.Default.SportsEsports,
                                    color = NeonCyan
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                TelemetryMetricCard(
                                    label = loc("INDUSTRY NEWS ARTICLES", "المقالات الإخبارية"),
                                    value = "${newsList.size}",
                                    icon = Icons.Default.Campaign,
                                    color = NeonPink
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Box(modifier = Modifier.weight(1f)) {
                                TelemetryMetricCard(
                                    label = loc("AVERAGE GAME REVIEW", "متوسط التقييم العام"),
                                    value = String.format("%.1f/10", allGames.map { it.scoreAverage }.average().takeIf { !it.isNaN() } ?: 0.0),
                                    icon = Icons.Default.Star,
                                    color = StarGold
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                TelemetryMetricCard(
                                    label = loc("PLATFORM SYSTEM STATUS", "حالة خادم المنصة"),
                                    value = "ONLINE",
                                    icon = Icons.Default.CloudQueue,
                                    color = AlertGreen
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Most Viewed Game details list
                        Text(
                            text = loc("Most Viewed Game Profiles", "الألعاب الأكثر تصفحاً وقراءة للتقييمات"),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        allGames.sortedByDescending { it.viewsCount }.take(3).forEach { game ->
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = loc(game.title, game.arabicTitle), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(text = game.developer, color = TextSecondary, fontSize = 11.sp)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.Visibility, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = "${game.viewsCount}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                // --- ADD GAME FORM SUBPANEL ---
                item {
                    AddGameForm(viewModel = viewModel, isArabic = isArabic)
                }
            }
            2 -> {
                // --- ADD NEWS FORM SUBPANEL ---
                item {
                    AddNewsForm(viewModel = viewModel, isArabic = isArabic)
                }
            }
            3 -> {
                // --- DATABASE CATALOG MANAGER SUBPANEL ---
                item {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = loc("Database Game Catalog Manager", "إدارة وتعديل كتالوج ألعاب المنصة"),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                items(allGames) { game ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = loc(game.title, game.arabicTitle), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(text = "${game.releaseYear} • ${game.developer}", color = TextSecondary, fontSize = 11.sp)
                            }

                            Row {
                                // Toggle completes state
                                IconButton(onClick = { viewModel.markGameAsCompleted(game.id) }) {
                                    Icon(
                                        imageVector = if (game.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = "Complete",
                                        tint = if (game.isCompleted) AlertGreen else TextMuted
                                    )
                                }

                                // Delete game records
                                IconButton(onClick = { viewModel.deleteGameAdmin(game) }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = NeonPink)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TelemetryMetricCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = value, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
        Text(text = label, color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AddGameForm(viewModel: GameViewModel, isArabic: Boolean) {
    fun loc(en: String, ar: String) = if (isArabic) ar else en

    var title by remember { mutableStateOf("") }
    var arabicTitle by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var arabicDescription by remember { mutableStateOf("") }
    var story by remember { mutableStateOf("") }
    var arabicStory by remember { mutableStateOf("") }
    var developer by remember { mutableStateOf("") }
    var publisher by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("2026") }
    var ageRating by remember { mutableStateOf("PEGI 18") }
    var storyDur by remember { mutableStateOf("20") }
    var completeDur by remember { mutableStateOf("50") }
    var sizeGb by remember { mutableStateOf("60") }
    var platforms by remember { mutableStateOf("PC,PlayStation,Xbox") }
    var languages by remember { mutableStateOf("Arabic,English") }
    var engine by remember { mutableStateOf("Unreal Engine 5") }
    var price by remember { mutableStateOf("59.99") }
    var discountPercent by remember { mutableStateOf("0") }

    // Rating sliders state
    var gScore by remember { mutableStateOf(8.0) }
    var sScore by remember { mutableStateOf(8.0) }
    var gpScore by remember { mutableStateOf(8.0) }
    var soundScore by remember { mutableStateOf(8.0) }
    var perfScore by remember { mutableStateOf(8.0) }
    var aiScore by remember { mutableStateOf(8.0) }
    var replayScore by remember { mutableStateOf(8.0) }

    // Pros & Cons lists
    var prosString by remember { mutableStateOf("Stunning graphics;Amazing narrative") }
    var consString by remember { mutableStateOf("High GPU requirements;Some small glitches") }

    Column(modifier = Modifier.padding(16.dp)) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = loc("Catalog Addition Details", "إدخال تفاصيل اللعبة"),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Text Inputs
            AdminTextField(value = title, onValueChange = { title = it }, label = loc("English Title", "اسم اللعبة بالإنجليزي"), testTag = "add_game_title_en")
            AdminTextField(value = arabicTitle, onValueChange = { arabicTitle = it }, label = loc("Arabic Title", "اسم اللعبة بالعربي"), testTag = "add_game_title_ar")
            AdminTextField(value = description, onValueChange = { description = it }, label = loc("English Description", "الوصف بالإنجليزي"), testTag = "add_game_desc_en")
            AdminTextField(value = arabicDescription, onValueChange = { arabicDescription = it }, label = loc("Arabic Description", "الوصف بالعربي"), testTag = "add_game_desc_ar")
            AdminTextField(value = story, onValueChange = { story = it }, label = loc("English Story", "القصة بالإنجليزي"), testTag = "add_game_story_en")
            AdminTextField(value = arabicStory, onValueChange = { arabicStory = it }, label = loc("Arabic Story", "القصة بالعربي"), testTag = "add_game_story_ar")

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) { AdminTextField(value = developer, onValueChange = { developer = it }, label = loc("Developer", "المطور"), testTag = "add_game_dev") }
                Box(modifier = Modifier.weight(1f)) { AdminTextField(value = publisher, onValueChange = { publisher = it }, label = loc("Publisher", "الناشر"), testTag = "add_game_pub") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) { AdminTextField(value = year, onValueChange = { year = it }, label = loc("Year", "سنة الإصدار"), testTag = "add_game_year") }
                Box(modifier = Modifier.weight(1f)) { AdminTextField(value = ageRating, onValueChange = { ageRating = it }, label = loc("Age Rating", "التصنيف العمري"), testTag = "add_game_age") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) { AdminTextField(value = storyDur, onValueChange = { storyDur = it }, label = loc("Story Dur (h)", "مدة القصة (ساعة)"), testTag = "add_game_story_dur") }
                Box(modifier = Modifier.weight(1f)) { AdminTextField(value = completeDur, onValueChange = { completeDur = it }, label = loc("100% Dur (h)", "مدة التختيم الكامل"), testTag = "add_game_complete_dur") }
                Box(modifier = Modifier.weight(1f)) { AdminTextField(value = sizeGb, onValueChange = { sizeGb = it }, label = loc("Size (GB)", "الحجم (غيغا)"), testTag = "add_game_size") }
            }

            AdminTextField(value = platforms, onValueChange = { platforms = it }, label = loc("Platforms (PC,PlayStation,Xbox...)", "المنصات (افصل بينها بفاصلة)"), testTag = "add_game_platforms")
            AdminTextField(value = languages, onValueChange = { languages = it }, label = loc("Languages (Arabic,English...)", "اللغات (افصل بينها بفاصلة)"), testTag = "add_game_languages")
            AdminTextField(value = engine, onValueChange = { engine = it }, label = loc("Game Engine", "محرك اللعبة"), testTag = "add_game_engine")

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) { AdminTextField(value = price, onValueChange = { price = it }, label = loc("Price ($)", "السعر بالدولار"), testTag = "add_game_price") }
                Box(modifier = Modifier.weight(1f)) { AdminTextField(value = discountPercent, onValueChange = { discountPercent = it }, label = loc("Discount (%)", "خصم (%)"), testTag = "add_game_discount") }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Rating Metrics Sliders
            Text(text = loc("System Metric Evaluation (1 - 10):", "تقييم الأنظمة الفنية والقصصية للعبة (1-10):"), color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            RatingSliderAdmin(label = loc("Graphics Score", "تقييم الرسومات"), score = gScore, onValueChange = { gScore = it })
            RatingSliderAdmin(label = loc("Story Score", "تقييم القصة"), score = sScore, onValueChange = { sScore = it })
            RatingSliderAdmin(label = loc("Gameplay Score", "تقييم أسلوب اللعب"), score = gpScore, onValueChange = { gpScore = it })
            RatingSliderAdmin(label = loc("Audio Score", "تقييم الصوت والتلحين"), score = soundScore, onValueChange = { soundScore = it })
            RatingSliderAdmin(label = loc("Performance Score", "تقييم الأداء"), score = perfScore, onValueChange = { perfScore = it })
            RatingSliderAdmin(label = loc("AI Enemy Score", "تقييم الأعداء والذكاء"), score = aiScore, onValueChange = { aiScore = it })
            RatingSliderAdmin(label = loc("Replay Value Score", "تقييم قيمة إعادة اللعب"), score = replayScore, onValueChange = { replayScore = it })

            Spacer(modifier = Modifier.height(12.dp))

            AdminTextField(value = prosString, onValueChange = { prosString = it }, label = loc("Pros (semicolon-separated)", "الإيجابيات (افصل بينها بفاصلة منقوطة)"), testTag = "add_game_pros")
            AdminTextField(value = consString, onValueChange = { consString = it }, label = loc("Cons (semicolon-separated)", "السلبيات (افصل بينها بفاصلة منقوطة)"), testTag = "add_game_cons")

            Spacer(modifier = Modifier.height(20.dp))

            NeonButton(
                text = loc("INSERT GAME RECORDS", "إدراج وتخزين اللعبة في قاعدة البيانات"),
                onClick = {
                    if (title.isNotEmpty() && developer.isNotEmpty()) {
                        viewModel.addGame(
                            title = title.trim(),
                            arabicTitle = arabicTitle.trim().ifEmpty { title },
                            description = description.trim(),
                            arabicDescription = arabicDescription.trim().ifEmpty { description },
                            story = story.trim(),
                            arabicStory = arabicStory.trim().ifEmpty { story },
                            developer = developer.trim(),
                            publisher = publisher.trim(),
                            year = year.toIntOrNull() ?: 2026,
                            ageRating = ageRating.trim(),
                            storyDur = storyDur.toIntOrNull() ?: 20,
                            completeDur = completeDur.toIntOrNull() ?: 50,
                            sizeGb = sizeGb.toDoubleOrNull() ?: 50.0,
                            platforms = platforms.trim(),
                            languages = languages.trim(),
                            engine = engine.trim(),
                            scoreGraphics = gScore,
                            scoreStory = sScore,
                            scoreGameplay = gpScore,
                            scoreSound = soundScore,
                            scorePerformance = perfScore,
                            scoreAi = aiScore,
                            scoreReplay = replayScore,
                            minSpecs = listOf("Intel Core i5", "NVIDIA GTX 1060", "8 GB RAM", "50 GB SSD"),
                            recSpecs = listOf("Intel Core i7", "NVIDIA RTX 3060", "16 GB RAM", "50 GB SSD"),
                            pros = prosString.split(";").map { it.trim() },
                            cons = consString.split(";").map { it.trim() },
                            price = price.toDoubleOrNull() ?: 59.99,
                            discountPercent = discountPercent.toIntOrNull() ?: 0
                        )

                        // Clear inputs
                        title = ""
                        arabicTitle = ""
                        description = ""
                        arabicDescription = ""
                        story = ""
                        arabicStory = ""
                        developer = ""
                        publisher = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "add_game_submit"
            )
        }
    }
}

@Composable
fun AddNewsForm(viewModel: GameViewModel, isArabic: Boolean) {
    fun loc(en: String, ar: String) = if (isArabic) ar else en

    var title by remember { mutableStateOf("") }
    var arabicTitle by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("News") }
    var content by remember { mutableStateOf("") }
    var arabicContent by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = loc("Write Industry Update", "نشر خبر أو تحديث جديد"),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            AdminTextField(value = title, onValueChange = { title = it }, label = loc("English Title", "عنوان الخبر بالإنجليزي"), testTag = "add_news_title_en")
            AdminTextField(value = arabicTitle, onValueChange = { arabicTitle = it }, label = loc("Arabic Title", "عنوان الخبر بالعربي"), testTag = "add_news_title_ar")
            AdminTextField(value = category, onValueChange = { category = it }, label = loc("Category (News, Discount, Update...)", "الفئة (أخبار، عروض، تحديث)"), testTag = "add_news_category")
            AdminTextField(value = content, onValueChange = { content = it }, label = loc("English Content", "محتوى الخبر بالإنجليزي"), testTag = "add_news_content_en")
            AdminTextField(value = arabicContent, onValueChange = { arabicContent = it }, label = loc("Arabic Content", "محتوى الخبر بالعربي"), testTag = "add_news_content_ar")

            Spacer(modifier = Modifier.height(20.dp))

            NeonButton(
                text = loc("PUBLISH NEWS ARTICLE", "نشر وتعميم المقال الإخباري"),
                onClick = {
                    if (title.isNotEmpty() && content.isNotEmpty()) {
                        viewModel.addNewsAdmin(
                            title = title.trim(),
                            arabicTitle = arabicTitle.trim().ifEmpty { title },
                            category = category.trim(),
                            arabicCategory = if (category.equals("Discount", ignoreCase = true)) "عروض وتخفيضات" else "أخبار",
                            content = content.trim(),
                            arabicContent = arabicContent.trim().ifEmpty { content }
                        )

                        // Clear inputs
                        title = ""
                        arabicTitle = ""
                        content = ""
                        arabicContent = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "add_news_submit"
            )
        }
    }
}

@Composable
fun AdminTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label, color = TextMuted, fontSize = 12.sp) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag(testTag),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = NeonPurple,
            unfocusedBorderColor = GlassBorder,
            focusedContainerColor = GlassBg,
            unfocusedContainerColor = GlassBg
        ),
        textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
        shape = RoundedCornerShape(10.dp)
    )
}

@Composable
fun RatingSliderAdmin(
    label: String,
    score: Double,
    onValueChange: (Double) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = label, color = TextSecondary, fontSize = 11.sp, modifier = Modifier.width(90.dp))
        Slider(
            value = score.toFloat(),
            onValueChange = { onValueChange(Math.round(it * 10.0) / 10.0) },
            valueRange = 1.0f..10.0f,
            steps = 89,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan, inactiveTrackColor = GlassBorder)
        )
        Text(text = String.format("%.1f", score), color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
    }
}
