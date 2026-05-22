package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "computers")
data class Computer(
    @PrimaryKey val computerId: String,
    val userName: String,
    val os: String,
    val localIp: String,
    val publicIp: String,
    val hostName: String,
    val isOnline: Boolean,
    val lastSeen: Long,
    val score: Int
)

@Entity(tableName = "activity_events")
data class ActivityEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val computerId: String,
    val type: String, // "login", "logout", "app_activity"
    val appName: String,
    val windowTitle: String,
    val timestamp: Long
)

@Entity(tableName = "browser_history")
data class BrowserHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val computerId: String,
    val browser: String,
    val title: String,
    val url: String,
    val timestamp: Long
)

@Entity(tableName = "search_queries")
data class SearchQuery(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val computerId: String,
    val engine: String,
    val query: String,
    val timestamp: Long
)

@Entity(tableName = "keystroke_logs")
data class KeystrokeLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val computerId: String,
    val keys: String,
    val length: Int,
    val timestamp: Long
)

@Entity(tableName = "usb_events")
data class UsbEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val computerId: String,
    val drive: String,
    val event: String, // "Connected", "Removed"
    val timestamp: Long
)

@Entity(tableName = "process_info")
data class ProcessInfo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val computerId: String,
    val name: String,
    val isCritical: Boolean,
    val timestamp: Long
)

@Entity(tableName = "snapshots")
data class Snapshot(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val computerId: String,
    val type: String, // "screen", "webcam"
    val imagePlaceholderId: Int, // Refers to designed placeholder icons or mock visual indices
    val timestamp: Long
)

@Entity(tableName = "admin_settings")
data class AdminSettings(
    @PrimaryKey val key: String,
    val value: String
)
