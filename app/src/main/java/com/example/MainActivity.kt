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
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            val requestPermissionLauncher = registerForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
            ) { _ -> }
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }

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
    val context = androidx.compose.ui.platform.LocalContext.current
    
    LaunchedEffect(Unit) {
        val connectivityManager = context.getSystemService(android.net.ConnectivityManager::class.java)
        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(network)
        val isConnected = capabilities != null && (capabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) || capabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR))                
        if (!isConnected) {
            android.widget.Toast.makeText(context, "يجب الاتصال بالانترنت", android.widget.Toast.LENGTH_LONG).show()
        }
    }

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
                    onAddProduct = { product -> navController.navigate(Screen.AddEditProduct(product?.id ?: "")) },
                    onOrders = { navController.navigate(Screen.MerchantOrders) },
                    onSignOut = { 
                        authViewModel.signOut()
                        try {
                            val gso = com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(
                                com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN
                            )
                                .requestEmail()
                                .requestProfile()
                                .requestIdToken(context.getString(com.example.R.string.default_web_client_id))
                                .build()
                            val client = com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(context, gso)
                            client.signOut()
                            client.revokeAccess()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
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

        composable<Screen.AddEditProduct> { backStackEntry ->
            val route: Screen.AddEditProduct = backStackEntry.toRoute()
            val product = merchantViewModel.merchantProducts.value.find { it.id == route.productId }
            user?.let {
                AddEditProductScreen(
                    merchantViewModel = merchantViewModel,
                    currentUser = it,
                    product = product,
                    onSuccess = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable<Screen.BuyerHome> {
            user?.let { currentBuyer ->
                var showProfileDialog by remember { mutableStateOf(false) }
                BuyerHomeScreen(
                    marketViewModel = marketViewModel,
                    cartViewModel = cartViewModel,
                    currentUser = currentBuyer,
                    onProductClick = { product -> 
                        navController.navigate(Screen.ProductDetails(product.id)) 
                    },
                    onCartClick = { navController.navigate(Screen.Cart) },
                    onFavoritesClick = { navController.navigate(Screen.Favorites) },
                    onProfileClick = { showProfileDialog = true },
                    onOrdersClick = { navController.navigate(Screen.BuyerOrders) }
                )

                if (showProfileDialog) {
                    BuyerProfileDialog(
                        currentUser = currentBuyer,
                        onDismiss = { showProfileDialog = false },
                        onSignOut = {
                            showProfileDialog = false
                            authViewModel.signOut()
                            try {
                                val gso = com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(
                                    com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN
                                )
                                    .requestEmail()
                                    .requestProfile()
                                    .requestIdToken(context.getString(com.example.R.string.default_web_client_id))
                                    .build()
                                val client = com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(context, gso)
                                client.signOut()
                                client.revokeAccess()
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                            navController.navigate(Screen.Login) { popUpTo(0) }
                        }
                    )
                }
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
                initialProduct = product,
                marketViewModel = marketViewModel,
                cartViewModel = cartViewModel,
                currentUser = user,
                onBack = { navController.popBackStack() }
            )
        }

        composable<Screen.Favorites> {
            val favorites by marketViewModel.favorites.collectAsState()
            val allProducts by marketViewModel.products.collectAsState()
            
            FavoritesScreen(
                allProducts = allProducts,
                favorites = favorites,
                followedStores = user?.followedStores ?: emptyList(),
                onProductClick = { navController.navigate(Screen.ProductDetails(it.id)) },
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
