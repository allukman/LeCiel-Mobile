package com.leciel.design.core.data.di

import com.leciel.design.core.data.repository.DefaultShowroomRepository
import com.leciel.design.core.data.repository.ShowroomRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ConsultationDataModule {
    @Binds
    abstract fun bindShowroomRepository(repository: DefaultShowroomRepository): ShowroomRepository
}
