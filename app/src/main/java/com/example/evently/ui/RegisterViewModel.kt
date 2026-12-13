package com.example.evently.ui

import android.app.Activity
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.evently.R
import com.example.evently.data.ServiceLocator
import com.example.evently.data.auth.GoogleSignIn
import com.example.evently.data.repository.AuthRepository
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val auth: AuthRepository = ServiceLocator.authRepository
) : ViewModel() {

    var name by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmPassword by mutableStateOf("")

    var nameError by mutableStateOf<Int?>(null)
    var emailError by mutableStateOf<Int?>(null)
    var passwordError by mutableStateOf<Int?>(null)
    var confirmError by mutableStateOf<Int?>(null)

    var uiState by mutableStateOf<UiState>(UiState.Idle)

    fun register() {
        nameError = if (name.isBlank()) R.string.error_name_required else null

        emailError = when {
            email.isBlank() -> R.string.error_email_required
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> R.string.error_invalid_email
            else -> null
        }

        passwordError = when {
            password.isBlank() -> R.string.error_password_required
            password.length < 6 -> R.string.error_password_short
            else -> null
        }

        confirmError = when {
            confirmPassword.isBlank() -> R.string.error_confirm_required
            confirmPassword != password -> R.string.error_password_mismatch
            else -> null
        }

        if (nameError != null || emailError != null ||
            passwordError != null || confirmError != null
        ) {
            uiState = UiState.Idle
            return
        }

        uiState = UiState.Loading
        viewModelScope.launch {
            auth.register(name, email, password)
                .onSuccess { uiState = UiState.Success }
                .onFailure { uiState = UiState.Error(it.message.orEmpty()) }
        }
    }

    fun signInWithGoogle(host: Activity?) {
        if (uiState is UiState.Loading) return
        if (host == null) {
            uiState = UiState.Error("Google sign-in is not available on this screen")
            return
        }
        val activity: Activity = host
        uiState = UiState.Loading
        viewModelScope.launch {
            GoogleSignIn.requestIdToken(activity)
                .onSuccess { token ->
                    auth.signInWithGoogle(token)
                        .onSuccess { uiState = UiState.Success }
                        .onFailure { uiState = UiState.Error(it.message.orEmpty()) }
                }
                .onFailure { uiState = UiState.Error(it.message.orEmpty()) }
        }
    }

    fun resetState() {
        uiState = UiState.Idle
    }
}
