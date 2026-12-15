package com.bizora.app.domain.summary
import com.bizora.app.data.local.TransactionEntity
import com.bizora.app.data.local.TransactionType
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
class ProfitChartCalculatorTest {
    @Test fun calculatesIncomeCombinedExpensesAndNetProfitPerDay() {
        val date = LocalDate.of(2026, 12, 16)
        val rows = listOf(tx(TransactionType.INCOME, 10_000, date), tx(TransactionType.COST_OF_GOODS, 3_000, date), tx(TransactionType.EXPENSE, 2_000, date))
        val point = ProfitChartCalculator.calculate(rows, ProfitChartRange.DAY, date).single()
        assertEquals(10_000L, point.incomeSatang); assertEquals(5_000L, point.expenseSatang); assertEquals(5_000L, point.netProfitSatang)
    }
    @Test fun negativeDailyProfitIsPreserved() {
        val date = LocalDate.of(2026, 12, 16)
        val rows = listOf(tx(TransactionType.INCOME, 1_000, date), tx(TransactionType.COST_OF_GOODS, 1_500, date), tx(TransactionType.EXPENSE, 1_000, date))
        assertEquals(-1_500L, ProfitChartCalculator.calculate(rows, ProfitChartRange.DAY, date).single().netProfitSatang)
    }
    @Test fun fillsMissingDatesWithZeroValues() {
        val today = LocalDate.of(2026, 12, 16)
        val points = ProfitChartCalculator.calculate(listOf(tx(TransactionType.INCOME, 100, today)), ProfitChartRange.WEEK, today)
        assertEquals(7, points.size); assertEquals(0L, points.first().incomeSatang); assertEquals(100L, points.last().incomeSatang)
    }
    @Test fun allRangeStartsAtFirstRecordedDateAndEndsToday() {
        val today = LocalDate.of(2026, 12, 16); val first = today.minusDays(40)
        val points = ProfitChartCalculator.calculate(listOf(tx(TransactionType.EXPENSE, 500, first)), ProfitChartRange.ALL, today)
        assertEquals(41, points.size); assertEquals(first, points.first().date); assertEquals(today, points.last().date)
    }
    @Test fun allRangeIncludesFutureDatedLatestRecord() {
        val today = LocalDate.of(2026, 12, 16)
        val future = today.plusDays(2)
        val rows = listOf(tx(TransactionType.INCOME, 100, today.minusDays(1)), tx(TransactionType.EXPENSE, 50, future))
        val points = ProfitChartCalculator.calculate(rows, ProfitChartRange.ALL, today)
        assertEquals(future, points.last().date)
        assertEquals(50L, points.last().expenseSatang)
    }
    @Test fun customRangeIsInclusiveAndRejectsReversedDates() {
        val today = LocalDate.of(2026, 12, 16); val start = today.minusDays(2)
        assertEquals(3, ProfitChartCalculator.calculate(emptyList(), ProfitChartRange.CUSTOM, today, start, today).size)
        assertThrows(IllegalArgumentException::class.java) { ProfitChartCalculator.calculate(emptyList(), ProfitChartRange.CUSTOM, today, today, start) }
    }
    private fun tx(type: TransactionType, amount: Long, date: LocalDate) = TransactionEntity(type = type, amountSatang = amount, transactionDate = date.toEpochDay(), description = "Chart test", createdAt = 1_800_000_000_000L, updatedAt = 1_800_000_000_000L)
}
