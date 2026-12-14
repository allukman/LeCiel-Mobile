package com.leciel.design.feature.consultation.di

import com.leciel.design.core.navigation.base.BaseNavGraph
import com.leciel.design.feature.consultation.navigation.ConsultationNavGraphImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
abstract class ConsultationNavModule {
    @Binds
    @IntoSet
    abstract fun bindConsultationNavGraph(navGraph: ConsultationNavGraphImpl): BaseNavGraph
}
