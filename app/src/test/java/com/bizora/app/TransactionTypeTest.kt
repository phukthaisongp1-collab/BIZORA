package com.bizora.app

import com.bizora.app.data.local.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionTypeTest {

    @Test
    fun transactionTypesExposeStableNamesForPersistence() {
        assertEquals("INCOME", TransactionType.INCOME.name)
        assertEquals("EXPENSE", TransactionType.EXPENSE.name)
    }
}
