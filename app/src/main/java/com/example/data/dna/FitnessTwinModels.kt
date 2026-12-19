package com.example.data.dna

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberAccentMint
import com.example.ui.theme.CyberPinkGlow
import com.example.ui.theme.CyberPrimaryCyan
import com.example.ui.theme.CyberSecondaryViolet
import com.example.ui.theme.CyberWarning
import com.example.ui.theme.MotionOrange

/**
 * Activity level classification based on real daily step and active duration metrics.
 */
enum class ActivityLevel(val title: String, val description: String, val color: Color) {
    LOW("Low", "Light daily movement activity", CyberWarning),
    MODERATE("Moderate", "Steady baseline movement", CyberPrimaryCyan),
    HIGH("High", "Active daily motion volume", CyberAccentMint),
    VERY_HIGH("Very High", "Exceptional high-volume movement", CyberPinkGlow),
    INSUFFICIENT_DATA("Developing", "Keep tracking to establish baseline", CyberSecondaryViolet)
}

/**
 * Walking Pattern analysis based on day-to-day variance and trajectory.
 */
enum class WalkingPattern(val title: String, val symbol: String, val description: String, val color: Color) {
    STABLE("Stable", "➡️", "Consistent day-to-day cadence and stride volume", CyberPrimaryCyan),
    IMPROVING("Improving", "↗️", "Positive upward trajectory in daily movement", CyberAccentMint),
    DECLINING("Declining", "↘️", "Activity volume is trending downward recently", CyberWarning),
    VARIABLE("Variable", "〰️", "Fluctuating movement patterns across days", CyberSecondaryViolet),
    INSUFFICIENT_DATA("Developing", "⏳", "Requires at least 3 active days to classify", Color.Gray)
}

/**
 * Weekly trend classification comparing the current 7 days against the prior 7 days.
 */
enum class WeeklyTrendType(val label: String, val color: Color) {
    INCREASED("Increased", CyberAccentMint),
    DECREASED("Decreased", CyberWarning),
    STABLE("Stable", CyberPrimaryCyan),
    INSUFFICIENT_DATA("Baseline", CyberSecondaryViolet)
}

/**
 * Personal Movement Type classified strictly from historical activity data.
 */
enum class MovementType(
    val title: String,
    val emoji: String,
    val description: String,
    val color: Color
) {
    CONSISTENT_MOVER(
        title = "Consistent Mover",
        emoji = "🎯",
        description = "Maintains uniform cadence and disciplined step counts across weekdays and weekends.",
        color = CyberPrimaryCyan
    ),
    ACTIVE_EXPLORER(
        title = "Active Explorer",
        emoji = "🧭",
        description = "Engages in varied movement distances, outdoor tracks, and multiple activity types.",
        color = CyberSecondaryViolet
    ),
    GOAL_CHASER(
        title = "Goal Chaser",
        emoji = "🏆",
        description = "Consistently hits and exceeds custom daily step goals with high determination.",
        color = MotionOrange
    ),
    WEEKEND_MOVER(
        title = "Weekend Mover",
        emoji = "⚡",
        description = "Stores high activity volume for weekends while maintaining a light weekday baseline.",
        color = CyberPinkGlow
    ),
    STEADY_WALKER(
        title = "Steady Walker",
        emoji = "🚶",
        description = "Reliable, regular pace and steady baseline walking throughout the week.",
        color = CyberAccentMint
    ),
    IMPROVING_MOVER(
        title = "Improving Mover",
        emoji = "📈",
        description = "Displays strong upward momentum with increasing activity volume week-over-week.",
        color = CyberAccentMint
    ),
    HIGHLY_ACTIVE(
        title = "Highly Active",
        emoji = "🔥",
        description = "Consistently achieves 10,000+ daily steps and high active endurance minutes.",
        color = CyberPinkGlow
    ),
    DEVELOPING(
        title = "Developing Profile",
        emoji = "🌱",
        description = "Your movement profile is still developing. Keep moving with MotionIQ to unlock your classification.",
        color = CyberSecondaryViolet
    )
}

/**
 * Personal strength identified strictly from real data.
 */
data class StrengthItem(
    val icon: String,
    val title: String,
    val description: String
)

