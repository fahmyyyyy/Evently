package com.example.evently.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onGoToRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Login to your account",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(24.dp))
        AppTextField(
            value = email,
            onValueChange = { email = it },
            label = "Enter your email"
        )
        Spacer(Modifier.height(12.dp))
        AppTextField(
            value = password,
            onValueChange = { password = it },
            label = "Enter your password",
            error = error,
            isPassword = true
        )
        Spacer(Modifier.height(24.dp))
        AppButton(
            text = "Login",
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    error = "Please fill all fields"
                } else {
                    error = null
                    onLoginSuccess()
                }
            }
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Don't have an account? Signup",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clickable { onGoToRegister() }
                .padding(8.dp)        )
    }
}
