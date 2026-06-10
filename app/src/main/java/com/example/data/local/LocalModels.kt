package com.example.data.local

import androidx.room.*
import com.example.data.models.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val email: String,
    val displayName: String,
    val photoUrl: String,
    val accountType: AccountType,
    val isSubscribed: Boolean,
    val subscriptionExpiry: Long?,
    val storeDetails: StoreDetails?,
    val followedStores: List<String>,
    val fcmToken: String
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val merchantId: String,
    val merchantName: String,
    val merchantWhatsapp: String,
    val merchantLogo: String,
    val name: String,
    val price: Double,
    val description: String,
    val imageUrl: String,
    val category: String,
    val createdAt: Long
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val buyerId: String,
    val buyerName: String,
    val merchantId: String,
    val items: List<CartItem>,
    val totalPrice: Double,
    val status: OrderStatus,
    val createdAt: Long,
    val lastUpdated: Long
)

@Entity(tableName = "subscription_requests")
data class SubscriptionRequestEntity(
    @PrimaryKey val id: String,
    val merchantId: String,
    val merchantName: String,
    val amount: Double,
    val status: String,
    val createdAt: Long
)

// Converters for complex types
class Converters {
    private val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromAccountType(value: AccountType) = value.name

    @TypeConverter
    fun toAccountType(value: String) = AccountType.valueOf(value)

    @TypeConverter
    fun fromStoreDetails(value: StoreDetails?): String? = value?.let { json.encodeToString(value) }

    @TypeConverter
    fun toStoreDetails(value: String?): StoreDetails? = value?.let { json.decodeFromString(value) }

    @TypeConverter
    fun fromStringList(value: List<String>): String = json.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> = json.decodeFromString(value)

    @TypeConverter
    fun fromCartItemList(value: List<CartItem>): String = json.encodeToString(value)

    @TypeConverter
    fun toCartItemList(value: String): List<CartItem> = json.decodeFromString(value)

    @TypeConverter
    fun fromOrderStatus(value: OrderStatus) = value.name

    @TypeConverter
    fun toOrderStatus(value: String) = OrderStatus.valueOf(value)
}

// Extension functions to convert between Entity and Model
fun UserApp.toEntity() = UserEntity(uid, email, displayName, photoUrl, accountType, isSubscribed, subscriptionExpiry, storeDetails, followedStores, fcmToken)
fun UserEntity.toModel() = UserApp(uid, email, displayName, photoUrl, accountType, isSubscribed, subscriptionExpiry, storeDetails, followedStores, fcmToken)

fun Product.toEntity() = ProductEntity(id, merchantId, merchantName, merchantWhatsapp, merchantLogo, name, price, description, imageUrl, category, createdAt)
fun ProductEntity.toModel() = Product(id, merchantId, merchantName, merchantWhatsapp, merchantLogo, name, price, description, imageUrl, category, createdAt)

fun Order.toEntity() = OrderEntity(id, buyerId, buyerName, merchantId, items, totalPrice, status, createdAt, lastUpdated)
fun OrderEntity.toModel() = Order(id, buyerId, buyerName, merchantId, items, totalPrice, status, createdAt, lastUpdated)

fun SubscriptionRequest.toEntity() = SubscriptionRequestEntity(id, merchantId, merchantName, amount, status, createdAt)
fun SubscriptionRequestEntity.toModel() = SubscriptionRequest(id, merchantId, merchantName, amount, status, createdAt)
