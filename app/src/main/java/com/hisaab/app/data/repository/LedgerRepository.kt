package com.hisaab.app.data.repository

import androidx.room3.withWriteTransaction
import com.hisaab.app.data.local.HisaabDatabase
import com.hisaab.app.data.local.entity.*
import com.hisaab.app.domain.Movement
import com.hisaab.app.domain.balanceNeverNegative
import javax.inject.Inject

class LedgerRepository @Inject constructor(private val db: HisaabDatabase) {
    private val ledger get() = db.ledgerDao()
    private val people get() = db.peopleDao()

    fun balances() = people.observeBalances()

    fun entries(personId: Long) = ledger.observeEntries(personId)

    fun payments(personId: Long) = ledger.observePayments(personId)

    suspend fun savePerson(person: PersonEntity) {
        require(person.name.isNotBlank())
        if (person.id == 0L) people.insert(person) else people.update(person)
    }

    /** Returns false, saving nothing, if a balance would go below zero. */
    suspend fun saveEntry(entry: LedgerEntryEntity): Boolean = db.withWriteTransaction {
        val entries = ledger.entries(entry.personId).filter { it.id != entry.id } + entry
        val ok = valid(entry.direction, entries, ledger.payments(entry.personId))
        if (ok) {
            if (entry.id == 0L) ledger.insert(entry) else ledger.update(entry)
        }
        ok
    }

    suspend fun savePayment(payment: LedgerPaymentEntity): Boolean = db.withWriteTransaction {
        val payments = ledger.payments(payment.personId).filter { it.id != payment.id } + payment
        val ok = valid(payment.direction, ledger.entries(payment.personId), payments)
        if (ok) {
            if (payment.id == 0L) ledger.insert(payment) else ledger.update(payment)
        }
        ok
    }

    suspend fun deleteEntry(entry: LedgerEntryEntity): Boolean = db.withWriteTransaction {
        val entries = ledger.entries(entry.personId).filter { it.id != entry.id }
        val ok = valid(entry.direction, entries, ledger.payments(entry.personId))
        if (ok) ledger.delete(entry)
        ok
    }

    suspend fun deletePayment(payment: LedgerPaymentEntity) = ledger.delete(payment)

    /** Deactivating needs both balances at zero. */
    suspend fun setArchived(personId: Long, archived: Boolean): Boolean = db.withWriteTransaction {
        val entries = ledger.entries(personId)
        val payments = ledger.payments(personId)
        val settled = LedgerDirection.entries.all { direction ->
            entries.filter { it.direction == direction }.sumOf { it.amountPaise } ==
                payments.filter { it.direction == direction }.sumOf { it.amountPaise }
        }
        val person = people.find(personId)
        val ok = person != null && (!archived || settled)
        if (ok) people.update(person!!.copy(isArchived = archived))
        ok
    }

    /** Only a person with no records can be deleted. */
    suspend fun deletePerson(personId: Long): Boolean = db.withWriteTransaction {
        val person = people.find(personId)
        val ok = person != null && ledger.entries(personId).isEmpty() &&
            ledger.payments(personId).isEmpty()
        if (ok) people.delete(person!!)
        ok
    }

    private fun valid(
        direction: LedgerDirection,
        entries: List<LedgerEntryEntity>,
        payments: List<LedgerPaymentEntity>,
    ) = balanceNeverNegative(
        entries.filter { it.direction == direction }.map { Movement(it.date, it.amountPaise) },
        payments.filter { it.direction == direction }.map { Movement(it.date, it.amountPaise) },
    )
}
