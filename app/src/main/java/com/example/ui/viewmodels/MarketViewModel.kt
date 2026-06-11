package com.example.ui.viewmodels

import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DataRepository
import android.app.Application
import android.content.Context
import com.example.data.models.Order
import com.example.data.models.OrderStatus
import com.example.data.models.Product
import com.example.data.models.UserApp
import com.example.ui.utils.LocalNotificationHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MarketViewModel(application: Application) : AndroidViewModel(application) {
    private val dataRepository = DataRepository(application)

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products

    private val _buyerOrders = MutableStateFlow<List<Order>>(emptyList())
    val buyerOrders: StateFlow<List<Order>> = _buyerOrders

    private var lastOrders: List<Order>? = null

    fun startOrderTracking(buyerId: String, context: Context) {
        viewModelScope.launch {
            dataRepository.getBuyerOrders(buyerId).collect { currentOrders ->
                if (lastOrders != null) {
                    currentOrders.forEach { currentOrder ->
                        val previousOrder = lastOrders?.find { it.id == currentOrder.id }
                        if (previousOrder != null && previousOrder.status != currentOrder.status) {
                            val statusMsg = when(currentOrder.status) {
                                OrderStatus.SEEN -> "التاجر قام بمشاهدة طلبك"
                                OrderStatus.PROCESSING -> "طلبك قيد التحضير الآن"
                                OrderStatus.COMPLETED -> "تم إكمال طلبك بنجاح"
                                OrderStatus.CANCELLED -> "عذراً، تم إلغاء طلبك"
                                else -> "تم تحديث حالة طلبك"
                            }
                            LocalNotificationHelper.showNotification(
                                context,
                                "تحديث الطلب",
                                statusMsg
                            )
                        }
                    }
                }
                _buyerOrders.value = currentOrders
                lastOrders = currentOrders
            }
        }
    }

    private val prefs = application.getSharedPreferences("souq_favorites_prefs", android.content.Context.MODE_PRIVATE)
    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory

    val filteredProducts = combine(_products, _searchQuery, _selectedCategory, _favorites) { products, query, category, favs ->
        products.filter { product ->
            (category == "All" || (category == "المفضلة" && favs.contains(product.id)) || product.category == category) &&
            (query.isEmpty() || product.name.contains(query, ignoreCase = true) || product.description.contains(query, ignoreCase = true))
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        val savedFavorites = prefs.getStringSet("favorite_ids", emptySet()) ?: emptySet()
        _favorites.value = savedFavorites

        viewModelScope.launch {
            dataRepository.getProducts().collect {
                _products.value = it
            }
        }
    }

    fun toggleFavorite(productId: String) {
        val current = _favorites.value.toMutableSet()
        if (current.contains(productId)) {
            current.remove(productId)
        } else {
            current.add(productId)
        }
        _favorites.value = current
        prefs.edit().putStringSet("favorite_ids", current).apply()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategoryChange(category: String) {
        _selectedCategory.value = category
    }

    fun toggleFollowStore(buyerId: String, merchantId: String, isCurrentlyFollowing: Boolean) {
        viewModelScope.launch {
            if (isCurrentlyFollowing) {
                dataRepository.unfollowStore(buyerId, merchantId)
            } else {
                dataRepository.followStore(buyerId, merchantId)
            }
        }
    }

    suspend fun getMerchantDetails(merchantId: String): UserApp? {
        return dataRepository.getUser(merchantId)
    }
}
