package com.example.avwsfetest.presentation.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.avwsfetest.presentation.viewmodel.CartUiEffect
import com.example.avwsfetest.presentation.viewmodel.ProductDetailViewModel
import com.example.avwsfetest.ui.theme.CommerceTheme
import com.example.avwsfetest.ui.theme.TextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    onBack: () -> Unit,
    onNavigateToLogin: (Int) -> Unit,
    viewModel: ProductDetailViewModel = hiltViewModel(),
) {
    val productState by viewModel.productState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var qty by remember { mutableIntStateOf(1) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is CartUiEffect.NavigateToLogin -> onNavigateToLogin(effect.productId)
                CartUiEffect.AddedToCart -> snackbarHostState.showSnackbar("Added to cart")
                is CartUiEffect.NavigateToOrderSummary -> Unit
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Product detail") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = CommerceTheme.topAppBarColors,
            )
        },
    ) { padding ->
        ApiStateContent(
            state = productState,
            onRetry = viewModel::loadProduct,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { product ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                AsyncImage(
                    model = product.image,
                    contentDescription = product.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentScale = ContentScale.Fit,
                )
                Spacer(Modifier.height(12.dp))
                Text(product.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    formatPrice(product.price),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(product.category, color = TextMuted, style = MaterialTheme.typography.bodySmall)
                Text(product.description, modifier = Modifier.padding(vertical = 12.dp))
                QuantityStepper(
                    quantity = qty,
                    onDecrease = { if (qty > 1) qty-- },
                    onIncrease = { qty++ },
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.addToCart(qty) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CommerceTheme.accentButtonColors,
                ) {
                    Text("Add to cart")
                }
            }
        }
    }
}