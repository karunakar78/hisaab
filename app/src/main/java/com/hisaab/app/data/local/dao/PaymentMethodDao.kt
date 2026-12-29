package com.hisaab.app.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.hisaab.app.data.local.entity.PaymentMethodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentMethodDao {
    @Query("SELECT * FROM payment_methods WHERE isArchived = 0 ORDER BY id")
    fun observeActive(): Flow<List<PaymentMethodEntity>>

    @Insert
    suspend fun insert(method: PaymentMethodEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissing(methods: List<PaymentMethodEntity>)

    @Update
    suspend fun update(method: PaymentMethodEntity)
}
