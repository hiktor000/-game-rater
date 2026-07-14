package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.data.NewsEntity
import com.example.ui.GameViewModel
import com.example.ui.components.GlassCard
import com.example.ui.theme.*

@Composable
fun NewsScreen(viewModel: GameViewModel) {
    val context = LocalContext.current
    val locale by viewModel.locale.collectAsState()
    val newsList by viewModel.allNews.collectAsState()

    val isArabic = locale == "ar"
    fun loc(en: String, ar: String) = if (isArabic) ar else en

    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "News", "Discount", "Announcement")

    val filteredNews = newsList.filter {
        selectedCategory == "All" || it.category.equals(selectedCategory, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // --- SCREEN TITLE ---
        item {
            Column(modifier = Modifier.padding(16.dp).statusBarsPadding()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = null,
                        tint = NeonPink,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = loc("Gamer News & Promotions", "أخبار وعروض الألعاب"),
                        style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Horizontal filters
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        val isSelected = selectedCategory == cat
                        val displayCat = when(cat) {
                            "All" -> loc("All Feed", "كل التحديثات")
                            "News" -> loc("Industry News", "أخبار الصناعة")
                            "Discount" -> loc("Deals & Discounts", "تخفيضات وعروض")
                            "Announcement" -> loc("Official Announces", "إعلانات رسمية")
                            else -> cat
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) NeonPink else GlassBg)
                                .border(1.dp, if (isSelected) NeonPurple else GlassBorder, RoundedCornerShape(20.dp))
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = displayCat,
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }

        // --- EMPTY STATE ---
        if (filteredNews.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = loc("No news articles in this section.", "لا توجد مقالات إخبارية في هذا القسم حالياً."),
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // --- NEWS TIMELINE ARTICLES ---
        items(filteredNews) { article ->
            NewsCardRow(article = article, viewModel = viewModel, isArabic = isArabic)
        }
    }
}

@Composable
fun NewsCardRow(
    article: NewsEntity,
    viewModel: GameViewModel,
    isArabic: Boolean
) {
    val context = LocalContext.current
    var isExpanded by remember { mutableStateOf(false) }

    fun loc(en: String, ar: String) = if (isArabic) ar else en

    val imageId = context.resources.getIdentifier(article.imageResId, "drawable", context.packageName)

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { isExpanded = !isExpanded }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header Image
            if (imageId != 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    AsyncImage(
                        model = imageId,
                        contentDescription = article.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Glow Overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                                )
                            )
                    )

                    // Category Badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .background(
                                if (article.category.equals("Discount", ignoreCase = true)) AlertGreen else NeonPurple,
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (article.category.equals("Discount", ignoreCase = true)) {
                                Icon(imageVector = Icons.Default.Percent, contentDescription = null, tint = DarkBg, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = loc(article.category.uppercase(), article.arabicCategory),
                                color = if (article.category.equals("Discount", ignoreCase = true)) DarkBg else Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)
                            )
                        }
                    }

                    // Date Label
                    Text(
                        text = article.date,
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Article title
            Text(
                text = loc(article.title, article.arabicTitle),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Body text
            Text(
                text = loc(article.content, article.arabicContent),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextSecondary,
                    lineHeight = 20.sp
                ),
                maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Footer row with redirect button or expand toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isExpanded) loc("Show less", "عرض أقل") else loc("Tap to read full article", "اضغط لقراءة المقال بالكامل"),
                    color = NeonPink,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )

                // Quick jump link to specific game details if associated
                if (article.gameId != 0) {
                    Box(
                        modifier = Modifier
                            .background(NeonCyan.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                            .border(1.dp, NeonCyan, RoundedCornerShape(6.dp))
                            .clickable { viewModel.navigateToDetails(article.gameId) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = loc("Inspect Game", "تفاصيل اللعبة"),
                                color = NeonCyan,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }
    }
}
