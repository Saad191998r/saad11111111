package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.models.Product
import com.example.data.models.UserApp
import com.example.ui.viewmodels.MerchantViewModel

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import com.example.ui.theme.*

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductScreen(
    merchantViewModel: MerchantViewModel,
    currentUser: UserApp,
    product: Product? = null,
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var name by remember(product) { mutableStateOf(product?.name ?: "") }
    var price by remember(product) { mutableStateOf(product?.price?.toString() ?: "") }
    var description by remember(product) { mutableStateOf(product?.description ?: "") }
    var category by remember(product) { mutableStateOf(product?.category ?: "إلكترونيات") }
    var imageUrl by remember(product) { mutableStateOf(product?.imageUrl ?: "") }
    
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { imageUrl = it.toString() }
    }

    val scrollState = rememberScrollState()
    val categories = listOf("إلكترونيات", "ملابس", "منزلية", "أخرى")

    Scaffold(
        containerColor = BackgroundSleek,
        topBar = {
            TopAppBar(
                title = { Text(if (product == null) stringResource(id = R.string.add_product) else "تعديل المنتج", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            val textFieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Emerald600,
                unfocusedBorderColor = Emerald100,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                cursorColor = Emerald600,
                focusedLabelColor = Emerald600,
                unfocusedLabelColor = Slate400
            )
            val textFieldShape = RoundedCornerShape(16.dp)

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(id = R.string.product_name)) },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = Slate400) },
                colors = textFieldColors,
                shape = textFieldShape
            )

            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text(stringResource(id = R.string.price)) },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Money, contentDescription = null, tint = Slate400) },
                colors = textFieldColors,
                shape = textFieldShape
            )

            Text("صورة المنتج", style = MaterialTheme.typography.labelLarge, color = Slate800, fontWeight = FontWeight.Bold)
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Slate50)
                    .clickable { launcher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Surface(
                        modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.5f)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.padding(8.dp), tint = Color.White)
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(64.dp), tint = Slate300)
                        Text("اختر صورة للمنتج", color = Slate400, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(id = R.string.category)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Category, contentDescription = null, tint = Slate400) },
                    colors = textFieldColors,
                    shape = textFieldShape
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat, color = Slate800) },
                            onClick = {
                                category = cat
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(stringResource(id = R.string.description)) },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                leadingIcon = { Icon(Icons.Default.Description, contentDescription = null, tint = Slate400) },
                colors = textFieldColors,
                shape = textFieldShape
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (name.isNotEmpty() && price.isNotEmpty()) {
                        val parsedPrice = com.example.ui.utils.PriceFormatter.parse(price)
                        val productToSave = product?.copy(
                            name = name,
                            price = parsedPrice,
                            description = description,
                            imageUrl = imageUrl.ifEmpty { product.imageUrl },
                            category = category
                        ) ?: Product(
                            merchantId = currentUser.uid,
                            merchantName = currentUser.storeDetails?.storeName ?: currentUser.displayName,
                            merchantWhatsapp = currentUser.storeDetails?.whatsapp ?: "",
                            merchantLogo = currentUser.storeDetails?.logoUrl ?: currentUser.photoUrl,
                            name = name,
                            price = parsedPrice,
                            description = description,
                            imageUrl = imageUrl.ifEmpty { "https://picsum.photos/400/300" },
                            category = category
                        )
                        merchantViewModel.addProduct(productToSave)
                        onSuccess()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
            ) {
                Text(if (product == null) stringResource(id = R.string.publish) else "تحديث المنتج", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
