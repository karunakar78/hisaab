package com.hisaab.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisaab.app.data.local.HisaabDatabase
import com.hisaab.app.data.local.dao.Totals
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(private val db: HisaabDatabase) : ViewModel() {
    private val sharing = SharingStarted.WhileSubscribed(5000)
    val allTime = MutableStateFlow(false)

    val totals = allTime.flatMapLatest { all ->
        val today = LocalDate.now()
        val from = if (all) Long.MIN_VALUE else today.withDayOfMonth(1).toEpochDay()
        val to = if (all) Long.MAX_VALUE else today.withDayOfMonth(today.lengthOfMonth()).toEpochDay()
        db.transactionDao().observeTotals(from, to)
    }.stateIn(viewModelScope, sharing, Totals(0, 0))

    val recent = db.transactionDao().observeRecent(5)
        .stateIn(viewModelScope, sharing, emptyList())

    fun delete(id: Long) {
        viewModelScope.launch { db.transactionDao().delete(id) }
    }
}
