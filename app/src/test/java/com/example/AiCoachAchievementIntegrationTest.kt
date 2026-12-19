package com.example

import com.example.data.coach.CoachInputData
import com.example.data.coach.text.TextQuestionHandler
import com.example.data.local.GoalAchievement
import com.example.data.local.UserProfile
import com.example.data.model.AchievementEngine
import com.example.data.model.AchievementManager
import com.example.data.model.StreakInfo
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AiCoachAchievementIntegrationTest {

    private lateinit var sampleProfile: UserProfile
    private lateinit var unlockedAchievements: List<GoalAchievement>
    private lateinit var allAchievements: List<GoalAchievement>

    @Before
    fun setUp() {
        sampleProfile = UserProfile(
            id = "user_123",
            name = "Alex",
            dailyStepGoal = 8000,
            dailyWaterGoalMl = 2500
        )

        allAchievements = AchievementManager.getInitialAchievements("user_123").map { ach ->
            if (ach.achievementId in listOf("first_step", "steps_1k", "hydration_starter")) {
                ach.copy(isUnlocked = true, unlockedTimestamp = System.currentTimeMillis())
            } else {
                ach
            }
        }

        unlockedAchievements = allAchievements.filter { it.isUnlocked }
    }

    @Test
    fun testAiCoachAnswersUnlockedAchievementsQuery() = runBlocking {
        val totalXp = AchievementEngine.calculateTotalXp(allAchievements)
        val levelInfo = AchievementEngine.calculateLevelInfo(totalXp)
        val streakInfo = StreakInfo(currentStreakDays = 2, longestStreakDays = 2, isStreakActiveToday = true)

        val inputData = CoachInputData(
            name = "Alex",
            steps = 4500,
            stepGoal = 8000,
            distanceMeters = 3200.0,
            caloriesBurned = 180.0,
            activeMinutes = 40,
            waterIntakeMl = 1500,
            waterGoalMl = 2500,
            heightCm = 175.0,
            weightKg = 70.0,
            bmi = 22.8,
            bmiCategory = "Normal",
            currentActivity = "Resting",
            activityLevel = "Moderately Active",
            age = 28,
            gender = "Male",
            achievements = allAchievements,
            totalXp = totalXp,
            levelInfo = levelInfo,
            streakInfo = streakInfo
        )

        val response = TextQuestionHandler.answerTextQuestion(
            question = "What achievements have I unlocked?",
            inputData = inputData,
            userProfile = sampleProfile
        )

        assertTrue("Response should mention unlocked achievement count or XP", response.contains("3 achievements") || response.contains("XP"))
        assertTrue("Response should mention First Step badge", response.contains("First Step"))
    }

    @Test
    fun testAiCoachAnswersNextLevelQueryWithActionableTips() = runBlocking {
        val totalXp = 70 // Level 1 (0..99 XP)
        val levelInfo = AchievementEngine.calculateLevelInfo(totalXp)

        val inputData = CoachInputData(
            name = "Alex",
            steps = 6000,
            stepGoal = 8000,
            distanceMeters = 4000.0,
            caloriesBurned = 220.0,
            activeMinutes = 50,
            waterIntakeMl = 2000,
            waterGoalMl = 2500,
            heightCm = 175.0,
            weightKg = 70.0,
            bmi = 22.8,
            bmiCategory = "Normal",
            currentActivity = "Resting",
            activityLevel = "Moderately Active",
            age = 28,
            gender = "Male",
            achievements = allAchievements,
            totalXp = totalXp,
            levelInfo = levelInfo
        )

        val response = TextQuestionHandler.answerTextQuestion(
            question = "How do I reach the next level?",
            inputData = inputData,
            userProfile = sampleProfile
        )

        assertTrue("Response should state XP needed to reach next level", response.contains("XP") || response.contains("Level"))
        assertTrue("Response should mention next level title or available achievements", response.contains("Level 2") || response.contains("Walker") || response.contains("Explorer") || response.contains("XP"))
    }

    @Test
    fun testAiCoachAnswersLevelStatusQuery() = runBlocking {
        val totalXp = 380
        val levelInfo = AchievementEngine.calculateLevelInfo(totalXp)

        val inputData = CoachInputData(
            name = "Alex",
            steps = 8000,
            stepGoal = 8000,
            distanceMeters = 5500.0,
            caloriesBurned = 300.0,
            activeMinutes = 60,
            waterIntakeMl = 2500,
            waterGoalMl = 2500,
            heightCm = 175.0,
            weightKg = 70.0,
            bmi = 22.8,
            bmiCategory = "Normal",
            currentActivity = "Resting",
            activityLevel = "Moderately Active",
            age = 28,
            gender = "Male",
            achievements = allAchievements,
            totalXp = totalXp,
            levelInfo = levelInfo
        )

        val response = TextQuestionHandler.answerTextQuestion(
            question = "What level am I and how much XP do I have?",
            inputData = inputData,
            userProfile = sampleProfile
        )

        assertTrue("Response should state current Level and 380 XP", response.contains("Level 4") && response.contains("380"))
    }
}
