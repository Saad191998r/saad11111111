package com.example.data

import android.content.Context
import com.example.data.firebase.FirebaseService
import com.example.data.local.*
import com.example.data.models.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

import com.google.firebase.auth.FirebaseUser

class DataRepository(context: Context) {
    private val database = AppDatabase.getDatabase(context)
    private val userDao = database.userDao()
    private val productDao = database.productDao()
    private val orderDao = database.orderDao()
    private val subscriptionDao = database.subscriptionDao()
    private val firebaseService = FirebaseService()
    
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    suspend fun signInWithGoogle(idToken: String): FirebaseUser? {
        return firebaseService.signInWithGoogle(idToken)
    }

    fun getCurrentFirebaseUser(): FirebaseUser? {
        return firebaseService.currentUser
    }

    fun signOut() {
        firebaseService.signOut()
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
        if (user != null) {
            userDao.updateUser(user.copy(accountType = type))
        } else {
            val remoteUser = firebaseService.getUser(uid)
            if (remoteUser != null) {
                userDao.insertUser(remoteUser.copy(accountType = type).toEntity())
            }
        }
        firebaseService.updateAccountType(uid, type)
    }

    suspend fun updateStoreDetails(uid: String, details: StoreDetails) {
        val user = userDao.getUserById(uid)
        if (user != null) {
            userDao.updateUser(user.copy(storeDetails = details))
        } else {
            val remoteUser = firebaseService.getUser(uid)
            if (remoteUser != null) {
                userDao.insertUser(remoteUser.copy(storeDetails = details).toEntity())
            }
        }
        firebaseService.updateStoreDetails(uid, details)
    }

    fun getUserFlow(uid: String): Flow<UserApp?> {
        repositoryScope.launch {
            try {
                firebaseService.getUserFlow(uid).collectLatest { remoteUser ->
                    if (remoteUser != null) {
                        userDao.insertUser(remoteUser.toEntity())
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return userDao.getUserFlow(uid).map { it?.toModel() }
    }

    // Products
    fun getProducts(): Flow<List<Product>> {
        repositoryScope.launch {
            try {
                firebaseService.getProducts().collectLatest { remoteProducts ->
                    remoteProducts.forEach { product ->
                        productDao.insertProduct(product.toEntity())
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return productDao.getAllProducts().map { it.map { p -> p.toModel() } }
    }

    suspend fun addProduct(product: Product) {
        val finalId = if (product.id.isEmpty()) java.util.UUID.randomUUID().toString() else product.id
        val finalProduct = product.copy(id = finalId)
        productDao.insertProduct(finalProduct.toEntity())
        firebaseService.addProduct(finalProduct)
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
        val finalId = if (order.id.isEmpty()) java.util.UUID.randomUUID().toString() else order.id
        val finalOrder = order.copy(id = finalId)
        orderDao.insertOrder(finalOrder.toEntity())
        firebaseService.placeOrder(finalOrder)
    }

    fun getMerchantOrders(merchantId: String): Flow<List<Order>> {
        repositoryScope.launch {
            try {
                firebaseService.getMerchantOrders(merchantId).collectLatest { remoteOrders ->
                    remoteOrders.forEach { order ->
                        orderDao.insertOrder(order.toEntity())
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return orderDao.getMerchantOrders(merchantId).map { it.map { o -> o.toModel() } }
    }

    fun getBuyerOrders(buyerId: String): Flow<List<Order>> {
        repositoryScope.launch {
            try {
                firebaseService.getBuyerOrders(buyerId).collectLatest { remoteOrders ->
                    remoteOrders.forEach { order ->
                        orderDao.insertOrder(order.toEntity())
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return orderDao.getBuyerOrders(buyerId).map { it.map { o -> o.toModel() } }
    }

    suspend fun updateOrderStatus(orderId: String, status: OrderStatus) {
        orderDao.updateOrderStatus(orderId, status.name, System.currentTimeMillis())
        firebaseService.updateOrderStatus(orderId, status)
    }

    suspend fun updateSubscriptionExpiry(uid: String, expiry: Long) {
        val user = userDao.getUserById(uid)
        if (user != null) {
            userDao.updateUser(user.copy(subscriptionExpiry = expiry, isSubscribed = true))
        } else {
            val remoteUser = firebaseService.getUser(uid)
            if (remoteUser != null) {
                userDao.insertUser(remoteUser.copy(subscriptionExpiry = expiry, isSubscribed = true).toEntity())
            }
        }
        firebaseService.updateSubscriptionExpiry(uid, expiry)
    }

    // Subscriptions
    suspend fun requestSubscription(request: SubscriptionRequest) {
        val finalId = if (request.id.isEmpty()) java.util.UUID.randomUUID().toString() else request.id
        val finalRequest = request.copy(id = finalId)
        subscriptionDao.insertRequest(finalRequest.toEntity())
        firebaseService.requestSubscription(finalRequest)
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
