package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Computer::class,
        ActivityEvent::class,
        BrowserHistory::class,
        SearchQuery::class,
        KeystrokeLog::class,
        UsbEvent::class,
        ProcessInfo::class,
        Snapshot::class,
        AdminSettings::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MonitorDatabase : RoomDatabase() {

    abstract fun monitorDao(): MonitorDao

    companion object {
        @Volatile
        private var INSTANCE: MonitorDatabase? = null

        fun getDatabase(context: Context): MonitorDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MonitorDatabase::class.java,
                    "endex_monitor_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
