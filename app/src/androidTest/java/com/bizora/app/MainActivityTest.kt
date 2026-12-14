package com.bizora.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bizora.app.data.local.TransactionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appDisplaysIncomeAndExpenseEntryActions() {
        composeRule.onNodeWithText("BIZORA").assertIsDisplayed()
        composeRule.onNodeWithTag("add_income").assertIsDisplayed()
        composeRule.onNodeWithTag("add_expense").assertIsDisplayed()
    }

    @Test
    fun savesIncomeTransactionFromEntryScreen() {
        val dao = (composeRule.activity.application as BizoraApplication)
            .database.transactionDao()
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
        val dao = (composeRule.activity.application as BizoraApplication)
            .database.transactionDao()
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
        val dao = (composeRule.activity.application as BizoraApplication)
            .database.transactionDao()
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
}
