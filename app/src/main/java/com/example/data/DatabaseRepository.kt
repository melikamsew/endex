package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlin.random.Random

class DatabaseRepository(private val dao: MonitorDao) {

    val allComputers: Flow<List<Computer>> = dao.getAllComputers()
    val allActivityEvents: Flow<List<ActivityEvent>> = dao.getAllActivityEvents()
    val allBrowserHistory: Flow<List<BrowserHistory>> = dao.getAllBrowserHistory()
    val allSearchQueries: Flow<List<SearchQuery>> = dao.getAllSearchQueries()
    val allKeystrokeLogs: Flow<List<KeystrokeLog>> = dao.getAllKeystrokeLogs()
    val allUsbEvents: Flow<List<UsbEvent>> = dao.getAllUsbEvents()
    val allProcesses: Flow<List<ProcessInfo>> = dao.getAllProcesses()
    val allSnapshots: Flow<List<Snapshot>> = dao.getAllSnapshots()
    val allSettings: Flow<List<AdminSettings>> = dao.getAllSettings()

    fun getActivityByComputer(id: String): Flow<List<ActivityEvent>> = dao.getActivityEventsByComputer(id)
    fun getBrowserByComputer(id: String): Flow<List<BrowserHistory>> = dao.getBrowserHistoryByComputer(id)
    fun getProcessesByComputer(id: String): Flow<List<ProcessInfo>> = dao.getProcessesByComputer(id)
    fun getSnapshotsByComputer(id: String): Flow<List<Snapshot>> = dao.getSnapshotsByComputer(id)

    suspend fun updateComputer(computer: Computer) = dao.updateComputer(computer)
    suspend fun insertSetting(key: String, value: String) = dao.insertSetting(AdminSettings(key, value))

    suspend fun getSetting(key: String): String? {
        return dao.getSettingValue(key)?.value
    }

    suspend fun generateNewActivity(computerId: String, appName: String, windowTitle: String) {
        val event = ActivityEvent(
            computerId = computerId,
            type = "app_activity",
            appName = appName,
            windowTitle = windowTitle,
            timestamp = System.currentTimeMillis()
        )
        dao.insertActivityEvents(listOf(event))
        
        // Update last seen
        val comp = dao.getComputerById(computerId)
        if (comp != null) {
            dao.updateComputer(comp.copy(lastSeen = System.currentTimeMillis(), isOnline = true, score = comp.score + 5))
        }
    }

    suspend fun triggerUsbPlug(computerId: String, driveName: String, isConnect: Boolean) {
        val event = UsbEvent(
            computerId = computerId,
            drive = driveName,
            event = if (isConnect) "USB Connected" else "Removed",
            timestamp = System.currentTimeMillis()
        )
        dao.insertUsbEvents(listOf(event))
    }

    suspend fun triggerSampleKeystroke(computerId: String, text: String) {
        val log = KeystrokeLog(
            computerId = computerId,
            keys = text,
            length = text.length,
            timestamp = System.currentTimeMillis()
        )
        dao.insertKeystrokes(listOf(log))
    }

