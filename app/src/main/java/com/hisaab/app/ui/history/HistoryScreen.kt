package com.hisaab.app.ui.history

import androidx.compose.runtime.Composable
import com.hisaab.app.R
import com.hisaab.app.ui.components.EmptyScreen

@Composable
fun HistoryScreen() {
    EmptyScreen(title = R.string.tab_history, message = R.string.empty_history)
}
