package com.hisaab.app.data.local.dao

import androidx.room3.*
import com.hisaab.app.data.local.entity.CategoryEntity
import com.hisaab.app.data.local.entity.TransactionType
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories WHERE type = :type AND isArchived = 0 ORDER BY id")
    fun observeActive(type: TransactionType): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE type = :type AND (isArchived = 0 OR id = :keepId) ORDER BY id")
    fun observeSelectable(type: TransactionType, keepId: Long?): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun findById(id: Long): CategoryEntity?

    @Query("SELECT * FROM categories WHERE type = :type AND name = :name")
    suspend fun findByName(type: TransactionType, name: String): CategoryEntity?

    @Query("SELECT COUNT(*) FROM transactions WHERE categoryId = :id")
    suspend fun usage(id: Long): Int

    @Insert
    suspend fun insert(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissing(categories: List<CategoryEntity>)

    @Update
    suspend fun update(category: CategoryEntity)

    @Delete
    suspend fun delete(category: CategoryEntity)
}
