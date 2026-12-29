package com.hisaab.app.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.data.local.entity.TransactionType

@Composable
fun HomeScreen(onAdd: (TransactionType) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.tab_home), style = MaterialTheme.typography.headlineMedium)
        Button(onClick = { onAdd(TransactionType.EXPENSE) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.add_expense))
        }
        OutlinedButton(onClick = { onAdd(TransactionType.INCOME) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.add_income))
        }
    }
}
