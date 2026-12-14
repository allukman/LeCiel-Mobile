package com.leciel.design.core.data.di

import android.content.Context
import androidx.room.Room
import com.leciel.design.core.data.repository.RoomWishlistRepository
import com.leciel.design.core.data.repository.WishlistRepository
import com.leciel.design.core.data.source.local.LeCielDatabase
import com.leciel.design.core.data.source.local.WishlistDao
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WishlistDatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LeCielDatabase =
        Room.databaseBuilder(context, LeCielDatabase::class.java, "leciel_design.db").build()

    @Provides
    fun provideWishlistDao(database: LeCielDatabase): WishlistDao = database.wishlistDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class WishlistDataModule {
    @Binds
    abstract fun bindWishlistRepository(repository: RoomWishlistRepository): WishlistRepository
}
