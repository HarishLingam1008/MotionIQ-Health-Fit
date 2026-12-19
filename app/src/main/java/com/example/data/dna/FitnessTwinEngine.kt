package com.example.data.dna

import com.example.data.local.CompletedActivity
import com.example.data.local.DailyActivity
import com.example.data.local.StepLog
import com.example.data.local.UserProfile
import com.example.data.model.StreakInfo
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Pure deterministic calculation engine for the Digital Fitness Twin 👤🧬.
 * Operates strictly on real recorded daily activities, timestamped step logs, and user goals.
 *
 * FORMULA SPECIFICATION:
 * Fitness Twin Score (0..100) =
 *   (Walking Consistency % * 0.25)
 *   + (Goal Completion Rate % * 0.25)
 *   + (Active Days Ratio % * 0.20)
 *   + (Movement Trend Score * 0.15)
 *   + (Streak Bonus Score * 0.15)
 */
object FitnessTwinEngine {

    private val isoSdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val monthDaySdf = SimpleDateFormat("MMM d", Locale.getDefault())

    fun getTodayDateString(): String = isoSdf.format(Date())

    /**
     * Merges today's live steps with historical activities into a single authoritative list.
     */
    fun getEffectiveDailyActivities(
        allActivities: List<DailyActivity>,
        todayActivity: DailyActivity?,
        liveSteps: Int,
        userProfile: UserProfile
    ): List<DailyActivity> {
        val todayStr = getTodayDateString()
        val activityMap = allActivities.associateBy { it.date }.toMutableMap()

        val strideMeters = if (userProfile.strideLengthMeters > 0) userProfile.strideLengthMeters else 0.75
        val weightKg = if (userProfile.weightKg > 0) userProfile.weightKg else 70.0

        val existingToday = activityMap[todayStr] ?: todayActivity
        val currentSteps = max(liveSteps, existingToday?.steps ?: 0)
        val currentWater = existingToday?.waterIntakeMl ?: 0
        val currentActiveMins = max(existingToday?.activeMinutes ?: 0, (currentSteps / 100))
        val currentDistMeters = max(existingToday?.distanceMeters ?: 0.0, currentSteps * strideMeters)
        val currentCalories = max(existingToday?.calories ?: 0.0, (currentDistMeters / 1000.0) * weightKg * 0.75)

        activityMap[todayStr] = DailyActivity(
            id = "${userProfile.id}_$todayStr",
            userId = userProfile.id,
            date = todayStr,
            steps = currentSteps,
            calories = currentCalories,
            distanceMeters = currentDistMeters,
            activeMinutes = currentActiveMins,
            waterIntakeMl = currentWater
        )

        return activityMap.values.sortedBy { it.date }
    }

