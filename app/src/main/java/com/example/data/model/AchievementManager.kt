package com.example.data.model

import com.example.data.local.DailyActivity
import com.example.data.local.GoalAchievement
import com.example.data.local.UserProfile
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Sealed class representing alerts dispatched when gamification thresholds are met.
 */
sealed class GamificationAlert {
    data class AchievementUnlocked(
        val achievement: GoalAchievement,
        val timestamp: Long = System.currentTimeMillis()
    ) : GamificationAlert()

    data class LevelUp(
        val levelInfo: LevelInfo,
        val previousLevelNumber: Int,
        val timestamp: Long = System.currentTimeMillis()
    ) : GamificationAlert()
}

/**
 * AchievementManager handles threshold evaluations, XP computations,
 * level ranking transitions, streak tracking, and alert dispatching.
 */
object AchievementManager {

    val LEVEL_TIERS = listOf(
        LevelTier(1, "Novice Mover", 0),
        LevelTier(2, "Step Starter", 100),
        LevelTier(3, "Active Walker", 250),
        LevelTier(4, "Trail Explorer", 500),
        LevelTier(5, "Fitness Warrior", 1000),
        LevelTier(6, "Pace Athlete", 2000),
        LevelTier(7, "Motion Master", 4000),
        LevelTier(8, "Elite Champion", 7500),
        LevelTier(9, "Fitness Legend", 12000),
        LevelTier(10, "Ultimate Master", 20000)
    )

    val DEFINITIONS = listOf(
        AchievementDefinition(
            id = "first_step",
            title = "First Step",
            description = "Took your first verified step with MotionIQ",
            iconName = "directions_walk",
            category = "Steps",
            requiredValue = 1,
            points = 10
        ),
        AchievementDefinition(
            id = "step_100",
            title = "Century Walker",
            description = "Reached 100 steps in a single day",
            iconName = "directions_walk",
            category = "Steps",
            requiredValue = 100,
            points = 20
        ),
        AchievementDefinition(
            id = "step_1k",
            title = "1,000 Steps",
            description = "Logged 1,000 steps of daily movement",
            iconName = "whatshot",
            category = "Steps",
            requiredValue = 1000,
            points = 30
        ),
        AchievementDefinition(
            id = "step_5k",
            title = "5,000 Steps Milestone",
            description = "Achieved 5,000 steps in a day",
            iconName = "military_tech",
            category = "Steps",
            requiredValue = 5000,
            points = 50
        ),
        AchievementDefinition(
            id = "step_10k",
            title = "10,000 Steps Club",
            description = "Hit the golden 10k daily step benchmark",
            iconName = "emoji_events",
            category = "Steps",
            requiredValue = 10000,
            points = 100
        ),
        AchievementDefinition(
            id = "step_15k",
            title = "Ultra Walker 15k",
            description = "Conquered 15,000 steps in one day",
            iconName = "stars",
            category = "Steps",
            requiredValue = 15000,
            points = 150
        ),
        AchievementDefinition(
            id = "step_20k",
            title = "Marathon Mover 20k",
            description = "Reached an outstanding 20,000 steps",
            iconName = "bolt",
            category = "Steps",
            requiredValue = 20000,
            points = 250
        ),
        AchievementDefinition(
            id = "water_starter",
            title = "Hydration Starter",
            description = "Met your daily target water intake",
            iconName = "water_drop",
            category = "Hydration",
            requiredValue = 1,
            points = 30
        ),
        AchievementDefinition(
            id = "water_master",
            title = "Hydro Master",
            description = "Logged 3,000ml+ of hydration in a single day",
            iconName = "water_drop",
            category = "Hydration",
            requiredValue = 3000,
            points = 60
        ),
        AchievementDefinition(
            id = "goal_crusher",
            title = "Goal Crusher",
            description = "Completed your customized daily step goal",
            iconName = "workspace_premium",
            category = "Goals",
            requiredValue = 1,
            points = 50
        ),
        AchievementDefinition(
            id = "streak_3",
            title = "3-Day Flame",
            description = "Crushed your daily step goal 3 days in a row",
            iconName = "whatshot",
            category = "Streaks",
            requiredValue = 3,
            points = 75
        ),
        AchievementDefinition(
            id = "streak_7",
            title = "7-Day Week Warrior",
            description = "Maintained an unbroken 7-day goal streak",
            iconName = "bolt",
            category = "Streaks",
            requiredValue = 7,
            points = 150
        ),
        AchievementDefinition(
            id = "streak_14",
            title = "Fortnight Champion",
            description = "Maintained an active 14-day goal streak",
            iconName = "shield",
            category = "Streaks",
            requiredValue = 14,
            points = 300
        ),
        AchievementDefinition(
            id = "weekly_champ",
            title = "Weekly Volume Champion",
            description = "Accumulated over 40,000 steps this week",
            iconName = "shield",
            category = "Weekly",
            requiredValue = 40000,
            points = 200
        ),
        AchievementDefinition(
            id = "active_30",
            title = "Active 30 Minutes",
            description = "Logged 30+ minutes of brisk motion",
            iconName = "timer",
            category = "Activity",
            requiredValue = 30,
            points = 40
        ),
        AchievementDefinition(
            id = "active_60",
            title = "Endurance 60",
            description = "Logged 60+ minutes of intense physical activity",
            iconName = "timer",
            category = "Activity",
            requiredValue = 60,
            points = 80
        ),
        AchievementDefinition(
            id = "motion_dna_7d",
            title = "Motion DNA Sequenced",
            description = "Accumulated 7 tracked days of biometric Motion DNA",
            iconName = "auto_awesome",
            category = "Motion DNA",
            requiredValue = 7,
            points = 100
        ),
        AchievementDefinition(
            id = "motion_dna_30d",
            title = "DNA Master Profile",
            description = "Completed 30 days of Motion DNA activity history",
            iconName = "workspace_premium",
            category = "Motion DNA",
            requiredValue = 30,
            points = 250
        ),
        AchievementDefinition(
            id = "motion_dna_streak",
            title = "Helix Momentum",
            description = "Maintained high movement consistency with an active 14-day streak",
            iconName = "bolt",
            category = "Motion DNA",
            requiredValue = 14,
            points = 200
        ),
        AchievementDefinition(
            id = "twin_7d",
            title = "Twin Sequenced (7D)",
            description = "Maintained 7 consecutive days of movement tracked with your Fitness Twin",
            iconName = "auto_awesome",
            category = "Fitness Twin",
            requiredValue = 7,
            points = 120
        ),
        AchievementDefinition(
            id = "twin_30d",
            title = "Twin Master (30D)",
            description = "Evolved your Digital Fitness Twin over 30 tracked days",
            iconName = "workspace_premium",
            category = "Fitness Twin",
            requiredValue = 30,
            points = 280
        ),
        AchievementDefinition(
            id = "twin_score_70",
            title = "Twin Score 70+",
            description = "Achieved a Digital Fitness Twin Score of 70 or higher",
            iconName = "stars",
            category = "Fitness Twin",
            requiredValue = 70,
            points = 150
        ),
        AchievementDefinition(
            id = "twin_score_85",
            title = "Twin Elite 85+",
            description = "Reached elite movement harmony with a Twin Score of 85+",
            iconName = "emoji_events",
            category = "Fitness Twin",
            requiredValue = 85,
            points = 300
        )
    )

