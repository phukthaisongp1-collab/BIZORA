package com.bizora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bizora.app.data.local.ExpenseItemDao
import com.bizora.app.data.local.ExpenseItemEntity
import androidx.room.withTransaction
import com.bizora.app.data.local.TransactionEntity
import com.bizora.app.data.local.TransactionType
import com.bizora.app.data.repository.RoomTransactionRepository
import com.bizora.app.data.repository.TransactionRepository
import com.bizora.app.domain.summary.DateRange
import com.bizora.app.domain.summary.ProfitChartCalculator
import com.bizora.app.domain.summary.ProfitChartPoint
import com.bizora.app.domain.summary.ProfitChartRange
import com.bizora.app.domain.summary.SummaryBucket
import com.bizora.app.domain.summary.SummaryPeriod
import com.bizora.app.domain.summary.SummaryPeriodFactory
import com.bizora.app.domain.summary.TransactionSummaryCalculator
import com.bizora.app.domain.summary.TransactionTotals
import com.bizora.app.domain.time.BusinessDateProvider
import com.bizora.app.domain.validation.TransactionInputValidator
import com.bizora.app.domain.validation.TransactionValidationResult
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val transactionRepository: TransactionRepository by lazy {
        RoomTransactionRepository(
            (application as BizoraApplication).database.transactionDao()
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        setContent {
            BizoraTheme {
                Surface(
                    modifier = Modifier.fillMaxSize().safeDrawingPadding(),
                    color = BizoraBackground
                ) {
                    BizoraApp(repository = transactionRepository, database = (application as BizoraApplication).database)
                }
            }
        }
    }
}

private val BizoraPrimary = Color(0xFF176B55)
private val BizoraBackground = Color(0xFFF5F7F6)
private val BizoraSurface = Color(0xFFFFFFFF)
private val BizoraIncome = Color(0xFF16845B)
private val BizoraExpense = Color(0xFFD65353)
private val BizoraOutline = Color(0xFFE2E9E5)

@Composable
private fun BizoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = BizoraPrimary,
            onPrimary = Color.White,
            secondary = Color(0xFF4D7182),
            background = BizoraBackground,
            onBackground = Color(0xFF17231E),
            surface = BizoraSurface,
            onSurface = Color(0xFF17231E),
            surfaceVariant = Color(0xFFEDF2EF),
            onSurfaceVariant = Color(0xFF5D6B64),
            error = BizoraExpense
        ),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(28.dp)
        ),
        content = content
    )
}

private enum class AppScreen {
    HOME,
    ENTRY,
    HISTORY,
    EDIT,
    SUMMARY
}

