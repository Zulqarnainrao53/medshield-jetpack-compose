package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.MedShieldColors

@Composable
fun PhishingDetectorScreen(
    scans: List<EmailScan>,
    isBusy: Boolean,
    onScan: (String, String, String, String, String, (PhishingAnalysisResult, String?) -> Unit) -> Unit,
    onAskAi: (PhishingAnalysisResult, String?, (Result<String>) -> Unit) -> Unit,
    onToggleFalsePositive: (String, Boolean) -> Unit,
    onLogIncident: (String, String) -> Unit
) {
    val sem = MedShieldColors.semantics
    var sender by remember { mutableStateOf("") }
    var replyTo by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var attachments by remember { mutableStateOf("") }

    var latestResult by remember { mutableStateOf<PhishingAnalysisResult?>(null) }
    var latestScanId by remember { mutableStateOf<String?>(null) }
    var aiAssessmentText by remember { mutableStateOf<String?>(null) }
    var aiError by remember { mutableStateOf<String?>(null) }
    var aiLoading by remember { mutableStateOf(false) }

    var historyFilter by remember { mutableStateOf("ALL") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Honest banner
        OutlinedCard(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.outlinedCardColors(containerColor = sem.infoContainer.copy(alpha = 0.45f))
        ) {
            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = sem.info)
                Text(
                    "URLs are never opened and attachments are never executed. SPF, DKIM, DMARC & malware scanning appear as Not Verified unless checked by an external mail gateway.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Scanner Input Card
        ElevatedCard(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Manual Email / EML Scanner", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    TextButton(onClick = {
                        sender = "security@micr0soft-ehr-verify.xyz"
                        replyTo = "urgent-desk@billing-reset.top"
                        subject = "URGENT: EHR Account Suspended — Verify Password Within 24 Hours"
                        body = "Your hospital EHR access faces a HIPAA violation penalty. Click http://192.0.2.45/login or open ComplianceNotice.pdf.exe immediately."
                        attachments = "ComplianceNotice.pdf.exe"
                    }) { Text("Load Sample") }
                }
                OutlinedTextField(sender, { sender = it }, label = { Text("Sender Email") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("phish_sender_input"))
                OutlinedTextField(replyTo, { replyTo = it }, label = { Text("Reply-To Email (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(subject, { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("phish_subject_input"))
                OutlinedTextField(body, { body = it }, label = { Text("Email Body / Raw EML Text") }, minLines = 3, modifier = Modifier.fillMaxWidth().testTag("phish_body_input"))
                OutlinedTextField(attachments, { attachments = it }, label = { Text("Attachment Filenames (comma-separated metadata only)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Button(
                    onClick = {
                        aiAssessmentText = null
                        aiError = null
                        onScan(sender, replyTo, subject, body, attachments) { res, id ->
                            latestResult = res
                            latestScanId = id
                        }
                    },
                    enabled = !isBusy && (sender.isNotBlank() || subject.isNotBlank() || body.isNotBlank()),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("scan_email_button")
                ) {
                    Icon(Icons.Outlined.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Analyze Email Threat")
                }
            }
        }

        // Latest Scan Result
        latestResult?.let { res ->
            val accent = when (res.classification) {
                "PHISHING" -> sem.phishing
                "SUSPICIOUS" -> sem.suspicious
                else -> sem.safe
            }
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Threat Score", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${res.threatScore} / 100", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = accent)
                        }
                        ThreatBadge(res.classification)
                    }
                    LinearProgressIndicator(
                        progress = { res.threatScore / 100f },
                        color = accent,
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                    Text(res.explanation, style = MaterialTheme.typography.bodySmall)

                    // Technical Verification Status (Honest!)
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Technical Header & Malware Checks", style = MaterialTheme.typography.labelLarge)
                            Text("SPF: ${res.spfStatus}  •  DKIM: ${res.dkimStatus}", style = MaterialTheme.typography.labelSmall)
                            Text("DMARC: ${res.dmarcStatus}  •  Malware Scan: ${res.malwareStatus}", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Text("Detection Reasons", style = MaterialTheme.typography.labelLarge)
                    res.reasons.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }

                    if (res.indicators.isNotEmpty()) {
                        Text("Identified Indicators", style = MaterialTheme.typography.labelLarge)
                        res.indicators.forEach { Text("– $it", style = MaterialTheme.typography.labelSmall, color = accent) }
                    }

                    Text("Defensive Recommendations", style = MaterialTheme.typography.labelLarge)
                    res.recommendations.forEach { Text("✓ $it", style = MaterialTheme.typography.bodySmall) }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = {
                                aiLoading = true
                                aiError = null
                                onAskAi(res, latestScanId) { r ->
                                    aiLoading = false
                                    r.onSuccess { aiAssessmentText = it }
                                        .onFailure { aiError = it.localizedMessage ?: "AI analysis unavailable." }
                                }
                            },
                            enabled = !aiLoading,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (aiLoading) "Analyzing..." else "AI Assessment")
                        }
                        if (res.classification != "SAFE") {
                            OutlinedButton(
                                onClick = {
                                    onLogIncident(
                                        "Phishing Alert: ${res.subject.ifBlank { res.senderEmail }}",
                                        "Threat Score ${res.threatScore}/100 from ${res.senderEmail}. ${res.reasons.firstOrNull().orEmpty()}"
                                    )
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) { Text("Log Incident") }
                        }
                    }

                    if (!aiAssessmentText.isNullOrBlank()) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("MedShield AI Assessment (Separate from Technical Checks)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Text(aiAssessmentText.orEmpty(), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    if (!aiError.isNullOrBlank()) {
                        Text(aiError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Scan History
        SectionHeader("Scan History (${scans.size})")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("ALL", "PHISHING", "SUSPICIOUS", "SAFE").forEach { f ->
                FilterChip(selected = historyFilter == f, onClick = { historyFilter = f }, label = { Text(f) })
            }
        }
        val filtered = if (historyFilter == "ALL") scans else scans.filter { it.classification == historyFilter }
        if (filtered.isEmpty()) {
            EmptyStateCard(Icons.Outlined.MarkEmailRead, "No scans recorded", "Scan any email above to persist the full explainable report in Firestore.")
        } else {
            filtered.forEach { scan ->
                ElevatedCard(shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                ThreatBadge(scan.classification)
                                Text("${scan.threatScore}/100", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                if (scan.demo) DemoBadge()
                            }
                            TextButton(onClick = { onToggleFalsePositive(scan.id, !scan.falsePositive) }) {
                                Text(if (scan.falsePositive) "False Pos ✓" else "Mark FP", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Text(scan.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("From: ${scan.senderEmail}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("SPF: ${scan.spfStatus} • DKIM: ${scan.dkimStatus} • DMARC: ${scan.dmarcStatus}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
fun EmailIntegrationScreen(onOpenManualScanner: () -> Unit) {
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
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = sem.suspicious)
                    Text("Email Integration Not Connected", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                    "Automatic inbox scanning requires OAuth2 server-side credentials configured for your institute. MedShield never stores mailbox passwords and never simulates a connected inbox with fake messages.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        listOf(
            Triple("Gmail API (OAuth 2.0)", "Read-only scope (gmail.readonly) recommended. Configure OAuth client credentials in Google Cloud Console & backend service.", "Pending Configuration"),
            Triple("Microsoft Outlook / Graph API", "Delegated Mail.Read scope only. Register an Azure AD application with redirect URIs before connecting.", "Disconnected")
        ).forEach { (title, desc, status) ->
            OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        StatusPill(status, sem.suspiciousContainer, sem.suspicious)
                    }
                    Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Last Synchronized: Never", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Button(
            onClick = onOpenManualScanner,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Icon(Icons.Outlined.Phishing, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Use Manual Email Scanner")
        }
    }
}
