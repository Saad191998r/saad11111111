package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.models.Product
import com.example.data.models.UserApp
import com.example.ui.viewmodels.CartViewModel
import com.example.ui.viewmodels.MarketViewModel
import com.example.ui.theme.*
import com.example.ui.utils.LocalNotificationHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyerHomeScreen(
    marketViewModel: MarketViewModel,
    cartViewModel: CartViewModel,
    currentUser: UserApp,
    onProductClick: (Product) -> Unit,
    onCartClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onProfileClick: () -> Unit,
    onOrdersClick: () -> Unit
) {
    val products by marketViewModel.filteredProducts.collectAsState()
    val searchQuery by marketViewModel.searchQuery.collectAsState()
    val selectedCategory by marketViewModel.selectedCategory.collectAsState()
    val favorites by marketViewModel.favorites.collectAsState()
    val context = LocalContext.current
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var hasUnreadNotifications by remember { mutableStateOf(false) }
    var hasNewFavorites by remember { mutableStateOf(false) }
    
    LaunchedEffect(currentUser.uid) {
        marketViewModel.startOrderTracking(currentUser.uid, context)
    }

    val notifiedProductIds = remember { mutableStateOf(setOf<String>()) }
    // Using a simpler time check for notifications: notifying for products created within the last 5 minutes.
    val notificationThresholdTime = System.currentTimeMillis() - (5 * 60 * 1000)

    LaunchedEffect(products, currentUser) {
        val followed = currentUser.followedStores
        products.forEach { product ->
            if (product.createdAt > notificationThresholdTime &&
                followed.contains(product.merchantId) &&
                !notifiedProductIds.value.contains(product.id)
            ) {
                notifiedProductIds.value = notifiedProductIds.value + product.id
                hasUnreadNotifications = true
                LocalNotificationHelper.showNotification(
                    context = context,
                    title = "منتج جديد في دكان!",
                    message = "قام متجر ${product.merchantName} بنشر منتج جديد: ${product.name}"
                )
            }
        }
    }

    val categories = listOf("All", "المفضلة", "إلكترونيات", "ملابس", "منزلية", "أخرى")

    Scaffold(
        containerColor = BackgroundSleek,
        topBar = {
            Column(modifier = Modifier.background(Color.White)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = Emerald600
                    ) {
                        Icon(
                            Icons.Default.Store,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(id = R.string.app_name),
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate800,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "منصة التجار",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald600,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { marketViewModel.onSearchQueryChange(it) },
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    placeholder = { Text("بحث عن منتجات أو متاجر...", color = Slate400) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Slate400) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Emerald600,
                        unfocusedBorderColor = Emerald100,
                        focusedContainerColor = Slate50,
                        unfocusedContainerColor = Slate50,
                        cursorColor = Emerald600
                    ),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )
                
                Divider(color = Emerald100.copy(alpha = 0.5f))
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = { /* Already Home */ },
                    icon = { 
                        Surface(
                            color = Emerald50,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(width = 48.dp, height = 32.dp)
                        ) {
                            Icon(Icons.Default.Home, contentDescription = "Home", modifier = Modifier.padding(4.dp), tint = Emerald600)
                        }
                    },
                    label = { Text("الرئيسية", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent,
                        selectedTextColor = Emerald600,
                        unselectedIconColor = Slate400,
                        unselectedTextColor = Slate400
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = {
                        hasNewFavorites = false
                        onFavoritesClick()
                    },
                    icon = { 
                        BadgedBox(
                            badge = {
                                if (hasNewFavorites) {
                                    Badge(containerColor = Color.Red, modifier = Modifier.size(8.dp))
                                }
                            }
                        ) {
                            Icon(Icons.Default.FavoriteBorder, contentDescription = "Favorites") 
                        }
                    },
                    label = { Text("المفضلة", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent,
                        selectedTextColor = Emerald600,
                        unselectedIconColor = Slate400,
                        unselectedTextColor = Slate400
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onCartClick,
                    icon = { 
                        val cartItems by cartViewModel.cartItems.collectAsState()
                        val cartCount = cartItems.sumOf { it.quantity }
                        BadgedBox(
                            badge = {
                                if (cartCount > 0) {
                                    Badge(
                                        containerColor = Color.Red,
                                        contentColor = Color.White
                                    ) {
                                        Text(cartCount.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = "Cart")
                        }
                    },
                    label = { Text("السلة", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent,
                        selectedTextColor = Emerald600,
                        unselectedIconColor = Slate400,
                        unselectedTextColor = Slate400
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { 
                        hasUnreadNotifications = false
                        showNotificationsDialog = true 
                    },
                    icon = { 
                        BadgedBox(
                            badge = {
                                if (hasUnreadNotifications) {
                                    Badge(
                                        containerColor = Color.Red,
                                        modifier = Modifier.size(8.dp)
                                    )
                                }
                            }
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                        }
                    },
                    label = { Text("الإشعارات", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent,
                        selectedTextColor = Emerald600,
                        unselectedIconColor = Slate400,
                        unselectedTextColor = Slate400
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onProfileClick,
                    icon = { Icon(Icons.Default.PersonOutline, contentDescription = "Profile") },
                    label = { Text("حسابي", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent,
                        selectedTextColor = Emerald600,
                        unselectedIconColor = Slate400,
                        unselectedTextColor = Slate400
                    )
                )
            }
        }
    ) { innerPadding ->
        if (showNotificationsDialog) {
            val newProducts = products.filter { notifiedProductIds.value.contains(it.id) }
            BuyerNotificationsDialog(
                newProducts = newProducts,
                onProductClick = { product ->
                    onProductClick(product)
                    notifiedProductIds.value = notifiedProductIds.value - product.id
                    showNotificationsDialog = false
                    if (notifiedProductIds.value.isEmpty()) hasUnreadNotifications = false
                },
                onDismiss = {
                    showNotificationsDialog = false
                    notifiedProductIds.value = emptySet()
                    hasUnreadNotifications = false
                }
            )
        }
        Column(modifier = Modifier.padding(innerPadding)) {
            ScrollableTabRow(
                selectedTabIndex = categories.indexOf(selectedCategory).coerceAtLeast(0),
                edgePadding = 16.dp,
                containerColor = Color.Transparent,
                divider = {},
                indicator = {}
            ) {
                categories.forEach { category ->
                    val isSelected = selectedCategory == category
                    Tab(
                        selected = isSelected,
                        onClick = { marketViewModel.onCategoryChange(category) },
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Surface(
                            color = if (isSelected) Emerald600 else Color.White,
                            shape = RoundedCornerShape(24.dp),
                            border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Emerald100),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = category,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                                color = if (isSelected) Color.White else Slate800,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                gridItems(products) { product ->
                    ProductCard(
                        product = product,
                        isFavorite = favorites.contains(product.id),
                        onFavoriteToggle = {
                            marketViewModel.toggleFavorite(product.id)
                            val message = if (favorites.contains(product.id)) "تمت الإزالة من المفضلة" else "تمت الإضافة للمفضلة ❤️"
                            if (!favorites.contains(product.id)) hasNewFavorites = true
                            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
                        },
                        onClick = { onProductClick(product) },
                        onAddToCart = {
                            cartViewModel.addToCart(product)
                            android.widget.Toast.makeText(context, "تمت إضافة \"${product.name}\" إلى السلة! 🛒", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    isFavorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onClick: () -> Unit,
    onAddToCart: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate100)
    ) {
        Column {
            Box {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentScale = ContentScale.Crop
                )
                // Floating price badge on bottom start of the image
                Surface(
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.BottomStart),
                    shape = RoundedCornerShape(8.dp),
                    color = Emerald600
                ) {
                    Text(
                        text = "${com.example.ui.utils.PriceFormatter.format(product.price)} د.ع",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.TopEnd)
                        .clickable { onFavoriteToggle() },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.85f)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        modifier = Modifier.padding(6.dp).size(20.dp),
                        tint = if (isFavorite) Color(0xFFEF4444) else Slate400
                    )
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Slate800,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${com.example.ui.utils.PriceFormatter.format(product.price)} د.ع",
                    style = MaterialTheme.typography.titleMedium,
                    color = Emerald600,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onAddToCart,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("أضف للسلة", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun BuyerProfileDialog(
    currentUser: UserApp,
    onDismiss: () -> Unit,
    onSignOut: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {},
        icon = {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Emerald600,
                modifier = Modifier.size(48.dp)
            )
        },
        title = {
            Text(
                text = "تفاصيل الحساب الشخصي",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Slate800,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (currentUser.photoUrl.isNotEmpty()) {
                    AsyncImage(
                        model = currentUser.photoUrl,
                        contentDescription = "Avatar",
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Surface(
                        modifier = Modifier.size(72.dp),
                        shape = CircleShape,
                        color = Emerald50
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (currentUser.displayName.isNotEmpty()) currentUser.displayName.take(1).uppercase() else "U",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Emerald600,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = currentUser.displayName.ifEmpty { "مستخدم تجريبي" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Slate800
                    )
                    Text(
                        text = currentUser.email.ifEmpty { "buyer@example.com" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500
                    )
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Slate50),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("نوع الحساب:", color = Slate400, style = MaterialTheme.typography.bodyMedium)
                            Text("مشتري (زبون)", color = Slate800, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("رقم المعرف الموحد:", color = Slate400, style = MaterialTheme.typography.bodyMedium)
                            Text(currentUser.uid.take(12) + "...", color = Slate800, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                Button(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.ExitToApp, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تسجيل الخروج", color = Color.White, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
                ) {
                    Text("إغلاق", color = Slate600)
                }
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White
    )
}

@Composable
fun BuyerNotificationsDialog(
    newProducts: List<Product>,
    onProductClick: (Product) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {},
        icon = {
            Icon(
                imageVector = Icons.Default.NotificationsActive,
                contentDescription = null,
                tint = Emerald600,
                modifier = Modifier.size(48.dp)
            )
        },
        title = {
            Text(
                text = "الإشعارات الواردة",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Slate800,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (newProducts.isEmpty()) {
                    Text(
                        text = "لا توجد إشعارات جديدة حالياً.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate400,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    androidx.compose.foundation.lazy.LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        lazyItems(newProducts) { product ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onProductClick(product) },
                                colors = CardDefaults.cardColors(containerColor = Emerald50),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = product.imageUrl,
                                        contentDescription = product.name,
                                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text("منتج جديد!", fontWeight = FontWeight.Bold, color = Emerald700, style = MaterialTheme.typography.bodySmall)
                                        Text(product.name, color = Slate800, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                        Text("${com.example.ui.utils.PriceFormatter.format(product.price)} د.ع", color = Emerald600, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
                ) {
                    Text("إغلاق", color = Slate600)
                }
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White
    )
}
