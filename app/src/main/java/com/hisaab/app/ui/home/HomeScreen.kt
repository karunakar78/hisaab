package com.hisaab.app.ui.home

import androidx.compose.runtime.Composable
import com.hisaab.app.R
import com.hisaab.app.ui.components.EmptyScreen

@Composable
fun HomeScreen() {
    EmptyScreen(title = R.string.tab_home, message = R.string.empty_home)
}
