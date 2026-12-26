package com.example.data

import kotlin.math.min

data class PhishingAnalysisResult(
    val senderEmail: String,
    val senderDomain: String,
    val replyTo: String,
    val subject: String,
    val bodyExcerpt: String,
    val threatScore: Int,
    val classification: String, // SAFE, SUSPICIOUS, PHISHING
    val reasons: List<String>,
    val indicators: List<String>,
    val recommendations: List<String>,
    val explanation: String,
    val spfStatus: String = "Not Verified",
    val dkimStatus: String = "Not Verified",
    val dmarcStatus: String = "Not Verified",
    val malwareStatus: String = "Not Verified"
)

object PhishingAnalyzer {

    private val urgencyKeywords = listOf(
        "urgent", "immediately", "action required", "account suspended",
        "within 24 hours", "verify now", "expires today", "final warning",
        "locked out", "unauthorized access", "confirm your identity", "deactivate"
    )

    private val credentialKeywords = listOf(
        "password", "reset your login", "sign in here", "verify account",
        "enter your credentials", "mfa code", "otp", "one-time passcode",
        "bank account", "wire transfer", "gift card", "invoice overdue"
    )

    private val healthcareLures = listOf(
        "hipaa violation", "ehr access", "patient portal reset", "emr upgrade",
        "lab result encrypted", "insurance claim denied", "medical license suspended",
        "compliance audit penalty", "hospital payroll update", "prescription authorization"
    )

    private val riskyExtensions = listOf(
        ".exe", ".scr", ".bat", ".cmd", ".js", ".vbs", ".ps1", ".hta",
        ".docm", ".xlsm", ".pptm", ".zip", ".rar", ".iso", ".html", ".htm"
    )

    private val suspiciousTlds = listOf(
        ".xyz", ".top", ".click", ".zip", ".ru", ".tk", ".ml", ".gq", ".cf", ".support", ".secure"
    )

    private val urlShorteners = listOf("bit.ly", "tinyurl.com", "t.co", "rb.gy", "is.gd", "shorturl.at")

    private val knownBrands = listOf(
        "microsoft.com", "google.com", "gmail.com", "outlook.com", "office.com",
        "apple.com", "paypal.com", "who.int", "nih.gov", "cdc.gov", "dropbox.com"
    )

    private val urlRegex = Regex("""https?://[^\s<>"')\]]+""", RegexOption.IGNORE_CASE)
    private val ipUrlRegex = Regex("""https?://\d{1,3}(?:\.\d{1,3}){3}""", RegexOption.IGNORE_CASE)

