package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MonitorDao {

    // Computers
    @Query("SELECT * FROM computers ORDER BY lastSeen DESC")
    fun getAllComputers(): Flow<List<Computer>>

    @Query("SELECT * FROM computers WHERE computerId = :id")
    suspend fun getComputerById(id: String): Computer?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComputers(computers: List<Computer>)

    @Update
    suspend fun updateComputer(computer: Computer)

    // Activity Events
    @Query("SELECT * FROM activity_events ORDER BY timestamp DESC")
    fun getAllActivityEvents(): Flow<List<ActivityEvent>>

    @Query("SELECT * FROM activity_events WHERE computerId = :computerId ORDER BY timestamp DESC")
    fun getActivityEventsByComputer(computerId: String): Flow<List<ActivityEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityEvents(events: List<ActivityEvent>)

    // Browser History
    @Query("SELECT * FROM browser_history ORDER BY timestamp DESC")
    fun getAllBrowserHistory(): Flow<List<BrowserHistory>>

    @Query("SELECT * FROM browser_history WHERE computerId = :computerId ORDER BY timestamp DESC")
    fun getBrowserHistoryByComputer(computerId: String): Flow<List<BrowserHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBrowserHistory(history: List<BrowserHistory>)

    // Search Queries
    @Query("SELECT * FROM search_queries ORDER BY timestamp DESC")
    fun getAllSearchQueries(): Flow<List<SearchQuery>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearchQueries(queries: List<SearchQuery>)

    // Keystroke Logs
    @Query("SELECT * FROM keystroke_logs ORDER BY timestamp DESC")
    fun getAllKeystrokeLogs(): Flow<List<KeystrokeLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKeystrokes(logs: List<KeystrokeLog>)

    // USB Events
    @Query("SELECT * FROM usb_events ORDER BY timestamp DESC")
    fun getAllUsbEvents(): Flow<List<UsbEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsbEvents(events: List<UsbEvent>)

    // Running Processes
    @Query("SELECT * FROM process_info ORDER BY timestamp DESC")
    fun getAllProcesses(): Flow<List<ProcessInfo>>

    @Query("SELECT * FROM process_info WHERE computerId = :computerId ORDER BY timestamp DESC")
    fun getProcessesByComputer(computerId: String): Flow<List<ProcessInfo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProcesses(processes: List<ProcessInfo>)

    // Snapshots
    @Query("SELECT * FROM snapshots ORDER BY timestamp DESC")
    fun getAllSnapshots(): Flow<List<Snapshot>>

    @Query("SELECT * FROM snapshots WHERE computerId = :computerId ORDER BY timestamp DESC")
    fun getSnapshotsByComputer(computerId: String): Flow<List<Snapshot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshots(snapshots: List<Snapshot>)

    // Settings
    @Query("SELECT * FROM admin_settings")
    fun getAllSettings(): Flow<List<AdminSettings>>

    @Query("SELECT * FROM admin_settings WHERE `key` = :key")
    suspend fun getSettingValue(key: String): AdminSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetting(setting: AdminSettings)
}
