package com.example.avwsfetest.presentation.navigation

object Routes {
    const val HOME = "home"
    const val PRODUCT = "product/{productId}"
    const val CART = "cart"
    const val ORDER_SUMMARY = "order_summary/{orderId}"
    const val LOGIN = "login?pendingProductId={pendingProductId}"
    const val REGISTER = "register"

    fun product(productId: Int) = "product/$productId"
    fun orderSummary(orderId: Long) = "order_summary/$orderId"
    fun login(pendingProductId: Int = -1) = "login?pendingProductId=$pendingProductId"
}