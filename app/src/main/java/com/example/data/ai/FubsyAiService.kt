package com.example.data.ai

import android.graphics.Bitmap
import com.example.data.model.PaymentRecord
import com.example.data.model.StudioBooking
import com.example.data.model.StudioCategory
import com.example.ui.i18n.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.asImageOrNull
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
)

data class SmartSearchResult(
    val matchedStudioIds: List<String>,
    val explanation: String,
)

/**
 * Real cloud AI engine powered by Firebase AI Logic + App Check.
 * Never returns mock or hardcoded AI answers; all errors surface transparently.
 */
class FubsyAiService {

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                temperature = 0.4f
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            },
            systemInstruction = content {
                text(
                    "You are the official AI Business & Service Assistant for FUBSY POINT (West Bengal, India). " +
                        "Respond accurately, concisely, and respectfully in Bengali (বাংলা) or English matching the user's language. " +
                        "Fubsy Point offers 32 service studios including Photo Studio, Signature Studio, PDF Studio, Government Application Studio, " +
                        "Document Studio, Official Size Resizer, Printing Studio, NSDL/UTI PAN, Education, Business & Accounting, Insurance, InstantPay, WhatsApp, and AI Studios. " +
                        "Never fabricate government approvals, legal rulings, payment receipts, or API credentials."
                )
            },
        )
    }

    private val fastFallbackModel: GenerativeModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                temperature = 0.35f
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
            systemInstruction = content {
                text(
                    "You are the official AI Assistant for FUBSY POINT (West Bengal, India). " +
                        "Answer concisely and helpfully in Bengali or English without inventing payment/government facts."
                )
            },
        )
    }

    private val smartSearchModel: GenerativeModel by lazy {
        val smartSearchSchema = Schema.obj(
            properties = mapOf(
                "matchedIds" to Schema.array(
                    Schema.string(description = "Exact studio id from the provided catalog"),
                ),
                "explanation" to Schema.string(
                    description = "Short 1-2 sentence explanation in the user's language (Bengali or English)",
                ),
            ),
        )
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                temperature = 0.1f
                maxOutputTokens = 1024
                responseMimeType = "application/json"
                responseSchema = smartSearchSchema
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
        )
    }

    private val photoEnhanceModel: GenerativeModel by lazy {
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            },
        )
    }

    private fun isRetryableFallbackError(error: Throwable): Boolean {
        val root = generateSequence(error) { it.cause }.lastOrNull() ?: error
        return when {
            error is TimeoutCancellationException || root is TimeoutCancellationException -> true
            error is RequestTimeoutException || root is RequestTimeoutException -> true
            error is QuotaExceededException || root is QuotaExceededException -> true
            error is ServerException || root is ServerException -> {
                val msg = (error.message ?: root.message).orEmpty()
                msg.contains("429") || msg.contains("503") || msg.contains("504")
            }
            else -> false
        }
    }

    private fun streamWithFailover(
        input: com.google.firebase.ai.type.Content,
    ): Flow<String> = flow {
        var emittedPrimary = false
        try {
            withTimeout(25_000L) {
                primaryModel.generateContentStream(input).collect { chunk ->
                    val piece = chunk.text
                    if (!piece.isNullOrEmpty()) {
                        emittedPrimary = true
                        emit(piece)
                    }
                }
            }
        } catch (e: CancellationException) {
            if (e !is TimeoutCancellationException) throw e
            if (emittedPrimary) throw e
            withTimeout(35_000L) {
                fastFallbackModel.generateContentStream(input).collect { chunk ->
                    val piece = chunk.text
                    if (!piece.isNullOrEmpty()) emit(piece)
                }
            }
        } catch (e: Throwable) {
            if (emittedPrimary || !isRetryableFallbackError(e)) throw e
            withTimeout(35_000L) {
                fastFallbackModel.generateContentStream(input).collect { chunk ->
                    val piece = chunk.text
                    if (!piece.isNullOrEmpty()) emit(piece)
                }
            }
        }
    }

    fun streamBusinessAssistant(
        prompt: String,
        recentHistory: List<AiChatMessage>,
        language: AppLanguage,
        studioContext: List<StudioCategory>,
    ): Flow<String> {
        val catalogHint = studioContext.take(32).joinToString("; ") { "${it.name} (${it.banglaName})" }
        val historyBlock = recentHistory.takeLast(4).joinToString("\n") { msg ->
            if (msg.isUser) "User: ${msg.text}" else "Assistant: ${msg.text}"
        }
        val langHint = if (language == AppLanguage.BENGALI) {
            "Prefer Bengali (বাংলা) unless the user clearly writes in English."
        } else {
            "Respond in clear professional English (with Bengali terms if helpful)."
        }
        val payload = content {
            text(
                "Language preference: $langHint\n" +
                    "Available studios: $catalogHint\n" +
                    (if (historyBlock.isNotBlank()) "Recent conversation:\n$historyBlock\n\n" else "") +
                    "User question: ${prompt.trim()}"
            )
        }
        return streamWithFailover(payload)
    }

    fun streamDocumentOcr(
        bitmap: Bitmap,
        language: AppLanguage,
    ): Flow<String> {
        val prompt = if (language == AppLanguage.BENGALI) {
            "Extract all visible text from this document/photo accurately as structured key-value lines and clean paragraphs. " +
                "Include a short Bengali summary of the document type and any missing/blurry fields. Do NOT guess unreadable characters."
        } else {
            "Extract all visible text from this document/photo accurately as structured key-value lines and clean paragraphs. " +
                "Note document type and any blurry/unreadable sections without guessing."
        }
        val payload = content {
            image(bitmap)
            text(prompt)
        }
        return streamWithFailover(payload)
    }

    fun streamSupportDraft(
        subject: String,
        issueMessage: String,
        roleLabel: String,
        language: AppLanguage,
    ): Flow<String> {
        val langNote = if (language == AppLanguage.BENGALI) "Write in polite Bengali (বাংলা)." else "Write in polite English."
        val payload = content {
            text(
                "Task: Draft a helpful support response and troubleshooting checklist for a Fubsy Point $roleLabel.\n" +
                    "Rule: $langNote Do NOT invent refund IDs, government verification results, or payment confirmations.\n" +
                    "Ticket Subject: ${subject.trim()}\n" +
                    "Customer/Member Message: ${issueMessage.trim()}"
            )
        }
        return streamWithFailover(payload)
    }

    fun streamLedgerReport(
        bookings: List<StudioBooking>,
        payments: List<PaymentRecord>,
        language: AppLanguage,
    ): Flow<String> {
        val completedPayments = payments.filter { it.status == "COMPLETED" }
        val refundedPayments = payments.filter { it.status == "REFUNDED" }
        val gross = completedPayments.sumOf { it.amount }
        val fees = completedPayments.sumOf { it.platformFee }
        val net = completedPayments.sumOf { it.providerNet }
        val topCategories = bookings
            .groupBy { it.categoryName }
            .entries
            .sortedByDescending { it.value.size }
            .take(5)
            .joinToString(", ") { "${it.key}: ${it.value.size} bookings" }

        val langNote = if (language == AppLanguage.BENGALI) {
            "Generate the executive invoice & business report in Bengali (বাংলা) with INR (₹) numbers."
        } else {
            "Generate a concise executive invoice & financial report in English with INR (₹) numbers."
        }

        val payload = content {
            text(
                "$langNote\n" +
                    "Use ONLY these verified database metrics (never invent extra numbers):\n" +
                    "- Total bookings: ${bookings.size} (Completed: ${bookings.count { it.status == "COMPLETED" }}, Pending: ${bookings.count { it.status == "PENDING" }})\n" +
                    "- Completed payments count: ${completedPayments.size}\n" +
                    "- Refunded payments count: ${refundedPayments.size}\n" +
                    "- Gross volume: INR $gross\n" +
                    "- Platform commission (10%): INR $fees\n" +
                    "- Provider net payouts: INR $net\n" +
                    "- Top active studios: ${topCategories.ifBlank { "None yet" }}\n" +
                    "Provide: (1) Revenue & Invoice Summary, (2) Settlement Breakdown, (3) Actionable Next Steps."
            )
        }
        return streamWithFailover(payload)
    }

    suspend fun smartStudioSearch(
        query: String,
        studios: List<StudioCategory>,
        language: AppLanguage,
    ): Result<SmartSearchResult> = try {
        val cleanQuery = query.trim()
        require(cleanQuery.isNotBlank()) { "Enter a query to search." }
        val catalogText = studios
            .filter { it.customerVisible && it.published }
            .joinToString("\n") { "${it.id} | ${it.name} | ${it.banglaName} | ${it.description}" }
        val langNote = if (language == AppLanguage.BENGALI) "Bengali" else "English"
        val prompt = content {
            text(
                "Match the user's request to up to 6 most relevant studio IDs from the list below. " +
                    "Return explanation in $langNote.\n\n" +
                    "User Query: $cleanQuery\n\nCatalog:\n$catalogText"
            )
        }
        val response = withTimeout(20_000L) {
            smartSearchModel.generateContent(prompt)
        }
        val jsonStr = response.text?.trim().orEmpty()
        val obj = JSONObject(jsonStr)
        val arr = obj.optJSONArray("matchedIds")
        val ids = buildList {
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val id = arr.optString(i).trim()
                    if (id.isNotBlank()) add(id)
                }
            }
        }
        val explanation = obj.optString("explanation").trim()
        Result.success(SmartSearchResult(matchedStudioIds = ids, explanation = explanation))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(Exception(friendlyAiError(e)))
    }

    suspend fun enhanceStudioPhoto(
        source: Bitmap,
        instruction: String,
    ): Result<Bitmap> = try {
        val cleanInstruction = instruction.trim().ifBlank {
            "Enhance portrait clarity, natural studio lighting balance, and clean neutral background while preserving facial identity."
        }
        val prompt = content {
            image(source)
            text(cleanInstruction)
        }
        val response = withTimeout(60_000L) {
            photoEnhanceModel.generateContent(prompt)
        }
        val enhanced = response.candidates.firstOrNull()
            ?.content?.parts
            ?.firstNotNullOfOrNull { it.asImageOrNull() }
            ?: throw IllegalStateException("No enhanced image returned. Please adjust your prompt and retry.")
        Result.success(enhanced)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(Exception(friendlyAiError(e)))
    }

    companion object {
        fun friendlyAiError(error: Throwable): String {
            val raw = generateSequence(error) { it.cause }
                .mapNotNull { it.message }
                .joinToString(" | ")
            return when {
                raw.contains("billing", ignoreCase = true) || raw.contains("BLAZE", ignoreCase = true) ->
                    "Cloud AI image models require Firebase Blaze billing enabled on the project."
                raw.contains("AppCheck", ignoreCase = true) || raw.contains("403") ->
                    "Firebase App Check verification failed. Register your debug token or run a signed build."
                raw.contains("offline", ignoreCase = true) || raw.contains("Unable to resolve host", ignoreCase = true) ->
                    "You are offline. Connect to the internet to run cloud Gemini AI."
                error is TimeoutCancellationException || error is RequestTimeoutException ->
                    "AI request timed out. Please try again."
                error is QuotaExceededException || raw.contains("429") ->
                    "AI quota limit reached temporarily. Please wait a moment and try again."
                else -> error.message?.take(220) ?: "AI service unavailable right now."
            }
        }
    }
}
