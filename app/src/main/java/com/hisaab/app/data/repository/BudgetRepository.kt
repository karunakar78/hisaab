package com.hisaab.app.data.repository

import com.hisaab.app.data.local.HisaabDatabase
import com.hisaab.app.data.local.entity.BudgetEntity
import com.hisaab.app.domain.budgetLevel
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

/** limit is null when no budget is set for the month. */
data class BudgetStatus(val spent: Long, val limit: Long?)

class BudgetRepository @Inject constructor(private val db: HisaabDatabase) {
    fun current() = flow {
        val month = YearMonth.now()
        emitAll(
            combine(
                db.budgetDao().observe(month.toString()),
                db.transactionDao().observeTotals(
                    month.atDay(1).toEpochDay(), month.atEndOfMonth().toEpochDay(),
                ),
            ) { budget, totals -> BudgetStatus(totals.expense, budget?.limitPaise) },
        )
    }

    suspend fun level(): Int = current().first().let { budgetLevel(it.spent, it.limit ?: 0) }

    suspend fun setLimit(paise: Long) {
        require(paise > 0)
        db.budgetDao().save(
            BudgetEntity(YearMonth.now().toString(), paise, System.currentTimeMillis()),
        )
    }
}
