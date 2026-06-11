package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable sealed class Screen {
    @Serializable data object Splash : Screen()
    @Serializable data object Login : Screen()
    @Serializable data object AccountTypeSelection : Screen()
    
    @Serializable data object MerchantHome : Screen()
    @Serializable data object MerchantOrders : Screen()
    @Serializable data class AddEditProduct(val productId: String = "") : Screen()
    
    @Serializable data object BuyerHome : Screen()
    @Serializable data object BuyerOrders : Screen()
    @Serializable data class ProductDetails(val productId: String = "") : Screen()
    @Serializable data object Favorites : Screen()
    @Serializable data object Cart : Screen()
    
    @Serializable data object AdminPanel : Screen()
}

// Helper object for simple string routes if needed, 
// but we'll try to use the objects with Serialization
val ScreenList = listOf(
    Screen.Splash, Screen.Login, Screen.AccountTypeSelection,
    Screen.MerchantHome, Screen.AddEditProduct(""),
    Screen.BuyerHome, Screen.Favorites, Screen.Cart, Screen.AdminPanel
)
