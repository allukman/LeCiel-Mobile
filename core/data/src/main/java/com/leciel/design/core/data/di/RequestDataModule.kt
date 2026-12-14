package com.leciel.design.core.data.di

import com.leciel.design.core.data.repository.RequestRepository
import com.leciel.design.core.data.repository.RoomRequestRepository
import com.leciel.design.core.data.source.local.CustomerRequestDao
import com.leciel.design.core.data.source.local.LeCielDatabase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object RequestDaoModule {
    @Provides
    fun provideCustomerRequestDao(database: LeCielDatabase): CustomerRequestDao =
        database.customerRequestDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RequestDataModule {
    @Binds
    abstract fun bindRequestRepository(repository: RoomRequestRepository): RequestRepository
}
