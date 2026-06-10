package com.example.data.models

import kotlinx.serialization.Serializable

@Serializable
enum class AccountType {
    NONE, MERCHANT, BUYER, ADMIN
}

@Serializable
data class UserApp(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val accountType: AccountType = AccountType.NONE,
    val isSubscribed: Boolean = false,
    val subscriptionExpiry: Long? = null,
    val storeDetails: StoreDetails? = null,
    val followedStores: List<String> = emptyList(),
    val fcmToken: String = ""
)

@Serializable
data class StoreDetails(
    val storeName: String = "",
    val ownerName: String = "",
    val phone: String = "",
    val whatsapp: String = "",
    val address: String = "",
    val logoUrl: String = "",
    val bio: String = "",
    val followerCount: Int = 0,
    val productCount: Int = 0
)

@Serializable
data class Product(
    val id: String = "",
    val merchantId: String = "",
    val merchantName: String = "",
    val merchantWhatsapp: String = "",
    val merchantLogo: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val description: String = "",
    val imageUrl: String = "",
    val category: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class CartItem(
    val product: Product,
    var quantity: Int = 1
)

@Serializable
enum class OrderStatus {
    PENDING, SEEN, PROCESSING, COMPLETED, CANCELLED
}

@Serializable
data class Order(
    val id: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val merchantId: String = "",
    val items: List<CartItem> = emptyList(),
    val totalPrice: Double = 0.0,
    val status: OrderStatus = OrderStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val lastUpdated: Long = System.currentTimeMillis()
)

@Serializable
data class SubscriptionRequest(
    val id: String = "",
    val merchantId: String = "",
    val merchantName: String = "",
    val amount: Double = 10000.0,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val createdAt: Long = System.currentTimeMillis()
)
