package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.models.Product
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    allProducts: List<Product>,
    favorites: Set<String>,
    followedStores: List<String>,
    onProductClick: (Product) -> Unit,
    onBack: () -> Unit
) {
    val favoriteAndFollowedProducts = remember(allProducts, favorites, followedStores) {
        allProducts.filter { favorites.contains(it.id) || followedStores.contains(it.merchantId) }
    }
    Scaffold(
        containerColor = BackgroundSleek,
        topBar = {
            TopAppBar(
                title = { Text("المفضلة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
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
        if (favoriteAndFollowedProducts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Surface(modifier = Modifier.size(100.dp), shape = CircleShape, color = Slate50) {
                        Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.padding(24.dp).size(48.dp), tint = Slate300)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("لا توجد منتجات في المفضلة", style = MaterialTheme.typography.titleMedium, color = Slate800, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(innerPadding).fillMaxSize()
            ) {
                items(favoriteAndFollowedProducts) { product ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onProductClick(product) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            // Using a simple image placeholder since I don't want to overcomplicate
                            AsyncImage(
                                model = product.imageUrl,
                                contentDescription = product.name,
                                modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(product.name, fontWeight = FontWeight.Bold, color = Slate800)
                            Text("${com.example.ui.utils.PriceFormatter.format(product.price)} د.ع", color = Emerald600, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
