package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class MonitorViewModel(private val repository: DatabaseRepository) : ViewModel() {

    // Initial Database Check
    init {
        viewModelScope.launch {
            repository.checkAndSeedDatabase()
            loadPinState()
        }
    }

    // Interactive States
    val allComputers: StateFlow<List<Computer>> = repository.allComputers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allActivityEvents: StateFlow<List<ActivityEvent>> = repository.allActivityEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBrowserHistory: StateFlow<List<BrowserHistory>> = repository.allBrowserHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSearchQueries: StateFlow<List<SearchQuery>> = repository.allSearchQueries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allKeystrokeLogs: StateFlow<List<KeystrokeLog>> = repository.allKeystrokeLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsbEvents: StateFlow<List<UsbEvent>> = repository.allUsbEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProcesses: StateFlow<List<ProcessInfo>> = repository.allProcesses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSnapshots: StateFlow<List<Snapshot>> = repository.allSnapshots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSettings: StateFlow<List<AdminSettings>> = repository.allSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Auth State
    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _isPinRequired = MutableStateFlow(true)
    val isPinRequired: StateFlow<Boolean> = _isPinRequired.asStateFlow()

    private var correctPin = "1234"

    // Filter Computer Selection state
    private val _selectedComputerFilter = MutableStateFlow("all")
    val selectedComputerFilter: StateFlow<String> = _selectedComputerFilter.asStateFlow()

    // Real-time toast notifications flow
    private val _realtimeNotification = MutableSharedFlow<String>(replay = 0)
    val realtimeNotification: SharedFlow<String> = _realtimeNotification.asSharedFlow()

    fun filterByComputer(computerId: String) {
        _selectedComputerFilter.value = computerId
    }

    private suspend fun loadPinState() {
        val pin = repository.getSetting("pin_access")
        if (pin != null) {
            correctPin = pin
        }
    }

    fun verifyPin(pin: String): Boolean {
        return if (pin == correctPin) {
            _isAuthenticated.value = true
            _loginError.value = null
            viewModelScope.launch {
                _realtimeNotification.emit("Administrative Session SECURED. Encryption protocol activated.")
            }
            true
        } else {
            _loginError.value = "Invalid Administration Key PIN. Access Denied."
            false
        }
    }

    fun logout() {
        _isAuthenticated.value = false
        _loginError.value = null
        viewModelScope.launch {
            _realtimeNotification.emit("Administrative lock engaged.")
        }
    }

    fun updateSetting(key: String, value: String) {
        viewModelScope.launch {
            repository.insertSetting(key, value)
            if (key == "pin_access") {
                correctPin = value
            }
            _realtimeNotification.emit("System settings synchronized successfully.")
        }
    }

    fun generateNewActivity(computerId: String, appName: String, windowTitle: String) {
        viewModelScope.launch {
            repository.generateNewActivity(computerId, appName, windowTitle)
            _realtimeNotification.emit("Activity captured: [$computerId] opened $appName")
        }
    }

    fun triggerUsbPlug(computerId: String, driveName: String, isConnect: Boolean) {
        viewModelScope.launch {
            repository.triggerUsbPlug(computerId, driveName, isConnect)
            val eventStr = if (isConnect) "USB Drive Connected" else "USB Drive Safely Removed"
            _realtimeNotification.emit("ALERT: [$computerId] $eventStr: $driveName")
        }
    }

    fun simulateNewTelemetry() {
        viewModelScope.launch {
            val list = allComputers.value
            if (list.isEmpty()) return@launch
            
            // Pick a random computer
            val computer = list.random()
            val apps = listOf(
                Pair("chrome.exe", "Vercel Build Status - Success"),
                Pair("chrome.exe", "Netlify Deployment: main branch success"),
                Pair("code.exe", "AppDatabase.kt (Writing DAO Query Structures)"),
                Pair("slack.exe", "Slack - #security-alerts"),
                Pair("git.exe", "git push origin production --force-with-lease")
            )
            val selectedApp = apps.random()
            
            repository.generateNewActivity(computer.computerId, selectedApp.first, selectedApp.second)
            
            // Randomly simulate searches or keystrokes
            if (Random.nextBoolean()) {
                val mockQueries = listOf(
                    "how to secure AES.GCM encryption keys on android",
                    "best practices for vercel edge networks architecture",
                    "sqlite dynamic encryption triggers"
                )
                val sq = SearchQuery(0, computer.computerId, listOf("Google", "Bing").random(), mockQueries.random(), System.currentTimeMillis())
                repository.triggerSampleKeystroke(computer.computerId, "Typing: ${sq.query}")
                _realtimeNotification.emit("Keystrokes log updated for ${computer.computerId}")
            }
        }
    }
}

class MonitorViewModelFactory(private val repository: DatabaseRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MonitorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MonitorViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
