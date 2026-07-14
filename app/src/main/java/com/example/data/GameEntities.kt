package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val arabicTitle: String,
    val coverResId: String, // String identifier or drawable name
    val bannerResId: String,
    val description: String,
    val arabicDescription: String,
    val story: String,
    val arabicStory: String,
    val gameplay: String,
    val arabicGameplay: String,
    val developer: String,
    val publisher: String,
    val releaseYear: Int,
    val ratingAge: String, // PEGI 18, Teen, etc.
    val durationStory: Int, // in hours
    val durationComplete: Int, // in hours for 100% completion
    val sizeGb: Double,
    val platforms: String, // e.g. "PC,PlayStation,Xbox"
    val languages: String, // e.g. "Arabic,English"
    val engine: String, // e.g. "Unreal Engine 5"
    val awards: String, // comma-separated e.g. "Game of the Year,Best Direction"
    val arabicAwards: String,
    
    // Ratings
    val scoreGraphics: Double, // out of 10
    val scoreStory: Double,
    val scoreGameplay: Double,
    val scoreSound: Double,
    val scorePerformance: Double,
    val scoreAi: Double,
    val scoreReplayValue: Double,
    val scoreAverage: Double, // out of 10
    
    // Specifications
    val minCpu: String,
    val minGpu: String,
    val minRam: String,
    val minStorage: String,
    val recCpu: String,
    val recGpu: String,
    val recRam: String,
    val recStorage: String,
    
    // Pros and Cons (stored as pipe-separated string e.g. "Pro 1|Pro 2")
    val pros: String,
    val arabicPros: String,
    val cons: String,
    val arabicCons: String,
    
    // Filters & views
    val isUpcoming: Boolean = false,
    val isSuggested: Boolean = false,
    val viewsCount: Int = 0,
    val trailerUrl: String = "",
    val price: Double = 59.99, // in dollars
    val discountPercent: Int = 0, // e.g., 20%
    val isCompleted: Boolean = false
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val gameId: Int,
    val username: String,
    val profilePic: String, // drawable ID or name
    val scoreAverage: Double, // overall rating given out of 10
    val reviewText: String,
    val pros: String, // pipe-separated
    val cons: String, // pipe-separated
    val likesCount: Int = 0,
    val isLikedByUser: Boolean = false,
    val repliesJson: String = "", // semi-colon separated replies "User: Text;User2: Text"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "news")
data class NewsEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val arabicTitle: String,
    val category: String, // e.g. "News", "Update", "Discount"
    val arabicCategory: String,
    val content: String,
    val arabicContent: String,
    val date: String,
    val discountPercent: Int = 0,
    val gameId: Int = 0, // associated game if any
    val imageResId: String = "" // custom image
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val arabicTitle: String,
    val description: String,
    val arabicDescription: String,
    val type: String, // "new_game", "discount", "reply", "like"
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1, // Single profile row
    val username: String = "GamerOne",
    val bio: String = "Hardcore Gamer & RPG Enthusiast",
    val arabicBio: String = "لاعب محترف وعاشق لألعاب الأدوار (RPG)",
    val profilePic: String = "avatar_1",
    val level: Int = 5,
    val xp: Int = 2300,
    val nextLevelXp: Int = 5000,
    val completedCount: Int = 12,
    val reviewsCount: Int = 4,
    val locale: String = "en" // "ar" or "en"
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val arabicTitle: String,
    val description: String,
    val arabicDescription: String,
    val xpReward: Int,
    val isUnlocked: Boolean = false,
    val iconName: String, // drawable identifier
    val unlockedAt: Long = 0L
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val gameId: Int
)

@Entity(tableName = "view_history")
data class ViewHistoryEntity(
    @PrimaryKey val gameId: Int,
    val timestamp: Long = System.currentTimeMillis()
)
