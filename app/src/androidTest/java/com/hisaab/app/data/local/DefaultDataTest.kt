package com.hisaab.app.data.local

import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.hisaab.app.data.local.entity.PaymentMethodEntity
import com.hisaab.app.data.local.entity.TransactionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DefaultDataTest {
    private val db = Room.inMemoryDatabaseBuilder<HisaabDatabase>(
        InstrumentationRegistry.getInstrumentation().targetContext,
    ).setDriver(AndroidSQLiteDriver()).build()

    @After
    fun close() = db.close()

    @Test
    fun seedingTwiceDoesNotDuplicate() = runTest {
        db.seedDefaults()
        db.seedDefaults()

        assertEquals(10, db.categoryDao().observeActive(TransactionType.EXPENSE).first().size)
        assertEquals(5, db.categoryDao().observeActive(TransactionType.INCOME).first().size)
        assertEquals(6, db.paymentMethodDao().observeActive().first().size)
    }

    @Test
    fun namesAreUniqueIgnoringCase() = runTest {
        db.seedDefaults()

        val result = runCatching {
            db.paymentMethodDao().insert(PaymentMethodEntity(name = "cash"))
        }
        assertTrue(result.isFailure)
    }
}
