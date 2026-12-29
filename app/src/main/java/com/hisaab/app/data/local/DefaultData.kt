package com.hisaab.app.data.local

import com.hisaab.app.data.local.entity.CategoryEntity
import com.hisaab.app.data.local.entity.PaymentMethodEntity
import com.hisaab.app.data.local.entity.TransactionType

/** Safe to run on every launch: rows that already exist are skipped. */
suspend fun HisaabDatabase.seedDefaults() {
    val expense = listOf(
        "Food and Dining", "Transportation", "Shopping", "Rent and Housing", "Utilities",
        "Healthcare", "Entertainment", "Education", "Personal Care", "Other",
    )
    val income = listOf("Salary", "Freelancing", "Business", "Interest", "Other Income")
    val methods = listOf("Cash", "UPI", "Debit Card", "Credit Card", "Net Banking", "Other")

    categoryDao().insertMissing(
        expense.map { CategoryEntity(name = it, type = TransactionType.EXPENSE, isBuiltin = true) } +
            income.map { CategoryEntity(name = it, type = TransactionType.INCOME, isBuiltin = true) },
    )
    paymentMethodDao().insertMissing(
        methods.map { PaymentMethodEntity(name = it, isBuiltin = true) },
    )
}
