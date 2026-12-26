package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MedShieldRepository(private val db: FirebaseFirestore) {

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to access MedShield records.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private inline fun <reified T> observeList(
        uid: String,
        collection: String,
        orderField: String? = "createdAt"
    ): Flow<List<T>> {
        val base = userDoc(uid).collection(collection)
        val query: Query = if (orderField != null) {
            base.orderBy(orderField, Query.Direction.DESCENDING)
        } else {
            base
        }
        return query.snapshots()
            .map { snap -> snap.toObjects(T::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                val unwrapped = error.unwrapFirestoreError()
                if (unwrapped === error && error is CancellationException) throw error
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(unwrapped, OperationType.LIST, "users/$uid/$collection")
                }
                throw error
            }
    }

    fun observeProfile(uid: String): Flow<UserProfile?> =
        userDoc(uid).snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null
            }
            .catch { error ->
                val unwrapped = error.unwrapFirestoreError()
                if (unwrapped === error && error is CancellationException) throw error
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(unwrapped, OperationType.GET, "users/$uid")
                }
                throw error
            }

    fun observeSettings(uid: String): Flow<InstituteSettings> =
        userDoc(uid).collection("instituteSettings").document("main").snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(InstituteSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: InstituteSettings()
                } else InstituteSettings()
            }
            .catch { error ->
                val unwrapped = error.unwrapFirestoreError()
                if (unwrapped === error && error is CancellationException) throw error
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(unwrapped, OperationType.GET, "users/$uid/instituteSettings/main")
                }
                throw error
            }

    fun observeDepartments(uid: String) = observeList<Department>(uid, "departments")
    fun observePatients(uid: String) = observeList<Patient>(uid, "patients")
    fun observeDoctors(uid: String) = observeList<Doctor>(uid, "doctors")
    fun observeStaff(uid: String) = observeList<StaffMember>(uid, "staff")
    fun observeAppointments(uid: String) = observeList<Appointment>(uid, "appointments")
    fun observeEmailScans(uid: String) = observeList<EmailScan>(uid, "emailScans")
    fun observeIncidents(uid: String) = observeList<SecurityIncident>(uid, "securityIncidents")
    fun observeKnowledgeDocs(uid: String) = observeList<KnowledgeDoc>(uid, "knowledgeDocs")
    fun observeQuizAttempts(uid: String) = observeList<QuizAttempt>(uid, "quizAttempts")
    fun observeCustomQuestions(uid: String) = observeList<CustomQuestion>(uid, "customQuestions")
    fun observeNotifications(uid: String) = observeList<NotificationItem>(uid, "notifications")
    fun observeAuditLogs(uid: String) = observeList<AuditLog>(uid, "auditLogs")
    fun observeConversations(uid: String) = observeList<AiConversation>(uid, "aiConversations", "updatedAt")

    fun observeMessages(uid: String, conversationId: String): Flow<List<AiMessage>> =
        userDoc(uid).collection("aiConversations").document(conversationId)
            .collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap ->
                snap.toObjects(AiMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val unwrapped = error.unwrapFirestoreError()
                if (unwrapped === error && error is CancellationException) throw error
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(unwrapped, OperationType.LIST, "users/$uid/aiConversations/$conversationId/messages")
                }
                throw error
            }

    private suspend fun <T> runWrite(op: OperationType, path: String, block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, op, path)
            Result.failure(e)
        }

    suspend fun ensureUserProfile(displayName: String, email: String, themeId: String, darkMode: Boolean): Result<Unit> {
        val uid = requireUserId()
        return runWrite(OperationType.WRITE, "users/$uid") {
            val docRef = userDoc(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "displayName" to displayName.ifBlank { "MedShield User" }.take(120),
                    "email" to email.take(160),
                    "role" to "Super Admin",
                    "department" to "Administration",
                    "jobTitle" to "Platform Administrator",
                    "phone" to "",
                    "themeId" to themeId,
                    "darkMode" to darkMode,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                logAudit(uid, "Account Initialized", "MedShield Control Center", "Auth")
            }
        }
    }

    suspend fun saveThemePreference(themeId: String, darkMode: Boolean): Result<Unit> {
        val uid = requireUserId()
        return runWrite(OperationType.UPDATE, "users/$uid") {
            userDoc(uid).update(
                mapOf(
                    "themeId" to themeId.take(40),
                    "darkMode" to darkMode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun updateProfile(displayName: String, role: String, department: String, jobTitle: String, phone: String): Result<Unit> {
        val uid = requireUserId()
        return runWrite(OperationType.UPDATE, "users/$uid") {
            userDoc(uid).update(
                mapOf(
                    "displayName" to displayName.trim().ifBlank { "MedShield User" }.take(120),
                    "role" to role.take(60),
                    "department" to department.trim().take(100),
                    "jobTitle" to jobTitle.trim().take(100),
                    "phone" to phone.trim().take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAudit(uid, "Profile Updated", displayName.trim().take(100), "System")
        }
    }

    suspend fun saveSettings(settings: InstituteSettings): Result<Unit> {
        val uid = requireUserId()
        return runWrite(OperationType.WRITE, "users/$uid/instituteSettings/main") {
            val payload = mapOf(
                "instituteName" to settings.instituteName.trim().ifBlank { "Your Medical Institute" }.take(160),
                "tagline" to settings.tagline.trim().ifBlank { "Protecting Healthcare. Securing Every Patient." }.take(200),
                "description" to settings.description.trim().take(2000),
                "address" to settings.address.trim().take(300),
                "city" to settings.city.trim().take(100),
                "country" to settings.country.trim().take(100),
                "website" to settings.website.trim().take(240),
                "officialEmail" to settings.officialEmail.trim().take(160),
                "whatsappCountryCode" to settings.whatsappCountryCode.trim().take(10),
                "whatsappNumber" to settings.whatsappNumber.trim().take(30),
                "phoneNumber" to settings.phoneNumber.trim().take(40),
                "secondaryPhone" to settings.secondaryPhone.trim().take(40),
                "emergencyContact" to settings.emergencyContact.trim().take(60),
                "contactPerson" to settings.contactPerson.trim().take(120),
                "businessHours" to settings.businessHours.trim().take(200),
                "aiEnabled" to settings.aiEnabled,
                "retentionDays" to settings.retentionDays.coerceIn(1L, 3650L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).collection("instituteSettings").document("main").set(payload).await()
            logAudit(uid, "Institute Settings Saved", settings.instituteName.take(100), "Settings")
        }
    }

    suspend fun addDepartment(name: String, headName: String, description: String, extension: String, demo: Boolean = false): Result<Unit> {
        val uid = requireUserId()
        require(name.isNotBlank()) { "Department name is required" }
        return runWrite(OperationType.CREATE, "users/$uid/departments") {
            val payload = mapOf(
                "name" to name.trim().take(120),
                "headName" to headName.trim().take(120),
                "description" to description.trim().take(600),
                "extension" to extension.trim().take(30),
                "active" to true,
                "demo" to demo,
                "createdAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).collection("departments").document().set(payload).await()
            logAudit(uid, "Department Added", name.trim().take(100), "Healthcare")
        }
    }

    suspend fun deleteDoc(collection: String, docId: String): Result<Unit> {
        val uid = requireUserId()
        require(docId.isNotBlank())
        return runWrite(OperationType.DELETE, "users/$uid/$collection/$docId") {
            userDoc(uid).collection(collection).document(docId).delete().await()
            logAudit(uid, "Record Deleted", "$collection/$docId", "System")
        }
    }

    suspend fun savePatient(existingId: String?, patient: Patient): Result<Unit> {
        val uid = requireUserId()
        require(patient.fullName.isNotBlank()) { "Patient full name is required" }
        return runWrite(OperationType.WRITE, "users/$uid/patients") {
            val col = userDoc(uid).collection("patients")
            if (existingId.isNullOrBlank()) {
                val code = patient.patientCode.ifBlank {
                    "MS-PT-${UUID.randomUUID().toString().take(6).uppercase()}"
                }
                val payload = mapOf(
                    "patientCode" to code.take(40),
                    "fullName" to patient.fullName.trim().take(120),
                    "dateOfBirth" to patient.dateOfBirth.trim().take(30),
                    "gender" to patient.gender.trim().take(40),
                    "phone" to patient.phone.trim().take(40),
                    "email" to patient.email.trim().take(160),
                    "address" to patient.address.trim().take(300),
                    "emergencyContact" to patient.emergencyContact.trim().take(160),
                    "assignedDoctor" to patient.assignedDoctor.trim().take(120),
                    "medicalNotes" to patient.medicalNotes.trim().take(3000),
                    "demo" to patient.demo,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                col.document().set(payload).await()
                addNotification(uid, "Patient Registered", "New patient record created: ${patient.fullName.trim().take(60)} ($code)", "Patient")
                logAudit(uid, "Patient Registered", code, "Healthcare")
            } else {
                col.document(existingId).update(
                    mapOf(
                        "fullName" to patient.fullName.trim().take(120),
                        "dateOfBirth" to patient.dateOfBirth.trim().take(30),
                        "gender" to patient.gender.trim().take(40),
                        "phone" to patient.phone.trim().take(40),
                        "email" to patient.email.trim().take(160),
                        "address" to patient.address.trim().take(300),
                        "emergencyContact" to patient.emergencyContact.trim().take(160),
                        "assignedDoctor" to patient.assignedDoctor.trim().take(120),
                        "medicalNotes" to patient.medicalNotes.trim().take(3000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                logAudit(uid, "Patient Updated", patient.patientCode.ifBlank { existingId }, "Healthcare")
            }
        }
    }

    suspend fun saveDoctor(doctor: Doctor): Result<Unit> {
        val uid = requireUserId()
        require(doctor.fullName.isNotBlank()) { "Doctor name is required" }
        return runWrite(OperationType.CREATE, "users/$uid/doctors") {
            val code = doctor.doctorCode.ifBlank { "MS-DR-${UUID.randomUUID().toString().take(5).uppercase()}" }
            val payload = mapOf(
                "doctorCode" to code.take(40),
                "fullName" to doctor.fullName.trim().take(120),
                "department" to doctor.department.trim().ifBlank { "General Medicine" }.take(120),
                "specialization" to doctor.specialization.trim().take(160),
                "contact" to doctor.contact.trim().take(160),
                "availability" to doctor.availability.trim().take(200),
                "status" to if (doctor.status in listOf("ACTIVE", "ON_LEAVE", "INACTIVE")) doctor.status else "ACTIVE",
                "demo" to doctor.demo,
                "createdAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).collection("doctors").document().set(payload).await()
            logAudit(uid, "Doctor Added", doctor.fullName.trim().take(100), "Healthcare")
        }
    }

    suspend fun updateDoctorStatus(doctorId: String, status: String): Result<Unit> {
        val uid = requireUserId()
        return runWrite(OperationType.UPDATE, "users/$uid/doctors/$doctorId") {
            userDoc(uid).collection("doctors").document(doctorId).update(mapOf("status" to status)).await()
        }
    }

    suspend fun saveStaff(member: StaffMember): Result<Unit> {
        val uid = requireUserId()
        require(member.fullName.isNotBlank()) { "Staff name is required" }
        return runWrite(OperationType.CREATE, "users/$uid/staff") {
            val code = member.staffCode.ifBlank { "MS-ST-${UUID.randomUUID().toString().take(5).uppercase()}" }
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val payload = mapOf(
                "staffCode" to code.take(40),
                "fullName" to member.fullName.trim().take(120),
                "email" to member.email.trim().take(160),
                "phone" to member.phone.trim().take(40),
                "department" to member.department.trim().take(120),
                "jobTitle" to member.jobTitle.trim().take(120),
                "role" to member.role.trim().ifBlank { "Receptionist" }.take(80),
                "joiningDate" to member.joiningDate.ifBlank { today }.take(30),
                "status" to if (member.status == "INACTIVE") "INACTIVE" else "ACTIVE",
                "trainingPercent" to member.trainingPercent.coerceIn(0L, 100L),
                "demo" to member.demo,
                "createdAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).collection("staff").document().set(payload).await()
            addNotification(uid, "New Staff Added", "${member.fullName.trim().take(60)} assigned as ${member.role}", "Staff")
            logAudit(uid, "Staff Added", code, "Staff")
        }
    }

    suspend fun updateStaffStatus(staffId: String, status: String): Result<Unit> {
        val uid = requireUserId()
        return runWrite(OperationType.UPDATE, "users/$uid/staff/$staffId") {
            userDoc(uid).collection("staff").document(staffId).update(mapOf("status" to status)).await()
            logAudit(uid, "Staff Status Changed", "$staffId -> $status", "Staff")
        }
    }

    suspend fun bookAppointment(appt: Appointment, existingAppointments: List<Appointment>): Result<Unit> {
        val uid = requireUserId()
        val conflict = existingAppointments.any {
            it.status != AppointmentStatuses.CANCELLED &&
                it.doctorName.equals(appt.doctorName, ignoreCase = true) &&
                it.date == appt.date &&
                it.timeSlot == appt.timeSlot
        }
        if (conflict) {
            return Result.failure(IllegalStateException("Conflict: ${appt.doctorName} is already booked on ${appt.date} at ${appt.timeSlot}."))
        }
        return runWrite(OperationType.CREATE, "users/$uid/appointments") {
            // Double-check against live server records to prevent race-condition overlaps
            val serverDocs = userDoc(uid).collection("appointments")
                .whereEqualTo("date", appt.date.trim())
                .get()
                .await()
                .toObjects(Appointment::class.java)
            val serverConflict = serverDocs.any {
                it.status != AppointmentStatuses.CANCELLED &&
                    it.doctorName.equals(appt.doctorName.trim(), ignoreCase = true) &&
                    it.timeSlot == appt.timeSlot.trim()
            }
            if (serverConflict) {
                throw IllegalStateException("Slot conflict detected for ${appt.doctorName} on ${appt.date} at ${appt.timeSlot}.")
            }
            val payload = mapOf(
                "department" to appt.department.trim().ifBlank { "General Medicine" }.take(120),
                "doctorId" to appt.doctorId.take(128),
                "doctorName" to appt.doctorName.trim().take(120),
                "patientId" to appt.patientId.take(128),
                "patientName" to appt.patientName.trim().take(120),
                "date" to appt.date.trim().take(20),
                "timeSlot" to appt.timeSlot.trim().take(20),
                "status" to if (appt.status in AppointmentStatuses.ALL) appt.status else AppointmentStatuses.PENDING,
                "notes" to appt.notes.trim().take(1000),
                "demo" to appt.demo,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).collection("appointments").document().set(payload).await()
            addNotification(uid, "Appointment Booked", "${appt.patientName} with ${appt.doctorName} on ${appt.date} at ${appt.timeSlot}", "Appointment")
            logAudit(uid, "Appointment Booked", "${appt.patientName} / ${appt.date} ${appt.timeSlot}", "Healthcare")
        }
    }

    suspend fun updateAppointmentStatus(apptId: String, status: String): Result<Unit> {
        val uid = requireUserId()
        return runWrite(OperationType.UPDATE, "users/$uid/appointments/$apptId") {
            userDoc(uid).collection("appointments").document(apptId).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            addNotification(uid, "Appointment Updated", "Appointment status changed to $status.", "Appointment")
            logAudit(uid, "Appointment Status", "$apptId -> $status", "Healthcare")
        }
    }

    suspend fun rescheduleAppointment(
        appt: Appointment,
        newDate: String,
        newSlot: String,
        existingAppointments: List<Appointment>
    ): Result<Unit> {
        val uid = requireUserId()
        val conflict = existingAppointments.any {
            it.id != appt.id &&
                it.status != AppointmentStatuses.CANCELLED &&
                it.doctorName.equals(appt.doctorName, ignoreCase = true) &&
                it.date == newDate &&
                it.timeSlot == newSlot
        }
        if (conflict) {
            return Result.failure(IllegalStateException("Conflict: ${appt.doctorName} is already booked on $newDate at $newSlot."))
        }
        return runWrite(OperationType.UPDATE, "users/$uid/appointments/${appt.id}") {
            userDoc(uid).collection("appointments").document(appt.id).update(
                mapOf(
                    "date" to newDate.trim().take(20),
                    "timeSlot" to newSlot.trim().take(20),
                    "status" to AppointmentStatuses.CONFIRMED,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAudit(uid, "Appointment Rescheduled", "${appt.patientName} -> $newDate $newSlot", "Healthcare")
        }
    }

    suspend fun saveEmailScan(result: PhishingAnalysisResult, aiAssessment: String = "", demo: Boolean = false): Result<String> {
        val uid = requireUserId()
        return runWrite(OperationType.CREATE, "users/$uid/emailScans") {
            val docRef = userDoc(uid).collection("emailScans").document()
            val payload = mapOf(
                "senderEmail" to result.senderEmail.take(240),
                "replyTo" to result.replyTo.take(240),
                "subject" to result.subject.ifBlank { "(No Subject)" }.take(300),
                "bodyExcerpt" to result.bodyExcerpt.take(2000),
                "threatScore" to result.threatScore.coerceIn(0, 100),
                "classification" to result.classification,
                "reasons" to result.reasons.take(30),
                "indicators" to result.indicators.take(30),
                "recommendations" to result.recommendations.take(20),
                "explanation" to result.explanation.take(3000),
                "aiAssessment" to aiAssessment.take(4000),
                "falsePositive" to false,
                "spfStatus" to result.spfStatus,
                "dkimStatus" to result.dkimStatus,
                "dmarcStatus" to result.dmarcStatus,
                "malwareStatus" to result.malwareStatus,
                "demo" to demo,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            if (result.classification == "PHISHING") {
                addNotification(
                    uid,
                    "Phishing Alert (${result.threatScore}/100)",
                    "High-risk email flagged from ${result.senderEmail.ifBlank { "Unknown" }}",
                    "Security"
                )
            }
            logAudit(uid, "Email Scanned", "${result.classification} (${result.threatScore})", "Security")
            docRef.id
        }
    }

    suspend fun markScanFalsePositive(scanId: String, flag: Boolean): Result<Unit> {
        val uid = requireUserId()
        return runWrite(OperationType.UPDATE, "users/$uid/emailScans/$scanId") {
            userDoc(uid).collection("emailScans").document(scanId).update(
                mapOf("falsePositive" to flag)
            ).await()
            logAudit(uid, "Scan Feedback Updated", "$scanId falsePositive=$flag", "Security")
        }
    }

    suspend fun saveScanAiAssessment(scanId: String, assessment: String): Result<Unit> {
        val uid = requireUserId()
        return runWrite(OperationType.UPDATE, "users/$uid/emailScans/$scanId") {
            userDoc(uid).collection("emailScans").document(scanId).update(
                mapOf("aiAssessment" to assessment.take(4000))
            ).await()
        }
    }

    suspend fun addIncident(title: String, category: String, severity: String, summary: String, demo: Boolean = false): Result<Unit> {
        val uid = requireUserId()
        require(title.isNotBlank()) { "Incident title is required" }
        return runWrite(OperationType.CREATE, "users/$uid/securityIncidents") {
            val payload = mapOf(
                "title" to title.trim().take(200),
                "category" to category.trim().take(80),
                "severity" to severity,
                "status" to "OPEN",
                "summary" to summary.trim().take(2000),
                "demo" to demo,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).collection("securityIncidents").document().set(payload).await()
            addNotification(uid, "Security Incident Logged", "[$severity] ${title.trim().take(80)}", "Security")
            logAudit(uid, "Incident Logged", title.trim().take(100), "Security")
        }
    }

    suspend fun updateIncidentStatus(incidentId: String, status: String): Result<Unit> {
        val uid = requireUserId()
        return runWrite(OperationType.UPDATE, "users/$uid/securityIncidents/$incidentId") {
            userDoc(uid).collection("securityIncidents").document(incidentId).update(
                mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            logAudit(uid, "Incident Status", "$incidentId -> $status", "Security")
        }
    }

    suspend fun addKnowledgeDoc(title: String, category: String, content: String, demo: Boolean = false): Result<Unit> {
        val uid = requireUserId()
        require(title.isNotBlank() && content.isNotBlank()) { "Title and content are required" }
        return runWrite(OperationType.CREATE, "users/$uid/knowledgeDocs") {
            val payload = mapOf(
                "title" to title.trim().take(200),
                "category" to category.trim().take(80),
                "content" to content.trim().take(10000),
                "approved" to true,
                "demo" to demo,
                "createdAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).collection("knowledgeDocs").document().set(payload).await()
            logAudit(uid, "Knowledge Doc Added", title.trim().take(100), "AI")
        }
    }

    suspend fun saveQuizAttempt(category: String, score: Int, total: Int, durationSec: Int): Result<Unit> {
        val uid = requireUserId()
        val safeTotal = total.coerceAtLeast(1)
        val pct = ((score * 100) / safeTotal).coerceIn(0, 100)
        val passed = pct >= 70
        return runWrite(OperationType.CREATE, "users/$uid/quizAttempts") {
            val payload = mapOf(
                "category" to category.take(100),
                "score" to score.coerceIn(0, safeTotal),
                "total" to safeTotal,
                "percentage" to pct,
                "durationSec" to durationSec.coerceIn(0, 7200),
                "passed" to passed,
                "demo" to false,
                "createdAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).collection("quizAttempts").document().set(payload).await()
            addNotification(uid, "Quiz Completed", "$category: $score/$safeTotal ($pct%) — ${if (passed) "Passed" else "Review Recommended"}", "Training")
            logAudit(uid, "Quiz Completed", "$category ($pct%)", "Training")
        }
    }

    suspend fun addCustomQuestion(q: QuizQuestionItem): Result<Unit> {
        val uid = requireUserId()
        require(q.question.length >= 3 && q.options.size >= 2)
        return runWrite(OperationType.CREATE, "users/$uid/customQuestions") {
            val payload = mapOf(
                "category" to q.category.take(100),
                "question" to q.question.trim().take(600),
                "options" to q.options.map { it.trim().take(240) }.take(6),
                "correctIndex" to q.correctIndex.coerceIn(0, q.options.lastIndex),
                "explanationEn" to q.explanationEn.trim().take(1000),
                "explanationUr" to q.explanationUr.trim().take(1000),
                "difficulty" to q.difficulty.take(30),
                "createdAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).collection("customQuestions").document().set(payload).await()
            logAudit(uid, "Quiz Question Created", q.category, "Training")
        }
    }

    suspend fun createAiConversation(title: String, mode: String, modelUsed: String): Result<String> {
        val uid = requireUserId()
        return runWrite(OperationType.CREATE, "users/$uid/aiConversations") {
            val docRef = userDoc(uid).collection("aiConversations").document()
            docRef.set(
                mapOf(
                    "title" to title.trim().ifBlank { "New Chat" }.take(200),
                    "mode" to mode.take(60),
                    "modelUsed" to modelUsed.take(80),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            docRef.id
        }
    }

    suspend fun appendAiMessage(convId: String, role: String, text: String, modelUsed: String): Result<Unit> {
        val uid = requireUserId()
        return runWrite(OperationType.CREATE, "users/$uid/aiConversations/$convId/messages") {
            userDoc(uid).collection("aiConversations").document(convId)
                .collection("messages").document().set(
                    mapOf(
                        "role" to role,
                        "text" to text.take(20000),
                        "modelUsed" to modelUsed.take(80),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            userDoc(uid).collection("aiConversations").document(convId).update(
                mapOf(
                    "modelUsed" to modelUsed.take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun updateConversationTitle(convId: String, title: String): Result<Unit> {
        val uid = requireUserId()
        return runWrite(OperationType.UPDATE, "users/$uid/aiConversations/$convId") {
            userDoc(uid).collection("aiConversations").document(convId).update(
                mapOf(
                    "title" to title.trim().take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun deleteAiConversation(convId: String): Result<Unit> {
        val uid = requireUserId()
        return runWrite(OperationType.DELETE, "users/$uid/aiConversations/$convId") {
            val msgs = userDoc(uid).collection("aiConversations").document(convId)
                .collection("messages").get().await()
            val batch = db.batch()
            for (doc in msgs.documents) batch.delete(doc.reference)
            batch.delete(userDoc(uid).collection("aiConversations").document(convId))
            batch.commit().await()
        }
    }

    suspend fun markNotificationRead(id: String): Result<Unit> {
        val uid = requireUserId()
        return runWrite(OperationType.UPDATE, "users/$uid/notifications/$id") {
            userDoc(uid).collection("notifications").document(id).update(mapOf("read" to true)).await()
        }
    }

    suspend fun markAllNotificationsRead(unreadIds: List<String>): Result<Unit> {
        val uid = requireUserId()
        return runWrite(OperationType.UPDATE, "users/$uid/notifications") {
            val batch = db.batch()
            unreadIds.take(400).forEach { id ->
                batch.update(userDoc(uid).collection("notifications").document(id), mapOf("read" to true))
            }
            batch.commit().await()
        }
    }

    private suspend fun addNotification(uid: String, title: String, body: String, type: String) {
        try {
            userDoc(uid).collection("notifications").document().set(
                mapOf(
                    "title" to title.take(200),
                    "body" to body.take(1000),
                    "type" to type.take(60),
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
            // Non-blocking secondary write
        }
    }

    private suspend fun logAudit(uid: String, action: String, target: String, category: String) {
        try {
            userDoc(uid).collection("auditLogs").document().set(
                mapOf(
                    "action" to action.take(200),
                    "target" to target.take(200),
                    "category" to category.take(60),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
            // Non-blocking secondary write
        }
    }

    suspend fun loadDemoDataset(): Result<Unit> {
        val uid = requireUserId()
        return runWrite(OperationType.WRITE, "users/$uid") {
            DemoDataFactory.departments.forEach { (name, head, desc) ->
                addDepartment(name, head, desc, "Ext. 100", demo = true)
            }
            DemoDataFactory.doctors.forEach { saveDoctor(it) }
            DemoDataFactory.staff.forEach { saveStaff(it) }
            DemoDataFactory.patients.forEach { savePatient(null, it) }
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            bookAppointment(
                Appointment(
                    department = "General Medicine",
                    doctorName = "DEMO Doctor A (General)",
                    patientName = "DEMO Patient Alpha",
                    date = today,
                    timeSlot = "10:00",
                    status = AppointmentStatuses.CONFIRMED,
                    notes = "Synthetic DEMO visit",
                    demo = true
                ),
                emptyList()
            )
            bookAppointment(
                Appointment(
                    department = "Cardiology Unit",
                    doctorName = "DEMO Doctor B (Cardiology)",
                    patientName = "DEMO Patient Beta",
                    date = today,
                    timeSlot = "11:30",
                    status = AppointmentStatuses.PENDING,
                    notes = "Synthetic DEMO screening",
                    demo = true
                ),
                emptyList()
            )
            saveEmailScan(DemoDataFactory.samplePhishingScan, demo = true)
            saveEmailScan(DemoDataFactory.sampleSuspiciousScan, demo = true)
            saveEmailScan(DemoDataFactory.sampleSafeScan, demo = true)
            addIncident(
                title = "DEMO: High-Score Phishing Lure Detected",
                category = "Phishing",
                severity = "HIGH",
                summary = "Sample incident illustrating escalation workflow for spoofed EHR login message.",
                demo = true
            )
            DemoDataFactory.knowledgeDocs.forEach {
                addKnowledgeDoc(it.title, it.category, it.content, demo = true)
            }
            addNotification(uid, "DEMO Data Loaded", "All sample records are marked DEMO and can be removed safely from Database & Backup.", "System")
            logAudit(uid, "DEMO Dataset Loaded", "Synthetic records", "System")
        }
    }

    suspend fun clearDemoDataOnly(): Result<Int> {
        val uid = requireUserId()
        return runWrite(OperationType.DELETE, "users/$uid") {
            val collections = listOf(
                "departments", "doctors", "staff", "patients",
                "appointments", "emailScans", "securityIncidents", "knowledgeDocs", "quizAttempts"
            )
            var deletedCount = 0
            for (col in collections) {
                val snap = userDoc(uid).collection(col).whereEqualTo("demo", true).get().await()
                if (!snap.isEmpty) {
                    val batch = db.batch()
                    snap.documents.forEach {
                        batch.delete(it.reference)
                        deletedCount++
                    }
                    batch.commit().await()
                }
            }
            logAudit(uid, "DEMO Cleanup", "Removed $deletedCount DEMO records", "System")
            deletedCount
        }
    }
}
