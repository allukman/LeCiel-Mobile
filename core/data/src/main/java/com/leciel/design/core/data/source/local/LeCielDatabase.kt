package com.leciel.design.core.data.source.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [WishlistEntity::class, CustomerRequestEntity::class],
    version = 1,
    exportSchema = true
)
abstract class LeCielDatabase : RoomDatabase() {
    abstract fun wishlistDao(): WishlistDao
    abstract fun customerRequestDao(): CustomerRequestDao
}
