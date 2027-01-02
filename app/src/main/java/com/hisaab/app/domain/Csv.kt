package com.hisaab.app.domain

/** Quotes a value and stops spreadsheets from running it as a formula. */
fun csvField(text: String): String {
    val safe = if (text.isNotEmpty() && text.first() in "=+-@\t\r") "'$text" else text
    return "\"" + safe.replace("\"", "\"\"") + "\""
}
