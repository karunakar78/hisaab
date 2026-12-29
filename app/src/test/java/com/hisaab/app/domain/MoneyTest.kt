package com.hisaab.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {
    @Test
    fun readsValidAmounts() {
        assertEquals(25000L, parseAmount("250"))
        assertEquals(125050L, parseAmount("1,250.50"))
        assertEquals(50L, parseAmount(".5"))
        assertEquals(99_999_999_999L, parseAmount("99,99,99,999.99"))
    }

    @Test
    fun rejectsInvalidAmounts() {
        listOf("", "0", "-5", "1.234", "abc", "1000000000").forEach {
            assertNull(it, parseAmount(it))
        }
    }
}