    // Populate database with mock metrics if empty
    suspend fun checkAndSeedDatabase() {
        val existing = allComputers.first()
        if (existing.isNotEmpty()) return

        // 1. Seed Computers
        val now = System.currentTimeMillis()
        val computers = listOf(
            Computer("DESKTOP-HQ-ADM", "Administrator", "Windows 11 Enterprise", "192.168.1.15", "82.165.48.9", "admin.corp.endex", true, now, 185),
            Computer("LAPTOP-DEV-04", "alex.smith", "Windows 11 Professional", "192.168.1.34", "82.165.48.9", "alex-laptop.corp.endex", true, now - 4 * 60 * 1000, 245),
            Computer("WORKSTATION-MKT", "samantha.marketing", "Windows 10 Pro", "192.168.1.112", "82.165.48.9", "sam-wks.corp.endex", false, now - 45 * 60 * 1000, 110),
            Computer("TERMINAL-SALES", "pos_user_3", "Windows 10 IoT LTSC", "192.168.4.15", "91.200.44.11", "pos-3.retail.endex", true, now - 1 * 60 * 1000, 312),
            Computer("SERVER-INTEG-01", "SYSTEM", "Windows Server 2022", "10.0.8.4", "82.165.48.9", "ci-build.corp.endex", false, now - 6 * 3600 * 1000, 95)
        )
        dao.insertComputers(computers)

        // 2. Seed Activity Events
        val events = listOf(
            ActivityEvent(0, "DESKTOP-HQ-ADM", "login", "System Startup", "Windows Shell Initialization", now - 2 * 3600 * 1000),
            ActivityEvent(0, "DESKTOP-HQ-ADM", "app_activity", "Slack", "Slack - #general", now - 10 * 60 * 1000),
            ActivityEvent(0, "DESKTOP-HQ-ADM", "app_activity", "chrome.exe", "Google Sheets - Q2 Security Audit", now - 5 * 60 * 1000),
            ActivityEvent(0, "DESKTOP-HQ-ADM", "app_activity", "mstsc.exe", "Remote Desktop - core-db-pri.internal", now - 12000),
            
            ActivityEvent(0, "LAPTOP-DEV-04", "login", "System Startup", "Windows Developer Login Success", now - 5 * 3600 * 1000),
            ActivityEvent(0, "LAPTOP-DEV-04", "app_activity", "code.exe", "MainActivity.kt - EndexMonitorApp - VS Code", now - 6 * 60 * 1000),
            ActivityEvent(0, "LAPTOP-DEV-04", "app_activity", "git-bash.exe", "git commit -m \"implement full local encryption check\"", now - 4 * 60 * 1000),
            
            ActivityEvent(0, "WORKSTATION-MKT", "login", "Secure Logon", "Domain Authenticated", now - 8 * 3600 * 1000),
            ActivityEvent(0, "WORKSTATION-MKT", "app_activity", "Photoshop.exe", "Banner_Q2_Final_v3.psd (RGB/8) *", now - 55 * 60 * 1000),
            ActivityEvent(0, "WORKSTATION-MKT", "logout", "Logoff", "User Logged Off Gracefully", now - 45 * 60 * 1000),
            
            ActivityEvent(0, "TERMINAL-SALES", "login", "Auto Logon", "Point of Sale (Retail Shell)", now - 12 * 3600 * 1000),
            ActivityEvent(0, "TERMINAL-SALES", "app_activity", "pos_checkout.exe", "Basket Checkout ID: #990142", now - 7 * 60 * 1000),
            ActivityEvent(0, "TERMINAL-SALES", "app_activity", "chrome.exe", "Retail ERP Dashboard v4.2", now - 1 * 60 * 1000)
        )
        dao.insertActivityEvents(events)

        // 3. Seed Browser History
        val history = listOf(
            BrowserHistory(0, "DESKTOP-HQ-ADM", "Google Chrome", "Endex Security - Admin console", "https://admin.endex.io/consoles/main-view", now - 35 * 60 * 1000),
            BrowserHistory(0, "DESKTOP-HQ-ADM", "Google Chrome", "Vercel Dashboard - Deployments", "https://vercel.com/endex-teams/projects/dashboard", now - 20 * 60 * 1000),
            BrowserHistory(0, "DESKTOP-HQ-ADM", "Google Chrome", "AWS Security Hub Manager", "https://console.aws.amazon.com/securityhub/home", now - 8 * 60 * 1000),
            
            BrowserHistory(0, "LAPTOP-DEV-04", "Microsoft Edge", "StackOverflow - Compose Ripple Effects", "https://stackoverflow.com/questions/654921/compose-ripple-clickable", now - 2 * 3600 * 1000),
            BrowserHistory(0, "LAPTOP-DEV-04", "Google Chrome", "GitHub Pull Request #482", "https://github.com/endex-corp/monitor-agent/pulls/482", now - 25 * 60 * 1000),
            BrowserHistory(0, "LAPTOP-DEV-04", "Google Chrome", "Compose Material You Specs", "https://m3.material.io/components", now - 8 * 60 * 1000),
            
            BrowserHistory(0, "WORKSTATION-MKT", "Google Chrome", "Canva Team Space Workspace", "https://canva.com/design/DAE991K2", now - 3 * 3600 * 1000),
            BrowserHistory(0, "WORKSTATION-MKT", "Google Chrome", "Facebook Ads Business Manager", "https://business.facebook.com/campaigns/q2-target", now - 2 * 3600 * 1000),
            
            BrowserHistory(0, "TERMINAL-SALES", "Chromium Embedded", "Endex Retail Gateway Admin", "http://localhost:8080/terminal/config", now - 10 * 3600 * 1000)
        )
        dao.insertBrowserHistory(history)

        // 4. Seed Search Queries
        val queries = listOf(
            SearchQuery(0, "DESKTOP-HQ-ADM", "Google", "Vercel serverless functions timeout limits", now - 45 * 60 * 1000),
            SearchQuery(0, "DESKTOP-HQ-ADM", "Google", "How to deploy react tailwind to netlify", now - 22 * 60 * 1000),
            SearchQuery(0, "LAPTOP-DEV-04", "Google", "room database ksp vs kapt build times", now - 8 * 3600 * 1000),
            SearchQuery(0, "LAPTOP-DEV-04", "YouTube", "Jetpack Compose dynamic multiplatform architecture tutorial", now - 3 * 3600 * 1000),
            SearchQuery(0, "WORKSTATION-MKT", "Bing", "copyright free illustrations high resolution pack", now - 4 * 3600 * 1000)
        )
        dao.insertSearchQueries(queries)

        // 5. Seed Keystrokes
        val keystrokes = listOf(
            KeystrokeLog(0, "DESKTOP-HQ-ADM", "admin_pwd_corp_1234_safe!", 25, now - 62 * 60 * 1000),
            KeystrokeLog(0, "DESKTOP-HQ-ADM", "npm run build && vercel --prod", 32, now - 21 * 60 * 1000),
            KeystrokeLog(0, "LAPTOP-DEV-04", "git commit -am \"fix: optimize frame serialization buffers to prevent lag\"", 68, now - 15 * 60 * 1000),
            KeystrokeLog(0, "LAPTOP-DEV-04", "val cipher = Cipher.getInstance(\"AES/GCM/NoPadding\")", 53, now - 40 * 60 * 1000)
        )
        dao.insertKeystrokes(keystrokes)

        // 6. Seed USB Events
        val usbList = listOf(
            UsbEvent(0, "DESKTOP-HQ-ADM", "F:\\ (Backup Drive 4TB)", "USB Connected", now - 42 * 60 * 1000),
            UsbEvent(0, "DESKTOP-HQ-ADM", "F:\\ (Backup Drive 4TB)", "Removed", now - 31 * 60 * 1000),
            UsbEvent(0, "LAPTOP-DEV-04", "E:\\ (Sandisk Extreme Pro 256G)", "USB Connected", now - 10 * 3600 * 1000),
            UsbEvent(0, "TERMINAL-SALES", "G:\\ (Unrecognized Flash Drive)", "USB Connected", now - 30 * 60 * 1000)
        )
        dao.insertUsbEvents(usbList)

        // 7. Seed Processes
        val processes = listOf(
            ProcessInfo(0, "DESKTOP-HQ-ADM", "chrome.exe", false, now),
            ProcessInfo(0, "DESKTOP-HQ-ADM", "slack.exe", false, now),
            ProcessInfo(0, "DESKTOP-HQ-ADM", "mstsc.exe", true, now),
            ProcessInfo(0, "DESKTOP-HQ-ADM", "explorer.exe", false, now),
            ProcessInfo(0, "DESKTOP-HQ-ADM", "cmd.exe", true, now),
            
            ProcessInfo(0, "LAPTOP-DEV-04", "code.exe", false, now),
            ProcessInfo(0, "LAPTOP-DEV-04", "chrome.exe", false, now),
            ProcessInfo(0, "LAPTOP-DEV-04", "git-bash.exe", true, now),
            ProcessInfo(0, "LAPTOP-DEV-04", "node.exe", false, now),
            
            ProcessInfo(0, "TERMINAL-SALES", "pos_checkout.exe", true, now),
            ProcessInfo(0, "TERMINAL-SALES", "explorer.exe", false, now),
            ProcessInfo(0, "TERMINAL-SALES", "unauthorized_p2p.exe", true, now) // Critical alert process!
        )
        dao.insertProcesses(processes)

        // 8. Seed Snapshots
        val snapshots = listOf(
            Snapshot(0, "DESKTOP-HQ-ADM", "screen", 1, now - 15 * 60 * 1000),
            Snapshot(0, "DESKTOP-HQ-ADM", "webcam", 11, now - 15 * 60 * 1000),
            Snapshot(0, "DESKTOP-HQ-ADM", "screen", 2, now - 5 * 60 * 1000),
            Snapshot(0, "DESKTOP-HQ-ADM", "webcam", 12, now - 5 * 60 * 1000),
            
            Snapshot(0, "LAPTOP-DEV-04", "screen", 3, now - 12 * 60 * 1000),
            Snapshot(0, "LAPTOP-DEV-04", "webcam", 13, now - 12 * 60 * 1000),
            Snapshot(0, "LAPTOP-DEV-04", "screen", 4, now - 2 * 60 * 1000),
            
            Snapshot(0, "WORKSTATION-MKT", "screen", 5, now - 52 * 60 * 1000),
            
            Snapshot(0, "TERMINAL-SALES", "screen", 6, now - 3 * 60 * 1000),
            Snapshot(0, "TERMINAL-SALES", "webcam", 14, now - 3 * 60 * 1000)
        )
        dao.insertSnapshots(snapshots)

        // 9. Seed Settings
        dao.insertSetting(AdminSettings("dark_mode", "true"))
        dao.insertSetting(AdminSettings("notifications", "true"))
        dao.insertSetting(AdminSettings("encryption_key", "ENDEX_E2E_AES_256_KEY_PROD"))
        dao.insertSetting(AdminSettings("auto_refresh", "true"))
        dao.insertSetting(AdminSettings("pin_access", "1234"))
        dao.insertSetting(AdminSettings("encryption_enabled", "true"))
    }
}
