package com.hisaab.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetLevelTest {
    @Test
    fun changesAtEightyAndHundredPercent() {
        assertEquals(0, budgetLevel(7999, 10000))
        assertEquals(80, budgetLevel(8000, 10000))
        assertEquals(80, budgetLevel(9999, 10000))
        assertEquals(100, budgetLevel(10000, 10000))
    }
}
