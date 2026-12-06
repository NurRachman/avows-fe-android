package com.example.avwsfetest.presentation.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.avwsfetest.model.ProductDto
import com.example.avwsfetest.presentation.viewmodel.CartUiEffect
import com.example.avwsfetest.presentation.viewmodel.HomeViewModel
import com.example.avwsfetest.ui.theme.CommerceTheme
import com.example.avwsfetest.ui.theme.MandiriBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onProductClick: (Int) -> Unit,
    onCartClick: () -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onNavigateToLogin: (Int) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val cartCount by viewModel.cartItemCount.collectAsState()
    val session by viewModel.session.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val qtyByProduct = remember { mutableStateMapOf<Int, Int>() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is CartUiEffect.NavigateToLogin -> onNavigateToLogin(effect.productId)
                CartUiEffect.AddedToCart -> snackbarHostState.showSnackbar("Added to cart")
                is CartUiEffect.NavigateToOrderSummary -> Unit
            }
        }
    }

    val profileSheetState = rememberModalBottomSheetState()
    if (uiState.profileSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.setProfileSheetVisible(false) },
            sheetState = profileSheetState,
        ) {
            ProfileSheetContent(
                username = session?.username,
                onLoginClick = {
                    viewModel.setProfileSheetVisible(false)
                    onLoginClick()
                },
                onRegisterClick = {
                    viewModel.setProfileSheetVisible(false)
                    onRegisterClick()
                },
                onLogoutClick = {
                    viewModel.logout()
                    viewModel.setProfileSheetVisible(false)
                },
            )
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Products", fontWeight = FontWeight.SemiBold) },
                colors = CommerceTheme.topAppBarColors,
                actions = {
                    IconButton(onClick = { viewModel.setProfileSheetVisible(true) }) {
                        Icon(Icons.Default.Person, contentDescription = "Profile")
                    }
                },
            )
        },
        bottomBar = {
            if (cartCount > 0) {
                Surface(shadowElevation = 3.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onCartClick)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            BadgedBox(badge = { Badge { Text(cartCount.toString()) } }) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = MandiriBlue)
                            }
                            Text(
                                "$cartCount item${if (cartCount == 1) "" else "s"} — View cart",
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MandiriBlue)
                    }
                }
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::updateSearch,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                placeholder = { Text("Search by product name…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
            )
            ApiStateContent(
                state = uiState.productsState,
                onRetry = viewModel::loadProducts,
                modifier = Modifier.weight(1f),
            ) { products ->
                ProductList(
                    products = products,
                    qtyByProduct = qtyByProduct,
                    onProductClick = onProductClick,
                    onAddToCart = { product, qty -> viewModel.addToCart(product, qty) },
                )
            }
        }
    }
}

@Composable
private fun ProductList(
    products: List<ProductDto>,
    qtyByProduct: MutableMap<Int, Int>,
    onProductClick: (Int) -> Unit,
    onAddToCart: (ProductDto, Int) -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(products, key = { it.id }) { product ->
            val qty = qtyByProduct[product.id] ?: 1
            CommerceProductRow(
                title = product.title,
                price = product.price,
                imageUrl = product.image,
                quantity = qty,
                onDecrease = {
                    if (qty > 1) qtyByProduct[product.id] = qty - 1
                },
                onIncrease = { qtyByProduct[product.id] = qty + 1 },
                onAddToCart = { onAddToCart(product, qty) },
                onTitleClick = { onProductClick(product.id) },
            )
        }
    }
}

@Composable
private fun ProfileSheetContent(
    username: String?,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onLogoutClick: () -> Unit,
) {
    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Profile", style = MaterialTheme.typography.titleLarge)
        if (username != null) {
            Text("Signed in as $username")
            androidx.compose.material3.Button(
                onClick = onLogoutClick,
                colors = CommerceTheme.accentButtonColors,
            ) { Text("Log out") }
        } else {
            Text("Guest session")
            androidx.compose.material3.Button(
                onClick = onLoginClick,
                colors = CommerceTheme.accentButtonColors,
            ) { Text("Sign in") }
            androidx.compose.material3.OutlinedButton(onClick = onRegisterClick) { Text("Register") }
        }
    }
}