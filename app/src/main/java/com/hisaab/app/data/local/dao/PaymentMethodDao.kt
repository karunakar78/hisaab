package com.hisaab.app.data.local.dao

import androidx.room3.*
import com.hisaab.app.data.local.entity.PaymentMethodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentMethodDao {
    @Query("SELECT * FROM payment_methods WHERE isArchived = 0 ORDER BY id")
    fun observeActive(): Flow<List<PaymentMethodEntity>>

    @Query("SELECT * FROM payment_methods WHERE isArchived = 0 OR id = :keepId ORDER BY id")
    fun observeSelectable(keepId: Long?): Flow<List<PaymentMethodEntity>>

    @Query("SELECT * FROM payment_methods WHERE id = :id")
    suspend fun findById(id: Long): PaymentMethodEntity?

    @Query("SELECT * FROM payment_methods WHERE name = :name")
    suspend fun findByName(name: String): PaymentMethodEntity?

    @Query("SELECT COUNT(*) FROM transactions WHERE paymentMethodId = :id")
    suspend fun usage(id: Long): Int

    @Insert
    suspend fun insert(method: PaymentMethodEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissing(methods: List<PaymentMethodEntity>)

    @Update
    suspend fun update(method: PaymentMethodEntity)

    @Delete
    suspend fun delete(method: PaymentMethodEntity)
}
