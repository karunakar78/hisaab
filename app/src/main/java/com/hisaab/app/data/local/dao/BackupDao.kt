package com.hisaab.app.data.local.dao

import androidx.room3.*
import com.hisaab.app.data.local.entity.*

@Dao
interface BackupDao {
    @Query("SELECT * FROM categories") suspend fun categories(): List<CategoryEntity>
    @Query("SELECT * FROM payment_methods") suspend fun methods(): List<PaymentMethodEntity>
    @Query("SELECT * FROM transactions ORDER BY date, createdAt") suspend fun transactions(): List<TransactionEntity>
    @Query("SELECT * FROM people") suspend fun people(): List<PersonEntity>
    @Query("SELECT * FROM ledger_entries") suspend fun entries(): List<LedgerEntryEntity>
    @Query("SELECT * FROM ledger_payments") suspend fun payments(): List<LedgerPaymentEntity>
    @Query("SELECT * FROM budgets") suspend fun budgets(): List<BudgetEntity>

    @Query("DELETE FROM categories") suspend fun clearCategories()
    @Query("DELETE FROM payment_methods") suspend fun clearMethods()
    @Query("DELETE FROM transactions") suspend fun clearTransactions()
    @Query("DELETE FROM people") suspend fun clearPeople()
    @Query("DELETE FROM ledger_entries") suspend fun clearEntries()
    @Query("DELETE FROM ledger_payments") suspend fun clearPayments()
    @Query("DELETE FROM budgets") suspend fun clearBudgets()

    @Insert suspend fun addCategories(items: List<CategoryEntity>)
    @Insert suspend fun addMethods(items: List<PaymentMethodEntity>)
    @Insert suspend fun addTransactions(items: List<TransactionEntity>)
    @Insert suspend fun addPeople(items: List<PersonEntity>)
    @Insert suspend fun addEntries(items: List<LedgerEntryEntity>)
    @Insert suspend fun addPayments(items: List<LedgerPaymentEntity>)
    @Insert suspend fun addBudgets(items: List<BudgetEntity>)
}
