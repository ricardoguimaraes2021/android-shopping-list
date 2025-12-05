package com.example.shoppinglist.data.repository

import com.example.shoppinglist.data.firebase.FirebaseService
import com.example.shoppinglist.data.model.ShoppingItem
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ShoppingRepository {
    private val db = FirebaseService.firestore
    private val auth = FirebaseService.auth
    private val collection = db.collection("shopping_items")

    fun getShoppingItems(): Flow<List<ShoppingItem>> = callbackFlow {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            close(Exception("User not logged in"))
            return@callbackFlow
        }

        val listener = collection
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val items = snapshot.toObjects(ShoppingItem::class.java)
                    // Sort locally if needed, but keeping it simple first
                    trySend(items.sortedBy { it.isCompleted }) 
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun addItem(item: ShoppingItem) {
        val userId = auth.currentUser?.uid ?: throw Exception("User not logged in")
        collection.add(item.copy(userId = userId)).await()
    }

    suspend fun updateItem(item: ShoppingItem) {
        collection.document(item.id).set(item).await()
    }

    suspend fun deleteItem(itemId: String) {
        collection.document(itemId).delete().await()
    }
}

