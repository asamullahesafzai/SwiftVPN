package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ConnectionStatus
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun VpnConnectButton(
    status: ConnectionStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "vpn_pulse")

    // Pulsing outer ripple animation
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    // Rotating radar sweep during connecting
    val rotateAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_rotate"
    )

    val glowColor by animateColorAsState(
        targetValue = when (status) {
            ConnectionStatus.CONNECTED -> StatusGreen
            ConnectionStatus.CONNECTING, ConnectionStatus.RECONNECTING -> StatusAmber
            ConnectionStatus.DISCONNECTING -> StatusRed
            ConnectionStatus.DISCONNECTED -> NeonCyan
        },
        animationSpec = tween(500),
        label = "glow_color"
    )

    val buttonGradient = when (status) {
        ConnectionStatus.CONNECTED -> listOf(
            Color(0xFF0D3315),
            Color(0xFF155222),
            Color(0xFF0A2610)
        )
        ConnectionStatus.CONNECTING, ConnectionStatus.RECONNECTING -> listOf(
            Color(0xFF382500),
            Color(0xFF523600),
            Color(0xFF261900)
        )
        ConnectionStatus.DISCONNECTING -> listOf(
            Color(0xFF3A0D12),
            Color(0xFF54151B),
            Color(0xFF26080B)
        )
        ConnectionStatus.DISCONNECTED -> listOf(
            Color(0xFF161922),
            Color(0xFF212633),
            Color(0xFF12141C)
        )
    }

    Box(
        modifier = modifier.size(240.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer pulsing ring when connecting or connected
        if (status == ConnectionStatus.CONNECTED || status == ConnectionStatus.CONNECTING) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(pulseScale)
            ) {
                drawCircle(
                    color = glowColor.copy(alpha = pulseAlpha),
                    style = Stroke(width = 4.dp.toPx())
                )
            }
        }

        // Secondary subtle outer ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = glowColor.copy(alpha = 0.15f),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        // Main clickable circle button
        Box(
            modifier = Modifier
                .size(190.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = CircleShape,
                    ambientColor = glowColor,
                    spotColor = glowColor
                )
                .clip(CircleShape)
                .background(Brush.radialGradient(buttonGradient))
                .border(
                    width = 3.dp,
                    brush = Brush.sweepGradient(
                        listOf(glowColor, glowColor.copy(alpha = 0.4f), glowColor)
                    ),
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true, color = glowColor),
                    onClick = onClick
                )
                .testTag("vpn_connect_button"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (status) {
                    ConnectionStatus.DISCONNECTED -> {
                        Icon(
                            imageVector = Icons.Default.PowerSettingsNew,
                            contentDescription = "Connect to VPN",
                            tint = NeonCyan,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "CONNECT",
                            color = TextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = "âš¡ WireGuard",
                            color = CyberCyan.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    ConnectionStatus.CONNECTING, ConnectionStatus.RECONNECTING -> {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Securing Tunnel",
                            tint = StatusAmber,
                            modifier = Modifier
                                .size(54.dp)
                                .rotate(rotateAngle)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "SECURING...",
                            color = StatusAmber,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    }
                    ConnectionStatus.CONNECTED -> {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Connected",
                            tint = StatusGreen,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "CONNECTED",
                            color = StatusGreen,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = "Tap to stop",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    ConnectionStatus.DISCONNECTING -> {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Disconnecting",
                            tint = StatusRed,
                            modifier = Modifier
                                .size(54.dp)
                                .rotate(rotateAngle)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "STOPPING...",
                            color = StatusRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

