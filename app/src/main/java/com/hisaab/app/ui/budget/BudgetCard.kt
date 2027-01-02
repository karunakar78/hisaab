package com.hisaab.app.ui.budget

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.hisaab.app.R
import com.hisaab.app.data.repository.BudgetRepository
import com.hisaab.app.domain.budgetLevel
import com.hisaab.app.domain.formatMoney
import com.hisaab.app.domain.parseAmount
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class BudgetViewModel @Inject constructor(private val repository: BudgetRepository) : ViewModel() {
    val status = repository.current()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun setLimit(paise: Long) {
        viewModelScope.launch { repository.setLimit(paise) }
    }
}

@Composable
fun BudgetCard(viewModel: BudgetViewModel = hiltViewModel()) {
    val loaded by viewModel.status.collectAsStateWithLifecycle()
    val status = loaded ?: return
    var editing by remember { mutableStateOf(false) }
    val limit = status.limit

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (limit == null) {
            TextButton({ editing = true }) { Text(stringResource(R.string.set_budget)) }
        } else {
            val level = budgetLevel(status.spent, limit)
            val color = if (level == 100) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.primary
            Text(stringResource(R.string.budget_used, formatMoney(status.spent), formatMoney(limit)))
            LinearProgressIndicator(
                progress = { (status.spent.toFloat() / limit).coerceAtMost(1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = color,
                gapSize = 0.dp,
                drawStopIndicator = {},
            )
            Text(
                stringResource(
                    R.string.budget_left,
                    formatMoney(limit - status.spent),
                    (status.spent * 100 / limit).toString(),
                ),
            )
            if (level > 0) {
                Text(
                    stringResource(if (level == 100) R.string.budget_over else R.string.budget_near),
                    color = color,
                )
            }
            TextButton({ editing = true }) { Text(stringResource(R.string.change_budget)) }
        }
    }

    if (editing) {
        var text by remember { mutableStateOf("") }
        val paise = parseAmount(text)
        AlertDialog(
            onDismissRequest = { editing = false },
            title = { Text(stringResource(R.string.budget_title)) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(stringResource(R.string.amount)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.setLimit(paise!!); editing = false },
                    enabled = paise != null,
                ) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton({ editing = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}
