package com.hisaab.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisaab.app.data.repository.ListKind
import com.hisaab.app.data.repository.ListRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SettingsViewModel @Inject constructor(private val repository: ListRepository) : ViewModel() {
    val kind = MutableStateFlow(ListKind.EXPENSE)
    val items = kind.flatMapLatest { repository.observe(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(id: Long?, name: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch { onResult(repository.save(kind.value, id, name)) }
    }

    fun remove(id: Long) {
        viewModelScope.launch { repository.remove(kind.value, id) }
    }
}
