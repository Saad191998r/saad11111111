package com.example.ui.viewmodels

import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DataRepository
import android.app.Application
import com.example.data.models.Order
import com.example.data.models.OrderStatus
import com.example.data.models.Product
import com.example.data.models.StoreDetails
import com.example.data.models.SubscriptionRequest
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MerchantViewModel(application: Application) : AndroidViewModel(application) {
    private val dataRepository = DataRepository(application)

    private val _merchantProducts = MutableStateFlow<List<Product>>(emptyList())
    val merchantProducts: StateFlow<List<Product>> = _merchantProducts

    private val _merchantOrders = MutableStateFlow<List<Order>>(emptyList())
    val merchantOrders: StateFlow<List<Order>> = _merchantOrders

    fun loadMerchantProducts(merchantId: String) {
        viewModelScope.launch {
            dataRepository.getProducts().collect { list ->
                _merchantProducts.value = list.filter { it.merchantId == merchantId }
            }
        }
    }

    fun loadMerchantOrders(merchantId: String) {
        viewModelScope.launch {
            dataRepository.getMerchantOrders(merchantId).collect { list ->
                _merchantOrders.value = list
            }
        }
    }

    fun updateOrderStatus(orderId: String, status: OrderStatus) {
        viewModelScope.launch {
            dataRepository.updateOrderStatus(orderId, status)
        }
    }

    fun addProduct(product: Product) {
        viewModelScope.launch {
            dataRepository.addProduct(product)
        }
    }

    fun deleteProduct(productId: String, merchantId: String) {
        viewModelScope.launch {
            dataRepository.deleteProduct(productId, merchantId)
        }
    }

    fun updateStoreDetails(uid: String, details: StoreDetails) {
        viewModelScope.launch {
            try {
                dataRepository.updateStoreDetails(uid, details)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun requestSubscription(merchantId: String, merchantName: String) {
        viewModelScope.launch {
            val request = SubscriptionRequest(
                merchantId = merchantId,
                merchantName = merchantName
            )
            dataRepository.requestSubscription(request)
        }
    }
}
