package com.hisaab.app.domain

/** Up to 9 digits and 2 decimals, so the maximum is 99,99,99,999.99. */
private val AMOUNT = Regex("""\d{1,9}(\.\d{0,2})?|\.\d{1,2}""")

/** Returns the amount in paise, or null if the text is not a valid amount above zero. */
fun parseAmount(text: String): Long? {
    val clean = text.trim().replace(",", "")
    if (!AMOUNT.matches(clean)) return null
    val paise = clean.toBigDecimal().movePointRight(2).longValueExact()
    return paise.takeIf { it > 0 }
}
