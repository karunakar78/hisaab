package com.hisaab.app.domain

data class Movement(val day: Long, val paise: Long)

/** True if payments never exceed what was lent or borrowed, on any date. */
fun balanceNeverNegative(entries: List<Movement>, payments: List<Movement>): Boolean {
    val changes = entries + payments.map { it.copy(paise = -it.paise) }
    var balance = 0L
    return changes.groupBy { it.day }.toSortedMap().values.all { day ->
        balance += day.sumOf { it.paise }
        balance >= 0
    }
}
