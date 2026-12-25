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
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.hisaab.app.ui.history.HistoryScreen
import com.hisaab.app.ui.home.HomeScreen
import com.hisaab.app.ui.people.PeopleScreen
import com.hisaab.app.ui.reports.ReportsScreen

@Composable
fun HisaabApp() {
    var current by rememberSaveable { mutableStateOf(Tab.HOME) }
    // Back from any other tab returns to Home.
    val backStack = if (current == Tab.HOME) listOf(Tab.HOME) else listOf(Tab.HOME, current)

    Scaffold(
        bottomBar = {
            NavigationBar {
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
            onBack = { current = Tab.HOME },
            entryProvider = { tab ->
                NavEntry(tab) {
                    when (tab) {
                        Tab.HOME -> HomeScreen()
                        Tab.HISTORY -> HistoryScreen()
                        Tab.PEOPLE -> PeopleScreen()
                        Tab.REPORTS -> ReportsScreen()
                    }
                }
            },
        )
    }
}