    private val _alertEventFlow = MutableSharedFlow<GamificationAlert>(extraBufferCapacity = 64)
    val alertEventFlow: SharedFlow<GamificationAlert> = _alertEventFlow.asSharedFlow()

    fun getInitialAchievements(userId: String): List<GoalAchievement> {
        return DEFINITIONS.map { def ->
            GoalAchievement(
                id = "${userId}_${def.id}",
                userId = userId,
                achievementId = def.id,
                title = def.title,
                description = def.description,
                iconName = def.iconName,
                category = def.category,
                points = def.points,
                requiredValue = def.requiredValue,
                isUnlocked = false,
                unlockedTimestamp = null
            )
        }
    }

    fun calculateTotalXp(achievements: List<GoalAchievement>): Int {
        return achievements.filter { it.isUnlocked }.sumOf { it.points }
    }

    fun calculateLevelInfo(totalXp: Int): LevelInfo {
        val safeXp = maxOf(0, totalXp)
        var currentTier = LEVEL_TIERS.first()
        var nextTier: LevelTier? = null

        for (i in LEVEL_TIERS.indices) {
            if (safeXp >= LEVEL_TIERS[i].minXp) {
                currentTier = LEVEL_TIERS[i]
                nextTier = if (i + 1 < LEVEL_TIERS.size) LEVEL_TIERS[i + 1] else null
            } else {
                break
            }
        }

        return if (nextTier != null) {
            val tierRange = nextTier.minXp - currentTier.minXp
            val xpIntoTier = safeXp - currentTier.minXp
            val xpNeeded = nextTier.minXp - safeXp
            val progress = if (tierRange > 0) (xpIntoTier.toFloat() / tierRange.toFloat()).coerceIn(0f, 1f) else 1f

            LevelInfo(
                levelNumber = currentTier.levelNumber,
                title = currentTier.title,
                currentXp = safeXp,
                minXpForLevel = currentTier.minXp,
                nextLevelTargetXp = nextTier.minXp,
                xpInCurrentLevel = xpIntoTier,
                xpNeededForNextLevel = xpNeeded,
                progressPercentage = progress,
                nextLevelTitle = nextTier.title,
                isMaxLevel = false
            )
        } else {
            LevelInfo(
                levelNumber = currentTier.levelNumber,
                title = currentTier.title,
                currentXp = safeXp,
                minXpForLevel = currentTier.minXp,
                nextLevelTargetXp = currentTier.minXp,
                xpInCurrentLevel = safeXp - currentTier.minXp,
                xpNeededForNextLevel = 0,
                progressPercentage = 1f,
                nextLevelTitle = "Max Level",
                isMaxLevel = true
            )
        }
    }

