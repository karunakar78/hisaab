package com.hisaab.app.domain

import kotlin.math.abs

/** Formats paise with Indian grouping, for example ₹1,23,456.50. */
fun formatMoney(paise: Long): String {
    val value = abs(paise)
    val rupees = (value / 100).toString()
    val grouped = if (rupees.length <= 3) rupees else {
        val head = rupees.dropLast(3).reversed().chunked(2).joinToString(",").reversed()
        "$head,${rupees.takeLast(3)}"
    }
    val fraction = (value % 100).toString().padStart(2, '0')
    val sign = if (paise < 0) "−" else ""
    return "$sign₹$grouped.$fraction"
}
