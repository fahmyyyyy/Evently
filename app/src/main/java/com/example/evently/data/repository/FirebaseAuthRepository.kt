package com.example.evently.data.repository

import com.example.evently.data.ServiceLocator
import com.example.evently.data.model.UserProfile
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository : AuthRepository {

    override val currentUserId: String?
        get() = ServiceLocator.auth.currentUser?.uid

    override suspend fun register(name: String, email: String, password: String): Result<Unit> {
        return try {
            val result = ServiceLocator.auth
                .createUserWithEmailAndPassword(email.trim(), password)
                .await()
            val user = result.user ?: throw IllegalStateException("Could not create the account")
            val request = UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()
            user.updateProfile(request).await()
            ServiceLocator.db.collection("users").document(user.uid).set(
                mapOf(
                    "name" to name.trim(),
                    "email" to email.trim(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(IllegalStateException(authMessage(e)))
        }
    }

    override suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            ServiceLocator.auth.signInWithEmailAndPassword(email.trim(), password).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(IllegalStateException(authMessage(e)))
        }
    }

    override suspend fun signInWithGoogle(idToken: String): Result<Unit> {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = try {
            ServiceLocator.auth.signInWithCredential(credential).await()
        } catch (e: Exception) {
            return Result.failure(IllegalStateException(authMessage(e)))
        }
        val user = result.user
            ?: return Result.failure(IllegalStateException("Could not sign in with Google"))
        runCatching {
            val document = ServiceLocator.db.collection("users").document(user.uid)
            if (!document.get().await().exists()) {
                document.set(
                    mapOf(
                        "name" to user.displayName.orEmpty().trim(),
                        "email" to user.email.orEmpty(),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
        return Result.success(Unit)
    }

    override fun logout() {
        ServiceLocator.auth.signOut()
    }

    override suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            ServiceLocator.auth.sendPasswordResetEmail(email.trim()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Could not send the email. Check your connection and try again."))
        }
    }

    override suspend fun loadProfile(): Result<UserProfile> {
        val user = ServiceLocator.auth.currentUser
            ?: return Result.failure(IllegalStateException("You are not signed in"))
        return try {
            val document = ServiceLocator.db.collection("users").document(user.uid).get().await()
            Result.success(
                UserProfile(
                    uid = user.uid,
                    name = document.getString("name") ?: "",
                    email = document.getString("email") ?: user.email.orEmpty()
                )
            )
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Could not load your profile. Check your connection."))
        }
    }

    override suspend fun updateName(name: String): Result<Unit> {
        val user = ServiceLocator.auth.currentUser
            ?: return Result.failure(IllegalStateException("You are not signed in"))
        return try {
            ServiceLocator.db.collection("users").document(user.uid)
                .set(mapOf("name" to name.trim()), SetOptions.merge())
                .await()
            val request = UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()
            user.updateProfile(request).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Could not save your name. Check your connection."))
        }
    }

    private fun authMessage(e: Exception): String {
        if (e is FirebaseNetworkException) {
            return "No internet connection"
        }
        if (e !is FirebaseAuthException) {
            return e.message ?: "Something went wrong"
        }
        return when (e.errorCode) {
            "ERROR_INVALID_EMAIL" -> "Enter a valid email"
            "ERROR_USER_NOT_FOUND" -> "Email is not registered"
            "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" -> "Wrong password"
            "ERROR_EMAIL_ALREADY_IN_USE" -> "Email already registered"
            "ERROR_WEAK_PASSWORD" -> "Password is too weak"
            "ERROR_NETWORK_REQUEST_FAILED" -> "No internet connection"
            "ERROR_TOO_MANY_REQUESTS" -> "Too many attempts, try again later"
            "ERROR_OPERATION_NOT_ALLOWED" -> "This sign-in method is not enabled in Firebase"
            "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" ->
                "This email is already registered with a password"
            else -> e.message ?: "Something went wrong"
        }
    }
}