    fun calculateStreak(
        activities: List<DailyActivity>,
        todaySteps: Int,
        stepGoal: Int,
        todayDate: String = getTodayDateString()
    ): StreakInfo {
        val safeGoal = if (stepGoal > 0) stepGoal else 8000
        val isTodayMet = todaySteps >= safeGoal

        val stepMap = activities.associate { it.date to it.steps }.toMutableMap()
        stepMap[todayDate] = todaySteps

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()
        try {
            val parsedToday = sdf.parse(todayDate)
            if (parsedToday != null) {
                calendar.time = parsedToday
            }
        } catch (_: Exception) {}

        var currentStreak = 0
        var checkDate = if (isTodayMet) {
            currentStreak++
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            sdf.format(calendar.time)
        } else {
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            sdf.format(calendar.time)
        }

        while (true) {
            val pastSteps = stepMap[checkDate] ?: 0
            if (pastSteps >= safeGoal) {
                currentStreak++
                calendar.add(Calendar.DAY_OF_YEAR, -1)
                checkDate = sdf.format(calendar.time)
            } else {
                break
            }
        }

        val sortedDays = stepMap.entries
            .sortedBy { it.key }
            .filter { it.value >= safeGoal }
            .map { it.key }

        var maxStreak = currentStreak
        var tempStreak = 0
        var prevCal: Calendar? = null

        for (dayStr in sortedDays) {
            try {
                val d = sdf.parse(dayStr) ?: continue
                val c = Calendar.getInstance().apply { time = d }
                if (prevCal == null) {
                    tempStreak = 1
                } else {
                    val diffDays = ((c.timeInMillis - prevCal.timeInMillis) / (1000 * 60 * 60 * 24)).toInt()
                    if (diffDays == 1) {
                        tempStreak++
                    } else if (diffDays > 1) {
                        tempStreak = 1
                    }
                }
                prevCal = c
                if (tempStreak > maxStreak) {
                    maxStreak = tempStreak
                }
            } catch (e: Exception) {
                // Ignore parse failures
            }
        }

        return StreakInfo(
            currentStreakDays = currentStreak,
            longestStreakDays = maxOf(currentStreak, maxStreak),
            isStreakActiveToday = isTodayMet
        )
    }

