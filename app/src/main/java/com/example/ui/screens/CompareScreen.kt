package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.GameEntity
import com.example.ui.GameViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.RatingGauge
import com.example.ui.theme.*

@Composable
fun CompareScreen(viewModel: GameViewModel) {
    val context = LocalContext.current
    val locale by viewModel.locale.collectAsState()
    val allGames by viewModel.allGames.collectAsState()
    val compareIds by viewModel.compareGameIds.collectAsState()

    val isArabic = locale == "ar"
    fun loc(en: String, ar: String) = if (isArabic) ar else en

    val comparedGames = allGames.filter { compareIds.contains(it.id) }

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
                    imageVector = Icons.Default.CompareArrows,
                    contentDescription = null,
                    tint = NeonPurple,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = loc("Game Comparison Matrix", "مقارنة الألعاب"),
                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                )
            }

            if (comparedGames.isNotEmpty()) {
                IconButton(
                    onClick = { viewModel.clearComparison() },
                    modifier = Modifier.background(GlassBg, RoundedCornerShape(8.dp))
                ) {
                    Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = "Clear", tint = NeonPink)
                }
            }
        }

        // --- EMPTY STATE ---
        if (comparedGames.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.widthIn(max = 400.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CompareArrows,
                        contentDescription = "Compare",
                        tint = TextMuted,
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = loc("No Games Selected for Comparison", "لم يتم اختيار ألعاب للمقارنة"),
                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = loc(
                            "Navigate to the home dashboard and click the compare icon (⇌) on any game cards (up to 3 games) to view side-by-side spec comparisons.",
                            "تصفح كتالوج الألعاب في الصفحة الرئيسية واضغط على أيقونة المقارنة (⇌) في بطاقة أي لعبة (بحد أقصى 3 ألعاب) لعرض مواصفاتها وتقييماتها جنباً إلى جنب."
                        ),
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Suggest popular games to auto-compare
                    Text(
                        text = loc("Or Select from Popular Suggestions:", "أو اختر من المقترحات الشائعة:"),
                        color = NeonCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val suggestions = allGames.take(3)
                    suggestions.forEach { game ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .background(GlassBg, RoundedCornerShape(8.dp))
                                .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                                .clickable { viewModel.toggleGameForComparison(game.id) }
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = loc(game.title, game.arabicTitle),
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(imageVector = Icons.Default.CompareArrows, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
            return
        }

        // --- COMPARISON GRID SHEET ---
        // Allow horizontal scroll on smaller screens for responsive multi-column support
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp)
            ) {
                // Header row of covers
                Row(
                    modifier = Modifier.padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Empty spacer block for the spec label column (width of label column is fixed to 120.dp)
                    Box(modifier = Modifier.width(120.dp))

                    comparedGames.forEach { game ->
                        val coverId = context.resources.getIdentifier(game.coverResId, "drawable", context.packageName)
                        Box(
                            modifier = Modifier
                                .width(140.dp)
                                .height(100.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, NeonPurple, RoundedCornerShape(8.dp))
                        ) {
                            AsyncImage(
                                model = if (coverId != 0) coverId else android.R.drawable.ic_menu_gallery,
                                contentDescription = game.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                                        )
                                    )
                            )
                            Text(
                                text = loc(game.title, game.arabicTitle),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(4.dp)
                            )
                        }
                    }
                }

                Divider(color = GlassBorder)

                // We display compared specs inside a scrollable list
                LazyColumn(
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(min = 400.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    item { CompareStatRow(loc("Overall Rating", "التقييم الشامل"), comparedGames) { RatingGauge(score = it.scoreAverage, size = 44.dp) } }
                    item { CompareTextRow(loc("Developer", "المطور"), comparedGames) { it.developer } }
                    item { CompareTextRow(loc("Publisher", "الناشر"), comparedGames) { it.publisher } }
                    item { CompareTextRow(loc("Story Length", "عمر طور القصة"), comparedGames) { "${it.durationStory}h" } }
                    item { CompareTextRow(loc("100% Completion", "إنهاء 100%"), comparedGames) { "${it.durationComplete}h" } }
                    item { CompareTextRow(loc("Size on Disk", "الحجم المطلق"), comparedGames) { "${it.sizeGb} GB" } }
                    item { CompareTextRow(loc("Engine used", "المحرك الرسومي"), comparedGames) { it.engine } }
                    item { CompareTextRow(loc("Price tag", "السعر الأساسي"), comparedGames) { "$${it.price}" } }
                    item { CompareTextRow(loc("Release Year", "سنة الإصدار"), comparedGames) { "${it.releaseYear}" } }

                    // Multidimensional ratings compare
                    item { CompareTextRow(loc("Graphics rating", "تقييم الرسومات"), comparedGames) { "${it.scoreGraphics}/10" } }
                    item { CompareTextRow(loc("Gameplay rating", "تقييم اللعب"), comparedGames) { "${it.scoreGameplay}/10" } }
                    item { CompareTextRow(loc("Narrative rating", "تقييم القصة"), comparedGames) { "${it.scoreStory}/10" } }
                    item { CompareTextRow(loc("Sound rating", "تقييم الأصوات"), comparedGames) { "${it.scoreSound}/10" } }
                    item { CompareTextRow(loc("Performance rating", "تقييم الاستقرار"), comparedGames) { "${it.scorePerformance}/10" } }
                    item { CompareTextRow(loc("AI intelligence", "تقييم الأعداء"), comparedGames) { "${it.scoreAi}/10" } }
                    item { CompareTextRow(loc("Replayability", "قيمة إعادة اللعب"), comparedGames) { "${it.scoreReplayValue}/10" } }

                    // Key Pros compared
                    item {
                        CompareStatRow(loc("Primary Pro", "أبرز الإيجابيات"), comparedGames) { game ->
                            val pros = loc(game.pros, game.arabicPros).split("|")
                            Text(
                                text = pros.getOrNull(0) ?: "-",
                                color = AlertGreen,
                                fontSize = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Key Cons compared
                    item {
                        CompareStatRow(loc("Primary Con", "أبرز السلبيات"), comparedGames) { game ->
                            val cons = loc(game.cons, game.arabicCons).split("|")
                            Text(
                                text = cons.getOrNull(0) ?: "-",
                                color = NeonPink,
                                fontSize = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompareTextRow(
    label: String,
    games: List<GameEntity>,
    textProvider: (GameEntity) -> String
) {
    CompareStatRow(label = label, games = games) { game ->
        Text(
            text = textProvider(game),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun CompareStatRow(
    label: String,
    games: List<GameEntity>,
    contentProvider: @Composable (GameEntity) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Label column
        Text(
            text = label,
            color = TextSecondary,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.width(120.dp)
        )

        // Game spec values
        games.forEach { game ->
            Box(
                modifier = Modifier.width(140.dp),
                contentAlignment = Alignment.Center
            ) {
                contentProvider(game)
            }
        }
    }
    Divider(color = GlassBorder.copy(alpha = 0.3f))
}
