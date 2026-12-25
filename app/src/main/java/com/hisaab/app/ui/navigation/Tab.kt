package com.hisaab.app.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.hisaab.app.R

enum class Tab(@StringRes val label: Int, @DrawableRes val icon: Int) {
    HOME(R.string.tab_home, R.drawable.ic_home),
    HISTORY(R.string.tab_history, R.drawable.ic_history),
    PEOPLE(R.string.tab_people, R.drawable.ic_people),
    REPORTS(R.string.tab_reports, R.drawable.ic_reports),
}
