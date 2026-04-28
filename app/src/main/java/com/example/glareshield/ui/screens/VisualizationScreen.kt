package com.example.glareshield.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.glareshield.ui.theme.*
import com.example.glareshield.ui.viewmodel.MainViewModel
import java.util.Locale

@Composable
fun VisualizationScreen(viewModel: MainViewModel) {
    val colorScheme = MaterialTheme.colorScheme
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "ADVANCED VISUALS",
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = colorScheme.primary,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            text = "Sensor Dynamics",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Large Circular Light Intensity Gauge
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            LightIntensityGauge(
                value = viewModel.lightIntensity.toFloat(),
                primaryColor = colorScheme.primary,
                onBackgroundColor = colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Dynamic Warning Indicator
        if (viewModel.lightIntensity > 850) {
            GlareWarning(errorColor = colorScheme.error, onBackgroundColor = colorScheme.onBackground)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Status Counters
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            VisualStatCard(
                label = "Raw Sensor",
                value = "${viewModel.lightIntensity}",
                icon = Icons.Default.FlashOn,
                modifier = Modifier.weight(1f)
            )
            VisualStatCard(
                label = "Beam Ring",
                value = if (viewModel.isHighBeamOn) "100%" else if (viewModel.isLowBeamOn) "40%" else "0%",
                icon = Icons.Default.LightMode,
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun LightIntensityGauge(value: Float, primaryColor: Color, onBackgroundColor: Color) {
    val animatedValue by animateFloatAsState(
        targetValue = value / 1000f,
        animationSpec = tween(1500, easing = FastOutSlowInEasing),
        label = "Gauge"
    )

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(240.dp)) {
        // Background Glow
        Box(
            modifier = Modifier
                .size(180.dp)
                .blur(40.dp)
                .background(primaryColor.copy(alpha = 0.1f * animatedValue), CircleShape)
        )

        Canvas(modifier = Modifier.size(200.dp)) {
            // Track
            drawArc(
                color = onBackgroundColor.copy(alpha = 0.1f),
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
            )
            // Value
            drawArc(
                brush = Brush.sweepGradient(listOf(primaryColor.copy(alpha = 0.2f), primaryColor)),
                startAngle = 140f,
                sweepAngle = 260f * animatedValue,
                useCenter = false,
                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = String.format(Locale.getDefault(), "%.0f", value),
                fontSize = 48.sp,
                fontWeight = FontWeight.Light,
                color = onBackgroundColor
            )
            Text(
                text = "LUMENS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = primaryColor,
                letterSpacing = 2.sp
            )
        }
    }
}

@Composable
fun GlareWarning(errorColor: Color, onBackgroundColor: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = errorColor.copy(alpha = 0.14f),
        border = androidx.compose.foundation.BorderStroke(1.dp, errorColor.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = errorColor)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("HIGH GLARE DETECTED", fontWeight = FontWeight.Black, fontSize = 12.sp, color = errorColor)
                Text("System auto-adjusting beam pattern", fontSize = 11.sp, color = onBackgroundColor.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
fun VisualStatCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = androidx.compose.foundation.BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.16f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Icon(icon, contentDescription = null, tint = colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(label.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurface)
        }
    }
}
