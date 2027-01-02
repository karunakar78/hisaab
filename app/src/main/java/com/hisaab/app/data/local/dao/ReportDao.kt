package com.hisaab.app.data.local.dao

import androidx.room3.Dao
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

data class CategoryTotal(val name: String, val total: Long)

data class DayTotal(val date: Long, val total: Long)

@Dao
interface ReportDao {
    @Query(
        """SELECT c.name AS name, SUM(t.amountPaise) AS total
        FROM transactions t JOIN categories c ON c.id = t.categoryId
        WHERE t.type = 'EXPENSE' AND t.date BETWEEN :from AND :to
        GROUP BY c.id ORDER BY total DESC""",
    )
    fun expensesByCategory(from: Long, to: Long): Flow<List<CategoryTotal>>

    @Query(
        """SELECT date, SUM(amountPaise) AS total FROM transactions
        WHERE type = 'EXPENSE' AND date BETWEEN :from AND :to GROUP BY date""",
    )
    fun expensesByDay(from: Long, to: Long): Flow<List<DayTotal>>
}