    /**
     * Primary entry point: Calculates all Digital Fitness Twin metrics from real history.
     */
    fun calculateFitnessTwin(
        activities: List<DailyActivity>,
        todayActivity: DailyActivity?,
        liveSteps: Int,
        stepLogs: List<StepLog>,
        completedActivities: List<CompletedActivity>,
        userProfile: UserProfile,
        streakInfo: StreakInfo,
        timeframeDays: Int = 30
    ): FitnessTwinProfile {
        val effectiveActivities = getEffectiveDailyActivities(activities, todayActivity, liveSteps, userProfile)
        val totalTrackedDays = effectiveActivities.size
        val hasHistory = totalTrackedDays > 0 && effectiveActivities.any { it.steps > 0 }
        val targetStepGoal = userProfile.dailyStepGoal.coerceAtLeast(1000)
        val todaySteps = max(liveSteps, todayActivity?.steps ?: 0)

        if (!hasHistory) {
            return FitnessTwinProfile(
                score = 0,
                movementScore = 0,
                activityLevel = ActivityLevel.INSUFFICIENT_DATA,
                consistencyPercent = 0,
                movementConsistencyPercent = 0,
                walkingPattern = WalkingPattern.INSUFFICIENT_DATA,
                streakDays = streakInfo.currentStreakDays,
                progressTrend = "Developing",
                performanceRate = 0,
                movementType = MovementType.DEVELOPING,
                strengths = emptyList(),
                areasToImprove = listOf(
                    AreaToImproveItem(
                        icon = "🌱",
                        title = "Developing Profile",
                        description = "More activity history is needed to identify improvement areas."
                    )
                ),
                evolution7d = null,
                evolution30d = null,
                evolution90d = null,
                dailyEvolution = DailyEvolutionStatus(
                    evolvedToday = false,
                    headline = "Profile Initializing",
                    detail = "Take your first steps today with MotionIQ to initialize your Digital Fitness Twin.",
                    todayScore = 0,
                    baselineScore = 0,
                    scoreDelta = 0
                ),
                activeHoursText = "Active-hour data unavailable",
                activeHoursDetails = "No timestamped activity recorded yet",
                weeklyTrend = WeeklyTrendType.INSUFFICIENT_DATA,
                weeklyChangePercent = 0,
                hasEnoughData = false,
                dataDaysCount = totalTrackedDays,
                requiredDaysCount = 7,
                personalInsight = "Your Fitness Twin is still developing. Keep moving and using MotionIQ to build your personal movement profile.",
                timelineData = emptyList(),
                breakdown = MotionDnaBreakdown(0, 0, 0, 0, 0, 0),
                averageDailySteps = 0,
                totalTrackedSteps = 0,
                todaySteps = todaySteps,
                stepGoal = targetStepGoal,
                bestStepCount = 0,
                peakActiveHour = null
            )
        }

        // Active window for selected timeframe
        val window = effectiveActivities.takeLast(timeframeDays)

        // 1. Walking & Movement Consistency
        val walkingConsistency = calculateWalkingConsistency(window, targetStepGoal)
        val movementConsistency = calculateMovementConsistency(window)

        // 2. Activity Level Classification
        val activityLevel = calculateActivityLevel(window)

        // 3. Walking Pattern Analysis
        val walkingPattern = calculateWalkingPattern(window)

        // 4. Active Hours Analysis
        val (activeHoursText, activeHoursDetails, peakHour) = calculateActiveHours(stepLogs, completedActivities)

        // 5. Weekly Movement Trend (Current 7 days vs previous 7 days)
        val (weeklyTrend, weeklyChangePercent) = calculateWeeklyTrend(effectiveActivities)

        // 6. Fitness Twin Score Breakdown (0-100 total)
        val breakdown = calculateScoreBreakdown(
            walkingConsistency = walkingConsistency,
            movementConsistency = movementConsistency,
            window = window,
            targetStepGoal = targetStepGoal,
            weeklyTrend = weeklyTrend,
            streakDays = streakInfo.currentStreakDays
        )

        val totalScore = (
            breakdown.activityConsistencyScore +
            breakdown.stepConsistencyScore +
            breakdown.goalCompletionScore +
            breakdown.movementTrendScore +
            breakdown.activeDaysScore +
            breakdown.streakBonusScore
        ).coerceIn(0, 100)

        // 7. Movement Type Classification
        val movementType = classifyMovementType(
            effectiveActivities = effectiveActivities,
            window = window,
            walkingConsistency = walkingConsistency,
            targetStepGoal = targetStepGoal,
            completedActivities = completedActivities,
            weeklyTrend = weeklyTrend,
            weeklyChangePercent = weeklyChangePercent
        )

        // 8. Personal Strengths (Strictly from real data)
        val strengths = identifyPersonalStrengths(
            effectiveActivities = effectiveActivities,
            window = window,
            walkingConsistency = walkingConsistency,
            targetStepGoal = targetStepGoal,
            streakInfo = streakInfo,
            weeklyTrend = weeklyTrend,
            userProfile = userProfile
        )

        // 9. Areas to Improve (Strictly from real data)
        val areasToImprove = identifyAreasToImprove(
            effectiveActivities = effectiveActivities,
            window = window,
            walkingConsistency = walkingConsistency,
            targetStepGoal = targetStepGoal,
            weeklyTrend = weeklyTrend,
            weeklyChangePercent = weeklyChangePercent,
            userProfile = userProfile,
            hasEnoughData = totalTrackedDays >= 3
        )

        // 10. Evolutions: 7d, 30d, 90d comparisons
        val evolution7d = calculateEvolutionComparison(effectiveActivities, 7, targetStepGoal)
        val evolution30d = calculateEvolutionComparison(effectiveActivities, 30, targetStepGoal)
        val evolution90d = calculateEvolutionComparison(effectiveActivities, 90, targetStepGoal)

        // 11. Daily Evolution Status (Did today's activity change the score from yesterday baseline?)
        val dailyEvolution = calculateDailyEvolution(
            effectiveActivities = effectiveActivities,
            todaySteps = todaySteps,
            targetStepGoal = targetStepGoal,
            currentTotalScore = totalScore,
            streakDays = streakInfo.currentStreakDays
        )

        // 12. Timeline Data
        val timelineData = generateTimeline(effectiveActivities, targetStepGoal, timeframeDays)

        val avgSteps = if (window.isNotEmpty()) (window.sumOf { it.steps } / window.size) else 0
        val totalSteps = effectiveActivities.sumOf { it.steps }
        val bestSteps = effectiveActivities.maxOfOrNull { it.steps } ?: 0
        val goalMetDaysCount = window.count { it.steps >= (targetStepGoal * 0.8) }
        val performanceRate = if (window.isNotEmpty()) ((goalMetDaysCount.toDouble() / window.size) * 100).roundToInt().coerceIn(0, 100) else 0

        val progressTrend = when (weeklyTrend) {
            WeeklyTrendType.INCREASED -> "Improving"
            WeeklyTrendType.DECREASED -> "Declining"
            WeeklyTrendType.STABLE -> "Stable"
            WeeklyTrendType.INSUFFICIENT_DATA -> "Baseline"
        }

        val hasEnoughData = totalTrackedDays >= 7

        val personalInsight = generatePersonalInsight(
            hasEnoughData = totalTrackedDays >= 3,
            walkingConsistency = walkingConsistency,
            walkingPattern = walkingPattern,
            weeklyTrend = weeklyTrend,
            weeklyChangePercent = weeklyChangePercent,
            streakDays = streakInfo.currentStreakDays,
            activeHoursText = activeHoursText,
            activityLevel = activityLevel,
            dataDaysCount = totalTrackedDays
        )

        val movementScore = ((walkingConsistency * 0.5) + (movementConsistency * 0.5)).roundToInt().coerceIn(0, 100)

        return FitnessTwinProfile(
            score = totalScore,
            movementScore = movementScore,
            activityLevel = activityLevel,
            consistencyPercent = walkingConsistency,
            movementConsistencyPercent = movementConsistency,
            walkingPattern = walkingPattern,
            streakDays = streakInfo.currentStreakDays,
            progressTrend = progressTrend,
            performanceRate = performanceRate,
            movementType = movementType,
            strengths = strengths,
            areasToImprove = areasToImprove,
            evolution7d = evolution7d,
            evolution30d = evolution30d,
            evolution90d = evolution90d,
            dailyEvolution = dailyEvolution,
            activeHoursText = activeHoursText,
            activeHoursDetails = activeHoursDetails,
            weeklyTrend = weeklyTrend,
            weeklyChangePercent = weeklyChangePercent,
            hasEnoughData = hasEnoughData,
            dataDaysCount = minOf(totalTrackedDays, timeframeDays),
            requiredDaysCount = 7,
            personalInsight = personalInsight,
            timelineData = timelineData,
            breakdown = breakdown,
            averageDailySteps = avgSteps,
            totalTrackedSteps = totalSteps,
            todaySteps = todaySteps,
            stepGoal = targetStepGoal,
            bestStepCount = bestSteps,
            peakActiveHour = peakHour
        )
    }

