package com.example.ui.screens

import androidx.compose.runtime.Composable
import com.example.data.local.CompletedActivity
import com.example.data.local.DailyActivity
import com.example.data.local.StepLog
import com.example.data.local.UserProfile
import com.example.data.model.StreakInfo

/**
 * Screen wrapper routing to the signature Digital Fitness Twin experience.
 */
@Composable
fun MotionDnaScreen(
    todayActivity: DailyActivity?,
    allActivities: List<DailyActivity>,
    completedActivities: List<CompletedActivity> = emptyList(),
    stepLogs: List<StepLog> = emptyList(),
    userProfile: UserProfile,
    streakInfo: StreakInfo,
    liveSteps: Int = 0,
    onNavigateBack: () -> Unit = {}
) {
    FitnessTwinScreen(
        todayActivity = todayActivity,
        allActivities = allActivities,
        completedActivities = completedActivities,
        stepLogs = stepLogs,
        userProfile = userProfile,
        streakInfo = streakInfo,
        liveSteps = liveSteps,
        onNavigateBack = onNavigateBack
    )
}
