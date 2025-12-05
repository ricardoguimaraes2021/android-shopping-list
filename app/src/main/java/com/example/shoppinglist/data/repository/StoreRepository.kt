package com.example.shoppinglist.data.repository

import com.example.shoppinglist.data.firebase.FirebaseService
import com.example.shoppinglist.data.model.CartItem
import com.example.shoppinglist.data.model.Order
import com.example.shoppinglist.data.model.OrderItem
import com.example.shoppinglist.data.model.Product
import com.google.firebase.Timestamp
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class StoreRepository {
    
    private val productsCollection = FirebaseService.firestore.collection("products")
    private val cartCollection = FirebaseService.firestore.collection("cart_items")
    private val ordersCollection = FirebaseService.firestore.collection("orders")
    
    // ========== PRODUCTS ==========
    
    fun getProducts(): Flow<List<Product>> = callbackFlow {
        val listener = productsCollection
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.toObjects(Product::class.java)
                    ?.filter { it.isActive }
                    ?.sortedBy { it.name }
                    ?: emptyList()
                trySend(products)
            }
        awaitClose { listener.remove() }
    }
    
    fun getAllProducts(): Flow<List<Product>> = callbackFlow {
        val listener = productsCollection
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.toObjects(Product::class.java)
                    ?.sortedBy { it.name }
                    ?: emptyList()
                trySend(products)
            }
        awaitClose { listener.remove() }
    }
    
    suspend fun addProduct(product: Product): Result<String> {
        return try {
            val docRef = productsCollection.add(product).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateProduct(product: Product): Result<Unit> {
        return try {
            productsCollection.document(product.id).set(product).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteProduct(productId: String): Result<Unit> {
        return try {
            productsCollection.document(productId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateStock(productId: String, newStock: Int): Result<Unit> {
        return try {
            productsCollection.document(productId)
                .update("stock", newStock)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ========== CART ==========
    
    fun getCartItems(userId: String): Flow<List<CartItem>> = callbackFlow {
        val listener = cartCollection
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val items = snapshot?.toObjects(CartItem::class.java) ?: emptyList()
                trySend(items)
            }
        awaitClose { listener.remove() }
    }
    
    suspend fun addToCart(cartItem: CartItem): Result<String> {
        return try {
            // Verificar se o produto já está no carrinho
            val existing = cartCollection
                .whereEqualTo("userId", cartItem.userId)
                .whereEqualTo("productId", cartItem.productId)
                .get()
                .await()
            
            if (existing.documents.isNotEmpty()) {
                // Atualizar quantidade
                val existingItem = existing.documents.first()
                val currentQty = existingItem.getLong("quantity")?.toInt() ?: 0
                cartCollection.document(existingItem.id)
                    .update("quantity", currentQty + cartItem.quantity)
                    .await()
                Result.success(existingItem.id)
            } else {
                // Adicionar novo item
                val docRef = cartCollection.add(cartItem).await()
                Result.success(docRef.id)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateCartItemQuantity(cartItemId: String, quantity: Int): Result<Unit> {
        return try {
            if (quantity <= 0) {
                cartCollection.document(cartItemId).delete().await()
            } else {
                cartCollection.document(cartItemId)
                    .update("quantity", quantity)
                    .await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun removeFromCart(cartItemId: String): Result<Unit> {
        return try {
            cartCollection.document(cartItemId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun clearCart(userId: String): Result<Unit> {
        return try {
            val items = cartCollection
                .whereEqualTo("userId", userId)
                .get()
                .await()
            
            val batch = FirebaseService.firestore.batch()
            items.documents.forEach { doc ->
                batch.delete(doc.reference)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ========== ORDERS / CHECKOUT ==========
    
    suspend fun checkout(userId: String, cartItems: List<CartItem>): Result<String> {
        return try {
            // Verificar stock de todos os produtos
            for (item in cartItems) {
                val productDoc = productsCollection.document(item.productId).get().await()
                val product = productDoc.toObject(Product::class.java)
                    ?: return Result.failure(Exception("Produto não encontrado: ${item.productName}"))
                
                if (product.stock < item.quantity) {
                    return Result.failure(Exception("Stock insuficiente para: ${item.productName}. Disponível: ${product.stock}"))
                }
            }
            
            // Criar ordem
            val orderItems = cartItems.map { cart ->
                OrderItem(
                    productId = cart.productId,
                    productName = cart.productName,
                    quantity = cart.quantity,
                    priceAtPurchase = cart.productPrice
                )
            }
            
            val totalAmount = cartItems.sumOf { it.totalPrice }
            
            val order = Order(
                userId = userId,
                items = orderItems,
                totalAmount = totalAmount,
                status = "completed",
                createdAt = Timestamp.now()
            )
            
            // Usar transação para garantir consistência
            val orderId = FirebaseService.firestore.runTransaction { transaction ->
                // Atualizar stock de cada produto
                for (item in cartItems) {
                    val productRef = productsCollection.document(item.productId)
                    val productSnapshot = transaction.get(productRef)
                    val currentStock = productSnapshot.getLong("stock")?.toInt() ?: 0
                    val newStock = currentStock - item.quantity
                    
                    if (newStock < 0) {
                        throw Exception("Stock insuficiente para: ${item.productName}")
                    }
                    
                    transaction.update(productRef, "stock", newStock)
                }
                
                // Criar a ordem
                val orderRef = ordersCollection.document()
                transaction.set(orderRef, order)
                
                orderRef.id
            }.await()
            
            // Limpar carrinho
            clearCart(userId)
            
            Result.success(orderId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun getOrders(userId: String): Flow<List<Order>> = callbackFlow {
        val listener = ordersCollection
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val orders = snapshot?.toObjects(Order::class.java) ?: emptyList()
                trySend(orders)
            }
        awaitClose { listener.remove() }
    }
}

