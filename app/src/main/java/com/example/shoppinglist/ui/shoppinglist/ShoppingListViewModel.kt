package com.example.shoppinglist.ui.shoppinglist

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.shoppinglist.data.model.ShoppingItem
import com.example.shoppinglist.data.repository.AuthRepository
import com.example.shoppinglist.data.repository.ShoppingRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ShoppingListViewModel(
    private val repository: ShoppingRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _items = MutableLiveData<List<ShoppingItem>>()
    val items: LiveData<List<ShoppingItem>> = _items

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        fetchItems()
    }

    private fun fetchItems() {
        _loading.value = true
        viewModelScope.launch {
            try {
                repository.getShoppingItems().collectLatest { list ->
                    _items.value = list
                    _loading.value = false
                }
            } catch (e: Exception) {
                _error.value = e.message
                _loading.value = false
            }
        }
    }

    fun addItem(name: String, quantity: Int, category: String) {
        viewModelScope.launch {
            try {
                repository.addItem(ShoppingItem(name = name, quantity = quantity, category = category))
            } catch (e: Exception) {
                _error.value = "Erro ao adicionar item: ${e.message}"
            }
        }
    }

    fun updateItem(item: ShoppingItem) {
        viewModelScope.launch {
            try {
                repository.updateItem(item)
            } catch (e: Exception) {
                _error.value = "Erro ao atualizar item: ${e.message}"
            }
        }
    }

    fun deleteItem(item: ShoppingItem) {
        viewModelScope.launch {
            try {
                repository.deleteItem(item.id)
            } catch (e: Exception) {
                _error.value = "Erro ao remover item: ${e.message}"
            }
        }
    }

    fun logout() {
        authRepository.logout()
    }
}

class ShoppingListViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ShoppingListViewModel::class.java)) {
            return ShoppingListViewModel(ShoppingRepository(), AuthRepository()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

