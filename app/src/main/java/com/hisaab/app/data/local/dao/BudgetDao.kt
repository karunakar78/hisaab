package com.hisaab.app.data.local.dao

import androidx.room3.*
import com.hisaab.app.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets WHERE yearMonth = :month")
    fun observe(month: String): Flow<BudgetEntity?>

    @Upsert
    suspend fun save(budget: BudgetEntity)
}
