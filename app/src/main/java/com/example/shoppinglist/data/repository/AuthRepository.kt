package com.example.shoppinglist.data.repository

import com.example.shoppinglist.data.firebase.FirebaseService
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth = FirebaseService.auth

    val currentUser get() = auth.currentUser

    suspend fun login(email: String, pass: String) {
        auth.signInWithEmailAndPassword(email, pass).await()
    }

    suspend fun register(email: String, pass: String) {
        auth.createUserWithEmailAndPassword(email, pass).await()
    }

    fun logout() {
        auth.signOut()
    }
}

