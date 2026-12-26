package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MedShieldColors

enum class MedShieldRoute(val label: String, val section: String, val icon: ImageVector) {
    // Overview
    DASHBOARD("Dashboard", "OVERVIEW", Icons.Outlined.Dashboard),
    // Healthcare Management
    PATIENTS("Patients", "HEALTHCARE MANAGEMENT", Icons.Outlined.PersonalInjury),
    DOCTORS("Doctors", "HEALTHCARE MANAGEMENT", Icons.Outlined.MedicalServices),
    STAFF("Staff Management", "HEALTHCARE MANAGEMENT", Icons.Outlined.Badge),
    DEPARTMENTS("Departments", "HEALTHCARE MANAGEMENT", Icons.Outlined.Domain),
    APPOINTMENTS("Appointments", "HEALTHCARE MANAGEMENT", Icons.Outlined.CalendarMonth),
    // Cybersecurity
    PHISHING("Email Phishing Detector", "CYBERSECURITY", Icons.Outlined.Phishing),
    EMAIL_INTEGRATION("Email Integration", "CYBERSECURITY", Icons.Outlined.MarkEmailRead),
    SECURITY_CENTER("Security Center", "CYBERSECURITY", Icons.Outlined.Security),
    INCIDENTS("Security Incidents", "CYBERSECURITY", Icons.Outlined.ReportProblem),
    // Learning Center
    TRAINING("Training Modules", "LEARNING CENTER", Icons.Outlined.School),
    QUIZ("Quiz Center", "LEARNING CENTER", Icons.Outlined.Quiz),
    // Artificial Intelligence
    AI_ASSISTANT("MedShield AI", "ARTIFICIAL INTELLIGENCE", Icons.Outlined.AutoAwesome),
    KNOWLEDGE_BASE("AI Knowledge Base", "ARTIFICIAL INTELLIGENCE", Icons.Outlined.MenuBook),
    // Business & Reports
    REPORTS("Reports & Analytics", "BUSINESS & REPORTS", Icons.Outlined.Assessment),
    NOTIFICATIONS("Notifications", "BUSINESS & REPORTS", Icons.Outlined.Notifications),
    // System
    THEMES("Themes (12 Modes)", "SYSTEM", Icons.Outlined.Palette),
    INSTITUTE_SETTINGS("Institute Settings", "SYSTEM", Icons.Outlined.Business),
    BACKUP("Database & Backup", "SYSTEM", Icons.Outlined.Storage),
    PROFILE("My Profile", "SYSTEM", Icons.Outlined.AccountCircle),
    PUBLIC_PREVIEW("Public Institute View", "SYSTEM", Icons.Outlined.Public)
}

@Composable
fun MedShieldDrawerContent(
    currentRoute: MedShieldRoute,
    instituteName: String,
    unreadNotifications: Int,
    onSelect: (MedShieldRoute) -> Unit
) {
    val sem = MedShieldColors.semantics
    ModalDrawerSheet(
        modifier = Modifier.widthIn(max = 310.dp),
        drawerContainerColor = sem.sidebarBg,
        drawerContentColor = sem.sidebarContent
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                MedShieldBrandMark(size = 40.dp, tint = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MedShield",
                        style = MaterialTheme.typography.titleLarge,
                        color = sem.sidebarContent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = instituteName,
                        style = MaterialTheme.typography.bodySmall,
                        color = sem.sidebarMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            HorizontalDivider(color = sem.sidebarMuted.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 8.dp))

            val sections = MedShieldRoute.entries.groupBy { it.section }
            sections.forEach { (sectionTitle, routes) ->
                Text(
                    text = sectionTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = sem.sidebarMuted,
                    modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp)
                )
                routes.forEach { route ->
                    val selected = route == currentRoute
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                else sem.sidebarBg
                            )
                            .clickable { onSelect(route) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = route.icon,
                            contentDescription = route.label,
                            tint = if (selected) MaterialTheme.colorScheme.primaryContainer else sem.sidebarMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = route.label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) sem.sidebarContent else sem.sidebarMuted,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (route == MedShieldRoute.NOTIFICATIONS && unreadNotifications > 0) {
                            Badge(containerColor = MaterialTheme.colorScheme.error) {
                                Text("$unreadNotifications")
                            }
                        }
                    }
                }
            }
        }
    }
}
