package com.reqeique.pu1se.ui.screens

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reqeique.pu1se.ui.components.HabitItem
import com.reqeique.pu1se.ui.components.HabitStatus
import com.reqeique.pu1se.ui.components.ProgressRing
import com.reqeique.pu1se.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun TodayDashboardScreen(
    onNavigateToFocusTimer: () -> Unit = {},
    onNavigateToHabitDetail: (String) -> Unit = {},
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val today = LocalDate.now()
    val dateFormatter = DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault())
    val formattedDate = today.format(dateFormatter)
    val hour = java.time.LocalTime.now().hour
    val greeting = when {
        hour < 12 -> "Good Morning"
        hour < 17 -> "Good Afternoon"
        else -> "Good Evening"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 100.dp, top = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "TODAY",
                            style = MaterialTheme.typography.labelMedium,
                            color = Primary,
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    // Profile avatar
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(2.dp, Primary.copy(alpha = 0.2f), CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = Primary,
                            modifier = Modifier
                                .size(28.dp)
                                .align(Alignment.Center)
                        )
                        // Notification dot
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Red)
                                .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                                .align(Alignment.TopEnd)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$greeting, Alex. Ready to focus?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Focus Session Card
        item {
            with(sharedTransitionScope) {
                FocusSessionCard(
                    focusedTime = "1h 25m",
                    goalTime = "2h",
                    progress = 0.7f,
                    onStartSession = onNavigateToFocusTimer,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .sharedElement(
                            sharedContentState = rememberSharedContentState(key = "focus_card"),
                            animatedVisibilityScope = animatedVisibilityScope
                        )
                )
            }
        }

        // Habits Section
        item {
            Text(
                text = "Habits",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 24.dp)
            )
        }

        item {
            with(sharedTransitionScope) {
                HabitItem(
                    title = "Drink Water",
                    subtitle = "3/5 cups • 12 day streak",
                    icon = Icons.Default.LocalDrink,
                    iconColor = Blue,
                    iconBackground = Blue.copy(alpha = 0.1f),
                    progress = 0.6f,
                    status = HabitStatus.IN_PROGRESS,
                    onClick = { onNavigateToHabitDetail("water") },
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .sharedElement(
                            sharedContentState = rememberSharedContentState(key = "habit_card"),
                            animatedVisibilityScope = animatedVisibilityScope
                        )
                )
            }
        }
        item {
            HabitItem(
                title = "Meditate",
                subtitle = "15 mins daily",
                icon = Icons.Default.SelfImprovement,
                iconColor = Purple,
                iconBackground = Purple.copy(alpha = 0.1f),
                status = HabitStatus.NOT_STARTED,
                onClick = { onNavigateToHabitDetail("meditation") },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        item {
            HabitItem(
                title = "Workout",
                subtitle = "Upper body day",
                icon = Icons.Default.FitnessCenter,
                iconColor = Orange,
                iconBackground = Orange.copy(alpha = 0.1f),
                status = HabitStatus.NOT_STARTED,
                onClick = { onNavigateToHabitDetail("workout") },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FocusSessionCard(
    focusedTime: String,
    goalTime: String,
    progress: Float,
    onStartSession: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        onClick = onStartSession
    ) {
        Box {
            // Background decoration
            Box(
                modifier = Modifier
                    .size(128.dp)
                    .offset(x = 200.dp, y = (-40).dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Primary.copy(alpha = 0.15f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )

            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                // Tag
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = ButtonDefaults.outlinedButtonBorder
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Deep Work",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Progress section
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Progress ring
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        ProgressRing(
                            progress = progress,
                            size = 96.dp,
                            strokeWidth = 6.dp
                        )
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Column {
                        Text(
                            text = focusedTime,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Focused today",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Goal: $goalTime",
                            style = MaterialTheme.typography.labelMedium,
                            color = Primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
