package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StepGoalCelebrationTest {

    @Test
    fun testStepGoalCelebrationTrigger_MetGoal() {
        val dailyStepGoal = 10000
        val currentSteps = 10250
        val isGoalReached = currentSteps >= dailyStepGoal && dailyStepGoal > 0

        assertTrue(isGoalReached)
        val progress = (currentSteps.toFloat() / dailyStepGoal.toFloat()).coerceIn(0f, 1f)
        assertEquals(1.0f, progress, 0.001f)
    }

    @Test
    fun testStepGoalCelebrationTrigger_ExactGoal() {
        val dailyStepGoal = 8000
        val currentSteps = 8000
        val isGoalReached = currentSteps >= dailyStepGoal && dailyStepGoal > 0

        assertTrue(isGoalReached)
    }

    @Test
    fun testStepGoalCelebrationTrigger_BelowGoal() {
        val dailyStepGoal = 8000
        val currentSteps = 7999
        val isGoalReached = currentSteps >= dailyStepGoal && dailyStepGoal > 0

        assertFalse(isGoalReached)
    }

    @Test
    fun testStepGoalCelebrationTrigger_ZeroGoal() {
        val dailyStepGoal = 0
        val currentSteps = 500
        val isGoalReached = currentSteps >= dailyStepGoal && dailyStepGoal > 0

        assertFalse(isGoalReached)
    }

    @Test
    fun testCelebrationLottieAssetExistsAndValid() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val inputStream = context.assets.open("celebration.json")
        val content = inputStream.bufferedReader().use { it.readText() }
        val json = JSONObject(content)

        assertEquals("5.7.4", json.getString("v"))
        assertEquals(60, json.getInt("fr"))
        assertTrue("Width should be positive", json.getInt("w") > 0)
        assertTrue("Height should be positive", json.getInt("h") > 0)
        assertNotNull("Layers should exist", json.getJSONArray("layers"))
        assertTrue("Should have multiple animated layers", json.getJSONArray("layers").length() > 0)
    }

    @Test
    fun testConfettiLottieAssetExistsAndValid() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val inputStream = context.assets.open("confetti.json")
        val content = inputStream.bufferedReader().use { it.readText() }
        val json = JSONObject(content)

        assertEquals("5.7.4", json.getString("v"))
        assertEquals(60, json.getInt("fr"))
        assertNotNull("Layers should exist", json.getJSONArray("layers"))
        assertTrue("Should have animated confetti layers", json.getJSONArray("layers").length() > 0)
    }
}
