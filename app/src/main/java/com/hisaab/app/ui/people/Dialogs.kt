package com.hisaab.app.ui.people

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.data.local.entity.LedgerDirection
import com.hisaab.app.data.local.entity.PersonEntity
import com.hisaab.app.domain.parseAmount
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private const val DAY_MS = 86_400_000L

fun recordLabel(record: Record) = when {
    record.direction == LedgerDirection.RECEIVABLE ->
        if (record.isPayment) R.string.received else R.string.lent
    else -> if (record.isPayment) R.string.paid_back else R.string.borrowed
}

@Composable
fun PersonDialog(initial: PersonEntity, onSave: (PersonEntity) -> Unit, onClose: () -> Unit) {
    var name by remember { mutableStateOf(initial.name) }
    var contact by remember { mutableStateOf(initial.contact) }
    var note by remember { mutableStateOf(initial.note) }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(R.string.person)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it.take(60) },
                    label = { Text(stringResource(R.string.name_label)) }, singleLine = true)
                OutlinedTextField(contact, { contact = it.take(60) },
                    label = { Text(stringResource(R.string.contact)) }, singleLine = true)
                OutlinedTextField(note, { note = it.take(200) },
                    label = { Text(stringResource(R.string.note)) })
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(initial.copy(name = name.trim(), contact = contact.trim(), note = note.trim()))
                },
                enabled = name.isNotBlank(),
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClose) { Text(stringResource(R.string.cancel)) } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordDialog(
    initial: Record,
    onSave: (Record, () -> Unit) -> Unit,
    onDelete: (() -> Unit) -> Unit,
    onClose: () -> Unit,
) {
    var amount by remember {
        mutableStateOf(if (initial.paise == 0L) "" else BigDecimal.valueOf(initial.paise, 2).toPlainString())
    }
    var day by remember { mutableStateOf(initial.day) }
    var note by remember { mutableStateOf(initial.note) }
    var error by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var picking by remember { mutableStateOf(false) }
    var confirming by remember { mutableStateOf(false) }
    val paise = parseAmount(amount)
    val failed = { error = true; busy = false }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(recordLabel(initial))) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(amount, { amount = it; error = false },
                    label = { Text(stringResource(R.string.amount)) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedButton({ picking = true }) {
                    Text(LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofPattern("d MMM yyyy")))
                }
                OutlinedTextField(note, { note = it.take(200) },
                    label = { Text(stringResource(R.string.note)) })
                if (error) {
                    Text(stringResource(R.string.error_balance), color = MaterialTheme.colorScheme.error)
                }
                if (initial.id != 0L) {
                    TextButton({ confirming = true }) { Text(stringResource(R.string.delete)) }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    busy = true
                    onSave(initial.copy(paise = paise!!, day = day, note = note.trim()), failed)
                },
                enabled = paise != null && !busy,
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClose) { Text(stringResource(R.string.cancel)) } },
    )

    if (picking) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = day * DAY_MS,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) =
                    utcTimeMillis / DAY_MS <= LocalDate.now().toEpochDay()
            },
        )
        DatePickerDialog(
            onDismissRequest = { picking = false },
            confirmButton = {
                TextButton({
                    state.selectedDateMillis?.let { day = it / DAY_MS; error = false }
                    picking = false
                }) { Text(stringResource(R.string.ok)) }
            },
        ) { DatePicker(state) }
    }

    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(stringResource(R.string.delete_record)) },
            text = { Text(stringResource(R.string.delete_message)) },
            confirmButton = {
                TextButton({ confirming = false; onDelete(failed) }) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton({ confirming = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}
