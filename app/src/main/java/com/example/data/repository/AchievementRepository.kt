package com.example.data.repository

import com.example.data.local.DailyActivity
import com.example.data.local.GoalAchievement
import com.example.data.local.GoalAchievementDao
import com.example.data.local.UserProfile
import com.example.data.model.AchievementEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

/**
 * Repository interface for managing user achievements, levels, and XP milestones.
 */
interface AchievementRepository {
    fun getAllAchievements(userId: String): Flow<List<GoalAchievement>>
    suspend fun getAchievementsList(userId: String): List<GoalAchievement>
    suspend fun saveAchievements(achievements: List<GoalAchievement>)
    suspend fun updateAchievement(achievement: GoalAchievement)
    suspend fun checkAchievements(
        userId: String,
        activity: DailyActivity,
        profile: UserProfile,
        allActivities: List<DailyActivity>
    ): List<GoalAchievement>
}

/**
 * Default implementation of [AchievementRepository] backed by Room [GoalAchievementDao] and [AchievementEngine].
 */
class AchievementRepositoryImpl(
    private val goalAchievementDao: GoalAchievementDao
) : AchievementRepository {

    override fun getAllAchievements(userId: String): Flow<List<GoalAchievement>> {
        return goalAchievementDao.getAllAchievements(userId)
    }

    override suspend fun getAchievementsList(userId: String): List<GoalAchievement> = withContext(Dispatchers.IO) {
        goalAchievementDao.getAllAchievements(userId).firstOrNull() ?: emptyList()
    }

    override suspend fun saveAchievements(achievements: List<GoalAchievement>) = withContext(Dispatchers.IO) {
        goalAchievementDao.insertAchievements(achievements)
    }

    override suspend fun updateAchievement(achievement: GoalAchievement) = withContext(Dispatchers.IO) {
        goalAchievementDao.updateAchievement(achievement)
    }

    override suspend fun checkAchievements(
        userId: String,
        activity: DailyActivity,
        profile: UserProfile,
        allActivities: List<DailyActivity>
    ): List<GoalAchievement> = withContext(Dispatchers.IO) {
        val currentAchievements = goalAchievementDao.getAllAchievements(userId).firstOrNull() ?: emptyList()
        val (updatedList, newlyUnlocked) = AchievementEngine.evaluateAchievements(
            userId = userId,
            currentAchievements = currentAchievements,
            todayActivity = activity,
            liveSteps = activity.steps,
            userProfile = profile,
            allActivities = allActivities
        )

        if (newlyUnlocked.isNotEmpty()) {
            goalAchievementDao.insertAchievements(updatedList)
        }
        newlyUnlocked
    }
}
