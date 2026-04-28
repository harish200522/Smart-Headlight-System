package com.example.glareshield.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.glareshield.ui.navigation.Screen
import com.example.glareshield.ui.theme.AutoBlack
import com.example.glareshield.ui.theme.AutoYellow

data class ServiceCategory(
    val name: String,
    val icon: ImageVector,
    val description: String
)

@Composable
fun ServicesScreen(navController: NavController) {
    val colorScheme = MaterialTheme.colorScheme
    val categories = listOf(
        ServiceCategory("Car Wash", Icons.Default.LocalCarWash, "Premium interior & exterior cleaning"),
        ServiceCategory("Oil Change", Icons.Default.Build, "Full synthetic oil & filter replacement"),
        ServiceCategory("Tire Service", Icons.Default.Settings, "Rotation, balancing & replacement"),
        ServiceCategory("Repair", Icons.Default.Handyman, "Complete engine & mechanical diagnostic"),
        ServiceCategory("Battery", Icons.Default.BatteryChargingFull, "Testing & replacement services"),
        ServiceCategory("Brakes", Icons.Default.Circle, "Brake pad & disc inspection")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Text(
            text = "Service Categories",
            color = colorScheme.onBackground,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Select a service for your vehicle",
            color = colorScheme.onSurface.copy(alpha = 0.7f),
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(categories) { category ->
                ServiceCategoryCard(category) {
                    navController.navigate(Screen.Confirmation.route)
                }
            }
        }
    }
}

@Composable
fun ServiceCategoryCard(category: ServiceCategory, onClick: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(AutoYellow.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    tint = AutoYellow,
                    modifier = Modifier.size(28.dp)
                )
            }
            
            Column {
                Text(
                    text = category.name,
                    color = AutoBlack,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = category.description,
                    color = colorScheme.onSurface.copy(alpha = 0.72f),
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                )
            }
        }
    }
}
