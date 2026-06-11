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
import androidx.compose.ui.unit.sp
import com.example.data.models.Order
import com.example.data.models.OrderStatus
import com.example.data.models.UserApp
import com.example.ui.theme.*
import com.example.ui.viewmodels.MerchantViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MerchantOrdersScreen(
    merchant: UserApp,
    viewModel: MerchantViewModel,
    onBack: () -> Unit
) {
    val orders by viewModel.merchantOrders.collectAsState()

    LaunchedEffect(merchant.uid) {
        viewModel.loadMerchantOrders(merchant.uid)
    }

    Scaffold(
        containerColor = BackgroundSleek,
        topBar = {
            TopAppBar(
                title = { Text("طلبات الحجز", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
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
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.padding(24.dp).size(48.dp), tint = Slate400)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("لا توجد طلبات حجز حالياً", style = MaterialTheme.typography.titleMedium, color = Slate800, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(orders) { order ->
                    OrderItemCard(
                        order = order,
                        onStatusUpdate = { newStatus ->
                            viewModel.updateOrderStatus(order.id, newStatus)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun OrderItemCard(
    order: Order,
    onStatusUpdate: (OrderStatus) -> Unit
) {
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
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Slate800
                    )
                    Text(
                        text = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()).format(Date(order.createdAt)),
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
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = statusColor,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Divider(modifier = Modifier.padding(vertical = 12.dp), color = Slate50)
            
            Text(
                text = "المشتري: ${order.buyerName}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Slate800
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            order.items.forEach { item ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "${item.product.name} x${item.quantity}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                    Text(text = "${com.example.ui.utils.PriceFormatter.format(item.product.price * item.quantity)} د.ع", style = MaterialTheme.typography.bodySmall, color = Slate600)
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "الإجمالي", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Slate800)
                Text(text = "${com.example.ui.utils.PriceFormatter.format(order.totalPrice)} د.ع", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Emerald600)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (order.status == OrderStatus.PENDING) {
                    OutlinedButton(
                        onClick = { onStatusUpdate(OrderStatus.SEEN) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Emerald600)
                    ) {
                        Text("تمييز كمشاهد")
                    }
                }
                
                if (order.status != OrderStatus.COMPLETED && order.status != OrderStatus.CANCELLED) {
                    Button(
                        onClick = { 
                            val nextStatus = when(order.status) {
                                OrderStatus.PENDING -> OrderStatus.PROCESSING
                                OrderStatus.SEEN -> OrderStatus.PROCESSING
                                OrderStatus.PROCESSING -> OrderStatus.COMPLETED
                                else -> OrderStatus.COMPLETED
                            }
                            onStatusUpdate(nextStatus)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                    ) {
                        Text(if (order.status == OrderStatus.PROCESSING) "إكمال الطلب" else "تحديث الحالة")
                    }
                }
            }
        }
    }
}
