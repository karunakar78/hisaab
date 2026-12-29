package com.hisaab.app.data.local.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val yearMonth: String,
    val limitPaise: Long,
    val updatedAt: Long,
)
