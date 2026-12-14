package com.leciel.design.core.data.di

import com.leciel.design.core.data.repository.CatalogRepository
import com.leciel.design.core.data.repository.DemoCatalogRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class CatalogDataModule {
    @Binds
    abstract fun bindCatalogRepository(repository: DemoCatalogRepository): CatalogRepository
}
