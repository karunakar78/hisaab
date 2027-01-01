package com.hisaab.app.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BalanceRuleTest {
    private val lent = listOf(Movement(1, 30000), Movement(5, 40000))

    @Test
    fun allowsPartAndFullPayment() {
        assertTrue(balanceNeverNegative(lent, listOf(Movement(6, 50000))))
        assertTrue(balanceNeverNegative(lent, listOf(Movement(6, 70000))))
        assertTrue(balanceNeverNegative(lent, listOf(Movement(1, 30000))))
    }

    @Test
    fun rejectsOverpayment() {
        assertFalse(balanceNeverNegative(lent, listOf(Movement(6, 70001))))
    }

    @Test
    fun rejectsPaymentBeforeTheMoneyWasLent() {
        assertFalse(balanceNeverNegative(lent, listOf(Movement(3, 50000))))
    }
}
