package com.example.shoppinglist.data.model

import com.google.firebase.firestore.DocumentId

data class ShoppingItem(
    @DocumentId val id: String = "",
    val name: String = "",
    val quantity: Int = 1,
    val category: String = "",
    val isCompleted: Boolean = false,
    val userId: String = ""
)

