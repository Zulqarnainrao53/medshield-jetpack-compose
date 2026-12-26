package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.ui.components.MedShieldRoute
import com.example.ui.theme.MedShieldPalette
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MedShieldUiState(
    val profile: UserProfile? = null,
    val settings: InstituteSettings = InstituteSettings(),
    val departments: List<Department> = emptyList(),
    val patients: List<Patient> = emptyList(),
    val doctors: List<Doctor> = emptyList(),
    val staff: List<StaffMember> = emptyList(),
    val appointments: List<Appointment> = emptyList(),
    val emailScans: List<EmailScan> = emptyList(),
    val incidents: List<SecurityIncident> = emptyList(),
    val knowledgeDocs: List<KnowledgeDoc> = emptyList(),
    val quizAttempts: List<QuizAttempt> = emptyList(),
    val customQuestions: List<CustomQuestion> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val auditLogs: List<AuditLog> = emptyList(),
    val isBusy: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null
) {
    val unreadCount: Int get() = notifications.count { !it.read }
    val safeEmails: Int get() = emailScans.count { it.classification == "SAFE" }
    val suspiciousEmails: Int get() = emailScans.count { it.classification == "SUSPICIOUS" }
    val phishingEmails: Int get() = emailScans.count { it.classification == "PHISHING" }
    val openAlerts: Int get() = incidents.count { it.status != "RESOLVED" } + phishingEmails
    val avgQuizPercent: Int
        get() = if (quizAttempts.isEmpty()) 0 else quizAttempts.map { it.percentage.toInt() }.average().toInt()
    val avgTrainingPercent: Int
        get() = if (staff.isEmpty()) avgQuizPercent else staff.map { it.trainingPercent.toInt() }.average().toInt()
    val hasDemoData: Boolean
        get() = patients.any { it.demo } || doctors.any { it.demo } || emailScans.any { it.demo } || departments.any { it.demo }
}