    fun analyze(
        senderEmail: String,
        replyTo: String,
        subject: String,
        body: String,
        attachmentNames: String
    ): PhishingAnalysisResult {
        var score = 0
        val reasons = mutableListOf<String>()
        val indicators = mutableListOf<String>()

        val cleanSender = senderEmail.trim().lowercase()
        val cleanReplyTo = replyTo.trim().lowercase()
        val senderDomain = cleanSender.substringAfter("@", "").substringBefore(">").trim()
        val replyDomain = cleanReplyTo.substringAfter("@", "").substringBefore(">").trim()
        val combinedText = "$subject\n$body".lowercase()

        if (cleanSender.isNotBlank() && !cleanSender.contains("@")) {
            score += 15
            reasons += "Sender address format appears malformed or incomplete."
            indicators += "Malformed sender: $cleanSender"
        }

        if (senderDomain.isNotBlank()) {
            // Suspicious TLD
            if (suspiciousTlds.any { senderDomain.endsWith(it) }) {
                score += 20
                reasons += "Sender domain uses a high-risk top-level domain frequently seen in phishing."
                indicators += "High-risk TLD: $senderDomain"
            }
            // Typosquatting check
            val lookalike = knownBrands.firstOrNull { brand ->
                val dist = levenshtein(senderDomain, brand)
                dist in 1..2 && senderDomain != brand
            }
            if (lookalike != null) {
                score += 30
                reasons += "Sender domain closely resembles a well-known domain ('$lookalike') — possible typosquatting."
                indicators += "Lookalike domain: $senderDomain ≈ $lookalike"
            }
            // Hyphenated impersonation pattern
            if (senderDomain.count { it == '-' } >= 2 ||
                listOf("verify", "secure", "login", "support", "hipaa", "ehr").any {
                    it in senderDomain && senderDomain !in knownBrands
                }
            ) {
                score += 15
                reasons += "Sender domain contains security/healthcare lure keywords or excessive hyphens."
                indicators += "Domain impersonation pattern: $senderDomain"
            }
        }

        // Reply-To mismatch
        if (replyDomain.isNotBlank() && senderDomain.isNotBlank() && replyDomain != senderDomain) {
            score += 22
            reasons += "Reply-To domain ('$replyDomain') does not match Sender domain ('$senderDomain')."
            indicators += "Reply-To mismatch: $replyDomain ≠ $senderDomain"
        }

        // Urgency language
        val matchedUrgency = urgencyKeywords.filter { it in combinedText }
        if (matchedUrgency.isNotEmpty()) {
            val pts = min(20, 8 + matchedUrgency.size * 5)
            score += pts
            reasons += "Contains high-pressure urgency language designed to rush user action."
            indicators += "Urgency phrases: ${matchedUrgency.take(4).joinToString(", ")}"
        }

        // Credential theft
        val matchedCreds = credentialKeywords.filter { it in combinedText }
        if (matchedCreds.isNotEmpty()) {
            val pts = min(25, 10 + matchedCreds.size * 6)
            score += pts
            reasons += "Requests credentials, sensitive account verification, or financial action."
            indicators += "Credential/financial cues: ${matchedCreds.take(4).joinToString(", ")}"
        }

        // Healthcare-specific phishing
        val matchedHealth = healthcareLures.filter { it in combinedText }
        if (matchedHealth.isNotEmpty()) {
            score += min(25, 12 + matchedHealth.size * 6)
            reasons += "Uses healthcare-specific social engineering lures (EHR/HIPAA/lab/payroll)."
            indicators += "Healthcare lure: ${matchedHealth.take(3).joinToString(", ")}"
        }

        // URLs inspection (never fetches or opens URLs!)
        val urls = urlRegex.findAll(body).map { it.value }.distinct().toList()
        for (url in urls.take(10)) {
            val lower = url.lowercase()
            if (lower.startsWith("http://")) {
                score += 10
                reasons += "Contains an unencrypted HTTP link."
                indicators += "Insecure HTTP URL: ${url.take(60)}"
            }
            if (ipUrlRegex.containsMatchIn(lower)) {
                score += 28
                reasons += "Link points directly to a raw IP address instead of a verified hostname."
                indicators += "Raw IP URL: ${url.take(60)}"
            }
            val host = lower.substringAfter("://").substringBefore("/").substringBefore("?")
            if (urlShorteners.any { host == it || host.endsWith(".$it") }) {
                score += 18
                reasons += "Contains a shortened URL that hides the true destination."
                indicators += "URL shortener: $host"
            }
            if (suspiciousTlds.any { host.endsWith(it) }) {
                score += 20
                reasons += "Embedded link uses a high-risk top-level domain ($host)."
                indicators += "Suspicious link host: $host"
            }
            if (senderDomain.isNotBlank() && host.isNotBlank() &&
                !host.endsWith(senderDomain) && !senderDomain.endsWith(host)
            ) {
                indicators += "External link domain: $host"
            }
        }

        // Attachment metadata inspection (never executes files!)
        val attachments = attachmentNames.split(",", ";", "\n")
            .map { it.trim() }
            .filter { it.isNotBlank() }
        for (att in attachments) {
            val lower = att.lowercase()
            val dotCount = lower.count { it == '.' }
            if (dotCount >= 2 && riskyExtensions.any { lower.endsWith(it) }) {
                score += 35
                reasons += "Attachment '$att' uses a double extension ending in an executable or high-risk type."
                indicators += "Double-extension attachment: $att"
            } else if (riskyExtensions.any { lower.endsWith(it) }) {
                score += 22
                reasons += "Attachment '$att' has a potentially dangerous extension commonly abused for malware."
                indicators += "Risky attachment extension: $att"
            }
        }

        val finalScore = score.coerceIn(0, 100)
        val classification = when {
            finalScore >= 60 -> "PHISHING"
            finalScore >= 28 -> "SUSPICIOUS"
            else -> "SAFE"
        }

        if (reasons.isEmpty()) {
            reasons += "No common heuristic phishing indicators were detected in the provided text."
        }

        val recommendations = when (classification) {
            "PHISHING" -> listOf(
                "Do NOT click any links or download/open attachments.",
                "Do NOT reply or share passwords, MFA codes, or patient information.",
                "Report this message immediately to your Cybersecurity Administrator.",
                "Log a Security Incident in MedShield Control Center and block the sender domain."
            )
            "SUSPICIOUS" -> listOf(
                "Verify the sender independently via an official phone number (never the number in the email).",
                "Hover over links only in a safe desktop client or inspect the full domain before visiting.",
                "Confirm attachment authenticity with the claimed department prior to opening.",
                "Escalate to IT/Security if you were not expecting this message."
            )
            else -> listOf(
                "Still exercise standard caution — heuristic analysis cannot guarantee full authenticity.",
                "Verify SPF, DKIM, and DMARC headers in your mail gateway before trusting sensitive requests.",
                "Never transmit identifiable patient records over unencrypted email."
            )
        }

        val explanation = when (classification) {
            "PHISHING" -> "Heuristic analysis flagged strong phishing signals (score $finalScore/100). Treat this email as hostile until independently verified. Technical checks (SPF, DKIM, DMARC, and attachment malware scanning) are NOT verified by this offline analyzer."
            "SUSPICIOUS" -> "Heuristic analysis identified moderate risk cues (score $finalScore/100). Proceed only after out-of-band verification. Note that SPF, DKIM, DMARC, and malware scanning remain Not Verified."
            else -> "Low heuristic risk score ($finalScore/100). No strong phishing keywords, spoofed domains, or risky attachments were detected locally. Technical header checks (SPF/DKIM/DMARC) remain Not Verified."
        }

        return PhishingAnalysisResult(
            senderEmail = senderEmail.trim(),
            senderDomain = senderDomain,
            replyTo = replyTo.trim(),
            subject = subject.trim(),
            bodyExcerpt = body.trim().take(600),
            threatScore = finalScore,
            classification = classification,
            reasons = reasons.distinct(),
            indicators = indicators.distinct(),
            recommendations = recommendations,
            explanation = explanation
        )
    }

    private fun levenshtein(a: String, b: String): Int {
        val m = a.length
        val n = b.length
        if (m == 0) return n
        if (n == 0) return m
        val dp = Array(m + 1) { IntArray(n + 1) }
        for (i in 0..m) dp[i][0] = i
        for (j in 0..n) dp[0][j] = j
        for (i in 1..m) {
            for (j in 1..n) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[m][n]
    }
}
