package com.hisaab.app.data.local

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.hisaab.app.data.local.dao.BackupDao
import com.hisaab.app.data.local.dao.BudgetDao
import com.hisaab.app.data.local.dao.CategoryDao
import com.hisaab.app.data.local.dao.LedgerDao
import com.hisaab.app.data.local.dao.PeopleDao
import com.hisaab.app.data.local.dao.ReportDao
import com.hisaab.app.data.local.dao.PaymentMethodDao
import com.hisaab.app.data.local.dao.TransactionDao
import com.hisaab.app.data.local.entity.BudgetEntity
import com.hisaab.app.data.local.entity.CategoryEntity
import com.hisaab.app.data.local.entity.LedgerEntryEntity
import com.hisaab.app.data.local.entity.LedgerPaymentEntity
import com.hisaab.app.data.local.entity.PersonEntity
import com.hisaab.app.data.local.entity.TransactionEntity
import com.hisaab.app.data.local.entity.PaymentMethodEntity

@Database(
    entities = [
        CategoryEntity::class, PaymentMethodEntity::class, TransactionEntity::class,
        PersonEntity::class, LedgerEntryEntity::class, LedgerPaymentEntity::class,
        BudgetEntity::class,
    ],
    version = 1,
)
abstract class HisaabDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun paymentMethodDao(): PaymentMethodDao
    abstract fun transactionDao(): TransactionDao
    abstract fun backupDao(): BackupDao
    abstract fun reportDao(): ReportDao
    abstract fun budgetDao(): BudgetDao
    abstract fun peopleDao(): PeopleDao
    abstract fun ledgerDao(): LedgerDao
}
