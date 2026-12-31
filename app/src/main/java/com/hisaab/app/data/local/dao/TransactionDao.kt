package com.hisaab.app.data.local.dao

import androidx.paging.PagingSource
import androidx.room3.Dao
import androidx.room3.DaoReturnTypeConverters
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.hisaab.app.data.local.entity.TransactionEntity
import com.hisaab.app.data.local.entity.TransactionType
import kotlinx.coroutines.flow.Flow

data class TransactionRow(
    val id: Long,
    val type: TransactionType,
    val amountPaise: Long,
    val date: Long,
    val note: String,
    val category: String,
    val paymentMethod: String?,
)

data class Totals(val income: Long, val expense: Long)

@Dao
@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)
interface TransactionDao {
    @Insert
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun find(id: Long): TransactionEntity?

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun delete(id: Long)

    @Query(
        """SELECT t.id, t.type, t.amountPaise, t.date, t.note,
        c.name AS category, p.name AS paymentMethod
        FROM transactions t
        JOIN categories c ON c.id = t.categoryId
        LEFT JOIN payment_methods p ON p.id = t.paymentMethodId
        ORDER BY t.date DESC, t.createdAt DESC LIMIT :limit""",
    )
    fun observeRecent(limit: Int): Flow<List<TransactionRow>>

    @Query(
        """SELECT t.id, t.type, t.amountPaise, t.date, t.note,
        c.name AS category, p.name AS paymentMethod
        FROM transactions t
        JOIN categories c ON c.id = t.categoryId
        LEFT JOIN payment_methods p ON p.id = t.paymentMethodId
        WHERE (:query = '' OR instr(lower(t.note), lower(:query)) > 0)
        AND (:type IS NULL OR t.type = :type)
        AND (:categoryId IS NULL OR t.categoryId = :categoryId)
        AND (:methodId IS NULL OR t.paymentMethodId = :methodId)
        AND t.date BETWEEN :from AND :to
        AND t.amountPaise BETWEEN :min AND :max
        ORDER BY t.date DESC, t.createdAt DESC""",
    )
    fun history(
        query: String,
        type: TransactionType?,
        categoryId: Long?,
        methodId: Long?,
        from: Long,
        to: Long,
        min: Long,
        max: Long,
    ): PagingSource<Int, TransactionRow>

    @Query(
        """SELECT
        COALESCE(SUM(CASE WHEN type = 'INCOME' THEN amountPaise END), 0) AS income,
        COALESCE(SUM(CASE WHEN type = 'EXPENSE' THEN amountPaise END), 0) AS expense
        FROM transactions WHERE date BETWEEN :from AND :to""",
    )
    fun observeTotals(from: Long, to: Long): Flow<Totals>
}
