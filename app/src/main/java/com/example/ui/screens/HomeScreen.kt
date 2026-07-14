package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.GameEntity
import com.example.ui.GameViewModel
import com.example.ui.components.DeveloperSignature
import com.example.ui.components.GlassCard
import com.example.ui.components.RatingGauge
import com.example.ui.theme.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(viewModel: GameViewModel) {
    val context = LocalContext.current
    val locale by viewModel.locale.collectAsState()
    val allGames by viewModel.allGames.collectAsState()
    val filteredGames by viewModel.filteredGames.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val activeGenre by viewModel.genreFilter.collectAsState()
    val activePlatform by viewModel.platformFilter.collectAsState()
    val compareIds by viewModel.compareGameIds.collectAsState()
    val favs by viewModel.favoriteIds.collectAsState()

    val isArabic = locale == "ar"

    // Text Localizer Helper
    fun loc(en: String, ar: String) = if (isArabic) ar else en

    val genres = listOf("All", "Action", "RPG", "Horror", "Sports", "Racing", "Open World")
    val platforms = listOf("All", "PC", "PlayStation", "Xbox", "Nintendo", "Android", "iPhone")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 90.dp) // Space for bottom navigation
    ) {
        // --- HERO BANNER SLIDER ---
        val featuredGames = allGames.filter { it.isSuggested }
        if (featuredGames.isNotEmpty()) {
            item {
                val pagerState = rememberPagerState(pageCount = { featuredGames.size })
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        val game = featuredGames[page]
                        val resId = context.resources.getIdentifier(game.bannerResId, "drawable", context.packageName)
                        
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable { viewModel.navigateToDetails(game.id) }
                        ) {
                            // Backdrop image loaded via Coil
                            AsyncImage(
                                model = if (resId != 0) resId else android.R.drawable.ic_menu_gallery,
                                contentDescription = game.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            
                            // Dark ambient neon gradient overlay
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                DarkBg.copy(alpha = 0.5f),
                                                DarkBg
                                            )
                                        )
                                    )
                            )

                            // Title and Details on Banner
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(NeonPink, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = loc("FEATURED", "مميز"),
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = loc(game.title, game.arabicTitle),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = loc(game.description, game.arabicDescription),
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Dot indicators
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(featuredGames.size) { index ->
                            val active = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .size(if (active) 16.dp else 8.dp, 8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (active) NeonPurple else Color.White.copy(alpha = 0.5f))
                            )
                        }
                    }
                }
            }
        }

        // --- SMART SEARCH & FILTER BLOCK ---
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                // Neon Search Field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_field"),
                    placeholder = {
                        Text(
                            text = loc("Search for games, publishers...", "ابحث عن الألعاب، الشركات..."),
                            color = TextMuted
                        )
                    },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = NeonPurple)
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = GlassBg,
                        unfocusedContainerColor = GlassBg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Genres List (Horizontal chips)
                Text(
                    text = loc("Genres", "التصنيفات"),
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(genres) { genre ->
                        val isSelected = activeGenre == genre
                        val displayGenre = when(genre) {
                            "All" -> loc("All", "الكل")
                            "Action" -> loc("Action", "أكشن")
                            "RPG" -> loc("RPG", "تقمص أدوار")
                            "Horror" -> loc("Horror", "رعب")
                            "Sports" -> loc("Sports", "رياضة")
                            "Racing" -> loc("Racing", "سباقات")
                            "Open World" -> loc("Open World", "عالم مفتوح")
                            else -> genre
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) NeonPurple else GlassBg)
                                .border(1.dp, if (isSelected) NeonPink else GlassBorder, RoundedCornerShape(20.dp))
                                .clickable { viewModel.setGenreFilter(genre) }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = displayGenre,
                                color = if (isSelected) Color.White else TextSecondary,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Platforms List (Horizontal chips)
                Text(
                    text = loc("Platforms", "المنصات"),
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(platforms) { plat ->
                        val isSelected = activePlatform == plat
                        val displayPlat = when(plat) {
                            "All" -> loc("All", "الكل")
                            else -> plat
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) NeonCyan else GlassBg)
                                .border(1.dp, if (isSelected) NeonBlue else GlassBorder, RoundedCornerShape(20.dp))
                                .clickable { viewModel.setPlatformFilter(plat) }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = displayPlat,
                                color = if (isSelected) DarkBg else TextSecondary,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }

        // --- FILTERED ACTIVE RESULTS VS CATEGORIZED ---
        if (searchQuery.isNotEmpty() || activeGenre != "All" || activePlatform != "All") {
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = loc("Search Results (${filteredGames.size})", "نتائج البحث (${filteredGames.size})"),
                        style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    if (filteredGames.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = loc("No games match your criteria.", "لا توجد ألعاب تطابق خياراتك."),
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            items(filteredGames) { game ->
                GameListCardRow(game = game, viewModel = viewModel, compareIds = compareIds, favs = favs, isArabic = isArabic)
            }
        } else {
            // CATEGORY 1: TOP POPULAR GAMES (الأكثر شعبية)
            item {
                val list = allGames.filter { !it.isUpcoming }.sortedByDescending { it.viewsCount }
                GameHorizontalCategory(
                    title = loc("Most Popular", "الألعاب الأكثر شعبية"),
                    games = list,
                    viewModel = viewModel,
                    compareIds = compareIds,
                    favs = favs,
                    isArabic = isArabic
                )
            }

            // CATEGORY 2: HIGHEST RATED (الأعلى تقييماً)
            item {
                val list = allGames.sortedByDescending { it.scoreAverage }
                GameHorizontalCategory(
                    title = loc("Top Rated", "الألعاب الأعلى تقييماً"),
                    games = list,
                    viewModel = viewModel,
                    compareIds = compareIds,
                    favs = favs,
                    isArabic = isArabic
                )
            }

            // CATEGORY 3: UPCOMING (الألعاب القادمة)
            item {
                val list = allGames.filter { it.isUpcoming }
                GameHorizontalCategory(
                    title = loc("Upcoming Games", "الألعاب القادمة"),
                    games = list,
                    viewModel = viewModel,
                    compareIds = compareIds,
                    favs = favs,
                    isArabic = isArabic
                )
            }

            // CATEGORY 4: COMPLETED LIST (قائمتي المكتملة)
            item {
                val list = allGames.filter { it.isCompleted }
                if (list.isNotEmpty()) {
                    GameHorizontalCategory(
                        title = loc("My Completed Games", "الألعاب التي أكملتها"),
                        games = list,
                        viewModel = viewModel,
                        compareIds = compareIds,
                        favs = favs,
                        isArabic = isArabic
                    )
                }
            }
        }

        // --- DEVELOPER SIGNATURE (Ahmed Grairi) ---
        item {
            Spacer(modifier = Modifier.height(40.dp))
            DeveloperSignature()
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun GameHorizontalCategory(
    title: String,
    games: List<GameEntity>,
    viewModel: GameViewModel,
    compareIds: List<Int>,
    favs: List<com.example.data.FavoriteEntity>,
    isArabic: Boolean
) {
    if (games.isEmpty()) return

    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            ),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(games) { game ->
                GameGridCard(game = game, viewModel = viewModel, compareIds = compareIds, favs = favs, isArabic = isArabic)
            }
        }
    }
}

