package com.hisaab.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class CsvTest {
    @Test
    fun escapesQuotesAndFormulas() {
        assertEquals("\"tea, \"\"hot\"\"\"", csvField("tea, \"hot\""))
        assertEquals("\"'=1+1\"", csvField("=1+1"))
    }
}
