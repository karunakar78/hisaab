package com.hisaab.app.data.repository

import com.hisaab.app.data.local.HisaabDatabase
import com.hisaab.app.data.local.entity.CategoryEntity
import com.hisaab.app.data.local.entity.PaymentMethodEntity
import com.hisaab.app.data.local.entity.TransactionType
import javax.inject.Inject
import kotlinx.coroutines.flow.map

enum class ListKind(val type: TransactionType?) {
    EXPENSE(TransactionType.EXPENSE), INCOME(TransactionType.INCOME), METHOD(null)
}

data class NamedItem(val id: Long, val name: String, val builtin: Boolean)

class ListRepository @Inject constructor(private val db: HisaabDatabase) {
    private val categories get() = db.categoryDao()
    private val methods get() = db.paymentMethodDao()

    fun observe(kind: ListKind) = kind.type?.let { type ->
        categories.observeActive(type).map { list -> list.map { NamedItem(it.id, it.name, it.isBuiltin) } }
    } ?: methods.observeActive().map { list -> list.map { NamedItem(it.id, it.name, it.isBuiltin) } }

    /** Returns false if the name is already taken. */
    suspend fun save(kind: ListKind, id: Long?, name: String): Boolean {
        val clean = name.trim()
        require(clean.isNotEmpty())
        val type = kind.type
        if (type != null) {
            val same = categories.findByName(type, clean)
            when {
                same != null && id == null && same.isArchived ->
                    categories.update(same.copy(name = clean, isArchived = false))
                same != null && same.id != id -> return false
                id == null -> categories.insert(CategoryEntity(name = clean, type = type))
                else -> categories.findById(id)?.takeIf { !it.isBuiltin }
                    ?.let { categories.update(it.copy(name = clean)) }
            }
        } else {
            val same = methods.findByName(clean)
            when {
                same != null && id == null && same.isArchived ->
                    methods.update(same.copy(name = clean, isArchived = false))
                same != null && same.id != id -> return false
                id == null -> methods.insert(PaymentMethodEntity(name = clean))
                else -> methods.findById(id)?.takeIf { !it.isBuiltin }
                    ?.let { methods.update(it.copy(name = clean)) }
            }
        }
        return true
    }

    /** Archives an item that is in use, otherwise deletes it. */
    suspend fun remove(kind: ListKind, id: Long) {
        if (kind.type != null) {
            val item = categories.findById(id)?.takeIf { !it.isBuiltin } ?: return
            if (categories.usage(id) > 0) categories.update(item.copy(isArchived = true))
            else categories.delete(item)
        } else {
            val item = methods.findById(id)?.takeIf { !it.isBuiltin } ?: return
            if (methods.usage(id) > 0) methods.update(item.copy(isArchived = true))
            else methods.delete(item)
        }
    }
}
