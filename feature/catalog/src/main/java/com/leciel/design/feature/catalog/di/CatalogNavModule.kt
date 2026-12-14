package com.leciel.design.feature.catalog.di

import com.leciel.design.core.navigation.base.BaseNavGraph
import com.leciel.design.feature.catalog.navigation.CatalogNavGraphImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class CatalogNavModule {
    @Binds
    @IntoSet
    abstract fun bindCatalogNavGraph(navGraph: CatalogNavGraphImpl): BaseNavGraph
}
