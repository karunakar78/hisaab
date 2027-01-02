package com.hisaab.app.data.repository

import android.content.Context
import android.net.Uri
import androidx.room3.withWriteTransaction
import com.hisaab.app.data.local.HisaabDatabase
import com.hisaab.app.domain.csvField
import dagger.hilt.android.qualifiers.ApplicationContext
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class BackupRepository @Inject constructor(
    private val db: HisaabDatabase,
    private val settings: SettingsRepository,
    @ApplicationContext private val context: Context,
) {
    private val dao get() = db.backupDao()

    private suspend fun snapshot(): BackupData {
        val theme = settings.settings.first().theme
        return db.withWriteTransaction {
            BackupData(
                dao.categories(), dao.methods(), dao.transactions(), dao.people(),
                dao.entries(), dao.payments(), dao.budgets(), theme,
            )
        }
    }

    private fun write(uri: Uri, text: String) {
        val stream = checkNotNull(context.contentResolver.openOutputStream(uri, "wt"))
        stream.bufferedWriter().use { it.write(text) }
    }

    suspend fun backup(uri: Uri) = withContext(Dispatchers.IO) {
        write(uri, snapshot().toJson())
        settings.setLastBackup(LocalDate.now().toEpochDay())
    }

    suspend fun restore(uri: Uri) = withContext(Dispatchers.IO) {
        val stream = checkNotNull(context.contentResolver.openInputStream(uri))
        val data = parseBackup(stream.bufferedReader().use { it.readText() })
        db.withWriteTransaction {
            dao.clearTransactions()
            dao.clearEntries()
            dao.clearPayments()
            dao.clearBudgets()
            dao.clearCategories()
            dao.clearMethods()
            dao.clearPeople()
            dao.addCategories(data.categories)
            dao.addMethods(data.methods)
            dao.addPeople(data.people)
            dao.addTransactions(data.transactions)
            dao.addEntries(data.entries)
            dao.addPayments(data.payments)
            dao.addBudgets(data.budgets)
        }
        settings.setTheme(data.theme)
    }

    suspend fun exportCsv(uri: Uri) = withContext(Dispatchers.IO) {
        val data = snapshot()
        val categories = data.categories.associate { it.id to it.name }
        val methods = data.methods.associate { it.id to it.name }
        val header = "date,type,category,payment method,amount,currency,note"
        val rows = data.transactions.map {
            listOf(
                LocalDate.ofEpochDay(it.date).toString(),
                it.type.name.lowercase(),
                categories[it.categoryId].orEmpty(),
                methods[it.paymentMethodId].orEmpty(),
                BigDecimal.valueOf(it.amountPaise, 2).toPlainString(),
                "INR",
                it.note,
            ).joinToString(",", transform = ::csvField)
        }
        write(uri, "\uFEFF" + (listOf(header) + rows).joinToString("\r\n"))
    }
}
