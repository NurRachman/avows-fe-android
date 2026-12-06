package com.example.avwsfetest.repository

import com.example.avwsfetest.data.local.CartDao
import com.example.avwsfetest.data.local.CartItemEntity
import com.example.avwsfetest.model.ProductDto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CartRepositoryImpl @Inject constructor(
    private val cartDao: CartDao,
    private val authRepository: AuthRepository,
) : CartRepository {

    override fun observeCart(): Flow<List<CartItemEntity>> = cartDao.observeCart()

    override fun observeItemCount(): Flow<Int> = cartDao.observeItemCount()

    override suspend fun addProduct(product: ProductDto, quantity: Int): AddToCartResult {
        if (!authRepository.isLoggedIn()) return AddToCartResult.AuthRequired
        val existing = cartDao.getAll().find { it.productId == product.id }
        val newQty = (existing?.quantity ?: 0) + quantity
        cartDao.upsert(
            CartItemEntity(
                productId = product.id,
                title = product.title,
                price = product.price,
                imageUrl = product.image,
                quantity = newQty,
            ),
        )
        return AddToCartResult.Added
    }

    override suspend fun updateQuantity(productId: Int, quantity: Int) {
        if (quantity <= 0) {
            cartDao.delete(productId)
        } else {
            cartDao.updateQuantity(productId, quantity)
        }
    }

    override suspend fun remove(productId: Int) {
        cartDao.delete(productId)
    }

    override suspend fun getCartItems(): List<CartItemEntity> = cartDao.getAll()

    override suspend fun clear() {
        cartDao.clear()
    }
}