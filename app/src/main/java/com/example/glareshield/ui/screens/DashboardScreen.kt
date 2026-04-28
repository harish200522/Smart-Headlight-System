package com.example.glareshield.ui.screens

import android.graphics.Color as AndroidColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.glareshield.ui.theme.*
import com.example.glareshield.ui.viewmodel.MainViewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import java.util.Locale

@Composable
fun DashboardScreen(viewModel: MainViewModel) {
    val colorScheme = MaterialTheme.colorScheme
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "AI DIAGNOSTICS",
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = colorScheme.primary,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            text = "Intelligence Hub",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Futuristic Gauges
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IntelligenceGauge(
                label = "VISIBILITY INDEX",
                value = 94f,
                max = 100f,
                unit = "%",
                color = colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            IntelligenceGauge(
                label = "GLARE SUPPRESSION",
                value = 88f,
                max = 100f,
                unit = "%",
                color = colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Predictive Insights Section
        Text(
            text = "SYSTEM PREDICTIONS",
            style = MaterialTheme.typography.labelMedium,
            color = colorScheme.onSurfaceVariant,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
        )
        
        InsightModule(
            title = "Beam Optimization",
            desc = "AI suggests Low Beam for next 5km based on fog density.",
            icon = Icons.Default.AutoMode,
            tag = "Active"
        )

        Spacer(modifier = Modifier.height(16.dp))

        InsightModule(
            title = "Hardware Lifespan",
            desc = "LED modules operating at 98% efficiency. No recalibration needed.",
            icon = Icons.Default.Memory,
            tag = "Stable"
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Spectral Analysis Chart
        Text(
            text = "SPECTRAL LUMINOSITY FLOW",
            style = MaterialTheme.typography.labelMedium,
            color = colorScheme.onSurfaceVariant,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            shape = RoundedCornerShape(28.dp),
            color = colorScheme.surface,
            border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.18f))
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                SpectralLineChart(
                    primaryColor = colorScheme.primary,
                    isDarkTheme = colorScheme.background.luminance() < 0.5f
                )
            }
        }

        Spacer(modifier = Modifier.height(120.dp))
    }
}

@Composable
fun IntelligenceGauge(label: String, value: Float, max: Float, unit: String, color: Color, modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    val animatedProgress by animateFloatAsState(
        targetValue = value / max,
        animationSpec = tween(2000, easing = FastOutSlowInEasing),
        label = "Gauge"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(130.dp)) {
            Canvas(modifier = Modifier.size(100.dp)) {
                drawArc(
                    color = color.copy(alpha = 0.16f),
                    startAngle = 140f,
                    sweepAngle = 260f,
                    useCenter = false,
                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(color.copy(alpha = 0.3f), color)),
                    startAngle = 140f,
                    sweepAngle = 260f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format(Locale.getDefault(), "%.0f", value),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Light,
                    color = colorScheme.onBackground
                )
                Text(
                    text = unit,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = color.copy(alpha = 0.8f)
                )
            }
        }
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurfaceVariant,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun InsightModule(title: String, desc: String, icon: ImageVector, tag: String) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colorScheme.surface,
        border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.12f))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(colorScheme.primary.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = colorScheme.primary, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurface)
                Text(desc, fontSize = 12.sp, color = colorScheme.onSurfaceVariant, lineHeight = 16.sp)
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (tag == "Active") colorScheme.tertiary.copy(alpha = 0.2f) else colorScheme.onSurface.copy(alpha = 0.12f)
            ) {
                Text(
                    text = tag.uppercase(),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    color = if (tag == "Active") colorScheme.tertiary else colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SpectralLineChart(primaryColor: Color, isDarkTheme: Boolean) {
    val colorHex = String.format("#%06X", 0xFFFFFF and primaryColor.toArgb())
    val axisTextColor = if (isDarkTheme) AndroidColor.parseColor("#B0B0B0") else AndroidColor.parseColor("#5C5C5C")
    val gridColor = if (isDarkTheme) AndroidColor.parseColor("#33FFFFFF") else AndroidColor.parseColor("#22000000")
    AndroidView(
        factory = { context ->
            LineChart(context).apply {
                description.isEnabled = false
                legend.isEnabled = false
                setTouchEnabled(false)
                setDrawGridBackground(false)
                
                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    textColor = axisTextColor
                    setDrawGridLines(false)
                    setDrawAxisLine(false)
                    textSize = 8f
                }
                
                axisLeft.apply {
                    textColor = axisTextColor
                    setDrawGridLines(true)
                    this.gridColor = gridColor
                    setDrawAxisLine(false)
                    textSize = 8f
                }
                
                axisRight.isEnabled = false
                
                val entries = listOf(
                    Entry(0f, 40f), Entry(1f, 48f), Entry(2f, 42f),
                    Entry(3f, 60f), Entry(4f, 55f), Entry(5f, 75f),
                    Entry(6f, 70f), Entry(7f, 85f)
                )
                
                val dataSet = LineDataSet(entries, "").apply {
                    color = AndroidColor.parseColor(colorHex)
                    lineWidth = 2.5f
                    setDrawCircles(true)
                    setCircleColor(AndroidColor.parseColor(colorHex))
                    circleRadius = 3f
                    setDrawFilled(true)
                    fillColor = AndroidColor.parseColor(colorHex)
                    fillAlpha = 20
                    mode = LineDataSet.Mode.CUBIC_BEZIER
                    setDrawValues(false)
                }
                
                data = LineData(dataSet)
                animateX(1500)
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}
