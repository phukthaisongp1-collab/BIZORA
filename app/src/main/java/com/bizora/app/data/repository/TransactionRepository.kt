package com.bizora.app.data.repository

import com.bizora.app.data.local.TransactionEntity
import com.bizora.app.data.local.TransactionType
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    suspend fun save(
        type: TransactionType,
        amountSatang: Long,
        transactionDate: Long,
        description: String,
        note: String?,
        expenseItemId: Long? = null,
        quantityKg: Long? = null
    ): Long

    fun observeHistory(): Flow<List<TransactionEntity>>

    suspend fun findById(id: Long): TransactionEntity?

    suspend fun update(
        id: Long,
        type: TransactionType,
        amountSatang: Long,
        transactionDate: Long,
        description: String,
        note: String?,
        expenseItemId: Long? = null,
        quantityKg: Long? = null
    ): Boolean

    suspend fun delete(id: Long): Boolean
}
