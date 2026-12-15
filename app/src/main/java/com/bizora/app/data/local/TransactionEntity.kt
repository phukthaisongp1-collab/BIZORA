package com.bizora.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: TransactionType,
    val amountSatang: Long,
    val transactionDate: Long,
    val description: String,
    val note: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val expenseItemId: Long? = null,
    val quantityKg: Long? = null
)