    /**
     * Evaluates all achievement definitions against real user metrics.
     * Returns: (all updated achievements, newly unlocked achievements)
     */
    fun evaluateAchievements(
        userId: String,
        currentAchievements: List<GoalAchievement>,
        todayActivity: DailyActivity?,
        liveSteps: Int,
        userProfile: UserProfile,
        allActivities: List<DailyActivity>
    ): Pair<List<GoalAchievement>, List<GoalAchievement>> {
        val existingMap = currentAchievements.associateBy { it.achievementId }.toMutableMap()
        val allDefs = DEFINITIONS

        val steps = maxOf(liveSteps, todayActivity?.steps ?: 0)
        val water = todayActivity?.waterIntakeMl ?: 0
        val activeMins = todayActivity?.activeMinutes ?: 0
        val stepGoal = if (userProfile.dailyStepGoal > 0) userProfile.dailyStepGoal else 8000
        val waterGoal = if (userProfile.dailyWaterGoalMl > 0) userProfile.dailyWaterGoalMl else 2500

        val streakInfo = calculateStreak(
            activities = allActivities,
            todaySteps = steps,
            stepGoal = stepGoal,
            todayDate = todayActivity?.date ?: getTodayDateString()
        )

        val weeklySteps = allActivities.take(7).sumOf { it.steps }.coerceAtLeast(steps)
        val weeklyTarget = (stepGoal * 7).coerceAtLeast(35000)

        val updatedList = mutableListOf<GoalAchievement>()
        val newlyUnlockedList = mutableListOf<GoalAchievement>()
        val now = System.currentTimeMillis()

        for (def in allDefs) {
            val existing = existingMap[def.id]
            val isAlreadyUnlocked = existing?.isUnlocked == true

            val shouldUnlock = when (def.id) {
                "first_step" -> steps >= 1
                "step_100" -> steps >= 100
                "step_1k" -> steps >= 1000
                "step_5k" -> steps >= 5000
                "step_10k" -> steps >= 10000
                "step_15k" -> steps >= 15000
                "step_20k" -> steps >= 20000
                "water_starter" -> water >= waterGoal
                "water_master" -> water >= 3000
                "goal_crusher" -> steps >= stepGoal
                "streak_3" -> streakInfo.currentStreakDays >= 3 || streakInfo.longestStreakDays >= 3
                "streak_7" -> streakInfo.currentStreakDays >= 7 || streakInfo.longestStreakDays >= 7
                "streak_14" -> streakInfo.currentStreakDays >= 14 || streakInfo.longestStreakDays >= 14
                "weekly_champ" -> weeklySteps >= weeklyTarget || weeklySteps >= 40000
                "active_30" -> activeMins >= 30
                "active_60" -> activeMins >= 60
                "motion_dna_7d" -> (allActivities.map { it.date } + (todayActivity?.date ?: getTodayDateString())).distinct().size >= 7
                "motion_dna_30d" -> (allActivities.map { it.date } + (todayActivity?.date ?: getTodayDateString())).distinct().size >= 30
                "motion_dna_streak" -> streakInfo.currentStreakDays >= 14 || streakInfo.longestStreakDays >= 14
                "twin_7d" -> (allActivities.map { it.date } + (todayActivity?.date ?: getTodayDateString())).distinct().size >= 7
                "twin_30d" -> (allActivities.map { it.date } + (todayActivity?.date ?: getTodayDateString())).distinct().size >= 30
                "twin_score_70" -> steps >= 5000 && streakInfo.currentStreakDays >= 2
                "twin_score_85" -> steps >= 8000 && streakInfo.currentStreakDays >= 4
                else -> false
            }

            if (isAlreadyUnlocked) {
                updatedList.add(
                    existing!!.copy(
                        title = def.title,
                        description = def.description,
                        iconName = def.iconName,
                        category = def.category,
                        points = def.points,
                        requiredValue = def.requiredValue
                    )
                )
            } else if (shouldUnlock) {
                val unlocked = GoalAchievement(
                    id = "${userId}_${def.id}",
                    userId = userId,
                    achievementId = def.id,
                    title = def.title,
                    description = def.description,
                    iconName = def.iconName,
                    category = def.category,
                    points = def.points,
                    requiredValue = def.requiredValue,
                    isUnlocked = true,
                    unlockedTimestamp = now
                )
                updatedList.add(unlocked)
                newlyUnlockedList.add(unlocked)
                _alertEventFlow.tryEmit(GamificationAlert.AchievementUnlocked(unlocked))
            } else {
                val locked = existing?.copy(
                    title = def.title,
                    description = def.description,
                    iconName = def.iconName,
                    category = def.category,
                    points = def.points,
                    requiredValue = def.requiredValue,
                    isUnlocked = false,
                    unlockedTimestamp = null
                ) ?: GoalAchievement(
                    id = "${userId}_${def.id}",
                    userId = userId,
                    achievementId = def.id,
                    title = def.title,
                    description = def.description,
                    iconName = def.iconName,
                    category = def.category,
                    points = def.points,
                    requiredValue = def.requiredValue,
                    isUnlocked = false,
                    unlockedTimestamp = null
                )
                updatedList.add(locked)
            }
        }

        return Pair(updatedList, newlyUnlockedList)
    }

    fun emitLevelUpAlert(levelInfo: LevelInfo, previousLevel: Int) {
        _alertEventFlow.tryEmit(GamificationAlert.LevelUp(levelInfo, previousLevel))
    }

    fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }
}