@Composable
private fun BizoraApp(repository: TransactionRepository, database: com.bizora.app.data.local.BizoraDatabase) {
    val expenseItemDao = database.expenseItemDao()
    var screen by remember { mutableStateOf(AppScreen.HOME) }
    var selectedType by remember { mutableStateOf(TransactionType.INCOME) }
    var selectedRecord by remember { mutableStateOf<TransactionEntity?>(null) }
    var history by remember { mutableStateOf<List<TransactionEntity>>(emptyList()) }
    var expenseItems by remember { mutableStateOf<List<ExpenseItemEntity>>(emptyList()) }
    var historyLoading by remember { mutableStateOf(true) }
    var historyError by remember { mutableStateOf<String?>(null) }
    var actionError by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var selectedSummaryPeriod by remember { mutableStateOf(SummaryPeriod.MONTHLY) }
    var summaryAnchorDate by remember { mutableStateOf(BusinessDateProvider.today()) }
    val coroutineScope = rememberCoroutineScope()

    BackHandler(enabled = screen != AppScreen.HOME) {
        if (!isSaving && !isDeleting) {
            when (screen) {
                AppScreen.HOME -> Unit
                AppScreen.ENTRY -> screen = AppScreen.HOME
                AppScreen.HISTORY -> screen = AppScreen.HOME
                AppScreen.EDIT -> screen = AppScreen.HISTORY
                AppScreen.SUMMARY -> screen = AppScreen.HOME
            }
        }
    }
    val today = BusinessDateProvider.today()
    val todayTotals = remember(history, today) {
        runCatching {
            TransactionSummaryCalculator.calculate(
                history,
                SummaryPeriodFactory.range(SummaryPeriod.DAILY, today)
            )
        }
    }

    LaunchedEffect(expenseItemDao) {
        expenseItemDao.observeAll().collect { items -> expenseItems = items }
    }

    LaunchedEffect(repository) {
        try {
            repository.observeHistory().collect { records ->
                history = records
                historyLoading = false
                historyError = null
            }
        } catch (_: Exception) {
            historyLoading = false
            historyError = "ไม่สามารถโหลดข้อมูลได้ กรุณาลองอีกครั้ง"
        }
    }

    when (screen) {
        AppScreen.HOME -> HomeScreen(
            today = today,
            records = history,
            isLoading = historyLoading,
            errorMessage = historyError,
            statusMessage = statusMessage,
            onAddIncome = {
                selectedType = TransactionType.INCOME
                statusMessage = null
                actionError = null
                screen = AppScreen.ENTRY
            },
            onAddExpense = {
                selectedType = TransactionType.EXPENSE
                statusMessage = null
                actionError = null
                screen = AppScreen.ENTRY
            },
            onAddCostOfGoods = {
                selectedType = TransactionType.COST_OF_GOODS
                statusMessage = null
                actionError = null
                screen = AppScreen.ENTRY
            },
            onHistory = {
                statusMessage = null
                actionError = null
                screen = AppScreen.HISTORY
            },
            onSummary = {
                summaryAnchorDate = BusinessDateProvider.today()
                selectedSummaryPeriod = SummaryPeriod.MONTHLY
                screen = AppScreen.SUMMARY
            }
        )

        AppScreen.ENTRY -> TransactionFormScreen(
            title = when (selectedType) {
                TransactionType.INCOME -> "บันทึกรายรับ"
                TransactionType.EXPENSE -> "บันทึกค่าใช้จ่าย"
                TransactionType.COST_OF_GOODS -> "บันทึกต้นทุนสินค้า"
            },
            type = selectedType,
            initialRecord = null,
            isSaving = isSaving,
            errorMessage = actionError,
            saveLabel = "บันทึก",
            onBack = { if (!isSaving) screen = AppScreen.HOME },
            expenseItems = expenseItems,
            onCreateExpenseItem = { name, mode ->
                expenseItemDao.insert(
                    ExpenseItemEntity(
                        name = name.trim(),
                        normalizedName = ExpenseItemEntity.normalizeName(name),
                        entryMode = mode,
                        lastUsedAt = System.currentTimeMillis()
                    )
                )
            },
            onRenameExpenseItem = { id, name ->
                database.withTransaction {
                    expenseItemDao.rename(id, name.trim(), ExpenseItemEntity.normalizeName(name))
                    expenseItemDao.renameHistoricalDescriptions(id, name.trim())
                }
            },
            onDeactivateExpenseItem = { id -> expenseItemDao.deactivate(id) },
            onMergeExpenseItems = { sourceId, targetId ->
                val target = expenseItemDao.findById(targetId) ?: error("Target expense item not found")
                database.withTransaction {
                    expenseItemDao.moveTransactions(sourceId, targetId, target.name)
                    expenseItemDao.combineUsage(sourceId, targetId)
                    expenseItemDao.deleteById(sourceId)
                }
            },
            onUpdateExpenseItemMode = { id, mode -> expenseItemDao.updateMode(id, mode) },
            onSave = { amount, date, description, note, expenseItemId, quantityKg ->
                if (!isSaving) {
                    val effectiveDescription = if (selectedType == TransactionType.INCOME) "รายรับ" else description
                    when (val validation = TransactionInputValidator.validate(amount, effectiveDescription, note)) {
                        is TransactionValidationResult.Invalid -> actionError = validation.message
                        is TransactionValidationResult.Valid -> {
                            isSaving = true
                            actionError = null
                            coroutineScope.launch {
                                try {
                                    repository.save(
                                        selectedType,
                                        validation.amountSatang,
                                        date,
                                        validation.description,
                                        validation.note,
                                        expenseItemId,
                                        quantityKg
                                    )
                                    if (selectedType == TransactionType.EXPENSE && expenseItemId != null) {
                                        runCatching {
                                            expenseItemDao.recordUse(expenseItemId, System.currentTimeMillis())
                                        }
                                    }
                                    statusMessage = when (selectedType) {
                                        TransactionType.INCOME -> "บันทึกรายรับเรียบร้อยแล้ว"
                                        TransactionType.EXPENSE -> "บันทึกค่าใช้จ่ายเรียบร้อยแล้ว"
                                        TransactionType.COST_OF_GOODS -> "บันทึกต้นทุนสินค้าเรียบร้อยแล้ว"
                                    }
                                    screen = AppScreen.HOME
                                } catch (_: Exception) {
                                    actionError = "บันทึกไม่สำเร็จ กรุณาลองอีกครั้ง ข้อมูลเดิมยังคงอยู่"
                                } finally {
                                    isSaving = false
                                }
                            }
                        }
                    }
                }
            }
        )

        AppScreen.HISTORY -> HistoryScreen(
            records = history,
            isLoading = historyLoading,
            errorMessage = historyError,
            statusMessage = statusMessage,
            onBack = { screen = AppScreen.HOME },
            onSelect = { id ->
                coroutineScope.launch {
                    actionError = null
                    val record = try {
                        repository.findById(id)
                    } catch (_: Exception) {
                        actionError = "ไม่สามารถเปิดรายการได้ กรุณาลองอีกครั้ง"
                        null
                    }
                    if (record != null) {
                        selectedRecord = record
                        screen = AppScreen.EDIT
                    } else if (actionError == null) {
                        actionError = "ไม่พบรายการนี้ อาจถูกลบไปแล้ว"
                    }
                }
            }
        )

        AppScreen.EDIT -> {
            val record = selectedRecord
            if (record == null) {
                Text("ไม่พบรายการที่ต้องการแก้ไข")
            } else {
                TransactionFormScreen(
                    title = "แก้ไขรายการ",
                    type = record.type,
                    initialRecord = record,
                    expenseItems = expenseItems,
                    isSaving = isSaving || isDeleting,
                    errorMessage = actionError,
                    saveLabel = "บันทึกการแก้ไข",
                    onBack = { if (!isSaving && !isDeleting) screen = AppScreen.HISTORY },
                    onDelete = { showDeleteConfirmation = true },
                    onSave = { amount, date, description, note, expenseItemId, quantityKg ->
                        if (!isSaving) {
                            when (val validation = TransactionInputValidator.validate(amount, description, note)) {
                                is TransactionValidationResult.Invalid -> actionError = validation.message
                                is TransactionValidationResult.Valid -> {
                                    isSaving = true
                                    actionError = null
                                    coroutineScope.launch {
                                        try {
                                            val updated = repository.update(
                                                record.id,
                                                record.type,
                                                validation.amountSatang,
                                                date,
                                                validation.description,
                                                validation.note,
                                                expenseItemId,
                                                quantityKg
                                            )
                                            if (updated) {
                                                selectedRecord = null
                                                statusMessage = "แก้ไขรายการเรียบร้อยแล้ว"
                                                screen = AppScreen.HISTORY
                                            } else {
                                                actionError = "ไม่พบรายการนี้ จึงไม่สามารถบันทึกการแก้ไขได้"
                                            }
                                        } catch (_: Exception) {
                                            actionError = "แก้ไขไม่สำเร็จ กรุณาลองอีกครั้ง ข้อมูลเดิมยังคงอยู่"
                                        } finally {
                                            isSaving = false
                                        }
                                    }
                                }
                            }
                        }
                    }
                )
            }
        }

        AppScreen.SUMMARY -> SummaryScreen(
            records = history,
            isLoading = historyLoading,
            errorMessage = historyError,
            period = selectedSummaryPeriod,
            selectedDate = summaryAnchorDate,
            onPeriodChange = { selectedSummaryPeriod = it },
            onDateChange = { summaryAnchorDate = it },
            onBack = { screen = AppScreen.HOME }
        )
    }

    if (showDeleteConfirmation && selectedRecord != null) {
        val record = selectedRecord!!
        AlertDialog(
            onDismissRequest = { if (!isDeleting) showDeleteConfirmation = false },
            title = { Text("ยืนยันการลบรายการ") },
            text = { Text("ต้องการลบรายการ “${record.description}” ใช่หรือไม่? การลบนี้ไม่สามารถย้อนกลับได้") },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (!isDeleting) {
                            isDeleting = true
                            coroutineScope.launch {
                                try {
                                    val deleted = repository.delete(record.id)
                                    if (deleted) {
                                        selectedRecord = null
                                        statusMessage = "ลบรายการเรียบร้อยแล้ว"
                                        screen = AppScreen.HISTORY
                                        showDeleteConfirmation = false
                                    } else {
                                        actionError = "ไม่พบรายการนี้ อาจถูกลบไปแล้ว"
                                        showDeleteConfirmation = false
                                    }
                                } catch (_: Exception) {
                                    actionError = "ลบรายการไม่สำเร็จ กรุณาลองอีกครั้ง"
                                    showDeleteConfirmation = false
                                } finally {
                                    isDeleting = false
                                }
                            }
                        }
                    },
                    enabled = !isDeleting,
                    modifier = Modifier.testTag("confirm_delete")
                ) { Text("ยืนยันลบ") }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmation = false },
                    enabled = !isDeleting,
                    modifier = Modifier.testTag("cancel_delete")
                ) { Text("ยกเลิก") }
            }
        )
    }
}

