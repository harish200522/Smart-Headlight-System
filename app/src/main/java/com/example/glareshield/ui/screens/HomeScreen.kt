package com.example.glareshield.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.glareshield.ui.theme.*
import com.example.glareshield.ui.viewmodel.MainViewModel
import java.util.Locale

@Composable
fun HomeScreen(viewModel: MainViewModel) {
    val colorScheme = MaterialTheme.colorScheme
    val isLowLight = viewModel.lightConditionText.contains("Low Light", ignoreCase = true)
    val targetIntensityProgress = when {
        viewModel.lightConditionText.contains("Bright Light", ignoreCase = true) -> 1f
        isLowLight -> 0.15f
        else -> (viewModel.lightIntensity / 1000f).coerceIn(0f, 1f)
    }

    val animatedIntensityProgress by animateFloatAsState(
        targetValue = targetIntensityProgress,
        animationSpec = tween(durationMillis = 420),
        label = "LightIntensityProgress"
    )

    val animatedBackground by animateColorAsState(
        targetValue = if (isLowLight) Color(0xFF111827) else colorScheme.background,
        animationSpec = tween(durationMillis = 420),
        label = "HomeBackground"
    )

    val ambientGlowColor by animateColorAsState(
        targetValue = if (isLowLight) Color(0xFF60A5FA).copy(alpha = 0.12f) else AutoYellow.copy(alpha = 0.08f),
        animationSpec = tween(durationMillis = 420),
        label = "AmbientGlow"
    )

    val iconAlpha by animateFloatAsState(
        targetValue = if (isLowLight) 1f else 0.95f,
        animationSpec = tween(durationMillis = 380),
        label = "LightIconAlpha"
    )

    LaunchedEffect(Unit) {
        viewModel.enterAutoMode()
    }
    
    Box(modifier = Modifier.fillMaxSize().background(animatedBackground)) {
        // Ambient luxury glow
        Box(
            modifier = Modifier
                .size(450.dp)
                .align(Alignment.TopEnd)
                .offset(x = 180.dp, y = (-120).dp)
                .blur(120.dp)
                .background(ambientGlowColor, CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            HeaderBlock()
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Central Vehicle HUD Visualization
            VehicleHologram(viewModel)
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "SYSTEM TELEMETRY",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                color = AutoYellow
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                TelemetryModule(
                    label = "INTENSITY",
                    value = "${viewModel.lightIntensity}",
                    unit = "LX",
                    icon = Icons.Default.LightMode,
                    modifier = Modifier.weight(1f)
                )
                TelemetryModule(
                    label = "RESERVE",
                    value = String.format(Locale.getDefault(), "%.1f", viewModel.batteryVoltage),
                    unit = "V",
                    icon = Icons.Default.Bolt,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            AnimatedContent(
                targetState = isLowLight,
                transitionSpec = {
                    fadeIn(animationSpec = tween(360)) togetherWith
                        fadeOut(animationSpec = tween(300))
                },
                label = "LightIconTransition"
            ) { dark ->
                Icon(
                    imageVector = if (dark) Icons.Default.DarkMode else Icons.Default.LightMode,
                    contentDescription = if (dark) "Low Light" else "Bright Light",
                    tint = if (dark) Color(0xFF93C5FD) else AutoYellow,
                    modifier = Modifier
                        .size(42.dp)
                        .alpha(iconAlpha)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LightIntensityBar(
                progress = animatedIntensityProgress,
                isLowLight = isLowLight
            )

            Spacer(modifier = Modifier.height(10.dp))

            LightConditionStatus(viewModel.lightConditionText)

            Spacer(modifier = Modifier.height(16.dp))
            
            VLinkStatus(viewModel.isConnected)
        }
    }
}

@Composable
fun LightIntensityBar(progress: Float, isLowLight: Boolean) {
    val barColor by animateColorAsState(
        targetValue = if (isLowLight) Color(0xFF64748B) else Color(0xFFFFB300),
        animationSpec = tween(durationMillis = 380),
        label = "LightBarColor"
    )

    val trackColor by animateColorAsState(
        targetValue = if (isLowLight) Color(0xFF1E293B).copy(alpha = 0.55f) else Color(0xFF3F2F00).copy(alpha = 0.45f),
        animationSpec = tween(durationMillis = 380),
        label = "LightBarTrackColor"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, barColor.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(
                text = "LIGHT INTENSITY",
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = barColor,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = barColor,
                trackColor = trackColor
            )
        }
    }
}

@Composable
fun LightConditionStatus(lightConditionText: String) {
    val statusColor = when {
        lightConditionText.contains("Low Light", ignoreCase = true) -> Color(0xFF4A90E2)
        lightConditionText.contains("Bright Light", ignoreCase = true) -> Color(0xFFFFD54F)
        else -> PlatinumGray.copy(alpha = 0.7f)
    }

    val animatedStatusColor by animateColorAsState(
        targetValue = statusColor,
        animationSpec = tween(durationMillis = 380),
        label = "StatusColor"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = AutoGray.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, animatedStatusColor.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "LIGHT CONDITION",
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                color = PlatinumGray.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            AnimatedContent(
                targetState = lightConditionText,
                transitionSpec = {
                    fadeIn(animationSpec = tween(320)) togetherWith
                        fadeOut(animationSpec = tween(240))
                },
                label = "LightConditionText"
            ) { textValue ->
                Text(
                    text = textValue,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = animatedStatusColor
                )
            }
        }
    }
}

@Composable
fun HeaderBlock() {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "COMMANDER ACTIVE",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = AutoYellow,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "System Online",
                fontSize = 26.sp,
                fontWeight = FontWeight.Light,
                color = colorScheme.onBackground
            )
        }
    }
}

