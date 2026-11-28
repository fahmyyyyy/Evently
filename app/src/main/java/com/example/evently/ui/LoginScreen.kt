package com.example.evently.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onGoToRegister: () -> Unit,
    onForgotPassword: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val state = viewModel.uiState

    LaunchedEffect(state) {
        if (state is UiState.Success) {
            viewModel.resetState()
            onLoginSuccess()
        }
    }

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
            value = viewModel.email,
            onValueChange = { viewModel.email = it },
            label = "Enter your email",
            error = viewModel.emailError
        )
        Spacer(Modifier.height(12.dp))
        AppTextField(
            value = viewModel.password,
            onValueChange = { viewModel.password = it },
            label = "Enter your password",
            error = viewModel.passwordError,
            isPassword = true
        )
        Text(
            text = "Forgot Password?",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clickable { onForgotPassword() }
                .padding(8.dp)
        )
        if (state is UiState.Error) {
            Text(text = state.message, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(16.dp))
        AppButton(
            text = "Login",
            onClick = { viewModel.login() },
            enabled = state !is UiState.Loading
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Don't have an account? Signup",
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clickable { onGoToRegister() }
                .padding(8.dp)
        )
    }
}
