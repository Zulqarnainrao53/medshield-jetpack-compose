package com.example.data

data class TrainingLesson(
    val id: String,
    val category: String,
    val title: String,
    val durationMin: Int,
    val englishSummary: String,
    val urduSummary: String,
    val keyTakeaways: List<String>
)

data class QuizQuestionItem(
    val id: String,
    val category: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationUr: String,
    val difficulty: String = "Medium",
    val isCustom: Boolean = false
)

object TrainingContent {
    val lessons = listOf(
        TrainingLesson(
            id = "les_phish",
            category = "Phishing Awareness",
            title = "Spotting Healthcare Phishing Attacks",
            durationMin = 5,
            englishSummary = "Attackers impersonate EHR vendors, HR payroll, or compliance auditors using urgent messages asking staff to reset passwords or open fake PDFs. Always verify sender domains and Reply-To headers.",
            urduSummary = "حملہ آور ہسپتال سسٹم، تنخواہ یا آڈٹ کے نام پر فوری ای میل بھیج کر پاس ورڈ یا لنک پر کلک کرواتے ہیں۔ ہمیشہ بھیجنے والے کا اصل ای میل ایڈریس چیک کریں۔",
            keyTakeaways = listOf(
                "Check for lookalike domains (e.g., micr0soft vs microsoft).",
                "Treat extreme urgency or threat language as a red flag.",
                "Never enter credentials via an emailed link."
            )
        ),
        TrainingLesson(
            id = "les_email",
            category = "Email Security",
            title = "Safe Email Handling & Headers",
            durationMin = 4,
            englishSummary = "SPF, DKIM, and DMARC verify whether an email truly originated from the claimed domain. If a tool cannot confirm these headers, treat verification status as Unknown/Not Verified.",
            urduSummary = "ای میل کی تصدیق کے لیے SPF، DKIM اور DMARC استعمال ہوتے ہیں۔ اگر تصدیق دستیاب نہ ہو تو مشکوک ای میل پر بھروسہ نہ کریں۔",
            keyTakeaways = listOf(
                "Compare the From address against the Reply-To address.",
                "Avoid opening double-extension files like invoice.pdf.exe.",
                "Report suspicious messages to Cybersecurity Admin."
            )
        ),
        TrainingLesson(
            id = "les_pass",
            category = "Password Protection",
            title = "Strong Passwords & MFA",
            durationMin = 4,
            englishSummary = "Use unique 12+ character passphrases for every medical system. Multi-Factor Authentication (MFA) stops most credential-stuffing attacks even if a password leaks.",
            urduSummary = "ہر ہسپتال اکاؤنٹ کے لیے کم از کم 12 حروف کا مختلف اور مضبوط پاس ورڈ رکھیں اور ہمیشہ MFA آن رکھیں۔",
            keyTakeaways = listOf(
                "Never reuse personal passwords on EHR systems.",
                "Lock workstations when stepping away from nursing desks.",
                "Never share MFA/OTP codes with anyone."
            )
        ),
        TrainingLesson(
            id = "les_privacy",
            category = "Patient Data Privacy",
            title = "Protecting Confidential Patient Records",
            durationMin = 6,
            englishSummary = "Access patient records strictly on a need-to-know basis. Never send identifiable patient data in public WhatsApp chats, unencrypted emails, or AI prompts.",
            urduSummary = "مریض کا ڈیٹا صرف ضرورت کے مطابق دیکھیں۔ مریض کی ذاتی معلومات کبھی واٹس ایپ، غیر محفوظ ای میل یا AI چیٹ میں نہ بھیجیں۔",
            keyTakeaways = listOf(
                "Apply minimum-necessary access rules to medical charts.",
                "Redact patient names/IDs before requesting educational summaries.",
                "Never use external unapproved storage for lab reports."
            )
        ),
        TrainingLesson(
            id = "les_ransom",
            category = "Ransomware Awareness",
            title = "Ransomware Defense & Rapid Isolation",
            durationMin = 5,
            englishSummary = "Ransomware encrypts hospital files and disrupts care. If a device shows unusual file extensions or a ransom note, disconnect it from Wi-Fi/Ethernet immediately and notify Security.",
            urduSummary = "رینسم ویئر ہسپتال کی فائلیں لاک کر دیتا ہے۔ اگر اسکرین پر عجیب پیغام یا فائلیں تبدیل نظر آئیں تو فوراً انٹرنیٹ بند کریں اور سیکورٹی ٹیم کو بتائیں۔",
            keyTakeaways = listOf(
                "Never pay a ransom or negotiate directly.",
                "Maintain regular verified offline backups.",
                "Do not plug unknown USB drives into clinic computers."
            )
        ),
        TrainingLesson(
            id = "les_social",
            category = "Social Engineering",
            title = "Recognizing Phone & Desk Impersonation",
            durationMin = 4,
            englishSummary = "Social engineers may call pretending to be IT support asking for temporary access, or tailgate into restricted wards. Politely verify identity through the official staff directory.",
            urduSummary = "دھوکے باز IT سپورٹ بن کر فون پر پاس ورڈ مانگ سکتے ہیں یا اجازت کے بغیر وارڈ میں داخل ہو سکتے ہیں۔ ہمیشہ سرکاری ڈائریکٹری سے تصدیق کریں۔",
            keyTakeaways = listOf(
                "Verify callers by hanging up and dialing the internal extension.",
                "Challenge unbadged visitors in clinical record rooms.",
                "Do not post staff schedules publicly online."
            )
        ),
        TrainingLesson(
            id = "les_healthcyber",
            category = "Healthcare Cybersecurity",
            title = "Securing Clinical Operations",
            durationMin = 5,
            englishSummary = "Healthcare institutes face elevated targeting because clinical uptime is critical. Patching, least-privilege roles, audit logging, and staff awareness work together.",
            urduSummary = "ہسپتالوں کا ڈیجیٹل نظام ہر وقت محفوظ رکھنا ضروری ہے۔ باقاعدہ اپ ڈیٹ، محدود رسائی اور آڈٹ لاگنگ سے حملے روکے جا سکتے ہیں۔",
            keyTakeaways = listOf(
                "Keep medical workstations and browsers updated.",
                "Report lost tablets or badges immediately.",
                "Follow role-based access strictly."
            )
        ),
        TrainingLesson(
            id = "les_systems",
            category = "Secure Medical Systems",
            title = "Workstation & Network Hygiene",
            durationMin = 4,
            englishSummary = "Separate guest Wi-Fi from clinical device networks. Never install unauthorized software or browser extensions on systems handling appointments or billing.",
            urduSummary = "مریضوں کا Wi-Fi کلینیکل نیٹ ورک سے الگ رکھیں۔ ہسپتال کے کمپیوٹر پر غیر مصدقہ ایپس یا ایکسٹینشنز انسٹال نہ کریں۔",
            keyTakeaways = listOf(
                "Use official institute networks for EHR tasks.",
                "Disable auto-save passwords on shared reception PCs.",
                "Log out completely after finishing a shift."
            )
        )
    )

