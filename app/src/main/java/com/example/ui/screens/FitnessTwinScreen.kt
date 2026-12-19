package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.dna.ActivityLevel
import com.example.data.dna.EvolutionComparison
import com.example.data.dna.FitnessTwinEngine
import com.example.data.dna.FitnessTwinProfile
import com.example.data.dna.MotionDnaTimelineItem
import com.example.data.dna.MovementType
import com.example.data.dna.StrengthItem
import com.example.data.dna.AreaToImproveItem
import com.example.data.dna.WeeklyTrendType
import com.example.data.local.CompletedActivity
import com.example.data.local.DailyActivity
import com.example.data.local.StepLog
import com.example.data.local.UserProfile
import com.example.data.model.StreakInfo
import com.example.ui.components.GlassCard
import com.example.ui.theme.CyberAccentMint
import com.example.ui.theme.CyberDarkBg
import com.example.ui.theme.CyberPinkGlow
import com.example.ui.theme.CyberPrimaryCyan
import com.example.ui.theme.CyberSecondaryViolet
import com.example.ui.theme.CyberWarning
import com.example.ui.theme.MotionOrange
import com.example.ui.theme.SoftBackground
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * DIGITAL FITNESS TWIN 👤🧬
 * A personal activity profile that evolves with your real movement.
 * Read-only reflection of authentic MotionIQ tracking data.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FitnessTwinScreen(
    todayActivity: DailyActivity?,
    allActivities: List<DailyActivity>,
    completedActivities: List<CompletedActivity> = emptyList(),
    stepLogs: List<StepLog> = emptyList(),
    userProfile: UserProfile,
    streakInfo: StreakInfo,
    liveSteps: Int = 0,
    onNavigateBack: () -> Unit = {}
) {
    var selectedTimeframeDays by remember { mutableIntStateOf(30) }

    // Deterministically compute Digital Fitness Twin metrics from authoritative Room history
    val twinProfile = remember(
        allActivities,
        todayActivity,
        liveSteps,
        stepLogs,
        completedActivities,
        userProfile,
        streakInfo,
        selectedTimeframeDays
    ) {
        FitnessTwinEngine.calculateFitnessTwin(
            activities = allActivities,
            todayActivity = todayActivity,
            liveSteps = liveSteps,
            stepLogs = stepLogs,
            completedActivities = completedActivities,
            userProfile = userProfile,
            streakInfo = streakInfo,
            timeframeDays = selectedTimeframeDays
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        SoftBackground,
                        Color(0xFFEEF5FD),
                        SoftBackground
                    )
                )
            )
            .testTag("fitness_twin_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Screen Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(CyberPrimaryCyan.copy(alpha = 0.12f))
                                .testTag("fitness_twin_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = CyberPrimaryCyan
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Your Digital Fitness Twin",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "👤🧬",
                                    fontSize = 20.sp
                                )
                            }
                            Text(
                                text = "A profile that evolves with your real movement.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 2. Animated Digital Twin Hero Card (with Avatar Canvas & Twin Score)
            item {
                DigitalFitnessTwinAvatarCard(twin = twinProfile)
            }

            // 3. Daily Evolution Notice Banner
            if (twinProfile.dailyEvolution.evolvedToday) {
                item {
                    GlassCard(
                        glowColor = CyberAccentMint,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("twin_daily_evolution_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(CyberAccentMint.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = CyberAccentMint,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Your Fitness Twin evolved today.",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = twinProfile.dailyEvolution.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 4. Developing State Notice (if < 7 days tracked)
            if (!twinProfile.hasEnoughData) {
                item {
                    TwinDevelopingCard(
                        daysTracked = twinProfile.dataDaysCount,
                        requiredDays = twinProfile.requiredDaysCount
                    )
                }
            }

            // 5. Fitness Twin Core Metrics Grid (Movement, Activity, Consistency, Streak, Progress, Performance)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "FITNESS TWIN PROFILE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = CyberPrimaryCyan
                    )

                    // Row 1: Movement & Activity
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TwinMetricCard(
                            modifier = Modifier.weight(1f),
                            title = "Movement",
                            value = "${twinProfile.movementScore}",
                            subtitle = "%,d daily avg steps".format(twinProfile.averageDailySteps),
                            icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                            accentColor = CyberPrimaryCyan,
                            testTag = "twin_movement_metric"
                        )
                        TwinMetricCard(
                            modifier = Modifier.weight(1f),
                            title = "Activity",
                            value = twinProfile.activityLevel.title,
                            subtitle = twinProfile.activityLevel.description,
                            icon = Icons.Default.Speed,
                            accentColor = twinProfile.activityLevel.color,
                            testTag = "twin_activity_metric"
                        )
                    }

                    // Row 2: Consistency & Streak
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TwinMetricCard(
                            modifier = Modifier.weight(1f),
                            title = "Consistency",
                            value = "${twinProfile.consistencyPercent}%",
                            subtitle = if (twinProfile.consistencyPercent >= 80) "Optimal Cadence" else "Active Baseline",
                            icon = Icons.Default.Timeline,
                            accentColor = CyberSecondaryViolet,
                            testTag = "twin_consistency_metric"
                        )
                        TwinMetricCard(
                            modifier = Modifier.weight(1f),
                            title = "Streak",
                            value = "${twinProfile.streakDays} Days",
                            subtitle = if (twinProfile.streakDays > 0) "Active momentum 🔥" else "Ready to start",
                            icon = Icons.Default.Whatshot,
                            accentColor = MotionOrange,
                            testTag = "twin_streak_metric"
                        )
                    }

                    // Row 3: Progress & Performance
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val progressIcon = when (twinProfile.weeklyTrend) {
                            WeeklyTrendType.INCREASED -> Icons.Default.TrendingUp
                            WeeklyTrendType.DECREASED -> Icons.Default.TrendingDown
                            else -> Icons.Default.TrendingFlat
                        }
                        TwinMetricCard(
                            modifier = Modifier.weight(1f),
                            title = "Progress",
                            value = twinProfile.progressTrend,
                            subtitle = if (twinProfile.weeklyTrend == WeeklyTrendType.INCREASED) "+${twinProfile.weeklyChangePercent}% vs prior week" else "Stable cadence",
                            icon = progressIcon,
                            accentColor = twinProfile.weeklyTrend.color,
                            testTag = "twin_progress_metric"
                        )
                        TwinMetricCard(
                            modifier = Modifier.weight(1f),
                            title = "Performance",
                            value = "${twinProfile.performanceRate}%",
                            subtitle = "Goal completion rate",
                            icon = Icons.Default.EmojiEvents,
                            accentColor = CyberPinkGlow,
                            testTag = "twin_performance_metric"
                        )
                    }
                }
            }

            // 6. Personal Movement Type Classification Card
            item {
                MovementTypeCard(movementType = twinProfile.movementType)
            }

            // 7. Monthly Evolution Section ("Your Evolution")
            item {
                MonthlyEvolutionSection(
                    evolution30d = twinProfile.evolution30d,
                    evolution7d = twinProfile.evolution7d
                )
            }

            // 8. Personal Strengths Section
            if (twinProfile.strengths.isNotEmpty()) {
                item {
                    PersonalStrengthsSection(strengths = twinProfile.strengths)
                }
            }

            // 9. Areas to Improve Section
            item {
                AreasToImproveSection(areas = twinProfile.areasToImprove)
            }

            // 10. Interactive Timeline Section (7, 30, 90 days)
            item {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "FITNESS TWIN TIMELINE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = CyberPrimaryCyan
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(7 to "7D", 30 to "30D", 90 to "90D").forEach { (days, label) ->
                                val isSelected = selectedTimeframeDays == days
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedTimeframeDays = days },
                                    label = {
                                        Text(
                                            text = label,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 11.sp
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyberPrimaryCyan,
                                        selectedLabelColor = Color.White,
                                        containerColor = Color.White.copy(alpha = 0.7f),
                                        labelColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("timeline_${days}d_chip")
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            if (twinProfile.timelineData.isEmpty()) {
                item {
                    GlassCard(
                        glowColor = CyberSecondaryViolet,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = CyberSecondaryViolet,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Timeline is developing",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Continue tracking daily walks with MotionIQ to view chronological evolution.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(twinProfile.timelineData) { timelineItem ->
                    TwinTimelineItemCard(item = timelineItem)
                }
            }

            // 11. Disclaimer Footer
            item {
                GlassCard(
                    glowColor = Color.Gray.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = CyberPrimaryCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Personal Activity Profile based on MotionIQ data • Not a medical or biological digital twin",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/**
 * Animated Canvas: Digital Twin Human / Biomechanical Avatar Representation.
 * Responds visually with a celebratory animated transition when the user meets or exceeds their daily step goal.
 */
@Composable
fun DigitalFitnessTwinAvatarCard(twin: FitnessTwinProfile) {
    val isGoalAchieved = twin.isGoalAchieved
    val goalCompletionPercent = twin.goalCompletionPercent

    val infiniteTransition = rememberInfiniteTransition(label = "twin_pulse")

    // Base cadence heartbeat pulse
    val basePulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    // Biomechanical halo rotation
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_rotation"
    )

    // Animated score count-up
    val animatedScore by animateFloatAsState(
        targetValue = twin.score.toFloat(),
        animationSpec = tween(1200, easing = FastOutSlowInEasing),
        label = "score_anim"
    )

    // GOAL ACHIEVEMENT ANIMATED TRANSITIONS:
    val goalTransition = updateTransition(targetState = isGoalAchieved, label = "twin_goal_state")

    // 1. Avatar Core Scale expansion on goal completion with spring physics
    val goalAvatarScale by goalTransition.animateFloat(
        transitionSpec = {
            if (targetState) {
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            } else {
                tween(600, easing = FastOutSlowInEasing)
            }
        },
        label = "goal_avatar_scale"
    ) { achieved ->
        if (achieved) 1.06f else 1.0f
    }

    // 2. Goal Glow Intensity (smooth transition from 0f to 1f)
    val goalGlowIntensity by goalTransition.animateFloat(
        transitionSpec = { tween(800, easing = FastOutSlowInEasing) },
        label = "goal_glow_intensity"
    ) { achieved ->
        if (achieved) 1.0f else 0.0f
    }

    // 3. Celebratory Resonance Wave: Concentric ripple expanding outward
    val celebrationWaveRadius by infiniteTransition.animateFloat(
        initialValue = 0.52f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "goal_wave_radius"
    )

    val celebrationWaveAlpha by infiniteTransition.animateFloat(
        initialValue = 0.70f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "goal_wave_alpha"
    )

    // 4. Stellar sparkle rotation frequency
    val celebrationSparkleRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkle_rotation"
    )

    val baseThemeColor = when (twin.activityLevel) {
        ActivityLevel.VERY_HIGH -> CyberPinkGlow
        ActivityLevel.HIGH -> CyberAccentMint
        ActivityLevel.MODERATE -> CyberPrimaryCyan
        ActivityLevel.LOW -> CyberWarning
        ActivityLevel.INSUFFICIENT_DATA -> CyberSecondaryViolet
    }

    val animatedAvatarColor by animateColorAsState(
        targetValue = if (isGoalAchieved) CyberAccentMint else baseThemeColor,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "theme_color_anim"
    )

    GlassCard(
        glowColor = if (isGoalAchieved) CyberAccentMint else animatedAvatarColor,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("digital_fitness_twin_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Row: Twin Identifier & Live Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isGoalAchieved) CyberAccentMint else if (twin.hasEnoughData) CyberPrimaryCyan else CyberWarning)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isGoalAchieved) "GOAL SURPASSED ⚡" else if (twin.hasEnoughData) "SYNCHRONIZED" else "INITIALIZING",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        ),
                        color = if (isGoalAchieved) CyberAccentMint else if (twin.hasEnoughData) CyberPrimaryCyan else CyberWarning
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = animatedAvatarColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "${twin.movementType.emoji} ${twin.movementType.title}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = animatedAvatarColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Central Animated Digital Avatar Canvas with goal responsiveness
            Box(
                modifier = Modifier
                    .size((180.dp.value * goalAvatarScale).dp)
                    .clip(CircleShape)
                    .background(CyberDarkBg)
                    .border(
                        BorderStroke(
                            width = if (isGoalAchieved) 2.dp else 1.dp,
                            color = if (isGoalAchieved) CyberAccentMint.copy(alpha = 0.6f) else animatedAvatarColor.copy(alpha = 0.25f)
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawDigitalTwinAvatar(
                        pulse = basePulseScale,
                        rotation = rotationAngle,
                        themeColor = animatedAvatarColor,
                        score = animatedScore,
                        hasHistory = twin.hasEnoughData,
                        isGoalAchieved = isGoalAchieved,
                        goalGlowIntensity = goalGlowIntensity,
                        celebrationWaveRadius = celebrationWaveRadius,
                        celebrationWaveAlpha = celebrationWaveAlpha,
                        celebrationSparkleRotation = celebrationSparkleRotation
                    )
                }

                // Center Score & Status Overlay
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${animatedScore.toInt()}",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 44.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = if (isGoalAchieved) "GOAL ACHIEVED" else "TWIN SCORE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            fontSize = 10.sp
                        ),
                        color = if (isGoalAchieved) CyberAccentMint else CyberPrimaryCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Subtle Goal Transition Banner
            AnimatedVisibility(
                visible = isGoalAchieved,
                enter = fadeIn(tween(600)) + scaleIn(tween(600)),
                exit = fadeOut(tween(400)) + scaleOut(tween(400))
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CyberAccentMint.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, CyberAccentMint.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("twin_goal_achieved_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Goal Met",
                            tint = CyberAccentMint,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "DAILY STEP GOAL MET • ${twin.todaySteps} / ${twin.stepGoal} (${goalCompletionPercent}%)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                fontSize = 10.sp
                            ),
                            color = CyberAccentMint
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = !isGoalAchieved && twin.stepGoal > 0,
                enter = fadeIn(tween(400)),
                exit = fadeOut(tween(300))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${twin.todaySteps} / ${twin.stepGoal} steps to daily goal (${goalCompletionPercent}%)",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Score Formula Label
            Text(
                text = "Fitness Twin Score: ${twin.score}/100",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = twin.personalInsight,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Custom DrawScope for the Digital Twin Avatar silhouette, rotating halo rings, and particle nodes.
 * Features subtle celebratory harmonic ripples and golden/emerald celestial particle motes when daily goal is achieved.
 */
private fun DrawScope.drawDigitalTwinAvatar(
    pulse: Float,
    rotation: Float,
    themeColor: Color,
    score: Float,
    hasHistory: Boolean,
    isGoalAchieved: Boolean = false,
    goalGlowIntensity: Float = 0f,
    celebrationWaveRadius: Float = 0f,
    celebrationWaveAlpha: Float = 0f,
    celebrationSparkleRotation: Float = 0f
) {
    val centerOffset = Offset(size.width / 2f, size.height / 2f)
    val maxRadius = (size.minDimension / 2f) - 10f

    // 1. Celebratory Radiant Resonance Ripples (Expanding Sonar/Harmonic Rings)
    if (goalGlowIntensity > 0.01f) {
        val waveR1 = maxRadius * celebrationWaveRadius
        drawCircle(
            color = CyberAccentMint.copy(alpha = celebrationWaveAlpha * 0.40f * goalGlowIntensity),
            radius = waveR1,
            center = centerOffset,
            style = Stroke(width = 2.dp.toPx())
        )

        val innerWaveR = maxRadius * (celebrationWaveRadius * 0.82f)
        if (innerWaveR > 0f) {
            drawCircle(
                color = Color(0xFFFFD54F).copy(alpha = celebrationWaveAlpha * 0.28f * goalGlowIntensity),
                radius = innerWaveR,
                center = centerOffset,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
    }

    // 2. Ambient Glow Aura
    val glowColor = if (isGoalAchieved) {
        CyberAccentMint
    } else {
        themeColor
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                glowColor.copy(alpha = (0.35f + (0.20f * goalGlowIntensity)) * pulse),
                if (isGoalAchieved) Color(0xFFFFD54F).copy(alpha = 0.15f * goalGlowIntensity) else themeColor.copy(alpha = 0.08f),
                Color.Transparent
            ),
            center = centerOffset,
            radius = maxRadius * pulse * (1f + (0.10f * goalGlowIntensity))
        ),
        radius = maxRadius * pulse * (1f + (0.10f * goalGlowIntensity)),
        center = centerOffset
    )

    // 3. Rotating Biomechanical Rings
    val ringCount = 3
    for (i in 0 until ringCount) {
        val radius = maxRadius * (0.60f + (i * 0.18f))
        val direction = if (i % 2 == 0) 1f else -1f
        val currentAngle = (rotation * direction) + (i * 45f)
        val rad = (currentAngle * PI / 180.0).toFloat()

        drawCircle(
            color = glowColor.copy(alpha = 0.25f - (i * 0.06f)),
            radius = radius,
            center = centerOffset,
            style = Stroke(width = 1.5f)
        )

        // Floating Node Particles
        val particleCount = 4
        for (p in 0 until particleCount) {
            val pAngle = rad + (p * (2 * PI.toFloat() / particleCount))
            val px = centerOffset.x + radius * cos(pAngle)
            val py = centerOffset.y + radius * sin(pAngle)
            drawCircle(
                color = if (isGoalAchieved) {
                    if (p % 2 == 0) CyberAccentMint else Color(0xFFFFE082)
                } else {
                    if (p % 2 == 0) CyberAccentMint else CyberPinkGlow
                },
                radius = (3.dp.toPx()) * (1f + (0.25f * goalGlowIntensity)),
                center = Offset(px, py)
            )
        }
    }

    // 4. Celebratory Celestial Orbit & Sparkle Starbursts
    if (goalGlowIntensity > 0.01f) {
        val starOrbitRadius = maxRadius * 0.95f
        val starCount = 6
        for (s in 0 until starCount) {
            val sAngle = (celebrationSparkleRotation + (s * (360f / starCount))) * (PI / 180.0).toFloat()
            val sx = centerOffset.x + starOrbitRadius * cos(sAngle)
            val sy = centerOffset.y + starOrbitRadius * sin(sAngle)
            val starSize = (4.5.dp.toPx()) * (0.8f + (0.25f * sin(sAngle * 3)))

            // 4-pointed diamond micro-star
            val starPath = Path().apply {
                moveTo(sx, sy - starSize)
                lineTo(sx + starSize * 0.30f, sy)
                lineTo(sx, sy + starSize)
                lineTo(sx - starSize * 0.30f, sy)
                close()
                moveTo(sx - starSize, sy)
                lineTo(sx, sy + starSize * 0.30f)
                lineTo(sx + starSize, sy)
                lineTo(sx, sy - starSize * 0.30f)
                close()
            }
            drawPath(
                path = starPath,
                color = if (s % 2 == 0) Color(0xFFFFE082).copy(alpha = goalGlowIntensity * 0.9f) else CyberAccentMint.copy(alpha = goalGlowIntensity * 0.9f)
            )
        }
    }

    // 5. Progress Arch / Energized Halo based on Score & Goal Achievement
    val sweep = if (isGoalAchieved) 360f else (score / 100f) * 360f
    val gradientColors = if (isGoalAchieved) {
        listOf(
            CyberAccentMint,
            Color(0xFFFFD54F),
            CyberPrimaryCyan,
            CyberAccentMint
        )
    } else {
        listOf(CyberPrimaryCyan, CyberAccentMint, CyberPinkGlow, CyberPrimaryCyan)
    }

    drawArc(
        brush = Brush.sweepGradient(gradientColors),
        startAngle = -90f,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = Offset(centerOffset.x - maxRadius, centerOffset.y - maxRadius),
        size = androidx.compose.ui.geometry.Size(maxRadius * 2, maxRadius * 2),
        style = Stroke(
            width = (4.dp.toPx()) * (1f + (0.25f * goalGlowIntensity)),
            cap = StrokeCap.Round
        )
    )
}

/**
 * Personal Movement Type Card.
 */
@Composable
fun MovementTypeCard(movementType: MovementType) {
    GlassCard(
        glowColor = movementType.color,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("twin_movement_type_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(movementType.color.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = movementType.emoji, fontSize = 26.sp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PERSONAL MOVEMENT TYPE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp
                    ),
                    color = movementType.color
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = movementType.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = movementType.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Monthly Evolution Section: 30 Days Ago vs Today.
 */
@Composable
fun MonthlyEvolutionSection(
    evolution30d: EvolutionComparison?,
    evolution7d: EvolutionComparison?
) {
    val evolution = evolution30d ?: evolution7d

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "YOUR EVOLUTION",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            ),
            color = CyberPrimaryCyan
        )

        GlassCard(
            glowColor = CyberSecondaryViolet,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("twin_monthly_evolution_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                if (evolution == null || (evolution.pastAvgSteps == 0 && evolution.currentAvgSteps == 0)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = CyberSecondaryViolet
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Historical evolution comparison will unlock as more daily records accumulate.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        text = evolution.headlineSummary,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Comparison Grid: Past vs Today
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "30 Days Ago",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Today",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CyberPrimaryCyan
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    EvolutionRow(
                        label = "Daily Steps Avg",
                        pastValue = "%,d avg".format(evolution.pastAvgSteps),
                        currentValue = "%,d avg".format(evolution.currentAvgSteps),
                        deltaText = if (evolution.stepChangePercent >= 0) "+${evolution.stepChangePercent}%" else "${evolution.stepChangePercent}%",
                        isPositive = evolution.stepChangePercent >= 0
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    EvolutionRow(
                        label = "Consistency",
                        pastValue = "${evolution.pastConsistency}%",
                        currentValue = "${evolution.currentConsistency}%",
                        deltaText = if (evolution.consistencyChangePercent >= 0) "+${evolution.consistencyChangePercent}%" else "${evolution.consistencyChangePercent}%",
                        isPositive = evolution.consistencyChangePercent >= 0
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    EvolutionRow(
                        label = "Active Days",
                        pastValue = "${evolution.pastActiveDays} days",
                        currentValue = "${evolution.currentActiveDays} days",
                        deltaText = if (evolution.activeDaysChange >= 0) "+${evolution.activeDaysChange}" else "${evolution.activeDaysChange}",
                        isPositive = evolution.activeDaysChange >= 0
                    )
                }
            }
        }
    }
}

@Composable
private fun EvolutionRow(
    label: String,
    pastValue: String,
    currentValue: String,
    deltaText: String,
    isPositive: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = pastValue,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = currentValue,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = (if (isPositive) CyberAccentMint else CyberWarning).copy(alpha = 0.15f)
        ) {
            Text(
                text = deltaText,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isPositive) CyberAccentMint else CyberWarning
            )
        }
    }
}

/**
 * Personal Strengths Section: Verified real patterns.
 */
@Composable
fun PersonalStrengthsSection(strengths: List<StrengthItem>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "YOUR STRENGTHS",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            ),
            color = CyberAccentMint
        )

        strengths.forEach { item ->
            GlassCard(
                glowColor = CyberAccentMint,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = item.icon, fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * Areas to Improve Section: Data-driven constructive observations.
 */
@Composable
fun AreasToImproveSection(areas: List<AreaToImproveItem>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "AREAS TO IMPROVE",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            ),
            color = CyberWarning
        )

        areas.forEach { item ->
            GlassCard(
                glowColor = CyberWarning,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = item.icon, fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * Metric Bento Small Card.
 */
@Composable
fun TwinMetricCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    testTag: String
) {
    GlassCard(
        glowColor = accentColor,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Developing Notice Card.
 */
@Composable
fun TwinDevelopingCard(daysTracked: Int, requiredDays: Int) {
    GlassCard(
        glowColor = CyberSecondaryViolet,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("twin_developing_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(CyberSecondaryViolet.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = CyberSecondaryViolet,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Your Fitness Twin is still developing",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Activity history: $daysTracked/$requiredDays days tracked",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val progress = (daysTracked.toFloat() / requiredDays.toFloat()).coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = CyberSecondaryViolet,
                trackColor = CyberSecondaryViolet.copy(alpha = 0.15f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Keep moving and using MotionIQ to build your personal movement profile.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Timeline Period Card.
 */
@Composable
fun TwinTimelineItemCard(item: MotionDnaTimelineItem) {
    GlassCard(
        glowColor = item.activityLevel.color,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("timeline_item_${item.dateRange}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.periodLabel,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = item.activityLevel.color.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = item.activityLevel.title,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = item.activityLevel.color
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${item.dateRange} • ${item.goalAchievedDays}/${item.totalDays} goals hit",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "%,d".format(item.avgDailySteps),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "steps/day (${item.consistencyPercent}% rhythm)",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = CyberPrimaryCyan
                )
            }
        }
    }
}
