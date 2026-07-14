package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GameRepository

    init {
        val database = GameDatabase.getDatabase(application)
        repository = GameRepository(database.gameDao())
        
        // Populate initial database records asynchronously on start
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    // --- NAVIGATION & LANGUAGE STATES ---
    private val _currentScreen = MutableStateFlow("splash") // splash, home, details, compare, news, profile, notifications, admin
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    private val _selectedGameId = MutableStateFlow<Int?>(null)
    val selectedGameId: StateFlow<Int?> = _selectedGameId.asStateFlow()

    private val _locale = MutableStateFlow("ar") // "ar" (Arabic) or "en" (English)
    val locale: StateFlow<String> = _locale.asStateFlow()

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    fun navigateToDetails(gameId: Int) {
        _selectedGameId.value = gameId
        viewModelScope.launch {
            repository.addViewHistory(gameId)
        }
        _currentScreen.value = "details"
    }

    fun setLocale(lang: String) {
        _locale.value = lang
        viewModelScope.launch {
            val currentProfile = repository.userProfile.first()
            if (currentProfile != null) {
                repository.updateUserProfile(currentProfile.copy(locale = lang))
            }
        }
    }

    // --- SEARCH AND FILTERS ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _genreFilter = MutableStateFlow("All") // All, Action, RPG, Horror, Sports, Racing, Open World, Strategy, Indie
    val genreFilter: StateFlow<String> = _genreFilter.asStateFlow()

    private val _platformFilter = MutableStateFlow("All") // All, PC, PlayStation, Xbox, Nintendo, Android, iPhone
    val platformFilter: StateFlow<String> = _platformFilter.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setGenreFilter(genre: String) {
        _genreFilter.value = genre
    }

    fun setPlatformFilter(platform: String) {
        _platformFilter.value = platform
    }

    // --- GAMES LIST FLOW ---
    val allGames: StateFlow<List<GameEntity>> = repository.allGames
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredGames: StateFlow<List<GameEntity>> = combine(
        allGames, _searchQuery, _genreFilter, _platformFilter
    ) { games, query, genre, platform ->
        games.filter { game ->
            val matchQuery = query.isEmpty() ||
                    game.title.contains(query, ignoreCase = true) ||
                    game.arabicTitle.contains(query, ignoreCase = true) ||
                    game.developer.contains(query, ignoreCase = true) ||
                    game.publisher.contains(query, ignoreCase = true)
            
            // Genre filtering (Action, RPG, etc.) is mapped in the UI or checked in tags
            // For a robust implementation, we check if categories are matched in description or tags
            val matchGenre = genre == "All" ||
                    game.description.contains(genre, ignoreCase = true) ||
                    game.arabicDescription.contains(genre, ignoreCase = true) ||
                    (genre == "Action" && (game.title.contains("Resident") || game.title.contains("GTA") || game.title.contains("God of War") || game.title.contains("Cyberpunk"))) ||
                    (genre == "RPG" && (game.title.contains("Cyberpunk") || game.title.contains("Elden"))) ||
                    (genre == "Horror" && game.title.contains("Resident")) ||
                    (genre == "Sports" && game.title.contains("FC")) ||
                    (genre == "Racing" && game.title.contains("Forza")) ||
                    (genre == "Open World" && (game.title.contains("GTA") || game.title.contains("Cyberpunk") || game.title.contains("Elden") || game.title.contains("Red Dead")))

            val matchPlatform = platform == "All" || game.platforms.contains(platform, ignoreCase = true)

            matchQuery && matchGenre && matchPlatform
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- GAME DETAIL SUB-FLOW ---
    val selectedGame: StateFlow<GameEntity?> = _selectedGameId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.getGameById(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedGameReviews: StateFlow<List<ReviewEntity>> = _selectedGameId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getReviewsForGame(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isSelectedGameFavorite: StateFlow<Boolean> = _selectedGameId
        .flatMapLatest { id ->
            if (id == null) flowOf(false) else repository.isFavorite(id).map { it > 0 }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // --- DATA FLOWS ---
    val allNews: StateFlow<List<NewsEntity>> = repository.allNews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotifications: StateFlow<List<NotificationEntity>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allAchievements: StateFlow<List<AchievementEntity>> = repository.allAchievements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteIds: StateFlow<List<FavoriteEntity>> = repository.favoriteIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val viewHistory: StateFlow<List<ViewHistoryEntity>> = repository.viewHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- COMPARISON LIST ---
    private val _compareGameIds = MutableStateFlow<List<Int>>(emptyList())
    val compareGameIds: StateFlow<List<Int>> = _compareGameIds.asStateFlow()

    fun toggleGameForComparison(gameId: Int) {
        val current = _compareGameIds.value.toMutableList()
        if (current.contains(gameId)) {
            current.remove(gameId)
        } else {
            if (current.size < 3) { // Limit comparison to max 3 games
                current.add(gameId)
            }
        }
        _compareGameIds.value = current
    }

    fun clearComparison() {
        _compareGameIds.value = emptyList()
    }

    // --- REVIEWS CRUD ---
    fun submitReview(gameId: Int, score: Double, text: String, pros: String, cons: String) {
        viewModelScope.launch {
            val profile = userProfile.value ?: return@launch
            val newReview = ReviewEntity(
                gameId = gameId,
                username = profile.username,
                profilePic = profile.profilePic,
                scoreAverage = score,
                reviewText = text,
                pros = pros,
                cons = cons
            )
            repository.insertReview(newReview)
            
            // Add notification
            repository.insertNotification(
                NotificationEntity(
                    title = "New Review Added",
                    arabicTitle = "تمت إضافة مراجعة جديدة",
                    description = "You successfully reviewed a game with score $score/10.",
                    arabicDescription = "لقد قمت بمراجعة لعبة بنجاح وبتقييم $score/10.",
                    type = "reply"
                )
            )

            // Trigger XP increase for user (adding a review awards 300 XP)
            awardXp(300)
            
            // Update profile review counter
            repository.updateUserProfile(profile.copy(reviewsCount = profile.reviewsCount + 1))
            
            // Verify and unlock achievements
            checkReviewAchievements()
        }
    }

    fun toggleLikeReview(review: ReviewEntity) {
        viewModelScope.launch {
            val updated = review.copy(
                likesCount = if (review.isLikedByUser) review.likesCount - 1 else review.likesCount + 1,
                isLikedByUser = !review.isLikedByUser
            )
            repository.updateReview(updated)

            if (updated.isLikedByUser) {
                // Award 50 XP
                awardXp(50)
                
                // Add notification
                repository.insertNotification(
                    NotificationEntity(
                        title = "Review Liked",
                        arabicTitle = "تم الإعجاب بالمراجعة",
                        description = "You liked a review of ${review.username}.",
                        arabicDescription = "لقد أعجبت بمراجعة العضو ${review.username}.",
                        type = "like"
                    )
                )
            }
        }
    }

    fun addReplyToReview(review: ReviewEntity, replyText: String) {
        viewModelScope.launch {
            val profile = userProfile.value ?: return@launch
            val newReply = "${profile.username}: $replyText"
            val existingReplies = review.repliesJson
            val updatedReplies = if (existingReplies.isEmpty()) newReply else "$existingReplies;$newReply"
            
            repository.updateReview(review.copy(repliesJson = updatedReplies))
            awardXp(100)

            // Notify reply
            repository.insertNotification(
                NotificationEntity(
                    title = "New Reply Written",
                    arabicTitle = "تم كتابة رد جديد",
                    description = "You posted a reply on ${review.username}'s review.",
                    arabicDescription = "لقد أضفت رداً على مراجعة ${review.username}.",
                    type = "reply"
                )
            )
        }
    }

    fun reportReview(review: ReviewEntity) {
        viewModelScope.launch {
            repository.insertNotification(
                NotificationEntity(
                    title = "Review Reported",
                    arabicTitle = "تم الإبلاغ عن مراجعة",
                    description = "Thank you. Review by ${review.username} has been reported to the moderators.",
                    arabicDescription = "شكراً لك. تم الإبلاغ عن مراجعة ${review.username} إلى الإدارة للمراجعة.",
                    type = "reply"
                )
            )
        }
    }

    fun deleteReview(review: ReviewEntity) {
        viewModelScope.launch {
            repository.deleteReview(review)
            val profile = userProfile.value
            if (profile != null) {
                repository.updateUserProfile(profile.copy(reviewsCount = maxOf(0, profile.reviewsCount - 1)))
            }
        }
    }

    // --- FAVORITES TOGGLE ---
    fun toggleFavorite(gameId: Int) {
        viewModelScope.launch {
            repository.toggleFavorite(gameId)
        }
    }

    // --- GAME VIEW HISTORY CLEAR ---
    fun markGameAsCompleted(gameId: Int) {
        viewModelScope.launch {
            val games = allGames.first()
            val game = games.find { it.id == gameId }
            if (game != null) {
                repository.updateGame(game.copy(isCompleted = !game.isCompleted))
                val profile = userProfile.first()
                if (profile != null) {
                    val change = if (!game.isCompleted) 1 else -1
                    repository.updateUserProfile(profile.copy(completedCount = maxOf(0, profile.completedCount + change)))
                    
                    // Award XP on complete
                    if (!game.isCompleted) {
                        awardXp(1000)
                    }
                }
            }
        }
    }

    // --- USER SETTINGS & AVATAR SELECTION ---
    fun updateUserProfile(username: String, bio: String, arabicBio: String, avatar: String) {
        viewModelScope.launch {
            val current = userProfile.first() ?: return@launch
            repository.updateUserProfile(
                current.copy(
                    username = username,
                    bio = bio,
                    arabicBio = arabicBio,
                    profilePic = avatar
                )
            )
        }
    }

    // --- NOTIFICATIONS MARK READ ---
    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
        }
    }

    // --- ADMIN MODULE ACTIONS ---
    fun addGame(
        title: String, arabicTitle: String,
        description: String, arabicDescription: String,
        story: String, arabicStory: String,
        developer: String, publisher: String,
        year: Int, ageRating: String,
        storyDur: Int, completeDur: Int, sizeGb: Double,
        platforms: String, languages: String, engine: String,
        scoreGraphics: Double, scoreStory: Double, scoreGameplay: Double,
        scoreSound: Double, scorePerformance: Double, scoreAi: Double, scoreReplay: Double,
        minSpecs: List<String>, recSpecs: List<String>,
        pros: List<String>, cons: List<String>,
        price: Double, discountPercent: Int, isUpcoming: Boolean = false
    ) {
        viewModelScope.launch {
            val avg = (scoreGraphics + scoreStory + scoreGameplay + scoreSound + scorePerformance + scoreAi + scoreReplay) / 7.0
            val newGame = GameEntity(
                title = title,
                arabicTitle = arabicTitle,
                coverResId = "img_app_logo_1783958465198", // Default placeholder from generated assets
                bannerResId = "img_hero_banner_1783958480133",
                description = description,
                arabicDescription = arabicDescription,
                story = story,
                arabicStory = arabicStory,
                gameplay = "Exciting game mechanics.",
                arabicGameplay = "أسلوب لعب مميز وممتع.",
                developer = developer,
                publisher = publisher,
                releaseYear = year,
                ratingAge = ageRating,
                durationStory = storyDur,
                durationComplete = completeDur,
                sizeGb = sizeGb,
                platforms = platforms,
                languages = languages,
                engine = engine,
                awards = "Highly Anticipated",
                arabicAwards = "الأكثر حماساً",
                scoreGraphics = scoreGraphics,
                scoreStory = scoreStory,
                scoreGameplay = scoreGameplay,
                scoreSound = scoreSound,
                scorePerformance = scorePerformance,
                scoreAi = scoreAi,
                scoreReplayValue = scoreReplay,
                scoreAverage = Math.round(avg * 10.0) / 10.0,
                minCpu = minSpecs.getOrElse(0) { "Intel Core i5" },
                minGpu = minSpecs.getOrElse(1) { "NVIDIA GTX 1060" },
                minRam = minSpecs.getOrElse(2) { "8 GB RAM" },
                minStorage = minSpecs.getOrElse(3) { "50 GB" },
                recCpu = recSpecs.getOrElse(0) { "Intel Core i7" },
                recGpu = recSpecs.getOrElse(1) { "NVIDIA RTX 3060" },
                recRam = recSpecs.getOrElse(2) { "16 GB RAM" },
                recStorage = recSpecs.getOrElse(3) { "50 GB SSD" },
                pros = pros.joinToString("|"),
                arabicPros = pros.joinToString("|") { "إيجابية: $it" },
                cons = cons.joinToString("|"),
                arabicCons = cons.joinToString("|") { "سلبية: $it" },
                isUpcoming = isUpcoming,
                price = price,
                discountPercent = discountPercent
            )

            val insertedId = repository.insertGame(newGame)

            // Notify
            repository.insertNotification(
                NotificationEntity(
                    title = "New Game Added to DB: $title",
                    arabicTitle = "تمت إضافة لعبة جديدة للمنصة: $title",
                    description = "Admin added $title to the database catalog.",
                    arabicDescription = "أضاف المسؤول اللعبة $title إلى كتالوج المنصة.",
                    type = "new_game"
                )
            )
        }
    }

    fun updateGameAdmin(game: GameEntity) {
        viewModelScope.launch {
            repository.updateGame(game)
        }
    }

    fun deleteGameAdmin(game: GameEntity) {
        viewModelScope.launch {
            repository.deleteGame(game)
        }
    }

    fun addNewsAdmin(title: String, arabicTitle: String, category: String, arabicCategory: String, content: String, arabicContent: String) {
        viewModelScope.launch {
            val newArticle = NewsEntity(
                title = title,
                arabicTitle = arabicTitle,
                category = category,
                arabicCategory = arabicCategory,
                content = content,
                arabicContent = arabicContent,
                date = "2026-07-13",
                imageResId = "img_app_logo_1783958465198"
            )
            repository.insertNews(newArticle)
        }
    }

    // --- GAME PROGRESS & ACHIEVEMENTS LOGIC ---
    private suspend fun awardXp(amount: Int) {
        val currentProfile = repository.userProfile.first() ?: return
        var newXp = currentProfile.xp + amount
        var currentLevel = currentProfile.level
        var nextLevelThreshold = currentProfile.nextLevelXp

        while (newXp >= nextLevelThreshold) {
            newXp -= nextLevelThreshold
            currentLevel += 1
            nextLevelThreshold = (nextLevelThreshold * 1.5).toInt()
            
            // Add level up notification
            repository.insertNotification(
                NotificationEntity(
                    title = "Level Up! Level $currentLevel",
                    arabicTitle = "ارتفع مستواك! المستوى $currentLevel",
                    description = "Congratulations, you leveled up to level $currentLevel! Keep criticising games to earn more XP.",
                    arabicDescription = "تهانينا، لقد ارتفع مستواك للمستوى $currentLevel! استمر في كتابة المراجعات لكسب XP.",
                    type = "new_game"
                )
            )
        }

        repository.updateUserProfile(
            currentProfile.copy(
                level = currentLevel,
                xp = newXp,
                nextLevelXp = nextLevelThreshold
            )
        )
    }

    private suspend fun checkReviewAchievements() {
        val profile = repository.userProfile.first() ?: return
        val achievements = repository.allAchievements.first()
        
        // 1st review achievement
        if (profile.reviewsCount >= 1) {
            val ach = achievements.find { it.title == "First Blood" }
            if (ach != null && !ach.isUnlocked) {
                unlockAchievement(ach, "First Blood")
            }
        }
        // 10 review achievement
        if (profile.reviewsCount >= 10) {
            val ach = achievements.find { it.title == "Critic Initiate" }
            if (ach != null && !ach.isUnlocked) {
                unlockAchievement(ach, "Critic Initiate")
            }
        }
    }

    private suspend fun unlockAchievement(achievement: AchievementEntity, englishTitle: String) {
        repository.updateAchievement(
            achievement.copy(
                isUnlocked = true,
                unlockedAt = System.currentTimeMillis()
            )
        )
        // Award XP
        awardXp(achievement.xpReward)
        
        // Send notification
        repository.insertNotification(
            NotificationEntity(
                title = "Achievement Unlocked: $englishTitle",
                arabicTitle = "تم فتح إنجاز: ${achievement.arabicTitle}",
                description = "You unlocked '${achievement.title}' and received ${achievement.xpReward} XP!",
                arabicDescription = "لقد فتحت إنجاز '${achievement.arabicTitle}' وحصلت على ${achievement.xpReward} من نقاط الخبرة!",
                type = "new_game"
            )
        )
    }
}
