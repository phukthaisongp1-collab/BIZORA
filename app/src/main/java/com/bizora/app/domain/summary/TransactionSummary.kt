package com.bizora.app.domain.summary

import com.bizora.app.data.local.TransactionEntity
import com.bizora.app.data.local.TransactionType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

enum class SummaryPeriod(val displayName: String) {
    DAILY("รายวัน"),
    WEEKLY("รายสัปดาห์"),
    MONTHLY("รายเดือน"),
    THREE_MONTHS("3 เดือน"),
    YEARLY("รายปี")
}

data class DateRange(
    val startInclusive: Long,
    val endExclusive: Long
) {
    init {
        require(startInclusive < endExclusive) { "Date range must not be empty." }
    }

    fun contains(epochDay: Long): Boolean =
        epochDay >= startInclusive && epochDay < endExclusive
}

data class TransactionTotals(
    val incomeSatang: Long,
    val costOfGoodsSatang: Long,
    val operatingExpenseSatang: Long,
    val totalExpenseSatang: Long,
    val netProfitSatang: Long
) {
    companion object {
        val ZERO = TransactionTotals(0L, 0L, 0L, 0L, 0L)
    }
}

data class SummaryBucket(
    val label: String,
    val range: DateRange,
    val totals: TransactionTotals
)

object SummaryPeriodFactory {

    fun range(period: SummaryPeriod, selectedDate: LocalDate): DateRange {
        val start = when (period) {
            SummaryPeriod.DAILY -> selectedDate
            SummaryPeriod.WEEKLY -> selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            SummaryPeriod.MONTHLY -> selectedDate.withDayOfMonth(1)
            SummaryPeriod.THREE_MONTHS -> selectedDate.withDayOfMonth(1).minusMonths(2)
            SummaryPeriod.YEARLY -> selectedDate.withDayOfYear(1)
        }
        val end = when (period) {
            SummaryPeriod.DAILY -> start.plusDays(1)
            SummaryPeriod.WEEKLY -> start.plusWeeks(1)
            SummaryPeriod.MONTHLY -> start.plusMonths(1)
            SummaryPeriod.THREE_MONTHS -> start.plusMonths(3)
            SummaryPeriod.YEARLY -> start.plusYears(1)
        }
        return DateRange(start.toEpochDay(), end.toEpochDay())
    }

    fun buckets(
        period: SummaryPeriod,
        selectedDate: LocalDate
    ): List<Pair<String, DateRange>> {
        val overall = range(period, selectedDate)
        val start = LocalDate.ofEpochDay(overall.startInclusive)
        return when (period) {
            SummaryPeriod.DAILY -> listOf(
                start.toString() to overall
            )
            SummaryPeriod.WEEKLY -> (0L..6L).map { offset ->
                val day = start.plusDays(offset)
                day.dayOfWeek.name.take(3) to DateRange(day.toEpochDay(), day.plusDays(1).toEpochDay())
            }
            SummaryPeriod.MONTHLY -> (0 until start.lengthOfMonth()).map { offset ->
                val day = start.plusDays(offset.toLong())
                day.dayOfMonth.toString() to DateRange(day.toEpochDay(), day.plusDays(1).toEpochDay())
            }
            SummaryPeriod.THREE_MONTHS -> (0L..2L).map { offset ->
                val month = start.plusMonths(offset)
                month.toString().take(7) to DateRange(month.toEpochDay(), month.plusMonths(1).toEpochDay())
            }
            SummaryPeriod.YEARLY -> (0L..11L).map { offset ->
                val month = start.plusMonths(offset)
                month.month.name.take(3) to DateRange(month.toEpochDay(), month.plusMonths(1).toEpochDay())
            }
        }
    }
}

object TransactionSummaryCalculator {

    fun calculate(
        transactions: List<TransactionEntity>,
        range: DateRange
    ): TransactionTotals {
        var income = 0L
        var costOfGoods = 0L
        var operatingExpense = 0L

        transactions.asSequence()
            .filter { range.contains(it.transactionDate) }
            .forEach { transaction ->
                when (transaction.type) {
                    TransactionType.INCOME -> income = Math.addExact(income, transaction.amountSatang)
                    TransactionType.EXPENSE -> operatingExpense = Math.addExact(operatingExpense, transaction.amountSatang)
                    TransactionType.COST_OF_GOODS -> costOfGoods = Math.addExact(costOfGoods, transaction.amountSatang)
                }
            }

        val totalExpense = Math.addExact(costOfGoods, operatingExpense)
        return TransactionTotals(
            incomeSatang = income,
            totalExpenseSatang = totalExpense,
            netProfitSatang = Math.subtractExact(income, totalExpense),
            costOfGoodsSatang = costOfGoods,
            operatingExpenseSatang = operatingExpense
        )
    }

    fun buckets(
        transactions: List<TransactionEntity>,
        period: SummaryPeriod,
        selectedDate: LocalDate
    ): List<SummaryBucket> =
        SummaryPeriodFactory.buckets(period, selectedDate).map { (label, range) ->
            SummaryBucket(
                label = label,
                range = range,
                totals = calculate(transactions, range)
            )
        }
}
