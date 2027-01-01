package com.hisaab.app.ui.people

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisaab.app.data.local.entity.*
import com.hisaab.app.data.repository.LedgerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

private val sharing = SharingStarted.WhileSubscribed(5000)

/** One line of a person's timeline: either an entry or a payment. */
data class Record(
    val isPayment: Boolean,
    val direction: LedgerDirection,
    val id: Long = 0,
    val paise: Long = 0,
    val day: Long = java.time.LocalDate.now().toEpochDay(),
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@HiltViewModel
class PeopleViewModel @Inject constructor(private val repository: LedgerRepository) : ViewModel() {
    val people = repository.balances().stateIn(viewModelScope, sharing, emptyList())

    fun add(person: PersonEntity) {
        viewModelScope.launch { repository.savePerson(person) }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PersonViewModel @Inject constructor(private val repository: LedgerRepository) : ViewModel() {
    private val id = MutableStateFlow<Long?>(null)

    val person = combine(repository.balances(), id) { list, wanted -> list.find { it.id == wanted } }
        .stateIn(viewModelScope, sharing, null)

    val records = id.filterNotNull().flatMapLatest { personId ->
        combine(repository.entries(personId), repository.payments(personId)) { entries, payments ->
            val all = entries.map {
                Record(false, it.direction, it.id, it.amountPaise, it.date, it.note, it.createdAt)
            } + payments.map {
                Record(true, it.direction, it.id, it.amountPaise, it.date, it.note, it.createdAt)
            }
            all.sortedWith(compareByDescending<Record> { it.day }.thenByDescending { it.createdAt })
        }
    }.stateIn(viewModelScope, sharing, emptyList())

    fun load(personId: Long) {
        id.value = personId
    }

    fun save(record: Record, onResult: (Boolean) -> Unit) {
        val personId = id.value ?: return
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            val ok = with(record) {
                if (isPayment) repository.savePayment(
                    LedgerPaymentEntity(this.id, personId, direction, paise, day, note, createdAt, now),
                ) else repository.saveEntry(
                    LedgerEntryEntity(this.id, personId, direction, paise, day, note, createdAt, now),
                )
            }
            onResult(ok)
        }
    }

    fun delete(record: Record, onResult: (Boolean) -> Unit) {
        val personId = id.value ?: return
        viewModelScope.launch {
            val ok = with(record) {
                if (isPayment) {
                    repository.deletePayment(
                        LedgerPaymentEntity(this.id, personId, direction, paise, day, note, createdAt, createdAt),
                    )
                    true
                } else repository.deleteEntry(
                    LedgerEntryEntity(this.id, personId, direction, paise, day, note, createdAt, createdAt),
                )
            }
            onResult(ok)
        }
    }

    fun savePerson(person: PersonEntity) {
        viewModelScope.launch { repository.savePerson(person) }
    }

    fun setArchived(archived: Boolean, onResult: (Boolean) -> Unit) {
        val personId = id.value ?: return
        viewModelScope.launch { onResult(repository.setArchived(personId, archived)) }
    }

    fun deletePerson(onDone: () -> Unit) {
        val personId = id.value ?: return
        viewModelScope.launch { if (repository.deletePerson(personId)) onDone() }
    }
}
