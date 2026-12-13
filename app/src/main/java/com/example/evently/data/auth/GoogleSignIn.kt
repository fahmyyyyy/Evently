package com.example.evently.data.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

object GoogleSignIn {

    private const val WEB_CLIENT_ID = "default_web_client_id"

    suspend fun requestIdToken(activity: Activity): Result<String> {
        val clientId = webClientId(activity)
            ?: return Result.failure(
                IllegalStateException("Google sign-in is not set up for this build")
            )
        val option = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(false)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()
        return try {
            val response = CredentialManager.create(activity).getCredential(activity, request)
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                Result.success(GoogleIdTokenCredential.createFrom(credential.data).idToken)
            } else {
                Result.failure(IllegalStateException("Google did not return an account"))
            }
        } catch (e: GetCredentialCancellationException) {
            Result.failure(IllegalStateException("Google sign-in was cancelled"))
        } catch (e: NoCredentialException) {
            Result.failure(IllegalStateException("No Google account was found on this device"))
        } catch (e: GetCredentialProviderConfigurationException) {
            Result.failure(IllegalStateException("Google Play services is missing or out of date"))
        } catch (e: GetCredentialInterruptedException) {
            Result.failure(IllegalStateException("Google sign-in was interrupted"))
        } catch (e: GoogleIdTokenParsingException) {
            Result.failure(IllegalStateException("Google returned an unexpected response"))
        } catch (e: GetCredentialException) {
            Result.failure(
                IllegalStateException(
                    e.errorMessage?.toString() ?: "Could not sign in with Google"
                )
            )
        }
    }

    private fun webClientId(context: Context): String? {
        val id = context.resources.getIdentifier(WEB_CLIENT_ID, "string", context.packageName)
        return if (id == 0) null else context.getString(id).ifBlank { null }
    }
}

fun Context.findActivity(): Activity? {
    var current = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
