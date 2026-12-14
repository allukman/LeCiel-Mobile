package com.leciel.design.core.data.di

import com.leciel.design.core.data.repository.DemoHomeRepository
import com.leciel.design.core.data.repository.HomeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class HomeDataModule {
    @Binds
    abstract fun bindHomeRepository(repository: DemoHomeRepository): HomeRepository
}
