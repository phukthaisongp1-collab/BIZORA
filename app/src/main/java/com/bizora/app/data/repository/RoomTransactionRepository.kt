package com.bizora.app.data.repository

import com.bizora.app.data.local.TransactionDao
import com.bizora.app.data.local.TransactionEntity
import com.bizora.app.data.local.TransactionType
import kotlinx.coroutines.flow.Flow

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

    override fun observeHistory(): Flow<List<TransactionEntity>> =
        transactionDao.observeHistory()

    override suspend fun findById(id: Long): TransactionEntity? =
        transactionDao.findById(id)

    override suspend fun update(
        id: Long,
        type: TransactionType,
        amountSatang: Long,
        transactionDate: Long,
        description: String,
        note: String?
    ): Boolean {
        require(amountSatang > 0L) { "Amount must be positive." }
        require(description.isNotBlank()) { "Description must not be blank." }

        val existing = transactionDao.findById(id) ?: return false
        val nextTimestamp = maxOf(currentTimeMillis(), existing.updatedAt + 1L)
        val updated = existing.copy(
            type = type,
            amountSatang = amountSatang,
            transactionDate = transactionDate,
            description = description.trim(),
            note = note?.trim()?.takeIf { it.isNotEmpty() },
            updatedAt = nextTimestamp
        )
        return transactionDao.update(updated) == 1
    }

    override suspend fun delete(id: Long): Boolean {
        val existing = transactionDao.findById(id) ?: return false
        return transactionDao.delete(existing) == 1
    }
}
