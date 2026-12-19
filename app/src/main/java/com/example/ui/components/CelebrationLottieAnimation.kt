package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.ui.theme.CyberAccentMint
import com.example.ui.theme.CyberDarkBg
import com.example.ui.theme.CyberPinkGlow
import com.example.ui.theme.CyberPrimaryCyan
import com.example.ui.theme.CyberSecondaryViolet
import com.example.ui.theme.CyberWarning
import kotlinx.coroutines.delay

/**
 * Reusable Lottie celebratory animation component.
 * Plays celebration Lottie animation when triggered or when step goal is reached.
 */
@Composable
fun LottieCelebrationEffect(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    assetName: String = "celebration.json",
    iterations: Int = 1,
    onAnimationEnd: () -> Unit = {}
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.Asset(assetName))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = isPlaying,
        iterations = iterations,
        restartOnPlay = true
    )

    LaunchedEffect(progress) {
        if (progress >= 1f && isPlaying) {
            onAnimationEnd()
        }
    }

    if (composition != null && isPlaying) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = modifier.testTag("lottie_celebration_animation")
        )
    }
}

/**
 * Reusable Celebratory Component that monitors current activity steps vs daily step goal.
 * Automatically triggers celebratory Lottie effects when the user meets or exceeds their goal.
 *
 * @param currentSteps Current steps from daily activity data or sensor
 * @param stepGoal Target daily steps from user profile / activity goal
 * @param modifier Outer layout modifier
 * @param assetName Lottie asset filename in assets folder
 * @param showCelebrationBanner Whether to display the celebratory congratulations dialog/card
 * @param autoDismissMillis Optional auto-dismiss duration in milliseconds (default 5000ms)
 * @param onCelebrationCompleted Callback invoked when celebration finishes or is dismissed
 */
@Composable
fun StepGoalCelebrationOverlay(
    currentSteps: Int,
    stepGoal: Int,
    modifier: Modifier = Modifier,
    assetName: String = "celebration.json",
    showCelebrationBanner: Boolean = true,
    autoDismissMillis: Long = 6000L,
    onCelebrationCompleted: () -> Unit = {}
) {
    val isGoalReached = currentSteps >= stepGoal && stepGoal > 0

    // Keep track of whether celebration has been triggered for the current goal milestone
    var hasCelebratedThisSession by remember(stepGoal) { mutableStateOf(false) }
    var isCelebrationActive by remember { mutableStateOf(false) }

    LaunchedEffect(isGoalReached, currentSteps) {
        if (isGoalReached && !hasCelebratedThisSession) {
            hasCelebratedThisSession = true
            isCelebrationActive = true
        }
    }

    // Auto-dismiss after timeout
    LaunchedEffect(isCelebrationActive) {
        if (isCelebrationActive && autoDismissMillis > 0) {
            delay(autoDismissMillis)
            isCelebrationActive = false
            onCelebrationCompleted()
        }
    }

    if (!isCelebrationActive) return

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                isCelebrationActive = false
                onCelebrationCompleted()
            }
            .testTag("step_goal_celebration_overlay"),
        contentAlignment = Alignment.Center
    ) {
        // Full screen Lottie Confetti Shower Layer
        LottieCelebrationEffect(
            isPlaying = isCelebrationActive,
            assetName = "confetti.json",
            iterations = LottieConstants.IterateForever,
            modifier = Modifier
                .fillMaxSize()
                .testTag("lottie_confetti_background")
        )

        // Center Celebratory Banner & Lottie Trophy/Star Burst
        AnimatedVisibility(
            visible = isCelebrationActive && showCelebrationBanner,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .testTag("celebration_card"),
                color = CyberDarkBg.copy(alpha = 0.94f),
                shadowElevation = 16.dp,
                border = androidx.compose.foundation.BorderStroke(
                    width = 2.dp,
                    brush = Brush.horizontalGradient(
                        listOf(CyberPrimaryCyan, CyberAccentMint, CyberWarning)
                    )
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Header Close Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = CyberAccentMint,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "DAILY GOAL UNLOCKED",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                ),
                                color = CyberAccentMint
                            )
                        }

                        IconButton(
                            onClick = {
                                isCelebrationActive = false
                                onCelebrationCompleted()
                            },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("dismiss_celebration_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Embedded Central Lottie Animation (Trophy, stars & burst)
                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .testTag("center_lottie_container"),
                        contentAlignment = Alignment.Center
                    ) {
                        LottieCelebrationEffect(
                            isPlaying = isCelebrationActive,
                            assetName = assetName,
                            iterations = LottieConstants.IterateForever,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Step Goal Reached! 🎉",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Phenomenal work! You completed $currentSteps of your $stepGoal step goal today.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Achievement Metric Pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = CyberWarning,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "${((currentSteps.toFloat() / stepGoal.toFloat()) * 100).toInt()}% Target Complete",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = CyberAccentMint
                        )
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = CyberAccentMint,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Keep Moving / Dismiss Action Button
                    Button(
                        onClick = {
                            isCelebrationActive = false
                            onCelebrationCompleted()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("keep_moving_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberPrimaryCyan
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Whatshot,
                                contentDescription = null,
                                tint = Color.Black
                            )
                            Text(
                                text = "Keep Crushing It!",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        }
    }
}
