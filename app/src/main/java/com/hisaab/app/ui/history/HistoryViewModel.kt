package com.hisaab.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import com.hisaab.app.data.local.HisaabDatabase
import com.hisaab.app.data.local.entity.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryFilter(
    val query: String = "",
    val type: TransactionType? = null,
    val categoryId: Long? = null,
    val methodId: Long? = null,
    val from: Long = Long.MIN_VALUE,
    val to: Long = Long.MAX_VALUE,
    val min: Long = 0,
    val max: Long = Long.MAX_VALUE,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistoryViewModel @Inject constructor(private val db: HisaabDatabase) : ViewModel() {
    private val sharing = SharingStarted.WhileSubscribed(5000)
    val filter = MutableStateFlow(HistoryFilter())

    val rows = filter.flatMapLatest {
        Pager(PagingConfig(pageSize = 30, enablePlaceholders = false)) {
            db.transactionDao().history(
                it.query.trim(), it.type, it.categoryId, it.methodId, it.from, it.to, it.min, it.max,
            )
        }.flow
    }.cachedIn(viewModelScope)

    val categories = combine(
        db.categoryDao().observeActive(TransactionType.EXPENSE),
        db.categoryDao().observeActive(TransactionType.INCOME),
    ) { expense, income -> expense + income }
        .stateIn(viewModelScope, sharing, emptyList())

    val methods = db.paymentMethodDao().observeActive()
        .stateIn(viewModelScope, sharing, emptyList())

    fun search(text: String) = filter.update { it.copy(query = text) }

    // A category belongs to one type, so changing the type clears it.
    fun setType(type: TransactionType?) = filter.update { it.copy(type = type, categoryId = null) }

    fun apply(value: HistoryFilter) {
        filter.value = value
    }

    fun delete(id: Long) {
        viewModelScope.launch { db.transactionDao().delete(id) }
    }
}
