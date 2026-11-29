package com.example.evently.ui

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.evently.data.User
import com.example.evently.data.UserStore

class RegisterViewModel : ViewModel() {

    var name by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmPassword by mutableStateOf("")

    var nameError by mutableStateOf<String?>(null)
    var emailError by mutableStateOf<String?>(null)
    var passwordError by mutableStateOf<String?>(null)
    var confirmError by mutableStateOf<String?>(null)

    var uiState by mutableStateOf<UiState>(UiState.Idle)

    fun register() {
        nameError = if (name.isBlank()) "Name is required" else null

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

        confirmError = when {
            confirmPassword.isBlank() -> "Confirm your password"
            confirmPassword != password -> "Passwords do not match"
            else -> null
        }

        if (nameError != null || emailError != null ||
            passwordError != null || confirmError != null
        ) {
            uiState = UiState.Idle
            return
        }

        val added = UserStore.addUser(User(name.trim(), email.trim(), password))
        uiState = if (added) UiState.Success else UiState.Error("Email already registered")
    }

    fun resetState() {
        uiState = UiState.Idle
    }
}
