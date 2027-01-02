package com.hisaab.app.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hisaab.app.R
import com.hisaab.app.data.repository.ListKind
import com.hisaab.app.data.repository.NamedItem
import com.hisaab.app.ui.budget.BudgetCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val kind by viewModel.kind.collectAsStateWithLifecycle()
    val items by viewModel.items.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<NamedItem?>(null) }
    var adding by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<NamedItem?>(null) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
        item {
            TextButton(onBack) { Text(stringResource(R.string.back)) }
            Text(stringResource(R.string.settings), style = MaterialTheme.typography.headlineMedium)
        }
        item { PreferencesSection() }
        item { BudgetCard() }
        item { BackupSection() }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    ListKind.EXPENSE to R.string.expense_categories,
                    ListKind.INCOME to R.string.income_categories,
                    ListKind.METHOD to R.string.payment_methods,
                ).forEach { (value, label) ->
                    FilterChip(kind == value, { viewModel.kind.value = value },
                        { Text(stringResource(label)) })
                }
            }
        }
        items(items, key = { it.id }) { item ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text(item.name, Modifier.weight(1f).padding(top = 12.dp))
                if (!item.builtin) {
                    TextButton({ editing = item }) { Text(stringResource(R.string.rename)) }
                    TextButton({ deleting = item }) { Text(stringResource(R.string.delete)) }
                }
            }
            HorizontalDivider()
        }
        item {
            Button({ adding = true }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.add_new)) }
        }
    }

    if (adding || editing != null) {
        NameDialog(
            initial = editing?.name.orEmpty(),
            onSave = { name, fail ->
                viewModel.save(editing?.id, name) { ok ->
                    if (ok) { adding = false; editing = null } else fail()
                }
            },
            onClose = { adding = false; editing = null },
        )
    }

    deleting?.let { item ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.delete_name, item.name)) },
            text = { Text(stringResource(R.string.delete_list_message)) },
            confirmButton = {
                TextButton({ viewModel.remove(item.id); deleting = null }) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = { TextButton({ deleting = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun NameDialog(initial: String, onSave: (String, () -> Unit) -> Unit, onClose: () -> Unit) {
    var name by remember { mutableStateOf(initial) }
    var taken by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(R.string.name_label)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(40); taken = false },
                singleLine = true,
                isError = taken,
                supportingText = if (taken) {
                    { Text(stringResource(R.string.name_taken)) }
                } else null,
            )
        },
        confirmButton = {
            TextButton({ onSave(name) { taken = true } }, enabled = name.isNotBlank()) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = { TextButton(onClose) { Text(stringResource(R.string.cancel)) } },
    )
}
