package com.bizora.app

import com.bizora.app.domain.time.BusinessDateProvider
import com.bizora.app.domain.validation.TransactionInputField
import com.bizora.app.domain.validation.TransactionInputValidator
import com.bizora.app.domain.validation.TransactionValidationResult
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionInputValidatorTest {

    @Test
    fun parsesWholeAndDecimalBahtExactly() {
        assertEquals(12500L, TransactionInputValidator.parseAmountToSatang("125"))
        assertEquals(12550L, TransactionInputValidator.parseAmountToSatang("125.5"))
        assertEquals(12505L, TransactionInputValidator.parseAmountToSatang("125.05"))
        assertEquals(1L, TransactionInputValidator.parseAmountToSatang("0.01"))
    }

    @Test
    fun rejectsZeroNegativeMalformedAndExcessPrecision() {
        listOf("0", "0.00", "-1", "+1", "1.001", "abc", "1,000", "1e2", "").forEach {
            assertNull("Expected rejection for $it", TransactionInputValidator.parseAmountToSatang(it))
        }
    }

    @Test
    fun rejectsLongOverflow() {
        assertNull(TransactionInputValidator.parseAmountToSatang("92233720368547758.08"))
    }

    @Test
    fun trimsDescriptionAndNormalizesBlankNote() {
        val result = TransactionInputValidator.validate("10.25", "  ขายน้ำ  ", "   ")
        assertTrue(result is TransactionValidationResult.Valid)
        result as TransactionValidationResult.Valid
        assertEquals(1025L, result.amountSatang)
        assertEquals("ขายน้ำ", result.description)
        assertNull(result.note)
    }

    @Test
    fun requiresDescription() {
        val result = TransactionInputValidator.validate("10", "   ", "")
        assertTrue(result is TransactionValidationResult.Invalid)
        assertEquals(
            TransactionInputField.DESCRIPTION,
            (result as TransactionValidationResult.Invalid).field
        )
    }

    @Test
    fun reportsInvalidAmount() {
        val result = TransactionInputValidator.validate("0", "Item", "")
        assertTrue(result is TransactionValidationResult.Invalid)
        assertEquals(
            TransactionInputField.AMOUNT,
            (result as TransactionValidationResult.Invalid).field
        )
    }

    @Test
    fun businessDateUsesBangkokCalendarBoundary() {
        val beforeBangkokMidnight = Clock.fixed(
            Instant.parse("2026-12-14T16:59:59Z"),
            ZoneOffset.UTC
        )
        val afterBangkokMidnight = Clock.fixed(
            Instant.parse("2026-12-14T17:00:00Z"),
            ZoneOffset.UTC
        )

        assertEquals(LocalDate.of(2026, 12, 14), BusinessDateProvider.today(beforeBangkokMidnight))
        assertEquals(LocalDate.of(2026, 12, 15), BusinessDateProvider.today(afterBangkokMidnight))
    }
}
