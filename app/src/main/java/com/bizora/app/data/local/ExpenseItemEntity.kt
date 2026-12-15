package com.bizora.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expense_items",
    indices = [Index(value = ["normalizedName"], unique = true)]
)
data class ExpenseItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val normalizedName: String,
    val entryMode: String,
    val isActive: Boolean = true,
    val usageCount: Long = 0,
    val lastUsedAt: Long = 0
) {
    companion object {
        const val MODE_AMOUNT_ONLY = "AMOUNT_ONLY"
        const val MODE_QUANTITY_KG = "QUANTITY_KG"

        fun normalizeName(value: String): String =
            value.trim().replace(Regex("\\s+"), " ").lowercase()
    }
}
