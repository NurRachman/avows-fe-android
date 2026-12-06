package com.example.avwsfetest.repository

import com.example.avwsfetest.data.local.CartItemEntity
import com.example.avwsfetest.model.ProductDto
import kotlinx.coroutines.flow.Flow

sealed class AddToCartResult {
    data object Added : AddToCartResult()
    data object AuthRequired : AddToCartResult()
}

interface CartRepository {
    fun observeCart(): Flow<List<CartItemEntity>>
    fun observeItemCount(): Flow<Int>
    suspend fun addProduct(product: ProductDto, quantity: Int = 1): AddToCartResult
    suspend fun updateQuantity(productId: Int, quantity: Int)
    suspend fun remove(productId: Int)
    suspend fun getCartItems(): List<CartItemEntity>
    suspend fun clear()
}