package com.bizora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bizora.app.data.local.TransactionEntity
import com.bizora.app.data.local.TransactionType
import com.bizora.app.data.repository.RoomTransactionRepository
import com.bizora.app.data.repository.TransactionRepository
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
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    BizoraApp(repository = transactionRepository)
                }
            }
        }
    }
}

private enum class AppScreen {
    HOME,
    ENTRY,
    HISTORY,
    EDIT
}

@Composable
private fun BizoraApp(repository: TransactionRepository) {
    var screen by remember { mutableStateOf(AppScreen.HOME) }
    var selectedType by remember { mutableStateOf(TransactionType.INCOME) }
    var selectedRecord by remember { mutableStateOf<TransactionEntity?>(null) }
    var history by remember { mutableStateOf<List<TransactionEntity>>(emptyList()) }
    var historyLoading by remember { mutableStateOf(true) }
    var historyError by remember { mutableStateOf<String?>(null) }
    var actionError by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var isDeleting by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(repository) {
        try {
            repository.observeHistory().collect { records ->
                history = records
                historyLoading = false
                historyError = null
            }
        } catch (_: Exception) {
            historyLoading = false
            historyError = "ไม่สามารถโหลดประวัติรายการได้ กรุณาลองอีกครั้ง"
        }
    }

    when (screen) {
        AppScreen.HOME -> HomeScreen(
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
            onHistory = {
                statusMessage = null
                actionError = null
                screen = AppScreen.HISTORY
            }
        )

        AppScreen.ENTRY -> TransactionFormScreen(
            title = if (selectedType == TransactionType.INCOME) "บันทึกรายรับ" else "บันทึกรายจ่าย",
            type = selectedType,
            initialRecord = null,
            isSaving = isSaving,
            errorMessage = actionError,
            saveLabel = "บันทึก",
            onBack = { if (!isSaving) screen = AppScreen.HOME },
            onSave = { amount, date, description, note ->
                if (!isSaving) {
                    when (val validation = TransactionInputValidator.validate(amount, description, note)) {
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
                                        validation.note
                                    )
                                    statusMessage = if (selectedType == TransactionType.INCOME) {
                                        "บันทึกรายรับเรียบร้อยแล้ว"
                                    } else {
                                        "บันทึกรายจ่ายเรียบร้อยแล้ว"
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
                TextButton(onClick = { screen = AppScreen.HISTORY }) { Text("ย้อนกลับ") }
            } else {
                TransactionFormScreen(
                    title = "แก้ไขรายการ",
                    type = record.type,
                    initialRecord = record,
                    isSaving = isSaving || isDeleting,
                    errorMessage = actionError,
                    saveLabel = "บันทึกการแก้ไข",
                    onBack = { if (!isSaving && !isDeleting) screen = AppScreen.HISTORY },
                    onDelete = { showDeleteConfirmation = true },
                    onSave = { amount, date, description, note ->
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
                                                validation.note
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
    statusMessage: String?,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onHistory: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("BIZORA", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Text("ระบบบันทึกรายรับและรายจ่าย")
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onAddIncome, modifier = Modifier.fillMaxWidth().testTag("add_income")) {
            Text("บันทึกรายรับ")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onAddExpense, modifier = Modifier.fillMaxWidth().testTag("add_expense")) {
            Text("บันทึกรายจ่าย")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onHistory, modifier = Modifier.fillMaxWidth().testTag("open_history")) {
            Text("ประวัติรายการ")
        }
        if (statusMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(statusMessage, color = MaterialTheme.colorScheme.primary)
        }
    }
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
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("ประวัติรายการ", style = MaterialTheme.typography.headlineMedium)
        TextButton(onClick = onBack, modifier = Modifier.testTag("history_back")) {
            Text("กลับหน้าหลัก")
        }
        if (statusMessage != null) Text(statusMessage, color = MaterialTheme.colorScheme.primary)
        if (errorMessage != null) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error)
        } else if (isLoading) {
            Text("กำลังโหลดรายการ...")
        } else if (records.isEmpty()) {
            Text("ยังไม่มีรายการบันทึก", modifier = Modifier.testTag("history_empty"))
            Text("เริ่มต้นด้วยการบันทึกรายรับหรือรายจ่าย")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(records, key = { it.id }) { record ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                            .clickable { onSelect(record.id) }
                            .testTag("history_item_${record.id}")
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    if (record.type == TransactionType.INCOME) "รายรับ" else "รายจ่าย",
                                    color = if (record.type == TransactionType.INCOME) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    }
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Text("${formatAmount(record.amountSatang)} บาท")
                            }
                            Text(record.description, style = MaterialTheme.typography.titleMedium)
                            Text(formatDate(record.transactionDate))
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
    onSave: (String, Long, String, String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var amount by remember(initialRecord?.id) {
        mutableStateOf(initialRecord?.let { formatAmount(it.amountSatang) } ?: "")
    }
    var description by remember(initialRecord?.id) {
        mutableStateOf(initialRecord?.description ?: "")
    }
    var note by remember(initialRecord?.id) {
        mutableStateOf(initialRecord?.note ?: "")
    }
    var selectedDate by remember(initialRecord?.id) {
        mutableStateOf(initialRecord?.let { LocalDate.ofEpochDay(it.transactionDate) } ?: BusinessDateProvider.today())
    }
    var showDatePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        if (initialRecord != null) {
            Text(if (type == TransactionType.INCOME) "ประเภทรายการ: รายรับ" else "ประเภทรายการ: รายจ่าย")
        }
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("จำนวนเงิน (บาท)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth().testTag("amount_input")
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("รายละเอียดรายการ") },
            singleLine = true,
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth().testTag("description_input")
        )
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("หมายเหตุ (ไม่บังคับ)") },
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth().testTag("note_input")
        )
        Text("วันที่: ${formatDate(selectedDate.toEpochDay())}")
        TextButton(
            onClick = { showDatePicker = true },
            enabled = !isSaving,
            modifier = Modifier.testTag("select_date")
        ) { Text("เลือกวันที่") }
        if (errorMessage != null) Text(errorMessage, color = MaterialTheme.colorScheme.error)
        Button(
            onClick = { onSave(amount, selectedDate.toEpochDay(), description, note) },
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth().testTag("save_transaction")
        ) { Text(if (isSaving) "กำลังบันทึก..." else saveLabel) }
        if (onDelete != null) {
            TextButton(
                onClick = onDelete,
                enabled = !isSaving,
                modifier = Modifier.testTag("delete_transaction")
            ) { Text("ลบรายการ") }
        }
        TextButton(onClick = onBack, enabled = !isSaving) { Text("ย้อนกลับ") }
    }

    if (showDatePicker) {
        val initialMillis = selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) { Text("ยืนยัน") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("ยกเลิก") }
            }
        ) { DatePicker(state = datePickerState) }
    }
}

private fun formatAmount(amountSatang: Long): String =
    BigDecimal.valueOf(amountSatang, 2).setScale(2).toPlainString()

private fun formatDate(epochDay: Long): String {
    val date = LocalDate.ofEpochDay(epochDay)
    return "${date.dayOfMonth.toString().padStart(2, '0')}/${date.monthValue.toString().padStart(2, '0')}/${date.year}"
}
