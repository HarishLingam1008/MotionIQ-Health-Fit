package com.example

import com.example.data.sensor.MovementState
import com.example.data.sensor.SensorFusionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.sin

/**
 * Unit tests for MotionIQ Sensor Fusion multi-sensor activity classification
 * (Stationary, Shaking rejection, Vehicle, Walking, Running).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SensorFusionUnitTest {

    @Test
    fun test1_StationaryPhone_ClassifiedAsStationary() {
        val fusion = SensorFusionEngine()
        var time = 1000L

        // Stationary on desk: Gravity 9.81 on Z, minimal gyro noise
        for (i in 0 until 60) {
            fusion.processGyroscope(0.01f, 0.01f, 0.01f)
            fusion.processMagnetometer(22f, -15f, 40f)
            fusion.processAccelerometer(0.02f, 0.02f, 9.81f, time)
            fusion.updateMotionClassification(time)
            time += 20L
        }

        assertEquals("Stationary device must be classified as STATIONARY", MovementState.STATIONARY, fusion.movementState)
        assertTrue("Movement confidence must be near 0", fusion.motionConfidence.movementConfidence < 0.15f)
        assertEquals("Walking confidence must be 0", 0.0f, fusion.motionConfidence.walkingConfidence, 0.01f)
    }

    @Test
    fun test2_ViolentShaking_Rejected_ClassifiedAsPhoneMovement() {
        val fusion = SensorFusionEngine()
        var time = 1000L

        // Violent shaking: high acceleration spikes and high angular velocity
        for (i in 0 until 30) {
            fusion.processGyroscope(5.2f, 4.8f, 6.1f) // high gyro (> 4.5 rad/s)
            fusion.processAccelerometer(16.5f, -14.2f, 18.0f, time) // violent jolt (> 14 m/s^2)
            fusion.updateMotionClassification(time)
            time += 40L
        }

        assertEquals("Violent shaking must be classified as PHONE_MOVEMENT", MovementState.PHONE_MOVEMENT, fusion.movementState)
        assertTrue("Shakes count must be tracked", fusion.rejectedShakesCount > 0)
    }

    @Test
    fun test3_VehicleRide_ClassifiedAsVehicle() {
        val fusion = SensorFusionEngine()
        var time = 1000L
        val vehicleSpeedKmh = 45f

        // Phone in moving vehicle: GPS speed 45 km/h + minor engine vibration
        for (i in 0 until 50) {
            fusion.processGyroscope(0.2f, 0.15f, 0.1f)
            fusion.processAccelerometer(0.3f, 0.4f, 9.85f, time)
            fusion.updateMotionClassification(time, gpsSpeedKmh = vehicleSpeedKmh)
            time += 20L
        }

        assertEquals("Vehicle speed must classify state as VEHICLE", MovementState.VEHICLE, fusion.movementState)
        assertTrue("Vehicle confidence must be high", fusion.motionConfidence.vehicleConfidence >= 0.9f)
    }

    @Test
    fun test4_NormalWalking_Gait_ClassifiedAsWalking() {
        val fusion = SensorFusionEngine()
        var time = 1000L
        val samplingPeriodMs = 20L // 50 Hz
        val stepDurationMs = 560L // ~107 steps/min normal gait cadence

        // 1. Warm-up
        for (i in 0 until 10) {
            fusion.processAccelerometer(0f, 0f, 9.81f, time)
            time += samplingPeriodMs
        }

        var walkingDetectedDuringActivity = false

        // 2. Simulate 12 steps of human walking sinusoidal vertical acceleration
        for (step in 1..12) {
            val stepStart = time
            while (time - stepStart < stepDurationMs) {
                val phase = ((time - stepStart).toDouble() / stepDurationMs) * 2.0 * Math.PI
                val verticalAccel = (9.81 + 2.8 * sin(phase)).toFloat()
                val forwardAccel = (0.6 * sin(phase + Math.PI / 4)).toFloat()

                fusion.processGyroscope(0.4f, 0.3f, 0.2f)
                fusion.processMagnetometer(20f, -10f, 35f)
                fusion.processAccelerometer(forwardAccel, 0.1f, verticalAccel, time)
                fusion.updateMotionClassification(time)

                if (fusion.movementState == MovementState.WALKING) {
                    walkingDetectedDuringActivity = true
                }

                time += samplingPeriodMs
            }
        }

        assertTrue("Normal walking must classify state as WALKING during gait", walkingDetectedDuringActivity)
    }
}
