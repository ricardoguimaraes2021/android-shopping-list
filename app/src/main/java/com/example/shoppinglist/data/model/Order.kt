package com.example.shoppinglist.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.Timestamp

data class Order(
    @DocumentId val id: String = "",
    val userId: String = "",
    val items: List<OrderItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val status: String = "pending",
    val createdAt: Timestamp = Timestamp.now()
)

data class OrderItem(
    val productId: String = "",
    val productName: String = "",
    val quantity: Int = 1,
    val priceAtPurchase: Double = 0.0
)