    /**
     * Movement Type Classifier based purely on real historical activity.
     */
    fun classifyMovementType(
        effectiveActivities: List<DailyActivity>,
        window: List<DailyActivity>,
        walkingConsistency: Int,
        targetStepGoal: Int,
        completedActivities: List<CompletedActivity>,
        weeklyTrend: WeeklyTrendType,
        weeklyChangePercent: Int
    ): MovementType {
        val activeDays = window.count { it.steps > 0 }
        if (activeDays < 3) {
            return MovementType.DEVELOPING
        }

        val avgSteps = window.map { it.steps }.average()
        val avgActiveMins = window.map { it.activeMinutes }.average()

        // 1. Highly Active: Average steps >= 10,000 or active minutes >= 60
        if (avgSteps >= 10000 || avgActiveMins >= 60) {
            return MovementType.HIGHLY_ACTIVE
        }

        // 2. Weekend Mover vs Weekday Mover: Check if Saturday/Sunday steps are > 35% higher than Mon-Fri
        val cal = Calendar.getInstance()
        val weekendSteps = mutableListOf<Int>()
        val weekdaySteps = mutableListOf<Int>()

        for (act in window) {
            try {
                val d = isoSdf.parse(act.date)
                if (d != null) {
                    cal.time = d
                    val dow = cal.get(Calendar.DAY_OF_WEEK)
                    if (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY) {
                        weekendSteps.add(act.steps)
                    } else {
                        weekdaySteps.add(act.steps)
                    }
                }
            } catch (_: Exception) {}
        }

        if (weekendSteps.isNotEmpty() && weekdaySteps.isNotEmpty()) {
            val weekendAvg = weekendSteps.average()
            val weekdayAvg = weekdaySteps.average()
            if (weekendAvg >= 6000 && weekendAvg > (weekdayAvg * 1.35)) {
                return MovementType.WEEKEND_MOVER
            }
        }

        // 3. Active Explorer: High variety or multiple logged workout activities
        if (completedActivities.size >= 4 || window.any { it.distanceMeters >= 8000 }) {
            return MovementType.ACTIVE_EXPLORER
        }

        // 4. Goal Chaser: Goal achievement rate >= 80% on active days
        val goalAchievedRate = window.count { it.steps >= (targetStepGoal * 0.9) }.toDouble() / window.size
        if (goalAchievedRate >= 0.80) {
            return MovementType.GOAL_CHASER
        }

        // 5. Improving Mover: Step volume increasing by >= 10%
        if (weeklyTrend == WeeklyTrendType.INCREASED && weeklyChangePercent >= 10) {
            return MovementType.IMPROVING_MOVER
        }

        // 6. Consistent Mover: High walking consistency >= 75%
        if (walkingConsistency >= 75) {
            return MovementType.CONSISTENT_MOVER
        }

        // 7. Steady Walker: Regular baseline steps
        return MovementType.STEADY_WALKER
    }

