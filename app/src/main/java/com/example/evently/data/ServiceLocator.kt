package com.example.evently.data

import com.example.evently.data.repository.AuthRepository
import com.example.evently.data.repository.EventRepository
import com.example.evently.data.repository.FavouriteRepository
import com.example.evently.data.repository.FirebaseAuthRepository
import com.example.evently.data.repository.FirestoreEventRepository
import com.example.evently.data.repository.FirestoreFavouriteRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object ServiceLocator {

    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    val authRepository: AuthRepository by lazy { FirebaseAuthRepository() }

    val eventRepository: EventRepository by lazy { FirestoreEventRepository() }

    val favouriteRepository: FavouriteRepository by lazy { FirestoreFavouriteRepository() }
}