@Composable
fun GameGridCard(
    game: GameEntity,
    viewModel: GameViewModel,
    compareIds: List<Int>,
    favs: List<com.example.data.FavoriteEntity>,
    isArabic: Boolean
) {
    val context = LocalContext.current
    val coverId = context.resources.getIdentifier(game.coverResId, "drawable", context.packageName)
    val isCompared = compareIds.contains(game.id)
    val isFav = favs.any { it.gameId == game.id }

    GlassCard(
        modifier = Modifier
            .width(170.dp)
            .clickable { viewModel.navigateToDetails(game.id) }
            .testTag("game_card_${game.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .clip(RoundedCornerShape(8.dp))
        ) {
            AsyncImage(
                model = if (coverId != 0) coverId else android.R.drawable.ic_menu_gallery,
                contentDescription = game.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Neon Overlay Indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Favorite Icon
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(GlassBg, CircleShape)
                        .clickable { viewModel.toggleFavorite(game.id) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFav) NeonPink else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Comparison Icon
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(if (isCompared) NeonPurple else GlassBg, CircleShape)
                        .clickable { viewModel.toggleGameForComparison(game.id) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CompareArrows,
                        contentDescription = "Compare",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Price/Rating tag at the bottom
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .background(NeonPurple.copy(alpha = 0.9f), RoundedCornerShape(topStart = 8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (game.isUpcoming) {
                        if (isArabic) "قريباً" else "SOON"
                    } else if (game.discountPercent > 0) {
                        "-${game.discountPercent}%"
                    } else {
                        "$${game.price}"
                    },
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (isArabic) game.arabicTitle else game.title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = game.developer,
            color = TextSecondary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            RatingGauge(score = game.scoreAverage, size = 36.dp)
            
            if (game.isCompleted) {
                Box(
                    modifier = Modifier
                        .background(AlertGreen.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                        .border(1.dp, AlertGreen, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isArabic) "مكتملة" else "DONE",
                        color = AlertGreen,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 8.sp)
                    )
                }
            }
        }
    }
}

@Composable
fun GameListCardRow(
    game: GameEntity,
    viewModel: GameViewModel,
    compareIds: List<Int>,
    favs: List<com.example.data.FavoriteEntity>,
    isArabic: Boolean
) {
    val context = LocalContext.current
    val coverId = context.resources.getIdentifier(game.coverResId, "drawable", context.packageName)
    val isCompared = compareIds.contains(game.id)
    val isFav = favs.any { it.gameId == game.id }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { viewModel.navigateToDetails(game.id) }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = if (coverId != 0) coverId else android.R.drawable.ic_menu_gallery,
                contentDescription = game.title,
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabic) game.arabicTitle else game.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = game.developer,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = game.platforms.split(",").joinToString(" / "),
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                RatingGauge(score = game.scoreAverage, size = 44.dp)
                
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFav) NeonPink else Color.White,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { viewModel.toggleFavorite(game.id) }
                    )
                    Icon(
                        imageVector = Icons.Default.CompareArrows,
                        contentDescription = "Compare",
                        tint = if (isCompared) NeonPurple else Color.White,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { viewModel.toggleGameForComparison(game.id) }
                    )
                }
            }
        }
    }
}
