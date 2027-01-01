package com.hisaab.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.hisaab.app.data.local.entity.TransactionType
import com.hisaab.app.ui.history.HistoryScreen
import com.hisaab.app.ui.home.HomeScreen
import com.hisaab.app.ui.people.PeopleScreen
import com.hisaab.app.ui.people.PersonScreen
import com.hisaab.app.ui.reports.ReportsScreen
import com.hisaab.app.ui.settings.SettingsScreen
import com.hisaab.app.ui.transaction.AddTransactionScreen

private const val SETTINGS = "settings"

@Composable
fun HisaabApp() {
    var settings by rememberSaveable { mutableStateOf(false) }
    var personId by rememberSaveable { mutableStateOf<Long?>(null) }
    var current by rememberSaveable { mutableStateOf(Tab.HOME) }
    var adding by rememberSaveable { mutableStateOf<TransactionType?>(null) }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    // Back closes the add screen first, then returns to Home.
    val tabs: List<Any> = if (current == Tab.HOME) listOf(Tab.HOME) else listOf(Tab.HOME, current)
    val backStack = tabs + listOfNotNull(SETTINGS.takeIf { settings }, personId, adding)

    Scaffold(
        bottomBar = {
            if (adding == null && !settings && personId == null) NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == current,
                        onClick = { current = tab },
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(stringResource(tab.label)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.padding(innerPadding),
            onBack = { if (adding != null) { adding = null; editingId = null }
                else if (settings) settings = false
                else if (personId != null) personId = null
                else current = Tab.HOME },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = { key ->
                NavEntry(key) {
                    when (key) {
                        Tab.HOME -> HomeScreen(
                            onAdd = { adding = it },
                            onSettings = { settings = true },
                            onEdit = { id, type -> editingId = id; adding = type },
                        )
                        Tab.HISTORY -> HistoryScreen(
                            onAdd = { adding = it },
                            onEdit = { id, type -> editingId = id; adding = type },
                        )
                        Tab.PEOPLE -> PeopleScreen(onOpen = { personId = it })
                        Tab.REPORTS -> ReportsScreen()
                        is Long -> PersonScreen(key, onBack = { personId = null })
                        SETTINGS -> SettingsScreen(onBack = { settings = false })
                        is TransactionType -> AddTransactionScreen(key, editingId, onDone = { adding = null; editingId = null })
                    }
                }
            },
        )
    }
}
