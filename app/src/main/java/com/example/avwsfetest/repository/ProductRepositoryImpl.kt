package com.example.avwsfetest.repository

import com.example.avwsfetest.model.ProductDto
import com.example.avwsfetest.network.ApiService
import com.example.avwsfetest.util.ApiState
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
) : ProductRepository {

    override suspend fun getProducts(): ApiState<List<ProductDto>> = try {
        ApiState.Success(apiService.getProducts())
    } catch (e: Exception) {
        ApiState.Error(e.message ?: "Failed to load products")
    }

    override suspend fun getProduct(id: Int): ApiState<ProductDto> = try {
        ApiState.Success(apiService.getProduct(id))
    } catch (e: Exception) {
        ApiState.Error(e.message ?: "Failed to load product")
    }
}