    /**
     * Identify real personal strengths from recorded data.
     */
    fun identifyPersonalStrengths(
        effectiveActivities: List<DailyActivity>,
        window: List<DailyActivity>,
        walkingConsistency: Int,
        targetStepGoal: Int,
        streakInfo: StreakInfo,
        weeklyTrend: WeeklyTrendType,
        userProfile: UserProfile
    ): List<StrengthItem> {
        val strengths = mutableListOf<StrengthItem>()
        if (window.isEmpty()) return strengths

        val totalDays = window.size.toDouble()
        val goalMetDays = window.count { it.steps >= (targetStepGoal * 0.8) }
        val goalRatio = goalMetDays / totalDays

        // Strength 1: Goal Consistency
        if (goalRatio >= 0.65) {
            strengths.add(
                StrengthItem(
                    icon = "🔥",
                    title = "Goal Consistency",
                    description = "Achieved ${ (goalRatio * 100).roundToInt() }% goal completion across your active window."
                )
            )
        }

        // Strength 2: Walking Cadence & Consistency
        if (walkingConsistency >= 70) {
            strengths.add(
                StrengthItem(
                    icon = "🚶",
                    title = "Walking Consistency",
                    description = "Demonstrated $walkingConsistency% day-to-day rhythm stability and cadence."
                )
            )
        }

        // Strength 3: Weekly Momentum / Improvement
        if (weeklyTrend == WeeklyTrendType.INCREASED) {
            strengths.add(
                StrengthItem(
                    icon = "📈",
                    title = "Weekly Improvement",
                    description = "Positive upward trend in total step volume compared to prior week."
                )
            )
        }

        // Strength 4: Streak & Discipline
        if (streakInfo.currentStreakDays >= 3 || streakInfo.longestStreakDays >= 5) {
            val days = max(streakInfo.currentStreakDays, streakInfo.longestStreakDays)
            strengths.add(
                StrengthItem(
                    icon = "🏆",
                    title = "Streak Discipline",
                    description = "Maintained an unbroken $days-day active goal streak with MotionIQ."
                )
            )
        }

        // Strength 5: Peak Records
        val maxSteps = effectiveActivities.maxOfOrNull { it.steps } ?: 0
        if (maxSteps >= 8000) {
            strengths.add(
                StrengthItem(
                    icon = "⭐",
                    title = "Personal Best Record",
                    description = "Reached a high volume of %,d steps in a single day.".format(maxSteps)
                )
            )
        }

        // Strength 6: Hydration Habit
        val waterGoal = if (userProfile.dailyWaterGoalMl > 0) userProfile.dailyWaterGoalMl else 2500
        val hydratedDays = window.count { it.waterIntakeMl >= waterGoal }
        if ((hydratedDays / totalDays) >= 0.5) {
            strengths.add(
                StrengthItem(
                    icon = "💧",
                    title = "Hydration Discipline",
                    description = "Met your daily target water intake on $hydratedDays tracked days."
                )
            )
        }

        return strengths
    }

    /**
     * Identify real areas to improve from recorded data.
     */
    fun identifyAreasToImprove(
        effectiveActivities: List<DailyActivity>,
        window: List<DailyActivity>,
        walkingConsistency: Int,
        targetStepGoal: Int,
        weeklyTrend: WeeklyTrendType,
        weeklyChangePercent: Int,
        userProfile: UserProfile,
        hasEnoughData: Boolean
    ): List<AreaToImproveItem> {
        val areas = mutableListOf<AreaToImproveItem>()
        if (!hasEnoughData || window.size < 3) {
            areas.add(
                AreaToImproveItem(
                    icon = "⏳",
                    title = "Building Movement History",
                    description = "More activity history is needed to identify improvement areas."
                )
            )
            return areas
        }

        // Check 1: Weekend activity drop
        val cal = Calendar.getInstance()
        val weekendSteps = mutableListOf<Int>()
        val weekdaySteps = mutableListOf<Int>()
        for (act in window) {
            try {
                val d = isoSdf.parse(act.date)
                if (d != null) {
                    cal.time = d
                    val dow = cal.get(Calendar.DAY_OF_WEEK)
                    if (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY) {
                        weekendSteps.add(act.steps)
                    } else {
                        weekdaySteps.add(act.steps)
                    }
                }
            } catch (_: Exception) {}
        }
        if (weekendSteps.isNotEmpty() && weekdaySteps.isNotEmpty()) {
            val weekendAvg = weekendSteps.average()
            val weekdayAvg = weekdaySteps.average()
            if (weekdayAvg >= 4000 && weekendAvg < (weekdayAvg * 0.70)) {
                areas.add(
                    AreaToImproveItem(
                        icon = "📅",
                        title = "Weekend Activity Dip",
                        description = "Your weekend activity (%,d avg) is lower than your weekday average (%,d avg).".format(weekendAvg.toInt(), weekdayAvg.toInt())
                    )
                )
            }
        }

        // Check 2: Weekly volume reduction
        if (weeklyTrend == WeeklyTrendType.DECREASED && weeklyChangePercent <= -5) {
            areas.add(
                AreaToImproveItem(
                    icon = "📉",
                    title = "Weekly Volume Drop",
                    description = "Your activity has decreased by ${abs(weeklyChangePercent)}% compared with last week."
                )
            )
        }

        // Check 3: Walking consistency stabilization
        if (walkingConsistency < 60) {
            areas.add(
                AreaToImproveItem(
                    icon = "🚶",
                    title = "Cadence Variability",
                    description = "High variation in daily step counts. Aiming for a 15-minute daily walk will stabilize your baseline."
                )
            )
        }

        // Check 4: Hydration gap
        val waterGoal = if (userProfile.dailyWaterGoalMl > 0) userProfile.dailyWaterGoalMl else 2500
        val hydratedDays = window.count { it.waterIntakeMl >= (waterGoal * 0.7) }
        if (hydratedDays.toDouble() / window.size < 0.3) {
            areas.add(
                AreaToImproveItem(
                    icon = "💧",
                    title = "Hydration Intake",
                    description = "Daily hydration is frequently below your $waterGoal ml target on active days."
                )
            )
        }

        if (areas.isEmpty()) {
            areas.add(
                AreaToImproveItem(
                    icon = "🎯",
                    title = "Maintain Consistent Pace",
                    description = "Your movement patterns are well-balanced. Keep up your daily routine to sustain your score."
                )
            )
        }

        return areas
    }

