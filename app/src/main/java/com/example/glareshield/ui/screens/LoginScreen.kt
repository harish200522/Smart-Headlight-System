package com.example.glareshield.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.glareshield.ui.theme.AutoBlack
import com.example.glareshield.ui.theme.AutoYellow
import com.example.glareshield.ui.viewmodel.MainViewModel

@Composable
fun LoginScreen(
    viewModel: MainViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Logo / Identity
            Surface(
                modifier = Modifier.size(100.dp),
                color = AutoYellow,
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = null,
                    tint = AutoBlack,
                    modifier = Modifier.padding(20.dp).size(60.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "AUTO CARE",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp,
                color = colorScheme.onBackground
            )
            Text(
                text = "PREMIUM SERVICE HUB",
                fontSize = 12.sp,
                color = AutoYellow,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(64.dp))

            if (viewModel.authError.isNotEmpty()) {
                Text(
                    text = viewModel.authError,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("EMAIL ADDRESS", color = colorScheme.onSurface.copy(alpha = 0.72f)) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AutoYellow,
                    unfocusedBorderColor = colorScheme.onSurface.copy(alpha = 0.2f),
                    focusedLabelColor = AutoYellow,
                    cursorColor = AutoYellow,
                    unfocusedTextColor = colorScheme.onSurface,
                    focusedTextColor = colorScheme.onSurface
                ),
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = AutoYellow) },
                enabled = !viewModel.authLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("PASSWORD", color = colorScheme.onSurface.copy(alpha = 0.72f)) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AutoYellow,
                    unfocusedBorderColor = colorScheme.onSurface.copy(alpha = 0.2f),
                    focusedLabelColor = AutoYellow,
                    cursorColor = AutoYellow,
                    unfocusedTextColor = colorScheme.onSurface,
                    focusedTextColor = colorScheme.onSurface
                ),
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = AutoYellow) },
                enabled = !viewModel.authLoading
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (email.isNotEmpty() && password.isNotEmpty()) {
                        viewModel.login(email, password)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AutoYellow),
                shape = RoundedCornerShape(16.dp),
                enabled = !viewModel.authLoading
            ) {
                if (viewModel.authLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = AutoBlack)
                } else {
                    Text(
                        "LOG IN", 
                        color = AutoBlack, 
                        fontWeight = FontWeight.Black, 
                        letterSpacing = 2.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(onClick = onNavigateToRegister) {
                Text(
                    "New to Auto Care? Sign Up",
                    color = colorScheme.onSurface.copy(alpha = 0.72f),
                    fontSize = 14.sp
                )
            }

            // Observe login success
            LaunchedEffect(viewModel.isLoggedIn) {
                if (viewModel.isLoggedIn) {
                    onLoginSuccess()
                }
            }
        }
    }
}
