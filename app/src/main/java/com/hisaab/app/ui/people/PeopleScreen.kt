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
import com.hisaab.app.data.local.entity.PersonEntity
import com.hisaab.app.domain.formatMoney

@Composable
fun PeopleScreen(onOpen: (Long) -> Unit, viewModel: PeopleViewModel = hiltViewModel()) {
    val people by viewModel.people.collectAsStateWithLifecycle()
    var adding by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(stringResource(R.string.tab_people), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.owed_to_you, formatMoney(people.sumOf { it.receivable })))
        Text(stringResource(R.string.you_owe, formatMoney(people.sumOf { it.payable })))
        LazyColumn(Modifier.weight(1f)) {
            if (people.isEmpty()) {
                item { Text(stringResource(R.string.empty_people), Modifier.padding(top = 16.dp)) }
            }
            items(people, key = { it.id }) { person ->
                Column(Modifier.fillMaxWidth().clickable { onOpen(person.id) }.padding(vertical = 12.dp)) {
                    Text(person.name, style = MaterialTheme.typography.titleMedium)
                    if (person.isArchived) Text(stringResource(R.string.inactive))
                    if (person.receivable > 0) {
                        Text(stringResource(R.string.owed_to_you, formatMoney(person.receivable)),
                            color = MaterialTheme.colorScheme.primary)
                    }
                    if (person.payable > 0) {
                        Text(stringResource(R.string.you_owe, formatMoney(person.payable)),
                            color = MaterialTheme.colorScheme.error)
                    }
                }
                HorizontalDivider()
            }
        }
        Button({ adding = true }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.add_person)) }
    }

    if (adding) {
        PersonDialog(
            initial = PersonEntity(name = ""),
            onSave = { viewModel.add(it); adding = false },
            onClose = { adding = false },
        )
    }
}
