package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

enum class AiAssistantMode(
    val label: String,
    val modelName: String,
    val thinkingLevel: ThinkingLevel,
    val subtitle: String
) {
    GENERAL(
        label = "General",
        modelName = "gemini-4-hydrogen",
        thinkingLevel = ThinkingLevel.LOW,
        subtitle = "Balanced healthcare & security guidance"
    ),
    FAST(
        label = "Fast",
        modelName = "gemini-3.5-flash-lite",
        thinkingLevel = ThinkingLevel.MINIMAL,
        subtitle = "Quick answers & short quiz drills"
    ),
    DEEP(
        label = "Deep",
        modelName = "gemini-3.8-flash",
        thinkingLevel = ThinkingLevel.LOW,
        subtitle = "Complex phishing & policy reasoning"
    )
}

class MedShieldAiRepository {

    private companion object {
        const val TAG = "MedShieldAiRepo"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L
        val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_PHRASES = listOf(
            "unavailable", "overloaded", "high demand", "resource exhausted",
            "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
        )
    }

    private fun buildSystemInstruction(
        settings: InstituteSettings,
        approvedDocs: List<KnowledgeDoc>
    ): Content {
        val docContext = if (approvedDocs.isEmpty()) {
            "No approved Knowledge Base documents have been uploaded yet."
        } else {
            approvedDocs.filter { it.approved }.take(8).joinToString("\n\n") {
                "[${it.category}] ${it.title}: ${it.content.take(800)}"
            }
        }

        val instituteContext = """
            Institute Name: ${settings.instituteName}
            Tagline: ${settings.tagline}
            Description: ${settings.description}
            Address: ${listOf(settings.address, settings.city, settings.country).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "Not configured" }}
            Official Email: ${settings.officialEmail.ifBlank { "Not configured" }}
            Phone: ${settings.phoneNumber.ifBlank { "Not configured" }}
            WhatsApp: ${settings.normalizedWhatsAppDigits().ifBlank { "Not configured" }}
            Business Hours: ${settings.businessHours.ifBlank { "Not configured" }}
        """.trimIndent()

        return content {
            text(
                """
                You are MedShield AI, the intelligent Healthcare Institute Management & Cybersecurity Assistant for MedShield HealthTech.
                Tagline: "Protecting Healthcare. Securing Every Patient."

                STRICT SAFETY & HONESTY RULES:
                1. NEVER diagnose patients, prescribe medications, or replace a qualified physician. For medical questions, provide only general educational information and advise consulting a licensed clinician.
                2. NEVER invent institute contact details, doctor names, credentials, accreditations, or policies. If information is missing from the configured context below, reply honestly: "I do not have verified information about this."
                3. NEVER claim SPF, DKIM, DMARC, or malware verification unless explicitly verified by an external gateway.
                4. Remind users never to share identifiable private patient records inside AI chat prompts.
                5. Support English AND simple Urdu explanations whenever asked (especially for cybersecurity awareness and quiz preparation).
                6. For Quiz Preparation, generate clean practice MCQs with options, correct answer, and brief explanation.

                CONFIGURED INSTITUTE INFORMATION (No patient data included):
                $instituteContext

                APPROVED KNOWLEDGE BASE DOCUMENTS:
                $docContext
                """.trimIndent()
            )
        }
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemInstruction
    )

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    suspend fun streamChatReply(
        mode: AiAssistantMode,
        history: List<AiMessage>,
        userPrompt: String,
        settings: InstituteSettings,
        approvedDocs: List<KnowledgeDoc>,
        onChunk: (accumulated: String, modelUsed: String) -> Unit
    ): Result<Pair<String, String>> {
        val sysInstruction = buildSystemInstruction(settings, approvedDocs)
        val primary by lazy { createModel(mode.modelName, mode.thinkingLevel, sysInstruction) }
        val fallback by lazy { createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, sysInstruction) }
        val geminiHistory = history.takeLast(16).map { msg ->
            content(if (msg.role == "model") "model" else "user") { text(msg.text) }
        }

        suspend fun execute(model: GenerativeModel, modelLabel: String): String {
            val chat = model.startChat(history = geminiHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString(), modelLabel)
                }
            }
            return buffer.toString()
        }

        return try {
            val result = try {
                val text = withTimeout(PRIMARY_TIMEOUT_MS) { execute(primary, mode.modelName) }
                text to mode.modelName
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary model ${mode.modelName} timed out; failing over to gemini-3.5-flash-lite", e)
                val text = withTimeout(FALLBACK_TIMEOUT_MS) { execute(fallback, "gemini-3.5-flash-lite") }
                text to "gemini-3.5-flash-lite"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (mode.modelName == "gemini-3.5-flash-lite" || !isTransientFailure(e)) throw e
                Log.w(TAG, "Transient failure on ${mode.modelName}; failing over to gemini-3.5-flash-lite", e)
                val text = withTimeout(FALLBACK_TIMEOUT_MS) { execute(fallback, "gemini-3.5-flash-lite") }
                text to "gemini-3.5-flash-lite"
            }
            if (result.first.isBlank()) {
                Result.failure(IllegalStateException("MedShield AI returned an empty response. Please retry."))
            } else {
                Result.success(result)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "MedShield AI request timed out after fallback", e)
            Result.failure(IllegalStateException("Request timed out. Please check connectivity and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "MedShield AI generation failed", e)
            Result.failure(e)
        }
    }

    suspend fun explainPhishingScan(
        scan: PhishingAnalysisResult,
        settings: InstituteSettings
    ): Result<String> {
        val sys = buildSystemInstruction(settings, emptyList())
        val prompt = """
            Provide a concise defensive cybersecurity assessment (4–6 short bullets max) for this email scan result.
            Do NOT open URLs and clearly note that SPF/DKIM/DMARC/malware scans are Not Verified.

            Sender: ${scan.senderEmail}
            Reply-To: ${scan.replyTo.ifBlank { "Same / Missing" }}
            Subject: ${scan.subject}
            Local Threat Score: ${scan.threatScore}/100 (${scan.classification})
            Indicators: ${scan.indicators.joinToString("; ").ifBlank { "None" }}
            Reasons: ${scan.reasons.joinToString("; ")}
        """.trimIndent()
        return streamChatReply(
            mode = AiAssistantMode.FAST,
            history = emptyList(),
            userPrompt = prompt,
            settings = settings,
            approvedDocs = emptyList(),
            onChunk = { _, _ -> }
        ).map { it.first }
    }
}