    val defaultQuestions = listOf(
        QuizQuestionItem(
            id = "q_1",
            category = "Phishing Awareness",
            question = "An email claims your EHR password expires in 2 hours and asks you to sign in via an unfamiliar link. What should you do first?",
            options = listOf(
                "Click the link quickly so you do not lose access",
                "Reply asking if the email is legitimate",
                "Do not click; verify directly via the official portal or IT Admin",
                "Forward it to colleagues to test if the link works"
            ),
            correctIndex = 2,
            explanationEn = "Urgency plus an unfamiliar link is a classic phishing pattern. Always verify independently through the official portal or IT team.",
            explanationUr = "فوری دباؤ اور نامعلوم لنک فشنگ کی نشانی ہیں۔ لنک پر کلک نہ کریں بلکہ سرکاری پورٹل یا IT ٹیم سے تصدیق کریں۔",
            difficulty = "Easy"
        ),
        QuizQuestionItem(
            id = "q_2",
            category = "Email Security",
            question = "You receive an attachment named 'LabReport_2026.pdf.exe'. Why is it dangerous?",
            options = listOf(
                "It is too large for mobile devices",
                "It uses a double extension to disguise an executable program",
                "PDF files always require admin rights",
                "It means the file is encrypted by HIPAA"
            ),
            correctIndex = 1,
            explanationEn = "Windows often hides the last extension, making an .exe malware file look like a safe .pdf document.",
            explanationUr = "ڈبل ایکسٹینشن (.pdf.exe) کے ذریعے خطرناک پروگرام کو PDF دستاویز کی شکل دی جاتی ہے۔",
            difficulty = "Easy"
        ),
        QuizQuestionItem(
            id = "q_3",
            category = "Email Security",
            question = "If an email scanner does not actually check DNS records, how should SPF/DKIM/DMARC status be displayed?",
            options = listOf(
                "Passed (Verified)",
                "Failed",
                "Not Verified / Unknown",
                "Safe by default"
            ),
            correctIndex = 2,
            explanationEn = "Security tools must never claim cryptographic header verification without actually querying DNS and signatures.",
            explanationUr = "جب تک اصل جانچ نہ ہو جائے، SPF/DKIM/DMARC کی حیثیت 'Not Verified' یعنی غیر تصدیق شدہ دکھانی چاہیے۔",
            difficulty = "Medium"
        ),
        QuizQuestionItem(
            id = "q_4",
            category = "Password Protection",
            question = "What is the best protection against a leaked staff password being used from another country?",
            options = listOf(
                "Writing the password on a sticky note",
                "Enabling Multi-Factor Authentication (MFA)",
                "Changing only one digit at the end each year",
                "Sharing one strong password across the whole department"
            ),
            correctIndex = 1,
            explanationEn = "MFA requires a second independent factor, blocking unauthorized sign-ins even with a stolen password.",
            explanationUr = "MFA دوسرے حفاظتی کوڈ کے ذریعے چوری شدہ پاس ورڈ سے بھی لاگ ان کو روکتا ہے۔",
            difficulty = "Easy"
        ),
        QuizQuestionItem(
            id = "q_5",
            category = "Patient Data Privacy",
            question = "Is it safe to paste a patient's full name, phone number, and diagnosis into a general AI chat or WhatsApp inquiry link?",
            options = listOf(
                "Yes, if you delete the chat afterwards",
                "Yes, as long as the Wi-Fi is password protected",
                "No — never send identifiable patient records to external AI or WhatsApp URLs",
                "Only if the patient is a friend"
            ),
            correctIndex = 2,
            explanationEn = "Identifiable patient data must never be transmitted in WhatsApp URLs or external AI prompts without explicit authorization and de-identification.",
            explanationUr = "مریض کی ذاتی شناخت ظاہر کرنے والا ڈیٹا کبھی واٹس ایپ لنک یا AI پرامپٹ میں نہیں بھیجنا چاہیے۔",
            difficulty = "Easy"
        ),
        QuizQuestionItem(
            id = "q_6",
            category = "Ransomware Awareness",
            question = "A reception computer suddenly renames files to '.locked' and displays a ransom note. What is the immediate first step?",
            options = listOf(
                "Pay the ransom from petty cash",
                "Disconnect the computer from the network and alert Security immediately",
                "Reboot it ten times",
                "Copy the files onto a shared USB drive"
            ),
            correctIndex = 1,
            explanationEn = "Isolating the affected host prevents ransomware from spreading laterally to hospital servers and backups.",
            explanationUr = "متاثرہ کمپیوٹر کو فوراً نیٹ ورک سے الگ کر کے سیکورٹی ٹیم کو اطلاع دیں تاکہ باقی سسٹم محفوظ رہیں۔",
            difficulty = "Medium"
        ),
        QuizQuestionItem(
            id = "q_7",
            category = "Social Engineering",
            question = "Someone calls saying they are from IT Support and asks for your one-time MFA code to finish a system upgrade. What do you do?",
            options = listOf(
                "Read the code quickly to help them",
                "Text it instead of saying it out loud",
                "Refuse — real IT support never asks for your MFA code",
                "Give them your supervisor's code"
            ),
            correctIndex = 2,
            explanationEn = "IT administrators never need your personal MFA code. Sharing it hands attackers instant account takeover.",
            explanationUr = "اصل IT ٹیم کبھی آپ کا MFA کوڈ نہیں مانگتی۔ کوڈ بتانے سے اکاؤنٹ ہیک ہو سکتا ہے۔",
            difficulty = "Easy"
        ),
        QuizQuestionItem(
            id = "q_8",
            category = "Healthcare Cybersecurity",
            question = "What does the Principle of Least Privilege mean for hospital staff accounts?",
            options = listOf(
                "Everyone receives Super Admin access for convenience",
                "Users only get access strictly needed for their assigned role",
                "Patients can view other patients in the same ward",
                "Accounts never expire"
            ),
            correctIndex = 1,
            explanationEn = "Limiting permissions by role minimizes damage if an account is compromised and protects patient privacy.",
            explanationUr = "ہر ملازم کو صرف اس کے کام کے مطابق رسائی دی جاتی ہے تاکہ ڈیٹا محفوظ رہے۔",
            difficulty = "Medium"
        ),
        QuizQuestionItem(
            id = "q_9",
            category = "Secure Medical Systems",
            question = "Why must a clinic separate patient/guest Wi-Fi from clinical workstation networks?",
            options = listOf(
                "To prevent guests from reaching internal medical servers and devices",
                "Because guest phones cannot use Wi-Fi",
                "To double printing speed",
                "Only for billing reports"
            ),
            correctIndex = 0,
            explanationEn = "Network segmentation blocks infected visitor devices from probing EHR systems or imaging equipment.",
            explanationUr = "مہمانوں کے Wi-Fi کو الگ رکھنے سے ہسپتال کے اندرونی سرورز وائرس اور حملوں سے محفوظ رہتے ہیں۔",
            difficulty = "Medium"
        ),
        QuizQuestionItem(
            id = "q_10",
            category = "Phishing Awareness",
            question = "When the 'From' domain is 'billing@clinic-care.com' and 'Reply-To' is 'urgent-desk@pay-verify.xyz', this indicates:",
            options = listOf(
                "Normal internal email routing",
                "A high-risk Reply-To mismatch common in phishing",
                "An automatically verified DMARC signature",
                "A compressed attachment"
            ),
            correctIndex = 1,
            explanationEn = "Mismatched Reply-To domains redirect responses to attacker-controlled mailboxes.",
            explanationUr = "جب From اور Reply-To ڈومین مختلف ہوں تو یہ دھوکہ دہی اور فشنگ کی واضح علامت ہے۔",
            difficulty = "Medium"
        )
    )
}
