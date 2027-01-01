package com.hisaab.app.ui.people

import androidx.compose.foundation.clickable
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
import com.hisaab.app.data.local.entity.LedgerDirection
import com.hisaab.app.data.local.entity.PersonEntity
import com.hisaab.app.domain.formatMoney
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonScreen(personId: Long, onBack: () -> Unit, viewModel: PersonViewModel = hiltViewModel()) {
    LaunchedEffect(personId) { viewModel.load(personId) }
    val loaded by viewModel.person.collectAsStateWithLifecycle()
    val records by viewModel.records.collectAsStateWithLifecycle()
    var open by remember { mutableStateOf<Record?>(null) }
    var editing by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var unsettled by remember { mutableStateOf(false) }
    val person = loaded ?: return
    val dates = DateTimeFormatter.ofPattern("d MMM yyyy")

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
        item {
            TextButton(onBack) { Text(stringResource(R.string.back)) }
            Text(person.name, style = MaterialTheme.typography.headlineMedium)
            if (person.contact.isNotBlank()) Text(person.contact)
            if (person.note.isNotBlank()) Text(person.note)
            Text(stringResource(R.string.owed_to_you, formatMoney(person.receivable)))
            Text(stringResource(R.string.you_owe, formatMoney(person.payable)))

            if (!person.isArchived) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Record(false, LedgerDirection.RECEIVABLE),
                        Record(false, LedgerDirection.PAYABLE),
                        Record(true, LedgerDirection.RECEIVABLE),
                        Record(true, LedgerDirection.PAYABLE),
                    ).forEach { blank ->
                        val due = if (blank.direction == LedgerDirection.RECEIVABLE) person.receivable
                        else person.payable
                        OutlinedButton({ open = blank }, enabled = !blank.isPayment || due > 0) {
                            Text(stringResource(recordLabel(blank)))
                        }
                    }
                }
            }
            FlowRow {
                TextButton({ editing = true }) { Text(stringResource(R.string.edit)) }
                TextButton({
                    viewModel.setArchived(!person.isArchived) { ok -> unsettled = !ok }
                }) {
                    Text(stringResource(if (person.isArchived) R.string.reactivate else R.string.deactivate))
                }
                if (records.isEmpty()) {
                    TextButton({ deleting = true }) { Text(stringResource(R.string.delete)) }
                }
            }
            if (unsettled) {
                Text(stringResource(R.string.error_unsettled), color = MaterialTheme.colorScheme.error)
            }
        }
        items(records, key = { "${it.isPayment}-${it.id}" }) { record ->
            ListItem(
                modifier = Modifier.clickable(enabled = !person.isArchived) { open = record },
                headlineContent = { Text(stringResource(recordLabel(record))) },
                supportingContent = {
                    val date = LocalDate.ofEpochDay(record.day).format(dates)
                    Text(listOf(date, record.note).filter { it.isNotBlank() }.joinToString(" · "))
                },
                trailingContent = {
                    Text(formatMoney(record.paise), style = MaterialTheme.typography.titleMedium)
                },
            )
        }
    }

    open?.let { record ->
        RecordDialog(
            initial = record,
            onSave = { changed, fail ->
                viewModel.save(changed) { ok -> if (ok) open = null else fail() }
            },
            onDelete = { fail -> viewModel.delete(record) { ok -> if (ok) open = null else fail() } },
            onClose = { open = null },
        )
    }

    if (editing) {
        PersonDialog(
            initial = PersonEntity(person.id, person.name, person.contact, person.note, person.isArchived),
            onSave = { viewModel.savePerson(it); editing = false },
            onClose = { editing = false },
        )
    }

    if (deleting) {
        AlertDialog(
            onDismissRequest = { deleting = false },
            title = { Text(stringResource(R.string.delete_name, person.name)) },
            text = { Text(stringResource(R.string.delete_message)) },
            confirmButton = {
                TextButton({ deleting = false; viewModel.deletePerson(onBack) }) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = { TextButton({ deleting = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}
