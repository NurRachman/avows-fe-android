package com.example.avwsfetest.repository

import com.example.avwsfetest.model.ProductDto
import com.example.avwsfetest.util.ApiState

interface ProductRepository {
    suspend fun getProducts(): ApiState<List<ProductDto>>
    suspend fun getProduct(id: Int): ApiState<ProductDto>
}