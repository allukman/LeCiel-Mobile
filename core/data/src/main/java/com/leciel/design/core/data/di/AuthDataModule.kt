package com.leciel.design.core.data.di

import com.leciel.design.core.data.repository.AuthRepository
import com.leciel.design.core.data.repository.LocalAuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthDataModule {
    @Binds
    abstract fun bindAuthRepository(repository: LocalAuthRepository): AuthRepository
}
