package com.example.shoppinglist.data.model

import com.google.firebase.firestore.DocumentId

data class CartItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val productPrice: Double = 0.0,
    val quantity: Int = 1,
    val userId: String = ""
) {
    val totalPrice: Double get() = productPrice * quantity
}

