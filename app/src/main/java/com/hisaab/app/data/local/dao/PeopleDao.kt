package com.hisaab.app.data.local.dao

import androidx.room3.*
import com.hisaab.app.data.local.entity.PersonEntity
import kotlinx.coroutines.flow.Flow

data class PersonBalance(
    val id: Long,
    val name: String,
    val contact: String,
    val note: String,
    val isArchived: Boolean,
    val receivable: Long,
    val payable: Long,
)

@Dao
interface PeopleDao {
    @Query(
        """SELECT p.id, p.name, p.contact, p.note, p.isArchived,
        (SELECT COALESCE(SUM(amountPaise), 0) FROM ledger_entries
            WHERE personId = p.id AND direction = 'RECEIVABLE') -
        (SELECT COALESCE(SUM(amountPaise), 0) FROM ledger_payments
            WHERE personId = p.id AND direction = 'RECEIVABLE') AS receivable,
        (SELECT COALESCE(SUM(amountPaise), 0) FROM ledger_entries
            WHERE personId = p.id AND direction = 'PAYABLE') -
        (SELECT COALESCE(SUM(amountPaise), 0) FROM ledger_payments
            WHERE personId = p.id AND direction = 'PAYABLE') AS payable
        FROM people p ORDER BY p.isArchived, p.name COLLATE NOCASE""",
    )
    fun observeBalances(): Flow<List<PersonBalance>>

    @Query("SELECT * FROM people WHERE id = :id")
    suspend fun find(id: Long): PersonEntity?

    @Insert
    suspend fun insert(person: PersonEntity): Long

    @Update
    suspend fun update(person: PersonEntity)

    @Delete
    suspend fun delete(person: PersonEntity)
}
