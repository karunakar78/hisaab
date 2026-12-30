package com.hisaab.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisaab.app.data.local.HisaabDatabase
import com.hisaab.app.data.local.entity.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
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
    val filter = MutableStateFlow(HistoryFilter())

    val rows = filter.flatMapLatest {
        db.transactionDao().observeHistory(
            it.query.trim(), it.type, it.categoryId, it.methodId, it.from, it.to, it.min, it.max,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun search(text: String) = filter.update { it.copy(query = text) }

    fun setType(type: TransactionType?) = filter.update { it.copy(type = type) }

    fun delete(id: Long) {
        viewModelScope.launch { db.transactionDao().delete(id) }
    }
}
