package com.example.avwsfetest.presentation.viewmodel

sealed class CartUiEffect {
    data class NavigateToLogin(val productId: Int) : CartUiEffect()
    data object AddedToCart : CartUiEffect()
    data class NavigateToOrderSummary(val orderId: Long) : CartUiEffect()
}