package com.example.evently.data.repository

import com.example.evently.data.ServiceLocator
import com.example.evently.data.model.Event
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreFavouriteRepository : FavouriteRepository {

    private fun favourites(uid: String) = ServiceLocator.db
        .collection("users")
        .document(uid)
        .collection("favourites")

    override fun observeFavouriteIds(): Flow<List<String>> = callbackFlow {
        val uid = ServiceLocator.auth.currentUser?.uid
        if (uid == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val registration = favourites(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                trySend(snapshot.documents.map { it.id })
            }
        }
        awaitClose { registration.remove() }
    }

    override fun isFavourite(eventId: String): Flow<Boolean> =
        observeFavouriteIds().map { ids -> ids.contains(eventId) }

    override suspend fun toggle(eventId: String): Result<Boolean> {
        val uid = ServiceLocator.auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("You are not signed in"))
        return try {
            val document = favourites(uid).document(eventId)
            val existing = document.get().await()
            if (existing.exists()) {
                document.delete().await()
                Result.success(false)
            } else {
                document.set(mapOf("addedAt" to FieldValue.serverTimestamp())).await()
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Could not update your favourites. Check your connection."))
        }
    }

    override suspend fun myFavourites(): Result<List<Event>> {
        val uid = ServiceLocator.auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("You are not signed in"))
        return try {
            val ids = favourites(uid).get().await().documents.map { it.id }
            if (ids.isEmpty()) {
                Result.success(emptyList())
            } else {
                ServiceLocator.eventRepository.getEventsByIds(ids)
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Could not load your favourites. Check your connection."))
        }
    }
}
