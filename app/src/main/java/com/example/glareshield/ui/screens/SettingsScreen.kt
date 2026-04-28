package com.example.glareshield.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.glareshield.ui.theme.*
import com.example.glareshield.ui.viewmodel.MainViewModel

@Composable
fun SettingsScreen(
    viewModel: MainViewModel, 
    voiceRecognitionEnabled: Boolean,
    onVoiceRecognitionChanged: (Boolean) -> Unit,
    onRequestBluetoothPermissions: () -> Unit,
    onLogout: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var voiceCommandsExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        LaunchedEffect(Unit) {
            viewModel.refreshPairedDevices()
        }

        Text(
            text = "PREFERENCES",
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = LuxuryBlue,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            text = "Settings",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(32.dp))

        SettingsCard(title = "App Experience") {
            SettingsToggle(
                title = "Dark Mode",
                subtitle = "Luxury night-time interface",
                icon = Icons.Default.DarkMode,
                checked = viewModel.isDarkMode,
                onCheckedChange = { viewModel.updateDarkMode(it) }
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = colorScheme.onSurface.copy(alpha = 0.12f))
            SettingsToggle(
                title = "Auto Reconnect",
                subtitle = "Seamless vehicle pairing",
                icon = Icons.Default.Bluetooth,
                checked = viewModel.autoReconnectEnabled,
                onCheckedChange = { viewModel.updateAutoReconnectEnabled(it) }
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = colorScheme.onSurface.copy(alpha = 0.12f))
            SettingsToggle(
                title = "Voice Recognition",
                subtitle = "Say 'Hello Car' to activate voice commands",
                icon = Icons.Default.Mic,
                checked = voiceRecognitionEnabled,
                onCheckedChange = onVoiceRecognitionChanged
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        SettingsCard(title = "Bluetooth Connection") {
            BluetoothSectionCard(title = "Device Info") {
                OutlinedTextField(
                    value = viewModel.bluetoothMacAddress,
                    onValueChange = { viewModel.updateBluetoothMacAddress(it) },
                    label = { Text("HARDWARE ADDRESS", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LuxuryBlue,
                        unfocusedBorderColor = colorScheme.onSurface.copy(alpha = 0.22f),
                        focusedLabelColor = LuxuryBlue
                    ),
                    shape = RoundedCornerShape(14.dp),
                    leadingIcon = { Icon(Icons.Default.SettingsBluetooth, contentDescription = null, tint = LuxuryBlue) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (viewModel.isConnected) Color(0xFF123D24) else colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (viewModel.isConnected) Color(0xFF2E7D32) else colorScheme.onSurface.copy(alpha = 0.18f)
                    )
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text(
                            text = "Status: ${if (viewModel.isConnected) "Connected" else "Disconnected"}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (viewModel.isConnected) Color(0xFF7CFF9B) else colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Text(
                            text = viewModel.bluetoothStatus,
                            fontSize = 12.sp,
                            color = colorScheme.onSurface.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            BluetoothSectionCard(title = "Actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BluetoothActionButton(
                        title = "CONNECT",
                        modifier = Modifier.weight(1f),
                        containerColor = LuxuryBlue,
                        contentColor = Color.White,
                        onClick = {
                            onRequestBluetoothPermissions()
                            viewModel.connectToEsp32(viewModel.bluetoothMacAddress)
                        }
                    )
                    BluetoothActionButton(
                        title = "DISCONNECT",
                        modifier = Modifier.weight(1f),
                        containerColor = colorScheme.error.copy(alpha = 0.14f),
                        contentColor = colorScheme.error,
                        borderColor = colorScheme.error.copy(alpha = 0.5f),
                        onClick = { viewModel.disconnectEsp32() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            BluetoothSectionCard(title = "Paired Devices") {
                if (viewModel.pairedDevices.isEmpty()) {
                    Text(
                        text = "No paired devices found",
                        fontSize = 12.sp,
                        color = colorScheme.onSurface.copy(alpha = 0.75f)
                    )
                } else {
                    viewModel.pairedDevices.take(6).forEach { device ->
                        Surface(
                            onClick = {
                                viewModel.updateBluetoothMacAddress(device.address)
                                onRequestBluetoothPermissions()
                                viewModel.connectToEsp32(device.address)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = colorScheme.surfaceVariant.copy(alpha = 0.32f),
                            border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.16f))
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                Text(
                                    text = device.name ?: "Unknown Device",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.onSurface
                                )
                                Text(
                                    text = device.address,
                                    fontSize = 11.sp,
                                    color = colorScheme.onSurface.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        SettingsCard(title = "Voice Commands") {
            OutlinedButton(
                onClick = { voiceCommandsExpanded = !voiceCommandsExpanded },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.2f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = colorScheme.surfaceVariant.copy(alpha = 0.24f),
                    contentColor = colorScheme.onSurface
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (voiceCommandsExpanded) "Hide Voice Commands" else "Show Voice Commands",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = if (voiceCommandsExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null
                    )
                }
            }

            if (voiceCommandsExpanded) {
                Spacer(modifier = Modifier.height(14.dp))

                VoiceCommandGroup(
                    title = "Navigation",
                    commands = listOf(
                        "open home",
                        "open settings",
                        "open control",
                        "open dashboard",
                        "open visualization",
                        "open services",
                        "open history",
                        "open profile",
                        "open about"
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                VoiceCommandGroup(
                    title = "Lighting",
                    commands = listOf(
                        "high beam on",
                        "low beam on",
                        "fog on",
                        "fog off",
                        "all off"
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                VoiceCommandGroup(
                    title = "Bluetooth",
                    commands = listOf(
                        "connect esp32",
                        "connect <device name>",
                        "disconnect bluetooth",
                        "show paired devices"
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                VoiceCommandGroup(
                    title = "Settings",
                    commands = listOf(
                        "dark mode on",
                        "light mode on",
                        "auto reconnect on",
                        "auto reconnect off",
                        "voice assistant on",
                        "voice assistant off"
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        SettingsCard(title = "Information") {
            AboutRow(label = "Protocol Version", value = "v4.2.0-GS")
            AboutRow(label = "Hardware Build", value = "Titanium X1")
            AboutRow(label = "Last Sync", value = "2 mins ago")
            if (viewModel.userName.isNotEmpty()) {
                AboutRow(label = "Commander Name", value = viewModel.userName)
            }
            if (viewModel.vehicleModel.isNotEmpty()) {
                AboutRow(label = "Vehicle Model", value = viewModel.vehicleModel)
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = {
                viewModel.logout()
                onLogout()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colorScheme.error.copy(alpha = 0.1f)),
            contentPadding = PaddingValues(0.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = colorScheme.error)
                Spacer(modifier = Modifier.width(12.dp))
                Text("TERMINATE SESSION", color = colorScheme.error, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(120.dp))
    }
}

@Composable
fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    Column {
        Text(
            text = title.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface.copy(alpha = 0.72f),
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
        )
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colorScheme.surface,
            border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.12f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                content()
            }
        }
    }
}

@Composable
fun SettingsToggle(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = LuxuryBlue.copy(alpha = 0.1f),
                modifier = Modifier.size(40.dp)
            ) {
                Icon(icon, contentDescription = null, tint = LuxuryBlue, modifier = Modifier.padding(10.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurface)
                Text(text = subtitle, fontSize = 11.sp, color = colorScheme.onSurface.copy(alpha = 0.72f))
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = LuxuryBlue,
                checkedTrackColor = LuxuryBlue.copy(alpha = 0.3f),
                uncheckedThumbColor = colorScheme.onSurface.copy(alpha = 0.72f),
                uncheckedTrackColor = colorScheme.onSurface.copy(alpha = 0.3f)
            )
        )
    }
}

@Composable
fun BluetoothSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Column {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface.copy(alpha = 0.82f),
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colorScheme.surfaceVariant.copy(alpha = 0.2f),
            border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.12f)),
            tonalElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                content()
            }
        }
    }
}

@Composable
fun BluetoothActionButton(
    title: String,
    modifier: Modifier = Modifier,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color = Color.Transparent,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun AboutRow(label: String, value: String) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = colorScheme.onSurface.copy(alpha = 0.72f))
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurface)
    }
}

@Composable
fun VoiceCommandGroup(title: String, commands: List<String>) {
    val colorScheme = MaterialTheme.colorScheme
    Column {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        commands.forEach { command ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                shape = RoundedCornerShape(10.dp),
                color = colorScheme.surfaceVariant.copy(alpha = 0.28f),
                border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.12f))
            ) {
                Text(
                    text = command,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    fontSize = 12.sp,
                    color = colorScheme.onSurface.copy(alpha = 0.82f)
                )
            }
        }
    }
}
