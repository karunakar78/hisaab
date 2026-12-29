package com.hisaab.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatMoneyTest {
    @Test
    fun usesIndianGrouping() {
        assertEquals("₹0.05", formatMoney(5))
        assertEquals("₹999.00", formatMoney(99900))
        assertEquals("₹1,23,456.50", formatMoney(12345650))
        assertEquals("−₹1,000.00", formatMoney(-100000))
    }
}
