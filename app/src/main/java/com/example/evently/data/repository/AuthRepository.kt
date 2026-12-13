package com.example.evently.data.repository

import com.example.evently.data.model.UserProfile

interface AuthRepository {

    val currentUserId: String?

    suspend fun register(name: String, email: String, password: String): Result<Unit>

    suspend fun login(email: String, password: String): Result<Unit>

    suspend fun signInWithGoogle(idToken: String): Result<Unit>

    fun logout()

    suspend fun resetPassword(email: String): Result<Unit>

    suspend fun loadProfile(): Result<UserProfile>

    suspend fun updateName(name: String): Result<Unit>
}
