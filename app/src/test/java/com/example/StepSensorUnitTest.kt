package com.example

import com.example.data.sensor.StepDetectionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Unit tests verifying MotionIQ hardware step-counting logic,
 * baseline tracking, daily reset, duplicate prevention, and sensor validation.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StepSensorUnitTest {

    @Test
    fun test1_FirstSensorEvent_EstablishesBaseline_ZeroDisplayedSteps() {
        val engine = StepDetectionEngine()
        val now = 1000L
        engine.initializeBaseline("2026-08-31", "2026-08-31", -1f, 0, -1f, 0)

        // Device hardware step counter has 15,000 steps accumulated since boot
        val stepped = engine.processHardwareStepCounter(15000f, now)

        assertFalse("First event should establish baseline and not increment", stepped)
        assertEquals("Displayed steps must be 0 on first baseline initialization", 0, engine.todaySteps)
        assertEquals("Baseline should be set to 15,000", 15000f, engine.sensorBaseline, 0.01f)
    }

    @Test
    fun test2_Plus1Step_IncrementByExactly1() {
        val engine = StepDetectionEngine()
        val now = 1000L
        engine.initializeBaseline("2026-08-31", "2026-08-31", -1f, 0, -1f, 0)
        engine.processHardwareStepCounter(1000f, now)

        val stepped = engine.processHardwareStepCounter(1001f, now + 500)
        assertTrue(stepped)
        assertEquals("Step count should be exactly 1", 1, engine.todaySteps)
    }

    @Test
    fun test3_Plus2Steps_IncrementByExactly2() {
        val engine = StepDetectionEngine()
        val now = 1000L
        engine.initializeBaseline("2026-08-31", "2026-08-31", -1f, 0, -1f, 0)
        engine.processHardwareStepCounter(1000f, now)

        val stepped = engine.processHardwareStepCounter(1003f, now + 1000)
        assertTrue(stepped)
        assertEquals("Step count should be exactly 3", 3, engine.todaySteps)
    }

    @Test
    fun test4_MultipleSteps_ExactCount() {
        val engine = StepDetectionEngine()
        var now = 1000L
        engine.initializeBaseline("2026-08-31", "2026-08-31", -1f, 0, -1f, 0)
        engine.processHardwareStepCounter(5000f, now)

        // Simulate 50 physical steps
        for (i in 1..50) {
            now += 400L
            engine.processHardwareStepCounter(5000f + i, now)
        }

        assertEquals("50 walking steps must yield exactly 50 detected steps", 50, engine.todaySteps)
    }

    @Test
    fun test5_DuplicateCallback_IgnoredWithoutDoubleCounting() {
        val engine = StepDetectionEngine()
        val now = 1000L
        engine.initializeBaseline("2026-08-31", "2026-08-31", -1f, 0, -1f, 0)
        engine.processHardwareStepCounter(2000f, now)
        engine.processHardwareStepCounter(2010f, now + 1000)
        assertEquals(10, engine.todaySteps)

        // Duplicate callbacks with exact same sensor value
        val dup1 = engine.processHardwareStepCounter(2010f, now + 1050)
        val dup2 = engine.processHardwareStepCounter(2010f, now + 1100)
        val dup3 = engine.processHardwareStepCounter(2010f, now + 1150)

        assertFalse(dup1)
        assertFalse(dup2)
        assertFalse(dup3)
        assertEquals("Duplicate events must NOT double-count steps", 10, engine.todaySteps)
    }

    @Test
    fun test6_AppRestart_RestoresBaselineAndStepsCorrectly() {
        val engine = StepDetectionEngine()
        val now = 1000L
        engine.initializeBaseline("2026-08-31", "2026-08-31", -1f, 0, -1f, 0)
        engine.processHardwareStepCounter(10000f, now)
        engine.processHardwareStepCounter(10350f, now + 5000)
        assertEquals(350, engine.todaySteps)

        // App is killed and restarted on same date
        val restartedEngine = StepDetectionEngine()
        restartedEngine.initializeBaseline(
            todayDate = "2026-08-31",
            savedDate = "2026-08-31",
            savedBaseline = 10000f,
            savedBaseOffset = 0,
            savedLastRaw = 10350f,
            savedSteps = 350
        )

        assertEquals("Restored steps must match 350", 350, restartedEngine.todaySteps)

        // Subsequent walk continues
        restartedEngine.processHardwareStepCounter(10400f, now + 10000)
        assertEquals("Steps should smoothly increment to 400", 400, restartedEngine.todaySteps)
    }

    @Test
    fun test7_MidnightRollover_ResetsStepsToZeroAndUpdatesBaseline() {
        val engine = StepDetectionEngine()
        val now = 1000L
        engine.initializeBaseline("2026-08-31", "2026-08-31", -1f, 0, -1f, 0)
        engine.processHardwareStepCounter(8000f, now)
        engine.processHardwareStepCounter(14500f, now + 5000)
        assertEquals(6500, engine.todaySteps)

        // Midnight arrives
        val rolledOver = engine.handleDateRollover("2026-09-01")
        assertTrue("Date rollover must trigger", rolledOver)
        assertEquals("Today's steps must start from 0 after midnight", 0, engine.todaySteps)
        assertEquals("Baseline must equal last raw value 14,500", 14500f, engine.sensorBaseline, 0.01f)

        // Next morning walk: 120 steps
        engine.processHardwareStepCounter(14620f, now + 10000)
        assertEquals("Next morning steps must be 120", 120, engine.todaySteps)
    }

    @Test
    fun test8_ManualReset_SetsStepsToZeroAndBaselineToCurrentRawSensor() {
        val engine = StepDetectionEngine()
        val now = 1000L
        engine.initializeBaseline("2026-08-31", "2026-08-31", -1f, 0, -1f, 0)
        engine.processHardwareStepCounter(15230f, now)
        engine.processHardwareStepCounter(18680f, now + 5000)
        assertEquals(3450, engine.todaySteps)

        // User taps Reset Today's Steps
        engine.manualReset()
        assertEquals("Steps must be 0 immediately after reset", 0, engine.todaySteps)
        assertEquals("Baseline must equal current sensor total 18680", 18680f, engine.sensorBaseline, 0.01f)

        // Next sensor event is +1 step
        engine.processHardwareStepCounter(18681f, now + 6000)
        assertEquals("Next sensor step must be exactly 1", 1, engine.todaySteps)
    }

    @Test
    fun test9_MidDayDeviceReboot_PreservesPriorSteps() {
        val engine = StepDetectionEngine()
        val now = 1000L
        engine.initializeBaseline("2026-08-31", "2026-08-31", -1f, 0, -1f, 0)
        engine.processHardwareStepCounter(45000f, now)
        engine.processHardwareStepCounter(46200f, now + 3000)
        assertEquals(1200, engine.todaySteps)

        // Device reboots: raw counter resets to 8 steps
        engine.processHardwareStepCounter(8f, now + 10000)
        assertEquals("Reboot must preserve prior 1200 steps", 1200, engine.todaySteps)
        assertEquals("New baseline must be 8f", 8f, engine.sensorBaseline, 0.01f)

        // User walks 30 steps after reboot (raw: 8 -> 38)
        engine.processHardwareStepCounter(38f, now + 15000)
        assertEquals("1200 + 30 post-reboot steps must equal 1230", 1230, engine.todaySteps)
    }

    @Test
    fun test10_StepDetectorFallback_WhenStepCounterUnavailable() {
        val engine = StepDetectionEngine()
        var now = 1000L

        // Step detector triggers one by one
        for (i in 1..15) {
            now += 300L
            val stepped = engine.processHardwareStepDetector(now)
            assertTrue(stepped)
        }

        assertEquals("Fallback step detector must count 15 steps", 15, engine.todaySteps)
        assertEquals("Source must be STEP_DETECTOR", "STEP_DETECTOR", engine.activeSensorSource)
    }

    @Test
    fun test11_UnreasonableLargeSensorJump_Rejected() {
        val engine = StepDetectionEngine()
        val now = 1000L
        engine.initializeBaseline("2026-08-31", "2026-08-31", -1f, 0, -1f, 0)
        engine.processHardwareStepCounter(5000f, now)
        engine.processHardwareStepCounter(5020f, now + 1000)
        assertEquals(20, engine.todaySteps)

        // Sensor glitch: sudden jump of 100,000 steps
        val glitch = engine.processHardwareStepCounter(105020f, now + 1500)
        assertFalse("Unreasonable delta jump must be rejected", glitch)
        assertEquals("Steps should remain at 20", 20, engine.todaySteps)
    }

    @Test
    fun test12_NegativeDelta_HandledSafely() {
        val engine = StepDetectionEngine()
        val now = 1000L
        engine.initializeBaseline("2026-08-31", "2026-08-31", -1f, 0, -1f, 0)
        engine.processHardwareStepCounter(5000f, now)

        val invalidNegative = engine.processHardwareStepCounter(-50f, now + 500)
        assertFalse(invalidNegative)
        assertEquals("Negative sensor values must be rejected", 0, engine.todaySteps)
    }
}
