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

    fun signOut() {
        try {
            auth?.signOut()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun getUser(uid: String): UserApp? {
        val database = db ?: return null
        return try {
            val doc = database.collection("users").document(uid).get().await()
            if (!doc.exists()) return null
            
            val data = doc.data ?: return null
            val accountTypeStr = data["accountType"] as? String ?: "NONE"
            val accountType = try { AccountType.valueOf(accountTypeStr) } catch(e: Exception) { AccountType.NONE }
            
            val email = data["email"] as? String ?: ""
            val displayName = data["displayName"] as? String ?: ""
            val photoUrl = data["photoUrl"] as? String ?: ""
            val isSubscribedRaw = data["isSubscribed"] as? Boolean ?: false
            val exp = data["subscriptionExpiry"] ?: data["subscription"] ?: data["expiry"] ?: data["isSubscribed"]
            val subscriptionExpiry = when (exp) {
                is Number -> exp.toLong()
                is com.google.firebase.Timestamp -> exp.toDate().time
                is java.util.Date -> exp.time
                is String -> exp.toLongOrNull()
                else -> null
            }
            val isSubscribed = isSubscribedRaw || (subscriptionExpiry != null && subscriptionExpiry > System.currentTimeMillis())
            val followedStores = (data["followedStores"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
            val fcmToken = data["fcmToken"] as? String ?: ""
            
            val storeDetailsMap = data["storeDetails"] as? Map<*, *>
            val storeDetails = storeDetailsMap?.let {
                StoreDetails(
                    storeName = it["storeName"] as? String ?: "",
                    ownerName = it["ownerName"] as? String ?: "",
                    phone = it["phone"] as? String ?: "",
                    whatsapp = it["whatsapp"] as? String ?: "",
                    address = it["address"] as? String ?: "",
                    logoUrl = it["logoUrl"] as? String ?: "",
                    bio = it["bio"] as? String ?: "",
                    followerCount = (it["followerCount"] as? Number)?.toInt() ?: 0,
                    productCount = (it["productCount"] as? Number)?.toInt() ?: 0
                )
            }
            
            UserApp(
                uid = uid,
                email = email,
                displayName = displayName,
                photoUrl = photoUrl,
                accountType = accountType,
                isSubscribed = isSubscribed,
                subscriptionExpiry = subscriptionExpiry,
                storeDetails = storeDetails,
                followedStores = followedStores,
                fcmToken = fcmToken
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getUserFlow(uid: String): Flow<UserApp?> = callbackFlow {
        val database = db
        if (database == null) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val subscription = database.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val data = snapshot.data
                    if (data != null) {
                        val accountTypeStr = data["accountType"] as? String ?: "NONE"
                        val accountType = try { AccountType.valueOf(accountTypeStr) } catch(e: Exception) { AccountType.NONE }
                        
                        val email = data["email"] as? String ?: ""
                        val displayName = data["displayName"] as? String ?: ""
                        val photoUrl = data["photoUrl"] as? String ?: ""
                        val isSubscribedRaw = data["isSubscribed"] as? Boolean ?: false
                        val exp = data["subscriptionExpiry"] ?: data["subscription"] ?: data["expiry"] ?: data["isSubscribed"]
                        val subscriptionExpiry = when (exp) {
                            is Number -> exp.toLong()
                            is com.google.firebase.Timestamp -> exp.toDate().time
                            is java.util.Date -> exp.time
                            is String -> exp.toLongOrNull()
                            else -> null
                        }
                        val isSubscribed = isSubscribedRaw || (subscriptionExpiry != null && subscriptionExpiry > System.currentTimeMillis())
                        val followedStores = (data["followedStores"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
                        val fcmToken = data["fcmToken"] as? String ?: ""
                        
                        val storeDetailsMap = data["storeDetails"] as? Map<*, *>
                        val storeDetails = storeDetailsMap?.let {
                            StoreDetails(
                                storeName = it["storeName"] as? String ?: "",
                                ownerName = it["ownerName"] as? String ?: "",
                                phone = it["phone"] as? String ?: "",
                                whatsapp = it["whatsapp"] as? String ?: "",
                                address = it["address"] as? String ?: "",
                                logoUrl = it["logoUrl"] as? String ?: "",
                                bio = it["bio"] as? String ?: "",
                                followerCount = (it["followerCount"] as? Number)?.toInt() ?: 0,
                                productCount = (it["productCount"] as? Number)?.toInt() ?: 0
                            )
                        }
                        
                        val user = UserApp(
                            uid = uid,
                            email = email,
                            displayName = displayName,
                            photoUrl = photoUrl,
                            accountType = accountType,
                            isSubscribed = isSubscribed,
                            subscriptionExpiry = subscriptionExpiry,
                            storeDetails = storeDetails,
                            followedStores = followedStores,
                            fcmToken = fcmToken
                        )
                        trySend(user)
                    } else {
                        trySend(null)
                    }
                } else {
                    trySend(null)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun saveUser(user: UserApp) {
        val userMap = mutableMapOf<String, Any>(
            "uid" to user.uid,
            "email" to user.email,
            "displayName" to user.displayName,
            "photoUrl" to user.photoUrl,
            "accountType" to user.accountType.name,
            "isSubscribed" to user.isSubscribed,
            "followedStores" to user.followedStores,
            "fcmToken" to user.fcmToken
        )
        user.subscriptionExpiry?.let { userMap["subscriptionExpiry"] = it }
        user.storeDetails?.let { details ->
            val detailsMap = mapOf(
                "storeName" to details.storeName,
                "ownerName" to details.ownerName,
                "phone" to details.phone,
                "whatsapp" to details.whatsapp,
                "address" to details.address,
                "logoUrl" to details.logoUrl,
                "bio" to details.bio,
                "followerCount" to details.followerCount,
                "productCount" to details.productCount
            )
            userMap["storeDetails"] = detailsMap
        }
        
        try {
            db?.collection("users")?.document(user.uid)?.set(userMap, com.google.firebase.firestore.SetOptions.merge())?.await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun updateAccountType(uid: String, type: AccountType) {
        try {
            // First try to update, if document doesn't exist it will fail
            db?.collection("users")?.document(uid)?.update("accountType", type.name)?.await()
        } catch (e: Exception) {
            e.printStackTrace()
            // If it failed, try setting the "accountType" with merge or ignore
            try {
                db?.collection("users")?.document(uid)?.set(mapOf("accountType" to type.name), com.google.firebase.firestore.SetOptions.merge())?.await()
            } catch (e2: Exception) {
                e2.printStackTrace()
            }
        }
    }

    suspend fun updateStoreDetails(uid: String, details: StoreDetails) {
        val detailsMap = mapOf(
            "storeName" to details.storeName,
            "ownerName" to details.ownerName,
            "phone" to details.phone,
            "whatsapp" to details.whatsapp,
            "address" to details.address,
            "logoUrl" to details.logoUrl,
            "bio" to details.bio,
            "followerCount" to details.followerCount,
            "productCount" to details.productCount
        )
        try {
            db?.collection("users")?.document(uid)?.update("storeDetails", detailsMap)?.await()
        } catch (e: Exception) {
            e.printStackTrace()
            try {
                db?.collection("users")?.document(uid)?.set(mapOf("storeDetails" to detailsMap), com.google.firebase.firestore.SetOptions.merge())?.await()
            } catch (e2: Exception) {
                e2.printStackTrace()
            }
        }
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
        try {
            val database = db ?: return
            val docId = if (product.id.isEmpty()) database.collection("products").document().id else product.id
            val productWithId = product.copy(id = docId)
            database.collection("products").document(docId).set(productWithId).await()
            
            // Update product count atomically
            db?.collection("users")?.document(product.merchantId)?.update(
                "storeDetails.productCount", com.google.firebase.firestore.FieldValue.increment(1)
            )?.await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteProduct(productId: String, merchantId: String) {
        try {
            db?.collection("products")?.document(productId)?.delete()?.await()
            // Update product count atomically
            db?.collection("users")?.document(merchantId)?.update(
                "storeDetails.productCount", com.google.firebase.firestore.FieldValue.increment(-1)
            )?.await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun followStore(buyerId: String, merchantId: String) {
        try {
            val user = getUser(buyerId) ?: return
            val followed = user.followedStores.toMutableList()
            if (!followed.contains(merchantId)) {
                followed.add(merchantId)
                db?.collection("users")?.document(buyerId)?.update("followedStores", com.google.firebase.firestore.FieldValue.arrayUnion(merchantId))?.await()
                
                // Update follower count atomically
                db?.collection("users")?.document(merchantId)?.update(
                    "storeDetails.followerCount", com.google.firebase.firestore.FieldValue.increment(1)
                )?.await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun unfollowStore(buyerId: String, merchantId: String) {
        try {
            val user = getUser(buyerId) ?: return
            val followed = user.followedStores.toMutableList()
            if (followed.contains(merchantId)) {
                followed.remove(merchantId)
                db?.collection("users")?.document(buyerId)?.update("followedStores", com.google.firebase.firestore.FieldValue.arrayRemove(merchantId))?.await()
                
                // Update follower count atomically
                db?.collection("users")?.document(merchantId)?.update(
                    "storeDetails.followerCount", com.google.firebase.firestore.FieldValue.increment(-1)
                )?.await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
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
        try {
            val database = db ?: return
            val docId = if (request.id.isEmpty()) database.collection("subscriptions").document().id else request.id
            database.collection("subscriptions").document(docId).set(request.copy(id = docId)).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun placeOrder(order: Order) {
        try {
            val database = db ?: return
            val docId = if (order.id.isEmpty()) database.collection("orders").document().id else order.id
            database.collection("orders").document(docId).set(order.copy(id = docId)).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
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
        try {
            db?.collection("orders")?.document(orderId)
                ?.update(
                    "status", status,
                    "lastUpdated", System.currentTimeMillis()
                )?.await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun updateSubscriptionExpiry(uid: String, expiry: Long) {
        try {
            db?.collection("users")?.document(uid)?.update(
                "subscriptionExpiry", expiry,
                "isSubscribed", true
            )?.await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
