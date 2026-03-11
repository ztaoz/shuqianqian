package com.qianqian.counter.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [RecognitionHistoryEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao

    companion object {
        private val migration1To2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE recognition_history ADD COLUMN manualModified INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE recognition_history ADD COLUMN unitPrice REAL NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE recognition_history ADD COLUMN extraFee REAL NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE recognition_history ADD COLUMN discount REAL NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE recognition_history ADD COLUMN totalAmount REAL NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE recognition_history ADD COLUMN storeName TEXT NOT NULL DEFAULT ''")
            }
        }

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(
                context = context,
                klass = AppDatabase::class.java,
                name = "qianqian-counter.db",
            )
                .addMigrations(migration1To2)
                .build()
    }
}
