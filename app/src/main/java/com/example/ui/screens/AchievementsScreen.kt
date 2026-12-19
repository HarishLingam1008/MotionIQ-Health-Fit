package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CompletedActivity
import com.example.data.local.DailyActivity
import com.example.data.local.GoalAchievement
import com.example.data.local.UserProfile
import com.example.data.model.AchievementEngine
import com.example.data.model.LevelInfo
import com.example.data.model.StreakInfo
import com.example.ui.theme.MotionOrange
import com.example.ui.theme.MotionPrimaryBlue
import com.example.ui.theme.MotionPrimaryGreen
import com.example.util.CsvExportUtil
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AchievementsScreen(
    achievements: List<GoalAchievement>,
    totalXp: Int,
    levelInfo: LevelInfo,
    streakInfo: StreakInfo,
    userProfile: UserProfile = UserProfile(),
    allActivities: List<DailyActivity> = emptyList(),
    completedActivities: List<CompletedActivity> = emptyList(),
    onNavigateBack: () -> Unit = {},
    onAchievementClick: (GoalAchievement) -> Unit = {},
    onLevelCardClick: (LevelInfo) -> Unit = {}
) {
    val context = LocalContext.current
    val unlockedList = remember(achievements) { achievements.filter { it.isUnlocked } }
    val lockedList = remember(achievements) { achievements.filter { !it.isUnlocked } }
    val recentUnlocked = remember(unlockedList) {
        unlockedList.maxByOrNull { it.unlockedTimestamp ?: 0L }
    }

    var showExportDialog by remember { mutableStateOf(false) }

    val completionPercent = if (achievements.isNotEmpty()) {
        (unlockedList.size * 100) / achievements.size
    } else 0

    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Steps", "Hydration", "Goals", "Streaks", "Activity", "Weekly")

    val filteredUnlocked = remember(unlockedList, selectedCategory) {
        if (selectedCategory == "All") unlockedList
        else unlockedList.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    val filteredLocked = remember(lockedList, selectedCategory) {
        if (selectedCategory == "All") lockedList
        else lockedList.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    val handleExportCsv = {
        val csvData = CsvExportUtil.generateFitnessAndAchievementsCsv(
            userProfile = userProfile,
            levelInfo = levelInfo,
            totalXp = totalXp,
            streakInfo = streakInfo,
            achievements = achievements,
            dailyActivities = allActivities,
            completedActivities = completedActivities
        )
        CsvExportUtil.shareCsvFile(context, csvData)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Achievements & Level",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("achievements_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showExportDialog = true },
                        modifier = Modifier.testTag("achievements_top_export_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = "Export CSV",
                            tint = MotionPrimaryGreen
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .testTag("achievements_screen"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Level Card
            item {
                LevelHeroCard(
                    levelInfo = levelInfo,
                    totalXp = totalXp,
                    streakInfo = streakInfo,
                    onClick = { onLevelCardClick(levelInfo) }
                )
            }

            // Summary Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatMetricCard(
                        title = "Unlocked",
                        value = "${unlockedList.size} / ${achievements.size}",
                        icon = Icons.Default.EmojiEvents,
                        tint = MotionOrange,
                        modifier = Modifier.weight(1f).testTag("achievements_unlocked_stat")
                    )
                    StatMetricCard(
                        title = "Completion",
                        value = "$completionPercent%",
                        icon = Icons.Default.CheckCircle,
                        tint = MotionPrimaryGreen,
                        modifier = Modifier.weight(1f).testTag("achievements_completion_stat")
                    )
                    StatMetricCard(
                        title = "Current Streak",
                        value = "${streakInfo.currentStreakDays} Days",
                        icon = Icons.Default.Whatshot,
                        tint = Color(0xFFFF5722),
                        modifier = Modifier.weight(1f).testTag("achievements_streak_stat")
                    )
                }
            }

            // Export Data Banner Card
            item {
                AchievementDataExportCard(
                    unlockedCount = unlockedList.size,
                    totalCount = achievements.size,
                    totalXp = totalXp,
                    activityDaysCount = allActivities.size,
                    onExportClick = { showExportDialog = true }
                )
            }

            // Recently Earned Spotlight
            if (recentUnlocked != null) {
                item {
                    RecentAchievementCard(
                        achievement = recentUnlocked,
                        onClick = { onAchievementClick(recentUnlocked) }
                    )
                }
            }

            // Category Filter Chips
            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth().testTag("achievements_category_chips"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MotionPrimaryBlue.copy(alpha = 0.2f),
                                selectedLabelColor = MotionPrimaryBlue
                            )
                        )
                    }
                }
            }

            // Unlocked Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Unlocked Achievements (${filteredUnlocked.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (filteredUnlocked.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    ) {
                        Text(
                            text = if (selectedCategory == "All") "No achievements unlocked yet. Start walking and logging hydration to unlock badges!" else "No unlocked achievements in this category.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredUnlocked, key = { "unlocked_${it.id}" }) { item ->
                    AchievementItemCard(
                        achievement = item,
                        isUnlocked = true,
                        onClick = { onAchievementClick(item) }
                    )
                }
            }

            // Locked Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Locked Achievements (${filteredLocked.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (filteredLocked.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    ) {
                        Text(
                            text = "All badges in this category unlocked! You are a champion!",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredLocked, key = { "locked_${it.id}" }) { item ->
                    AchievementItemCard(
                        achievement = item,
                        isUnlocked = false,
                        onClick = { onAchievementClick(item) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showExportDialog) {
        AchievementExportDialog(
            unlockedCount = unlockedList.size,
            totalAchievements = achievements.size,
            totalXp = totalXp,
            levelTitle = "Level ${levelInfo.levelNumber} - ${levelInfo.title}",
            recordedDays = allActivities.size,
            onDismiss = { showExportDialog = false },
            onConfirmExport = {
                showExportDialog = false
                handleExportCsv()
            }
        )
    }
}

@Composable
fun AchievementDataExportCard(
    unlockedCount: Int,
    totalCount: Int,
    totalXp: Int,
    activityDaysCount: Int,
    onExportClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onExportClick() }
            .testTag("achievement_export_card"),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MotionPrimaryGreen.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MotionPrimaryGreen.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FileDownload,
                    contentDescription = "Export CSV",
                    tint = MotionPrimaryGreen,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Export Fitness & Achievements",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Download CSV summary of $unlockedCount badges, Level XP progression & $activityDaysCount day history.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MotionPrimaryGreen
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "CSV",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@Composable
fun AchievementExportDialog(
    unlockedCount: Int,
    totalAchievements: Int,
    totalXp: Int,
    levelTitle: String,
    recordedDays: Int,
    onDismiss: () -> Unit,
    onConfirmExport: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.FileDownload,
                    contentDescription = null,
                    tint = MotionPrimaryGreen
                )
                Text(
                    text = "Download Personal Records",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Export your comprehensive fitness history and achievement progression report formatted as a CSV spreadsheet for your personal logs.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Report Summary Includes:",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "• Rank & Level: $levelTitle ($totalXp XP)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "• Badges: $unlockedCount of $totalAchievements unlocked",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "• Daily History: $recordedDays recorded activity logs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "• Workout Sessions: Speed, calories & distance breakdown",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmExport,
                colors = ButtonDefaults.buttonColors(containerColor = MotionPrimaryGreen, contentColor = Color.Black),
                modifier = Modifier.testTag("confirm_export_csv_button")
            ) {
                Icon(imageVector = Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Download / Share CSV", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun LevelHeroCard(
    levelInfo: LevelInfo,
    totalXp: Int,
    streakInfo: StreakInfo,
    onClick: () -> Unit = {}
) {
    val animatedProgress by animateFloatAsState(
        targetValue = levelInfo.progressPercentage,
        label = "level_progress"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("level_hero_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MotionPrimaryBlue.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MotionOrange.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Trophy",
                                tint = MotionOrange,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "LEVEL ${levelInfo.levelNumber}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    letterSpacing = 1.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MotionPrimaryBlue
                            )
                            Text(
                                text = levelInfo.title,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // XP Pill
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MotionOrange.copy(alpha = 0.15f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "XP",
                                tint = MotionOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$totalXp XP",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MotionOrange
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Progress Bar
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (levelInfo.isMaxLevel) "Max Level Reached" else "${levelInfo.currentXp} / ${levelInfo.nextLevelTargetXp} XP",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(levelInfo.progressPercentage * 100).toInt()}%",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MotionPrimaryBlue
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = MotionPrimaryBlue,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }

                if (!levelInfo.isMaxLevel) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Next: Level ${levelInfo.levelNumber + 1} (${levelInfo.nextLevelTitle}) — ${levelInfo.xpNeededForNextLevel} XP needed",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun StatMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun RecentAchievementCard(
    achievement: GoalAchievement,
    onClick: () -> Unit = {}
) {
    val dateStr = remember(achievement.unlockedTimestamp) {
        achievement.unlockedTimestamp?.let {
            SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(it))
        } ?: "Recently"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("recent_achievement_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MotionPrimaryGreen.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MotionPrimaryGreen.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "Recent Achievement",
                    tint = MotionPrimaryGreen,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "LATEST BADGE EARNED",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MotionPrimaryGreen
                )
                Text(
                    text = achievement.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Unlocked $dateStr • +${achievement.points} XP (Tap to view details)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AchievementItemCard(
    achievement: GoalAchievement,
    isUnlocked: Boolean,
    onClick: () -> Unit = {}
) {
    val icon = remember(achievement.iconName) {
        getAchievementIcon(achievement.iconName)
    }

    val unlockDateStr = remember(achievement.unlockedTimestamp) {
        achievement.unlockedTimestamp?.let {
            SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(it))
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("achievement_card_${achievement.achievementId}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUnlocked) 2.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon container
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        if (isUnlocked) MotionPrimaryGreen.copy(alpha = 0.15f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isUnlocked) {
                    Icon(
                        imageVector = icon,
                        contentDescription = achievement.title,
                        tint = MotionPrimaryGreen,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = achievement.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isUnlocked) MotionOrange.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "+${achievement.points} XP",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isUnlocked) MotionOrange else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = achievement.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (isUnlocked && unlockDateStr != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Unlocked $unlockDateStr",
                        style = MaterialTheme.typography.labelSmall,
                        color = MotionPrimaryGreen
                    )
                }
            }
        }
    }
}

fun getAchievementIcon(iconName: String): ImageVector {
    return when (iconName.lowercase()) {
        "directions_walk", "steps", "footsteps" -> Icons.Default.DirectionsWalk
        "military_tech", "medal" -> Icons.Default.MilitaryTech
        "emoji_events", "trophy" -> Icons.Default.EmojiEvents
        "workspace_premium", "ribbon" -> Icons.Default.WorkspacePremium
        "water_drop", "water", "hydration" -> Icons.Default.WaterDrop
        "timer", "clock", "duration" -> Icons.Default.Timer
        "whatshot", "fire", "streak" -> Icons.Default.Whatshot
        "bolt", "lightning" -> Icons.Default.Bolt
        "shield" -> Icons.Default.Shield
        "stars", "star" -> Icons.Default.Star
        else -> Icons.Default.EmojiEvents
    }
}
