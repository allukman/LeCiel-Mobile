package com.leciel.design.core.data.source.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerRequestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CustomerRequestEntity)

    @Query("SELECT * FROM customer_requests WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeByUserId(userId: String): Flow<List<CustomerRequestEntity>>

    @Query("SELECT * FROM customer_requests WHERE id = :id AND userId = :userId LIMIT 1")
    suspend fun getByIdForUser(id: String, userId: String): CustomerRequestEntity?
}
