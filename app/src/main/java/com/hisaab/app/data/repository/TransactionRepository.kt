package com.hisaab.app.data.repository

import com.hisaab.app.data.local.HisaabDatabase
import com.hisaab.app.data.local.entity.TransactionEntity
import com.hisaab.app.data.local.entity.TransactionType
import java.time.LocalDate
import javax.inject.Inject

class TransactionRepository @Inject constructor(private val db: HisaabDatabase) {
    fun categories(type: TransactionType) = db.categoryDao().observeActive(type)

    fun paymentMethods() = db.paymentMethodDao().observeActive()

    fun selectableCategories(type: TransactionType, keepId: Long?) =
        db.categoryDao().observeSelectable(type, keepId)

    fun selectableMethods(keepId: Long?) = db.paymentMethodDao().observeSelectable(keepId)

    suspend fun find(id: Long) = db.transactionDao().find(id)

    suspend fun delete(id: Long) = db.transactionDao().delete(id)

    /** Inserts when id is null, otherwise updates that transaction. */
    suspend fun save(
        id: Long?,
        type: TransactionType,
        amountPaise: Long,
        categoryId: Long,
        paymentMethodId: Long?,
        date: LocalDate,
        note: String,
    ) {
        require(amountPaise > 0)
        require(!date.isAfter(LocalDate.now()))
        require(note.length <= 200)
        val now = System.currentTimeMillis()
        val old = id?.let { find(it) ?: return }
        val entity = TransactionEntity(
            id = old?.id ?: 0, type = old?.type ?: type, amountPaise = amountPaise,
            categoryId = categoryId, paymentMethodId = paymentMethodId,
            date = date.toEpochDay(), note = note.trim(),
            createdAt = old?.createdAt ?: now, updatedAt = now,
        )
        if (old == null) db.transactionDao().insert(entity) else db.transactionDao().update(entity)
    }
}
