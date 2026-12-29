package com.hisaab.app.data.local.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "ledger_payments",
    foreignKeys = [
        ForeignKey(entity = PersonEntity::class, parentColumns = ["id"],
            childColumns = ["personId"], onDelete = ForeignKey.RESTRICT),
    ],
    indices = [Index("personId", "direction", "date")],
)
data class LedgerPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personId: Long,
    val direction: LedgerDirection,
    val amountPaise: Long,
    val date: Long,
    val note: String,
    val createdAt: Long,
    val updatedAt: Long,
)
