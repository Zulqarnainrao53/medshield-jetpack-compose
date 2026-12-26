package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.ui.components.AppointmentStatusBadge
import com.example.ui.components.DemoBadge
import com.example.ui.components.EmptyStateCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppointmentsScreen(
    appointments: List<Appointment>,
    departments: List<Department>,
    doctors: List<Doctor>,
    patients: List<Patient>,
    onBook: (Appointment) -> Unit,
    onUpdateStatus: (String, String) -> Unit,
    onReschedule: (Appointment, String, String) -> Unit
) {
    var filterStatus by remember { mutableStateOf("All") }
    var showBookDialog by remember { mutableStateOf(false) }
    var rescheduleTarget by remember { mutableStateOf<Appointment?>(null) }

    val filtered = remember(appointments, filterStatus) {
        if (filterStatus == "All") appointments else appointments.filter { it.status == filterStatus }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showBookDialog = true },
                icon = { Icon(Icons.Outlined.EventAvailable, contentDescription = null) },
                text = { Text("Book Appointment") },
                modifier = Modifier.testTag("book_appointment_fab")
            )
        }
    ) { pad ->
        Column(
            Modifier.fillMaxSize().padding(pad).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (listOf("All") + AppointmentStatuses.ALL).forEach { status ->
                    FilterChip(
                        selected = filterStatus == status,
                        onClick = { filterStatus = status },
                        label = { Text(status) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                EmptyStateCard(
                    Icons.Outlined.CalendarMonth,
                    "No appointments found",
                    "Tap Book Appointment to schedule a visit with live conflict prevention."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 84.dp)) {
                    items(filtered, key = { it.id }) { appt ->
                        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(appt.patientName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            if (appt.demo) DemoBadge()
                                        }
                                        Text("${appt.doctorName} • ${appt.department}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    AppointmentStatusBadge(appt.status)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                    Text("${appt.date} at ${appt.timeSlot}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                }
                                if (appt.notes.isNotBlank()) {
                                    Text(appt.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(
                                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (appt.status == AppointmentStatuses.PENDING) {
                                        FilledTonalButton(onClick = { onUpdateStatus(appt.id, AppointmentStatuses.CONFIRMED) }) {
                                            Text("Confirm")
                                        }
                                    }
                                    if (appt.status == AppointmentStatuses.CONFIRMED) {
                                        FilledTonalButton(onClick = { onUpdateStatus(appt.id, AppointmentStatuses.COMPLETED) }) {
                                            Text("Complete")
                                        }
                                    }
                                    if (appt.status != AppointmentStatuses.COMPLETED && appt.status != AppointmentStatuses.CANCELLED) {
                                        OutlinedButton(onClick = { rescheduleTarget = appt }) { Text("Reschedule") }
                                        TextButton(onClick = { onUpdateStatus(appt.id, AppointmentStatuses.CANCELLED) }) {
                                            Text("Cancel", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBookDialog) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        var dept by remember { mutableStateOf(departments.firstOrNull()?.name ?: "General Medicine") }
        var doctorName by remember { mutableStateOf(doctors.firstOrNull()?.fullName ?: "") }
        var patientName by remember { mutableStateOf(patients.firstOrNull()?.fullName ?: "") }
        var date by remember { mutableStateOf(today) }
        var timeSlot by remember { mutableStateOf(TimeSlots.DEFAULT.first()) }
        var notes by remember { mutableStateOf("") }

        val bookedSlots = remember(appointments, doctorName, date) {
            appointments.filter {
                it.status != AppointmentStatuses.CANCELLED &&
                    it.doctorName.equals(doctorName, ignoreCase = true) &&
                    it.date == date
            }.map { it.timeSlot }.toSet()
        }

        AlertDialog(
            onDismissRequest = { showBookDialog = false },
            title = { Text("Book Appointment") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(dept, { dept = it }, label = { Text("Department") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(doctorName, { doctorName = it }, label = { Text("Doctor Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(patientName, { patientName = it }, label = { Text("Patient Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(date, { date = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Select Time Slot (occupied slots blocked):", style = MaterialTheme.typography.labelLarge)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TimeSlots.DEFAULT.forEach { slot ->
                            val busy = slot in bookedSlots
                            FilterChip(
                                selected = timeSlot == slot,
                                onClick = { if (!busy) timeSlot = slot },
                                enabled = !busy,
                                label = { Text(if (busy) "$slot (Busy)" else slot) }
                            )
                        }
                    }
                    OutlinedTextField(notes, { notes = it }, label = { Text("Visit Notes") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onBook(
                            Appointment(
                                department = dept,
                                doctorName = doctorName,
                                patientName = patientName,
                                date = date,
                                timeSlot = timeSlot,
                                status = AppointmentStatuses.CONFIRMED,
                                notes = notes
                            )
                        )
                        showBookDialog = false
                    },
                    enabled = doctorName.isNotBlank() && patientName.isNotBlank() && timeSlot !in bookedSlots
                ) { Text("Confirm Booking") }
            },
            dismissButton = { TextButton(onClick = { showBookDialog = false }) { Text("Close") } }
        )
    }

    rescheduleTarget?.let { appt ->
        var newDate by remember { mutableStateOf(appt.date) }
        var newSlot by remember { mutableStateOf(appt.timeSlot) }
        AlertDialog(
            onDismissRequest = { rescheduleTarget = null },
            title = { Text("Reschedule ${appt.patientName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(newDate, { newDate = it }, label = { Text("New Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("New Time Slot:", style = MaterialTheme.typography.labelLarge)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TimeSlots.DEFAULT.forEach { slot ->
                            FilterChip(selected = newSlot == slot, onClick = { newSlot = slot }, label = { Text(slot) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { onReschedule(appt, newDate, newSlot); rescheduleTarget = null }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { rescheduleTarget = null }) { Text("Cancel") } }
        )
    }
}
