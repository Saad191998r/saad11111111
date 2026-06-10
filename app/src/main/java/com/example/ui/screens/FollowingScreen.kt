package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.models.Product
import com.example.ui.viewmodels.MarketViewModel

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FollowingScreen(
    followedStores: List<String>,
    onProductClick: (Product) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = BackgroundSleek,
        topBar = {
            TopAppBar(
                title = { Text("المتابعة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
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
        if (followedStores.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Surface(modifier = Modifier.size(100.dp), shape = CircleShape, color = Slate50) {
                        Icon(Icons.Default.Store, contentDescription = null, modifier = Modifier.padding(24.dp).size(48.dp), tint = Slate400)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("أنت لا تتابع أي متاجر حالياً", style = MaterialTheme.typography.titleMedium, color = Slate800, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                Text(
                    "آخر المنتجات من المتاجر التي تتابعها", 
                    modifier = Modifier.padding(24.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Slate800
                )
            }
        }
    }
}
