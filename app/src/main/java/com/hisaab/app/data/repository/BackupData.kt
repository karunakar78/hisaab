package com.hisaab.app.data.repository

import com.hisaab.app.data.local.entity.*
import com.hisaab.app.domain.Movement
import com.hisaab.app.domain.balanceNeverNegative
import org.json.JSONArray
import org.json.JSONObject

data class BackupData(
    val categories: List<CategoryEntity>,
    val methods: List<PaymentMethodEntity>,
    val transactions: List<TransactionEntity>,
    val people: List<PersonEntity>,
    val entries: List<LedgerEntryEntity>,
    val payments: List<LedgerPaymentEntity>,
    val budgets: List<BudgetEntity>,
    val theme: ThemeChoice,
)

private fun obj(vararg pairs: Pair<String, Any?>) = JSONObject().apply {
    pairs.forEach { put(it.first, it.second ?: JSONObject.NULL) }
}

private fun <T> array(items: List<T>, map: (T) -> JSONObject) = JSONArray(items.map(map))

private fun <T> JSONObject.list(key: String, map: (JSONObject) -> T): List<T> {
    val items = getJSONArray(key)
    return (0 until items.length()).map { map(items.getJSONObject(it)) }
}

fun BackupData.toJson(): String = obj(
    "app" to "hisaab",
    "version" to 1,
    "currency" to "INR",
    "theme" to theme.name,
    "categories" to array(categories) {
        obj("id" to it.id, "name" to it.name, "type" to it.type.name,
            "builtin" to it.isBuiltin, "archived" to it.isArchived)
    },
    "methods" to array(methods) {
        obj("id" to it.id, "name" to it.name, "builtin" to it.isBuiltin, "archived" to it.isArchived)
    },
    "transactions" to array(transactions) {
        obj("id" to it.id, "type" to it.type.name, "amount" to it.amountPaise,
            "category" to it.categoryId, "method" to it.paymentMethodId, "date" to it.date,
            "note" to it.note, "created" to it.createdAt, "updated" to it.updatedAt)
    },
    "people" to array(people) {
        obj("id" to it.id, "name" to it.name, "contact" to it.contact,
            "note" to it.note, "archived" to it.isArchived)
    },
    "entries" to array(entries) {
        obj("id" to it.id, "person" to it.personId, "direction" to it.direction.name,
            "amount" to it.amountPaise, "date" to it.date, "note" to it.note,
            "created" to it.createdAt, "updated" to it.updatedAt)
    },
    "payments" to array(payments) {
        obj("id" to it.id, "person" to it.personId, "direction" to it.direction.name,
            "amount" to it.amountPaise, "date" to it.date, "note" to it.note,
            "created" to it.createdAt, "updated" to it.updatedAt)
    },
    "budgets" to array(budgets) {
        obj("month" to it.yearMonth, "limit" to it.limitPaise, "updated" to it.updatedAt)
    },
).toString()

/** Throws if the file isn't a valid Hisaab backup. */
fun parseBackup(text: String): BackupData {
    val root = JSONObject(text)
    require(root.getString("app") == "hisaab" && root.getInt("version") == 1)

    val data = BackupData(
        categories = root.list("categories") {
            CategoryEntity(it.getLong("id"), it.getString("name"),
                TransactionType.valueOf(it.getString("type")),
                it.getBoolean("builtin"), it.getBoolean("archived"))
        },
        methods = root.list("methods") {
            PaymentMethodEntity(it.getLong("id"), it.getString("name"),
                it.getBoolean("builtin"), it.getBoolean("archived"))
        },
        transactions = root.list("transactions") {
            TransactionEntity(it.getLong("id"), TransactionType.valueOf(it.getString("type")),
                it.getLong("amount"), it.getLong("category"),
                if (it.isNull("method")) null else it.getLong("method"),
                it.getLong("date"), it.getString("note"),
                it.getLong("created"), it.getLong("updated"))
        },
        people = root.list("people") {
            PersonEntity(it.getLong("id"), it.getString("name"), it.getString("contact"),
                it.getString("note"), it.getBoolean("archived"))
        },
        entries = root.list("entries") {
            LedgerEntryEntity(it.getLong("id"), it.getLong("person"),
                LedgerDirection.valueOf(it.getString("direction")), it.getLong("amount"),
                it.getLong("date"), it.getString("note"), it.getLong("created"), it.getLong("updated"))
        },
        payments = root.list("payments") {
            LedgerPaymentEntity(it.getLong("id"), it.getLong("person"),
                LedgerDirection.valueOf(it.getString("direction")), it.getLong("amount"),
                it.getLong("date"), it.getString("note"), it.getLong("created"), it.getLong("updated"))
        },
        budgets = root.list("budgets") {
            BudgetEntity(it.getString("month"), it.getLong("limit"), it.getLong("updated"))
        },
        theme = ThemeChoice.valueOf(root.getString("theme")),
    )

    val amounts = data.transactions.map { it.amountPaise } + data.entries.map { it.amountPaise } +
        data.payments.map { it.amountPaise } + data.budgets.map { it.limitPaise }
    require(amounts.all { it in 1..99_999_999_999L })

    val types = data.categories.associate { it.id to it.type }
    require(data.transactions.all { types[it.categoryId] == it.type })

    val lent = data.entries.groupBy { it.personId to it.direction }
    data.payments.groupBy { it.personId to it.direction }.forEach { (key, paid) ->
        require(balanceNeverNegative(
            lent[key].orEmpty().map { Movement(it.date, it.amountPaise) },
            paid.map { Movement(it.date, it.amountPaise) },
        ))
    }
    return data
}
