package com.reqeique.pu1se.ui.screens

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reqeique.pu1se.ui.components.ProgressRing
import com.reqeique.pu1se.ui.theme.*
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

enum class SessionType(val durationMinutes: Int, val label: String) {
    FOCUS(25, "Focus"),
    SHORT_BREAK(5, "Short Break"),
    LONG_BREAK(15, "Long Break")
}

enum class TimerState {
    IDLE, RUNNING, PAUSED, COMPLETED
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun FocusTimerScreen(
    onBack: () -> Unit = {},
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null
) {
    var selectedSession by remember { mutableStateOf(SessionType.FOCUS) }
    var timerState by remember { mutableStateOf(TimerState.IDLE) }
    var timeRemainingSeconds by remember { mutableIntStateOf(selectedSession.durationMinutes * 60) }
    var showCompletionDialog by remember { mutableStateOf(false) }

    val screenModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                sharedContentState = rememberSharedContentState(key = "focus_card"),
                animatedVisibilityScope = animatedVisibilityScope
            )
        }
    } else {
        Modifier
    }
    
    // Calculate total duration for progress
    val totalSeconds = selectedSession.durationMinutes * 60
    val progress = timeRemainingSeconds.toFloat() / totalSeconds.toFloat()
    
    // Calculate end time
    val endTime = remember(timerState, timeRemainingSeconds) {
        if (timerState == TimerState.RUNNING) {
            LocalTime.now().plusSeconds(timeRemainingSeconds.toLong())
                .format(DateTimeFormatter.ofPattern("h:mm a"))
        } else {
            LocalTime.now().plusSeconds(timeRemainingSeconds.toLong())
                .format(DateTimeFormatter.ofPattern("h:mm a"))
        }
    }
    
    // Timer countdown effect
    LaunchedEffect(timerState) {
        if (timerState == TimerState.RUNNING) {
            while (timeRemainingSeconds > 0 && timerState == TimerState.RUNNING) {
                delay(1000L)
                if (timerState == TimerState.RUNNING) {
                    timeRemainingSeconds--
                }
            }
            if (timeRemainingSeconds == 0 && timerState == TimerState.RUNNING) {
                timerState = TimerState.COMPLETED
                showCompletionDialog = true
            }
        }
    }
    
    // Reset timer when session type changes
    LaunchedEffect(selectedSession) {
        if (timerState == TimerState.IDLE) {
            timeRemainingSeconds = selectedSession.durationMinutes * 60
        }
    }
    
    // Breathing animation for timer ring
    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    // Format time display
    val minutes = timeRemainingSeconds / 60
    val seconds = timeRemainingSeconds % 60
    val timeDisplay = String.format("%02d:%02d", minutes, seconds)
    
    // Completion Dialog
    if (showCompletionDialog) {
        AlertDialog(
            onDismissRequest = { showCompletionDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = if (selectedSession == SessionType.FOCUS) "Focus Complete! 🎉" else "Break Over!",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Text(
                    text = if (selectedSession == SessionType.FOCUS) 
                        "Great work! You completed a ${selectedSession.durationMinutes} minute focus session. Take a break!" 
                    else 
                        "Break time is over. Ready to focus again?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCompletionDialog = false
                        // Auto-transition to next session
                        selectedSession = when (selectedSession) {
                            SessionType.FOCUS -> SessionType.SHORT_BREAK
                            SessionType.SHORT_BREAK -> SessionType.FOCUS
                            SessionType.LONG_BREAK -> SessionType.FOCUS
                        }
                        timeRemainingSeconds = selectedSession.durationMinutes * 60
                        timerState = TimerState.IDLE
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) {
                    Text(if (selectedSession == SessionType.FOCUS) "Start Break" else "Start Focus")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCompletionDialog = false
                    timerState = TimerState.IDLE
                    timeRemainingSeconds = selectedSession.durationMinutes * 60
                }) {
                    Text("Reset")
                }
            }
        )
    }
    
    Box(
        modifier = screenModifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Background decorations
        Box(
            modifier = Modifier
                .size(320.dp)
                .offset(x = 200.dp, y = (-160).dp)
                .blur(100.dp)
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
        Box(
            modifier = Modifier
                .size(240.dp)
                .offset(x = (-80).dp, y = 600.dp)
                .blur(80.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Blue.copy(alpha = 0.1f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = "Focus Timer",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(onClick = { }) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // Session type selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                            )
                        )
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SessionType.entries.forEach { session ->
                            SessionTypeChip(
                                text = session.label,
                                selected = selectedSession == session,
                                enabled = timerState == TimerState.IDLE,
                                onClick = {
                                    if (timerState == TimerState.IDLE) {
                                        selectedSession = session
                                        timeRemainingSeconds = session.durationMinutes * 60
                                    }
                                }
                            )
                        }
                    }
                }
            }
            
            // Timer section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Timer ring with breathing animation
                Box(
                    modifier = Modifier
                        .offset(y = (-40).dp)
                        .scale(if (timerState == TimerState.RUNNING) breathingScale else 1f),
                    contentAlignment = Alignment.Center
                ) {
                    // Track ring (background)
                    Box(
                        modifier = Modifier
                            .size(300.dp)
                            .clip(CircleShape)
                            .background(Color.Transparent)
                            .border(
                                width = 6.dp,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                    )
                    
                    // Progress ring
                    ProgressRing(
                        progress = progress,
                        size = 300.dp,
                        strokeWidth = 6.dp,
                        progressColor = when (selectedSession) {
                            SessionType.FOCUS -> Primary
                            SessionType.SHORT_BREAK -> Blue
                            SessionType.LONG_BREAK -> Purple
                        }
                    )
                    
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = when (timerState) {
                                TimerState.IDLE -> "Ready"
                                TimerState.RUNNING -> "Remaining"
                                TimerState.PAUSED -> "Paused"
                                TimerState.COMPLETED -> "Done!"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            letterSpacing = 2.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = timeDisplay,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 80.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // End time indicator
                        if (timerState != TimerState.COMPLETED) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = Primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Ends at $endTime",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            // Task card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                        )
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Box(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Brush,
                                    contentDescription = null,
                                    tint = Primary
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Current Task",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Design System Update",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                    IconButton(onClick = { }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Control buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Reset button (only show when timer has been used)
                if (timerState != TimerState.IDLE) {
                    OutlinedButton(
                        onClick = {
                            timerState = TimerState.IDLE
                            timeRemainingSeconds = selectedSession.durationMinutes * 60
                        },
                        modifier = Modifier
                            .height(64.dp)
                            .weight(0.3f),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onBackground
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                
                // Start/Pause button
                Button(
                    onClick = {
                        timerState = when (timerState) {
                            TimerState.IDLE -> TimerState.RUNNING
                            TimerState.RUNNING -> TimerState.PAUSED
                            TimerState.PAUSED -> TimerState.RUNNING
                            TimerState.COMPLETED -> {
                                timeRemainingSeconds = selectedSession.durationMinutes * 60
                                TimerState.RUNNING
                            }
                        }
                    },
                    modifier = Modifier
                        .height(64.dp)
                        .weight(if (timerState != TimerState.IDLE) 0.7f else 1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when (timerState) {
                            TimerState.RUNNING -> Orange
                            else -> Primary
                        },
                        contentColor = OnPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 12.dp
                    )
                ) {
                    Icon(
                        imageVector = when (timerState) {
                            TimerState.IDLE -> Icons.Default.PlayArrow
                            TimerState.RUNNING -> Icons.Default.Pause
                            TimerState.PAUSED -> Icons.Default.PlayArrow
                            TimerState.COMPLETED -> Icons.Default.Refresh
                        },
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = when (timerState) {
                            TimerState.IDLE -> "Start ${selectedSession.label}"
                            TimerState.RUNNING -> "Pause"
                            TimerState.PAUSED -> "Resume"
                            TimerState.COMPLETED -> "Restart"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SessionTypeChip(
    text: String,
    selected: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Primary else Color.Transparent,
        shadowElevation = if (selected) 8.dp else 0.dp
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = when {
                selected -> OnPrimary
                !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}
