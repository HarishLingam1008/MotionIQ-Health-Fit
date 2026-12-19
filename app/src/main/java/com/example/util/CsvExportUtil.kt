package com.example.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.local.CompletedActivity
import com.example.data.local.DailyActivity
import com.example.data.local.GoalAchievement
import com.example.data.local.UserProfile
import com.example.data.model.LevelInfo
import com.example.data.model.StreakInfo
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Utility for exporting user fitness history and gamification/achievement progression into CSV files.
 */
object CsvExportUtil {

    private val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val fileTimestampFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())

    /**
     * Generates a comprehensive CSV string combining user profile summary, level/XP metrics,
     * achievement progression, daily activity logs, and recorded workout sessions.
     */
    fun generateFitnessAndAchievementsCsv(
        userProfile: UserProfile,
        levelInfo: LevelInfo,
        totalXp: Int,
        streakInfo: StreakInfo,
        achievements: List<GoalAchievement>,
        dailyActivities: List<DailyActivity>,
        completedActivities: List<CompletedActivity> = emptyList()
    ): String {
        val sb = StringBuilder()
        val generatedAt = dateTimeFormat.format(Date())

        // 1. Metadata & User Profile Summary
        sb.appendLine("=== MOTIONIQ FITNESS & ACHIEVEMENTS PROGRESSION REPORT ===")
        sb.appendLine("Generated At,$generatedAt")
        sb.appendLine("Athlete Name,${escapeCsv(userProfile.name)}")
        sb.appendLine("Email,${escapeCsv(userProfile.email)}")
        sb.appendLine("Unit System,${userProfile.unitSystem}")
        sb.appendLine("Daily Step Goal,${userProfile.dailyStepGoal}")
        sb.appendLine("Daily Water Goal (ml),${userProfile.dailyWaterGoalMl}")
        sb.appendLine()

        // 2. Level, XP & Streak Progression
        sb.appendLine("=== LEVEL & XP PROGRESSION SUMMARY ===")
        sb.appendLine("Current Level,Level ${levelInfo.levelNumber} - ${escapeCsv(levelInfo.title)}")
        sb.appendLine("Total Earned XP,$totalXp")
        sb.appendLine("Next Level Target XP,${levelInfo.nextLevelTargetXp}")
        sb.appendLine("XP Needed For Next Level,${levelInfo.xpNeededForNextLevel}")
        sb.appendLine("Level Progress Percentage,${"%.1f".format(levelInfo.progressPercentage * 100)}%")
        sb.appendLine("Current Goal Streak (Days),${streakInfo.currentStreakDays}")
        sb.appendLine("Longest Goal Streak (Days),${streakInfo.longestStreakDays}")
        sb.appendLine("Active Streak Today,${if (streakInfo.isStreakActiveToday) "YES" else "NO"}")
        val unlockedCount = achievements.count { it.isUnlocked }
        val totalCount = achievements.size
        sb.appendLine("Unlocked Achievements,$unlockedCount / $totalCount")
        sb.appendLine()

        // 3. Achievement Badges & Milestones Table
        sb.appendLine("=== ACHIEVEMENT BADGES & MILESTONES ===")
        sb.appendLine("Achievement ID,Title,Category,XP Points,Status,Unlocked Date,Description")
        achievements.forEach { ach ->
            val status = if (ach.isUnlocked) "UNLOCKED" else "LOCKED"
            val unlockedDateStr = ach.unlockedTimestamp?.let { dateTimeFormat.format(Date(it)) } ?: "N/A"
            sb.appendLine(
                listOf(
                    escapeCsv(ach.achievementId),
                    escapeCsv(ach.title),
                    escapeCsv(ach.category),
                    ach.points.toString(),
                    status,
                    unlockedDateStr,
                    escapeCsv(ach.description)
                ).joinToString(",")
            )
        }
        sb.appendLine()

        // 4. Daily Fitness Activity History
        sb.appendLine("=== DAILY FITNESS HISTORY ===")
        sb.appendLine("Date,Steps,Distance (Meters),Calories Burned (kcal),Active Minutes,Water Intake (ml),Goal Reached")
        val sortedDaily = dailyActivities.sortedByDescending { it.date }
        sortedDaily.forEach { act ->
            val goalReached = if (act.steps >= userProfile.dailyStepGoal) "YES" else "NO"
            sb.appendLine(
                listOf(
                    act.date,
                    act.steps.toString(),
                    "%.2f".format(Locale.US, act.distanceMeters),
                    "%.1f".format(Locale.US, act.calories),
                    act.activeMinutes.toString(),
                    act.waterIntakeMl.toString(),
                    goalReached
                ).joinToString(",")
            )
        }
        sb.appendLine()

        // 5. Completed Workout Sessions
        if (completedActivities.isNotEmpty()) {
            sb.appendLine("=== RECORDED WORKOUT SESSIONS ===")
            sb.appendLine("Date,Activity Type,Duration (Seconds),Distance (Meters),Calories (kcal),Steps")
            completedActivities.sortedByDescending { it.timestamp }.forEach { session ->
                val dateStr = try {
                    dateTimeFormat.format(Date(session.timestamp))
                } catch (e: Exception) {
                    session.date
                }
                sb.appendLine(
                    listOf(
                        dateStr,
                        escapeCsv(session.activityType),
                        session.durationSeconds.toString(),
                        "%.2f".format(Locale.US, session.distanceMeters),
                        "%.1f".format(Locale.US, session.calories),
                        session.steps?.toString() ?: "N/A"
                    ).joinToString(",")
                )
            }
        }

        return sb.toString()
    }

    /**
     * Writes CSV string to cache directory and creates an Intent Chooser to share or save the file.
     */
    fun shareCsvFile(
        context: Context,
        csvContent: String,
        baseFileName: String = "MotionIQ_Achievements_Fitness_Export"
    ): Result<File> {
        return runCatching {
            val exportsDir = File(context.cacheDir, "exports").apply {
                if (!exists()) mkdirs()
            }
            val timestamp = fileTimestampFormat.format(Date())
            val file = File(exportsDir, "${baseFileName}_$timestamp.csv")
            file.writeText(csvContent, Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, "MotionIQ Fitness & Achievements History Export")
                putExtra(Intent.EXTRA_TEXT, "Here is my exported MotionIQ fitness progression and achievement milestones report.")
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(intent, "Export / Download CSV").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)

            file
        }
    }

    private fun escapeCsv(value: String?): String {
        if (value == null) return ""
        val containsSpecialChars = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")
        return if (containsSpecialChars) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
