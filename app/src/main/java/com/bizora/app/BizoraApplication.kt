package com.bizora.app

import android.app.Application
import androidx.room.Room
import com.bizora.app.data.local.BizoraDatabase

class BizoraApplication : Application() {

    val database: BizoraDatabase by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        Room.databaseBuilder(
            applicationContext,
            BizoraDatabase::class.java,
            "bizora.db"
        )
            .addMigrations(BizoraDatabase.MIGRATION_1_2)
            .build()
    }
}
