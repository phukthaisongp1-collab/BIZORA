package com.bizora.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [TransactionEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(TransactionTypeConverters::class)
abstract class BizoraDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
}
