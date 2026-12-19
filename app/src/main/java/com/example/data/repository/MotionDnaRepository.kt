package com.example.data.repository

import com.example.data.dna.MotionDnaEngine
import com.example.data.dna.MotionDnaResult
import com.example.data.local.CompletedActivity
import com.example.data.local.DailyActivity
import com.example.data.local.StepLog
import com.example.data.local.UserProfile
import com.example.data.model.AchievementEngine
import com.example.data.model.StreakInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Read-only repository for Motion DNA 🧬.
 * Integrates with existing Room DAOs, StepTrackingManager, and AchievementEngine.
 * Does not add secondary sensor listeners or modify step counters.
 */
class MotionDnaRepository(
    private val motionRepository: MotionRepository,
    private val stepLogDao: com.example.data.local.StepLogDao
) {

    fun observeMotionDna(
        userId: String,
        liveStepsFlow: Flow<Int>,
        timeframeDays: Int = 30
    ): Flow<MotionDnaResult> {
        val activitiesFlow = motionRepository.getAllActivities(userId)
        val todayActivityFlow = motionRepository.getActivityForToday(userId)
        val userProfileFlow = motionRepository.getUserProfile(userId)
        val completedActivitiesFlow = motionRepository.getCompletedActivities(userId)
        val stepLogsFlow = stepLogDao.getAllLogsForUser(userId)

        return combine(
            listOf(
                activitiesFlow,
                todayActivityFlow,
                userProfileFlow,
                completedActivitiesFlow,
                stepLogsFlow,
                liveStepsFlow
            )
        ) { array ->
            @Suppress("UNCHECKED_CAST")
            val allActivities = array[0] as List<DailyActivity>
            val todayAct = array[1] as? DailyActivity
            val profile = array[2] as? UserProfile
            @Suppress("UNCHECKED_CAST")
            val completedActs = array[3] as List<CompletedActivity>
            @Suppress("UNCHECKED_CAST")
            val stepLogs = array[4] as List<StepLog>
            val liveSteps = (array[5] as? Int) ?: 0

            val effectiveProfile = profile ?: UserProfile(id = userId, name = "Athlete")
            val steps = maxOf(liveSteps, todayAct?.steps ?: 0)
            val stepGoal = if (effectiveProfile.dailyStepGoal > 0) effectiveProfile.dailyStepGoal else 8000
            val streakInfo = AchievementEngine.calculateStreak(
                activities = allActivities,
                todaySteps = steps,
                stepGoal = stepGoal,
                todayDate = todayAct?.date ?: motionRepository.getTodayDateString()
            )

            MotionDnaEngine.calculateMotionDna(
                activities = allActivities,
                todayActivity = todayAct,
                liveSteps = liveSteps,
                stepLogs = stepLogs,
                completedActivities = completedActs,
                userProfile = effectiveProfile,
                streakInfo = streakInfo,
                timeframeDays = timeframeDays
            )
        }
    }
}
