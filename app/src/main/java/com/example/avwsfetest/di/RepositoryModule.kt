package com.example.avwsfetest.di

import com.example.avwsfetest.repository.AuthRepository
import com.example.avwsfetest.repository.AuthRepositoryImpl
import com.example.avwsfetest.repository.CartRepository
import com.example.avwsfetest.repository.CartRepositoryImpl
import com.example.avwsfetest.repository.ProductRepository
import com.example.avwsfetest.repository.ProductRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindCartRepository(impl: CartRepositoryImpl): CartRepository
}