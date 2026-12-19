package com.example

import com.example.data.dna.ActivityLevel
import com.example.data.dna.FitnessTwinEngine
import com.example.data.dna.MovementType
import com.example.data.dna.WalkingPattern
import com.example.data.dna.WeeklyTrendType
import com.example.data.local.CompletedActivity
import com.example.data.local.DailyActivity
import com.example.data.local.StepLog
import com.example.data.local.UserProfile
import com.example.data.model.StreakInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class FitnessTwinEngineTest {

    private val userProfile = UserProfile(
        id = "test_user_twin",
        dailyStepGoal = 8000,
        dailyWaterGoalMl = 2500
    )

    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private fun generateHistoricalDays(count: Int, baseSteps: Int): List<DailyActivity> {
        val cal = Calendar.getInstance()
        val list = mutableListOf<DailyActivity>()
        for (i in count downTo 1) {
            cal.time = Date()
            cal.add(Calendar.DAY_OF_YEAR, -i)
            val dStr = sdf.format(cal.time)
            list.add(
                DailyActivity(
                    id = "act_$dStr",
                    userId = "test_user_twin",
                    date = dStr,
                    steps = baseSteps + (i % 5) * 200,
                    activeMinutes = (baseSteps / 100) + 15,
                    distanceMeters = baseSteps * 0.75,
                    waterIntakeMl = 2600
                )
            )
        }
        return list
    }

    @Test
    fun testTwinEmptyProfile() {
        val twin = FitnessTwinEngine.calculateFitnessTwin(
            activities = emptyList(),
            todayActivity = null,
            liveSteps = 0,
            stepLogs = emptyList(),
            completedActivities = emptyList(),
            userProfile = userProfile,
            streakInfo = StreakInfo(0, 0, false),
            timeframeDays = 30
        )

        assertNotNull(twin)
        assertFalse(twin.hasEnoughData)
        assertEquals(0, twin.score)
        assertEquals(MovementType.DEVELOPING, twin.movementType)
        assertEquals(ActivityLevel.INSUFFICIENT_DATA, twin.activityLevel)
        assertTrue(twin.areasToImprove.isNotEmpty())
    }

    @Test
    fun testTwinHighlyActiveClassification() {
        val activities = generateHistoricalDays(14, 11000)
        val today = DailyActivity(
            id = "today_act",
            userId = "test_user_twin",
            date = FitnessTwinEngine.getTodayDateString(),
            steps = 12000,
            activeMinutes = 75,
            waterIntakeMl = 3000
        )

        val twin = FitnessTwinEngine.calculateFitnessTwin(
            activities = activities,
            todayActivity = today,
            liveSteps = 12000,
            stepLogs = listOf(
                StepLog(id = 1, date = "2026-10-24", timestamp = System.currentTimeMillis(), stepCount = 500, hour = 14)
            ),
            completedActivities = emptyList(),
            userProfile = userProfile,
            streakInfo = StreakInfo(14, 14, true),
            timeframeDays = 30
        )

        assertTrue(twin.hasEnoughData)
        assertEquals(MovementType.HIGHLY_ACTIVE, twin.movementType)
        assertEquals(ActivityLevel.VERY_HIGH, twin.activityLevel)
        assertTrue(twin.score >= 80)
        assertTrue(twin.strengths.isNotEmpty())
    }

    @Test
    fun testTwinEvolutionCalculations() {
        val activities = generateHistoricalDays(40, 8500)
        val twin = FitnessTwinEngine.calculateFitnessTwin(
            activities = activities,
            todayActivity = null,
            liveSteps = 8500,
            stepLogs = emptyList(),
            completedActivities = emptyList(),
            userProfile = userProfile,
            streakInfo = StreakInfo(7, 7, true),
            timeframeDays = 30
        )

        assertNotNull(twin.evolution30d)
        assertNotNull(twin.evolution7d)
        assertTrue(twin.evolution30d!!.currentAvgSteps > 0)
        assertFalse(twin.timelineData.isEmpty())
    }

    @Test
    fun testTwinDailyEvolutionDetection() {
        val activities = generateHistoricalDays(10, 6000)
        val today = DailyActivity(
            id = "today_act",
            userId = "test_user_twin",
            date = FitnessTwinEngine.getTodayDateString(),
            steps = 9500,
            activeMinutes = 60,
            waterIntakeMl = 2500
        )

        val twin = FitnessTwinEngine.calculateFitnessTwin(
            activities = activities,
            todayActivity = today,
            liveSteps = 9500,
            stepLogs = emptyList(),
            completedActivities = emptyList(),
            userProfile = userProfile,
            streakInfo = StreakInfo(3, 3, true),
            timeframeDays = 30
        )

        assertTrue(twin.dailyEvolution.todayScore > 0)
        assertNotNull(twin.dailyEvolution.headline)
    }

    @Test
    fun testTwinActiveExplorerClassification() {
        val cal = Calendar.getInstance()
        val activities = (10 downTo 1).map { i ->
            cal.time = Date()
            cal.add(Calendar.DAY_OF_YEAR, -i)
            DailyActivity(
                id = "act_$i",
                userId = "test_user_twin",
                date = sdf.format(cal.time),
                steps = 6500,
                activeMinutes = 35,
                distanceMeters = 4800.0,
                waterIntakeMl = 2200
            )
        }
        val completedList = listOf(
            CompletedActivity(id = 1, activityType = "Hike", date = "Oct 24, 2026, 8:00 AM", durationSeconds = 3600, distanceMeters = 8500.0, timestamp = System.currentTimeMillis()),
            CompletedActivity(id = 2, activityType = "Run", date = "Oct 24, 2026, 9:00 AM", durationSeconds = 1800, distanceMeters = 4000.0, timestamp = System.currentTimeMillis()),
            CompletedActivity(id = 3, activityType = "Walk", date = "Oct 24, 2026, 11:00 AM", durationSeconds = 2400, distanceMeters = 5000.0, timestamp = System.currentTimeMillis()),
            CompletedActivity(id = 4, activityType = "Walk", date = "Oct 24, 2026, 2:00 PM", durationSeconds = 1200, distanceMeters = 2000.0, timestamp = System.currentTimeMillis())
        )

        val twin = FitnessTwinEngine.calculateFitnessTwin(
            activities = activities,
            todayActivity = null,
            liveSteps = 7000,
            stepLogs = emptyList(),
            completedActivities = completedList,
            userProfile = userProfile,
            streakInfo = StreakInfo(5, 5, true),
            timeframeDays = 30
        )

        assertEquals(MovementType.ACTIVE_EXPLORER, twin.movementType)
    }

    @Test
    fun testGoalAchievedStateResponse() {
        val todayExceeded = DailyActivity(
            id = "today_act",
            userId = "test_user_twin",
            date = FitnessTwinEngine.getTodayDateString(),
            steps = 8500, // exceeds userProfile.dailyStepGoal = 8000
            activeMinutes = 60
        )

        val twinExceeded = FitnessTwinEngine.calculateFitnessTwin(
            activities = emptyList(),
            todayActivity = todayExceeded,
            liveSteps = 8500,
            stepLogs = emptyList(),
            completedActivities = emptyList(),
            userProfile = userProfile,
            streakInfo = StreakInfo(1, 1, true),
            timeframeDays = 30
        )

        assertTrue(twinExceeded.isGoalAchieved)
        assertEquals(106, twinExceeded.goalCompletionPercent)

        val todayBelow = DailyActivity(
            id = "today_act_low",
            userId = "test_user_twin",
            date = FitnessTwinEngine.getTodayDateString(),
            steps = 4000,
            activeMinutes = 25
        )

        val twinBelow = FitnessTwinEngine.calculateFitnessTwin(
            activities = emptyList(),
            todayActivity = todayBelow,
            liveSteps = 4000,
            stepLogs = emptyList(),
            completedActivities = emptyList(),
            userProfile = userProfile,
            streakInfo = StreakInfo(0, 0, false),
            timeframeDays = 30
        )

        assertFalse(twinBelow.isGoalAchieved)
        assertEquals(50, twinBelow.goalCompletionPercent)
    }
}
