package com.example.avwsfetest.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

data class OrderWithLines(
    val order: OrderEntity,
    val lines: List<OrderLineEntity>,
)

@Dao
interface OrderDao {

    @Insert
    suspend fun insertOrder(order: OrderEntity): Long

    @Insert
    suspend fun insertLines(lines: List<OrderLineEntity>)

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrder(orderId: Long): OrderEntity?

    @Query("SELECT * FROM order_lines WHERE orderId = :orderId")
    suspend fun getLines(orderId: Long): List<OrderLineEntity>

    @Transaction
    suspend fun createOrderFromCart(
        cart: List<CartItemEntity>,
        createdAtMillis: Long,
    ): Long {
        val total = cart.sumOf { it.price * it.quantity }
        val orderId = insertOrder(
            OrderEntity(createdAtMillis = createdAtMillis, total = total),
        )
        insertLines(
            cart.map { item ->
                OrderLineEntity(
                    orderId = orderId,
                    productId = item.productId,
                    title = item.title,
                    price = item.price,
                    imageUrl = item.imageUrl,
                    quantity = item.quantity,
                )
            },
        )
        return orderId
    }

    @Query("DELETE FROM order_lines")
    suspend fun deleteAllLines()

    @Query("DELETE FROM orders")
    suspend fun deleteAllOrders()

    @Transaction
    suspend fun clearAll() {
        deleteAllLines()
        deleteAllOrders()
    }
}