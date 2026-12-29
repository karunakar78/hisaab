package com.hisaab.app.ui.transaction

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisaab.app.data.local.entity.TransactionType
import com.hisaab.app.data.repository.TransactionRepository
import com.hisaab.app.domain.parseAmount
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val repository: TransactionRepository,
) : ViewModel() {
    private val type = MutableStateFlow<TransactionType?>(null)
    private val sharing = SharingStarted.WhileSubscribed(5000)

    val categories = type.filterNotNull().flatMapLatest { repository.categories(it) }
        .stateIn(viewModelScope, sharing, emptyList())
    val methods = repository.paymentMethods().stateIn(viewModelScope, sharing, emptyList())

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

    val changed get() = amount.isNotBlank() || categoryId != null || methodId != null ||
        note.isNotBlank() || date != LocalDate.now()

    fun setType(value: TransactionType) {
        type.value = value
    }

    fun save() {
        submitted = true
        val paise = parseAmount(amount) ?: return
        val category = categoryId ?: return
        val currentType = type.value ?: return
        if (saving) return
        saving = true
        viewModelScope.launch {
            repository.add(currentType, paise, category, methodId, date, note)
            saved = true
        }
    }
}
