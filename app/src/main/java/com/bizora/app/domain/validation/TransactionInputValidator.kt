package com.bizora.app.domain.validation

import java.math.BigDecimal

enum class TransactionInputField {
    AMOUNT,
    DESCRIPTION
}

sealed interface TransactionValidationResult {
    data class Valid(
        val amountSatang: Long,
        val description: String,
        val note: String?
    ) : TransactionValidationResult

    data class Invalid(
        val field: TransactionInputField,
        val message: String
    ) : TransactionValidationResult
}

object TransactionInputValidator {

    private val amountPattern = Regex("^[0-9]+(?:\\.[0-9]{1,2})?$")

    fun parseAmountToSatang(input: String): Long? {
        val normalized = input.trim()
        if (!amountPattern.matches(normalized)) return null

        return try {
            BigDecimal(normalized)
                .movePointRight(2)
                .longValueExact()
                .takeIf { it > 0L }
        } catch (_: NumberFormatException) {
            null
        } catch (_: ArithmeticException) {
            null
        }
    }

    fun validate(
        amountInput: String,
        descriptionInput: String,
        noteInput: String
    ): TransactionValidationResult {
        val amountSatang = parseAmountToSatang(amountInput)
            ?: return TransactionValidationResult.Invalid(
                TransactionInputField.AMOUNT,
                "กรุณากรอกจำนวนเงินที่มากกว่า 0 และมีทศนิยมไม่เกิน 2 ตำแหน่ง"
            )

        val description = descriptionInput.trim()
        if (description.isEmpty()) {
            return TransactionValidationResult.Invalid(
                TransactionInputField.DESCRIPTION,
                "กรุณากรอกรายละเอียดรายการ"
            )
        }

        return TransactionValidationResult.Valid(
            amountSatang = amountSatang,
            description = description,
            note = noteInput.trim().takeIf { it.isNotEmpty() }
        )
    }
}
