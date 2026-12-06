package com.example.avwsfetest.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.avwsfetest.presentation.viewmodel.CartUiEffect
import com.example.avwsfetest.presentation.viewmodel.CartViewModel
import com.example.avwsfetest.ui.theme.CommerceTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    onBack: () -> Unit,
    onOrderPlaced: (Long) -> Unit,
    viewModel: CartViewModel = hiltViewModel(),
) {
    val items by viewModel.cartItems.collectAsState()
    val checkoutError by viewModel.checkoutError.collectAsState()
    val total = items.sumOf { it.price * it.quantity }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            if (effect is CartUiEffect.NavigateToOrderSummary) {
                onOrderPlaced(effect.orderId)
            }
        }
    }

    ErrorAlert(
        message = checkoutError,
        onDismiss = viewModel::clearCheckoutError,
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cart") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = CommerceTheme.topAppBarColors,
            )
        },
    ) { padding ->
        if (items.isEmpty()) {
            Column(
                Modifier.fillMaxSize().padding(padding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Your cart is empty")
            }
        } else {
            Column(Modifier.fillMaxSize().padding(padding)) {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(items, key = { it.productId }) { item ->
                        CommerceProductRow(
                            title = item.title,
                            price = item.price,
                            subtitle = "Line total: ${formatPrice(item.price * item.quantity)}",
                            imageUrl = item.imageUrl,
                            quantity = item.quantity,
                            onDecrease = { viewModel.updateQuantity(item.productId, item.quantity - 1) },
                            onIncrease = { viewModel.updateQuantity(item.productId, item.quantity + 1) },
                            showAddButton = false,
                            onRemove = { viewModel.remove(item.productId) },
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "Total: ${formatPrice(total)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Button(
                        onClick = viewModel::checkout,
                        modifier = Modifier.fillMaxWidth(),
                        colors = CommerceTheme.accentButtonColors,
                    ) {
                        Text("Checkout")
                    }
                }
            }
        }
    }
}