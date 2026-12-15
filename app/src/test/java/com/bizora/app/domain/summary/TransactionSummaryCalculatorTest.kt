package com.bizora.app.domain.summary

import com.bizora.app.data.local.TransactionEntity
import com.bizora.app.data.local.TransactionType
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionSummaryCalculatorTest {

    @Test
    fun calculatesIncomeExpenseAndNetUsingSatang() {
        val records = listOf(
            transaction(TransactionType.INCOME, 12_550, LocalDate.of(2026, 12, 15)),
            transaction(TransactionType.INCOME, 2_000, LocalDate.of(2026, 12, 16)),
            transaction(TransactionType.EXPENSE, 3_000, LocalDate.of(2026, 12, 16)),
            transaction(TransactionType.COST_OF_GOODS, 1_500, LocalDate.of(2026, 12, 16))
        )

        val totals = TransactionSummaryCalculator.calculate(
            records,
            SummaryPeriodFactory.range(SummaryPeriod.WEEKLY, LocalDate.of(2026, 12, 16))
        )

        assertEquals(14_550L, totals.incomeSatang)
        assertEquals(4_500L, totals.totalExpenseSatang)
        assertEquals(1_500L, totals.costOfGoodsSatang)
        assertEquals(3_000L, totals.operatingExpenseSatang)
        assertEquals(10_050L, totals.netProfitSatang)
    }

    @Test
    fun emptyPeriodReturnsZeroTotalsAndEmptyValueBuckets() {
        val selectedDate = LocalDate.of(2026, 12, 15)
        val totals = TransactionSummaryCalculator.calculate(
            emptyList(),
            SummaryPeriodFactory.range(SummaryPeriod.MONTHLY, selectedDate)
        )

        assertEquals(TransactionTotals.ZERO, totals)
        assertEquals(31, TransactionSummaryCalculator.buckets(
            emptyList(), SummaryPeriod.MONTHLY, selectedDate
        ).size)
        assertTrue(TransactionSummaryCalculator.buckets(
            emptyList(), SummaryPeriod.MONTHLY, selectedDate
        ).all { it.totals == TransactionTotals.ZERO })
    }

    @Test
    fun negativeNetMovementIsPreserved() {
        val records = listOf(
            transaction(TransactionType.INCOME, 1_000, LocalDate.of(2026, 12, 15)),
            transaction(TransactionType.EXPENSE, 2_500, LocalDate.of(2026, 12, 15))
        )

        val totals = TransactionSummaryCalculator.calculate(
            records,
            SummaryPeriodFactory.range(SummaryPeriod.DAILY, LocalDate.of(2026, 12, 15))
        )

        assertEquals(-1_500L, totals.netProfitSatang)
    }

    @Test
    fun dailyRangeIncludesStartAndExcludesNextDay() {
        val selectedDate = LocalDate.of(2026, 12, 15)
        val records = listOf(
            transaction(TransactionType.INCOME, 100, selectedDate),
            transaction(TransactionType.INCOME, 200, selectedDate.plusDays(1))
        )

        val totals = TransactionSummaryCalculator.calculate(
            records,
            SummaryPeriodFactory.range(SummaryPeriod.DAILY, selectedDate)
        )

        assertEquals(100L, totals.incomeSatang)
    }

    @Test
    fun weeklyPeriodUsesIsoMondayThroughSundayAcrossYearBoundary() {
        val range = SummaryPeriodFactory.range(
            SummaryPeriod.WEEKLY,
            LocalDate.of(2026, 12, 31)
        )

        assertEquals(LocalDate.of(2026, 12, 28).toEpochDay(), range.startInclusive)
        assertEquals(LocalDate.of(2027, 1, 4).toEpochDay(), range.endExclusive)
        assertEquals(7, SummaryPeriodFactory.buckets(
            SummaryPeriod.WEEKLY, LocalDate.of(2026, 12, 31)
        ).size)
    }

    @Test
    fun threeMonthPeriodIncludesSelectedMonthAndTwoPreviousMonths() {
        val range = SummaryPeriodFactory.range(
            SummaryPeriod.THREE_MONTHS,
            LocalDate.of(2027, 1, 10)
        )

        assertEquals(LocalDate.of(2026, 11, 1).toEpochDay(), range.startInclusive)
        assertEquals(LocalDate.of(2027, 2, 1).toEpochDay(), range.endExclusive)
        assertEquals(3, SummaryPeriodFactory.buckets(
            SummaryPeriod.THREE_MONTHS, LocalDate.of(2027, 1, 10)
        ).size)
    }

    @Test
    fun monthlyAndYearlyRangesHandleLeapYear() {
        val leapDay = LocalDate.of(2024, 2, 29)
        val monthRange = SummaryPeriodFactory.range(SummaryPeriod.MONTHLY, leapDay)
        val yearRange = SummaryPeriodFactory.range(SummaryPeriod.YEARLY, leapDay)

        assertEquals(LocalDate.of(2024, 2, 1).toEpochDay(), monthRange.startInclusive)
        assertEquals(LocalDate.of(2024, 3, 1).toEpochDay(), monthRange.endExclusive)
        assertEquals(LocalDate.of(2024, 1, 1).toEpochDay(), yearRange.startInclusive)
        assertEquals(LocalDate.of(2025, 1, 1).toEpochDay(), yearRange.endExclusive)
        assertEquals(29, SummaryPeriodFactory.buckets(
            SummaryPeriod.MONTHLY, leapDay
        ).size)
        assertEquals(12, SummaryPeriodFactory.buckets(
            SummaryPeriod.YEARLY, leapDay
        ).size)
    }

    @Test
    fun bucketTotalsReconcileWithOverallPeriodTotals() {
        val selectedDate = LocalDate.of(2026, 12, 15)
        val records = listOf(
            transaction(TransactionType.INCOME, 1_000, LocalDate.of(2026, 11, 1)),
            transaction(TransactionType.EXPENSE, 200, LocalDate.of(2026, 12, 5)),
            transaction(TransactionType.INCOME, 3_000, LocalDate.of(2027, 1, 1)),
            transaction(TransactionType.INCOME, 8_000, LocalDate.of(2027, 2, 1))
        )
        val range = SummaryPeriodFactory.range(SummaryPeriod.THREE_MONTHS, selectedDate)
        val overall = TransactionSummaryCalculator.calculate(records, range)
        val buckets = TransactionSummaryCalculator.buckets(
            records, SummaryPeriod.THREE_MONTHS, selectedDate
        )

        assertEquals(overall.incomeSatang, buckets.sumOf { it.totals.incomeSatang })
        assertEquals(overall.totalExpenseSatang, buckets.sumOf { it.totals.totalExpenseSatang })
        assertEquals(overall.netProfitSatang, buckets.sumOf { it.totals.netProfitSatang })
    }

    @Test
    fun amountOverflowIsReportedInsteadOfWrapping() {
        val records = listOf(
            transaction(TransactionType.INCOME, Long.MAX_VALUE, LocalDate.of(2026, 12, 15)),
            transaction(TransactionType.INCOME, 1L, LocalDate.of(2026, 12, 15))
        )

        assertThrows(ArithmeticException::class.java) {
            TransactionSummaryCalculator.calculate(
                records,
                SummaryPeriodFactory.range(
                    SummaryPeriod.DAILY, LocalDate.of(2026, 12, 15)
                )
            )
        }
    }

    private fun transaction(
        type: TransactionType,
        amountSatang: Long,
        date: LocalDate
    ) = TransactionEntity(
        type = type,
        amountSatang = amountSatang,
        transactionDate = date.toEpochDay(),
        description = "Test transaction",
        createdAt = 1_800_000_000_000L,
        updatedAt = 1_800_000_000_000L
    )
}
