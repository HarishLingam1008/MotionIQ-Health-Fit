package com.example

import com.example.data.dna.ActivityLevel
import com.example.data.dna.MotionDnaEngine
import com.example.data.dna.WalkingPattern
import com.example.data.dna.WeeklyTrendType
import com.example.data.local.DailyActivity
import com.example.data.local.UserProfile
import com.example.data.model.StreakInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MotionDnaEngineTest {

    private val userProfile = UserProfile(
        id = "test_user",
        dailyStepGoal = 8000,
        dailyWaterGoalMl = 2500
    )

    @Test
    fun testMotionDnaEmptyData() {
        val result = MotionDnaEngine.calculateMotionDna(
            activities = emptyList(),
            todayActivity = null,
            liveSteps = 0,
            stepLogs = emptyList(),
            completedActivities = emptyList(),
            userProfile = userProfile,
            streakInfo = StreakInfo(0, 0, false),
            timeframeDays = 30
        )

        assertNotNull(result)
        assertFalse(result.hasEnoughData)
        assertEquals(ActivityLevel.INSUFFICIENT_DATA, result.activityLevel)
        assertEquals(WalkingPattern.INSUFFICIENT_DATA, result.walkingPattern)
        assertEquals(WeeklyTrendType.INSUFFICIENT_DATA, result.weeklyTrend)
    }

    @Test
    fun testMotionDnaDevelopingDataLessThan7Days() {
        val activities = listOf(
            DailyActivity(id = "1", userId = "test_user", date = "2026-08-30", steps = 7000),
            DailyActivity(id = "2", userId = "test_user", date = "2026-08-31", steps = 8500),
            DailyActivity(id = "3", userId = "test_user", date = "2026-09-01", steps = 9000)
        )
        val today = DailyActivity(id = "4", userId = "test_user", date = "2026-09-02", steps = 8000)

        val result = MotionDnaEngine.calculateMotionDna(
            activities = activities,
            todayActivity = today,
            liveSteps = 8000,
            stepLogs = emptyList(),
            completedActivities = emptyList(),
            userProfile = userProfile,
            streakInfo = StreakInfo(4, 4, true),
            timeframeDays = 30
        )

        assertFalse(result.hasEnoughData)
        assertTrue(result.score > 50)
        assertTrue(result.walkingConsistencyPercent > 0)
        assertEquals(ActivityLevel.HIGH, result.activityLevel)
    }

    @Test
    fun testMotionDnaCompleteDataWithHighConsistency() {
        val activities = (1..14).map { i ->
            DailyActivity(
                id = "$i",
                userId = "test_user",
                date = "2026-08-%02d".format(15 + i),
                steps = 8200 + (i % 3) * 100
            )
        }

        val result = MotionDnaEngine.calculateMotionDna(
            activities = activities,
            todayActivity = activities.last(),
            liveSteps = 8500,
            stepLogs = emptyList(),
            completedActivities = emptyList(),
            userProfile = userProfile,
            streakInfo = StreakInfo(14, 14, true),
            timeframeDays = 30
        )

        assertTrue(result.hasEnoughData)
        assertTrue(result.score >= 80)
        assertTrue(result.walkingConsistencyPercent >= 80)
        assertEquals(ActivityLevel.HIGH, result.activityLevel)
        assertEquals(14, result.streakDays)
        assertFalse(result.timelineData.isEmpty())
    }

    @Test
    fun testMotionDnaTimeframeFiltering() {
        val cal = java.util.Calendar.getInstance()
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val activities = (50 downTo 1).map { daysAgo ->
            cal.time = java.util.Date()
            cal.add(java.util.Calendar.DAY_OF_YEAR, -daysAgo)
            val dStr = sdf.format(cal.time)
            DailyActivity(
                id = "act_$dStr",
                userId = "test_user",
                date = dStr,
                steps = 7500
            )
        }

        val result7 = MotionDnaEngine.calculateMotionDna(
            activities = activities,
            todayActivity = null,
            liveSteps = 8000,
            stepLogs = emptyList(),
            completedActivities = emptyList(),
            userProfile = userProfile,
            streakInfo = StreakInfo(10, 10, true),
            timeframeDays = 7
        )

        val result30 = MotionDnaEngine.calculateMotionDna(
            activities = activities,
            todayActivity = null,
            liveSteps = 8000,
            stepLogs = emptyList(),
            completedActivities = emptyList(),
            userProfile = userProfile,
            streakInfo = StreakInfo(10, 10, true),
            timeframeDays = 30
        )

        assertEquals(7, result7.dataDaysCount)
        assertEquals(30, result30.dataDaysCount)
    }
}
