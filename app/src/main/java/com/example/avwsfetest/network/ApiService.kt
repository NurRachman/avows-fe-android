package com.example.avwsfetest.network

import com.example.avwsfetest.model.LoginRequest
import com.example.avwsfetest.model.LoginResponse
import com.example.avwsfetest.model.ProductDto
import com.example.avwsfetest.model.RegisterRequest
import com.example.avwsfetest.model.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @GET("products")
    suspend fun getProducts(): List<ProductDto>

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Int): ProductDto

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("users")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse
}