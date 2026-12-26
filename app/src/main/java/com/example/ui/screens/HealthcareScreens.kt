package com.example.ui.screens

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.MedShieldColors

@Composable
fun PatientsScreen(
    patients: List<Patient>,
    doctors: List<Doctor>,
    onSave: (String?, Patient) -> Unit,
    onDelete: (String) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Patient?>(null) }
    var viewing by remember { mutableStateOf<Patient?>(null) }

    val filtered = remember(patients, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) patients
        else patients.filter {
            it.fullName.lowercase().contains(q) ||
                it.patientCode.lowercase().contains(q) ||
                it.assignedDoctor.lowercase().contains(q)
        }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { editing = null; showForm = true },
                icon = { Icon(Icons.Outlined.PersonAdd, contentDescription = null) },
                text = { Text("Add Patient") },
                modifier = Modifier.testTag("add_patient_fab")
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier.fillMaxSize().padding(pad).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search name, ID, or doctor...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("patient_search_input")
            )
            Text(
                "${filtered.size} patient records (synthetic demo records badged DEMO)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (filtered.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Outlined.PersonalInjury,
                    title = "No matching patients",
                    message = "Register a patient using the Add Patient button or load DEMO data from the Dashboard."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 84.dp)) {
                    items(filtered, key = { it.id }) { p ->
                        ElevatedCard(
                            onClick = { viewing = p },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(p.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            if (p.demo) DemoBadge()
                                        }
                                        Text("${p.patientCode} • ${p.assignedDoctor.ifBlank { "Unassigned" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { editing = p; showForm = true }) {
                                        Icon(Icons.Outlined.Edit, contentDescription = "Edit patient", modifier = Modifier.size(20.dp))
                                    }
                                }
                                if (p.phone.isNotBlank() || p.dateOfBirth.isNotBlank()) {
                                    Text(
                                        listOfNotNull(
                                            p.dateOfBirth.takeIf { it.isNotBlank() }?.let { "DOB: $it" },
                                            p.phone.takeIf { it.isNotBlank() }?.let { "Tel: $it" }
                                        ).joinToString("  •  "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        PatientFormDialog(
            initial = editing,
            doctorNames = doctors.map { it.fullName },
            onDismiss = { showForm = false },
            onConfirm = { p ->
                onSave(editing?.id, p)
                showForm = false
            }
        )
    }

    viewing?.let { p ->
        AlertDialog(
            onDismissRequest = { viewing = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(p.fullName)
                    if (p.demo) DemoBadge()
                }
            },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Patient ID: ${p.patientCode}", style = MaterialTheme.typography.labelLarge)
                    Text("DOB: ${p.dateOfBirth.ifBlank { "—" }}  |  Gender: ${p.gender.ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall)
                    Text("Phone: ${p.phone.ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall)
                    Text("Email: ${p.email.ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall)
                    Text("Address: ${p.address.ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall)
                    Text("Emergency: ${p.emergencyContact.ifBlank { "—" }}", style = MaterialTheme.typography.bodySmall)
                    Text("Assigned Doctor: ${p.assignedDoctor.ifBlank { "Unassigned" }}", style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    Text("Clinical / Medical Notes:", style = MaterialTheme.typography.labelLarge)
                    Text(p.medicalNotes.ifBlank { "No notes entered." }, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val report = buildString {
                        appendLine("MEDSHIELD PATIENT RECORD SUMMARY${if (p.demo) " [DEMO]" else ""}")
                        appendLine("ID: ${p.patientCode}")
                        appendLine("Name: ${p.fullName}")
                        appendLine("DOB: ${p.dateOfBirth} | Gender: ${p.gender}")
                        appendLine("Phone: ${p.phone} | Email: ${p.email}")
                        appendLine("Address: ${p.address}")
                        appendLine("Emergency: ${p.emergencyContact}")
                        appendLine("Doctor: ${p.assignedDoctor}")
                        appendLine("Notes: ${p.medicalNotes}")
                    }
                    sharePlainText(context, "Patient Record ${p.patientCode}", report)
                }) { Text("Print / Share") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { onDelete(p.id); viewing = null }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                    TextButton(onClick = { viewing = null }) { Text("Close") }
                }
            }
        )
    }
}

@Composable
private fun PatientFormDialog(
    initial: Patient?,
    doctorNames: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (Patient) -> Unit
) {
    var name by remember { mutableStateOf(initial?.fullName.orEmpty()) }
    var dob by remember { mutableStateOf(initial?.dateOfBirth.orEmpty()) }
    var gender by remember { mutableStateOf(initial?.gender.orEmpty()) }
    var phone by remember { mutableStateOf(initial?.phone.orEmpty()) }
    var email by remember { mutableStateOf(initial?.email.orEmpty()) }
    var address by remember { mutableStateOf(initial?.address.orEmpty()) }
    var emergency by remember { mutableStateOf(initial?.emergencyContact.orEmpty()) }
    var doctor by remember { mutableStateOf(initial?.assignedDoctor ?: doctorNames.firstOrNull().orEmpty()) }
    var notes by remember { mutableStateOf(initial?.medicalNotes.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Register Patient" else "Edit Patient") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(dob, { dob = it }, label = { Text("Date of Birth (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(gender, { gender = it }, label = { Text("Gender (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(phone, { phone = it }, label = { Text("Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(address, { address = it }, label = { Text("Address") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(emergency, { emergency = it }, label = { Text("Emergency Contact") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(doctor, { doctor = it }, label = { Text("Assigned Doctor") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(notes, { notes = it }, label = { Text("Relevant Medical Notes") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        Patient(
                            patientCode = initial?.patientCode.orEmpty(),
                            fullName = name,
                            dateOfBirth = dob,
                            gender = gender,
                            phone = phone,
                            email = email,
                            address = address,
                            emergencyContact = emergency,
                            assignedDoctor = doctor,
                            medicalNotes = notes,
                            demo = initial?.demo ?: false
                        )
                    )
                },
                enabled = name.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun DoctorsScreen(
    doctors: List<Doctor>,
    departments: List<Department>,
    onSave: (Doctor) -> Unit,
    onUpdateStatus: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    val sem = MedShieldColors.semantics

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAdd = true },
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text("Add Doctor") }
            )
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (doctors.isEmpty()) {
                EmptyStateCard(Icons.Outlined.MedicalServices, "No doctors listed", "Add verified doctors here — placeholders are never invented automatically.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 84.dp)) {
                    items(doctors, key = { it.id }) { d ->
                        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(d.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            if (d.demo) DemoBadge()
                                        }
                                        Text("${d.doctorCode} • ${d.department}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    StatusPill(
                                        label = d.status,
                                        bgColor = if (d.status == "ACTIVE") sem.safeContainer else sem.suspiciousContainer,
                                        contentColor = if (d.status == "ACTIVE") sem.safe else sem.suspicious
                                    )
                                }
                                Text("${d.specialization.ifBlank { "General" }}  •  ${d.availability}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = {
                                        val next = if (d.status == "ACTIVE") "ON_LEAVE" else "ACTIVE"
                                        onUpdateStatus(d.id, next)
                                    }) { Text(if (d.status == "ACTIVE") "Set On Leave" else "Activate") }
                                    TextButton(onClick = { onDelete(d.id) }) {
                                        Text("Remove", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var dept by remember { mutableStateOf(departments.firstOrNull()?.name ?: "General Medicine") }
        var spec by remember { mutableStateOf("") }
        var contact by remember { mutableStateOf("") }
        var avail by remember { mutableStateOf("Mon–Fri, 09:00–16:00") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Doctor") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(dept, { dept = it }, label = { Text("Department") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(spec, { spec = it }, label = { Text("Specialization") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(contact, { contact = it }, label = { Text("Contact Info") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(avail, { avail = it }, label = { Text("Availability") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSave(Doctor(fullName = name, department = dept, specialization = spec, contact = contact, availability = avail))
                    showAdd = false
                }, enabled = name.isNotBlank()) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun DepartmentsScreen(
    departments: List<Department>,
    doctors: List<Doctor>,
    appointments: List<Appointment>,
    onAdd: (String, String, String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAdd = true },
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text("Add Dept") }
            )
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (departments.isEmpty()) {
                EmptyStateCard(Icons.Outlined.Domain, "No departments configured", "Add medical or IT departments to organize doctors and appointments.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 84.dp)) {
                    items(departments, key = { it.id }) { dept ->
                        val drCount = doctors.count { it.department.equals(dept.name, true) }
                        val apCount = appointments.count { it.department.equals(dept.name, true) }
                        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(dept.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        if (dept.demo) DemoBadge()
                                    }
                                    IconButton(onClick = { onDelete(dept.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete department", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Text(dept.description.ifBlank { "Lead: ${dept.headName.ifBlank { "Unassigned" }}" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("$drCount Doctors  •  $apCount Appointments  •  ${dept.extension.ifBlank { "No Ext." }}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var head by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var ext by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Department") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Department Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(head, { head = it }, label = { Text("Department Lead") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(ext, { ext = it }, label = { Text("Extension") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = { onAdd(name, head, desc, ext); showAdd = false }, enabled = name.isNotBlank()) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun StaffScreen(
    staff: List<StaffMember>,
    onSave: (StaffMember) -> Unit,
    onUpdateStatus: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    val sem = MedShieldColors.semantics

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAdd = true },
                icon = { Icon(Icons.Outlined.PersonAddAlt, contentDescription = null) },
                text = { Text("Add Staff") }
            )
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (staff.isEmpty()) {
                EmptyStateCard(Icons.Outlined.Badge, "Staff directory is empty", "Add staff members and assign roles (Doctor, Nurse, Receptionist, Cyber Admin, etc.).")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 84.dp)) {
                    items(staff, key = { it.id }) { m ->
                        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(m.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            if (m.demo) DemoBadge()
                                        }
                                        Text("${m.staffCode} • ${m.role}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    StatusPill(
                                        label = m.status,
                                        bgColor = if (m.status == "ACTIVE") sem.safeContainer else sem.phishingContainer,
                                        contentColor = if (m.status == "ACTIVE") sem.safe else sem.phishing
                                    )
                                }
                                Text("${m.jobTitle.ifBlank { "Staff" }} • ${m.department.ifBlank { "General" }} • Training ${m.trainingPercent}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                LinearProgressIndicator(
                                    progress = { (m.trainingPercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(6.dp)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = {
                                        onUpdateStatus(m.id, if (m.status == "ACTIVE") "INACTIVE" else "ACTIVE")
                                    }) { Text(if (m.status == "ACTIVE") "Deactivate" else "Activate") }
                                    TextButton(onClick = { onDelete(m.id) }) {
                                        Text("Remove", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var dept by remember { mutableStateOf("General Medicine") }
        var title by remember { mutableStateOf("") }
        var role by remember { mutableStateOf(MedShieldRoles.ALL.first()) }
        var expanded by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Staff Member") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Full Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(dept, { dept = it }, label = { Text("Department") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(title, { title = it }, label = { Text("Job Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Box {
                        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                            Text("Role: $role")
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            MedShieldRoles.ALL.forEach { r ->
                                DropdownMenuItem(text = { Text(r) }, onClick = { role = r; expanded = false })
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSave(StaffMember(fullName = name, email = email, department = dept, jobTitle = title, role = role))
                    showAdd = false
                }, enabled = name.isNotBlank()) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}
