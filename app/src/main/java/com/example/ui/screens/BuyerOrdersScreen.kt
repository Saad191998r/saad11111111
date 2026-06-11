package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.models.Order
import com.example.data.models.OrderStatus
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyerOrdersScreen(
    orders: List<Order>,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = BackgroundSleek,
        topBar = {
            TopAppBar(
                title = { Text("طلباتي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Surface(shape = CircleShape, color = Slate50, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", modifier = Modifier.padding(8.dp), tint = Slate800)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (orders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(modifier = Modifier.size(100.dp), shape = CircleShape, color = Slate50) {
                        Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.padding(24.dp).size(48.dp), tint = Slate400)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("لا توجد لديك طلبات سابقة", style = MaterialTheme.typography.titleMedium, color = Slate800, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(orders) { order ->
                    BuyerOrderItemCard(order)
                }
            }
        }
    }
}

@Composable
fun BuyerOrderItemCard(order: Order) {
    val statusColor = when (order.status) {
        OrderStatus.PENDING -> Color(0xFFF59E0B)
        OrderStatus.SEEN -> Emerald600
        OrderStatus.PROCESSING -> Color(0xFF3B82F6)
        OrderStatus.COMPLETED -> Emerald600
        OrderStatus.CANCELLED -> Color(0xFFEF4444)
    }

    val statusText = when (order.status) {
        OrderStatus.PENDING -> "قيد الانتظار"
        OrderStatus.SEEN -> "تمت المشاهدة"
        OrderStatus.PROCESSING -> "جاري التحضير"
        OrderStatus.COMPLETED -> "مكتمل"
        OrderStatus.CANCELLED -> "ملغي"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Emerald100)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "طلب #${order.id.takeLast(4).uppercase()}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Slate800
                    )
                    Text(
                        text = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(Date(order.createdAt)),
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate400
                    )
                }
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = statusColor,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Divider(modifier = Modifier.padding(vertical = 8.dp), color = Slate50)
            
            order.items.forEach { item ->
                Text(text = "• ${item.product.name} (عدد ${item.quantity})", style = MaterialTheme.typography.bodySmall, color = Slate600)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "الإجمالي", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Slate800)
                Text(text = "${com.example.ui.utils.PriceFormatter.format(order.totalPrice)} د.ع", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Emerald600)
            }
        }
    }
}
