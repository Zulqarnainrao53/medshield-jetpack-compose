package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.InstituteSettings
import com.example.ui.theme.MedShieldColors

fun safeLaunchUri(context: Context, uriString: String, action: String, missingMessage: String) {
    if (uriString.isBlank()) {
        Toast.makeText(context, missingMessage, Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val intent = Intent(action, Uri.parse(uriString))
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "No compatible app found for this link.", Toast.LENGTH_SHORT).show()
    }
}

fun sharePlainText(context: Context, title: String, content: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, content)
    }
    try {
        context.startActivity(Intent.createChooser(intent, title))
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to open share dialog.", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun MedShieldBrandMark(
    size: Dp = 36.dp,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(tint),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Shield,
            contentDescription = "MedShield Logo",
            tint = Color.White,
            modifier = Modifier.size(size * 0.72f)
        )
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.36f)
        )
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color = MaterialTheme.colorScheme.primary,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    ElevatedCard(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    bgColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bgColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun DemoBadge() {
    val sem = MedShieldColors.semantics
    StatusPill(label = "DEMO", bgColor = sem.suspiciousContainer, contentColor = sem.suspicious)
}

@Composable
fun ThreatBadge(classification: String) {
    val sem = MedShieldColors.semantics
    val (bg, fg) = when (classification.uppercase()) {
        "PHISHING" -> sem.phishingContainer to sem.phishing
        "SUSPICIOUS" -> sem.suspiciousContainer to sem.suspicious
        else -> sem.safeContainer to sem.safe
    }
    StatusPill(label = classification.uppercase(), bgColor = bg, contentColor = fg)
}

@Composable
fun AppointmentStatusBadge(status: String) {
    val sem = MedShieldColors.semantics
    val (bg, fg) = when (status) {
        "Confirmed" -> sem.infoContainer to sem.info
        "Completed" -> sem.safeContainer to sem.safe
        "Cancelled" -> sem.phishingContainer to sem.phishing
        else -> sem.suspiciousContainer to sem.suspicious
    }
    StatusPill(label = status, bgColor = bg, contentColor = fg)
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                FilledTonalButton(onClick = onAction) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun ContactActionRow(settings: InstituteSettings, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sem = MedShieldColors.semantics
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = {
                safeLaunchUri(
                    context,
                    settings.mailtoUrl(),
                    Intent.ACTION_SENDTO,
                    "Configure Official Email in Institute Settings first."
                )
            },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)
        ) {
            Icon(Icons.Outlined.Email, contentDescription = "Email institute", modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Email", maxLines = 1, style = MaterialTheme.typography.labelLarge)
        }
        Button(
            onClick = {
                safeLaunchUri(
                    context,
                    settings.whatsAppUrl(),
                    Intent.ACTION_VIEW,
                    "Configure WhatsApp Number in Institute Settings first."
                )
            },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = sem.safe, contentColor = Color.White),
            contentPadding = PaddingValues(horizontal = 8.dp)
        ) {
            Icon(Icons.Outlined.Chat, contentDescription = "WhatsApp institute", modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("WhatsApp", maxLines = 1, style = MaterialTheme.typography.labelLarge)
        }
        OutlinedButton(
            onClick = {
                safeLaunchUri(
                    context,
                    settings.telUrl(),
                    Intent.ACTION_DIAL,
                    "Configure Phone Number in Institute Settings first."
                )
            },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)
        ) {
            Icon(Icons.Outlined.Phone, contentDescription = "Call institute", modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Call", maxLines = 1, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun DonutThreatChart(
    safeCount: Int,
    suspiciousCount: Int,
    phishingCount: Int,
    modifier: Modifier = Modifier
) {
    val sem = MedShieldColors.semantics
    val total = (safeCount + suspiciousCount + phishingCount).coerceAtLeast(1)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(modifier = Modifier.size(104.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Butt)
                val inset = stroke.width / 2f
                val arcSize = Size(size.width - stroke.width, size.height - stroke.width)
                val topLeft = Offset(inset, inset)
                if (safeCount + suspiciousCount + phishingCount == 0) {
                    drawArc(color = trackColor, startAngle = 0f, sweepAngle = 360f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
                } else {
                    var start = -90f
                    val segments = listOf(
                        safeCount to sem.safe,
                        suspiciousCount to sem.suspicious,
                        phishingCount to sem.phishing
                    )
                    segments.forEach { (count, color) ->
                        if (count > 0) {
                            val sweep = (count.toFloat() / total) * 360f
                            drawArc(color = color, startAngle = start, sweepAngle = sweep, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
                            start += sweep
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${safeCount + suspiciousCount + phishingCount}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text("Scans", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
            LegendRow("Safe", safeCount, sem.safe)
            LegendRow("Suspicious", suspiciousCount, sem.suspicious)
            LegendRow("Phishing", phishingCount, sem.phishing)
        }
    }
}

@Composable
private fun LegendRow(label: String, count: Int, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(color))
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
        Text("$count", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BarBreakdownChart(
    bars: List<Triple<String, Int, Color>>,
    modifier: Modifier = Modifier
) {
    val maxVal = (bars.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    val track = MaterialTheme.colorScheme.surfaceVariant
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        bars.forEach { (label, count, color) ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$count", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
                Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
                    drawRoundRect(color = track, cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()))
                    val fraction = (count.toFloat() / maxVal).coerceIn(0f, 1f)
                    if (fraction > 0f) {
                        drawRoundRect(
                            color = color,
                            size = Size(size.width * fraction, size.height),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }
            }
        }
    }
}
