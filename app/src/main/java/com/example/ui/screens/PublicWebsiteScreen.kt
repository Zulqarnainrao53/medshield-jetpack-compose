package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.InstituteSettings
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.ContactActionRow
import com.example.ui.components.MedShieldBrandMark
import com.example.ui.components.StatusPill
import com.example.ui.theme.MedShieldColors

@Composable
fun PublicWebsiteScreen(
    settings: InstituteSettings,
    isAuthenticatedPreview: Boolean = false,
    onSignInSuccess: () -> Unit = {},
    onBackToDashboard: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    val sem = MedShieldColors.semantics

    val heroPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_medshield) else null
    val aiPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_ai_medshield) else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .then(
                if (!isAuthenticatedPreview) Modifier.statusBarsPadding().navigationBarsPadding() else Modifier
            )
    ) {
        // Public Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    MedShieldBrandMark(size = 38.dp)
                    Column {
                        Text("MedShield", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            settings.instituteName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
                if (isAuthenticatedPreview) {
                    FilledTonalButton(onClick = onBackToDashboard) {
                        Text("Control Center")
                    }
                } else {
                    StatusPill("PUBLIC SITE", sem.infoContainer, sem.info)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp)
                .align(Alignment.CenterHorizontally)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner Card
            ElevatedCard(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = R.drawable.img_hero_medshield,
                        contentDescription = "MedShield Healthcare Cybersecurity Hero",
                        placeholder = heroPreview,
                        error = heroPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusPill("HEALTHCARE + CYBERSECURITY", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(
                            text = "MedShield HealthTech",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = settings.tagline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        if (!isAuthenticatedPreview) {
                            Button(
                                onClick = {
                                    isLoading = true
                                    authError = null
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onAuthSuccess = {
                                            isLoading = false
                                            onSignInSuccess()
                                        },
                                        onAuthError = { msg ->
                                            isLoading = false
                                            authError = msg
                                        },
                                        onAuthCancelled = { isLoading = false }
                                    )
                                },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("google_sign_in_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Signing in...")
                                } else {
                                    Icon(Icons.Outlined.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Sign in with Google")
                                }
                            }
                        }
                    }
                }
            }

            if (!authError.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = authError.orEmpty(),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // About Section
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("About ${settings.instituteName}", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = settings.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Hours: ${settings.businessHours}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Medical & Cybersecurity Services Grid
            Text("Platform Capabilities", style = MaterialTheme.typography.titleLarge)
            val highlights = listOf(
                Triple(Icons.Outlined.PersonalInjury, "Clinical Management", "Patients, doctors, staff directory, departments & conflict-checked appointments."),
                Triple(Icons.Outlined.Phishing, "Phishing Defense", "Explainable email & URL heuristic scanner with honest verification status."),
                Triple(Icons.Outlined.School, "Bilingual Training", "8 cybersecurity modules with English + simple Urdu quizzes & progress tracking."),
                Triple(Icons.Outlined.Palette, "12 Theme Modes", "6 clinical palettes with instant Light & Dark switching saved per account.")
            )
            highlights.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { (icon, title, desc) ->
                        OutlinedCard(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // MedShield AI Intro
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = sem.sidebarBg)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AsyncImage(
                        model = R.drawable.img_ai_medshield,
                        contentDescription = "MedShield AI emblem",
                        placeholder = aiPreview,
                        error = aiPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("MedShield AI Assistant", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(
                            "Powered by Gemini via Firebase AI Logic. Answers institute info, cybersecurity awareness, and bilingual quiz preparation — never accesses private patient records.",
                            style = MaterialTheme.typography.bodySmall,
                            color = sem.sidebarMuted
                        )
                    }
                }
            }

            // Patient Security & Confidentiality
            OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                Row(
                    Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = sem.safe)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Patient Confidentiality & Data Isolation", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Authentication uses Google Sign-In via Jetpack Credential Manager. Every account is isolated via zero-trust Firestore Security Rules. Replace placeholders with your verified institute info before clinical use.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Contact Section
            ElevatedCard(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Official Institute Contacts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = buildString {
                            append("Email: ${settings.officialEmail.ifBlank { "Not configured yet" }}\n")
                            append("Phone: ${settings.phoneNumber.ifBlank { "Not configured yet" }}\n")
                            append("WhatsApp: ${settings.normalizedWhatsAppDigits().ifBlank { "Not configured yet" }}")
                            val loc = listOf(settings.address, settings.city, settings.country).filter { it.isNotBlank() }.joinToString(", ")
                            if (loc.isNotBlank()) append("\nAddress: $loc")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ContactActionRow(settings = settings)
                }
            }

            // Footer Disclaimer
            Text(
                text = "MedShield HealthTech • Demo/Placeholder configuration active until updated in Institute Settings. Not advertised as certified or legally compliant without independent review.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}
