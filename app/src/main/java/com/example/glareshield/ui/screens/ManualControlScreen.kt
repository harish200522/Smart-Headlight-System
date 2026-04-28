package com.example.glareshield.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.glareshield.ui.theme.*
import com.example.glareshield.ui.viewmodel.MainViewModel

@Composable
fun ManualControlScreen(viewModel: MainViewModel) {
    val colorScheme = MaterialTheme.colorScheme

    LaunchedEffect(Unit) {
        viewModel.enterManualMode()
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "COMMAND CENTER",
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = AutoYellow,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            text = "Manual Overrides",
            fontSize = 28.sp,
            fontWeight = FontWeight.Light,
            color = colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(48.dp))

        BeamActionButton(
            title = "HIGH BEAM",
            icon = Icons.Default.Highlight,
            onClick = { viewModel.setHighBeam(true) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        BeamActionButton(
            title = "LOW BEAM",
            icon = Icons.Default.LightMode,
            onClick = { viewModel.setLowBeam(true) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        BeamActionButton(
            title = "FOG ON",
            icon = Icons.Default.Cloud,
            onClick = { viewModel.setFogLight(true) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        BeamActionButton(
            title = "FOG OFF",
            icon = Icons.Default.CloudOff,
            onClick = { viewModel.setFogLight(false) }
        )

        Spacer(modifier = Modifier.weight(1f))
        
        // Assistant Hint
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colorScheme.surfaceVariant.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.12f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.AutoMode, contentDescription = null, tint = AutoYellow, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Say 'AUTOMATIC' to restore smart control",
                    fontSize = 10.sp,
                    color = colorScheme.onSurface.copy(alpha = 0.72f),
                    letterSpacing = 1.sp
                )
            }
        }
        
        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun BeamActionButton(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AutoYellow,
            contentColor = Color.Black
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
fun ControlHexTile(
    title: String,
    isActive: Boolean,
    onToggle: () -> Unit,
    activeColor: Color,
    icon: ImageVector
) {
    val colorScheme = MaterialTheme.colorScheme
    val animatedElevation by animateDpAsState(if (isActive) 12.dp else 2.dp, label = "elevation")
    val animatedGlow by animateColorAsState(if (isActive) activeColor.copy(alpha = 0.15f) else Color.Transparent, label = "glow")

    Surface(
        onClick = onToggle,
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        shape = RoundedCornerShape(24.dp),
        color = if (isActive) colorScheme.surfaceVariant.copy(alpha = 0.7f) else colorScheme.surface,
        border = BorderStroke(
            1.dp, 
            if (isActive) activeColor else colorScheme.onSurface.copy(alpha = 0.12f)
        ),
        shadowElevation = animatedElevation
    ) {
        Box(modifier = Modifier.fillMaxSize().background(animatedGlow)) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = if (isActive) activeColor.copy(alpha = 0.12f) else colorScheme.onSurface.copy(alpha = 0.06f),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isActive) activeColor else PlatinumGray.copy(alpha = 0.6f),
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    Column {
                        Text(
                            text = title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isActive) colorScheme.onSurface else colorScheme.onSurface.copy(alpha = 0.75f),
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = if (isActive) "SYSTEM ENGAGED" else "STANDBY",
                            fontSize = 10.sp,
                            color = if (isActive) activeColor else PlatinumGray.copy(alpha = 0.3f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                // Futuristic Switch
                Box(
                    modifier = Modifier
                        .size(width = 48.dp, height = 24.dp)
                        .clip(CircleShape)
                        .background(if (isActive) activeColor.copy(alpha = 0.2f) else colorScheme.onSurface.copy(alpha = 0.1f))
                        .border(1.dp, if (isActive) activeColor else Color.Transparent, CircleShape),
                    contentAlignment = if (isActive) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (isActive) activeColor else PlatinumGray.copy(alpha = 0.6f))
                    )
                }
            }
        }
    }
}
