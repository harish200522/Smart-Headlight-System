package com.example.glareshield.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.glareshield.ui.theme.ElectricBlue
import com.example.glareshield.ui.theme.DeepMidnight
import com.example.glareshield.ui.viewmodel.MainViewModel

@Composable
fun RegisterScreen(
    viewModel: MainViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            
            Text(
                text = "SYSTEM ENROLLMENT",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                color = ElectricBlue
            )
            Text(
                text = "Establish secure link with vehicle",
                fontSize = 12.sp,
                color = colorScheme.onBackground.copy(alpha = 0.72f)
            )

            Spacer(modifier = Modifier.height(48.dp))

            if (viewModel.authError.isNotEmpty()) {
                Text(
                    text = viewModel.authError,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colorScheme.surface.copy(alpha = 0.4f))
                    .border(1.dp, colorScheme.onSurface.copy(alpha = 0.18f), RoundedCornerShape(24.dp))
                    .padding(24.dp)
            ) {
                RegisterField(value = name, onValueChange = { name = it }, label = "USERNAME", icon = Icons.Default.Person, enabled = !viewModel.authLoading)
                Spacer(modifier = Modifier.height(16.dp))
                RegisterField(value = email, onValueChange = { email = it }, label = "EMAIL ADDRESS", icon = Icons.Default.Email, enabled = !viewModel.authLoading)
                Spacer(modifier = Modifier.height(16.dp))
                RegisterField(value = password, onValueChange = { password = it }, label = "PASSWORD", icon = Icons.Default.Security, isPassword = true, enabled = !viewModel.authLoading)

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        if (name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                            viewModel.register(email, password, name, "", "", "")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !viewModel.authLoading
                ) {
                    if (viewModel.authLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = colorScheme.onPrimary)
                    } else {
                        Text("SIGN UP", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(onClick = onNavigateToLogin) {
                Text("Existing Commander? Return to Access", color = ElectricBlue)
            }
            
            Spacer(modifier = Modifier.height(48.dp))

            // Observe registration success
            LaunchedEffect(viewModel.isLoggedIn) {
                if (viewModel.isLoggedIn) {
                    onRegisterSuccess()
                }
            }
        }
    }
}

@Composable
fun RegisterField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isPassword: Boolean = false,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 10.sp) },
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ElectricBlue,
            unfocusedBorderColor = Color.Transparent,
            focusedLabelColor = ElectricBlue
        ),
        shape = RoundedCornerShape(12.dp),
        leadingIcon = { Icon(icon, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(20.dp)) },
        visualTransformation = if (isPassword) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        enabled = enabled
    )
}
