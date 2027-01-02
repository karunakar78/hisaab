package com.hisaab.app.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hisaab.app.R
import com.hisaab.app.data.local.dao.TransactionRow
import com.hisaab.app.data.local.entity.TransactionType
import com.hisaab.app.domain.formatMoney
import com.hisaab.app.ui.budget.BudgetCard
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    onAdd: (TransactionType) -> Unit,
    onEdit: (Long, TransactionType) -> Unit,
    onSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val allTime by viewModel.allTime.collectAsStateWithLifecycle()
    val totals by viewModel.totals.collectAsStateWithLifecycle()
    val recent by viewModel.recent.collectAsStateWithLifecycle()
    val dates = DateTimeFormatter.ofPattern("d MMM")
    var selected by remember { mutableStateOf<TransactionRow?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.tab_home), Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineMedium)
                IconButton(onSettings) {
                    Icon(painterResource(R.drawable.ic_settings), stringResource(R.string.settings))
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(!allTime, { viewModel.allTime.value = false },
                    { Text(stringResource(R.string.this_month)) })
                FilterChip(allTime, { viewModel.allTime.value = true },
                    { Text(stringResource(R.string.all_time)) })
            }
        }
        item {
            Column {
                Text(stringResource(R.string.net_balance))
                Text(formatMoney(totals.income - totals.expense),
                    style = MaterialTheme.typography.headlineLarge)
            }
        }
        item { AmountRow(stringResource(R.string.income), formatMoney(totals.income)) }
        item { AmountRow(stringResource(R.string.expense), formatMoney(totals.expense)) }
        item { BudgetCard() }
        item {
            Button({ onAdd(TransactionType.EXPENSE) }, Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.add_expense))
            }
            OutlinedButton({ onAdd(TransactionType.INCOME) }, Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.add_income))
            }
        }
        item { Text(stringResource(R.string.recent), style = MaterialTheme.typography.titleMedium) }
        if (recent.isEmpty()) {
            item { Text(stringResource(R.string.empty_home)) }
        }
        items(recent, key = { it.id }) { row ->
            val income = row.type == TransactionType.INCOME
            ListItem(
                modifier = Modifier.clickable { selected = row },
                headlineContent = { Text(row.category) },
                supportingContent = { Text(LocalDate.ofEpochDay(row.date).format(dates)) },
                trailingContent = {
                    Text(
                        (if (income) "+" else "−") + formatMoney(row.amountPaise),
                        color = if (income) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
            )
        }
    }

    selected?.let { row ->
        TransactionDialog(
            row = row,
            onEdit = { selected = null; onEdit(row.id, row.type) },
            onDelete = { selected = null; viewModel.delete(row.id) },
            onClose = { selected = null },
        )
    }
}

@Composable
private fun AmountRow(label: String, amount: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text(amount, style = MaterialTheme.typography.titleMedium)
    }
}
