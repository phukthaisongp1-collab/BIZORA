package com.bizora.app

import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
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
import com.bizora.app.domain.time.BusinessDateProvider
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

    private val expenseItemDao
        get() = (composeRule.activity.application as BizoraApplication).database.expenseItemDao()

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
        composeRule.onNodeWithTag("description_input").assertDoesNotExist()
        composeRule.onNodeWithTag("note_input").assertDoesNotExist()
        composeRule.onNodeWithTag("select_date").assertDoesNotExist()
        composeRule.onNodeWithTag("amount_input").performTextInput("125.50")
        composeRule.onNodeWithTag("save_transaction").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("บันทึกรายรับเรียบร้อยแล้ว")
                .fetchSemanticsNodes().isNotEmpty()
        }

        val history = runBlocking { dao.observeHistory().first() }
        assertEquals(initialCount + 1, runBlocking { dao.count() })
        assertEquals(TransactionType.INCOME, history.first().type)
        assertEquals(12_550L, history.first().amountSatang)
        assertEquals("รายรับ", history.first().description)
    }

    @Test
    fun savesExpenseTransactionFromEntryScreen() {
        val initialCount = runBlocking { dao.count() }

        composeRule.onNodeWithTag("add_expense").performClick()
        composeRule.onNodeWithText("＋ เพิ่มรายการใหม่").performClick()
        composeRule.onNodeWithTag("new_expense_item_name").performTextInput("UI expense test")
        composeRule.onNodeWithTag("new_expense_item_save").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runBlocking { expenseItemDao.observeAll().first().any { it.name == "UI expense test" } }
        }
        val expenseItemId = runBlocking { expenseItemDao.observeAll().first().first { it.name == "UI expense test" }.id }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("expense_item_$expenseItemId").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("expense_item_$expenseItemId").performClick()
        composeRule.onNodeWithTag("amount_input").performTextInput("45")
        composeRule.onNodeWithTag("save_transaction").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("บันทึกค่าใช้จ่ายเรียบร้อยแล้ว")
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
        composeRule.onNodeWithTag("save_transaction").performClick()

        composeRule.onNodeWithText(
            "กรุณากรอกจำนวนเงินที่มากกว่า 0 และมีทศนิยมไม่เกิน 2 ตำแหน่ง"
        ).assertIsDisplayed()
        assertEquals(initialCount, runBlocking { dao.count() })
    }

    @Test
    fun quantityExpenseAcceptsWholeKilogramsAndCalculatesUnitPrice() {
        composeRule.onNodeWithTag("add_expense").performClick()
        composeRule.onNodeWithText("＋ เพิ่มรายการใหม่").performClick()
        composeRule.onNodeWithTag("new_expense_item_name").performTextInput("Corn kg test")
        composeRule.onNodeWithTag("new_expense_mode_quantity").performClick()
        composeRule.onNodeWithTag("new_expense_item_save").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            runBlocking { expenseItemDao.observeAll().first().any { it.name == "Corn kg test" } }
        }
        val itemId = runBlocking { expenseItemDao.observeAll().first().first { it.name == "Corn kg test" }.id }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("expense_item_$itemId").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("expense_item_$itemId").performClick()
        composeRule.onNodeWithTag("quantity_kg_input").assertIsDisplayed()
        composeRule.onNodeWithTag("quantity_kg_input").performTextInput("1.5")
        composeRule.onNodeWithTag("amount_input").performTextInput("250")
        composeRule.onNodeWithTag("save_transaction").assertIsNotEnabled()
        composeRule.onNodeWithText("กรุณากรอกจำนวนกิโลกรัมเป็นจำนวนเต็มมากกว่า 0").assertIsDisplayed()
        composeRule.onNodeWithTag("quantity_kg_input").performTextClearance()
        composeRule.onNodeWithTag("quantity_kg_input").performTextInput("10")
        composeRule.onNodeWithText("ราคาเฉลี่ย 25.00 บาท/กก.").assertIsDisplayed()
        composeRule.onNodeWithTag("save_transaction").assertIsEnabled()
        composeRule.onNodeWithTag("save_transaction").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            runBlocking { dao.observeHistory().first().any { it.description == "Corn kg test" } }
        }
        val saved = runBlocking { dao.observeHistory().first().first { it.description == "Corn kg test" } }
        assertEquals(10L, saved.quantityKg)
        assertEquals(itemId, saved.expenseItemId)
        assertEquals(25_000L, saved.amountSatang)
    }

    @Test
    fun savesCostOfGoodsTransactionAsSeparateType() {
        val initialCount = runBlocking { dao.count() }
        composeRule.onNodeWithTag("add_cost_of_goods").performClick()
        composeRule.onNodeWithTag("amount_input").performTextInput("30.25")
        composeRule.onNodeWithTag("description_input").performTextInput("UI cost of goods test")
        composeRule.onNodeWithTag("save_transaction").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) { composeRule.onAllNodesWithText("บันทึกต้นทุนสินค้าเรียบร้อยแล้ว").fetchSemanticsNodes().isNotEmpty() }
        val saved = runBlocking { dao.observeHistory().first().first { it.description == "UI cost of goods test" } }
        assertEquals(initialCount + 1, runBlocking { dao.count() })
        assertEquals(TransactionType.COST_OF_GOODS, saved.type)
        assertEquals(3_025L, saved.amountSatang)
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
    @Test
    fun dashboardDisplaysProfitLineChartAndRangeControls() {
        val today = BusinessDateProvider.today()
        runBlocking {
            dao.observeHistory().first().forEach { dao.delete(it) }
            val repository = RoomTransactionRepository(dao)
            repository.save(TransactionType.INCOME, 12_345, today.toEpochDay(), "Dashboard income", null)
            repository.save(TransactionType.COST_OF_GOODS, 3_000, today.toEpochDay(), "Dashboard cost", null)
            repository.save(TransactionType.EXPENSE, 2_000, today.toEpochDay(), "Dashboard expense", null)
        }

        composeRule.onNodeWithTag("profit_line_chart").assertIsDisplayed()
        composeRule.onNodeWithText("กำไรสุทธิรายวัน").assertIsDisplayed()
        composeRule.onNodeWithTag("chart_range_menu").assertIsDisplayed()
        composeRule.onNodeWithTag("profit_chart_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("open_summary").assertIsDisplayed()
    }

    @Test
    fun threeMonthSummaryShowsMatchingTotalsAndChart() {
        val today = BusinessDateProvider.today()
        val firstMonthDate = today.withDayOfMonth(1).minusMonths(2)
        runBlocking {
            dao.observeHistory().first().forEach { dao.delete(it) }
            val repository = RoomTransactionRepository(dao)
            repository.save(
                TransactionType.INCOME, 10_000, firstMonthDate.toEpochDay(),
                "Three month income", null
            )
            repository.save(
                TransactionType.EXPENSE, 2_500, today.toEpochDay(),
                "Three month expense", null
            )
        }

        composeRule.onNodeWithTag("open_summary").performClick()
        composeRule.onNodeWithTag("period_THREE_MONTHS").performClick()
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithText("25.00 บาท").fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithText("75.00 บาท").assertIsDisplayed()
        composeRule.onNodeWithText("สรุปรายรับและค่าใช้จ่าย").assertIsDisplayed()
    }

    @Test
    fun summaryDisplaysEmptyStateForPeriodWithoutTransactions() {
        runBlocking {
            dao.observeHistory().first().forEach { dao.delete(it) }
        }

        composeRule.onNodeWithTag("open_summary").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("ยังไม่มีข้อมูลในช่วงเวลานี้")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("summary_empty").assertIsDisplayed()
    }

}
