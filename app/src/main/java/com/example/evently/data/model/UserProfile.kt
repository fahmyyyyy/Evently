package com.example.evently.data.model

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = ""
) {
    val displayName: String get() = if (name.isNotBlank()) name else email.substringBefore("@")
}
