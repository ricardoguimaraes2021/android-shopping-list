package com.example.shoppinglist.ui.store

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shoppinglist.data.firebase.FirebaseService
import com.example.shoppinglist.data.local.ImageStorage
import com.example.shoppinglist.data.model.CartItem
import com.example.shoppinglist.data.model.Product
import com.example.shoppinglist.data.repository.StoreRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StoreViewModel : ViewModel() {
    
    private val repository = StoreRepository()
    private val currentUserId: String?
        get() = FirebaseService.auth.currentUser?.uid
    
    // Products
    private val _products = MutableLiveData<List<Product>>()
    val products: LiveData<List<Product>> = _products
    
    private val _allProducts = MutableLiveData<List<Product>>()
    val allProducts: LiveData<List<Product>> = _allProducts
    
    // Cart
    private val _cartItems = MutableLiveData<List<CartItem>>()
    val cartItems: LiveData<List<CartItem>> = _cartItems
    
    private val _cartTotal = MutableLiveData<Double>()
    val cartTotal: LiveData<Double> = _cartTotal
    
    private val _cartCount = MutableLiveData<Int>()
    val cartCount: LiveData<Int> = _cartCount
    
    // UI State
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    private val _success = MutableLiveData<String?>()
    val success: LiveData<String?> = _success
    
    init {
        loadProducts()
        loadAllProducts()
        loadCart()
    }
    
    fun loadProducts() {
        viewModelScope.launch {
            repository.getProducts()
                .catch { e -> _error.value = e.message }
                .collect { products ->
                    _products.value = products
                }
        }
    }
    
    fun loadAllProducts() {
        viewModelScope.launch {
            repository.getAllProducts()
                .catch { e -> _error.value = e.message }
                .collect { products ->
                    _allProducts.value = products
                }
        }
    }
    
    fun loadCart() {
        currentUserId?.let { userId ->
            viewModelScope.launch {
                repository.getCartItems(userId)
                    .catch { e -> _error.value = e.message }
                    .collect { items ->
                        _cartItems.value = items
                        _cartTotal.value = items.sumOf { it.totalPrice }
                        _cartCount.value = items.sumOf { it.quantity }
                    }
            }
        }
    }
    
    // ========== ADMIN OPERATIONS ==========
    
    fun addProduct(
        context: Context,
        name: String, 
        description: String, 
        price: Double, 
        stock: Int, 
        category: String,
        imageUri: Uri? = null
    ) {
        val userId = currentUserId ?: return
        
        _isLoading.value = true
        viewModelScope.launch {
            // Guardar imagem localmente se existir
            val imagePath = if (imageUri != null) {
                withContext(Dispatchers.IO) {
                    ImageStorage.saveImage(context, imageUri) ?: ""
                }
            } else {
                ""
            }
            
            val product = Product(
                name = name,
                description = description,
                price = price,
                stock = stock,
                category = category,
                imageUrl = imagePath,
                isActive = true,
                createdBy = userId
            )
            
            repository.addProduct(product)
                .onSuccess {
                    _success.value = "Produto adicionado com sucesso!"
                    _isLoading.value = false
                }
                .onFailure { e ->
                    _error.value = e.message
                    _isLoading.value = false
                }
        }
    }
    
    fun updateProduct(product: Product) {
        _isLoading.value = true
        viewModelScope.launch {
            repository.updateProduct(product)
                .onSuccess {
                    _success.value = "Produto atualizado!"
                    _isLoading.value = false
                }
                .onFailure { e ->
                    _error.value = e.message
                    _isLoading.value = false
                }
        }
    }
    
    fun deleteProduct(productId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            repository.deleteProduct(productId)
                .onSuccess {
                    _success.value = "Produto eliminado!"
                    _isLoading.value = false
                }
                .onFailure { e ->
                    _error.value = e.message
                    _isLoading.value = false
                }
        }
    }
    
    fun toggleProductActive(product: Product) {
        val updatedProduct = product.copy(isActive = !product.isActive)
        updateProduct(updatedProduct)
    }
    
    // ========== CART OPERATIONS ==========
    
    fun addToCart(product: Product, quantity: Int = 1) {
        val userId = currentUserId ?: return
        
        if (product.stock < quantity) {
            _error.value = "Stock insuficiente!"
            return
        }
        
        viewModelScope.launch {
            val cartItem = CartItem(
                productId = product.id,
                productName = product.name,
                productPrice = product.price,
                quantity = quantity,
                userId = userId
            )
            
            repository.addToCart(cartItem)
                .onSuccess {
                    _success.value = "${product.name} adicionado ao carrinho!"
                }
                .onFailure { e ->
                    _error.value = e.message
                }
        }
    }
    
    fun updateCartQuantity(cartItem: CartItem, newQuantity: Int) {
        viewModelScope.launch {
            repository.updateCartItemQuantity(cartItem.id, newQuantity)
                .onFailure { e ->
                    _error.value = e.message
                }
        }
    }
    
    fun removeFromCart(cartItem: CartItem) {
        viewModelScope.launch {
            repository.removeFromCart(cartItem.id)
                .onSuccess {
                    _success.value = "${cartItem.productName} removido do carrinho"
                }
                .onFailure { e ->
                    _error.value = e.message
                }
        }
    }
    
    // ========== CHECKOUT ==========
    
    fun checkout() {
        val userId = currentUserId ?: return
        val items = _cartItems.value ?: return
        
        if (items.isEmpty()) {
            _error.value = "O carrinho está vazio!"
            return
        }
        
        _isLoading.value = true
        viewModelScope.launch {
            repository.checkout(userId, items)
                .onSuccess { orderId ->
                    _success.value = "Compra realizada com sucesso! Pedido: $orderId"
                    _isLoading.value = false
                }
                .onFailure { e ->
                    _error.value = e.message
                    _isLoading.value = false
                }
        }
    }
    
    fun clearError() {
        _error.value = null
    }
    
    fun clearSuccess() {
        _success.value = null
    }
}

