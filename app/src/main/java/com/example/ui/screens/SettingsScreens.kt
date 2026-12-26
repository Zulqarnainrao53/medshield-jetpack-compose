package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.InstituteSettings
import com.example.data.MedShieldRoles
import com.example.data.UserProfile
import com.example.ui.components.ContactActionRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.safeLaunchUri
import com.example.ui.theme.MedShieldPalette
import com.example.ui.theme.resolveMedShieldTheme

@Composable
fun ThemeSettingsScreen(
    activePalette: MedShieldPalette,
    darkMode: Boolean,
    onSelectTheme: (MedShieldPalette, Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ElevatedCard(shape = RoundedCornerShape(18.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("12 Theme Modes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Active: ${activePalette.displayName} — ${if (darkMode) "Dark" else "Light"} (saved to Firestore)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (darkMode) "Dark" else "Light", style = MaterialTheme.typography.labelLarge)
                    Switch(checked = darkMode, onCheckedChange = { onSelectTheme(activePalette, it) }, modifier = Modifier.testTag("theme_dark_switch"))
                }
            }
        }

        // 6 full preview cards with Light & Dark instant selectors
        MedShieldPalette.entries.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { palette ->
                    val previewResolved = resolveMedShieldTheme(palette, darkMode)
                    val isSelected = palette == activePalette
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = previewResolved.colorScheme.background,
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { onSelectTheme(palette, darkMode) }
                            .testTag("theme_card_${palette.id}")
                    ) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Mini preview showing sidebar + surface + button
                            Row(
                                Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(10.dp)).background(previewResolved.colorScheme.surface)
                            ) {
                                Box(Modifier.width(24.dp).fillMaxHeight().background(previewResolved.semantics.sidebarBg)) {
                                    Box(Modifier.size(8.dp).align(Alignment.TopCenter).padding(top = 6.dp).clip(CircleShape).background(previewResolved.colorScheme.primary))
                                }
                                Column(Modifier.weight(1f).padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(Modifier.fillMaxWidth(0.75f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(previewResolved.colorScheme.onSurface.copy(alpha = 0.7f)))
                                    Box(Modifier.fillMaxWidth(0.5f).height(5.dp).clip(RoundedCornerShape(3.dp)).background(previewResolved.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)))
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(Modifier.width(26.dp).height(10.dp).clip(RoundedCornerShape(4.dp)).background(previewResolved.colorScheme.primary))
                                        Box(Modifier.width(20.dp).height(10.dp).clip(RoundedCornerShape(4.dp)).background(previewResolved.colorScheme.secondary))
                                    }
                                }
                            }
                            Column {
                                Text(palette.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = previewResolved.colorScheme.onBackground, maxLines = 1)
                                Text(palette.subtitle, style = MaterialTheme.typography.labelSmall, color = previewResolved.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                OutlinedButton(
                                    onClick = { onSelectTheme(palette, false) },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 36.dp)
                                ) { Text("Light", style = MaterialTheme.typography.labelSmall, color = previewResolved.colorScheme.onBackground) }
                                OutlinedButton(
                                    onClick = { onSelectTheme(palette, true) },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 36.dp)
                                ) { Text("Dark", style = MaterialTheme.typography.labelSmall, color = previewResolved.colorScheme.onBackground) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InstituteSettingsScreen(
    settings: InstituteSettings,
    onSave: (InstituteSettings) -> Unit
) {
    val context = LocalContext.current
    var name by remember(settings) { mutableStateOf(settings.instituteName) }
    var tagline by remember(settings) { mutableStateOf(settings.tagline) }
    var description by remember(settings) { mutableStateOf(settings.description) }
    var address by remember(settings) { mutableStateOf(settings.address) }
    var city by remember(settings) { mutableStateOf(settings.city) }
    var country by remember(settings) { mutableStateOf(settings.country) }
    var website by remember(settings) { mutableStateOf(settings.website) }
    var email by remember(settings) { mutableStateOf(settings.officialEmail) }
    var waCode by remember(settings) { mutableStateOf(settings.whatsappCountryCode) }
    var waNumber by remember(settings) { mutableStateOf(settings.whatsappNumber) }
    var phone by remember(settings) { mutableStateOf(settings.phoneNumber) }
    var secondaryPhone by remember(settings) { mutableStateOf(settings.secondaryPhone) }
    var emergency by remember(settings) { mutableStateOf(settings.emergencyContact) }
    var contactPerson by remember(settings) { mutableStateOf(settings.contactPerson) }
    var hours by remember(settings) { mutableStateOf(settings.businessHours) }
    var aiEnabled by remember(settings) { mutableStateOf(settings.aiEnabled) }
    var retention by remember(settings) { mutableStateOf(settings.retentionDays.toString()) }

    val draft = settings.copy(
        instituteName = name, tagline = tagline, description = description,
        address = address, city = city, country = country, website = website,
        officialEmail = email, whatsappCountryCode = waCode, whatsappNumber = waNumber,
        phoneNumber = phone, secondaryPhone = secondaryPhone, emergencyContact = emergency,
        contactPerson = contactPerson, businessHours = hours, aiEnabled = aiEnabled,
        retentionDays = retention.toLongOrNull() ?: 90L
    )

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Live Contact Preview & Link Tester
        ElevatedCard(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Live Contact Preview & Link Tester", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(name.ifBlank { "Your Medical Institute" }, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                Text("mailto: ${draft.mailtoUrl().ifBlank { "—" }}\nwa.me: ${draft.normalizedWhatsAppDigits().ifBlank { "—" }}\ntel: ${draft.telUrl().ifBlank { "—" }}", style = MaterialTheme.typography.labelSmall)
                ContactActionRow(settings = draft)
            }
        }

        SectionHeader("Institute Profile")
        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Institute Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(tagline, { tagline = it }, label = { Text("Tagline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(address, { address = it }, label = { Text("Address") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(city, { city = it }, label = { Text("City") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(country, { country = it }, label = { Text("Country") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(website, { website = it }, label = { Text("Website") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        SectionHeader("Official Contacts (Centralized)")
        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(email, { email = it }, label = { Text("Official Email (mailto:)") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("settings_email_input"))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(waCode, { waCode = it }, label = { Text("WA Code (e.g. 92)") }, singleLine = true, modifier = Modifier.width(120.dp))
                    OutlinedTextField(waNumber, { waNumber = it }, label = { Text("WhatsApp Number") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(phone, { phone = it }, label = { Text("Primary Phone (tel:)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(secondaryPhone, { secondaryPhone = it }, label = { Text("Secondary Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(emergency, { emergency = it }, label = { Text("Emergency Contact") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(contactPerson, { contactPerson = it }, label = { Text("Contact Person") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(hours, { hours = it }, label = { Text("Business Hours") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        SectionHeader("MedShield AI Controls")
        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Enable MedShield AI", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = aiEnabled, onCheckedChange = { aiEnabled = it })
                }
                OutlinedTextField(retention, { retention = it.filter { ch -> ch.isDigit() } }, label = { Text("Conversation Retention (Days)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("AI Status: Connected via Firebase AI Logic (App Check attested — no API key needed).", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }

        Button(
            onClick = { onSave(draft) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("save_settings_button")
        ) {
            Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Save Institute Settings")
        }
    }
}

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    authEmail: String,
    onSaveProfile: (String, String, String, String, String) -> Unit,
    onSignOut: () -> Unit
) {
    var name by remember(profile) { mutableStateOf(profile?.displayName.orEmpty()) }
    var role by remember(profile) { mutableStateOf(profile?.role ?: "Super Admin") }
    var dept by remember(profile) { mutableStateOf(profile?.department.orEmpty()) }
    var title by remember(profile) { mutableStateOf(profile?.jobTitle.orEmpty()) }
    var phone by remember(profile) { mutableStateOf(profile?.phone.orEmpty()) }
    var showRoles by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ElevatedCard(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(name.ifBlank { "MedShield User" }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(authEmail.ifBlank { profile?.email.orEmpty() }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                StatusPill(role, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                Text("Authenticated via Google Sign-In (Credential Manager)", style = MaterialTheme.typography.labelSmall)
            }
        }

        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Display Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(dept, { dept = it }, label = { Text("Department") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(title, { title = it }, label = { Text("Job Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(phone, { phone = it }, label = { Text("Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Box {
                    OutlinedButton(onClick = { showRoles = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text("Assigned Role: $role")
                    }
                    DropdownMenu(expanded = showRoles, onDismissRequest = { showRoles = false }) {
                        MedShieldRoles.ALL.forEach { r ->
                            DropdownMenuItem(text = { Text(r) }, onClick = { role = r; showRoles = false })
                        }
                    }
                }
                Button(
                    onClick = { onSaveProfile(name, role, dept, title, phone) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("Save Profile") }
            }
        }

        OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("sign_out_button")
        ) {
            Icon(Icons.Outlined.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Sign Out", color = MaterialTheme.colorScheme.error)
        }
    }
}