class MedShieldViewModel(
    private val repo: MedShieldRepository,
    private val aiRepo: MedShieldAiRepository,
    private val themeStore: ThemePreferenceStore,
    val currentUserId: String,
    private val initialDisplayName: String,
    private val initialEmail: String,
    private val onThemeApplied: (MedShieldPalette, Boolean) -> Unit
) : ViewModel() {

    private val _state = MutableStateFlow(MedShieldUiState())
    val state: StateFlow<MedShieldUiState> = _state.asStateFlow()

    private val _currentRoute = MutableStateFlow(MedShieldRoute.DASHBOARD)
    val currentRoute: StateFlow<MedShieldRoute> = _currentRoute.asStateFlow()

    private val _pendingAiPrompt = MutableStateFlow<String?>(null)
    val pendingAiPrompt: StateFlow<String?> = _pendingAiPrompt.asStateFlow()

    private var themeSyncedOnce = false

    init {
        viewModelScope.launch {
            val currentTheme = themeStore.themeFlow.firstOrNull() ?: ThemeChoice()
            repo.ensureUserProfile(
                displayName = initialDisplayName,
                email = initialEmail,
                themeId = currentTheme.palette.id,
                darkMode = currentTheme.darkMode
            )
        }
        observeAllStreams()
    }

    private fun <T> collectSafe(flow: Flow<T>, label: String, onValue: (T) -> Unit) {
        viewModelScope.launch {
            flow.catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w("MedShieldVM", "Stream error in $label", root)
                _state.update { it.copy(errorMessage = "Sync issue ($label): ${root.message ?: "Unavailable"}") }
            }.collect { value ->
                onValue(value)
            }
        }
    }

    private fun observeAllStreams() {
        collectSafe(repo.observeProfile(currentUserId), "profile") { profile ->
            _state.update { it.copy(profile = profile) }
            if (profile != null && !themeSyncedOnce) {
                themeSyncedOnce = true
                val palette = MedShieldPalette.fromId(profile.themeId)
                onThemeApplied(palette, profile.darkMode)
                viewModelScope.launch { themeStore.save(palette, profile.darkMode) }
            }
        }
        collectSafe(repo.observeSettings(currentUserId), "settings") { v -> _state.update { it.copy(settings = v) } }
        collectSafe(repo.observeDepartments(currentUserId), "departments") { v -> _state.update { it.copy(departments = v) } }
        collectSafe(repo.observePatients(currentUserId), "patients") { v -> _state.update { it.copy(patients = v) } }
        collectSafe(repo.observeDoctors(currentUserId), "doctors") { v -> _state.update { it.copy(doctors = v) } }
        collectSafe(repo.observeStaff(currentUserId), "staff") { v -> _state.update { it.copy(staff = v) } }
        collectSafe(repo.observeAppointments(currentUserId), "appointments") { v -> _state.update { it.copy(appointments = v) } }
        collectSafe(repo.observeEmailScans(currentUserId), "emailScans") { v -> _state.update { it.copy(emailScans = v) } }
        collectSafe(repo.observeIncidents(currentUserId), "incidents") { v -> _state.update { it.copy(incidents = v) } }
        collectSafe(repo.observeKnowledgeDocs(currentUserId), "knowledgeDocs") { v -> _state.update { it.copy(knowledgeDocs = v) } }
        collectSafe(repo.observeQuizAttempts(currentUserId), "quizAttempts") { v -> _state.update { it.copy(quizAttempts = v) } }
        collectSafe(repo.observeCustomQuestions(currentUserId), "customQuestions") { v -> _state.update { it.copy(customQuestions = v) } }
        collectSafe(repo.observeNotifications(currentUserId), "notifications") { v -> _state.update { it.copy(notifications = v) } }
        collectSafe(repo.observeAuditLogs(currentUserId), "auditLogs") { v -> _state.update { it.copy(auditLogs = v) } }
    }

    fun navigateTo(route: MedShieldRoute) {
        _currentRoute.value = route
    }

    fun openAiWithPrompt(prompt: String) {
        _pendingAiPrompt.value = prompt
        _currentRoute.value = MedShieldRoute.AI_ASSISTANT
    }

    fun consumePendingAiPrompt(): String? {
        val p = _pendingAiPrompt.value
        _pendingAiPrompt.value = null
        return p
    }

    fun clearMessages() {
        _state.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    private fun launchMutation(successMsg: String, block: suspend () -> Result<*>) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true, errorMessage = null) }
            val result = block()
            result.onSuccess {
                _state.update { it.copy(isBusy = false, statusMessage = successMsg) }
            }.onFailure { err ->
                _state.update { it.copy(isBusy = false, errorMessage = err.localizedMessage ?: "Operation failed.") }
            }
        }
    }

    fun setTheme(palette: MedShieldPalette, darkMode: Boolean) {
        onThemeApplied(palette, darkMode)
        viewModelScope.launch {
            themeStore.save(palette, darkMode)
            repo.saveThemePreference(palette.id, darkMode)
        }
    }

    fun saveProfile(displayName: String, role: String, department: String, jobTitle: String, phone: String) =
        launchMutation("Profile saved to Firestore.") {
            repo.updateProfile(displayName, role, department, jobTitle, phone)
        }

    fun saveSettings(settings: InstituteSettings) =
        launchMutation("Institute settings saved and applied across all views.") {
            repo.saveSettings(settings)
        }

    fun addDepartment(name: String, headName: String, description: String, extension: String) =
        launchMutation("Department added.") { repo.addDepartment(name, headName, description, extension) }

    fun deleteRecord(collection: String, id: String, label: String) =
        launchMutation("$label deleted.") { repo.deleteDoc(collection, id) }

    fun savePatient(existingId: String?, patient: Patient) =
        launchMutation(if (existingId == null) "Patient registered." else "Patient updated.") {
            repo.savePatient(existingId, patient)
        }

    fun saveDoctor(doctor: Doctor) = launchMutation("Doctor added.") { repo.saveDoctor(doctor) }
    fun updateDoctorStatus(id: String, status: String) =
        launchMutation("Doctor status updated.") { repo.updateDoctorStatus(id, status) }

    fun saveStaff(member: StaffMember) = launchMutation("Staff member saved.") { repo.saveStaff(member) }
    fun updateStaffStatus(id: String, status: String) =
        launchMutation("Staff account $status.") { repo.updateStaffStatus(id, status) }

    fun bookAppointment(appt: Appointment) =
        launchMutation("Appointment booked successfully.") {
            repo.bookAppointment(appt, _state.value.appointments)
        }

    fun updateAppointmentStatus(id: String, status: String) =
        launchMutation("Appointment marked $status.") { repo.updateAppointmentStatus(id, status) }

    fun rescheduleAppointment(appt: Appointment, newDate: String, newSlot: String) =
        launchMutation("Appointment rescheduled.") {
            repo.rescheduleAppointment(appt, newDate, newSlot, _state.value.appointments)
        }

    fun scanAndSaveEmail(
        sender: String,
        replyTo: String,
        subject: String,
        body: String,
        attachments: String,
        onResult: (PhishingAnalysisResult, String?) -> Unit
    ) {
        val analysis = PhishingAnalyzer.analyze(sender, replyTo, subject, body, attachments)
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            val saved = repo.saveEmailScan(analysis)
            val id = saved.getOrNull()
            _state.update {
                it.copy(
                    isBusy = false,
                    statusMessage = "Scan saved: ${analysis.classification} (${analysis.threatScore}/100)",
                    errorMessage = saved.exceptionOrNull()?.localizedMessage
                )
            }
            onResult(analysis, id)
        }
    }

    fun requestAiScanExplanation(
        scan: PhishingAnalysisResult,
        scanId: String?,
        onDone: (Result<String>) -> Unit
    ) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            val res = aiRepo.explainPhishingScan(scan, _state.value.settings)
            res.onSuccess { text ->
                if (!scanId.isNullOrBlank()) {
                    repo.saveScanAiAssessment(scanId, text)
                }
            }
            _state.update {
                it.copy(
                    isBusy = false,
                    errorMessage = res.exceptionOrNull()?.localizedMessage
                )
            }
            onDone(res)
        }
    }

    fun markFalsePositive(scanId: String, flag: Boolean) =
        launchMutation(if (flag) "Marked as False Positive." else "False Positive flag cleared.") {
            repo.markScanFalsePositive(scanId, flag)
        }

    fun addIncident(title: String, category: String, severity: String, summary: String) =
        launchMutation("Security incident logged.") { repo.addIncident(title, category, severity, summary) }

    fun updateIncidentStatus(id: String, status: String) =
        launchMutation("Incident updated to $status.") { repo.updateIncidentStatus(id, status) }

    fun addKnowledgeDoc(title: String, category: String, content: String) =
        launchMutation("Knowledge document saved.") { repo.addKnowledgeDoc(title, category, content) }

    fun saveQuizAttempt(category: String, score: Int, total: Int, durationSec: Int) =
        launchMutation("Quiz attempt saved ($score/$total).") {
            repo.saveQuizAttempt(category, score, total, durationSec)
        }

    fun addCustomQuestion(q: QuizQuestionItem) =
        launchMutation("Custom question added.") { repo.addCustomQuestion(q) }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repo.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        val ids = _state.value.notifications.filter { !it.read }.map { it.id }
        if (ids.isEmpty()) return
        launchMutation("All notifications marked as read.") { repo.markAllNotificationsRead(ids) }
    }

    fun loadDemoData() = launchMutation("Synthetic DEMO records loaded.") { repo.loadDemoDataset() }

    fun clearDemoData() {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            val res = repo.clearDemoDataOnly()
            res.onSuccess { count ->
                _state.update { it.copy(isBusy = false, statusMessage = "Removed $count DEMO records. Genuine records preserved.") }
            }.onFailure { err ->
                _state.update { it.copy(isBusy = false, errorMessage = err.localizedMessage) }
            }
        }
    }

    fun buildBackupJsonSummary(): String {
        val s = _state.value
        return buildString {
            appendLine("{")
            appendLine("  \"exportSource\": \"MedShield Control Center\",")
            appendLine("  \"institute\": \"${s.settings.instituteName.replace("\"", "'")}\",")
            appendLine("  \"counts\": {")
            appendLine("    \"departments\": ${s.departments.size},")
            appendLine("    \"patients\": ${s.patients.size},")
            appendLine("    \"doctors\": ${s.doctors.size},")
            appendLine("    \"staff\": ${s.staff.size},")
            appendLine("    \"appointments\": ${s.appointments.size},")
            appendLine("    \"emailScans\": ${s.emailScans.size},")
            appendLine("    \"securityIncidents\": ${s.incidents.size},")
            appendLine("    \"knowledgeDocs\": ${s.knowledgeDocs.size},")
            appendLine("    \"quizAttempts\": ${s.quizAttempts.size},")
            appendLine("    \"auditLogs\": ${s.auditLogs.size}")
            appendLine("  }")
            appendLine("}")
        }
    }
}
