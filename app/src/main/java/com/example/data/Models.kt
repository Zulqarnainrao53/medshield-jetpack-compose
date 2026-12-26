package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object MedShieldRoles {
    val ALL = listOf(
        "Super Admin",
        "Institute Administrator",
        "Doctor",
        "Nurse",
        "Receptionist",
        "Laboratory Staff",
        "Billing Staff",
        "Cybersecurity Administrator",
        "Training Manager",
        "Patient"
    )
}

object AppointmentStatuses {
    const val PENDING = "Pending"
    const val CONFIRMED = "Confirmed"
    const val COMPLETED = "Completed"
    const val CANCELLED = "Cancelled"
    val ALL = listOf(PENDING, CONFIRMED, COMPLETED, CANCELLED)
}

object TimeSlots {
    val DEFAULT = listOf(
        "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
        "12:00", "14:00", "14:30", "15:00", "15:30", "16:00", "16:30"
    )
}

object TrainingCategories {
    val ALL = listOf(
        "Phishing Awareness",
        "Email Security",
        "Password Protection",
        "Patient Data Privacy",
        "Ransomware Awareness",
        "Social Engineering",
        "Healthcare Cybersecurity",
        "Secure Medical Systems"
    )
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = "Super Admin",
    val department: String = "",
    val jobTitle: String = "",
    val phone: String = "",
    val themeId: String = "clinical_blue",
    val darkMode: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InstituteSettings(
    @DocumentId val id: String = "",
    val instituteName: String = "Your Medical Institute",
    val tagline: String = "Protecting Healthcare. Securing Every Patient.",
    val description: String = "Configure your official institute introduction, address, and contact channels in Institute Settings.",
    val address: String = "",
    val city: String = "",
    val country: String = "",
    val website: String = "",
    val officialEmail: String = "",
    val whatsappCountryCode: String = "",
    val whatsappNumber: String = "",
    val phoneNumber: String = "",
    val secondaryPhone: String = "",
    val emergencyContact: String = "",
    val contactPerson: String = "",
    val businessHours: String = "Mon–Sat, 09:00–17:00 (Placeholder)",
    val aiEnabled: Boolean = true,
    val retentionDays: Long = 90L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun normalizedWhatsAppDigits(): String {
        val raw = "${whatsappCountryCode}${whatsappNumber}"
        return raw.replace(Regex("[^0-9]"), "")
    }

    fun whatsAppUrl(message: String = "Hello, I have a general inquiry for the institute."): String {
        val digits = normalizedWhatsAppDigits()
        if (digits.isBlank()) return ""
        val encoded = java.net.URLEncoder.encode(message, "UTF-8")
        return "https://wa.me/$digits?text=$encoded"
    }

    fun mailtoUrl(): String = if (officialEmail.isBlank()) "" else "mailto:${officialEmail.trim()}"

    fun telUrl(): String {
        val cleaned = phoneNumber.replace(Regex("[^0-9+]"), "")
        return if (cleaned.isBlank()) "" else "tel:$cleaned"
    }
}

@Keep
@IgnoreExtraProperties
data class Department(
    @DocumentId val id: String = "",
    val name: String = "",
    val headName: String = "",
    val description: String = "",
    val extension: String = "",
    val active: Boolean = true,
    val demo: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Patient(
    @DocumentId val id: String = "",
    val patientCode: String = "",
    val fullName: String = "",
    val dateOfBirth: String = "",
    val gender: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val emergencyContact: String = "",
    val assignedDoctor: String = "",
    val medicalNotes: String = "",
    val demo: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Doctor(
    @DocumentId val id: String = "",
    val doctorCode: String = "",
    val fullName: String = "",
    val department: String = "",
    val specialization: String = "",
    val contact: String = "",
    val availability: String = "Mon–Fri, 09:00–16:00",
    val status: String = "ACTIVE",
    val demo: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StaffMember(
    @DocumentId val id: String = "",
    val staffCode: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val department: String = "",
    val jobTitle: String = "",
    val role: String = "Receptionist",
    val joiningDate: String = "",
    val status: String = "ACTIVE",
    val trainingPercent: Long = 0L,
    val demo: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Appointment(
    @DocumentId val id: String = "",
    val department: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val patientId: String = "",
    val patientName: String = "",
    val date: String = "",
    val timeSlot: String = "",
    val status: String = AppointmentStatuses.PENDING,
    val notes: String = "",
    val demo: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EmailScan(
    @DocumentId val id: String = "",
    val senderEmail: String = "",
    val replyTo: String = "",
    val subject: String = "",
    val bodyExcerpt: String = "",
    val threatScore: Long = 0L,
    val classification: String = "SAFE",
    val reasons: List<String> = emptyList(),
    val indicators: List<String> = emptyList(),
    val recommendations: List<String> = emptyList(),
    val explanation: String = "",
    val aiAssessment: String = "",
    val falsePositive: Boolean = false,
    val spfStatus: String = "Not Verified",
    val dkimStatus: String = "Not Verified",
    val dmarcStatus: String = "Not Verified",
    val malwareStatus: String = "Not Verified",
    val demo: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SecurityIncident(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "Phishing",
    val severity: String = "MEDIUM",
    val status: String = "OPEN",
    val summary: String = "",
    val demo: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class KnowledgeDoc(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "Policy",
    val content: String = "",
    val approved: Boolean = true,
    val demo: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val category: String = "",
    val score: Long = 0L,
    val total: Long = 1L,
    val percentage: Long = 0L,
    val durationSec: Long = 0L,
    val passed: Boolean = false,
    val demo: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomQuestion(
    @DocumentId val id: String = "",
    val category: String = "Phishing Awareness",
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanationEn: String = "",
    val explanationUr: String = "",
    val difficulty: String = "Medium",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiConversation(
    @DocumentId val id: String = "",
    val title: String = "New Chat",
    val mode: String = "General",
    val modelUsed: String = "gemini-4-hydrogen",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiMessage(
    @DocumentId val id: String = "",
    val role: String = "user",
    val text: String = "",
    val modelUsed: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "System",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val action: String = "",
    val target: String = "",
    val category: String = "System",
    @ServerTimestamp val createdAt: Timestamp? = null
)