@Composable
private fun HomeScreen(
    today: LocalDate,
    records: List<TransactionEntity>,
    isLoading: Boolean,
    errorMessage: String?,
    statusMessage: String?,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onAddCostOfGoods: () -> Unit,
    onHistory: () -> Unit,
    onSummary: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("BIZORA", style = MaterialTheme.typography.labelLarge, color = BizoraPrimary)
            Text("ภาพรวมธุรกิจ", style = MaterialTheme.typography.headlineMedium)
            Text(formatDate(today.toEpochDay()), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        when {
            isLoading -> Card(colors = CardDefaults.cardColors(containerColor = BizoraSurface)) { Text("กำลังโหลดข้อมูล...", modifier = Modifier.padding(20.dp)) }
            errorMessage != null -> Card(colors = CardDefaults.cardColors(containerColor = BizoraSurface)) { Text(errorMessage, modifier = Modifier.padding(20.dp), color = MaterialTheme.colorScheme.error) }
            else -> ProfitLineChartCard(records = records, today = today)
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("บันทึกรายการ", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onAddIncome, modifier = Modifier.weight(1f).height(58.dp).testTag("add_income"), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = BizoraIncome)) {
                    Text("＋ รายรับ", style = MaterialTheme.typography.titleMedium)
                }
                Button(onClick = onAddExpense, modifier = Modifier.weight(1f).height(58.dp).testTag("add_expense"), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = BizoraExpense)) {
                    Text("－ รายจ่าย", style = MaterialTheme.typography.titleMedium)
                }
            }
            Button(onClick = onAddCostOfGoods, modifier = Modifier.fillMaxWidth().height(52.dp).testTag("add_cost_of_goods"), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF386F9A))) {
                Text("＋ บันทึกต้นทุนสินค้า", style = MaterialTheme.typography.titleMedium)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onSummary, modifier = Modifier.weight(1f).height(50.dp).testTag("open_summary"), shape = RoundedCornerShape(14.dp)) { Text("สรุปรายงาน") }
            OutlinedButton(onClick = onHistory, modifier = Modifier.weight(1f).height(50.dp).testTag("open_history"), shape = RoundedCornerShape(14.dp)) { Text("ประวัติรายการ") }
        }
        if (statusMessage != null) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F4ED))) {
                Text(statusMessage, modifier = Modifier.padding(14.dp), color = BizoraPrimary)
            }
        }
    }
}

