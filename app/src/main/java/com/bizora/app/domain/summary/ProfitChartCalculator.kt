package com.bizora.app.domain.summary
import com.bizora.app.data.local.TransactionEntity
import com.bizora.app.data.local.TransactionType
import java.time.LocalDate
enum class ProfitChartRange(val displayName: String) { DAY("วันนี้"), WEEK("7 วัน"), MONTH("30 วัน"), SIX_MONTHS("6 เดือน"), YEAR("1 ปี"), ALL("ทั้งหมด"), CUSTOM("กำหนดเอง") }
data class ProfitChartPoint(val date: LocalDate, val incomeSatang: Long, val expenseSatang: Long, val netProfitSatang: Long)
object ProfitChartCalculator {
    fun calculate(records: List<TransactionEntity>, range: ProfitChartRange, today: LocalDate, customStart: LocalDate = today, customEnd: LocalDate = today): List<ProfitChartPoint> {
        val start = when (range) {
            ProfitChartRange.DAY -> today
            ProfitChartRange.WEEK -> today.minusDays(6)
            ProfitChartRange.MONTH -> today.minusDays(29)
            ProfitChartRange.SIX_MONTHS -> today.minusMonths(6)
            ProfitChartRange.YEAR -> today.minusYears(1)
            ProfitChartRange.ALL -> records.minOfOrNull { LocalDate.ofEpochDay(it.transactionDate) } ?: today
            ProfitChartRange.CUSTOM -> customStart
        }
        val end = when (range) {
            ProfitChartRange.CUSTOM -> customEnd
            ProfitChartRange.ALL -> records.maxOfOrNull { LocalDate.ofEpochDay(it.transactionDate) }?.let { maxOf(today, it) } ?: today
            else -> today
        }
        require(!end.isBefore(start)) { "Chart end date must not be before start date." }
        val totalsByDay = HashMap<Long, LongArray>()
        records.asSequence().filter { it.transactionDate >= start.toEpochDay() && it.transactionDate <= end.toEpochDay() }.forEach { record ->
            val totals = totalsByDay.getOrPut(record.transactionDate) { LongArray(3) }
            when (record.type) {
                TransactionType.INCOME -> totals[0] = Math.addExact(totals[0], record.amountSatang)
                TransactionType.COST_OF_GOODS -> totals[1] = Math.addExact(totals[1], record.amountSatang)
                TransactionType.EXPENSE -> totals[2] = Math.addExact(totals[2], record.amountSatang)
            }
        }
        val points = ArrayList<ProfitChartPoint>()
        var date = start
        while (!date.isAfter(end)) {
            val amounts = totalsByDay[date.toEpochDay()] ?: LongArray(3)
            val expense = Math.addExact(amounts[1], amounts[2])
            points += ProfitChartPoint(date, amounts[0], expense, Math.subtractExact(amounts[0], expense))
            date = date.plusDays(1)
        }
        return points
    }
}
