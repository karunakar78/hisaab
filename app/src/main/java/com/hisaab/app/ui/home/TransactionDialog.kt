package com.hisaab.app.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import com.hisaab.app.R
import com.hisaab.app.data.local.dao.TransactionRow
import com.hisaab.app.domain.formatMoney
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun TransactionDialog(
    row: TransactionRow,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit,
) {
    var confirming by remember { mutableStateOf(false) }

    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(stringResource(R.string.delete_message)) },
            confirmButton = { TextButton(onDelete) { Text(stringResource(R.string.delete)) } },
            dismissButton = {
                TextButton({ confirming = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
        return
    }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(row.category) },
        text = {
            Column {
                Text(formatMoney(row.amountPaise))
                Text(LocalDate.ofEpochDay(row.date).format(DateTimeFormatter.ofPattern("d MMM yyyy")))
                row.paymentMethod?.let { Text(it) }
                if (row.note.isNotBlank()) Text(row.note)
            }
        },
        confirmButton = { TextButton(onEdit) { Text(stringResource(R.string.edit)) } },
        dismissButton = {
            TextButton({ confirming = true }) { Text(stringResource(R.string.delete)) }
            TextButton(onClose) { Text(stringResource(R.string.close)) }
        },
    )
}
