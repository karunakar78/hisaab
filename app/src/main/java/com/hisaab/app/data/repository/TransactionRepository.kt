package com.hisaab.app.data.repository

import com.hisaab.app.data.local.HisaabDatabase
import com.hisaab.app.data.local.entity.TransactionEntity
import com.hisaab.app.data.local.entity.TransactionType
import java.time.LocalDate
import javax.inject.Inject

class TransactionRepository @Inject constructor(private val db: HisaabDatabase) {
    fun categories(type: TransactionType) = db.categoryDao().observeActive(type)

    fun paymentMethods() = db.paymentMethodDao().observeActive()

    suspend fun add(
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
        db.transactionDao().insert(
            TransactionEntity(
                type = type, amountPaise = amountPaise, categoryId = categoryId,
                paymentMethodId = paymentMethodId, date = date.toEpochDay(),
                note = note.trim(), createdAt = now, updatedAt = now,
            ),
        )
    }
}
