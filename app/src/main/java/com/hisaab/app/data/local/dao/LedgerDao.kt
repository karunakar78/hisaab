package com.hisaab.app.data.local.dao

import androidx.room3.*
import com.hisaab.app.data.local.entity.LedgerEntryEntity
import com.hisaab.app.data.local.entity.LedgerPaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LedgerDao {
    @Query("SELECT * FROM ledger_entries WHERE personId = :personId ORDER BY date DESC, createdAt DESC")
    fun observeEntries(personId: Long): Flow<List<LedgerEntryEntity>>

    @Query("SELECT * FROM ledger_payments WHERE personId = :personId ORDER BY date DESC, createdAt DESC")
    fun observePayments(personId: Long): Flow<List<LedgerPaymentEntity>>

    @Query("SELECT * FROM ledger_entries WHERE personId = :personId")
    suspend fun entries(personId: Long): List<LedgerEntryEntity>

    @Query("SELECT * FROM ledger_payments WHERE personId = :personId")
    suspend fun payments(personId: Long): List<LedgerPaymentEntity>

    @Insert
    suspend fun insert(entry: LedgerEntryEntity)

    @Update
    suspend fun update(entry: LedgerEntryEntity)

    @Delete
    suspend fun delete(entry: LedgerEntryEntity)

    @Insert
    suspend fun insert(payment: LedgerPaymentEntity)

    @Update
    suspend fun update(payment: LedgerPaymentEntity)

    @Delete
    suspend fun delete(payment: LedgerPaymentEntity)
}
