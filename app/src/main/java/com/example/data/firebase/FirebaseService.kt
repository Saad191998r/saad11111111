package com.example.data.firebase

import com.example.data.models.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.FirebaseUser

class FirebaseService {
    private val auth: FirebaseAuth? by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Throwable) {
            e.printStackTrace()
            null
        }
    }

    suspend fun signInWithGoogle(idToken: String): FirebaseUser? {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        return auth?.signInWithCredential(credential)?.await()?.user
    }

    private val db: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Throwable) {
            e.printStackTrace()
            null
        }
    }

    val currentUser get() = auth?.currentUser

    suspend fun getUser(uid: String): UserApp? {
        val database = db ?: return null
        return try {
            database.collection("users").document(uid).get().await().toObject(UserApp::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveUser(user: UserApp) {
        db?.collection("users")?.document(user.uid)?.set(user)?.await()
    }

    suspend fun updateAccountType(uid: String, type: AccountType) {
        db?.collection("users")?.document(uid)?.update("accountType", type)?.await()
    }

    suspend fun updateStoreDetails(uid: String, details: StoreDetails) {
        db?.collection("users")?.document(uid)?.update("storeDetails", details)?.await()
    }

    fun getProducts(): Flow<List<Product>> = callbackFlow {
        val database = db
        if (database == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val subscription = database.collection("products")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.toObjects(Product::class.java) ?: emptyList()
                trySend(products)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun addProduct(product: Product) {
        val database = db ?: return
        val ref = database.collection("products").document()
        val productWithId = product.copy(id = ref.id)
        ref.set(productWithId).await()
        
        // Update product count
        val user = getUser(product.merchantId)
        user?.storeDetails?.let {
            val newDetails = it.copy(productCount = it.productCount + 1)
            updateStoreDetails(product.merchantId, newDetails)
        }
    }

    suspend fun deleteProduct(productId: String, merchantId: String) {
        db?.collection("products")?.document(productId)?.delete()?.await()
        // Update product count
        val user = getUser(merchantId)
        user?.storeDetails?.let {
            val newDetails = it.copy(productCount = (it.productCount - 1).coerceAtLeast(0))
            updateStoreDetails(merchantId, newDetails)
        }
    }

    suspend fun followStore(buyerId: String, merchantId: String) {
        val user = getUser(buyerId) ?: return
        val followed = user.followedStores.toMutableList()
        if (!followed.contains(merchantId)) {
            followed.add(merchantId)
            db?.collection("users")?.document(buyerId)?.update("followedStores", followed)?.await()
            
            // Update follower count
            val merchant = getUser(merchantId)
            merchant?.storeDetails?.let {
                val newDetails = it.copy(followerCount = it.followerCount + 1)
                updateStoreDetails(merchantId, newDetails)
            }
        }
    }

    suspend fun unfollowStore(buyerId: String, merchantId: String) {
        val user = getUser(buyerId) ?: return
        val followed = user.followedStores.toMutableList()
        if (followed.contains(merchantId)) {
            followed.remove(merchantId)
            db?.collection("users")?.document(buyerId)?.update("followedStores", followed)?.await()
            
            // Update follower count
            val merchant = getUser(merchantId)
            merchant?.storeDetails?.let {
                val newDetails = it.copy(followerCount = (it.followerCount - 1).coerceAtLeast(0))
                updateStoreDetails(merchantId, newDetails)
            }
        }
    }

    fun getFollowingProducts(followedStores: List<String>): Flow<List<Product>> = callbackFlow {
        val database = db
        if (database == null || followedStores.isEmpty()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        
        val subscription = database.collection("products")
            .whereIn("merchantId", followedStores)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.toObjects(Product::class.java) ?: emptyList()
                trySend(products)
            }
        awaitClose { subscription.remove() }
    }
    
    suspend fun requestSubscription(request: SubscriptionRequest) {
        val database = db ?: return
        val ref = database.collection("subscriptions").document()
        database.collection("subscriptions").document(ref.id).set(request.copy(id = ref.id)).await()
    }

    suspend fun placeOrder(order: Order) {
        val database = db ?: return
        val ref = database.collection("orders").document()
        database.collection("orders").document(ref.id).set(order.copy(id = ref.id)).await()
    }

    fun getMerchantOrders(merchantId: String): Flow<List<Order>> = callbackFlow {
        val database = db
        if (database == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val subscription = database.collection("orders")
            .whereEqualTo("merchantId", merchantId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val orders = snapshot?.toObjects(Order::class.java) ?: emptyList()
                trySend(orders)
            }
        awaitClose { subscription.remove() }
    }

    fun getBuyerOrders(buyerId: String): Flow<List<Order>> = callbackFlow {
        val database = db
        if (database == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val subscription = database.collection("orders")
            .whereEqualTo("buyerId", buyerId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val orders = snapshot?.toObjects(Order::class.java) ?: emptyList()
                trySend(orders)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun updateOrderStatus(orderId: String, status: OrderStatus) {
        db?.collection("orders")?.document(orderId)
            ?.update(
                "status", status,
                "lastUpdated", System.currentTimeMillis()
            )?.await()
    }
}
