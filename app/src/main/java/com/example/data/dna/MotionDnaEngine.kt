package com.example.data.dna

import com.example.data.local.CompletedActivity
import com.example.data.local.DailyActivity
import com.example.data.local.StepLog
import com.example.data.local.UserProfile
import com.example.data.model.StreakInfo

/**
 * Bridge object ensuring backwards compatibility for MotionDnaEngine callers.
 * Delegates directly to the canonical FitnessTwinEngine.
 */
object MotionDnaEngine {

    fun getTodayDateString(): String = FitnessTwinEngine.getTodayDateString()

    fun getEffectiveDailyActivities(
        allActivities: List<DailyActivity>,
        todayActivity: DailyActivity?,
        liveSteps: Int,
        userProfile: UserProfile
    ): List<DailyActivity> = FitnessTwinEngine.getEffectiveDailyActivities(
        allActivities, todayActivity, liveSteps, userProfile
    )

    fun calculateMotionDna(
        activities: List<DailyActivity>,
        todayActivity: DailyActivity?,
        liveSteps: Int,
        stepLogs: List<StepLog>,
        completedActivities: List<CompletedActivity>,
        userProfile: UserProfile,
        streakInfo: StreakInfo,
        timeframeDays: Int = 30
    ): MotionDnaResult = FitnessTwinEngine.calculateFitnessTwin(
        activities = activities,
        todayActivity = todayActivity,
        liveSteps = liveSteps,
        stepLogs = stepLogs,
        completedActivities = completedActivities,
        userProfile = userProfile,
        streakInfo = streakInfo,
        timeframeDays = timeframeDays
    )

    fun calculateWalkingConsistency(activities: List<DailyActivity>, stepGoal: Int): Int =
        FitnessTwinEngine.calculateWalkingConsistency(activities, stepGoal)

    fun calculateMovementConsistency(activities: List<DailyActivity>): Int =
        FitnessTwinEngine.calculateMovementConsistency(activities)

    fun calculateActivityLevel(activities: List<DailyActivity>): ActivityLevel =
        FitnessTwinEngine.calculateActivityLevel(activities)

    fun calculateWalkingPattern(activities: List<DailyActivity>): WalkingPattern =
        FitnessTwinEngine.calculateWalkingPattern(activities)

    fun calculateActiveHours(
        stepLogs: List<StepLog>,
        completedActivities: List<CompletedActivity>
    ) = FitnessTwinEngine.calculateActiveHours(stepLogs, completedActivities)

    fun calculateWeeklyTrend(allActivities: List<DailyActivity>) =
        FitnessTwinEngine.calculateWeeklyTrend(allActivities)

    fun calculateScoreBreakdown(
        walkingConsistency: Int,
        movementConsistency: Int,
        window: List<DailyActivity>,
        targetStepGoal: Int,
        weeklyTrend: WeeklyTrendType,
        streakDays: Int
    ) = FitnessTwinEngine.calculateScoreBreakdown(
        walkingConsistency, movementConsistency, window, targetStepGoal, weeklyTrend, streakDays
    )

    fun generatePersonalInsight(
        hasEnoughData: Boolean,
        walkingConsistency: Int,
        walkingPattern: WalkingPattern,
        weeklyTrend: WeeklyTrendType,
        weeklyChangePercent: Int,
        streakDays: Int,
        activeHoursText: String,
        activityLevel: ActivityLevel,
        dataDaysCount: Int
    ): String = FitnessTwinEngine.generatePersonalInsight(
        hasEnoughData, walkingConsistency, walkingPattern, weeklyTrend, weeklyChangePercent, streakDays, activeHoursText, activityLevel, dataDaysCount
    )

    fun generateTimeline(
        activities: List<DailyActivity>,
        stepGoal: Int,
        timeframeDays: Int
    ): List<MotionDnaTimelineItem> = FitnessTwinEngine.generateTimeline(activities, stepGoal, timeframeDays)
}