@Composable
fun VehicleHologram(viewModel: MainViewModel) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(AutoGray.copy(alpha = 0.5f))
            .border(BorderStroke(1.dp, AutoYellow.copy(alpha = 0.18f)), RoundedCornerShape(32.dp)),
        contentAlignment = Alignment.Center
    ) {
        // Holographic vehicle effect
        Icon(
            imageVector = Icons.Default.DirectionsCar,
            contentDescription = null,
            modifier = Modifier.size(160.dp).blur(2.dp),
            tint = AutoYellow.copy(alpha = 0.03f)
        )
        Icon(
            imageVector = Icons.Default.DirectionsCar,
            contentDescription = null,
            modifier = Modifier.size(150.dp),
            tint = AutoYellow.copy(alpha = 0.08f)
        )
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AnimatedContent(
                targetState = when {
                    viewModel.isHighBeamOn -> "HIGH BEAM ENGAGED"
                    viewModel.isLowBeamOn -> "LOW BEAM ENGAGED"
                    else -> "NEUTRAL STANDBY"
                },
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith
                    fadeOut(animationSpec = tween(300))
                },
                label = "BeamStatus"
            ) { text: String ->
                Text(
                    text = text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = if (text.contains("ENGAGED")) AutoYellow else PlatinumGray.copy(alpha = 0.5f),
                    letterSpacing = 2.sp
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (viewModel.isFogLightOn) {
                Surface(
                    shape = CircleShape,
                    color = AutoYellow.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, AutoYellow.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(6.6.dp).background(AutoYellow, CircleShape))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "FOG LIGHT ACTIVE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = AutoYellow
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TelemetryModule(label: String, value: String, unit: String, icon: ImageVector, modifier: Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Icon(icon, contentDescription = null, tint = AutoYellow, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurface.copy(alpha = 0.72f))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, fontSize = 24.sp, fontWeight = FontWeight.Light, color = colorScheme.onSurface)
                Spacer(modifier = Modifier.width(4.dp))
                Text(unit, fontSize = 11.sp, color = colorScheme.onSurface.copy(alpha = 0.72f), modifier = Modifier.padding(bottom = 4.dp))
            }
        }
    }
}

@Composable
fun VLinkStatus(isConnected: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = if (isConnected) SuccessGreen.copy(alpha = 0.12f) else ErrorRed.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, (if (isConnected) SuccessGreen else ErrorRed).copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(if (isConnected) SuccessGreen else ErrorRed, CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = if (isConnected) "V-LINK SECURE ENCRYPTION" else "V-LINK SIGNAL LOST",
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = if (isConnected) SuccessGreen else ErrorRed,
                letterSpacing = 1.sp
            )
        }
    }
}
