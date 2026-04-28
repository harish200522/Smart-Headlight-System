package com.example.glareshield

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.glareshield.di.RepositoryProvider
import com.example.glareshield.ui.navigation.Screen
import com.example.glareshield.ui.screens.*
import com.example.glareshield.ui.theme.*
import com.example.glareshield.ui.viewmodel.MainViewModel
import com.example.glareshield.service.VoiceRecognitionService
import com.example.glareshield.service.VoiceAssistantState

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Toast.makeText(this, "Microphone access enabled!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Permission required for voice commands.", Toast.LENGTH_LONG).show()
        }
    }

    private val requestBluetoothPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val allGranted = result.values.all { it }
        if (allGranted) {
            Toast.makeText(this, "Bluetooth permissions enabled", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Bluetooth permissions are required to connect ESP32", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        RepositoryProvider.initializeRepositories(this)
        
        setContent {
            val mainViewModel: MainViewModel = viewModel()
            GlareShieldTheme(darkTheme = mainViewModel.isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainApp(
                        viewModel = mainViewModel,
                        requestMicrophonePermission = ::requestMicrophonePermission,
                        requestBluetoothPermissions = ::requestBluetoothPermissions
                    )
                }
            }
        }
    }

    private fun requestMicrophonePermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun requestBluetoothPermissions() {
        val permissions = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN)
        } else {
            arrayOf(Manifest.permission.BLUETOOTH, Manifest.permission.BLUETOOTH_ADMIN)
        }
        requestBluetoothPermissionLauncher.launch(permissions)
    }
}

