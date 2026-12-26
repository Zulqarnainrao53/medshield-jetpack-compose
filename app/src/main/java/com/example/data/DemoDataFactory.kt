package com.example.data

object DemoDataFactory {
    val departments = listOf(
        Triple("General Medicine", "Placeholder Lead A", "Primary clinical consultations & diagnostics (DEMO)"),
        Triple("Cardiology Unit", "Placeholder Lead B", "Cardiac screening & preventive care (DEMO)"),
        Triple("Clinical Laboratory", "Placeholder Lead C", "Routine & specialized lab diagnostics (DEMO)"),
        Triple("Cybersecurity & IT", "Security Lead (DEMO)", "Email defense, access control & backups (DEMO)")
    )

    val doctors = listOf(
        Doctor(
            doctorCode = "MS-DR-101",
            fullName = "DEMO Doctor A (General)",
            department = "General Medicine",
            specialization = "Internal Medicine (Sample)",
            contact = "placeholder-a@example.invalid",
            availability = "Mon–Fri, 09:00–14:00",
            status = "ACTIVE",
            demo = true
        ),
        Doctor(
            doctorCode = "MS-DR-102",
            fullName = "DEMO Doctor B (Cardiology)",
            department = "Cardiology Unit",
            specialization = "Cardiology (Sample)",
            contact = "placeholder-b@example.invalid",
            availability = "Mon–Thu, 10:00–16:00",
            status = "ACTIVE",
            demo = true
        )
    )

    val staff = listOf(
        StaffMember(
            staffCode = "MS-ST-201",
            fullName = "DEMO Staff Member 1",
            email = "staff1@example.invalid",
            phone = "000-000-0101",
            department = "General Medicine",
            jobTitle = "Front Desk Coordinator",
            role = "Receptionist",
            joiningDate = "2026-01-15",
            status = "ACTIVE",
            trainingPercent = 80L,
            demo = true
        ),
        StaffMember(
            staffCode = "MS-ST-202",
            fullName = "DEMO Staff Member 2",
            email = "staff2@example.invalid",
            phone = "000-000-0102",
            department = "Cybersecurity & IT",
            jobTitle = "Security Analyst",
            role = "Cybersecurity Administrator",
            joiningDate = "2026-02-01",
            status = "ACTIVE",
            trainingPercent = 100L,
            demo = true
        ),
        StaffMember(
            staffCode = "MS-ST-203",
            fullName = "DEMO Staff Member 3",
            email = "staff3@example.invalid",
            phone = "000-000-0103",
            department = "Clinical Laboratory",
            jobTitle = "Lab Technician",
            role = "Laboratory Staff",
            joiningDate = "2026-03-10",
            status = "ACTIVE",
            trainingPercent = 60L,
            demo = true
        )
    )

    val patients = listOf(
        Patient(
            patientCode = "MS-PT-DEMO1",
            fullName = "DEMO Patient Alpha",
            dateOfBirth = "1990-05-14",
            gender = "Unspecified",
            phone = "000-000-0001",
            email = "demo-alpha@example.invalid",
            address = "Sample Address Line (DEMO)",
            emergencyContact = "Sample Emergency Contact",
            assignedDoctor = "DEMO Doctor A (General)",
            medicalNotes = "Synthetic DEMO record for testing workflows only. Not real patient data.",
            demo = true
        ),
        Patient(
            patientCode = "MS-PT-DEMO2",
            fullName = "DEMO Patient Beta",
            dateOfBirth = "1984-11-02",
            gender = "Unspecified",
            phone = "000-000-0002",
            email = "demo-beta@example.invalid",
            address = "Sample Address Line (DEMO)",
            emergencyContact = "Sample Emergency Contact",
            assignedDoctor = "DEMO Doctor B (Cardiology)",
            medicalNotes = "Synthetic DEMO record for testing workflows only.",
            demo = true
        )
    )

    val samplePhishingScan = PhishingAnalyzer.analyze(
        senderEmail = "security@micr0soft-ehr-verify.xyz",
        replyTo = "urgent-desk@billing-reset.top",
        subject = "URGENT: EHR Account Suspended — Verify Password Within 24 Hours",
        body = "Your hospital EHR access faces a HIPAA violation penalty. Click http://192.0.2.45/login or open ComplianceNotice.pdf.exe immediately.",
        attachmentNames = "ComplianceNotice.pdf.exe"
    )

    val sampleSafeScan = PhishingAnalyzer.analyze(
        senderEmail = "updates@clinic-placeholder.example",
        replyTo = "updates@clinic-placeholder.example",
        subject = "Monthly Staff Meeting Schedule",
        body = "Reminder: The monthly general staff meeting will be held in Conference Room B on Friday at 11:00.",
        attachmentNames = "meeting_agenda.txt"
    )

    val sampleSuspiciousScan = PhishingAnalyzer.analyze(
        senderEmail = "payroll@hr-portal-secure.com",
        replyTo = "payroll@hr-portal-secure.com",
        subject = "Action Required: Confirm your payroll deposit",
        body = "Please confirm your bank account via https://tinyurl.com/sample-check before Friday.",
        attachmentNames = ""
    )

    val knowledgeDocs = listOf(
        KnowledgeDoc(
            title = "Appointment Booking Policy (DEMO)",
            category = "Policy",
            content = "Appointments can be booked Mon–Sat between 09:00 and 16:30. Overlapping bookings for the same doctor and time slot are blocked automatically. Contact the institute front desk via configured phone or email for rescheduling.",
            approved = true,
            demo = true
        ),
        KnowledgeDoc(
            title = "Phishing Escalation Protocol (DEMO)",
            category = "Cybersecurity",
            content = "When a staff member receives a suspicious email, they must NOT click links, open attachments, or reply. Immediately scan the message in MedShield Email Phishing Detector and escalate any HIGH threat score (>= 60) as a Security Incident.",
            approved = true,
            demo = true
        )
    )
}