/**
 * Constructive area to improve identified from real activity data.
 */
data class AreaToImproveItem(
    val icon: String,
    val title: String,
    val description: String
)

/**
 * Evolution comparison between two historical timeframes (7, 30, or 90 days).
 */
data class EvolutionComparison(
    val periodDays: Int,
    val periodLabel: String,
    val pastAvgSteps: Int,
    val currentAvgSteps: Int,
    val stepChangePercent: Int,
    val pastConsistency: Int,
    val currentConsistency: Int,
    val consistencyChangePercent: Int,
    val pastActiveDays: Int,
    val currentActiveDays: Int,
    val activeDaysChange: Int,
    val pastGoalCompletionRate: Int,
    val currentGoalCompletionRate: Int,
    val headlineSummary: String
)

/**
 * Daily evolution status indicating if today's activity changed the twin's score or baseline.
 */
data class DailyEvolutionStatus(
    val evolvedToday: Boolean,
    val headline: String,
    val detail: String,
    val todayScore: Int,
    val baselineScore: Int,
    val scoreDelta: Int
)

/**
 * Chronological timeline period item.
 */
data class MotionDnaTimelineItem(
    val periodLabel: String,
    val dateRange: String,
    val totalSteps: Int,
    val avgDailySteps: Int,
    val consistencyPercent: Int,
    val activityLevel: ActivityLevel,
    val goalAchievedDays: Int,
    val totalDays: Int
)

/**
 * Detailed breakdown of the Digital Fitness Twin Score (0-100).
 */
data class MotionDnaBreakdown(
    val activityConsistencyScore: Int, // max 25
    val stepConsistencyScore: Int,     // max 25
    val goalCompletionScore: Int,      // max 20
    val movementTrendScore: Int,       // max 10
    val activeDaysScore: Int,          // max 10
    val streakBonusScore: Int          // max 10
)

/**
 * Complete Digital Fitness Twin profile result object.
 */
data class FitnessTwinProfile(
    val score: Int = 0,
    val movementScore: Int = 0,
    val activityLevel: ActivityLevel = ActivityLevel.INSUFFICIENT_DATA,
    val consistencyPercent: Int = 0,
    val movementConsistencyPercent: Int = 0,
    val walkingPattern: WalkingPattern = WalkingPattern.INSUFFICIENT_DATA,
    val streakDays: Int = 0,
    val progressTrend: String = "Developing",
    val performanceRate: Int = 0,
    val movementType: MovementType = MovementType.DEVELOPING,
    val strengths: List<StrengthItem> = emptyList(),
    val areasToImprove: List<AreaToImproveItem> = emptyList(),
    val evolution7d: EvolutionComparison? = null,
    val evolution30d: EvolutionComparison? = null,
    val evolution90d: EvolutionComparison? = null,
    val dailyEvolution: DailyEvolutionStatus = DailyEvolutionStatus(false, "", "", 0, 0, 0),
    val activeHoursText: String = "Active-hour data unavailable",
    val activeHoursDetails: String = "",
    val weeklyTrend: WeeklyTrendType = WeeklyTrendType.INSUFFICIENT_DATA,
    val weeklyChangePercent: Int = 0,
    val hasEnoughData: Boolean = false,
    val dataDaysCount: Int = 0,
    val requiredDaysCount: Int = 7,
    val personalInsight: String = "",
    val timelineData: List<MotionDnaTimelineItem> = emptyList(),
    val breakdown: MotionDnaBreakdown = MotionDnaBreakdown(0, 0, 0, 0, 0, 0),
    val averageDailySteps: Int = 0,
    val totalTrackedSteps: Int = 0,
    val todaySteps: Int = 0,
    val stepGoal: Int = 8000,
    val bestStepCount: Int = 0,
    val peakActiveHour: Int? = null
) {
    val walkingConsistencyPercent: Int get() = consistencyPercent
    val isGoalAchieved: Boolean get() = stepGoal > 0 && todaySteps >= stepGoal
    val goalCompletionPercent: Int get() = if (stepGoal > 0) ((todaySteps.toFloat() / stepGoal) * 100).toInt() else 0
}

// Backwards-compatible alias for existing references
typealias MotionDnaResult = FitnessTwinProfile
