package com.example.avwsfetest.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val username: String,
    val password: String,
)

@Serializable
data class LoginResponse(
    val token: String,
)

@Serializable
data class RegisterRequest(
    val email: String,
    val username: String,
    val password: String,
    val phone: String,
    val name: NameDto,
)

@Serializable
data class NameDto(
    val firstname: String,
    val lastname: String,
)

@Serializable
data class RegisterResponse(
    val id: Int,
)