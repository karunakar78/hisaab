package com.hisaab.app.domain

/** Returns 100, 80 or 0 for the highest warning level reached. */
fun budgetLevel(spent: Long, limit: Long): Int = when {
    limit <= 0 -> 0
    spent >= limit -> 100
    spent * 100 >= limit * 80 -> 80
    else -> 0
}
