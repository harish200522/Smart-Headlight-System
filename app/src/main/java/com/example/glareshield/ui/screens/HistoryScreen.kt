package com.example.glareshield.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.glareshield.ui.theme.AutoBlack
import com.example.glareshield.ui.theme.AutoYellow

data class ServiceHistory(
    val id: String,
    val service: String,
    val date: String,
    val status: String,
    val cost: String
)

@Composable
fun HistoryScreen() {
    val colorScheme = MaterialTheme.colorScheme
    val historyItems = listOf(
        ServiceHistory("#GS-1024", "Premium Car Wash", "Oct 12, 2024", "Completed", "$45.00"),
        ServiceHistory("#GS-0988", "Full Synthetic Oil Change", "Sep 05, 2024", "Completed", "$89.99"),
        ServiceHistory("#GS-0842", "Brake Pad Replacement", "Aug 20, 2024", "Completed", "$210.00"),
        ServiceHistory("#GS-0711", "Tire Rotation", "Jul 15, 2024", "Completed", "$35.00")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Text(
            text = "Service History",
            color = colorScheme.onBackground,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Your past automotive excellence",
            color = colorScheme.onSurface.copy(alpha = 0.7f),
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            items(historyItems) { item ->
                HistoryCard(item)
            }
        }
    }
}

@Composable
fun HistoryCard(item: ServiceHistory) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(AutoBlack, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = AutoYellow,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.service,
                    color = AutoBlack,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "${item.date} • ${item.id}",
                    color = colorScheme.onSurface.copy(alpha = 0.72f),
                    fontSize = 12.sp
                )
            }
            
            Text(
                text = item.cost,
                color = AutoBlack,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp
            )
        }
    }
}
