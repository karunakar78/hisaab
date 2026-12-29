package com.hisaab.app.data.local.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(entity = CategoryEntity::class, parentColumns = ["id"],
            childColumns = ["categoryId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = PaymentMethodEntity::class, parentColumns = ["id"],
            childColumns = ["paymentMethodId"], onDelete = ForeignKey.RESTRICT),
    ],
    indices = [Index("date"), Index("type", "date"), Index("categoryId"), Index("paymentMethodId")],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TransactionType,
    val amountPaise: Long,
    val categoryId: Long,
    val paymentMethodId: Long?,
    val date: Long,
    val note: String,
    val createdAt: Long,
    val updatedAt: Long,
)
