package com.example.data

import android.content.Context
import com.example.data.firebase.FirebaseService
import com.example.data.local.*
import com.example.data.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

import com.google.firebase.auth.FirebaseUser

class DataRepository(context: Context) {
    private val database = AppDatabase.getDatabase(context)
    private val userDao = database.userDao()
    private val productDao = database.productDao()
    private val orderDao = database.orderDao()
    private val subscriptionDao = database.subscriptionDao()
    private val firebaseService = FirebaseService()

    suspend fun signInWithGoogle(idToken: String): FirebaseUser? {
        return firebaseService.signInWithGoogle(idToken)
    }

    // Users
    suspend fun getUser(uid: String): UserApp? {
        // Try local first
        val localUser = userDao.getUserById(uid)
        if (localUser != null) return localUser.toModel()
        
        // Then try firebase
        val remoteUser = firebaseService.getUser(uid)
        if (remoteUser != null) {
            userDao.insertUser(remoteUser.toEntity())
            return remoteUser
        }
        return null
    }

    suspend fun saveUser(user: UserApp) {
        userDao.insertUser(user.toEntity())
        firebaseService.saveUser(user)
    }

    suspend fun updateAccountType(uid: String, type: AccountType) {
        val user = userDao.getUserById(uid)
        user?.let {
            userDao.updateUser(it.copy(accountType = type))
        }
        firebaseService.updateAccountType(uid, type)
    }

    suspend fun updateStoreDetails(uid: String, details: StoreDetails) {
        val user = userDao.getUserById(uid)
        user?.let {
            userDao.updateUser(it.copy(storeDetails = details))
        }
        firebaseService.updateStoreDetails(uid, details)
    }

    // Products
    fun getProducts(): Flow<List<Product>> {
        return productDao.getAllProducts().map { it.map { p -> p.toModel() } }
    }

    suspend fun addProduct(product: Product) {
        productDao.insertProduct(product.toEntity())
        firebaseService.addProduct(product)
    }

    suspend fun deleteProduct(productId: String, merchantId: String) {
        productDao.deleteProduct(productId)
        firebaseService.deleteProduct(productId, merchantId)
    }

    fun getFollowingProducts(followedStores: List<String>): Flow<List<Product>> {
        return productDao.getFollowingProducts(followedStores).map { it.map { p -> p.toModel() } }
    }

    // Orders
    suspend fun placeOrder(order: Order) {
        orderDao.insertOrder(order.toEntity())
        firebaseService.placeOrder(order)
    }

    fun getMerchantOrders(merchantId: String): Flow<List<Order>> {
        return orderDao.getMerchantOrders(merchantId).map { it.map { o -> o.toModel() } }
    }

    fun getBuyerOrders(buyerId: String): Flow<List<Order>> {
        return orderDao.getBuyerOrders(buyerId).map { it.map { o -> o.toModel() } }
    }

    suspend fun updateOrderStatus(orderId: String, status: OrderStatus) {
        orderDao.updateOrderStatus(orderId, status.name, System.currentTimeMillis())
        firebaseService.updateOrderStatus(orderId, status)
    }

    // Subscriptions
    suspend fun requestSubscription(request: SubscriptionRequest) {
        subscriptionDao.insertRequest(request.toEntity())
        firebaseService.requestSubscription(request)
    }

    suspend fun followStore(buyerId: String, merchantId: String) {
        firebaseService.followStore(buyerId, merchantId)
        // Locally, we should update the followedStores list in UserEntity
        val user = userDao.getUserById(buyerId)
        user?.let {
            val newList = it.followedStores.toMutableList()
            if (!newList.contains(merchantId)) {
                newList.add(merchantId)
                userDao.updateUser(it.copy(followedStores = newList))
            }
        }
    }

    suspend fun unfollowStore(buyerId: String, merchantId: String) {
        firebaseService.unfollowStore(buyerId, merchantId)
        val user = userDao.getUserById(buyerId)
        user?.let {
            val newList = it.followedStores.toMutableList()
            if (newList.contains(merchantId)) {
                newList.remove(merchantId)
                userDao.updateUser(it.copy(followedStores = newList))
            }
        }
    }
}
