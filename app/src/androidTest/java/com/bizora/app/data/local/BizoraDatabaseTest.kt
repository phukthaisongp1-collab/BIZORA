package com.bizora.app.data.local

import android.content.Context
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
            TransactionType.EXPENSE, 4_500, 20_001, "Stock purchase", "   "
        )
        val income = database.transactionDao().findById(incomeId)
        val expense = database.transactionDao().findById(expenseId)

        assertEquals(TransactionType.INCOME, income?.type)
        assertEquals(12_550L, income?.amountSatang)
        assertEquals("Sale", income?.description)
        assertEquals("Cash", income?.note)
        assertEquals(1_900_000_000_000L, income?.createdAt)
        assertEquals(income?.createdAt, income?.updatedAt)
        assertEquals(TransactionType.EXPENSE, expense?.type)
        assertEquals(4_500L, expense?.amountSatang)
        assertEquals("Stock purchase", expense?.description)
        assertNull(expense?.note)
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

        val insertedId = try {
            firstDatabase.transactionDao().insert(
                transaction(date = 200, description = "Persistent record")
            )
        } finally {
            firstDatabase.close()
        }

        val reopenedDatabase = Room.databaseBuilder(
            context, BizoraDatabase::class.java, databaseName
        ).allowMainThreadQueries().build()

        try {
            val persistedRecord = reopenedDatabase.transactionDao().findById(insertedId)
            assertNotNull(persistedRecord)
            assertEquals("Persistent record", persistedRecord?.description)
        } finally {
            reopenedDatabase.close()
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
