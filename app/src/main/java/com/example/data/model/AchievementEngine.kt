package com.example.data.model

import com.example.data.local.DailyActivity
import com.example.data.local.GoalAchievement
import com.example.data.local.UserProfile
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class LevelTier(
    val levelNumber: Int,
    val title: String,
    val minXp: Int
)

data class LevelInfo(
    val levelNumber: Int,
    val title: String,
    val currentXp: Int,
    val minXpForLevel: Int,
    val nextLevelTargetXp: Int,
    val xpInCurrentLevel: Int,
    val xpNeededForNextLevel: Int,
    val progressPercentage: Float, // 0.0f to 1.0f
    val nextLevelTitle: String,
    val isMaxLevel: Boolean = false
)

data class StreakInfo(
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val isStreakActiveToday: Boolean
)

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String,
    val category: String,
    val requiredValue: Int,
    val points: Int
)

object AchievementEngine {
    val LEVEL_TIERS get() = AchievementManager.LEVEL_TIERS
    val DEFINITIONS get() = AchievementManager.DEFINITIONS

    fun getInitialAchievements(userId: String) = AchievementManager.getInitialAchievements(userId)
    fun calculateTotalXp(achievements: List<GoalAchievement>) = AchievementManager.calculateTotalXp(achievements)
    fun calculateLevelInfo(totalXp: Int) = AchievementManager.calculateLevelInfo(totalXp)
    fun calculateStreak(
        activities: List<DailyActivity>,
        todaySteps: Int,
        stepGoal: Int,
        todayDate: String = AchievementManager.getTodayDateString()
    ) = AchievementManager.calculateStreak(activities, todaySteps, stepGoal, todayDate)

    fun evaluateAchievements(
        userId: String,
        currentAchievements: List<GoalAchievement>,
        todayActivity: DailyActivity?,
        liveSteps: Int,
        userProfile: UserProfile,
        allActivities: List<DailyActivity>
    ) = AchievementManager.evaluateAchievements(
        userId,
        currentAchievements,
        todayActivity,
        liveSteps,
        userProfile,
        allActivities
    )
}

