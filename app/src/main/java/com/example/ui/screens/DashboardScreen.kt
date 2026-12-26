package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.*
import com.example.ui.theme.MedShieldColors
import com.example.ui.viewmodel.MedShieldUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    state: MedShieldUiState,
    onNavigate: (MedShieldRoute) -> Unit,
    onLoadDemo: () -> Unit
) {
    val sem = MedShieldColors.semantics
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val todayAppts = state.appointments.count { it.date == today && it.status != "Cancelled" }
    val pendingAppts = state.appointments.count { it.status == "Pending" }
    val completedAppts = state.appointments.count { it.status == "Completed" }
    val confirmedAppts = state.appointments.count { it.status == "Confirmed" }
    val secPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_security_banner) else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Control Center Hero Strip
        ElevatedCard(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = sem.sidebarBg)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = R.drawable.img_security_banner,
                    contentDescription = "MedShield Security Control Center",
                    placeholder = secPreview,
                    error = secPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(128.dp),
                    alpha = 0.42f
                )
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(
                            label = if (state.settings.aiEnabled) "AI READY" else "AI PAUSED",
                            bgColor = if (state.settings.aiEnabled) sem.safeContainer else sem.suspiciousContainer,
                            contentColor = if (state.settings.aiEnabled) sem.safe else sem.suspicious
                        )
                        StatusPill(
                            label = "EMAIL: DISCONNECTED",
                            bgColor = Color.White.copy(alpha = 0.16f),
                            contentColor = Color.White
                        )
                    }
                    Text(
                        text = state.settings.instituteName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Live Firestore metrics • ${state.profile?.role ?: "Super Admin"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = sem.sidebarMuted
                    )
                }
            }
        }

        // Empty workspace prompt to load labeled DEMO records
        if (state.patients.isEmpty() && state.emailScans.isEmpty() && state.departments.isEmpty()) {
            OutlinedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Workspace is empty", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Load clearly labeled synthetic DEMO records to explore charts, scanning & bookings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onLoadDemo,
                        enabled = !state.isBusy,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("load_demo_button")
                    ) {
                        Text("Load DEMO")
                    }
                }
            }
        }

        // Healthcare KPI Grid
        SectionHeader("Healthcare Overview", "Live counts from Cloud Firestore")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCard("Patients", "${state.patients.size}", Icons.Outlined.PersonalInjury, MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f)) {
                onNavigate(MedShieldRoute.PATIENTS)
            }
            KpiCard("Doctors", "${state.doctors.size}", Icons.Outlined.MedicalServices, MaterialTheme.colorScheme.secondary, modifier = Modifier.weight(1f)) {
                onNavigate(MedShieldRoute.DOCTORS)
            }
            KpiCard("Staff", "${state.staff.size}", Icons.Outlined.Badge, sem.info, modifier = Modifier.weight(1f)) {
                onNavigate(MedShieldRoute.STAFF)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCard("Total Appts", "${state.appointments.size}", Icons.Outlined.CalendarMonth, MaterialTheme.colorScheme.primary, "$todayAppts today", Modifier.weight(1f)) {
                onNavigate(MedShieldRoute.APPOINTMENTS)
            }
            KpiCard("Pending", "$pendingAppts", Icons.Outlined.Schedule, sem.suspicious, "$completedAppts completed", Modifier.weight(1f)) {
                onNavigate(MedShieldRoute.APPOINTMENTS)
            }
        }

        // Cybersecurity & Learning KPI Grid
        SectionHeader("Cybersecurity & Training", "Threat telemetry & staff readiness")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCard("Emails Scanned", "${state.emailScans.size}", Icons.Outlined.Phishing, sem.info, "${state.safeEmails} safe", Modifier.weight(1f)) {
                onNavigate(MedShieldRoute.PHISHING)
            }
            KpiCard("Security Alerts", "${state.openAlerts}", Icons.Outlined.WarningAmber, sem.phishing, "${state.phishingEmails} phishing", Modifier.weight(1f)) {
                onNavigate(MedShieldRoute.SECURITY_CENTER)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCard("Training Avg", "${state.avgTrainingPercent}%", Icons.Outlined.School, sem.safe, modifier = Modifier.weight(1f)) {
                onNavigate(MedShieldRoute.TRAINING)
            }
            KpiCard("Quiz Avg", "${state.avgQuizPercent}%", Icons.Outlined.Quiz, MaterialTheme.colorScheme.secondary, "${state.quizAttempts.size} attempts", Modifier.weight(1f)) {
                onNavigate(MedShieldRoute.QUIZ)
            }
        }

        // Charts Row
        ElevatedCard(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Email Threat Distribution", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                DonutThreatChart(
                    safeCount = state.safeEmails,
                    suspiciousCount = state.suspiciousEmails,
                    phishingCount = state.phishingEmails
                )
            }
        }

        ElevatedCard(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Appointments Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                BarBreakdownChart(
                    bars = listOf(
                        Triple("Pending", pendingAppts, sem.suspicious),
                        Triple("Confirmed", confirmedAppts, sem.info),
                        Triple("Completed", completedAppts, sem.safe),
                        Triple("Cancelled", state.appointments.count { it.status == "Cancelled" }, sem.phishing)
                    )
                )
            }
        }

        // Quick Actions
        SectionHeader("Quick Actions")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(
                onClick = { onNavigate(MedShieldRoute.PATIENTS) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) { Text("Patients", maxLines = 1) }
            FilledTonalButton(
                onClick = { onNavigate(MedShieldRoute.PHISHING) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) { Text("Scan Email", maxLines = 1) }
            Button(
                onClick = { onNavigate(MedShieldRoute.AI_ASSISTANT) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) { Text("Ask AI", maxLines = 1) }
        }

        // Centralized Contact Bar
        ElevatedCard(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Institute Quick Contact", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                ContactActionRow(settings = state.settings)
            }
        }

        // Recent Activity
        SectionHeader("Recent Activity", "Latest scans, patients & alerts", "Reports") {
            onNavigate(MedShieldRoute.REPORTS)
        }
        val recentLogs = state.auditLogs.take(5)
        if (recentLogs.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Outlined.History,
                title = "No recent activity yet",
                message = "Actions like patient registrations, email scans, and quiz submissions appear here automatically."
            )
        } else {
            ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(vertical = 4.dp)) {
                    recentLogs.forEachIndexed { idx, log ->
                        ListItem(
                            headlineContent = { Text(log.action, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) },
                            supportingContent = { Text(log.target, style = MaterialTheme.typography.bodySmall) },
                            trailingContent = { StatusPill(log.category, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant) }
                        )
                        if (idx < recentLogs.lastIndex) HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }
    }
}
