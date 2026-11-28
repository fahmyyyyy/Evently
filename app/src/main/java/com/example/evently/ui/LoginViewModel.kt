package com.example.evently.ui

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.evently.data.UserStore

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    object Success : UiState()
    data class Error(val message: String) : UiState()
}

class LoginViewModel : ViewModel() {
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var emailError by mutableStateOf<String?>(null)
    var passwordError by mutableStateOf<String?>(null)
    var uiState by mutableStateOf<UiState>(UiState.Idle)

    fun login() {
        emailError = when {
            email.isBlank() -> "Email is required"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Invalid email"
            else -> null
        }
        passwordError = when {
            password.isBlank() -> "Password is required"
            password.length < 6 -> "At least 6 characters"
            else -> null
        }
        if (emailError != null || passwordError != null) return

        val user = UserStore.findByEmail(email)
        uiState = when {
            user == null -> UiState.Error("Email is not registered")
            user.password != password -> UiState.Error("Wrong password")
            else -> UiState.Success
        }
    }

    fun resetState() {
        uiState = UiState.Idle
    }
}
