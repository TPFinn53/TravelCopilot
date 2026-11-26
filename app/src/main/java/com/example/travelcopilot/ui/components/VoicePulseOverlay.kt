package com.example.travelcopilot.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import com.example.travelcopilot.core.voice.VoiceState

@Composable
fun VoicePulseOverlay(
    state: VoiceState,
    amplitude: Float,
    modifier: Modifier = Modifier
) {
    if (state == VoiceState.IDLE) return

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    
    // Background pulse for "presence"
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    // Dynamic scale based on real-time audio amplitude
    val dynamicScale = remember(amplitude) {
        1f + (amplitude * 1.5f).coerceIn(0f, 2f)
    }

    // Smooth transition for the dynamic scale
    val animatedScale by animateFloatAsState(
        targetValue = if (state == VoiceState.SPEAKING || state == VoiceState.LISTENING) dynamicScale else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "animatedScale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = 160.dp), // Positioned above bottom cards
        contentAlignment = Alignment.BottomCenter
    ) {
        // Outer glowing ring (Constant pulse)
        Box(
            modifier = Modifier
                .size(72.dp)
                .scale(pulseScale)
                .background(
                    color = getStatusColor(state).copy(alpha = 0.15f),
                    shape = CircleShape
                )
        )

        // Middle reactive ring (Amplitude based)
        Box(
            modifier = Modifier
                .size(56.dp)
                .scale(animatedScale)
                .background(
                    color = getStatusColor(state).copy(alpha = 0.3f),
                    shape = CircleShape
                )
        )

        // Inner solid core
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(
                    color = getStatusColor(state),
                    shape = CircleShape
                )
        )
    }
}

@Composable
private fun getStatusColor(state: VoiceState): androidx.compose.ui.graphics.Color {
    return when (state) {
        VoiceState.LISTENING -> MaterialTheme.colorScheme.secondary
        VoiceState.PROCESSING -> MaterialTheme.colorScheme.tertiary
        VoiceState.SPEAKING -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline
    }
}
