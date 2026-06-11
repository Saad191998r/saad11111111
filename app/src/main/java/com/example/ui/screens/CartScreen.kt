package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.models.CartItem
import com.example.data.models.UserApp
import com.example.data.models.Product
import com.example.ui.viewmodels.CartViewModel

import androidx.compose.foundation.shape.CircleShape
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    cartViewModel: CartViewModel,
    currentUser: UserApp?,
    onBack: () -> Unit
) {
    val cartItems by cartViewModel.cartItems.collectAsState()
    val context = LocalContext.current
    val total = cartItems.sumOf { it.product.price * it.quantity }
    var productToRemove by remember { mutableStateOf<Product?>(null) }
    var showClearCartDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BackgroundSleek,
        topBar = {
            TopAppBar(
                title = { Text("سلة التسوق", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Surface(shape = CircleShape, color = Slate50, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", modifier = Modifier.padding(8.dp), tint = Slate800)
                        }
                    }
                },
                actions = {
                    if (cartItems.isNotEmpty()) {
                        IconButton(onClick = { showClearCartDialog = true }) {
                            Surface(shape = CircleShape, color = Color(0xFFFEE2E2), modifier = Modifier.size(40.dp)) {
                                Icon(Icons.Default.DeleteSweep, contentDescription = "Clear", modifier = Modifier.padding(8.dp), tint = Color(0xFFEF4444))
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shadowElevation = 16.dp
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .navigationBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الإجمالي:",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Slate800
                            )
                            Text(
                                text = "${com.example.ui.utils.PriceFormatter.format(total)} د.ع",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Emerald600,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = {
                                if (currentUser != null) {
                                    val merchant = cartItems.first().product
                                    val itemsList = cartItems.joinToString("\n") { 
                                        "- ${it.product.name} (عدد ${it.quantity}) بسعر ${com.example.ui.utils.PriceFormatter.format(it.product.price)} د.ع" 
                                    }
                                    val buyerInfo = "بيانات المشتري: ${currentUser.displayName}\nالهاتف: ${currentUser.email}"
                                    val msg = "طلب حجز جديد من تطبيق دكان:\n\n$itemsList\n\nالإجمالي: ${com.example.ui.utils.PriceFormatter.format(total)} د.ع\n\n$buyerInfo"
                                    
                                    cartViewModel.checkout(currentUser) {
                                        val rawPhone = merchant.merchantWhatsapp.filter { it.isDigit() }
                                        val formattedPhone = if (rawPhone.startsWith("0")) {
                                            "964" + rawPhone.substring(1)
                                        } else if (rawPhone.startsWith("7")) {
                                            "964" + rawPhone
                                        } else {
                                            rawPhone
                                        }
                                        val url = "https://api.whatsapp.com/send?phone=${formattedPhone}&text=${Uri.encode(msg)}"
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                        context.startActivity(intent)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.padding(6.dp).size(20.dp), tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("إرسال الطلب عبر واتساب", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (cartItems.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Surface(
                        modifier = Modifier.size(120.dp),
                        shape = CircleShape,
                        color = Slate50
                    ) {
                        Icon(
                            Icons.Default.RemoveShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.padding(32.dp).size(56.dp),
                            tint = Slate400
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        "سلتك فارغة حالياً",
                        style = MaterialTheme.typography.titleLarge,
                        color = Slate800,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "ابدأ بالتسوق وأضف منتجاتك المفضلة هنا",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate400
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(cartItems) { item ->
                    CartItemRow(
                        item = item,
                        onUpdateQuantity = { cartViewModel.updateQuantity(item.product.id, it) },
                        onRemove = { productToRemove = item.product }
                    )
                }
            }
        }

        if (productToRemove != null) {
            AlertDialog(
                onDismissRequest = { productToRemove = null },
                title = { Text("تأكيد الحذف", fontWeight = FontWeight.Bold, color = Slate800) },
                text = { Text("هل أنت متأكد من رغبتك في حذف \"${productToRemove?.name}\" من السلة؟", color = Slate500) },
                confirmButton = {
                    Button(
                        onClick = {
                            productToRemove?.let { cartViewModel.removeFromCart(it.id) }
                            productToRemove = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                    ) {
                        Text("حذف", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { productToRemove = null }) {
                        Text("إلغاء", color = Slate500, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (showClearCartDialog) {
            AlertDialog(
                onDismissRequest = { showClearCartDialog = false },
                title = { Text("تأكيد حذف الكل", fontWeight = FontWeight.Bold, color = Slate800) },
                text = { Text("هل أنت متأكد من رغبتك في حذف جميع المنتجات من السلة؟", color = Slate500) },
                confirmButton = {
                    Button(
                        onClick = {
                            cartViewModel.clearCart()
                            showClearCartDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                    ) {
                        Text("حذف الكل", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearCartDialog = false }) {
                        Text("إلغاء", color = Slate500, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
fun CartItemRow(
    item: CartItem,
    onUpdateQuantity: (Int) -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Emerald100)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.product.imageUrl,
                contentDescription = item.product.name,
                modifier = Modifier.size(90.dp).clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Slate800
                )
                Text(
                    text = "${com.example.ui.utils.PriceFormatter.format(item.product.price)} د.ع",
                    style = MaterialTheme.typography.titleMedium,
                    color = Emerald600,
                    fontWeight = FontWeight.Bold
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    Surface(
                        color = Slate50,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onUpdateQuantity(-1) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Less", tint = Slate800, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = item.quantity.toString(),
                                modifier = Modifier.padding(horizontal = 8.dp),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Slate800
                            )
                            IconButton(
                                onClick = { onUpdateQuantity(1) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "More", tint = Slate800, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
            IconButton(onClick = onRemove) {
                Surface(shape = CircleShape, color = Color(0xFFFEF2F2), modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color(0xFFEF4444), modifier = Modifier.padding(8.dp).size(16.dp))
                }
            }
        }
    }
}
