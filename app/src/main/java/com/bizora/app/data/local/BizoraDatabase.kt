package com.bizora.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [TransactionEntity::class, ExpenseItemEntity::class],
    version = 2,
    exportSchema = true
)
@TypeConverters(TransactionTypeConverters::class)
abstract class BizoraDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun expenseItemDao(): ExpenseItemDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS expense_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        normalizedName TEXT NOT NULL,
                        entryMode TEXT NOT NULL,
                        isActive INTEGER NOT NULL,
                        usageCount INTEGER NOT NULL,
                        lastUsedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_expense_items_normalizedName ON expense_items(normalizedName)"
                )
                database.execSQL("ALTER TABLE transactions ADD COLUMN expenseItemId INTEGER")
                database.execSQL("ALTER TABLE transactions ADD COLUMN quantityKg INTEGER")
                database.execSQL(
                    """
                    INSERT OR IGNORE INTO expense_items
                        (name, normalizedName, entryMode, isActive, usageCount, lastUsedAt)
                    SELECT
                        TRIM(description),
                        LOWER(TRIM(description)),
                        'AMOUNT_ONLY',
                        1,
                        COUNT(*),
                        MAX(createdAt)
                    FROM transactions
                    WHERE type = 'EXPENSE' AND TRIM(description) <> ''
                    GROUP BY LOWER(TRIM(description))
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    UPDATE transactions
                    SET expenseItemId = (
                        SELECT expense_items.id
                        FROM expense_items
                        WHERE expense_items.normalizedName = LOWER(TRIM(transactions.description))
                        LIMIT 1
                    )
                    WHERE type = 'EXPENSE'
                    """.trimIndent()
                )
            }
        }
    }
}
