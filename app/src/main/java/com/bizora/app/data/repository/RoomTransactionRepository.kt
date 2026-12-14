package com.bizora.app.data.repository

import com.bizora.app.data.local.TransactionDao
import com.bizora.app.data.local.TransactionEntity
import com.bizora.app.data.local.TransactionType

class RoomTransactionRepository(
    private val transactionDao: TransactionDao,
    private val currentTimeMillis: () -> Long = System::currentTimeMillis
) : TransactionRepository {

    override suspend fun save(
        type: TransactionType,
        amountSatang: Long,
        transactionDate: Long,
        description: String,
        note: String?
    ): Long {
        require(amountSatang > 0L) { "Amount must be positive." }
        require(description.isNotBlank()) { "Description must not be blank." }

        val timestamp = currentTimeMillis()
        return transactionDao.insert(
            TransactionEntity(
                type = type,
                amountSatang = amountSatang,
                transactionDate = transactionDate,
                description = description.trim(),
                note = note?.trim()?.takeIf { it.isNotEmpty() },
                createdAt = timestamp,
                updatedAt = timestamp
            )
        )
    }
}
