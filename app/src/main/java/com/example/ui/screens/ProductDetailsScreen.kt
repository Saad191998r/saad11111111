package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.models.Product
import com.example.data.models.UserApp
import com.example.ui.viewmodels.CartViewModel
import com.example.ui.viewmodels.MarketViewModel
import androidx.compose.foundation.clickable

import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailsScreen(
    initialProduct: Product,
    marketViewModel: MarketViewModel,
    cartViewModel: CartViewModel,
    currentUser: UserApp?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var product by remember(initialProduct) { mutableStateOf(initialProduct) }
    val scrollState = rememberScrollState()
    
    val favorites by marketViewModel.favorites.collectAsState()
    val isFavorite = favorites.contains(product.id)
    val isFollowing = currentUser?.followedStores?.contains(product.merchantId) == true

    var showStoreDetails by remember { mutableStateOf(false) }
    var storeDetailsUser by remember { mutableStateOf<UserApp?>(null) }
    LaunchedEffect(product.merchantId) {
        storeDetailsUser = marketViewModel.getMerchantDetails(product.merchantId)
    }

    Scaffold(
        containerColor = BackgroundSleek,
        topBar = {
            TopAppBar(
                title = { Text(product.category, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Surface(shape = CircleShape, color = Slate50, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", modifier = Modifier.padding(8.dp), tint = Slate800)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = {
                        marketViewModel.toggleFavorite(product.id)
                        val message = if (isFavorite) "تمت الإزالة من المفضلة" else "تمت الإضافة للمفضلة ❤️"
                        android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
                    }) {
                        Surface(shape = CircleShape, color = Slate50, modifier = Modifier.size(40.dp)) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                modifier = Modifier.padding(8.dp),
                                tint = if (isFavorite) Color(0xFFEF4444) else Slate800
                            )
                        }
                    }
                    IconButton(onClick = {
                        val sendIntent: Intent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "شاهد هذا المنتج: ${product.name} بسعر ${product.price} د.ع\n${product.imageUrl}")
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, null))
                    }) {
                        Surface(shape = CircleShape, color = Slate50, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.padding(8.dp), tint = Slate800)
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 16.dp
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).navigationBarsPadding(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { 
                            cartViewModel.addToCart(product, 1)
                            android.widget.Toast.makeText(context, "تمت إضافة \"${product.name}\" إلى السلة! 🛒", android.widget.Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(2.dp, Emerald100),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Emerald700)
                    ) {
                        Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("السلة", fontWeight = FontWeight.Bold)
                    }
                    
                    Button(
                        onClick = {
                            val rawPhone = product.merchantWhatsapp.filter { it.isDigit() }
                            val formattedPhone = if (rawPhone.startsWith("0")) {
                                "964" + rawPhone.substring(1)
                            } else if (rawPhone.startsWith("7")) {
                                "964" + rawPhone
                            } else {
                                rawPhone
                            }
                            val msg = "مرحباً، أريد الاستفسار عن منتج: ${product.name}\nالسعر: ${com.example.ui.utils.PriceFormatter.format(product.price)} د.ع"
                            val url = "https://api.whatsapp.com/send?phone=${formattedPhone}&text=${Uri.encode(msg)}"
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1.5f).height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                    ) {
                        Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.padding(6.dp).size(16.dp), tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("تواصل واتساب", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(scrollState)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
                color = Slate100
            ) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxWidth().height(380.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Slate800
                )
                Text(
                    text = "${com.example.ui.utils.PriceFormatter.format(product.price)} د.ع",
                    style = MaterialTheme.typography.displaySmall,
                    color = Emerald600,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "وصف المنتج",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Slate800
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Slate400,
                    lineHeight = 26.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Calculated Live Total Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "السعر الكلي",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Slate800
                    )
                    Text(
                        text = "${com.example.ui.utils.PriceFormatter.format(product.price)} د.ع",
                        style = MaterialTheme.typography.titleLarge,
                        color = Emerald600,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Merchant Info Card - Sleek Style
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable {
                        showStoreDetails = true
                    },
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Emerald100)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = CircleShape,
                            color = Slate50
                        ) {
                            AsyncImage(
                                model = product.merchantLogo,
                                contentDescription = product.merchantName,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = product.merchantName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Slate800
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Emerald600, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "تاجر موثوق",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Emerald600
                                )
                            }
                        }
                        Button(
                            onClick = {
                                if (currentUser != null) {
                                    marketViewModel.toggleFollowStore(
                                        buyerId = currentUser.uid,
                                        merchantId = product.merchantId,
                                        isCurrentlyFollowing = isFollowing
                                    )
                                    val followMsg = if (isFollowing) "تم إلغاء متابعة المتجر" else "تمت متابعة المتجر بنجاح"
                                    android.widget.Toast.makeText(context, followMsg, android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFollowing) Emerald50 else Slate50,
                                contentColor = if (isFollowing) Emerald700 else Slate800
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            Text(
                                text = if (isFollowing) "متابع ✓" else "متابعة",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    if (showStoreDetails && storeDetailsUser != null) {
        MerchantDetailsDialog(
            merchant = storeDetailsUser!!,
            marketViewModel = marketViewModel,
            cartViewModel = cartViewModel,
            onProductSelect = { selectedProduct ->
                product = selectedProduct
            },
            onDismissRequest = {
                showStoreDetails = false
            }
        )
    }
}

@Composable
fun MerchantDetailsDialog(
    merchant: UserApp,
    marketViewModel: MarketViewModel,
    cartViewModel: CartViewModel,
    onProductSelect: (Product) -> Unit,
    onDismissRequest: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(onClick = onDismissRequest) {
                Text("إغلاق", color = Emerald600, fontWeight = FontWeight.Bold)
            }
        },
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(80.dp),
                    shape = CircleShape,
                    color = Slate100,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Emerald100)
                ) {
                    AsyncImage(
                        model = merchant.storeDetails?.logoUrl?.ifEmpty { "https://picsum.photos/250" } ?: "https://picsum.photos/250",
                        contentDescription = "Logo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = merchant.storeDetails?.storeName ?: merchant.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Slate800,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "صاحب المتجر: ${merchant.storeDetails?.ownerName ?: "غير محدد"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate500,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            val productsList by marketViewModel.products.collectAsState()
            val merchantProducts = productsList.filter { it.merchantId == merchant.uid }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Bio / Description
                if (merchant.storeDetails?.bio?.isNotEmpty() == true) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("عن المتجر", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Slate400)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(merchant.storeDetails.bio, style = MaterialTheme.typography.bodyMedium, color = Slate800)
                    }
                }

                // Stats: Followers & Products
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${merchant.storeDetails?.followerCount ?: 0}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = Emerald600
                        )
                        Text("المتابعون", style = MaterialTheme.typography.labelSmall, color = Slate400)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${merchant.storeDetails?.productCount ?: 0}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = Slate800
                        )
                        Text("المنتجات", style = MaterialTheme.typography.labelSmall, color = Slate400)
                    }
                }

                // Address
                if (merchant.storeDetails?.address?.isNotEmpty() == true) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Emerald600, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(merchant.storeDetails.address, style = MaterialTheme.typography.bodyMedium, color = Slate800)
                    }
                }

                // Phone/Call
                if (merchant.storeDetails?.phone?.isNotEmpty() == true) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${merchant.storeDetails.phone}"))
                                context.startActivity(intent)
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = null, tint = Emerald600, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(merchant.storeDetails.phone, style = MaterialTheme.typography.bodyMedium, color = Slate800)
                        Spacer(modifier = Modifier.weight(1f))
                        Text("اتصال 📞", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Emerald600)
                    }
                }

                // WhatsApp
                if (merchant.storeDetails?.whatsapp?.isNotEmpty() == true) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val rawPhone = merchant.storeDetails.whatsapp.filter { it.isDigit() }
                                val formattedPhone = if (rawPhone.startsWith("0")) {
                                    "964" + rawPhone.substring(1)
                                } else if (rawPhone.startsWith("7")) {
                                    "964" + rawPhone
                                } else {
                                    rawPhone
                                }
                                val msg = "مرحباً، أود التواصل معك بخصوص متجرك."
                                val url = "https://api.whatsapp.com/send?phone=${formattedPhone}&text=${Uri.encode(msg)}"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null, tint = Color(0xFF25D366), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(merchant.storeDetails.whatsapp, style = MaterialTheme.typography.bodyMedium, color = Slate800)
                        Spacer(modifier = Modifier.weight(1f))
                        Text("مراسلة 💬", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF25D366))
                    }
                }

                HorizontalDivider(color = Slate100, modifier = Modifier.padding(vertical = 4.dp))

                Text(
                    text = "منتجات المتجر (${merchantProducts.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Slate800
                )

                if (merchantProducts.isEmpty()) {
                    Text(
                        text = "لا توجد منتجات منشورة حالياً.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate400,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    merchantProducts.forEach { prod ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onProductSelect(prod)
                                    onDismissRequest()
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = Slate50,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Emerald100.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = prod.imageUrl,
                                    contentDescription = prod.name,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = prod.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Slate800,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${com.example.ui.utils.PriceFormatter.format(prod.price)} د.ع",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Emerald600
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        cartViewModel.addToCart(prod, 1)
                                        android.widget.Toast.makeText(context, "تمت إضافة \"${prod.name}\" إلى السلة! 🛒", android.widget.Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Emerald50,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.ShoppingCart,
                                                contentDescription = "Add to Cart",
                                                tint = Emerald700,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}
