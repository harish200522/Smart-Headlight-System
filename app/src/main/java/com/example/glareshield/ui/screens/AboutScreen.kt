package com.example.glareshield.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.glareshield.ui.theme.AutoYellow

@Composable
fun AboutScreen() {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "ABOUT PROJECT",
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = AutoYellow,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            text = "GlareShield System",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(32.dp))

        AboutSection(
            title = "System Explanation",
            content = "GlareShield is an advanced sensor-based automatic headlight beam adjustment system. It utilizes LDR sensors and an ESP32 microcontroller to detect ambient light conditions and adjust vehicle headlights in real-time, preventing glare for oncoming traffic while maintaining optimal visibility for the driver."
        )

        Spacer(modifier = Modifier.height(24.dp))

        AboutSection(
            title = "Hardware Components",
            content = "• ESP32 Microcontroller\n• LDR Light Sensors\n• High-Power LED Modules\n• Bluetooth 4.0 Interface\n• Custom PCB Control Board"
        )

        Spacer(modifier = Modifier.height(24.dp))

        AboutSection(
            title = "Development Team",
            content = "Led by Deepak Saravanan and the GlareShield engineering team. Focused on automotive safety and intelligent lighting solutions."
        )

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "Version 1.0.0 (Stable Build)",
            color = colorScheme.onSurface.copy(alpha = 0.6f),
            fontSize = 12.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun AboutSection(title: String, content: String) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title.uppercase(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = AutoYellow,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = content,
                fontSize = 14.sp,
                color = colorScheme.onSurface.copy(alpha = 0.85f),
                lineHeight = 20.sp
            )
        }
    }
}
