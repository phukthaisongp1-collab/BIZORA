package com.bizora.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseItemDao {
    @Query("SELECT * FROM expense_items WHERE isActive = 1 ORDER BY usageCount DESC, lastUsedAt DESC, name COLLATE NOCASE")
    fun observeActive(): Flow<List<ExpenseItemEntity>>

    @Query("SELECT * FROM expense_items ORDER BY isActive DESC, usageCount DESC, lastUsedAt DESC, name COLLATE NOCASE")
    fun observeAll(): Flow<List<ExpenseItemEntity>>

    @Query("SELECT * FROM expense_items WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): ExpenseItemEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: ExpenseItemEntity): Long

    @Update
    suspend fun update(item: ExpenseItemEntity): Int

    @Query("UPDATE expense_items SET usageCount = usageCount + 1, lastUsedAt = :usedAt WHERE id = :id")
    suspend fun recordUse(id: Long, usedAt: Long): Int

    @Query("UPDATE expense_items SET name = :name, normalizedName = :normalizedName WHERE id = :id")
    suspend fun rename(id: Long, name: String, normalizedName: String): Int

    @Query("UPDATE transactions SET description = :name WHERE expenseItemId = :id")
    suspend fun renameHistoricalDescriptions(id: Long, name: String): Int

    @Query("UPDATE expense_items SET isActive = 0 WHERE id = :id")
    suspend fun deactivate(id: Long): Int

    @Query("UPDATE expense_items SET entryMode = :mode WHERE id = :id")
    suspend fun updateMode(id: Long, mode: String): Int

    @Query("UPDATE transactions SET expenseItemId = :targetId, description = :targetName WHERE expenseItemId = :sourceId")
    suspend fun moveTransactions(sourceId: Long, targetId: Long, targetName: String): Int

    @Query("UPDATE expense_items SET usageCount = usageCount + (SELECT usageCount FROM expense_items WHERE id = :sourceId) WHERE id = :targetId")
    suspend fun combineUsage(sourceId: Long, targetId: Long): Int

    @Query("DELETE FROM expense_items WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}