@Composable
fun MainApp(
    viewModel: MainViewModel,
    requestMicrophonePermission: () -> Unit,
    requestBluetoothPermissions: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val context = navController.context

    val showBottomBar = currentDestination?.route !in listOf(Screen.Login.route, Screen.Register.route)
    
    // Voice Assistant is now persistent based on User Preferences
    val voiceServiceEnabled = viewModel.isVoiceAssistantEnabled

    // Observe navigation requests from Voice Assistant
    LaunchedEffect(VoiceAssistantState.navigationRequest) {
        VoiceAssistantState.navigationRequest?.let { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
            VoiceAssistantState.navigationRequest = null // Clear request
        }
    }

    // Observe final recognized commands and pass them to ViewModel
    LaunchedEffect(VoiceAssistantState.latestCommand) {
        VoiceAssistantState.latestCommand?.let { command ->
            viewModel.processVoiceCommand(command)
            VoiceAssistantState.latestCommand = null // Consume command
        }
    }

    LaunchedEffect(viewModel.isLoggedIn) {
        if (viewModel.isLoggedIn) {
            if (currentDestination?.route == Screen.Login.route || currentDestination?.route == Screen.Register.route) {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            }
        } else {
            if (currentDestination?.route != Screen.Login.route && currentDestination?.route != Screen.Register.route) {
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    LaunchedEffect(voiceServiceEnabled) {
        val intent = Intent(context, VoiceRecognitionService::class.java)
        if (voiceServiceEnabled) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } else {
                requestMicrophonePermission()
                viewModel.updateVoiceAssistantEnabled(false)
            }
        } else {
            context.stopService(intent)
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 24.dp, start = 16.dp, end = 16.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().height(76.dp),
                        shape = RoundedCornerShape(38.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                        tonalElevation = 16.dp,
                        border = BorderStroke(1.dp, BrightYellow.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NavigationItem(Screen.Home, currentDestination, navController)
                            NavigationItem(Screen.Control, currentDestination, navController)
                            Spacer(modifier = Modifier.width(84.dp))
                            NavigationItem(Screen.Visualization, currentDestination, navController)
                            NavigationItem(Screen.Settings, currentDestination, navController)
                        }
                    }
                    
                    // Voice Assistant Hub - Reactive UI like Google Assistant
                    Box(
                        modifier = Modifier.offset(y = (-20).dp).width(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val isAwake = VoiceAssistantState.isAwake
                        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                        val scale by infiniteTransition.animateFloat(
                            initialValue = 1.0f,
                            targetValue = if (isAwake) 1.5f else 1.2f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(if (isAwake) 600 else 1200),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "scale"
                        )
                        
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .graphicsLayer(scaleX = scale, scaleY = scale)
                                .background(
                                    if (isAwake) SuccessGreen.copy(alpha = 0.2f) else BrightYellow.copy(alpha = 0.1f), 
                                    CircleShape
                                )
                        )
                        
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            FloatingActionButton(
                                onClick = { 
                                    val newState = !viewModel.isVoiceAssistantEnabled
                                    viewModel.updateVoiceAssistantEnabled(newState)
                                    Toast.makeText(context, if (newState) "Assistant Active" else "Assistant Paused", Toast.LENGTH_SHORT).show()
                                },
                                shape = CircleShape,
                                containerColor = if (isAwake) SuccessGreen else BrightYellow,
                                contentColor = Color.Black,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Icon(
                                    imageVector = if (isAwake) Icons.Default.Hearing else Icons.Default.Mic, 
                                    contentDescription = "Voice Hub", 
                                    modifier = Modifier.size(if (isAwake) 36.dp else 30.dp)
                                )
                            }
                            
                            // Visual feedback for recognized text and status
                            Column(
                                modifier = Modifier.padding(top = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = VoiceAssistantState.assistantStatus,
                                    fontSize = 11.sp,
                                    color = if (isAwake) SuccessGreen else BrightYellow,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                
                                AnimatedVisibility(
                                    visible = isAwake && VoiceAssistantState.recognizedText.isNotEmpty(),
                                    enter = fadeIn() + expandVertically(),
                                    exit = fadeOut() + shrinkVertically()
                                ) {
                                    Text(
                                        text = "\"${VoiceAssistantState.recognizedText}\"",
                                        fontSize = 10.sp,
                                        color = Color.Gray,
                                        fontWeight = FontWeight.Normal,
                                        modifier = Modifier.padding(top = 2.dp),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (viewModel.isLoggedIn) Screen.Home.route else Screen.Login.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) { LoginScreen(viewModel, { navController.navigate(Screen.Home.route) }, { navController.navigate(Screen.Register.route) }) }
            composable(Screen.Register.route) { RegisterScreen(viewModel, { navController.navigate(Screen.Login.route) }, { navController.navigate(Screen.Login.route) }) }
            composable(Screen.Home.route) { HomeScreen(viewModel) }
            composable(Screen.Control.route) { ManualControlScreen(viewModel) }
            composable(Screen.Visualization.route) { VisualizationScreen(viewModel) }
            composable(Screen.Settings.route) { 
                SettingsScreen(
                    viewModel = viewModel,
                    voiceRecognitionEnabled = viewModel.isVoiceAssistantEnabled,
                    onVoiceRecognitionChanged = { viewModel.updateVoiceAssistantEnabled(it) },
                    onRequestBluetoothPermissions = requestBluetoothPermissions,
                    onLogout = { viewModel.logout() }
                )
            }
        }
    }
}

@Composable
fun NavigationItem(screen: Screen, currentDestination: NavDestination?, navController: NavController) {
    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
    val color = if (selected) BrightYellow else Color.Gray.copy(alpha = 0.5f)
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { 
                navController.navigate(screen.route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            .padding(8.dp)
    ) {
        val icon = when(screen.route) {
            Screen.Home.route -> Icons.Default.Home
            Screen.Control.route -> Icons.Default.Memory
            Screen.Visualization.route -> Icons.Default.Dashboard
            Screen.Settings.route -> Icons.Default.Settings
            else -> Icons.Default.Mic
        }
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        Text(screen.title.uppercase(), fontSize = 9.sp, color = color, fontWeight = FontWeight.Bold)
    }
}
