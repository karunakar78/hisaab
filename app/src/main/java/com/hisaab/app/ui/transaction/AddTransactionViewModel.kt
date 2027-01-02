package com.hisaab.app.ui.transaction

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisaab.app.data.local.entity.TransactionType
import com.hisaab.app.data.repository.BudgetRepository
import com.hisaab.app.data.repository.TransactionRepository
import com.hisaab.app.domain.parseAmount
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private data class Form(
    val amount: String,
    val categoryId: Long?,
    val methodId: Long?,
    val date: LocalDate,
    val note: String,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val repository: TransactionRepository,
    private val budget: BudgetRepository,
) : ViewModel() {
    private val type = MutableStateFlow<TransactionType?>(null)
    private val sharing = SharingStarted.WhileSubscribed(5000)

    private val keep = MutableStateFlow<Pair<Long?, Long?>>(null to null)
    val categories = combine(type.filterNotNull(), keep) { t, k -> t to k.first }
        .flatMapLatest { repository.selectableCategories(it.first, it.second) }
        .stateIn(viewModelScope, sharing, emptyList())
    val methods = keep.flatMapLatest { repository.selectableMethods(it.second) }
        .stateIn(viewModelScope, sharing, emptyList())

    var amount by mutableStateOf("")
    var categoryId by mutableStateOf<Long?>(null)
    var methodId by mutableStateOf<Long?>(null)
    var date by mutableStateOf(LocalDate.now())
    var note by mutableStateOf("")
    var submitted by mutableStateOf(false)
        private set
    var saving by mutableStateOf(false)
        private set
    var saved by mutableStateOf(false)
        private set

    var warning by mutableStateOf<Int?>(null)
        private set

    private var editId: Long? = null
    private var original = current()

    private fun current() = Form(amount, categoryId, methodId, date, note)

    val changed get() = current() != original

    fun start(value: TransactionType, id: Long?) {
        if (type.value != null) return
        type.value = value
        editId = id
        if (id == null) return
        saving = true // Stops Save until the old values have loaded.
        viewModelScope.launch {
            val old = repository.find(id)
            if (old == null) {
                saved = true
                return@launch
            }
            amount = BigDecimal.valueOf(old.amountPaise, 2).toPlainString()
            categoryId = old.categoryId
            methodId = old.paymentMethodId
            date = LocalDate.ofEpochDay(old.date)
            note = old.note
            keep.value = old.categoryId to old.paymentMethodId
            original = current()
            saving = false
        }
    }

    fun save() {
        submitted = true
        val paise = parseAmount(amount) ?: return
        val category = categoryId ?: return
        val currentType = type.value ?: return
        if (saving) return
        saving = true
        viewModelScope.launch {
            val before = budget.level()
            repository.save(editId, currentType, paise, category, methodId, date, note)
            val after = budget.level()
            if (after > before) warning = after
            saved = true
        }
    }
}
