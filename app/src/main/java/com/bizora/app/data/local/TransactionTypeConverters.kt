package com.bizora.app.data.local

import androidx.room.TypeConverter

class TransactionTypeConverters {

    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)
}
