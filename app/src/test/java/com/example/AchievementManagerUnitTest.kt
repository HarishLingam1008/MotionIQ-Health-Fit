package com.example

import com.example.data.local.DailyActivity
import com.example.data.local.GoalAchievement
import com.example.data.local.UserProfile
import com.example.data.model.AchievementManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AchievementManagerUnitTest {

    private lateinit var sampleProfile: UserProfile
    private val userId = "test_user"

    @Before
    fun setUp() {
        sampleProfile = UserProfile(
            id = userId,
            dailyStepGoal = 8000,
            dailyWaterGoalMl = 2500
        )
    }

    @Test
    fun testFirstRealStepUnlocksFirstStep() {
        val initialAchievements = AchievementManager.getInitialAchievements(userId)
        val today = DailyActivity(
            id = "act_1",
            userId = userId,
            date = "2026-09-02",
            steps = 1
        )

        val (updated, newlyUnlocked) = AchievementManager.evaluateAchievements(
            userId = userId,
            currentAchievements = initialAchievements,
            todayActivity = today,
            liveSteps = 1,
            userProfile = sampleProfile,
            allActivities = listOf(today)
        )

        val firstStepAch = updated.first { it.achievementId == "first_step" }
        assertTrue("First step achievement should be unlocked", firstStepAch.isUnlocked)
        assertTrue(newlyUnlocked.any { it.achievementId == "first_step" })
    }

    @Test
    fun test100StepsUnlocks100Steps() {
        val initialAchievements = AchievementManager.getInitialAchievements(userId)
        val today = DailyActivity(
            id = "act_1",
            userId = userId,
            date = "2026-09-02",
            steps = 120
        )

        val (updated, newlyUnlocked) = AchievementManager.evaluateAchievements(
            userId = userId,
            currentAchievements = initialAchievements,
            todayActivity = today,
            liveSteps = 120,
            userProfile = sampleProfile,
            allActivities = listOf(today)
        )

        assertTrue(updated.first { it.achievementId == "first_step" }.isUnlocked)
        assertTrue(updated.first { it.achievementId == "step_100" }.isUnlocked)
        assertFalse(updated.first { it.achievementId == "step_1k" }.isUnlocked)
    }

    @Test
    fun test1000StepsUnlocks1000Steps() {
        val initialAchievements = AchievementManager.getInitialAchievements(userId)
        val today = DailyActivity(
            id = "act_1",
            userId = userId,
            date = "2026-09-02",
            steps = 1050
        )

        val (updated, _) = AchievementManager.evaluateAchievements(
            userId = userId,
            currentAchievements = initialAchievements,
            todayActivity = today,
            liveSteps = 1050,
            userProfile = sampleProfile,
            allActivities = listOf(today)
        )

        assertTrue(updated.first { it.achievementId == "step_1k" }.isUnlocked)
    }

    @Test
    fun testCustomGoalAchievementWorks() {
        val initialAchievements = AchievementManager.getInitialAchievements(userId)
        val customProfile = sampleProfile.copy(dailyStepGoal = 5000)

        // With 4500 steps: Goal Crusher is locked
        val today1 = DailyActivity(id = "act_1", userId = userId, date = "2026-09-02", steps = 4500)
        val (updated1, _) = AchievementManager.evaluateAchievements(
            userId = userId,
            currentAchievements = initialAchievements,
            todayActivity = today1,
            liveSteps = 4500,
            userProfile = customProfile,
            allActivities = listOf(today1)
        )
        assertFalse(updated1.first { it.achievementId == "goal_crusher" }.isUnlocked)

        // With 5000 steps: Goal Crusher is unlocked
        val today2 = DailyActivity(id = "act_2", userId = userId, date = "2026-09-02", steps = 5000)
        val (updated2, newlyUnlocked) = AchievementManager.evaluateAchievements(
            userId = userId,
            currentAchievements = initialAchievements,
            todayActivity = today2,
            liveSteps = 5000,
            userProfile = customProfile,
            allActivities = listOf(today2)
        )
        assertTrue(updated2.first { it.achievementId == "goal_crusher" }.isUnlocked)
        assertTrue(newlyUnlocked.any { it.achievementId == "goal_crusher" })
    }

    @Test
    fun testAchievementCannotUnlockTwiceAndXpNotDuplicated() {
        val initialAchievements = AchievementManager.getInitialAchievements(userId)
        val today = DailyActivity(id = "act_1", userId = userId, date = "2026-09-02", steps = 5000)

        val (firstPass, newlyUnlockedFirst) = AchievementManager.evaluateAchievements(
            userId = userId,
            currentAchievements = initialAchievements,
            todayActivity = today,
            liveSteps = 5000,
            userProfile = sampleProfile,
            allActivities = listOf(today)
        )

        val xpFirst = AchievementManager.calculateTotalXp(firstPass)
        assertTrue(newlyUnlockedFirst.isNotEmpty())

        // Run evaluation again with the now-unlocked achievement list
        val (secondPass, newlyUnlockedSecond) = AchievementManager.evaluateAchievements(
            userId = userId,
            currentAchievements = firstPass,
            todayActivity = today,
            liveSteps = 5500,
            userProfile = sampleProfile,
            allActivities = listOf(today)
        )

        val xpSecond = AchievementManager.calculateTotalXp(secondPass)
        assertEquals("XP must remain identical and not duplicate", xpFirst, xpSecond)
        assertTrue("Newly unlocked should be empty on second evaluation of same milestones", newlyUnlockedSecond.isEmpty())
    }

    @Test
    fun testLevelIncreasesCorrectly() {
        val lvl1 = AchievementManager.calculateLevelInfo(0)
        assertEquals(1, lvl1.levelNumber)
        assertEquals("Novice Mover", lvl1.title)

        val lvl2 = AchievementManager.calculateLevelInfo(120)
        assertEquals(2, lvl2.levelNumber)
        assertEquals("Step Starter", lvl2.title)

        val lvl5 = AchievementManager.calculateLevelInfo(1050)
        assertEquals(5, lvl5.levelNumber)
        assertEquals("Fitness Warrior", lvl5.title)
    }

    @Test
    fun testTodayStepResetDoesNotResetXpOrUnlockedAchievements() {
        // Unlocked state with 5k steps
        val initialAchievements = AchievementManager.getInitialAchievements(userId)
        val todayBeforeReset = DailyActivity(id = "act_1", userId = userId, date = "2026-09-02", steps = 5000)
        val (earnedAchievements, _) = AchievementManager.evaluateAchievements(
            userId = userId,
            currentAchievements = initialAchievements,
            todayActivity = todayBeforeReset,
            liveSteps = 5000,
            userProfile = sampleProfile,
            allActivities = listOf(todayBeforeReset)
        )
        val xpBefore = AchievementManager.calculateTotalXp(earnedAchievements)

        // Today steps reset to 0 (e.g. at midnight or manual today-reset)
        val todayAfterReset = DailyActivity(id = "act_1", userId = userId, date = "2026-09-03", steps = 0)
        val (recheckedAchievements, _) = AchievementManager.evaluateAchievements(
            userId = userId,
            currentAchievements = earnedAchievements, // Pass existing persisted achievements
            todayActivity = todayAfterReset,
            liveSteps = 0,
            userProfile = sampleProfile,
            allActivities = listOf(todayBeforeReset, todayAfterReset)
        )

        val xpAfter = AchievementManager.calculateTotalXp(recheckedAchievements)
        assertEquals("Total XP must be preserved across daily step resets", xpBefore, xpAfter)
        assertTrue(recheckedAchievements.first { it.achievementId == "step_5k" }.isUnlocked)
    }

    @Test
    fun testStreakCalculationAndMissedGoal() {
        val goal = 8000
        val act1 = DailyActivity(id = "1", userId = userId, date = "2026-08-30", steps = 8500)
        val act2 = DailyActivity(id = "2", userId = userId, date = "2026-08-31", steps = 9000)
        val act3 = DailyActivity(id = "3", userId = userId, date = "2026-09-01", steps = 8200)

        // 3 consecutive days completed + today completed
        val streak3Days = AchievementManager.calculateStreak(
            activities = listOf(act1, act2, act3),
            todaySteps = 8100,
            stepGoal = goal,
            todayDate = "2026-09-02"
        )
        assertEquals(4, streak3Days.currentStreakDays)
        assertTrue(streak3Days.isStreakActiveToday)

        // Missed yesterday breaks active streak
        val actMissed = DailyActivity(id = "3", userId = userId, date = "2026-09-01", steps = 2000)
        val streakBroken = AchievementManager.calculateStreak(
            activities = listOf(act1, act2, actMissed),
            todaySteps = 8100,
            stepGoal = goal,
            todayDate = "2026-09-02"
        )
        assertEquals(1, streakBroken.currentStreakDays)
    }

    @Test
    fun testZeroActivityProducesZeroAchievements() {
        val initialAchievements = AchievementManager.getInitialAchievements(userId)
        val today = DailyActivity(id = "act_0", userId = userId, date = "2026-09-02", steps = 0)

        val (evaluated, newlyUnlocked) = AchievementManager.evaluateAchievements(
            userId = userId,
            currentAchievements = initialAchievements,
            todayActivity = today,
            liveSteps = 0,
            userProfile = sampleProfile,
            allActivities = emptyList()
        )

        assertEquals(0, AchievementManager.calculateTotalXp(evaluated))
        assertTrue(evaluated.none { it.isUnlocked })
        assertTrue(newlyUnlocked.isEmpty())
    }
}
