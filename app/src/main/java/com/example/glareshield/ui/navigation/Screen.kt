package com.example.glareshield.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Login : Screen("login", "Login")
    object Register : Screen("register", "Register")
    object Home : Screen("home", "Home", Icons.Default.Dashboard)
    object Control : Screen("control", "Control", Icons.Default.Tune)
    object Visualization : Screen("visualization", "HUD", Icons.Default.Adjust)
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.AutoGraph)
    object Services : Screen("services", "Services", Icons.Default.Build)
    object History : Screen("history", "History", Icons.Default.History)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object About : Screen("about", "About", Icons.Default.Info)
    object Confirmation : Screen("confirmation", "Confirmation")
}