    /**
     * Compare two historical periods (e.g. 7d, 30d, 90d) from stored records.
     */
    fun calculateEvolutionComparison(
        allActivities: List<DailyActivity>,
        periodDays: Int,
        stepGoal: Int
    ): EvolutionComparison? {
        val sorted = allActivities.sortedBy { it.date }
        if (sorted.isEmpty()) return null

        val currentChunk = sorted.takeLast(periodDays)
        val pastChunk = sorted.dropLast(periodDays).takeLast(periodDays)

        val currentAvg = if (currentChunk.isNotEmpty()) currentChunk.map { it.steps }.average().roundToInt() else 0
        val pastAvg = if (pastChunk.isNotEmpty()) pastChunk.map { it.steps }.average().roundToInt() else 0

        val currentConsistency = calculateWalkingConsistency(currentChunk, stepGoal)
        val pastConsistency = if (pastChunk.isNotEmpty()) calculateWalkingConsistency(pastChunk, stepGoal) else 0

        val currentActiveDays = currentChunk.count { it.steps >= 500 }
        val pastActiveDays = pastChunk.count { it.steps >= 500 }

        val currentGoalCount = currentChunk.count { it.steps >= (stepGoal * 0.8) }
        val pastGoalCount = pastChunk.count { it.steps >= (stepGoal * 0.8) }

        val currentGoalRate = if (currentChunk.isNotEmpty()) ((currentGoalCount.toDouble() / currentChunk.size) * 100).roundToInt() else 0
        val pastGoalRate = if (pastChunk.isNotEmpty()) ((pastGoalCount.toDouble() / pastChunk.size) * 100).roundToInt() else 0

        val stepChangePct = if (pastAvg > 0) {
            (((currentAvg - pastAvg).toDouble() / pastAvg.toDouble()) * 100.0).roundToInt()
        } else if (currentAvg > 0) {
            100
        } else {
            0
        }

        val consistencyChangePct = currentConsistency - pastConsistency
        val activeDaysDiff = currentActiveDays - pastActiveDays

        val periodName = when (periodDays) {
            7 -> "This Week vs Last Week"
            30 -> "30 Days Ago vs Today"
            else -> "$periodDays Days Evolution"
        }

        val headlineSummary = when {
            stepChangePct > 0 -> "Your Fitness Twin became $stepChangePct% more active over this period."
            stepChangePct < 0 -> "Your activity is ${abs(stepChangePct)}% lower over this period."
            else -> "Your movement profile remained stable across this period."
        }

        return EvolutionComparison(
            periodDays = periodDays,
            periodLabel = periodName,
            pastAvgSteps = pastAvg,
            currentAvgSteps = currentAvg,
            stepChangePercent = stepChangePct,
            pastConsistency = pastConsistency,
            currentConsistency = currentConsistency,
            consistencyChangePercent = consistencyChangePct,
            pastActiveDays = pastActiveDays,
            currentActiveDays = currentActiveDays,
            activeDaysChange = activeDaysDiff,
            pastGoalCompletionRate = pastGoalRate,
            currentGoalCompletionRate = currentGoalRate,
            headlineSummary = headlineSummary
        )
    }

