package com.bizora.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bizora.app.data.local.TransactionType
import com.bizora.app.data.repository.RoomTransactionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val dao
        get() = (composeRule.activity.application as BizoraApplication).database.transactionDao()

    @Test
    fun appDisplaysIncomeExpenseAndHistoryActions() {
        composeRule.onNodeWithText("BIZORA").assertIsDisplayed()
        composeRule.onNodeWithTag("add_income").assertIsDisplayed()
        composeRule.onNodeWithTag("add_expense").assertIsDisplayed()
        composeRule.onNodeWithTag("open_history").assertIsDisplayed()
    }

    @Test
    fun savesIncomeTransactionFromEntryScreen() {
        val initialCount = runBlocking { dao.count() }

        composeRule.onNodeWithTag("add_income").performClick()
        composeRule.onNodeWithTag("amount_input").performTextInput("125.50")
        composeRule.onNodeWithTag("description_input").performTextInput("UI income test")
        composeRule.onNodeWithTag("save_transaction").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("บันทึกรายรับเรียบร้อยแล้ว")
                .fetchSemanticsNodes().isNotEmpty()
        }

        val history = runBlocking { dao.observeHistory().first() }
        assertEquals(initialCount + 1, runBlocking { dao.count() })
        assertEquals(TransactionType.INCOME, history.first().type)
        assertEquals(12_550L, history.first().amountSatang)
        assertEquals("UI income test", history.first().description)
    }

    @Test
    fun savesExpenseTransactionFromEntryScreen() {
        val initialCount = runBlocking { dao.count() }

        composeRule.onNodeWithTag("add_expense").performClick()
        composeRule.onNodeWithTag("amount_input").performTextInput("45")
        composeRule.onNodeWithTag("description_input").performTextInput("UI expense test")
        composeRule.onNodeWithTag("save_transaction").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("บันทึกรายจ่ายเรียบร้อยแล้ว")
                .fetchSemanticsNodes().isNotEmpty()
        }

        val history = runBlocking { dao.observeHistory().first() }
        assertEquals(initialCount + 1, runBlocking { dao.count() })
        assertEquals(TransactionType.EXPENSE, history.first().type)
        assertEquals(4_500L, history.first().amountSatang)
        assertEquals("UI expense test", history.first().description)
    }

    @Test
    fun invalidAmountDoesNotCreateTransaction() {
        val initialCount = runBlocking { dao.count() }

        composeRule.onNodeWithTag("add_income").performClick()
        composeRule.onNodeWithTag("amount_input").performTextInput("0")
        composeRule.onNodeWithTag("description_input").performTextInput("Invalid amount")
        composeRule.onNodeWithTag("save_transaction").performClick()

        composeRule.onNodeWithText(
            "กรุณากรอกจำนวนเงินที่มากกว่า 0 และมีทศนิยมไม่เกิน 2 ตำแหน่ง"
        ).assertIsDisplayed()
        assertEquals(initialCount, runBlocking { dao.count() })
    }

    @Test
    fun historyShowsSavedRecordAndNewestFirst() {
        val repository = RoomTransactionRepository(dao)
        val olderId = runBlocking {
            repository.save(TransactionType.INCOME, 1000, 20_000, "History older", null)
        }
        val newerId = runBlocking {
            repository.save(TransactionType.EXPENSE, 2500, 20_001, "History newer", null)
        }

        composeRule.onNodeWithTag("open_history").performClick()
        composeRule.onNodeWithTag("history_item_$newerId").assertIsDisplayed()
        composeRule.onNodeWithTag("history_item_$olderId").assertIsDisplayed()
        composeRule.onNodeWithText("History newer").assertIsDisplayed()
        composeRule.onNodeWithText("History older").assertIsDisplayed()

        val displayedIds = runBlocking { dao.observeHistory().first().map { it.id } }
        assertTrue(displayedIds.indexOf(newerId) < displayedIds.indexOf(olderId))
    }

    @Test
    fun editingRecordPreservesCreatedAtAndRefreshesHistory() {
        val repository = RoomTransactionRepository(dao) { 2_000_000_000_000L }
        val id = runBlocking {
            repository.save(TransactionType.INCOME, 1500, 20_000, "Before edit", "old note")
        }
        val original = runBlocking { dao.findById(id) }!!

        composeRule.onNodeWithTag("open_history").performClick()
        composeRule.onNodeWithTag("history_item_$id").performClick()
        composeRule.onNodeWithTag("amount_input").performTextClearance()
        composeRule.onNodeWithTag("amount_input").performTextInput("99.25")
        composeRule.onNodeWithTag("description_input").performTextClearance()
        composeRule.onNodeWithTag("description_input").performTextInput("After edit")
        composeRule.onNodeWithTag("save_transaction").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("แก้ไขรายการเรียบร้อยแล้ว")
                .fetchSemanticsNodes().isNotEmpty()
        }

        val updated = runBlocking { dao.findById(id) }
        assertNotNull(updated)
        assertEquals(original.createdAt, updated?.createdAt)
        assertTrue((updated?.updatedAt ?: 0L) > original.updatedAt)
        assertEquals(9_925L, updated?.amountSatang)
        assertEquals("After edit", updated?.description)
        composeRule.onNodeWithText("After edit").assertIsDisplayed()
    }

    @Test
    fun deleteRequiresConfirmationAndRemovesRecord() {
        val id = runBlocking {
            RoomTransactionRepository(dao).save(
                TransactionType.EXPENSE, 5000, 20_000, "Delete confirmation test", null
            )
        }

        composeRule.onNodeWithTag("open_history").performClick()
        composeRule.onNodeWithTag("history_item_$id").performClick()
        composeRule.onNodeWithTag("delete_transaction").performClick()
        composeRule.onNodeWithText("ยืนยันการลบรายการ").assertIsDisplayed()
        composeRule.onNodeWithTag("cancel_delete").performClick()
        assertNotNull(runBlocking { dao.findById(id) })

        composeRule.onNodeWithTag("delete_transaction").performClick()
        composeRule.onNodeWithTag("confirm_delete").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runBlocking { dao.findById(id) == null }
        }
        composeRule.onNodeWithText("ลบรายการเรียบร้อยแล้ว").assertIsDisplayed()
        assertNull(runBlocking { dao.findById(id) })
    }

    @Test
    fun historyDisplaysEmptyStateWhenDatabaseHasNoRecords() {
        runBlocking {
            dao.observeHistory().first().forEach { dao.delete(it) }
        }

        composeRule.onNodeWithTag("open_history").performClick()
        composeRule.onNodeWithTag("history_empty").assertIsDisplayed()
    }
}
