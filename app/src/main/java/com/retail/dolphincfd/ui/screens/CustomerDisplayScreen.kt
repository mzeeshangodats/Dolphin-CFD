package com.retail.dolphincfd.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun CustomerDisplayScreen(
    viewModel: CustomerDisplayViewModel,
    serverIp: String // Get from SharedPreferences or settings
) {
    val connectionState by viewModel.connectionState.collectAsState()
    val cartData by viewModel.cartData.collectAsState()

    LaunchedEffect(serverIp) {
        viewModel.connect(serverIp)
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.disconnect()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.LightGray)
    ) {
        when (connectionState) {
            is CustomerDisplayClient.ConnectionState.Disconnected -> {
                ConnectionErrorView(
                    message = "Disconnected from POS",
                    onRetry = { viewModel.connect(serverIp) }
                )
            }
            is CustomerDisplayClient.ConnectionState.Connecting -> {
                ConnectionErrorView(
                    message = "Connecting to POS...",
                    onRetry = null
                )
            }
            is CustomerDisplayClient.ConnectionState.Connected -> {
                if (cartData == null || cartData!!.cartItems.isEmpty()) {
                    EmptyCartView()
                } else {
                    CartDisplayView(cartData = cartData!!)
                }
            }
        }
    }
}

@Composable
fun CartDisplayView(cartData: CartDisplayData) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Your Order",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Cart Items
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cartData.cartItems) { item ->
                    CartItemRow(item = item)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Summary
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryRow(label = "Subtotal", amount = cartData.subtotal)
                SummaryRow(label = "Tax", amount = cartData.tax)
                HorizontalDivider()
                SummaryRow(label = "Total", amount = cartData.total, isTotal = true)
            }
        }
    }
}

@Composable
fun CartItemRow(item: CartItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name ?: "Unknown Product",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "Qty: ${item.quantity} × ${formatCurrency(item.selectedPrice)}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
        Text(
            text = formatCurrency(item.selectedPrice * item.quantity),
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
fun SummaryRow(label: String, amount: Double, isTotal: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (isTotal) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge
        )
        Text(
            text = formatCurrency(amount),
            style = if (isTotal) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge
        )
    }
}

private fun formatCurrency(amount: Double): String {
    return String.format("$%.2f", amount)
}

@Composable
fun ConnectionErrorView(
    message: String,
    onRetry: (() -> Unit)?
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.error
            )
            if (onRetry != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onRetry) {
                    Text("Retry")
                }
            }
        }
    }
}

@Composable
fun EmptyCartView() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Cart is empty",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}