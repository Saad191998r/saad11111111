package com.example.ui.viewmodels

import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DataRepository
import android.app.Application
import com.example.data.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CartViewModel(application: Application) : AndroidViewModel(application) {
    private val dataRepository = DataRepository(application)
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    fun addToCart(product: Product, quantityToAdd: Int = 1) {
        _cartItems.update { current ->
            val existing = current.find { it.product.id == product.id }
            if (existing != null) {
                current.map { 
                    if (it.product.id == product.id) it.copy(quantity = it.quantity + quantityToAdd) else it 
                }
            } else {
                current + CartItem(product, quantityToAdd)
            }
        }
    }

    fun checkout(buyer: UserApp, onComplete: () -> Unit) {
        viewModelScope.launch {
            if (_cartItems.value.isEmpty()) return@launch
            
            // Group by merchant if we wanted to support multiple merchants per cart
            // For now, let's assume it's one merchant from the first item
            val firstItem = _cartItems.value.first()
            val merchantId = firstItem.product.merchantId
            
            val order = Order(
                buyerId = buyer.uid,
                buyerName = buyer.displayName,
                merchantId = merchantId,
                items = _cartItems.value,
                totalPrice = getTotal()
            )
            
            dataRepository.placeOrder(order)
            clearCart()
            onComplete()
        }
    }

    fun removeFromCart(productId: String) {
        _cartItems.update { current ->
            current.filter { it.product.id != productId }
        }
    }

    fun updateQuantity(productId: String, delta: Int) {
        _cartItems.update { current ->
            current.map { 
                if (it.product.id == productId) {
                    it.copy(quantity = (it.quantity + delta).coerceAtLeast(1))
                } else it
            }
        }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    fun getTotal(): Double {
        return _cartItems.value.sumOf { it.product.price * it.quantity }
    }
}
