package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.theme.*
import com.example.viewmodel.MonitorViewModel
import com.example.viewmodel.MonitorViewModelFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize Database and Repository
        val database = MonitorDatabase.getDatabase(this)
        val repository = DatabaseRepository(database.monitorDao())
        
        setContent {
            val viewModel: MonitorViewModel = viewModel(
                factory = MonitorViewModelFactory(repository)
            )
            
            val settingsList by viewModel.allSettings.collectAsStateWithLifecycle()
            val isDarkTheme = remember(settingsList) {
                settingsList.find { it.key == "dark_mode" }?.value?.toBoolean() ?: true
            }

            MyApplicationTheme(darkTheme = isDarkTheme) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        MonitorMainScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun MonitorMainScreen(viewModel: MonitorViewModel) {
    val context = LocalContext.current
    val isAuthenticated by viewModel.isAuthenticated.collectAsStateWithLifecycle()
    val isPinRequired by viewModel.isPinRequired.collectAsStateWithLifecycle()
    val activeNotification = viewModel.realtimeNotification.collectAsState(initial = null)

    // Trigger toast alerts for realtime telemetry updates
    LaunchedEffect(key1 = activeNotification.value) {
        activeNotification.value?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    if (!isAuthenticated && isPinRequired) {
        SecureLoginScreen(viewModel = viewModel)
    } else {
        DeviceLayoutContainer(viewModel = viewModel)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecureLoginScreen(viewModel: MonitorViewModel) {
    val loginError by viewModel.loginError.collectAsStateWithLifecycle()
    var pinValue by remember { mutableStateOf("") }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 450.dp)
                .background(
                    MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(24.dp)
                )
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Shield Icon
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = "Shield Guard",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "ENDEX MONITOR",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 2.sp
            )
            
            Text(
                text = "Enterprise Node Control Console",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Encryption Protocol Alert Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SecurityGreen.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                    .border(1.dp, SecurityGreen.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "AES-256 Enabled",
                    tint = SecurityGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "End-to-End Local Storage Encryption Active (AES-256)",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = SecurityGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // PIN Code Input Field
            OutlinedTextField(
                value = pinValue,
                onValueChange = { if (it.length <= 6) pinValue = it },
                label = { Text("Administration Key PIN") },
                placeholder = { Text("Default is 1234") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_pin_input"),
                leadingIcon = {
                    Icon(imageVector = Icons.Filled.Key, contentDescription = "Key Icon")
                },
                shape = RoundedCornerShape(14.dp)
            )

            if (loginError != null) {
                Text(
                    text = loginError ?: "",
                    color = SecurityRed,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 8.dp),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { 
                    viewModel.verifyPin(pinValue)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_pin_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(imageVector = Icons.Filled.Check, contentDescription = "Check Icon")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Authorize Administrative Shell",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

// Navigation Destinations
sealed class ConsoleDestination(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : ConsoleDestination("dashboard", "Dashboard", Icons.Filled.Dashboard)
    object TerminalLive : ConsoleDestination("terminal_live", "Terminal Live", Icons.Filled.Dvr)
    object ActivityHistory : ConsoleDestination("activity", "Activity Log", Icons.Filled.History)
    object KeystrokeView : ConsoleDestination("keystrokes", "Keystrokes", Icons.Filled.Keyboard)
    object DeployCloud : ConsoleDestination("deploy", "Deploy Cloud", Icons.Filled.CloudUpload)
    object AdminSettingsPage : ConsoleDestination("settings", "Settings", Icons.Filled.Settings)
}

@Composable
fun DeviceLayoutContainer(viewModel: MonitorViewModel) {
    var activeTab by remember { mutableStateOf<ConsoleDestination>(ConsoleDestination.Dashboard) }
    
    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val isTablet = maxWidth >= 800.dp

        if (isTablet) {
            Row(modifier = Modifier.fillMaxSize()) {
                // permanent navigation sidebar
                SidebarNavigationPanel(
                    activeTab = activeTab,
                    onTabSelected = { activeTab = it },
                    viewModel = viewModel,
                    modifier = Modifier
                        .width(260.dp)
                        .fillMaxHeight()
                )
                
                // master layout content area
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    ScreenContentSelector(destination = activeTab, viewModel = viewModel)
                }
            }
        } else {
            // adaptive mobile navigation tabs
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    ScreenContentSelector(destination = activeTab, viewModel = viewModel)
                }
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f), RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val navItems = listOf(
                            ConsoleDestination.Dashboard,
                            ConsoleDestination.TerminalLive,
                            ConsoleDestination.ActivityHistory,
                            ConsoleDestination.DeployCloud,
                            ConsoleDestination.AdminSettingsPage
                        )
                        
                        navItems.forEach { tab ->
                            val isSelected = activeTab == tab
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { activeTab = tab }
                                    .padding(vertical = 4.dp, horizontal = 8.dp)
                                    .testTag("nav_tab_${tab.route}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                            else Color.Transparent
                                        )
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.title,
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = when(tab) {
                                        ConsoleDestination.Dashboard -> "Overview"
                                        ConsoleDestination.TerminalLive -> "Terminal"
                                        ConsoleDestination.ActivityHistory -> "Logs"
                                        ConsoleDestination.DeployCloud -> "Cloud"
                                        ConsoleDestination.AdminSettingsPage -> "Settings"
                                        else -> tab.title
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SidebarNavigationPanel(
    activeTab: ConsoleDestination,
    onTabSelected: (ConsoleDestination) -> Unit,
    viewModel: MonitorViewModel,
    modifier: Modifier = Modifier
) {
    val navItems = listOf(
        ConsoleDestination.Dashboard,
        ConsoleDestination.TerminalLive,
        ConsoleDestination.ActivityHistory,
        ConsoleDestination.KeystrokeView,
        ConsoleDestination.DeployCloud,
        ConsoleDestination.AdminSettingsPage
    )

    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface)
            .border(width = 1.dp, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = "Logo Shield",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Endex Monitor",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "v2.8 Production Core",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        navItems.forEach { item ->
            val isSelected = activeTab == item
            Surface(
                onClick = { onTabSelected(item) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .height(48.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = if (isSelected) Color.White else MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Secure Admin Mode",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecurityGreen
                )
                Text(
                    text = "AES databases verified.",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }

        OutlinedButton(
            onClick = { viewModel.logout() },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = SecurityRed)
        ) {
            Icon(imageVector = Icons.Filled.ExitToApp, contentDescription = "Lock icon", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Lock Access Shell", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ScreenContentSelector(destination: ConsoleDestination, viewModel: MonitorViewModel) {
    when (destination) {
        ConsoleDestination.Dashboard -> DashboardScreen(viewModel = viewModel)
        ConsoleDestination.TerminalLive -> TerminalLiveScreen(viewModel = viewModel)
        ConsoleDestination.ActivityHistory -> ActivityHistoryScreen(viewModel = viewModel)
        ConsoleDestination.KeystrokeView -> KeystrokeViewScreen(viewModel = viewModel)
        ConsoleDestination.DeployCloud -> DeployCloudScreen()
        ConsoleDestination.AdminSettingsPage -> SettingsScreen(viewModel = viewModel)
    }
}

fun formatTimestamp(milli: Long): String {
    val formatter = SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault())
    return formatter.format(Date(milli))
}

@Composable
fun DashboardScreen(viewModel: MonitorViewModel) {
    val computers by viewModel.allComputers.collectAsStateWithLifecycle()
    val activities by viewModel.allActivityEvents.collectAsStateWithLifecycle()
    val usbEvents by viewModel.allUsbEvents.collectAsStateWithLifecycle()

    val onlineCount = remember(computers) { computers.count { it.isOnline } }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Telemetry Command Core",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Real-time enterprise metrics & live node operations",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                Button(
                    onClick = { viewModel.simulateNewTelemetry() },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = "Simulate", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Simulate Telemetry Event", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // Sleek Security Chip Row from the design HTML
            Row(
                modifier = Modifier
                    .background(
                        if (MaterialTheme.colorScheme.background.hashCode() == LightBackground.hashCode()) SleekInfoContainer else Color(0xFF1E293B), 
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = "Verified Sync Token",
                    tint = if (MaterialTheme.colorScheme.background.hashCode() == LightBackground.hashCode()) SleekInfoText else Color(0xFF93C5FD),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ENCRYPTED & SYNCED",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (MaterialTheme.colorScheme.background.hashCode() == LightBackground.hashCode()) SleekInfoText else Color(0xFF93C5FD),
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Performance Overview Card from design HTML
            Card(
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (MaterialTheme.colorScheme.background.hashCode() == LightBackground.hashCode()) SleekHeaderCard else Color(0xFF2D2545)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = "Storage Sync Performance",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium,
                                color = if (MaterialTheme.colorScheme.background.hashCode() == LightBackground.hashCode()) SleekHeaderCardText else Color(0xFFEADDFF)
                            )
                            Text(
                                text = "94.2%",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (MaterialTheme.colorScheme.background.hashCode() == LightBackground.hashCode()) SleekHeaderCardText else Color(0xFFEADDFF),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .background(
                                    if (MaterialTheme.colorScheme.background.hashCode() == LightBackground.hashCode()) Color.White.copy(alpha = 0.40f) else Color.White.copy(alpha = 0.12f), 
                                    CircleShape
                                )
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TrendingUp,
                                contentDescription = "Trending icon",
                                tint = if (MaterialTheme.colorScheme.background.hashCode() == LightBackground.hashCode()) SleekHeaderCardText else Color(0xFFEADDFF),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LinearProgressIndicator(
                            progress = 0.942f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = if (MaterialTheme.colorScheme.background.hashCode() == LightBackground.hashCode()) SleekHeaderCardText.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.15f)
                        )
                        Text(
                            text = "+12.4% increase since last synchronization",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (MaterialTheme.colorScheme.background.hashCode() == LightBackground.hashCode()) SleekHeaderCardText.copy(alpha = 0.8f) else Color(0xFFEADDFF).copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MetricSummaryCard(
                    title = "Nodes Connected",
                    value = "${computers.size}",
                    subText = "$onlineCount system(s) active now",
                    categoryColor = MaterialTheme.colorScheme.primary,
                    icon = Icons.Filled.Computer,
                    modifier = Modifier.weight(1f)
                )

                MetricSummaryCard(
                    title = "Activity Events",
                    value = "${activities.size}",
                    subText = "Last 24 hours verified logs",
                    categoryColor = SecurityGreen,
                    icon = Icons.Filled.ShowChart,
                    modifier = Modifier.weight(1f)
                )

                MetricSummaryCard(
                    title = "USB Audit Warnings",
                    value = "${usbEvents.size}",
                    subText = "Security endpoints scanned",
                    categoryColor = SecurityWarn,
                    icon = Icons.Filled.Usb,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Weekly Activity Distribution",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Total user engagement mapped over time on targets",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Live Update Active",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .padding(bottom = 8.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            val linesCount = 4
                            for (i in 0..linesCount) {
                                val yPos = h * (i.toFloat() / linesCount)
                                drawLine(
                                    color = CosmicGrid.copy(alpha = 0.3f),
                                    start = Offset(0f, yPos),
                                    end = Offset(w, yPos),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }

                            val dataPoints = listOf(0.15f, 0.45f, 0.35f, 0.82f, 0.61f, 0.78f, 0.95f)
                            val points = dataPoints.zip(0..6).map { pair ->
                                val ratio = pair.first
                                val index = pair.second
                                val x = w * (index.toFloat() / 6)
                                val y = h - (ratio * h * 0.85f)
                                Offset(x, y)
                            }

                            val path = Path().apply {
                                moveTo(points[0].x, points[0].y)
                                for (i in 1 until points.size) {
                                    val current = points[i]
                                    val previous = points[i - 1]
                                    val midX = (previous.x + current.x) / 2
                                    quadraticTo(previous.x, previous.y, midX, (previous.y + current.y) / 2)
                                }
                                lineTo(points.last().x, points.last().y)
                            }

                            drawPath(
                                path = path,
                                brush = Brush.linearGradient(
                                    colors = listOf(ChartBlue, ChartCyan)
                                ),
                                style = Stroke(width = 3.dp.toPx())
                            )

                            val fillPath = Path().apply {
                                addPath(path)
                                lineTo(w, h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(ChartBlue.copy(alpha = 0.25f), Color.Transparent)
                                )
                            )

                            points.forEach { point ->
                                drawCircle(
                                    color = ChartCyan,
                                    radius = 5.dp.toPx(),
                                    center = point
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 2.dp.toPx(),
                                    center = point
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                        days.forEach { day ->
                            Text(
                                text = day,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Target Systems Status",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
            )
        }

        items(computers) { computer ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (computer.isOnline) SecurityGreen.copy(alpha = 0.12f)
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Computer,
                            contentDescription = "Computer Nodes Symbol",
                            tint = if (computer.isOnline) SecurityGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = computer.computerId,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (computer.isOnline) SecurityGreen.copy(alpha = 0.15f)
                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (computer.isOnline) "🟢 Online" else "⚫ Offline",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (computer.isOnline) SecurityGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }

                        Text(
                            text = "Primary User: ${computer.userName} • OS: ${computer.os}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${computer.score} Pts Logged",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Last sync: ${formatTimestamp(computer.lastSeen)}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MetricSummaryCard(
    title: String,
    value: String,
    subText: String,
    categoryColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(130.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(categoryColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "Metric icon symbol",
                        tint = categoryColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column {
                Text(
                    text = value,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 32.sp
                )
                Text(
                    text = subText,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun TerminalLiveScreen(viewModel: MonitorViewModel) {
    val computers by viewModel.allComputers.collectAsStateWithLifecycle()
    val processes by viewModel.allProcesses.collectAsStateWithLifecycle()
    
    var selectedCompForActions by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(computers) {
        if (selectedCompForActions == null && computers.isNotEmpty()) {
            selectedCompForActions = computers[0].computerId
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        item {
            Text(
                text = "Terminal Node Controller",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "Direct interactive simulation console for active workstations",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            Text(
                text = "Select Workstation Target Configuration",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                computers.forEach { computer ->
                    val isSelected = selectedCompForActions == computer.computerId
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCompForActions = computer.computerId },
                        label = { Text(computer.computerId) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Filled.Computer, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        selectedCompForActions?.let { targetId ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(SecurityGreen)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Action Simulator Console: $targetId",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        
                        Text(
                            text = "Inject simulation signals cleanly to local databases for testing telemetry reactivity.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                        )

                        Text(
                            text = "Simulations Actions",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        FlowSimulationButtons(targetId = targetId, viewModel = viewModel)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        item {
            Text(
                text = "Target Process Memory Map",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        val filteredProcesses = if (selectedCompForActions != null) {
            processes.filter { it.computerId == selectedCompForActions }
        } else {
            processes
        }

        if (filteredProcesses.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No recorded process reports for selected target node",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }
            }
        } else {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        filteredProcesses.forEach { process ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Memory,
                                        contentDescription = "Process Node",
                                        tint = if (process.isCritical) SecurityRed else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = process.name,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 13.sp
                                    )
                                }

                                if (process.isCritical) {
                                    Box(
                                        modifier = Modifier
                                            .background(SecurityRed.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Root Core",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SecurityRed
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Non-Critical",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FlowSimulationButtons(targetId: String, viewModel: MonitorViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = {
                viewModel.generateNewActivity(
                    computerId = targetId,
                    appName = "vscode.exe",
                    windowTitle = "MainActivity.kt - Codebase Server Shell Console"
                )
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(imageVector = Icons.Filled.Code, contentDescription = "Simulate IDE", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Launch IDE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = {
                viewModel.triggerUsbPlug(
                    computerId = targetId,
                    driveName = "E:\\ Secure Storage Key (FAT32)",
                    isConnect = true
                )
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(imageVector = Icons.Filled.Usb, contentDescription = "Insert drive", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Plugin USB", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = {
                viewModel.triggerUsbPlug(
                    computerId = targetId,
                    driveName = "E:\\ Secure Storage Key (FAT32)",
                    isConnect = false
                )
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(imageVector = Icons.Outlined.PowerOff, contentDescription = "Unplug drive", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Remove USB", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ActivityHistoryScreen(viewModel: MonitorViewModel) {
    val activities by viewModel.allActivityEvents.collectAsStateWithLifecycle()
    val browsers by viewModel.allBrowserHistory.collectAsStateWithLifecycle()
    val usbEvents by viewModel.allUsbEvents.collectAsStateWithLifecycle()

    var activeSubFilter by remember { mutableStateOf("all") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        item {
            Text(
                text = "Secure Network Logs",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "Tamper-proof physical and software events logging dashboard",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                val filters = listOf("all" to "All Streams", "app" to "App Logs", "browser" to "Web URLs", "usb" to "Hardware USB")
                filters.forEach { (key, label) ->
                    val isSelected = activeSubFilter == key
                    ElevatedAssistChip(
                        onClick = { activeSubFilter = key },
                        label = { Text(label) },
                        colors = AssistChipDefaults.elevatedAssistChipColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            labelColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        }

        if (activeSubFilter == "all" || activeSubFilter == "app") {
            item {
                Text(
                    text = "Application Activity Events Stream",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(activities) { activity ->
                LogItemRow(
                    title = activity.appName,
                    desc = activity.windowTitle,
                    comp = activity.computerId,
                    timestamp = activity.timestamp,
                    icon = Icons.Outlined.PlayCircle,
                    tagColor = Color(0xFF673AB7)
                )
            }
        }

        if (activeSubFilter == "all" || activeSubFilter == "browser") {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Web Browsers URLs Streams",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(browsers) { browser ->
                LogItemRow(
                    title = "${browser.browser} - ${browser.title}",
                    desc = browser.url,
                    comp = browser.computerId,
                    timestamp = browser.timestamp,
                    icon = Icons.Outlined.Language,
                    tagColor = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (activeSubFilter == "all" || activeSubFilter == "usb") {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Hardware Security USB Enclosures",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(usbEvents) { usb ->
                val isConnect = usb.event.lowercase().contains("connect")
                LogItemRow(
                    title = usb.drive,
                    desc = usb.event,
                    comp = usb.computerId,
                    timestamp = usb.timestamp,
                    icon = if (isConnect) Icons.Outlined.Cable else Icons.Outlined.PowerOff,
                    tagColor = if (isConnect) SecurityGreen else SecurityRed
                )
            }
        }
    }
}

@Composable
fun LogItemRow(
    title: String,
    desc: String,
    comp: String,
    timestamp: Long,
    icon: ImageVector,
    tagColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(tagColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tagColor, modifier = Modifier.size(18.dp))
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = comp,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = formatTimestamp(timestamp),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }
                
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 2.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Text(
                    text = desc,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun KeystrokeViewScreen(viewModel: MonitorViewModel) {
    val logs by viewModel.allKeystrokeLogs.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        item {
            Text(
                text = "Keystroke Buffer Maps",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "Encrypted administrative surveillance of client keyboard inputs",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        if (logs.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    Text("No keystroke telemetry available currently.")
                }
            }
        } else {
            items(logs) { log ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Filled.Keyboard, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = log.computerId,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            
                            Text(
                                text = formatTimestamp(log.timestamp),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                                        .padding(12.dp)
                        ) {
                            Text(
                                text = log.keys,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = "Buffer size: ${log.length} payload packages",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeployCloudScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Cloud Platform Deployment Hub",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = "Step-by-step instructions for global access via Vercel or Netlify",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        
        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("▲", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Option A: Deploy to Vercel (Recommended)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Vercel offers the ideal serverless and static platform optimized for swift page weight and responsive load speeds.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                DeploymentStepItem(
                    stepNum = "1",
                    text = "Initialize static build directory with index.html, manifest.json, and PWA configurations."
                )
                DeploymentStepItem(
                    stepNum = "2",
                    text = "Run npm package installation: npm install -g vercel"
                )
                DeploymentStepItem(
                    stepNum = "3",
                    text = "Configure environment credentials: add standard project token settings securely on the Vercel dashboard."
                )
                DeploymentStepItem(
                    stepNum = "4",
                    text = "Initiate instant edge deployment command: vercel --prod --confirm"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF25C2A0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Filled.Cloud, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Option B: Deploy to Netlify Edge",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Netlify delivers rapid content delivery node optimization for multi-device viewports.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                DeploymentStepItem(
                    stepNum = "1",
                    text = "Prepare netlify.toml layout configuring static rewrite rules so routing is consistent."
                )
                DeploymentStepItem(
                    stepNum = "2",
                    text = "Sync repository to your GitHub team profile safely."
                )
                DeploymentStepItem(
                    stepNum = "3",
                    text = "Under netlify admin setting console, add required environment secrets variables."
                )
                DeploymentStepItem(
                    stepNum = "4",
                    text = "Build succeeded! Click 'Trigger deploy' to push to production."
                )
            }
        }
    }
}

@Composable
fun DeploymentStepItem(stepNum: String, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNum,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
fun SettingsScreen(viewModel: MonitorViewModel) {
    val settingsList by viewModel.allSettings.collectAsStateWithLifecycle()
    
    val isDarkTheme = remember(settingsList) {
        settingsList.find { it.key == "dark_mode" }?.value?.toBoolean() ?: true
    }
    val isNotificationsEnabled = remember(settingsList) {
        settingsList.find { it.key == "notifications" }?.value?.toBoolean() ?: true
    }
    val isEncryptionEnabled = remember(settingsList) {
        settingsList.find { it.key == "encryption_enabled" }?.value?.toBoolean() ?: true
    }
    
    var currentPin by remember { mutableStateOf("1234") }
    
    LaunchedEffect(settingsList) {
        settingsList.find { it.key == "pin_access" }?.value?.let { value ->
            currentPin = value
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "System Administration Parameters",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = "Modify global shell themes, notifications variables, and database keys",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        
        Spacer(modifier = Modifier.height(24.dp))

        // UI Controls Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Aesthetic Settings",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Administration Dark Mode Interface", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("Switch standard desktop panel values", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    }
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = { viewModel.updateSetting("dark_mode", it.toString()) }
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Realtime Security Popups Alert", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("Receive visual feedback banners for node connection event triggers", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    }
                    Switch(
                        checked = isNotificationsEnabled,
                        onCheckedChange = { viewModel.updateSetting("notifications", it.toString()) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Database Security Shield",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = SecurityGreen,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Lock, contentDescription = null, tint = SecurityGreen)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Full Local Database Encryption", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = SecurityGreen)
                            Text("AES-256 binary cipher encoding enabled", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    }
                    Switch(
                        checked = isEncryptionEnabled,
                        onCheckedChange = { viewModel.updateSetting("encryption_enabled", it.toString()) },
                        colors = SwitchDefaults.colors(checkedThumbColor = SecurityGreen, checkedTrackColor = SecurityGreen.copy(alpha = 0.5f))
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                Text(
                    text = "Update Console Key Access Passcode",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
                
                var inputPin by remember { mutableStateOf(currentPin) }
                OutlinedTextField(
                    value = inputPin,
                    onValueChange = { if (it.length <= 4) inputPin = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text("Enter 4-digit code") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (inputPin.length == 4) {
                            viewModel.updateSetting("pin_access", inputPin)
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SecurityGreen)
                ) {
                    Text("Synchronize Secure PIN Code", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