    /**
     * Daily evolution detector: Calculates whether today's activity changed the score from yesterday baseline.
     */
    fun calculateDailyEvolution(
        effectiveActivities: List<DailyActivity>,
        todaySteps: Int,
        targetStepGoal: Int,
        currentTotalScore: Int,
        streakDays: Int
    ): DailyEvolutionStatus {
        val historyWithoutToday = effectiveActivities.dropLast(1)
        val baselineScore = if (historyWithoutToday.isNotEmpty()) {
            val pastConsistency = calculateWalkingConsistency(historyWithoutToday, targetStepGoal)
            val pastMovement = calculateMovementConsistency(historyWithoutToday)
            val breakdown = calculateScoreBreakdown(
                walkingConsistency = pastConsistency,
                movementConsistency = pastMovement,
                window = historyWithoutToday,
                targetStepGoal = targetStepGoal,
                weeklyTrend = WeeklyTrendType.STABLE,
                streakDays = max(0, streakDays - 1)
            )
            (breakdown.activityConsistencyScore + breakdown.stepConsistencyScore + breakdown.goalCompletionScore +
             breakdown.movementTrendScore + breakdown.activeDaysScore + breakdown.streakBonusScore).coerceIn(0, 100)
        } else {
            0
        }

        val delta = currentTotalScore - baselineScore
        val evolvedToday = todaySteps > 0 && delta != 0

        val headline = if (evolvedToday) {
            "Your Fitness Twin evolved today."
        } else if (todaySteps > 0) {
            "Your Fitness Twin is synchronized with today's activity."
        } else {
            "Ready for today's movement."
        }

        val detail = if (delta > 0) {
            "+$delta points gained from today's active progress (%,d steps logged).".format(todaySteps)
        } else if (delta < 0) {
            "Score adjusted by $delta points based on updated multi-day window.".format(todaySteps)
        } else {
            "%,d steps logged today towards your daily goal.".format(todaySteps)
        }

        return DailyEvolutionStatus(
            evolvedToday = evolvedToday,
            headline = headline,
            detail = detail,
            todayScore = currentTotalScore,
            baselineScore = baselineScore,
            scoreDelta = delta
        )
    }

    /**
     * Walking Consistency (%):
     * Active days ratio (40%), Goal ratio (35%), Variance stability (25%).
     */
    fun calculateWalkingConsistency(activities: List<DailyActivity>, stepGoal: Int): Int {
        if (activities.isEmpty()) return 0
        if (activities.size == 1) {
            val steps = activities.first().steps
            return if (steps >= 500) {
                ((steps.toDouble() / stepGoal) * 100).roundToInt().coerceIn(20, 100)
            } else {
                ((steps.toDouble() / 500) * 40).roundToInt().coerceIn(0, 40)
            }
        }

        val totalDays = activities.size.toDouble()
        val activeDays = activities.count { it.steps >= 500 }.toDouble()
        val goalMetDays = activities.count { it.steps >= (stepGoal * 0.8) }.toDouble()

        val activeRatio = activeDays / totalDays
        val goalRatio = goalMetDays / totalDays

        val activeStepList = activities.map { it.steps.toDouble() }.filter { it >= 500 }
        val stabilityScore = if (activeStepList.size >= 2) {
            val mean = activeStepList.average()
            val variance = activeStepList.map { (it - mean).pow(2) }.average()
            val stdDev = sqrt(variance)
            val cv = if (mean > 0) stdDev / mean else 1.0
            (max(0.0, 1.0 - (cv / 1.5)) * 100.0)
        } else {
            70.0
        }

        val result = (activeRatio * 40.0 + goalRatio * 35.0 + (stabilityScore / 100.0) * 25.0) * 100.0
        return result.roundToInt().coerceIn(0, 100)
    }

    /**
     * Movement Consistency (%):
     * Evaluates day-to-day active minutes and smooth transition deltas.
     */
    fun calculateMovementConsistency(activities: List<DailyActivity>): Int {
        if (activities.isEmpty()) return 0
        if (activities.size == 1) {
            return if (activities.first().activeMinutes >= 20 || activities.first().steps >= 3000) 80 else 40
        }

        val totalDays = activities.size
        val daysWithActiveMins = activities.count { it.activeMinutes >= 20 || it.steps >= 3000 }
        val activeDurationRatio = daysWithActiveMins.toDouble() / totalDays.toDouble()

        var transitionSmoothnessSum = 0.0
        for (i in 1 until activities.size) {
            val prev = activities[i - 1].steps.toDouble()
            val curr = activities[i].steps.toDouble()
            val maxStep = max(prev, max(curr, 1.0))
            val deltaRatio = abs(curr - prev) / maxStep
            transitionSmoothnessSum += max(0.0, 1.0 - deltaRatio)
        }
        val avgSmoothness = transitionSmoothnessSum / (activities.size - 1)

        val result = (activeDurationRatio * 0.50 + avgSmoothness * 0.50) * 100.0
        return result.roundToInt().coerceIn(0, 100)
    }

    /**
     * Activity level classification.
     */
    fun calculateActivityLevel(activities: List<DailyActivity>): ActivityLevel {
        if (activities.isEmpty() || activities.all { it.steps == 0 }) return ActivityLevel.INSUFFICIENT_DATA
        val avgSteps = activities.map { it.steps }.average()
        val avgActiveMins = activities.map { it.activeMinutes }.average()

        return when {
            avgSteps >= 10000 || avgActiveMins >= 60 -> ActivityLevel.VERY_HIGH
            avgSteps >= 7500 || avgActiveMins >= 45 -> ActivityLevel.HIGH
            avgSteps >= 5000 || avgActiveMins >= 25 -> ActivityLevel.MODERATE
            else -> ActivityLevel.LOW
        }
    }

