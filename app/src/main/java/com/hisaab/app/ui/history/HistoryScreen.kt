package com.hisaab.app.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.hisaab.app.R
import com.hisaab.app.data.local.dao.TransactionRow
import com.hisaab.app.data.local.entity.TransactionType
import com.hisaab.app.domain.formatMoney
import com.hisaab.app.ui.home.TransactionDialog
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HistoryScreen(
    onAdd: (TransactionType) -> Unit,
    onEdit: (Long, TransactionType) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val rows = viewModel.rows.collectAsLazyPagingItems()
    var query by rememberSaveable { mutableStateOf(viewModel.filter.value.query) }
    var selected by remember { mutableStateOf<TransactionRow?>(null) }
    var menu by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val methods by viewModel.methods.collectAsStateWithLifecycle()
    val dates = DateTimeFormatter.ofPattern("d MMM yyyy")

    LaunchedEffect(query) { viewModel.search(query) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Text(
                stringResource(R.string.tab_history),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(vertical = 16.dp),
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(stringResource(R.string.history_search)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    null to R.string.filter_all,
                    TransactionType.INCOME to R.string.income,
                    TransactionType.EXPENSE to R.string.expense,
                ).forEach { (type, label) ->
                    FilterChip(
                        selected = filter.type == type,
                        onClick = { viewModel.setType(type) },
                        label = { Text(stringResource(label)) },
                    )
                }
            }
            Row {
                TextButton({ showFilters = true }) { Text(stringResource(R.string.filters)) }
                if (filter != HistoryFilter()) {
                    TextButton({ query = ""; viewModel.apply(HistoryFilter()) }) {
                        Text(stringResource(R.string.clear_filters))
                    }
                }
            }
            if (rows.loadState.refresh is LoadState.NotLoading && rows.itemCount == 0) {
                val filtered = filter != HistoryFilter()
                Text(stringResource(if (filtered) R.string.no_match else R.string.empty_history))
            }
            LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
                items(count = rows.itemCount, key = rows.itemKey { it.id }) { index ->
                    val row = rows[index] ?: return@items
                    Column {
                        if (index == 0 || rows.peek(index - 1)?.date != row.date) {
                            Text(
                                LocalDate.ofEpochDay(row.date).format(dates),
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(top = 16.dp),
                            )
                        }
                        val income = row.type == TransactionType.INCOME
                        val details = listOfNotNull(row.paymentMethod, row.note.ifBlank { null })
                        ListItem(
                            modifier = Modifier.clickable { selected = row },
                            headlineContent = { Text(row.category) },
                            supportingContent = { Text(details.joinToString(" · ")) },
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
            }
        }

        Box(Modifier.align(Alignment.BottomEnd).padding(16.dp)) {
            ExtendedFloatingActionButton(onClick = { menu = true }) {
                Text(stringResource(R.string.add))
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.add_expense)) },
                    onClick = { menu = false; onAdd(TransactionType.EXPENSE) },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.add_income)) },
                    onClick = { menu = false; onAdd(TransactionType.INCOME) },
                )
            }
        }
    }

    if (showFilters) {
        FilterSheet(
            current = filter,
            categories = categories,
            methods = methods,
            onApply = { viewModel.apply(it); showFilters = false },
            onClose = { showFilters = false },
        )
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
