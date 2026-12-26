package com.example.ui.screens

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.NotificationItem
import com.example.ui.components.*
import com.example.ui.theme.MedShieldColors
import com.example.ui.viewmodel.MedShieldUiState

@Composable
fun ReportsCenterScreen(state: MedShieldUiState) {
    val context = LocalContext.current
    val sem = MedShieldColors.semantics

    fun buildCsv(type: String): String = when (type) {
        "Patients" -> buildString {
            appendLine("PatientCode,FullName,DOB,Phone,AssignedDoctor,Demo")
            state.patients.forEach { appendLine("${it.patientCode},\"${it.fullName}\",${it.dateOfBirth},${it.phone},\"${it.assignedDoctor}\",${it.demo}") }
        }
        "Appointments" -> buildString {
            appendLine("Date,TimeSlot,Department,Doctor,Patient,Status,Demo")
            state.appointments.forEach { appendLine("${it.date},${it.timeSlot},\"${it.department}\",\"${it.doctorName}\",\"${it.patientName}\",${it.status},${it.demo}") }
        }
        "Phishing" -> buildString {
            appendLine("Sender,Subject,ThreatScore,Classification,SPF,DKIM,DMARC,FalsePositive,Demo")
            state.emailScans.forEach { appendLine("${it.senderEmail},\"${it.subject}\",${it.threatScore},${it.classification},${it.spfStatus},${it.dkimStatus},${it.dmarcStatus},${it.falsePositive},${it.demo}") }
        }
        else -> buildString {
            appendLine("Category,Score,Total,Percentage,Passed,DurationSec")
            state.quizAttempts.forEach { appendLine("\"${it.category}\",${it.score},${it.total},${it.percentage},${it.passed},${it.durationSec}") }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ElevatedCard(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Reports & Analytics Center", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Institute: ${state.settings.instituteName} • All metrics computed live from Cloud Firestore.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Email Security Distribution", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                DonutThreatChart(state.safeEmails, state.suspiciousEmails, state.phishingEmails)
            }
        }

        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Operational Summary", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                BarBreakdownChart(
                    listOf(
                        Triple("Patients", state.patients.size, MaterialTheme.colorScheme.primary),
                        Triple("Doctors", state.doctors.size, MaterialTheme.colorScheme.secondary),
                        Triple("Appointments", state.appointments.size, sem.info),
                        Triple("Incidents", state.incidents.size, sem.phishing),
                        Triple("Quiz Attempts", state.quizAttempts.size, sem.safe)
                    )
                )
            }
        }

        SectionHeader("Export CSV / Print Reports")
        listOf(
            Triple("Patients", "Patient Registration Report (${state.patients.size} rows)", Icons.Outlined.PersonalInjury),
            Triple("Appointments", "Appointment Statistics Report (${state.appointments.size} rows)", Icons.Outlined.CalendarMonth),
            Triple("Phishing", "Email Phishing Detection Report (${state.emailScans.size} rows)", Icons.Outlined.Phishing),
            Triple("Quiz", "Training & Quiz Performance Report (${state.quizAttempts.size} rows)", Icons.Outlined.Quiz)
        ).forEach { (key, desc, icon) ->
            ElevatedCard(shape = RoundedCornerShape(14.dp)) {
                ListItem(
                    leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    headlineContent = { Text(key, fontWeight = FontWeight.SemiBold) },
                    supportingContent = { Text(desc, style = MaterialTheme.typography.bodySmall) },
                    trailingContent = {
                        FilledTonalButton(
                            onClick = { sharePlainText(context, "MedShield $key Report (CSV)", buildCsv(key)) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("Export CSV") }
                    }
                )
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<NotificationItem>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit
) {
    val sem = MedShieldColors.semantics
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("${notifications.count { !it.read }} unread notifications", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            TextButton(onClick = onMarkAllRead, enabled = notifications.any { !it.read }) {
                Text("Mark all read")
            }
        }
        if (notifications.isEmpty()) {
            EmptyStateCard(Icons.Outlined.NotificationsNone, "All caught up", "Persistent alerts for appointments, patients, phishing scans, and quizzes appear here.")
        } else {
            notifications.forEach { n ->
                ElevatedCard(
                    onClick = { if (!n.read) onMarkRead(n.id) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = if (n.read) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    )
                ) {
                    ListItem(
                        headlineContent = {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(n.title, fontWeight = if (n.read) FontWeight.Normal else FontWeight.Bold)
                                if (!n.read) StatusPill("NEW", sem.infoContainer, sem.info)
                            }
                        },
                        supportingContent = { Text(n.body, style = MaterialTheme.typography.bodySmall) },
                        trailingContent = { StatusPill(n.type, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant) }
                    )
                }
            }
        }
    }
}
