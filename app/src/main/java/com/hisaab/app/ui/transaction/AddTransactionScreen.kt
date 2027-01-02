package com.hisaab.app.ui.transaction

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hisaab.app.R
import com.hisaab.app.data.local.entity.TransactionType
import com.hisaab.app.domain.parseAmount
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private const val DAY_MS = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddTransactionScreen(
    type: TransactionType,
    editId: Long?,
    onDone: () -> Unit,
    viewModel: AddTransactionViewModel = hiltViewModel(),
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val methods by viewModel.methods.collectAsStateWithLifecycle()
    var pickingDate by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val leave = { if (viewModel.changed) confirmDiscard = true else onDone() }

    LaunchedEffect(type, editId) { viewModel.start(type, editId) }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val context = LocalContext.current
    val warningText = viewModel.warning?.let {
        stringResource(if (it == 100) R.string.budget_over else R.string.budget_near)
    }
    LaunchedEffect(viewModel.saved) {
        if (viewModel.saved) {
            warningText?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
            onDone()
        }
    }
    BackHandler(enabled = viewModel.changed && !viewModel.saved) { confirmDiscard = true }

    Column(
        modifier = Modifier.fillMaxSize().imePadding()
            .verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(
                when {
                    type == TransactionType.EXPENSE && editId == null -> R.string.add_expense
                    type == TransactionType.EXPENSE -> R.string.edit_expense
                    editId == null -> R.string.add_income
                    else -> R.string.edit_income
                },
            ),
            style = MaterialTheme.typography.headlineMedium,
        )
        val amountError = viewModel.submitted && parseAmount(viewModel.amount) == null
        OutlinedTextField(
            value = viewModel.amount,
            onValueChange = { viewModel.amount = it },
            label = { Text(stringResource(R.string.amount)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            isError = amountError,
            supportingText = if (amountError) {
                { Text(stringResource(R.string.error_amount)) }
            } else null,
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
        )

        Text(stringResource(R.string.category), style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach {
                FilterChip(
                    selected = viewModel.categoryId == it.id,
                    onClick = { viewModel.categoryId = it.id },
                    label = { Text(it.name) },
                )
            }
        }
        if (viewModel.submitted && viewModel.categoryId == null) {
            Text(stringResource(R.string.error_category), color = MaterialTheme.colorScheme.error)
        }

        OutlinedButton(onClick = { pickingDate = true }) {
            Text(viewModel.date.format(DateTimeFormatter.ofPattern("d MMM yyyy")))
        }

        Text(stringResource(R.string.payment_method), style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            methods.forEach {
                FilterChip(
                    selected = viewModel.methodId == it.id,
                    onClick = { viewModel.methodId = if (viewModel.methodId == it.id) null else it.id },
                    label = { Text(it.name) },
                )
            }
        }

        OutlinedTextField(
            value = viewModel.note,
            onValueChange = { viewModel.note = it.take(200) },
            label = { Text(stringResource(R.string.note)) },
            modifier = Modifier.fillMaxWidth(),
        )

        Button(onClick = viewModel::save, enabled = !viewModel.saving, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.save))
        }
        TextButton(onClick = leave, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.cancel))
        }
    }

    if (pickingDate) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = viewModel.date.toEpochDay() * DAY_MS,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) =
                    utcTimeMillis / DAY_MS <= LocalDate.now().toEpochDay()
            },
        )
        DatePickerDialog(
            onDismissRequest = { pickingDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { viewModel.date = LocalDate.ofEpochDay(it / DAY_MS) }
                    pickingDate = false
                }) { Text(stringResource(R.string.ok)) }
            },
        ) { DatePicker(state) }
    }

    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text(stringResource(R.string.discard_title)) },
            confirmButton = { TextButton(onClick = onDone) { Text(stringResource(R.string.discard)) } },
            dismissButton = {
                TextButton(onClick = { confirmDiscard = false }) {
                    Text(stringResource(R.string.keep_editing))
                }
            },
        )
    }
}
