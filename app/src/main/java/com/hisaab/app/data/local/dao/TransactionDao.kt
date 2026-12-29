package com.hisaab.app.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import com.hisaab.app.data.local.entity.TransactionEntity

@Dao
interface TransactionDao {
    @Insert
    suspend fun insert(transaction: TransactionEntity): Long
}
