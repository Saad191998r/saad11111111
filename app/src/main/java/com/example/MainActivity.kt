package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.models.AccountType
import com.example.data.models.Product
import com.example.ui.navigation.Screen
import com.example.ui.screens.*
import com.example.ui.theme.SouqAlTajerTheme
import com.example.ui.viewmodels.AuthViewModel
import com.example.ui.viewmodels.CartViewModel
import com.example.ui.viewmodels.MarketViewModel
import com.example.ui.viewmodels.MerchantViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SouqAlTajerTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val marketViewModel: MarketViewModel = viewModel()
    val merchantViewModel: MerchantViewModel = viewModel()
    val cartViewModel: CartViewModel = viewModel()
    
    val user by authViewModel.user.collectAsState()
    val isLoading by authViewModel.isLoading.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash
    ) {
        composable<Screen.Splash> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (isLoading) {
                    CircularProgressIndicator()
                } else {
                    LaunchedEffect(user) {
                        if (user == null) {
                            navController.navigate(Screen.Login) { popUpTo(Screen.Splash) { inclusive = true } }
                        } else {
                            when (user?.accountType) {
                                AccountType.NONE -> navController.navigate(Screen.AccountTypeSelection) { popUpTo(Screen.Splash) { inclusive = true } }
                                AccountType.MERCHANT -> navController.navigate(Screen.MerchantHome) { popUpTo(Screen.Splash) { inclusive = true } }
                                AccountType.BUYER -> navController.navigate(Screen.BuyerHome) { popUpTo(Screen.Splash) { inclusive = true } }
                                else -> navController.navigate(Screen.Login)
                            }
                        }
                    }
                }
            }
        }

        composable<Screen.Login> {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Splash) { popUpTo(Screen.Login) { inclusive = true } }
                }
            )
        }

        composable<Screen.AccountTypeSelection> {
            AccountTypeSelectionScreen(
                viewModel = authViewModel,
                onSelectionComplete = { type ->
                    if (type == AccountType.MERCHANT) navController.navigate(Screen.MerchantHome)
                    else navController.navigate(Screen.BuyerHome)
                }
            )
        }

        composable<Screen.MerchantHome> {
            user?.let {
                MerchantHomeScreen(
                    merchantViewModel = merchantViewModel,
                    currentUser = it,
                    onAddProduct = { navController.navigate(Screen.AddEditProduct) },
                    onOrders = { navController.navigate(Screen.MerchantOrders) },
                    onEditProfile = { navController.navigate(Screen.MerchantProfile) },
                    onSignOut = { 
                        authViewModel.signOut()
                        navController.navigate(Screen.Login) { popUpTo(0) }
                    }
                )
            }
        }

        composable<Screen.MerchantOrders> {
            user?.let {
                MerchantOrdersScreen(
                    merchant = it,
                    viewModel = merchantViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable<Screen.MerchantProfile> {
            user?.let {
                MerchantProfileScreen(
                    merchantViewModel = merchantViewModel,
                    currentUser = it,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable<Screen.AddEditProduct> {
            user?.let {
                AddEditProductScreen(
                    merchantViewModel = merchantViewModel,
                    currentUser = it,
                    onSuccess = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable<Screen.BuyerHome> {
            user?.let { currentBuyer ->
                BuyerHomeScreen(
                    marketViewModel = marketViewModel,
                    cartViewModel = cartViewModel,
                    currentUser = currentBuyer,
                    onProductClick = { product -> 
                        navController.navigate(Screen.ProductDetails(product.id)) 
                    },
                    onCartClick = { navController.navigate(Screen.Cart) },
                    onFollowingClick = { navController.navigate(Screen.Following) },
                    onProfileClick = { /* Profile logic */ },
                    onOrdersClick = { navController.navigate(Screen.BuyerOrders) }
                )
            }
        }

        composable<Screen.BuyerOrders> {
            val orders by marketViewModel.buyerOrders.collectAsState()
            BuyerOrdersScreen(
                orders = orders,
                onBack = { navController.popBackStack() }
            )
        }

        composable<Screen.ProductDetails> { backStackEntry ->
            val route: Screen.ProductDetails = backStackEntry.toRoute()
            val product = marketViewModel.products.value.find { it.id == route.productId } 
                ?: Product(name = "منتج عينة", price = 25000.0)
            ProductDetailsScreen(
                product = product,
                marketViewModel = marketViewModel,
                cartViewModel = cartViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable<Screen.Following> {
            FollowingScreen(
                followedStores = user?.followedStores ?: emptyList(),
                onProductClick = { navController.navigate(Screen.ProductDetails) },
                onBack = { navController.popBackStack() }
            )
        }

        composable<Screen.Cart> {
            CartScreen(
                cartViewModel = cartViewModel,
                currentUser = user,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