private fun transactionColor(type: TransactionType): Color = when (type) {
    TransactionType.INCOME -> BizoraIncome
    TransactionType.EXPENSE -> BizoraExpense
    TransactionType.COST_OF_GOODS -> Color(0xFF386F9A)
}
private fun transactionTypeLabel(type: TransactionType): String = when (type) {
    TransactionType.INCOME -> "รายรับ"
    TransactionType.EXPENSE -> "ค่าใช้จ่าย"
    TransactionType.COST_OF_GOODS -> "ต้นทุนสินค้า"
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfitLineChartCard(records: List<TransactionEntity>, today: LocalDate) {
    var selectedRange by remember { mutableStateOf(ProfitChartRange.ALL) }
    var menuExpanded by remember { mutableStateOf(false) }
    var customStart by remember { mutableStateOf(today.minusDays(29)) }
    var customEnd by remember { mutableStateOf(today) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var showIncome by remember { mutableStateOf(true) }
    var showExpenses by remember { mutableStateOf(true) }
    var showProfit by remember { mutableStateOf(true) }
    val pointsResult = remember(records, selectedRange, today, customStart, customEnd) {
        runCatching { ProfitChartCalculator.calculate(records, selectedRange, today, customStart, customEnd) }
    }
    Card(Modifier.fillMaxWidth().testTag("profit_line_chart"), colors = CardDefaults.cardColors(containerColor = BizoraSurface), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("กำไรสุทธิรายวัน", style = MaterialTheme.typography.titleLarge)
                    Text("รายรับ − ต้นทุนสินค้า − ค่าใช้จ่าย", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box {
                    OutlinedButton(onClick = { menuExpanded = true }, modifier = Modifier.testTag("chart_range_menu")) { Text("${selectedRange.displayName} ▾") }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        ProfitChartRange.entries.forEach { option ->
                            DropdownMenuItem(text = { Text(option.displayName) }, onClick = {
                                menuExpanded = false
                                if (option == ProfitChartRange.CUSTOM) showStartPicker = true else selectedRange = option
                            }, modifier = Modifier.testTag("chart_range_${option.name}"))
                        }
                    }
                }
            }
            when {
                pointsResult.isFailure -> Text("ยอดรวมเกินขอบเขตที่ระบบรองรับ กรุณาตรวจสอบรายการ", color = MaterialTheme.colorScheme.error)
                pointsResult.getOrThrow().none { it.incomeSatang != 0L || it.expenseSatang != 0L } -> Text("ยังไม่มีข้อมูลในช่วงเวลานี้", modifier = Modifier.testTag("profit_chart_empty"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                else -> {
                    val points = pointsResult.getOrThrow()
                    val values = buildList {
                        points.forEach { p ->
                            if (showIncome) add(p.incomeSatang)
                            if (showExpenses) add(p.expenseSatang)
                            if (showProfit) add(p.netProfitSatang)
                        }
                    }
                    val low = (values.minOrNull() ?: 0L).toDouble()
                    val high = (values.maxOrNull() ?: 0L).toDouble()
                    val yMin = if (low == high) minOf(0.0, low - 100.0) else minOf(0.0, low)
                    val yMax = if (low == high) maxOf(0.0, high + 100.0) else maxOf(0.0, high)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.height(208.dp), verticalArrangement = Arrangement.SpaceBetween) {
                            Text(formatAmount(yMax.toLong()), style = MaterialTheme.typography.labelSmall)
                            Text(formatAmount(((yMax + yMin) / 2.0).toLong()), style = MaterialTheme.typography.labelSmall)
                            Text(formatAmount(yMin.toLong()), style = MaterialTheme.typography.labelSmall)
                        }
                        Canvas(Modifier.weight(1f).height(208.dp).testTag("profit_chart_canvas")) {
                            drawProfitChartLine(points, showIncome, showExpenses, showProfit, yMin, yMax)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(formatDate(points.first().date.toEpochDay()), style = MaterialTheme.typography.labelSmall)
                        Text(formatDate(points.last().date.toEpochDay()), style = MaterialTheme.typography.labelSmall)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ChartLegend("กำไรสุทธิ", BizoraIncome, showProfit) { showProfit = !showProfit }
                        ChartLegend("รายรับ", Color(0xFFE39A35), showIncome) { showIncome = !showIncome }
                        ChartLegend("ต้นทุน+จ่าย", Color(0xFF386F9A), showExpenses) { showExpenses = !showExpenses }
                    }
                }
            }
        }
    }
    if (showStartPicker) {
        val picker = rememberDatePickerState(initialSelectedDateMillis = customStart.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
        DatePickerDialog(onDismissRequest = { showStartPicker = false }, confirmButton = {
            TextButton(onClick = {
                picker.selectedDateMillis?.let { customStart = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
                showStartPicker = false
                showEndPicker = true
            }) { Text("ถัดไป") }
        }, dismissButton = { TextButton(onClick = { showStartPicker = false }) { Text("ยกเลิก") } }) { DatePicker(state = picker) }
    }
    if (showEndPicker) {
        val picker = rememberDatePickerState(initialSelectedDateMillis = customEnd.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
        DatePickerDialog(onDismissRequest = { showEndPicker = false }, confirmButton = {
            TextButton(onClick = {
                picker.selectedDateMillis?.let { val d = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate(); customEnd = if (d.isBefore(customStart)) customStart else d }
                selectedRange = ProfitChartRange.CUSTOM
                showEndPicker = false
            }) { Text("ใช้ช่วงวันที่") }
        }, dismissButton = { TextButton(onClick = { showEndPicker = false }) { Text("ยกเลิก") } }) { DatePicker(state = picker) }
    }
}
@Composable
private fun ChartLegend(label: String, color: Color, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.clickable(onClick = onClick), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Text("●", color = if (selected) color else MaterialTheme.colorScheme.outline)
        Text(label, color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
    }
}
private fun DrawScope.drawProfitChartLine(points: List<ProfitChartPoint>, showIncome: Boolean, showExpenses: Boolean, showProfit: Boolean, minValue: Double, maxValue: Double) {
    val left = 4f; val right = size.width - 4f; val top = 8f; val bottom = size.height - 8f
    val span = (maxValue - minValue).coerceAtLeast(1.0)
    fun x(i: Int) = if (points.size <= 1) (left + right) / 2f else left + (right - left) * i.toFloat() / (points.size - 1).toFloat()
    fun y(v: Long) = bottom - ((v.toDouble() - minValue) / span).toFloat() * (bottom - top)
    drawLine(Color(0xFFB9C5BE), Offset(left, y(0L)), Offset(right, y(0L)), strokeWidth = 1.5f)
    fun series(value: (ProfitChartPoint) -> Long, color: Color) {
        val path = Path()
        points.forEachIndexed { i, p -> val point = Offset(x(i), y(value(p))); if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y) }
        if (points.size == 1) drawCircle(color, 4f, Offset(x(0), y(value(points.first())))) else drawPath(path, color, style = Stroke(width = 3f, cap = StrokeCap.Round))
    }
    if (showIncome) series({ it.incomeSatang }, Color(0xFFE39A35))
    if (showExpenses) series({ it.expenseSatang }, Color(0xFF386F9A))
    if (showProfit) series({ it.netProfitSatang }, BizoraIncome)
}
@Composable
private fun SummaryTotalsCard(totals: TransactionTotals) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = BizoraPrimary),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("กำไรสุทธิ", color = Color(0xFFD6EAE2), style = MaterialTheme.typography.labelLarge)
            Text(
                "${formatAmount(totals.netProfitSatang)} บาท",
                color = Color.White,
                style = MaterialTheme.typography.headlineLarge
            )
            HorizontalDivider(color = Color(0x557FFFFFFF))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("รายรับ", color = Color(0xFFD6EAE2), style = MaterialTheme.typography.labelMedium)
                    Text("${formatAmount(totals.incomeSatang)} บาท", color = Color.White, style = MaterialTheme.typography.titleMedium)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("ค่าใช้จ่ายรวม", color = Color(0xFFD6EAE2), style = MaterialTheme.typography.labelMedium)
                    Text("${formatAmount(totals.totalExpenseSatang)} บาท", color = Color.White, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun TotalLine(label: String, amountSatang: Long, color: androidx.compose.ui.graphics.Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text("${formatAmount(amountSatang)} บาท", color = color)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SummaryScreen(
    records: List<TransactionEntity>,
    isLoading: Boolean,
    errorMessage: String?,
    period: SummaryPeriod,
    selectedDate: LocalDate,
    onPeriodChange: (SummaryPeriod) -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onBack: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val range = remember(period, selectedDate) { SummaryPeriodFactory.range(period, selectedDate) }
    val totalsResult = remember(records, range) { runCatching { TransactionSummaryCalculator.calculate(records, range) } }
    val bucketsResult = remember(records, period, selectedDate) { runCatching { TransactionSummaryCalculator.buckets(records, period, selectedDate) } }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("สรุปรายรับ–รายจ่าย", style = MaterialTheme.typography.headlineMedium)
            Text("ตรวจสอบภาพรวมตามช่วงเวลาที่เลือก", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Card(colors = CardDefaults.cardColors(containerColor = BizoraSurface), shape = RoundedCornerShape(18.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryPeriod.entries.toList().chunked(3).forEach { rowOptions ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        rowOptions.forEach { option ->
                            if (period == option) {
                                Button(onClick = { onPeriodChange(option) }, modifier = Modifier.weight(1f).height(44.dp).testTag("period_${option.name}"), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)) {
                                    Text(option.displayName, style = MaterialTheme.typography.labelMedium)
                                }
                            } else {
                                OutlinedButton(onClick = { onPeriodChange(option) }, modifier = Modifier.weight(1f).height(44.dp).testTag("period_${option.name}"), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp)) {
                                    Text(option.displayName, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    TextButton(onClick = { onDateChange(shiftDate(selectedDate, period, -1)) }, modifier = Modifier.testTag("summary_previous")) { Text("‹ ก่อนหน้า") }
                    TextButton(onClick = { showDatePicker = true }, modifier = Modifier.testTag("summary_select_date")) { Text("${formatDate(selectedDate.toEpochDay())} ▾") }
                    TextButton(onClick = { onDateChange(shiftDate(selectedDate, period, 1)) }, modifier = Modifier.testTag("summary_next")) { Text("ถัดไป ›") }
                }
                Text("${period.displayName}: ${formatDate(range.startInclusive)} – ${formatDate(range.endExclusive - 1)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        when {
            isLoading -> Card(colors = CardDefaults.cardColors(containerColor = BizoraSurface)) { Text("กำลังโหลดข้อมูล...", modifier = Modifier.padding(20.dp)) }
            errorMessage != null -> Text(errorMessage, color = MaterialTheme.colorScheme.error)
            totalsResult.isFailure || bucketsResult.isFailure -> Text("ยอดรวมเกินขอบเขตที่ระบบรองรับ กรุณาตรวจสอบรายการ", color = MaterialTheme.colorScheme.error)
            else -> {
                SummaryTotalsCard(totalsResult.getOrThrow())
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("สรุปรายรับและค่าใช้จ่าย", style = MaterialTheme.typography.titleLarge)
                    val buckets = bucketsResult.getOrThrow()
                    Card(colors = CardDefaults.cardColors(containerColor = BizoraSurface), shape = RoundedCornerShape(18.dp)) {
                        if (buckets.all { it.totals == TransactionTotals.ZERO }) {
                            Text("ยังไม่มีข้อมูลในช่วงเวลานี้", modifier = Modifier.padding(20.dp).testTag("summary_empty"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    Text("● รายรับ", color = BizoraIncome, style = MaterialTheme.typography.labelMedium)
                                    Text("● รายจ่าย", color = BizoraExpense, style = MaterialTheme.typography.labelMedium)
                                }
                                val maxAmount = buckets.maxOf { maxOf(it.totals.incomeSatang, it.totals.totalExpenseSatang) }.coerceAtLeast(1L)
                                buckets.forEach { bucket -> SummaryChartRow(bucket, maxAmount) }
                            }
                        }
                    }
                }
            }
        }
    }
    if (showDatePicker) {
        val initialMillis = selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis -> onDateChange(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()) }
                    showDatePicker = false
                }) { Text("ยืนยัน") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("ยกเลิก") } }
        ) { DatePicker(state = datePickerState) }
    }
}

@Composable
private fun SummaryChartRow(bucket: SummaryBucket, maxAmount: Long) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(bucket.label, style = MaterialTheme.typography.titleSmall)
        ChartBar("รายรับ", bucket.totals.incomeSatang, maxAmount, MaterialTheme.colorScheme.primary)
        ChartBar("ต้นทุน + ค่าใช้จ่าย", bucket.totals.totalExpenseSatang, maxAmount, MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun ChartBar(
    label: String,
    amountSatang: Long,
    maxAmount: Long,
    color: androidx.compose.ui.graphics.Color
) {
    val fraction = (amountSatang.toDouble() / maxAmount.toDouble()).toFloat().coerceIn(0f, 1f)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        Box(
            modifier = Modifier.weight(3f).height(12.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(fraction).fillMaxHeight().background(color)
            )
        }
        Text(formatAmount(amountSatang), style = MaterialTheme.typography.bodySmall)
    }
}

private fun shiftDate(date: LocalDate, period: SummaryPeriod, direction: Long): LocalDate =
    when (period) {
        SummaryPeriod.DAILY -> date.plusDays(direction)
        SummaryPeriod.WEEKLY -> date.plusWeeks(direction)
        SummaryPeriod.MONTHLY -> date.withDayOfMonth(1).plusMonths(direction)
        SummaryPeriod.THREE_MONTHS -> date.withDayOfMonth(1).plusMonths(direction * 3)
        SummaryPeriod.YEARLY -> date.withDayOfYear(1).plusYears(direction)
    }

@Composable
private fun HistoryScreen(
    records: List<TransactionEntity>,
    isLoading: Boolean,
    errorMessage: String?,
    statusMessage: String?,
    onBack: () -> Unit,
    onSelect: (Long) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("ประวัติรายการ", style = MaterialTheme.typography.headlineMedium)
            Text("รายการรับเข้าและจ่ายออกทั้งหมด", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (statusMessage != null) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F4ED))) {
                Text(statusMessage, modifier = Modifier.padding(12.dp), color = BizoraPrimary)
            }
        }
        when {
            errorMessage != null -> Text(errorMessage, color = MaterialTheme.colorScheme.error)
            isLoading -> Text("กำลังโหลดรายการ...")
            records.isEmpty() -> Card(colors = CardDefaults.cardColors(containerColor = BizoraSurface), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ยังไม่มีรายการบันทึก", style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("history_empty"))
                    Text("รายการที่คุณบันทึกจะแสดงในหน้านี้", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(records, key = { it.id }) { record ->
                    Card(modifier = Modifier.fillMaxWidth().clickable { onSelect(record.id) }.testTag("history_item_${record.id}"), colors = CardDefaults.cardColors(containerColor = BizoraSurface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp), shape = RoundedCornerShape(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Box(modifier = Modifier.height(42.dp).background(when (record.type) { TransactionType.INCOME -> Color(0xFFE7F4ED); TransactionType.EXPENSE -> Color(0xFFFCECEC); TransactionType.COST_OF_GOODS -> Color(0xFFEAF1F8) }, RoundedCornerShape(13.dp)).padding(horizontal = 13.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                                Text(if (record.type == TransactionType.INCOME) "+" else "−", color = transactionColor(record.type), style = MaterialTheme.typography.titleLarge)
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(record.description, style = MaterialTheme.typography.titleMedium)
                                Text("${transactionTypeLabel(record.type)} · ${formatDate(record.transactionDate)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text((if (record.type == TransactionType.INCOME) "+" else "−") + formatAmount(record.amountSatang), color = transactionColor(record.type), style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionFormScreen(
    title: String,
    type: TransactionType,
    initialRecord: TransactionEntity?,
    isSaving: Boolean,
    errorMessage: String?,
    saveLabel: String,
    onBack: () -> Unit,
    onSave: (String, Long, String, String, Long?, Long?) -> Unit,
    expenseItems: List<ExpenseItemEntity> = emptyList(),
    onCreateExpenseItem: suspend (String, String) -> Long = { _, _ -> 0L },
    onRenameExpenseItem: suspend (Long, String) -> Unit = { _, _ -> },
    onDeactivateExpenseItem: suspend (Long) -> Unit = {},
    onMergeExpenseItems: suspend (Long, Long) -> Unit = { _, _ -> },
    onUpdateExpenseItemMode: suspend (Long, String) -> Unit = { _, _ -> },
    onDelete: (() -> Unit)? = null
) {
    val isNewIncome = initialRecord == null && type == TransactionType.INCOME
    val isNewExpense = initialRecord == null && type == TransactionType.EXPENSE
    var amount by remember(initialRecord?.id) { mutableStateOf(initialRecord?.let { formatAmount(it.amountSatang) } ?: "") }
    var description by remember(initialRecord?.id) { mutableStateOf(initialRecord?.description ?: if (isNewIncome) "รายรับ" else "") }
    var note by remember(initialRecord?.id) { mutableStateOf(initialRecord?.note ?: "") }
    var selectedDate by remember(initialRecord?.id) {
        mutableStateOf(initialRecord?.let { LocalDate.ofEpochDay(it.transactionDate) } ?: BusinessDateProvider.today())
    }
    var selectedExpenseItemId by remember(initialRecord?.id) { mutableStateOf(initialRecord?.expenseItemId) }
    var quantityInput by remember(initialRecord?.id) { mutableStateOf(initialRecord?.quantityKg?.toString() ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val coroutineScope = rememberCoroutineScope()
    val selectedExpenseItem = expenseItems.firstOrNull { it.id == selectedExpenseItemId }
    val isQuantityMode = selectedExpenseItem?.entryMode == ExpenseItemEntity.MODE_QUANTITY_KG
    val activeExpenseItems = expenseItems.filter { it.isActive }
    val filteredItems = remember(activeExpenseItems, description) {
        if (description.isBlank()) activeExpenseItems else activeExpenseItems.filter { it.name.contains(description.trim(), ignoreCase = true) }
    }
    var showAllExpenseItems by remember { mutableStateOf(false) }
    var showNewItemDialog by remember { mutableStateOf(false) }
    var newItemName by remember { mutableStateOf("") }
    var newItemMode by remember { mutableStateOf(ExpenseItemEntity.MODE_AMOUNT_ONLY) }
    var similarItems by remember { mutableStateOf<List<ExpenseItemEntity>>(emptyList()) }
    var showSimilarWarning by remember { mutableStateOf(false) }
    var pendingNewItemName by remember { mutableStateOf("") }
    var pendingNewItemMode by remember { mutableStateOf(ExpenseItemEntity.MODE_AMOUNT_ONLY) }
    var showManageItemDialog by remember { mutableStateOf(false) }
    var manageItemName by remember { mutableStateOf("") }
    var manageItemMode by remember { mutableStateOf(ExpenseItemEntity.MODE_AMOUNT_ONLY) }
    var mergeTargetId by remember { mutableStateOf<Long?>(null) }
    var manageError by remember { mutableStateOf<String?>(null) }
    var newItemError by remember { mutableStateOf<String?>(null) }

    suspend fun createItem(name: String, mode: String) {
        try {
            val id = onCreateExpenseItem(name, mode)
            if (id > 0L) {
                selectedExpenseItemId = id
                description = name.trim()
                newItemName = ""
                newItemError = null
                showNewItemDialog = false
            } else {
                newItemError = "ไม่สามารถเพิ่มรายการได้ กรุณาลองอีกครั้ง"
                showNewItemDialog = true
            }
        } catch (_: Exception) {
            newItemError = "ชื่อรายการนี้มีอยู่แล้วหรือบันทึกไม่สำเร็จ กรุณาตรวจสอบอีกครั้ง"
            showNewItemDialog = true
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().imePadding().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.headlineMedium)
                Text(when (type) {
                    TransactionType.INCOME -> "เพิ่มเงินที่ได้รับ"
                    TransactionType.EXPENSE -> "บันทึกค่าใช้จ่ายในการดำเนินงาน"
                    TransactionType.COST_OF_GOODS -> "บันทึกต้นทุนสินค้าที่ขาย"
                }, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Card(colors = CardDefaults.cardColors(containerColor = BizoraSurface), shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (isNewIncome) {
                        Text("จำนวนเงินรายรับ", style = MaterialTheme.typography.titleMedium)
                        androidx.compose.material3.OutlinedTextField(
                            value = amount,
                            onValueChange = { amount = it },
                            label = { Text("จำนวนเงิน (บาท)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            enabled = !isSaving,
                            modifier = Modifier.fillMaxWidth().testTag("amount_input")
                        )
                    } else if (isNewExpense) {
                        Text("รายละเอียดรายการ", style = MaterialTheme.typography.titleMedium)
                        androidx.compose.material3.OutlinedTextField(
                            value = description,
                            onValueChange = { description = it; selectedExpenseItemId = null },
                            label = { Text("ค้นหาหรือเลือกรายการรายจ่าย") },
                            singleLine = true,
                            enabled = !isSaving,
                            modifier = Modifier.fillMaxWidth().testTag("description_input")
                        )
                        val visibleItems = if (showAllExpenseItems) filteredItems else filteredItems.take(6)
                        if (visibleItems.isNotEmpty()) {
                            Text(if (showAllExpenseItems) "รายการทั้งหมด" else "รายการที่ใช้บ่อย", style = MaterialTheme.typography.labelLarge)
                            visibleItems.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().background(
                                        if (selectedExpenseItemId == item.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                        RoundedCornerShape(12.dp)
                                    ).clickable {
                                        selectedExpenseItemId = item.id
                                        description = item.name
                                        quantityInput = ""
                                    }.padding(horizontal = 12.dp, vertical = 10.dp).testTag("expense_item_${item.id}"),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(item.name, style = MaterialTheme.typography.bodyLarge)
                                        Text(if (item.entryMode == ExpenseItemEntity.MODE_QUANTITY_KG) "จำนวนกิโลกรัม" else "จำนวนเงินอย่างเดียว", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (selectedExpenseItemId == item.id) Text("เลือกแล้ว", color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                        if (selectedExpenseItem != null) {
                            TextButton(onClick = {
                                manageItemName = selectedExpenseItem.name
                                manageItemMode = selectedExpenseItem.entryMode
                                mergeTargetId = activeExpenseItems.firstOrNull { it.id != selectedExpenseItem.id }?.id
                                manageError = null
                                showManageItemDialog = true
                            }) { Text("จัดการรายการที่เลือก") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { showAllExpenseItems = !showAllExpenseItems }) {
                                Text(if (showAllExpenseItems) "แสดงรายการใช้บ่อย" else "ดูรายการทั้งหมด")
                            }
                            TextButton(onClick = { newItemName = description; newItemError = null; showNewItemDialog = true }) { Text("＋ เพิ่มรายการใหม่") }
                        }
                        if (selectedExpenseItem != null && isQuantityMode) {
                            androidx.compose.material3.OutlinedTextField(
                                value = quantityInput,
                                onValueChange = { quantityInput = it },
                                label = { Text("จำนวน (กิโลกรัม)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                enabled = !isSaving,
                                modifier = Modifier.fillMaxWidth().testTag("quantity_kg_input")
                            )
                            if (quantityInput.isNotBlank() && quantityInput.toLongOrNull()?.let { it > 0L } != true) {
                                Text("กรุณากรอกจำนวนกิโลกรัมเป็นจำนวนเต็มมากกว่า 0", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                            val quantity = quantityInput.toLongOrNull()
                            val amountSatang = TransactionInputValidator.parseAmountToSatang(amount)
                            if (quantity != null && quantity > 0L && amountSatang != null) {
                                Text("ราคาเฉลี่ย ${formatAmount(amountSatang / quantity)} บาท/กก.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Text("จำนวนเงิน", style = MaterialTheme.typography.titleMedium)
                        androidx.compose.material3.OutlinedTextField(
                            value = amount,
                            onValueChange = { amount = it },
                            label = { Text("จำนวนเงินทั้งหมด (บาท)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            enabled = !isSaving,
                            modifier = Modifier.fillMaxWidth().testTag("amount_input")
                        )
                        androidx.compose.material3.OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text("หมายเหตุ (ไม่บังคับ)") },
                            enabled = !isSaving,
                            modifier = Modifier.fillMaxWidth().testTag("note_input")
                        )
                        if (selectedExpenseItemId == null) Text("กรุณาเลือกรายการเดิมหรือเพิ่มรายการใหม่", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text("รายละเอียดรายการ", style = MaterialTheme.typography.titleMedium)
                        androidx.compose.material3.OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("รายละเอียดรายการ") },
                            singleLine = true,
                            enabled = !isSaving,
                            modifier = Modifier.fillMaxWidth().testTag("description_input")
                        )
                        if (initialRecord != null && type == TransactionType.EXPENSE && initialRecord.quantityKg != null) {
                            androidx.compose.material3.OutlinedTextField(
                                value = quantityInput,
                                onValueChange = { quantityInput = it },
                                label = { Text("จำนวน (กิโลกรัม)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                enabled = !isSaving,
                                modifier = Modifier.fillMaxWidth().testTag("quantity_kg_input")
                            )
                            if (quantityInput.isNotBlank() && quantityInput.toLongOrNull()?.let { it > 0L } != true) {
                                Text("กรุณากรอกจำนวนกิโลกรัมเป็นจำนวนเต็มมากกว่า 0", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        androidx.compose.material3.OutlinedTextField(
                            value = amount,
                            onValueChange = { amount = it },
                            label = { Text("จำนวนเงิน (บาท)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            enabled = !isSaving,
                            modifier = Modifier.fillMaxWidth().testTag("amount_input")
                        )
                        androidx.compose.material3.OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text("หมายเหตุ (ไม่บังคับ)") },
                            enabled = !isSaving,
                            modifier = Modifier.fillMaxWidth().testTag("note_input")
                        )
                    }
                }
            }
            if (!isNewIncome) {
                Card(colors = CardDefaults.cardColors(containerColor = BizoraSurface), shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("วันที่ทำรายการ", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatDate(selectedDate.toEpochDay()), style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(onClick = { showDatePicker = true }, enabled = !isSaving, modifier = Modifier.fillMaxWidth().testTag("select_date")) { Text("เลือกวันที่") }
                    }
                }
            }
        }
        if (errorMessage != null) {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEEEE)), shape = RoundedCornerShape(12.dp)) {
                Text(errorMessage, modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Button(
            onClick = {
                keyboardController?.hide()
                val selectedDescription = if (isNewIncome) "รายรับ" else description
                val finalQuantity = when {
                    isNewExpense && isQuantityMode -> quantityInput.toLongOrNull()
                    initialRecord?.quantityKg != null -> quantityInput.toLongOrNull()
                    else -> null
                }
                onSave(
                    amount,
                    if (isNewIncome) BusinessDateProvider.today().toEpochDay() else selectedDate.toEpochDay(),
                    selectedDescription,
                    if (isNewIncome) "" else note,
                    if (isNewExpense) selectedExpenseItemId else initialRecord?.expenseItemId,
                    finalQuantity
                )
            },
            enabled = !isSaving && (!isNewExpense || (selectedExpenseItemId != null && (!isQuantityMode || quantityInput.toLongOrNull()?.let { it > 0L } == true))) && (initialRecord?.quantityKg == null || quantityInput.toLongOrNull()?.let { it > 0L } == true),
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("save_transaction"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = transactionColor(type))
        ) { Text(if (isSaving) "กำลังบันทึก..." else saveLabel, style = MaterialTheme.typography.titleMedium) }
        if (onDelete != null) {
            OutlinedButton(onClick = onDelete, enabled = !isSaving, modifier = Modifier.fillMaxWidth().height(50.dp).testTag("delete_transaction")) {
                Text("ลบรายการ", color = MaterialTheme.colorScheme.error)
            }
        }
    }
    if (showManageItemDialog && selectedExpenseItem != null) {
        val item = selectedExpenseItem
        AlertDialog(
            onDismissRequest = { showManageItemDialog = false },
            title = { Text("จัดการรายการ: ${item.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    androidx.compose.material3.OutlinedTextField(value = manageItemName, onValueChange = { manageItemName = it }, label = { Text("ชื่อรายการ") }, singleLine = true)
                    Text("รูปแบบการบันทึก")
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        androidx.compose.material3.RadioButton(selected = manageItemMode == ExpenseItemEntity.MODE_QUANTITY_KG, onClick = { manageItemMode = ExpenseItemEntity.MODE_QUANTITY_KG })
                        Text("จำนวนกิโลกรัม")
                    }
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        androidx.compose.material3.RadioButton(selected = manageItemMode == ExpenseItemEntity.MODE_AMOUNT_ONLY, onClick = { manageItemMode = ExpenseItemEntity.MODE_AMOUNT_ONLY })
                        Text("จำนวนเงินอย่างเดียว")
                    }
                    val mergeTargets = activeExpenseItems.filter { it.id != item.id }
                    if (mergeTargets.isNotEmpty()) {
                        Text("รวมรายการนี้เข้ากับ")
                        mergeTargets.forEach { target ->
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                androidx.compose.material3.RadioButton(selected = mergeTargetId == target.id, onClick = { mergeTargetId = target.id })
                                Text(target.name)
                            }
                        }
                    }
                    if (manageError != null) Text(manageError!!, color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                    TextButton(enabled = manageItemName.isNotBlank(), onClick = {
                        coroutineScope.launch {
                            try {
                                onRenameExpenseItem(item.id, manageItemName)
                                onUpdateExpenseItemMode(item.id, manageItemMode)
                                description = manageItemName.trim()
                                showManageItemDialog = false
                            } catch (_: Exception) { manageError = "ชื่อรายการนี้อาจมีอยู่แล้ว กรุณาใช้ชื่ออื่น" }
                        }
                    }) { Text("บันทึกชื่อและรูปแบบ") }
                    TextButton(onClick = {
                        coroutineScope.launch {
                            onDeactivateExpenseItem(item.id)
                            selectedExpenseItemId = null
                            description = ""
                            showManageItemDialog = false
                        }
                    }) { Text("ปิดใช้งานรายการนี้") }
                    TextButton(enabled = mergeTargetId != null, onClick = {
                        coroutineScope.launch {
                            try {
                                val target = activeExpenseItems.firstOrNull { it.id == mergeTargetId }
                                onMergeExpenseItems(item.id, mergeTargetId!!)
                                selectedExpenseItemId = mergeTargetId
                                description = target?.name.orEmpty()
                                showManageItemDialog = false
                            } catch (_: Exception) { manageError = "ไม่สามารถรวมรายการได้ กรุณาลองอีกครั้ง" }
                        }
                    }) { Text("รวมเข้ากับรายการที่เลือก") }
                }
            },
            dismissButton = { TextButton(onClick = { showManageItemDialog = false }) { Text("ปิด") } }
        )
    }

    if (showNewItemDialog) {
        AlertDialog(
            onDismissRequest = { showNewItemDialog = false },
            title = { Text("เพิ่มรายการรายจ่าย") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    androidx.compose.material3.OutlinedTextField(value = newItemName, onValueChange = { newItemName = it; newItemError = null }, label = { Text("ชื่อรายการ") }, singleLine = true, modifier = Modifier.testTag("new_expense_item_name"))
                    if (newItemError != null) Text(newItemError!!, color = MaterialTheme.colorScheme.error)
                    Text("เลือกรูปแบบการบันทึก")
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        androidx.compose.material3.RadioButton(selected = newItemMode == ExpenseItemEntity.MODE_QUANTITY_KG, onClick = { newItemMode = ExpenseItemEntity.MODE_QUANTITY_KG }, modifier = Modifier.testTag("new_expense_mode_quantity"))
                        Text("จำนวนกิโลกรัม + จำนวนเงิน")
                    }
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        androidx.compose.material3.RadioButton(selected = newItemMode == ExpenseItemEntity.MODE_AMOUNT_ONLY, onClick = { newItemMode = ExpenseItemEntity.MODE_AMOUNT_ONLY }, modifier = Modifier.testTag("new_expense_mode_amount"))
                        Text("จำนวนเงินอย่างเดียว")
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = newItemName.isNotBlank(), modifier = Modifier.testTag("new_expense_item_save"), onClick = {
                    val normalized = ExpenseItemEntity.normalizeName(newItemName)
                    val matches = expenseItems.filter { item ->
                        item.isActive && (
                            item.normalizedName == normalized || item.normalizedName.contains(normalized) ||
                                normalized.contains(item.normalizedName) || levenshteinDistance(item.normalizedName, normalized) <= 2
                        )
                    }
                    if (matches.isNotEmpty()) {
                        pendingNewItemName = newItemName.trim()
                        pendingNewItemMode = newItemMode
                        similarItems = matches
                        showSimilarWarning = true
                        showNewItemDialog = false
                    } else coroutineScope.launch { createItem(newItemName, newItemMode) }
                }) { Text("บันทึก") }
            },
            dismissButton = { TextButton(onClick = { showNewItemDialog = false }) { Text("ยกเลิก") } }
        )
    }
    if (showSimilarWarning) {
        AlertDialog(
            onDismissRequest = { showSimilarWarning = false },
            title = { Text("พบรายการที่ชื่อคล้ายกัน") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ตรวจสอบก่อนว่าเป็นรายการเดิมหรือรายการใหม่")
                    similarItems.forEach { item ->
                        TextButton(onClick = { selectedExpenseItemId = item.id; description = item.name; showSimilarWarning = false }) { Text("ใช้รายการเดิม: ${item.name}") }
                    }
                    Text("หากเป็นคนละรายการ สามารถสร้างใหม่ได้")
                }
            },
            confirmButton = {
                TextButton(onClick = { coroutineScope.launch { createItem(pendingNewItemName, pendingNewItemMode) }; showSimilarWarning = false }) { Text("ยืนยันสร้างรายการใหม่") }
            },
            dismissButton = { TextButton(onClick = { showSimilarWarning = false }) { Text("ยกเลิก") } }
        )
    }
    if (showDatePicker) {
        val initialMillis = selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis -> selectedDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate() }
                    showDatePicker = false
                }) { Text("ยืนยัน") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("ยกเลิก") } }
        ) { DatePicker(state = datePickerState) }
    }
}

private fun levenshteinDistance(left: String, right: String): Int {
    if (left.isEmpty()) return right.length
    if (right.isEmpty()) return left.length
    val previous = IntArray(right.length + 1) { it }
    val current = IntArray(right.length + 1)
    left.forEachIndexed { index, leftChar ->
        current[0] = index + 1
        right.forEachIndexed { column, rightChar ->
            val cost = if (leftChar == rightChar) 0 else 1
            current[column + 1] = minOf(current[column] + 1, previous[column + 1] + 1, previous[column] + cost)
        }
        for (column in previous.indices) previous[column] = current[column]
    }
    return previous[right.length]
}

private fun formatAmount(amountSatang: Long): String =
    BigDecimal.valueOf(amountSatang, 2).setScale(2).toPlainString()

private fun formatDate(epochDay: Long): String {
    val date = LocalDate.ofEpochDay(epochDay)
    return "${date.dayOfMonth.toString().padStart(2, '0')}/${date.monthValue.toString().padStart(2, '0')}/${date.year}"
}
