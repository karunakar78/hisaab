package com.hisaab.app.ui.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisaab.app.data.local.HisaabDatabase
import com.hisaab.app.data.local.dao.CategoryTotal
import com.hisaab.app.data.local.dao.PersonBalance
import com.hisaab.app.data.local.dao.Totals
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class Report(
    val month: YearMonth,
    val totals: Totals,
    val categories: List<CategoryTotal>,
    val trend: List<Pair<YearMonth, Long>>,
    val people: List<PersonBalance>,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ReportsViewModel @Inject constructor(private val db: HisaabDatabase) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now())

    val report = month.flatMapLatest { chosen ->
        val from = chosen.atDay(1).toEpochDay()
        val to = chosen.atEndOfMonth().toEpochDay()
        val months = (5L downTo 0L).map { chosen.minusMonths(it) }
        combine(
            db.transactionDao().observeTotals(from, to),
            db.reportDao().expensesByCategory(from, to),
            db.reportDao().expensesByDay(months.first().atDay(1).toEpochDay(), to),
            db.peopleDao().observeBalances(),
        ) { totals, categories, days, people ->
            val byMonth = days.groupBy { YearMonth.from(LocalDate.ofEpochDay(it.date)) }
            val trend = months.map { m -> m to (byMonth[m]?.sumOf { it.total } ?: 0L) }
            Report(chosen, totals, categories, trend, people)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun move(by: Long) {
        val next = month.value.plusMonths(by)
        if (next <= YearMonth.now()) month.value = next
    }
}
