package com.hisaab.app.ui.people

import androidx.compose.runtime.Composable
import com.hisaab.app.R
import com.hisaab.app.ui.components.EmptyScreen

@Composable
fun PeopleScreen() {
    EmptyScreen(title = R.string.tab_people, message = R.string.empty_people)
}
