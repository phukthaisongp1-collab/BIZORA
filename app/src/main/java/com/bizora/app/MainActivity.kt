package com.bizora.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bizora.app.data.local.TransactionType
import com.bizora.app.data.repository.RoomTransactionRepository
import com.bizora.app.data.repository.TransactionRepository
import com.bizora.app.domain.validation.TransactionInputValidator
import com.bizora.app.domain.validation.TransactionValidationResult
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.launch

private val businessZone: ZoneId = ZoneId.of("Asia/Bangkok")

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

@Composable
private fun BizoraApp(repository: TransactionRepository) {
    var selectedType by remember { mutableStateOf<TransactionType?>(null) }
    var lastSavedMessage by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    if (selectedType == null) {
        HomeScreen(
            lastSavedMessage = lastSavedMessage,
            onAddIncome = {
                lastSavedMessage = null
                saveError = null
                selectedType = TransactionType.INCOME
            },
            onAddExpense = {
                lastSavedMessage = null
                saveError = null
                selectedType = TransactionType.EXPENSE
            }
        )
    } else {
        val currentType = selectedType!!
        TransactionEntryScreen(
            type = currentType,
            isSaving = isSaving,
            saveError = saveError,
            onBack = {
                if (!isSaving) {
                    selectedType = null
                    saveError = null
                }
            },
            onSave = { amount, date, description, note ->
                if (!isSaving) {
                    when (val validation = TransactionInputValidator.validate(amount, description, note)) {
                        is TransactionValidationResult.Invalid -> {
                            saveError = validation.message
                        }
                        is TransactionValidationResult.Valid -> {
                            saveError = null
                            isSaving = true
                            coroutineScope.launch {
                                try {
                                    repository.save(
                                        type = currentType,
                                        amountSatang = validation.amountSatang,
                                        transactionDate = date,
                                        description = validation.description,
                                        note = validation.note
                                    )
                                    lastSavedMessage = if (currentType == TransactionType.INCOME) {
                                        "บันทึกรายรับเรียบร้อยแล้ว"
                                    } else {
                                        "บันทึกรายจ่ายเรียบร้อยแล้ว"
                                    }
                                    selectedType = null
                                } catch (_: Exception) {
                                    saveError = "บันทึกไม่สำเร็จ กรุณาลองอีกครั้ง ข้อมูลเดิมยังคงอยู่"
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

@Composable
private fun HomeScreen(
    lastSavedMessage: String?,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("BIZORA", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Text("ระบบบันทึกรายรับและรายจ่าย")
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onAddIncome,
            modifier = Modifier.fillMaxWidth().testTag("add_income")
        ) {
            Text("บันทึกรายรับ")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onAddExpense,
            modifier = Modifier.fillMaxWidth().testTag("add_expense")
        ) {
            Text("บันทึกรายจ่าย")
        }
        if (lastSavedMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(lastSavedMessage, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionEntryScreen(
    type: TransactionType,
    isSaving: Boolean,
    saveError: String?,
    onBack: () -> Unit,
    onSave: (String, Long, String, String) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(LocalDate.now(businessZone)) }
    var showDatePicker by remember { mutableStateOf(false) }

    val title = if (type == TransactionType.INCOME) "บันทึกรายรับ" else "บันทึกรายจ่าย"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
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
        Text("วันที่: ${selectedDate.dayOfMonth.toString().padStart(2, '0')}/${selectedDate.monthValue.toString().padStart(2, '0')}/${selectedDate.year}")
        TextButton(
            onClick = { showDatePicker = true },
            enabled = !isSaving,
            modifier = Modifier.testTag("select_date")
        ) {
            Text("เลือกวันที่")
        }
        if (saveError != null) {
            Text(saveError, color = MaterialTheme.colorScheme.error)
        }
        Button(
            onClick = { onSave(amount, selectedDate.toEpochDay(), description, note) },
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth().testTag("save_transaction")
        ) {
            Text(if (isSaving) "กำลังบันทึก..." else "บันทึก")
        }
        TextButton(onClick = onBack, enabled = !isSaving) {
            Text("ย้อนกลับ")
        }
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
                            selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("ยืนยัน")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("ยกเลิก")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
