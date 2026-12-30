package com.hisaab.app.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.data.local.entity.CategoryEntity
import com.hisaab.app.data.local.entity.PaymentMethodEntity
import com.hisaab.app.domain.parseAmount
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private const val DAY_MS = 86_400_000L

private fun amountText(paise: Long) = BigDecimal.valueOf(paise, 2).toPlainString()

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterSheet(
    current: HistoryFilter,
    categories: List<CategoryEntity>,
    methods: List<PaymentMethodEntity>,
    onApply: (HistoryFilter) -> Unit,
    onClose: () -> Unit,
) {
    var draft by remember { mutableStateOf(current) }
    var min by remember { mutableStateOf(if (current.min == 0L) "" else amountText(current.min)) }
    var max by remember {
        mutableStateOf(if (current.max == Long.MAX_VALUE) "" else amountText(current.max))
    }
    val minPaise = if (min.isBlank()) 0L else parseAmount(min)
    val maxPaise = if (max.isBlank()) Long.MAX_VALUE else parseAmount(max)
    val amountsValid = minPaise != null && maxPaise != null && minPaise <= maxPaise
    val datesValid = draft.from <= draft.to

    ModalBottomSheet(onDismissRequest = onClose) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.filters), style = MaterialTheme.typography.titleLarge)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DateButton(R.string.from_date, draft.from.takeIf { it != Long.MIN_VALUE }) {
                    draft = draft.copy(from = it)
                }
                DateButton(R.string.to_date, draft.to.takeIf { it != Long.MAX_VALUE }) {
                    draft = draft.copy(to = it)
                }
            }
            if (!datesValid) {
                Text(stringResource(R.string.error_dates), color = MaterialTheme.colorScheme.error)
            }

            Text(stringResource(R.string.category), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.filter { current.type == null || it.type == current.type }.forEach {
                    FilterChip(
                        selected = draft.categoryId == it.id,
                        onClick = {
                            draft = draft.copy(categoryId = it.id.takeIf { id -> id != draft.categoryId })
                        },
                        label = { Text(it.name) },
                    )
                }
            }

            Text(stringResource(R.string.method_filter), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                methods.forEach {
                    FilterChip(
                        selected = draft.methodId == it.id,
                        onClick = {
                            draft = draft.copy(methodId = it.id.takeIf { id -> id != draft.methodId })
                        },
                        label = { Text(it.name) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AmountField(R.string.min_amount, min, Modifier.weight(1f)) { min = it }
                AmountField(R.string.max_amount, max, Modifier.weight(1f)) { max = it }
            }
            if (!amountsValid) {
                Text(stringResource(R.string.error_range), color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { onApply(draft.copy(min = minPaise!!, max = maxPaise!!)) },
                enabled = amountsValid && datesValid,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.apply_filters)) }
        }
    }
}

@Composable
private fun AmountField(label: Int, value: String, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(stringResource(label)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateButton(label: Int, day: Long?, onPick: (Long) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val format = DateTimeFormatter.ofPattern("d MMM yyyy")

    OutlinedButton(onClick = { open = true }) {
        Text(day?.let { LocalDate.ofEpochDay(it).format(format) } ?: stringResource(label))
    }
    if (open) {
        val state = rememberDatePickerState(initialSelectedDateMillis = day?.times(DAY_MS))
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton({
                    state.selectedDateMillis?.let { onPick(it / DAY_MS) }
                    open = false
                }) { Text(stringResource(R.string.ok)) }
            },
        ) { DatePicker(state) }
    }
}
