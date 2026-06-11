package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.net.Uri
import coil.compose.AsyncImage
import com.example.R
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.data.models.Product
import com.example.data.models.StoreDetails
import com.example.data.models.UserApp
import com.example.ui.viewmodels.MerchantViewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MerchantHomeScreen(
    merchantViewModel: MerchantViewModel,
    currentUser: UserApp,
    onAddProduct: (Product?) -> Unit,
    onOrders: () -> Unit,
    onSignOut: () -> Unit
) {
    val products by merchantViewModel.merchantProducts.collectAsState()
    var showProfileDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showCreateStoreDialog by remember { mutableStateOf(false) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }
    var showProductDetailsDialog by remember { mutableStateOf<Product?>(null) }
    
    val isSubscriptionActive = currentUser.isSubscribed && (currentUser.subscriptionExpiry == null || currentUser.subscriptionExpiry > System.currentTimeMillis())

    LaunchedEffect(currentUser.uid) {
        merchantViewModel.loadMerchantProducts(currentUser.uid)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text(stringResource(id = R.string.app_name), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("لوحة تحكم التاجر", style = MaterialTheme.typography.labelSmall, color = Emerald600)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            if (isSubscriptionActive) {
                FloatingActionButton(
                    onClick = { onAddProduct(null) },
                    containerColor = Emerald600,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Product", modifier = Modifier.size(32.dp))
                }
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
                    onClick = { showCreateStoreDialog = true },
                    icon = { Icon(Icons.Default.Storefront, contentDescription = "My Store") },
                    label = { Text("متجري", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent,
                        selectedTextColor = Emerald600,
                        unselectedIconColor = Slate400,
                        unselectedTextColor = Slate400
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onOrders,
                    icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Orders") },
                    label = { Text("الطلبات", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent,
                        selectedTextColor = Emerald600,
                        unselectedIconColor = Slate400,
                        unselectedTextColor = Slate400
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { showNotificationsDialog = true },
                    icon = { Icon(Icons.Default.Notifications, contentDescription = "Notifications") },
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
                    onClick = { showProfileDialog = true },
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
        if (showProfileDialog) {
            MerchantProfileDialog(
                currentUser = currentUser,
                onDismiss = { showProfileDialog = false },
                onSignOut = {
                    showProfileDialog = false
                    onSignOut()
                }
            )
        }
        if (showNotificationsDialog) {
            MerchantNotificationsDialog(
                onDismiss = { showNotificationsDialog = false }
            )
        }
        if (showCreateStoreDialog) {
            CreateStoreDialog(
                currentUser = currentUser,
                onSave = { details ->
                    merchantViewModel.updateStoreDetails(currentUser.uid, details)
                    showCreateStoreDialog = false
                },
                onDismiss = { showCreateStoreDialog = false }
            )
        }
        if (showProductDetailsDialog != null) {
            ProductDetailsDialog(
                product = showProductDetailsDialog!!,
                onDismiss = { showProductDetailsDialog = null }
            )
        }
        if (productToDelete != null) {
            AlertDialog(
                onDismissRequest = { productToDelete = null },
                title = { Text("حذف المنتج", fontWeight = FontWeight.Bold) },
                text = { Text("هل أنت متأكد من أنك تريد حذف منتج \"${productToDelete?.name}\"؟ لا يمكن التراجع عن هذا الإجراء.") },
                confirmButton = {
                    Button(
                        onClick = {
                            productToDelete?.let {
                                merchantViewModel.deleteProduct(it.id, currentUser.uid)
                            }
                            productToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                    ) {
                        Text("نعم، احذف", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { productToDelete = null }) {
                        Text("إلغاء", color = Slate600)
                    }
                },
                shape = RoundedCornerShape(20.dp),
                containerColor = Color.White
            )
        }
        LazyColumn(
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Subscription Card
            item {
                SubscriptionCard(currentUser) {
                    merchantViewModel.requestSubscription(currentUser.uid, currentUser.storeDetails?.storeName ?: currentUser.displayName)
                }
            }

            if (currentUser.storeDetails == null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Emerald50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Emerald100)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(Icons.Default.Storefront, contentDescription = null, tint = Emerald600, modifier = Modifier.size(48.dp))
                            Text("قم بإنشاء متجرك الجديد", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Slate800)
                            Text("املأ معلومات متجرك مثل الاسم، الهاتف، والواتساب للبدء في إضافة منتجاتك.", style = MaterialTheme.typography.bodyMedium, color = Slate600, textAlign = TextAlign.Center)
                            Button(
                                onClick = { showCreateStoreDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("إنشاء متجر الآن", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            } else {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            AsyncImage(
                                model = currentUser.storeDetails?.logoUrl?.ifEmpty { "https://picsum.photos/250" } ?: "https://picsum.photos/250",
                                contentDescription = "Logo",
                                modifier = Modifier.size(64.dp).clip(CircleShape).background(Emerald50),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = currentUser.storeDetails?.storeName ?: "", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Slate800)
                                Text(text = currentUser.storeDetails?.bio ?: "لا يوجد وصف للمحل", style = MaterialTheme.typography.bodySmall, color = Slate500)
                                Text(text = "📍 ${currentUser.storeDetails?.address}", style = MaterialTheme.typography.labelSmall, color = Slate400)
                            }
                            IconButton(
                                onClick = { showCreateStoreDialog = true },
                                modifier = Modifier.background(Slate50, CircleShape)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Store", tint = Slate600, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            // Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StatCard(
                        title = "المنتجات",
                        value = products.size.toString(),
                        icon = Icons.Default.Inventory,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "المتابعين",
                        value = currentUser.storeDetails?.followerCount?.toString() ?: "0",
                        icon = Icons.Default.Group,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onOrders() },
                    shape = RoundedCornerShape(24.dp),
                    color = Emerald50,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Emerald100)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(shape = CircleShape, color = Emerald600, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.padding(12.dp), tint = Color.White)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("إدارة الطلبات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Slate800)
                            Text("شاهد طلبات الحجز الجديدة وحدث حالتها", style = MaterialTheme.typography.bodySmall, color = Slate600)
                        }
                        Icon(Icons.Default.ArrowForwardIos, contentDescription = null, modifier = Modifier.size(16.dp), tint = Emerald600)
                    }
                }
            }

            item {
                Text(
                    text = "منتجاتك",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (products.isEmpty()) {
                item {
                    EmptyState("لا يوجد منتجات حالياً. ابدأ بإضافة منتجاتك.")
                }
            } else {
                items(products) { product ->
                    MerchantProductRow(
                        product = product,
                        onDelete = { productToDelete = product },
                        onEdit = { onAddProduct(product) },
                        onClick = { showProductDetailsDialog = product }
                    )
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun SubscriptionCard(user: UserApp, onRenew: () -> Unit) {
    val currentTime = System.currentTimeMillis()
    val isSubscribed = user.isSubscribed && (user.subscriptionExpiry == null || user.subscriptionExpiry > currentTime)

    val remainingDays = if (isSubscribed) {
        if (user.subscriptionExpiry != null) {
            val diff = user.subscriptionExpiry - currentTime
            (diff / (1000 * 60 * 60 * 24)).coerceAtLeast(0)
        } else {
            -1L // Unlimited or Not specified
        }
    } else 0
    
    val formattedDate = if (user.subscriptionExpiry != null && user.subscriptionExpiry > 0) {
        val sdf = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale("ar"))
        sdf.format(java.util.Date(user.subscriptionExpiry))
    } else "غير محدد"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = if (isSubscribed) Emerald600 else Color(0xFFD32F2F),
        shadowElevation = 12.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Decorative background circle as per design
            Surface(
                modifier = Modifier.size(120.dp).offset(x = (-40).dp, y = (60).dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.1f)
            ) {}

            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = if (isSubscribed) "حالة الاشتراك النشط" else "الاشتراك غير نشط",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (isSubscribed) {
                                    if (remainingDays >= 0) "$remainingDays يوم" else "غير محدود"
                                } else "منتهي",
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            if (isSubscribed) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "متبقية",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                        }
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = if (isSubscribed) "ينتهي $formattedDate" else "منتهي",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val context = LocalContext.current
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW)
                            intent.data = Uri.parse("https://wa.me/9647819741646?text=مرحبا، اريد تجديد اشتراكي.")
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = if(isSubscribed) Emerald700 else Color(0xFFD32F2F))
                    ) {
                        Text("تجديد الاشتراك عبر واتساب", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.labelSmall, color = Slate400, fontWeight = FontWeight.Medium)
            Text(text = value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Slate800)
        }
    }
}

@Composable
fun MerchantProductRow(product: Product, onDelete: () -> Unit, onEdit: () -> Unit, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate100)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = product.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Slate800)
                Text(text = "${com.example.ui.utils.PriceFormatter.format(product.price)} د.ع", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Emerald600)
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Slate400, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Slate400, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun EmptyState(msg: String) {
    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
        Text(text = msg, color = Color.Gray, textAlign = TextAlign.Center)
    }
}

@Composable
fun MerchantProfileDialog(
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
                text = "تفاصيل حساب التاجر",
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
                                text = if (currentUser.displayName.isNotEmpty()) currentUser.displayName.take(1).uppercase() else "M",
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
                        text = currentUser.email.ifEmpty { "merchant@example.com" },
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
                            Text("تاجر (صاحب محل)", color = Slate800, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("اسم المتجر:", color = Slate400, style = MaterialTheme.typography.bodyMedium)
                            Text(currentUser.storeDetails?.storeName?.ifEmpty { "لم ينشأ بعد" } ?: "لم ينشأ بعد", color = Slate800, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
    val isActive = currentUser.isSubscribed && (currentUser.subscriptionExpiry == null || currentUser.subscriptionExpiry > System.currentTimeMillis())
                            Text("الاشتراك:", color = Slate400, style = MaterialTheme.typography.bodyMedium)
                            Text(if (isActive) "نشط ومفعل" else "غير مفعل", color = if (isActive) Emerald600 else Color.Red, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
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
fun MerchantNotificationsDialog(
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
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Emerald50),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("مرحباً بك في لوحة تحكم التاجر!", fontWeight = FontWeight.Bold, color = Emerald700, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("قم بإنشاء متجرك، إضافة منتجاتك، ومتابعة حجوزات وطلبات زبائنك لزيادة مبيعاتك.", color = Emerald700, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Slate50),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("طلبات الحجز الجديدة", fontWeight = FontWeight.Bold, color = Slate800, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("تحقق من تبويب الطلبات للاطلاع على الطلبات الجديدة المرسلة من قبل المشترين وتحديث حالتها.", color = Slate600, style = MaterialTheme.typography.bodySmall)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateStoreDialog(
    currentUser: UserApp,
    onSave: (StoreDetails) -> Unit,
    onDismiss: () -> Unit
) {
    var storeName by remember { mutableStateOf(currentUser.storeDetails?.storeName ?: "") }
    var ownerName by remember { mutableStateOf(currentUser.storeDetails?.ownerName ?: currentUser.displayName) }
    var phone by remember { mutableStateOf(currentUser.storeDetails?.phone ?: "") }
    var whatsapp by remember { mutableStateOf(currentUser.storeDetails?.whatsapp ?: "") }
    var address by remember { mutableStateOf(currentUser.storeDetails?.address ?: "") }
    var bio by remember { mutableStateOf(currentUser.storeDetails?.bio ?: "") }
    var logoUrl by remember { mutableStateOf(currentUser.storeDetails?.logoUrl ?: "") }

    val logoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { logoUrl = it.toString() }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Emerald600,
        unfocusedBorderColor = Slate200,
        focusedLabelColor = Emerald600,
        unfocusedLabelColor = Slate400,
        focusedTextColor = Slate800,
        unfocusedTextColor = Slate600
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {},
        title = {
            Text(
                text = if (currentUser.storeDetails == null) "إنشاء متجر جديد" else "تعديل بيانات المتجر",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Slate800,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = storeName,
                    onValueChange = { storeName = it },
                    label = { Text("اسم المتجر") },
                    placeholder = { Text("مثال: متجر الإلكترونيات السريعة") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it },
                    label = { Text("اسم صاحب العمل") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم الهاتف") },
                    placeholder = { Text("مثال: 078XXXXXXXX") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone
                    )
                )

                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = { Text("رقم واتساب لوصول الطلبات") },
                    placeholder = { Text("مثال: 96478XXXXXXXX") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone
                    )
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("عنوان المتجر") },
                    placeholder = { Text("مثال: بغداد - الكرادة") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("نبذة أو وصف المتجر") },
                    placeholder = { Text("مثال: متجر متخصص في بيع الهواتف وملحقاتها.") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 3
                )

                Text("شعار المتجر", style = MaterialTheme.typography.labelMedium, color = Slate800, fontWeight = FontWeight.Bold)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Slate50)
                        .clickable { logoLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (logoUrl.isNotEmpty()) {
                        AsyncImage(
                            model = logoUrl,
                            contentDescription = "Store Logo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Surface(
                            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.5f)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.padding(6.dp).size(20.dp), tint = Color.White)
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(48.dp), tint = Slate300)
                            Text("اختر شعاراً للمتجر", color = Slate400, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        if (storeName.isNotEmpty() && phone.isNotEmpty()) {
                            val details = StoreDetails(
                                storeName = storeName,
                                ownerName = ownerName,
                                phone = phone,
                                whatsapp = whatsapp,
                                address = address,
                                bio = bio,
                                logoUrl = logoUrl.ifEmpty { "https://picsum.photos/250" },
                                followerCount = currentUser.storeDetails?.followerCount ?: 0,
                                productCount = currentUser.storeDetails?.productCount ?: 0
                            )
                            onSave(details)
                        }
                    },
                    enabled = storeName.isNotEmpty() && phone.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("حفظ بيانات المتجر", fontWeight = FontWeight.Bold, color = Color.White)
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
                ) {
                    Text("إلغاء", color = Slate600)
                }
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailsDialog(
    product: Product,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = {},
        title = {
            Text(
                text = "تفاصيل المنتج",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Slate800,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Slate800
                    )

                    Surface(
                        color = Emerald50,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${com.example.ui.utils.PriceFormatter.format(product.price)} د.ع",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Emerald600,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "التصنيف:",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate400,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = product.category,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate600
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "تفاصيل المنتج:",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate400,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = product.description.ifEmpty { "لا يوجد وصف لهذا المنتج." },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate600
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "اسم المتجر:",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate400,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = product.merchantName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate600
                    )
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("إغلاق", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White
    )
}
