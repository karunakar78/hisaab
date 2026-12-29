package com.hisaab.app.data.local

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.hisaab.app.data.local.dao.CategoryDao
import com.hisaab.app.data.local.dao.PaymentMethodDao
import com.hisaab.app.data.local.entity.CategoryEntity
import com.hisaab.app.data.local.entity.PaymentMethodEntity

@Database(
    entities = [CategoryEntity::class, PaymentMethodEntity::class],
    version = 1,
)
abstract class HisaabDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun paymentMethodDao(): PaymentMethodDao
}
