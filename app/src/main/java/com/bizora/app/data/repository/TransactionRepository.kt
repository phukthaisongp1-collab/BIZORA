package com.bizora.app.data.repository

import com.bizora.app.data.local.TransactionType

interface TransactionRepository {
    suspend fun save(
        type: TransactionType,
        amountSatang: Long,
        transactionDate: Long,
        description: String,
        note: String?
    ): Long
}
