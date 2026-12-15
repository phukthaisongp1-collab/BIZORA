package com.bizora.app.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bizora.app.data.repository.RoomTransactionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BizoraDatabaseTest {

    private lateinit var database: BizoraDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            BizoraDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun transactionDaoSupportsCrudOrderingAndDateRanges() = runBlocking {
        val dao = database.transactionDao()
        val firstId = dao.insert(transaction(date = 100, description = "First"))
        val secondId = dao.insert(transaction(date = 100, description = "Second"))
        val thirdId = dao.insert(transaction(date = 101, description = "Third"))

        assertEquals(3, dao.count())
        val history = dao.observeHistory().first()
        assertEquals(listOf(thirdId, secondId, firstId), history.map { it.id })
        assertEquals(listOf(secondId, firstId), dao.findInDateRange(100, 101).map { it.id })

        val firstRecord = dao.findById(firstId)
        assertNotNull(firstRecord)
        dao.update(firstRecord!!.copy(amountSatang = 2500))
        assertEquals(2500L, dao.findById(firstId)?.amountSatang)

        dao.delete(dao.findById(firstId)!!)
        assertNull(dao.findById(firstId))
        assertEquals(2, dao.count())
    }

    @Test
    fun repositoryPersistsIncomeAndExpenseWithNormalizedFields() = runBlocking {
        var clockValue = 1_900_000_000_000L
        val repository = RoomTransactionRepository(database.transactionDao()) { clockValue++ }

        val incomeId = repository.save(
            TransactionType.INCOME, 12_550, 20_000, "  Sale  ", "  Cash  "
        )
        val expenseId = repository.save(
            TransactionType.EXPENSE, 4_500, 20_001, "Operating expense", "   "
        )
        val costId = repository.save(
            TransactionType.COST_OF_GOODS, 2_500, 20_002, "Cost of goods", null
        )
        val income = database.transactionDao().findById(incomeId)
        val expense = database.transactionDao().findById(expenseId)
        val cost = database.transactionDao().findById(costId)

        assertEquals(TransactionType.INCOME, income?.type)
        assertEquals(12_550L, income?.amountSatang)
        assertEquals("Sale", income?.description)
        assertEquals("Cash", income?.note)
        assertEquals(1_900_000_000_000L, income?.createdAt)
        assertEquals(income?.createdAt, income?.updatedAt)
        assertEquals(TransactionType.EXPENSE, expense?.type)
        assertEquals(4_500L, expense?.amountSatang)
        assertEquals("Operating expense", expense?.description)
        assertNull(expense?.note)
        assertEquals(TransactionType.COST_OF_GOODS, cost?.type)
        assertEquals(2_500L, cost?.amountSatang)
        assertEquals("Cost of goods", cost?.description)
    }

    @Test
    fun repositoryUpdatePreservesCreationTimeAndAdvancesUpdateTime() = runBlocking {
        val dao = database.transactionDao()
        var clockValue = 1_900_000_000_000L
        val repository = RoomTransactionRepository(dao) { clockValue }
        val id = repository.save(
            TransactionType.INCOME, 1000, 20_000, "Original", "note"
        )
        val original = dao.findById(id)!!
        clockValue = original.updatedAt
        val updated = repository.update(
            id, TransactionType.EXPENSE, 2_500, 20_001, "  Revised  ", "  "
        )
        val result = dao.findById(id)

        assertTrue(updated)
        assertEquals(original.createdAt, result?.createdAt)
        assertEquals(original.updatedAt + 1L, result?.updatedAt)
        assertEquals(TransactionType.EXPENSE, result?.type)
        assertEquals(2_500L, result?.amountSatang)
        assertEquals(20_001L, result?.transactionDate)
        assertEquals("Revised", result?.description)
        assertNull(result?.note)
    }

    @Test
    fun repositoryReturnsFalseForMissingUpdateAndDelete() = runBlocking {
        val repository = RoomTransactionRepository(database.transactionDao())
        assertFalse(repository.update(99, TransactionType.INCOME, 100, 1, "Missing", null))
        assertFalse(repository.delete(99))
    }

    @Test
    fun repositoryDeletePermanentlyRemovesRecord() = runBlocking {
        val repository = RoomTransactionRepository(database.transactionDao())
        val id = repository.save(TransactionType.EXPENSE, 100, 1, "Remove", null)
        assertTrue(repository.delete(id))
        assertNull(repository.findById(id))
        assertFalse(repository.delete(id))
    }

    @Test
    fun persistedTransactionsSurviveDatabaseReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "bizora-persistence-test.db"
        context.deleteDatabase(databaseName)

        val firstDatabase = Room.databaseBuilder(
            context, BizoraDatabase::class.java, databaseName
        ).allowMainThreadQueries().build()

        val insertedIds = try {
            val dao = firstDatabase.transactionDao()
            val incomeId = dao.insert(transaction(date = 200, description = "Persistent income"))
            val costId = dao.insert(
                TransactionEntity(
                    type = TransactionType.COST_OF_GOODS,
                    amountSatang = 2_500,
                    transactionDate = 201,
                    description = "Persistent cost of goods",
                    createdAt = 1_800_000_000_000,
                    updatedAt = 1_800_000_000_000
                )
            )
            incomeId to costId
        } finally {
            firstDatabase.close()
        }

        val reopenedDatabase = Room.databaseBuilder(
            context, BizoraDatabase::class.java, databaseName
        ).allowMainThreadQueries().build()

        try {
            val persistedIncome = reopenedDatabase.transactionDao().findById(insertedIds.first)
            val persistedCost = reopenedDatabase.transactionDao().findById(insertedIds.second)
            assertNotNull(persistedIncome)
            assertEquals("Persistent income", persistedIncome?.description)
            assertEquals(TransactionType.COST_OF_GOODS, persistedCost?.type)
            assertEquals("Persistent cost of goods", persistedCost?.description)
        } finally {
            reopenedDatabase.close()
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun expenseCatalogSupportsRenameDeactivateAndMergeWithoutLosingTransactions() = runBlocking {
        val dao = database.expenseItemDao()
        val sourceId = dao.insert(
            ExpenseItemEntity(
                name = "Corn",
                normalizedName = ExpenseItemEntity.normalizeName("Corn"),
                entryMode = ExpenseItemEntity.MODE_QUANTITY_KG,
                usageCount = 2
            )
        )
        val targetId = dao.insert(
            ExpenseItemEntity(
                name = "Maize",
                normalizedName = ExpenseItemEntity.normalizeName("Maize"),
                entryMode = ExpenseItemEntity.MODE_AMOUNT_ONLY,
                usageCount = 3
            )
        )
        val transactionId = database.transactionDao().insert(
            TransactionEntity(
                type = TransactionType.EXPENSE,
                amountSatang = 25_000,
                transactionDate = 10,
                description = "Corn",
                createdAt = 100,
                updatedAt = 100,
                expenseItemId = sourceId,
                quantityKg = 10
            )
        )

        dao.rename(sourceId, "Sweet corn", ExpenseItemEntity.normalizeName("Sweet corn"))
        dao.renameHistoricalDescriptions(sourceId, "Sweet corn")
        assertEquals("Sweet corn", database.transactionDao().findById(transactionId)?.description)

        dao.moveTransactions(sourceId, targetId, "Maize")
        dao.combineUsage(sourceId, targetId)
        dao.deleteById(sourceId)

        val merged = database.transactionDao().findById(transactionId)
        assertEquals(targetId, merged?.expenseItemId)
        assertEquals("Maize", merged?.description)
        assertEquals(10L, merged?.quantityKg)
        assertEquals(5L, dao.findById(targetId)?.usageCount)

        dao.deactivate(targetId)
        assertFalse(dao.findById(targetId)!!.isActive)
        assertNotNull(database.transactionDao().findById(transactionId))
    }

    @Test
    fun migrationFromVersionOnePreservesTransactionsAndCreatesExpenseCatalog() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val databaseName = "bizora-v1-migration-test.db"
        context.deleteDatabase(databaseName)
        val databaseFile = context.getDatabasePath(databaseName)
        databaseFile.parentFile?.mkdirs()

        val legacyDatabase = SQLiteDatabase.openOrCreateDatabase(databaseFile, null)
        legacyDatabase.execSQL(
            """
            CREATE TABLE transactions (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                type TEXT NOT NULL,
                amountSatang INTEGER NOT NULL,
                transactionDate INTEGER NOT NULL,
                description TEXT NOT NULL,
                note TEXT,
                createdAt INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        legacyDatabase.execSQL(
            """
            INSERT INTO transactions
                (id, type, amountSatang, transactionDate, description, note, createdAt, updatedAt)
            VALUES (7, 'EXPENSE', 12500, 20000, 'ข้าวโพด', NULL, 1000, 1000)
            """.trimIndent()
        )
        legacyDatabase.version = 1
        legacyDatabase.close()

        val migratedDatabase = Room.databaseBuilder(
            context, BizoraDatabase::class.java, databaseName
        ).addMigrations(BizoraDatabase.MIGRATION_1_2).allowMainThreadQueries().build()

        try {
            val record = migratedDatabase.transactionDao().findById(7)
            val catalog = migratedDatabase.expenseItemDao().observeAll().first()
            assertNotNull(record)
            assertEquals("ข้าวโพด", record?.description)
            assertEquals(12_500L, record?.amountSatang)
            assertEquals(1, catalog.size)
            assertEquals("ข้าวโพด", catalog.single().name)
            assertEquals(ExpenseItemEntity.MODE_AMOUNT_ONLY, catalog.single().entryMode)
            assertEquals(catalog.single().id, record?.expenseItemId)
            assertNull(record?.quantityKg)
        } finally {
            migratedDatabase.close()
            context.deleteDatabase(databaseName)
        }
    }

    private fun transaction(date: Long, description: String): TransactionEntity =
        TransactionEntity(
            type = TransactionType.INCOME,
            amountSatang = 12550,
            transactionDate = date,
            description = description,
            createdAt = 1_800_000_000_000,
            updatedAt = 1_800_000_000_000
        )
}