    /**
     * Walking pattern classification.
     */
    fun calculateWalkingPattern(activities: List<DailyActivity>): WalkingPattern {
        if (activities.size < 3) return WalkingPattern.INSUFFICIENT_DATA

        val half = activities.size / 2
        val firstHalf = activities.take(half)
        val secondHalf = activities.takeLast(half)

        val avgFirst = if (firstHalf.isNotEmpty()) firstHalf.map { it.steps }.average() else 0.0
        val avgSecond = if (secondHalf.isNotEmpty()) secondHalf.map { it.steps }.average() else 0.0

        if (avgFirst > 0) {
            val deltaPct = (avgSecond - avgFirst) / avgFirst
            if (deltaPct >= 0.12) return WalkingPattern.IMPROVING
            if (deltaPct <= -0.12) return WalkingPattern.DECLINING
        } else if (avgSecond > 500) {
            return WalkingPattern.IMPROVING
        }

        val allSteps = activities.map { it.steps.toDouble() }
        val mean = allSteps.average()
        if (mean > 0) {
            val variance = allSteps.map { (it - mean).pow(2) }.average()
            val stdDev = sqrt(variance)
            val cv = stdDev / mean
            if (cv < 0.28) return WalkingPattern.STABLE
        }

        return WalkingPattern.VARIABLE
    }

    /**
     * Hourly distribution analysis.
     */
    fun calculateActiveHours(
        stepLogs: List<StepLog>,
        completedActivities: List<CompletedActivity>
    ): Triple<String, String, Int?> {
        val hourlyBuckets = IntArray(24) { 0 }

        for (log in stepLogs) {
            val h = log.hour.coerceIn(0, 23)
            hourlyBuckets[h] += log.stepCount
        }

        val cal = Calendar.getInstance()
        for (workout in completedActivities) {
            if (workout.timestamp > 0) {
                cal.timeInMillis = workout.timestamp
                val h = cal.get(Calendar.HOUR_OF_DAY).coerceIn(0, 23)
                val estimatedSteps = workout.steps ?: ((workout.durationSeconds / 60) * 100).toInt()
                hourlyBuckets[h] += estimatedSteps
            }
        }

        val totalLoggedSteps = hourlyBuckets.sum()
        if (totalLoggedSteps <= 0) {
            return Triple("Active-hour data unavailable", "Keep app running during walks to record hourly patterns", null)
        }

        var maxWindowSteps = -1
        var bestStartHour = 6

        for (startH in 0..22 step 2) {
            val windowSteps = hourlyBuckets[startH] + hourlyBuckets[startH + 1]
            if (windowSteps > maxWindowSteps) {
                maxWindowSteps = windowSteps
                bestStartHour = startH
            }
        }

        val endHour = bestStartHour + 2
        val formatStart = formatHour(bestStartHour)
        val formatEnd = formatHour(endHour)
        val activeHoursText = "Most Active: $formatStart – $formatEnd"
        val activeHoursDetails = "%,d steps logged in this window".format(maxWindowSteps)

        return Triple(activeHoursText, activeHoursDetails, bestStartHour)
    }

    private fun formatHour(hour24: Int): String {
        val h = hour24 % 24
        return when {
            h == 0 -> "12 AM"
            h == 12 -> "12 PM"
            h > 12 -> "${h - 12} PM"
            else -> "$h AM"
        }
    }

    /**
     * Weekly Movement Trend calculation:
     * Current 7 days vs previous 7 days.
     */
    fun calculateWeeklyTrend(allActivities: List<DailyActivity>): Pair<WeeklyTrendType, Int> {
        val sorted = allActivities.sortedBy { it.date }
        if (sorted.size < 7) {
            return Pair(WeeklyTrendType.INSUFFICIENT_DATA, 0)
        }

        val currentWeek = sorted.takeLast(7)
        val previousWeek = sorted.dropLast(7).takeLast(7)

        val currentTotal = currentWeek.sumOf { it.steps }
        val previousTotal = previousWeek.sumOf { it.steps }

        if (previousTotal <= 0) {
            return Pair(WeeklyTrendType.INSUFFICIENT_DATA, 0)
        }

        val delta = currentTotal - previousTotal
        val deltaPct = ((delta.toDouble() / previousTotal.toDouble()) * 100.0).roundToInt()

        val trendType = when {
            deltaPct >= 3 -> WeeklyTrendType.INCREASED
            deltaPct <= -3 -> WeeklyTrendType.DECREASED
            else -> WeeklyTrendType.STABLE
        }

        return Pair(trendType, deltaPct)
    }

