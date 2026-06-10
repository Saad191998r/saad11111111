package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.models.AccountType
import com.example.ui.viewmodels.AuthViewModel

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import com.example.ui.theme.*

@Composable
fun AccountTypeSelectionScreen(
    viewModel: AuthViewModel,
    onSelectionComplete: (AccountType) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundSleek)
            .padding(24.dp)
            .navigationBarsPadding()
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(id = R.string.select_account_type),
            style = MaterialTheme.typography.headlineMedium,
            color = Slate800,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "اختر نوع الحساب للبدء باستخدام التطبيق",
            style = MaterialTheme.typography.bodyMedium,
            color = Slate400,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(48.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AccountTypeCard(
                title = stringResource(id = R.string.merchant),
                icon = Icons.Default.Store,
                modifier = Modifier.weight(1f),
                onClick = { 
                    viewModel.setAccountType(AccountType.MERCHANT)
                    onSelectionComplete(AccountType.MERCHANT)
                }
            )

            AccountTypeCard(
                title = stringResource(id = R.string.buyer),
                icon = Icons.Default.ShoppingCart,
                modifier = Modifier.weight(1f),
                onClick = { 
                    viewModel.setAccountType(AccountType.BUYER)
                    onSelectionComplete(AccountType.BUYER)
                }
            )
        }
    }
}

@Composable
fun AccountTypeCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(220.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(32.dp),
        color = Color.White,
        shadowElevation = 8.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Emerald100)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(80.dp),
                shape = RoundedCornerShape(20.dp),
                color = Emerald50
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.padding(20.dp).size(40.dp),
                    tint = Emerald600
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Slate800
            )
            Text(
                text = if (icon == Icons.Default.Store) "بيع منتجاتك" else "تسوق الآن",
                style = MaterialTheme.typography.labelMedium,
                color = Emerald600
            )
        }
    }
}
