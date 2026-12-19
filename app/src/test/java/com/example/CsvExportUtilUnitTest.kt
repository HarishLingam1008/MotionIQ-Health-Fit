package com.example

import com.example.data.local.CompletedActivity
import com.example.data.local.DailyActivity
import com.example.data.local.GoalAchievement
import com.example.data.local.UserProfile
import com.example.data.model.AchievementEngine
import com.example.data.model.AchievementManager
import com.example.data.model.StreakInfo
import com.example.util.CsvExportUtil
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CsvExportUtilUnitTest {

    private lateinit var sampleProfile: UserProfile
    private lateinit var sampleAchievements: List<GoalAchievement>
    private lateinit var sampleDailyActivities: List<DailyActivity>
    private lateinit var sampleCompletedSessions: List<CompletedActivity>

    @Before
    fun setUp() {
        sampleProfile = UserProfile(
            id = "test_athlete",
            name = "Jordan Miller",
            email = "jordan@motioniq.test",
            unitSystem = "Metric",
            dailyStepGoal = 10000,
            dailyWaterGoalMl = 3000
        )

        sampleAchievements = AchievementManager.getInitialAchievements("test_athlete").map { ach ->
            if (ach.achievementId in listOf("first_step", "steps_1k", "hydration_starter", "goal_crusher")) {
                ach.copy(isUnlocked = true, unlockedTimestamp = 1772600000000L)
            } else {
                ach
            }
        }

        sampleDailyActivities = listOf(
            DailyActivity(
                id = "day_1",
                userId = "test_athlete",
                date = "2026-09-01",
                steps = 10500,
                distanceMeters = 8120.0,
                calories = 420.0,
                activeMinutes = 75,
                waterIntakeMl = 3000
            ),
            DailyActivity(
                id = "day_2",
                userId = "test_athlete",
                date = "2026-09-02",
                steps = 11200,
                distanceMeters = 8800.0,
                calories = 460.0,
                activeMinutes = 80,
                waterIntakeMl = 3200
            )
        )

        sampleCompletedSessions = listOf(
            CompletedActivity(
                id = 1,
                userId = "test_athlete",
                activityType = "Running",
                durationSeconds = 1800L,
                distanceMeters = 5000.0,
                calories = 310.0,
                steps = 4200,
                date = "Sep 2, 2026, 3:35 PM",
                timestamp = 1772605000000L
            )
        )
    }

    @Test
    fun testGenerateFitnessAndAchievementsCsv_containsAllCoreSections() {
        val totalXp = AchievementEngine.calculateTotalXp(sampleAchievements)
        val levelInfo = AchievementEngine.calculateLevelInfo(totalXp)
        val streakInfo = StreakInfo(currentStreakDays = 5, longestStreakDays = 8, isStreakActiveToday = true)

        val csvOutput = CsvExportUtil.generateFitnessAndAchievementsCsv(
            userProfile = sampleProfile,
            levelInfo = levelInfo,
            totalXp = totalXp,
            streakInfo = streakInfo,
            achievements = sampleAchievements,
            dailyActivities = sampleDailyActivities,
            completedActivities = sampleCompletedSessions
        )

        assertNotNull(csvOutput)
        assertTrue("Must include Report header", csvOutput.contains("MOTIONIQ FITNESS & ACHIEVEMENTS PROGRESSION REPORT"))
        assertTrue("Must include athlete name", csvOutput.contains("Jordan Miller"))
        assertTrue("Must include Level title", csvOutput.contains("Level ${levelInfo.levelNumber} - ${levelInfo.title}"))
        assertTrue("Must include Total XP", csvOutput.contains("Total Earned XP,$totalXp"))
        assertTrue("Must include Badges section", csvOutput.contains("ACHIEVEMENT BADGES & MILESTONES"))
        assertTrue("Must list unlocked badge First Step", csvOutput.contains("First Step") && csvOutput.contains("UNLOCKED"))
        assertTrue("Must include Daily history section", csvOutput.contains("DAILY FITNESS HISTORY"))
        assertTrue("Must include Daily activity steps and date", csvOutput.contains("2026-09-02,11200"))
        assertTrue("Must include Recorded workout sessions", csvOutput.contains("RECORDED WORKOUT SESSIONS"))
        assertTrue("Must include workout session type", csvOutput.contains("Running"))
    }

    @Test
    fun testGenerateCsv_handlesEmptySessionHistoryGracefully() {
        val totalXp = 50
        val levelInfo = AchievementEngine.calculateLevelInfo(totalXp)
        val streakInfo = StreakInfo(currentStreakDays = 1, longestStreakDays = 1, isStreakActiveToday = false)

        val csvOutput = CsvExportUtil.generateFitnessAndAchievementsCsv(
            userProfile = sampleProfile,
            levelInfo = levelInfo,
            totalXp = totalXp,
            streakInfo = streakInfo,
            achievements = sampleAchievements,
            dailyActivities = emptyList(),
            completedActivities = emptyList()
        )

        assertTrue(csvOutput.contains("Jordan Miller"))
        assertTrue(csvOutput.contains("Total Earned XP,50"))
        assertTrue(csvOutput.contains("=== ACHIEVEMENT BADGES & MILESTONES ==="))
    }
}
