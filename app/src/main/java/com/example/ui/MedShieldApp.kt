package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.MedShieldBrandMark
import com.example.ui.components.MedShieldDrawerContent
import com.example.ui.components.MedShieldRoute
import com.example.ui.screens.*
import com.example.ui.theme.MedShieldPalette
import com.example.ui.viewmodel.MedShieldAiViewModel
import com.example.ui.viewmodel.MedShieldViewModel
import kotlinx.coroutines.launch

private val PrimaryBottomRoutes = listOf(
    MedShieldRoute.DASHBOARD to "Home",
    MedShieldRoute.PATIENTS to "Patients",
    MedShieldRoute.PHISHING to "Phishing",
    MedShieldRoute.TRAINING to "Training",
    MedShieldRoute.AI_ASSISTANT to "AI"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedShieldApp(
    viewModel: MedShieldViewModel,
    aiViewModel: MedShieldAiViewModel,
    activePalette: MedShieldPalette,
    darkMode: Boolean,
    authEmail: String,
    onSignOut: () -> Unit
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val currentRoute by viewModel.currentRoute.collectAsStateWithLifecycle()
    val pendingAiPrompt by viewModel.pendingAiPrompt.collectAsStateWithLifecycle()
    val aiState by aiViewModel.state.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(uiState.statusMessage, uiState.errorMessage) {
        val msg = uiState.errorMessage ?: uiState.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(
                message = msg,
                duration = if (uiState.errorMessage != null) SnackbarDuration.Long else SnackbarDuration.Short
            )
            viewModel.clearMessages()
        }
    }

    BackHandler(enabled = drawerState.isOpen || currentRoute != MedShieldRoute.DASHBOARD) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            viewModel.navigateTo(MedShieldRoute.DASHBOARD)
        }
    }

    val navigateToRoute: (MedShieldRoute) -> Unit = { route ->
        viewModel.navigateTo(route)
        scope.launch { drawerState.close() }
    }

    if (currentRoute == MedShieldRoute.PUBLIC_PREVIEW) {
        PublicWebsiteScreen(
            settings = uiState.settings,
            isAuthenticatedPreview = true,
            onBackToDashboard = { viewModel.navigateTo(MedShieldRoute.DASHBOARD) }
        )
        return
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            MedShieldDrawerContent(
                currentRoute = currentRoute,
                instituteName = uiState.settings.instituteName,
                unreadNotifications = uiState.unreadCount,
                onSelect = navigateToRoute
            )
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 700.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (isWideScreen) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.navigationBars)),
                        header = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("rail_menu_button")
                            ) {
                                Icon(Icons.Outlined.Menu, contentDescription = "Open full navigation menu")
                            }
                        }
                    ) {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PrimaryBottomRoutes.forEach { (route, shortLabel) ->
                                NavigationRailItem(
                                    selected = currentRoute == route,
                                    onClick = { viewModel.navigateTo(route) },
                                    icon = { Icon(route.icon, contentDescription = route.label) },
                                    label = { Text(shortLabel, maxLines = 1) },
                                    modifier = Modifier.testTag("rail_item_${route.name.lowercase()}")
                                )
                            }
                            HorizontalDivider(modifier = Modifier.width(36.dp).padding(vertical = 8.dp))
                            NavigationRailItem(
                                selected = currentRoute == MedShieldRoute.SECURITY_CENTER,
                                onClick = { viewModel.navigateTo(MedShieldRoute.SECURITY_CENTER) },
                                icon = { Icon(MedShieldRoute.SECURITY_CENTER.icon, contentDescription = "Security Center") },
                                label = { Text("Security", maxLines = 1) }
                            )
                            NavigationRailItem(
                                selected = currentRoute == MedShieldRoute.REPORTS,
                                onClick = { viewModel.navigateTo(MedShieldRoute.REPORTS) },
                                icon = { Icon(MedShieldRoute.REPORTS.icon, contentDescription = "Reports") },
                                label = { Text("Reports", maxLines = 1) }
                            )
                            NavigationRailItem(
                                selected = currentRoute == MedShieldRoute.INSTITUTE_SETTINGS,
                                onClick = { viewModel.navigateTo(MedShieldRoute.INSTITUTE_SETTINGS) },
                                icon = { Icon(MedShieldRoute.INSTITUTE_SETTINGS.icon, contentDescription = "Settings") },
                                label = { Text("Settings", maxLines = 1) }
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentWindowInsets = if (currentRoute == MedShieldRoute.AI_ASSISTANT) {
                        WindowInsets.safeDrawing
                    } else {
                        WindowInsets.statusBars.union(WindowInsets.navigationBars)
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("drawer_menu_button")
                                ) {
                                    Icon(Icons.Outlined.Menu, contentDescription = "Open navigation menu")
                                }
                            },
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MedShieldBrandMark(size = 28.dp)
                                    Column {
                                        Text(
                                            text = currentRoute.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = uiState.settings.instituteName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { viewModel.navigateTo(MedShieldRoute.NOTIFICATIONS) },
                                    modifier = Modifier.testTag("topbar_notifications_button")
                                ) {
                                    BadgedBox(
                                        badge = {
                                            if (uiState.unreadCount > 0) {
                                                Badge { Text("${uiState.unreadCount}") }
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Outlined.Notifications, contentDescription = "Notifications")
                                    }
                                }
                                IconButton(
                                    onClick = { viewModel.navigateTo(MedShieldRoute.THEMES) },
                                    modifier = Modifier.testTag("topbar_themes_button")
                                ) {
                                    Icon(Icons.Outlined.Palette, contentDescription = "Change theme")
                                }
                                IconButton(
                                    onClick = { viewModel.navigateTo(MedShieldRoute.PROFILE) },
                                    modifier = Modifier.testTag("topbar_profile_button")
                                ) {
                                    Icon(Icons.Outlined.AccountCircle, contentDescription = "My Profile")
                                }
                            }
                        )
                    },
                    bottomBar = {
                        if (!isWideScreen) {
                            NavigationBar(modifier = Modifier.testTag("bottom_nav_bar")) {
                                PrimaryBottomRoutes.forEach { (route, shortLabel) ->
                                    NavigationBarItem(
                                        selected = currentRoute == route,
                                        onClick = { viewModel.navigateTo(route) },
                                        icon = { Icon(route.icon, contentDescription = route.label) },
                                        label = { Text(shortLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        modifier = Modifier.testTag("nav_item_${route.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { padding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        when (currentRoute) {
                            MedShieldRoute.DASHBOARD -> DashboardScreen(
                                state = uiState,
                                onNavigate = { viewModel.navigateTo(it) },
                                onLoadDemo = { viewModel.loadDemoData() }
                            )

                            MedShieldRoute.PATIENTS -> PatientsScreen(
                                patients = uiState.patients,
                                doctors = uiState.doctors,
                                onSave = { existingId, patient -> viewModel.savePatient(existingId, patient) },
                                onDelete = { id -> viewModel.deleteRecord("patients", id, "Patient") }
                            )

                            MedShieldRoute.DOCTORS -> DoctorsScreen(
                                doctors = uiState.doctors,
                                departments = uiState.departments,
                                onSave = { doctor -> viewModel.saveDoctor(doctor) },
                                onUpdateStatus = { id, status -> viewModel.updateDoctorStatus(id, status) },
                                onDelete = { id -> viewModel.deleteRecord("doctors", id, "Doctor") }
                            )

                            MedShieldRoute.DEPARTMENTS -> DepartmentsScreen(
                                departments = uiState.departments,
                                doctors = uiState.doctors,
                                appointments = uiState.appointments,
                                onAdd = { name, head, desc, ext -> viewModel.addDepartment(name, head, desc, ext) },
                                onDelete = { id -> viewModel.deleteRecord("departments", id, "Department") }
                            )

                            MedShieldRoute.STAFF -> StaffScreen(
                                staff = uiState.staff,
                                onSave = { member -> viewModel.saveStaff(member) },
                                onUpdateStatus = { id, status -> viewModel.updateStaffStatus(id, status) },
                                onDelete = { id -> viewModel.deleteRecord("staff", id, "Staff member") }
                            )

                            MedShieldRoute.APPOINTMENTS -> AppointmentsScreen(
                                appointments = uiState.appointments,
                                departments = uiState.departments,
                                doctors = uiState.doctors,
                                patients = uiState.patients,
                                onBook = { appt -> viewModel.bookAppointment(appt) },
                                onUpdateStatus = { id, status -> viewModel.updateAppointmentStatus(id, status) },
                                onReschedule = { appt, newDate, newSlot -> viewModel.rescheduleAppointment(appt, newDate, newSlot) }
                            )

                            MedShieldRoute.PHISHING -> PhishingDetectorScreen(
                                scans = uiState.emailScans,
                                isBusy = uiState.isBusy,
                                onScan = { sender, replyTo, subject, body, attachments, onResult ->
                                    viewModel.scanAndSaveEmail(sender, replyTo, subject, body, attachments, onResult)
                                },
                                onAskAi = { scan, scanId, onDone ->
                                    viewModel.requestAiScanExplanation(scan, scanId, onDone)
                                },
                                onToggleFalsePositive = { id, flag -> viewModel.markFalsePositive(id, flag) },
                                onLogIncident = { title, summary ->
                                    viewModel.addIncident(title, "Phishing", "HIGH", summary)
                                }
                            )

                            MedShieldRoute.EMAIL_INTEGRATION -> EmailIntegrationScreen(
                                onOpenManualScanner = { viewModel.navigateTo(MedShieldRoute.PHISHING) }
                            )

                            MedShieldRoute.SECURITY_CENTER,
                            MedShieldRoute.INCIDENTS -> SecurityCenterScreen(
                                state = uiState,
                                onAddIncident = { title, cat, sev, sum -> viewModel.addIncident(title, cat, sev, sum) },
                                onUpdateIncidentStatus = { id, status -> viewModel.updateIncidentStatus(id, status) },
                                onDeleteIncident = { id -> viewModel.deleteRecord("securityIncidents", id, "Incident") }
                            )

                            MedShieldRoute.TRAINING -> TrainingModulesScreen(
                                onStartQuiz = { viewModel.navigateTo(MedShieldRoute.QUIZ) },
                                onAskAi = { prompt -> viewModel.openAiWithPrompt(prompt) }
                            )

                            MedShieldRoute.QUIZ -> QuizCenterScreen(
                                customQuestions = uiState.customQuestions,
                                attempts = uiState.quizAttempts,
                                onSaveAttempt = { cat, score, total, duration ->
                                    viewModel.saveQuizAttempt(cat, score, total, duration)
                                },
                                onAddCustomQuestion = { q -> viewModel.addCustomQuestion(q) }
                            )

                            MedShieldRoute.AI_ASSISTANT -> MedShieldAiScreen(
                                aiState = aiState,
                                settings = uiState.settings,
                                knowledgeDocs = uiState.knowledgeDocs,
                                pendingPrompt = pendingAiPrompt,
                                onConsumePendingPrompt = { viewModel.consumePendingAiPrompt() },
                                onSetMode = { mode -> aiViewModel.setMode(mode) },
                                onSend = { prompt ->
                                    aiViewModel.sendMessage(prompt, uiState.settings, uiState.knowledgeDocs)
                                },
                                onNewChat = { aiViewModel.startNewChat() },
                                onSelectConversation = { id -> aiViewModel.selectConversation(id) },
                                onDeleteConversation = { id -> aiViewModel.deleteConversation(id) },
                                onRegenerate = {
                                    aiViewModel.regenerateLastReply(uiState.settings, uiState.knowledgeDocs)
                                },
                                onOpenKnowledgeBase = { viewModel.navigateTo(MedShieldRoute.KNOWLEDGE_BASE) },
                                onClearError = { aiViewModel.clearError() }
                            )

                            MedShieldRoute.KNOWLEDGE_BASE -> KnowledgeBaseScreen(
                                docs = uiState.knowledgeDocs,
                                onAddDoc = { title, cat, content -> viewModel.addKnowledgeDoc(title, cat, content) },
                                onDeleteDoc = { id -> viewModel.deleteRecord("knowledgeDocs", id, "Knowledge doc") }
                            )

                            MedShieldRoute.REPORTS -> ReportsCenterScreen(state = uiState)

                            MedShieldRoute.NOTIFICATIONS -> NotificationsScreen(
                                notifications = uiState.notifications,
                                onMarkRead = { id -> viewModel.markNotificationRead(id) },
                                onMarkAllRead = { viewModel.markAllNotificationsRead() }
                            )

                            MedShieldRoute.THEMES -> ThemeSettingsScreen(
                                activePalette = activePalette,
                                darkMode = darkMode,
                                onSelectTheme = { palette, isDark -> viewModel.setTheme(palette, isDark) }
                            )

                            MedShieldRoute.INSTITUTE_SETTINGS -> InstituteSettingsScreen(
                                settings = uiState.settings,
                                onSave = { updated -> viewModel.saveSettings(updated) }
                            )

                            MedShieldRoute.BACKUP -> BackupDatabaseScreen(
                                state = uiState,
                                backupJson = viewModel.buildBackupJsonSummary(),
                                onLoadDemo = { viewModel.loadDemoData() },
                                onClearDemo = { viewModel.clearDemoData() }
                            )

                            MedShieldRoute.PROFILE -> ProfileScreen(
                                profile = uiState.profile,
                                authEmail = authEmail,
                                onSaveProfile = { name, role, dept, title, phone ->
                                    viewModel.saveProfile(name, role, dept, title, phone)
                                },
                                onSignOut = onSignOut
                            )

                            MedShieldRoute.PUBLIC_PREVIEW -> Unit
                        }

                        if (uiState.isBusy) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.TopCenter)
                            )
                        }
                    }
                }
            }
        }
    }
}
