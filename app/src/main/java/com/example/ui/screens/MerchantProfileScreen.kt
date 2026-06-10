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
import com.example.data.models.StoreDetails
import com.example.data.models.UserApp
import com.example.ui.viewmodels.MerchantViewModel

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage

import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MerchantProfileScreen(
    merchantViewModel: MerchantViewModel,
    currentUser: UserApp,
    onBack: () -> Unit
) {
    val details = currentUser.storeDetails ?: StoreDetails()
    
    var storeName by remember { mutableStateOf(details.storeName) }
    var ownerName by remember { mutableStateOf(details.ownerName) }
    var phone by remember { mutableStateOf(details.phone) }
    var whatsapp by remember { mutableStateOf(details.whatsapp) }
    var address by remember { mutableStateOf(details.address) }
    var bio by remember { mutableStateOf(details.bio) }
    var logoUrl by remember { mutableStateOf(details.logoUrl) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { logoUrl = it.toString() }
    }

    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = BackgroundSleek,
        topBar = {
            TopAppBar(
                title = { Text("إعدادات المتجر", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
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
                value = storeName,
                onValueChange = { storeName = it },
                label = { Text(stringResource(id = R.string.store_name)) },
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors,
                shape = textFieldShape
            )

            OutlinedTextField(
                value = ownerName,
                onValueChange = { ownerName = it },
                label = { Text(stringResource(id = R.string.owner_name)) },
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors,
                shape = textFieldShape
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text(stringResource(id = R.string.phone_number)) },
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors,
                shape = textFieldShape
            )

            OutlinedTextField(
                value = whatsapp,
                onValueChange = { whatsapp = it },
                label = { Text(stringResource(id = R.string.whatsapp_number)) },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("مثل: 9647XXXXXXXXX") },
                colors = textFieldColors,
                shape = textFieldShape
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text(stringResource(id = R.string.address)) },
                modifier = Modifier.fillMaxWidth(),
                colors = textFieldColors,
                shape = textFieldShape
            )

            Text("شعار المتجر", style = MaterialTheme.typography.labelLarge, color = Slate800, fontWeight = FontWeight.Bold)
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Slate50)
                    .clickable { launcher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (logoUrl.isNotEmpty()) {
                    AsyncImage(
                        model = logoUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Surface(
                        modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.5f)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.padding(8.dp), tint = Color.White)
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(48.dp), tint = Slate300)
                        Text("اختر شعار المتجر", color = Slate400)
                    }
                }
            }

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text(stringResource(id = R.string.about_store)) },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                colors = textFieldColors,
                shape = textFieldShape
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val newDetails = details.copy(
                        storeName = storeName,
                        ownerName = ownerName,
                        phone = phone,
                        whatsapp = whatsapp,
                        address = address,
                        bio = bio,
                        logoUrl = logoUrl
                    )
                    merchantViewModel.updateStoreDetails(currentUser.uid, newDetails)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
            ) {
                Text(stringResource(id = R.string.save), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