    /**
     * Fitness Twin Score Breakdown (0..100):
     * - Activity Consistency: 25 pts
     * - Step Consistency: 25 pts
     * - Goal Completion: 20 pts
     * - Movement Trend: 10 pts
     * - Active Days Ratio: 10 pts
     * - Streak Bonus: 10 pts
     */
    fun calculateScoreBreakdown(
        walkingConsistency: Int,
        movementConsistency: Int,
        window: List<DailyActivity>,
        targetStepGoal: Int,
        weeklyTrend: WeeklyTrendType,
        streakDays: Int
    ): MotionDnaBreakdown {
        val totalDays = window.size.coerceAtLeast(1)
        val goalAchievedCount = window.count { it.steps >= (targetStepGoal * 0.8) }
        val activeDaysCount = window.count { it.steps >= 500 }

        val actConsScore = ((walkingConsistency / 100.0) * 25.0).roundToInt().coerceIn(0, 25)
        val stepConsScore = ((movementConsistency / 100.0) * 25.0).roundToInt().coerceIn(0, 25)
        val goalScore = ((goalAchievedCount.toDouble() / totalDays) * 20.0).roundToInt().coerceIn(0, 20)

        val trendScore = when (weeklyTrend) {
            WeeklyTrendType.INCREASED -> 10
            WeeklyTrendType.STABLE -> 8
            WeeklyTrendType.INSUFFICIENT_DATA -> 6
            WeeklyTrendType.DECREASED -> 4
        }

        val activeDaysScore = ((activeDaysCount.toDouble() / totalDays) * 10.0).roundToInt().coerceIn(0, 10)
        val streakBonus = (streakDays * 2).coerceIn(0, 10)

        return MotionDnaBreakdown(
            activityConsistencyScore = actConsScore,
            stepConsistencyScore = stepConsScore,
            goalCompletionScore = goalScore,
            movementTrendScore = trendScore,
            activeDaysScore = activeDaysScore,
            streakBonusScore = streakBonus
        )
    }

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
    ): String {
        if (!hasEnoughData) {
            return "Your Fitness Twin is still developing ($dataDaysCount/7 days tracked) 🧬 Keep moving to unlock your biometric fingerprint."
        }

        return when {
            weeklyTrend == WeeklyTrendType.INCREASED && weeklyChangePercent > 5 ->
                "Your weekly movement surged by +$weeklyChangePercent% compared to last week. Outstanding momentum!"

            weeklyTrend == WeeklyTrendType.DECREASED && weeklyChangePercent < -5 ->
                "Your movement is $weeklyChangePercent% lower than last week. A 15-minute brisk walk today will help close the gap."

            streakDays >= 5 ->
                "Strong $streakDays-day streak! Your Fitness Twin displays remarkable daily discipline."

            walkingPattern == WalkingPattern.IMPROVING ->
                "You are becoming more consistent this week with an upward daily activity trajectory."

            walkingPattern == WalkingPattern.VARIABLE ->
                "Your movement pattern is currently variable — establishing a daily walking habit will stabilize your score."

            walkingConsistency >= 80 ->
                "High walking consistency (${walkingConsistency}%). Your daily cadence shows optimal rhythm."

            !activeHoursText.contains("unavailable", ignoreCase = true) ->
                "You are ${activeHoursText.replace("Most Active:", "most active during")}. Great time for workouts!"

            activityLevel == ActivityLevel.HIGH || activityLevel == ActivityLevel.VERY_HIGH ->
                "High volume movement pattern established across your tracked activity history."

            else ->
                "Consistent daily movement is gradually shaping your Digital Fitness Twin profile."
        }
    }

    fun generateTimeline(
        activities: List<DailyActivity>,
        stepGoal: Int,
        timeframeDays: Int
    ): List<MotionDnaTimelineItem> {
        val sorted = activities.sortedBy { it.date }
        val targetWindow = sorted.takeLast(timeframeDays)
        if (targetWindow.isEmpty()) return emptyList()

        val items = mutableListOf<MotionDnaTimelineItem>()
        val chunkSize = if (timeframeDays <= 7) 1 else 7
        val chunks = targetWindow.chunked(chunkSize)

        for ((index, chunk) in chunks.withIndex()) {
            val totalSteps = chunk.sumOf { it.steps }
            val avgSteps = if (chunk.isNotEmpty()) totalSteps / chunk.size else 0
            val consistency = calculateWalkingConsistency(chunk, stepGoal)
            val level = calculateActivityLevel(chunk)
            val goalDays = chunk.count { it.steps >= (stepGoal * 0.8) }

            val startDate = chunk.firstOrNull()?.date ?: ""
            val endDate = chunk.lastOrNull()?.date ?: ""
            val dateRange = if (startDate == endDate) {
                formatDisplayDate(startDate)
            } else {
                "${formatDisplayDate(startDate)} – ${formatDisplayDate(endDate)}"
            }

            val periodLabel = if (chunkSize == 1) {
                formatDisplayDate(startDate)
            } else {
                "Period ${index + 1}"
            }

            items.add(
                MotionDnaTimelineItem(
                    periodLabel = periodLabel,
                    dateRange = dateRange,
                    totalSteps = totalSteps,
                    avgDailySteps = avgSteps,
                    consistencyPercent = consistency,
                    activityLevel = level,
                    goalAchievedDays = goalDays,
                    totalDays = chunk.size
                )
            )
        }

        return items.reversed()
    }

    private fun formatDisplayDate(isoDate: String): String {
        return try {
            val d = isoSdf.parse(isoDate)
            d?.let { monthDaySdf.format(it) } ?: isoDate
        } catch (e: Exception) {
            isoDate
        }
    }
}
