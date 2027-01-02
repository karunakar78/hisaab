package com.hisaab.app.ui.reports

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hisaab.app.R
import com.hisaab.app.domain.formatMoney
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun ReportsScreen(viewModel: ReportsViewModel = hiltViewModel()) {
    val loaded by viewModel.report.collectAsStateWithLifecycle()
    val report = loaded ?: return
    val monthName = DateTimeFormatter.ofPattern("MMMM yyyy")
    val spent = report.totals.expense
    val highest = report.trend.maxOf { it.second }
    val owing = report.people.filter { it.receivable > 0 || it.payable > 0 }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(stringResource(R.string.tab_reports), style = MaterialTheme.typography.headlineMedium)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton({ viewModel.move(-1) }) { Text(stringResource(R.string.previous)) }
                Text(report.month.format(monthName), Modifier.weight(1f))
                TextButton({ viewModel.move(1) }, enabled = report.month < YearMonth.now()) {
                    Text(stringResource(R.string.next))
                }
            }
        }
        item {
            Line(stringResource(R.string.income), formatMoney(report.totals.income))
            Line(stringResource(R.string.expense), formatMoney(spent))
            Line(stringResource(R.string.net_balance), formatMoney(report.totals.income - spent))
        }

        item { Heading(R.string.by_category) }
        if (report.categories.isEmpty()) {
            item { Text(stringResource(R.string.no_expenses)) }
        }
        items(report.categories) {
            val share = it.total.toFloat() / spent.coerceAtLeast(1)
            BarRow(it.name, "${formatMoney(it.total)} · ${(share * 100).toInt()}%", share)
        }

        item { Heading(R.string.trend) }
        items(report.trend) { (month, total) ->
            BarRow(
                month.format(DateTimeFormatter.ofPattern("MMM yyyy")),
                formatMoney(total),
                total.toFloat() / highest.coerceAtLeast(1),
            )
        }

        item { Heading(R.string.money_pending) }
        item {
            Line(stringResource(R.string.total_receivable), formatMoney(report.people.sumOf { it.receivable }))
            Line(stringResource(R.string.total_payable), formatMoney(report.people.sumOf { it.payable }))
        }
        items(owing, key = { it.id }) { person ->
            Column {
                Text(person.name, style = MaterialTheme.typography.titleSmall)
                if (person.receivable > 0) {
                    Text(stringResource(R.string.owed_to_you, formatMoney(person.receivable)))
                }
                if (person.payable > 0) {
                    Text(stringResource(R.string.you_owe, formatMoney(person.payable)))
                }
            }
        }
    }
}

@Composable
private fun Heading(text: Int) {
    Text(stringResource(text), style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun Line(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun BarRow(label: String, value: String, fraction: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Line(label, value)
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    }
}
