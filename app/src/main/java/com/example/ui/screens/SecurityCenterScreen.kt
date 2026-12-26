package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SecurityIncident
import com.example.ui.components.*
import com.example.ui.theme.MedShieldColors
import com.example.ui.viewmodel.MedShieldUiState

@Composable
fun SecurityCenterScreen(
    state: MedShieldUiState,
    onAddIncident: (String, String, String, String) -> Unit,
    onUpdateIncidentStatus: (String, String) -> Unit,
    onDeleteIncident: (String) -> Unit
) {
    val sem = MedShieldColors.semantics
    var showAdd by remember { mutableStateOf(false) }
    val secPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_security_banner) else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ElevatedCard(shape = RoundedCornerShape(18.dp), colors = CardDefaults.elevatedCardColors(containerColor = sem.sidebarBg)) {
            Box(Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = R.drawable.img_security_banner,
                    contentDescription = "Security Center banner",
                    placeholder = secPreview,
                    error = secPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(110.dp),
                    alpha = 0.45f
                )
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("MedShield Security Center", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Zero-trust user isolation • Real-time threat tracking & audit logs", style = MaterialTheme.typography.bodySmall, color = sem.sidebarMuted)
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiCard("Open Incidents", "${state.incidents.count { it.status != "RESOLVED" }}", Icons.Outlined.ReportProblem, sem.phishing, modifier = Modifier.weight(1f))
            KpiCard("Phishing Hits", "${state.phishingEmails}", Icons.Outlined.Phishing, sem.suspicious, modifier = Modifier.weight(1f))
            KpiCard("Audit Logs", "${state.auditLogs.size}", Icons.Outlined.Policy, sem.info, modifier = Modifier.weight(1f))
        }

        SectionHeader("Security Incidents", actionLabel = "Log New") { showAdd = true }
        if (state.incidents.isEmpty()) {
            EmptyStateCard(Icons.Outlined.Shield, "No security incidents logged", "Use Log New to track suspicious events or ransomware drills.")
        } else {
            state.incidents.forEach { inc ->
                val (bg, fg) = when (inc.severity) {
                    "CRITICAL", "HIGH" -> sem.phishingContainer to sem.phishing
                    "MEDIUM" -> sem.suspiciousContainer to sem.suspicious
                    else -> sem.infoContainer to sem.info
                }
                ElevatedCard(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(inc.severity, bg, fg)
                                StatusPill(inc.status, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                                if (inc.demo) DemoBadge()
                            }
                            IconButton(onClick = { onDeleteIncident(inc.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete incident", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        Text(inc.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        if (inc.summary.isNotBlank()) Text(inc.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (inc.status != "INVESTIGATING") {
                                OutlinedButton(onClick = { onUpdateIncidentStatus(inc.id, "INVESTIGATING") }) { Text("Investigate") }
                            }
                            if (inc.status != "RESOLVED") {
                                FilledTonalButton(onClick = { onUpdateIncidentStatus(inc.id, "RESOLVED") }) { Text("Resolve") }
                            }
                        }
                    }
                }
            }
        }

        SectionHeader("Audit Trail (Recent)")
        state.auditLogs.take(12).forEach { log ->
            ListItem(
                headlineContent = { Text(log.action, style = MaterialTheme.typography.bodyMedium) },
                supportingContent = { Text(log.target, style = MaterialTheme.typography.bodySmall) },
                trailingContent = { StatusPill(log.category, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant) }
            )
            HorizontalDivider()
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Phishing") }
        var severity by remember { mutableStateOf("HIGH") }
        var summary by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Log Security Incident") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("LOW", "MEDIUM", "HIGH", "CRITICAL").forEach { sev ->
                            FilterChip(selected = severity == sev, onClick = { severity = sev }, label = { Text(sev) })
                        }
                    }
                    OutlinedTextField(summary, { summary = it }, label = { Text("Summary") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { onAddIncident(title, category, severity, summary); showAdd = false }, enabled = title.isNotBlank()) { Text("Log") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun BackupDatabaseScreen(
    state: MedShieldUiState,
    backupJson: String,
    onLoadDemo: () -> Unit,
    onClearDemo: () -> Unit
) {
    val context = LocalContext.current
    val sem = MedShieldColors.semantics
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ElevatedCard(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Cloud Firestore Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                StatusPill("CONNECTED — NAMED DB", sem.safeContainer, sem.safe)
                Text(
                    "All records are persisted in your isolated Cloud Firestore workspace under strict user-scoped security rules.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        ElevatedCard(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("DEMO Dataset Management", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Load synthetic DEMO records to test dashboards, scanning & booking. Cleanup deletes ONLY records marked DEMO — genuine records are never touched.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onLoadDemo, enabled = !state.isBusy, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("Load DEMO")
                    }
                    OutlinedButton(onClick = onClearDemo, enabled = !state.isBusy, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("Clear DEMO Only", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        ElevatedCard(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Export Backup Summary (JSON)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(backupJson, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(12.dp))
                }
                FilledTonalButton(
                    onClick = { sharePlainText(context, "MedShield Backup Summary", backupJson) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Export / Share Snapshot")
                }
            }
        }
    }
}
