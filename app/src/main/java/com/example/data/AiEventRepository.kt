package com.example.data

import android.util.Log
import com.example.engine.PinoyPlotTwistDeck
import com.example.model.EventCategory
import com.example.model.EventChoice
import com.example.model.LifeEvent
import com.example.model.SavedLife
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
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
import org.json.JSONObject
import java.util.UUID

private const val TAG = "AiEventRepository"
private const val PRIMARY_TIMEOUT_MS = 10_000L
private const val FALLBACK_TIMEOUT_MS = 12_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiEventRepository {

    private val eventSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short punchy Taglish event title (max 45 chars)"),
            "category" to Schema.enumeration(
                values = listOf("BILLS", "WORK", "SCHOOL", "FAMILY", "HUSTLE", "CULTURE"),
                description = "Category of the Filipino life event"
            ),
            "storyTaglish" to Schema.string(
                description = "2-3 sentences in natural, humorous, relatable Taglish describing a sudden Filipino life dilemma."
            ),
            "choices" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "label" to Schema.string(description = "Short button text in Taglish (3-7 words)"),
                        "outcomeTaglish" to Schema.string(description = "1-2 witty Taglish sentences describing what happened after choosing this"),
                        "cashDeltaPesos" to Schema.integer(description = "Cash change in Philippine Pesos (e.g. -3500, 0, or 8000)"),
                        "debtDeltaPesos" to Schema.integer(description = "5-6 loan change in pesos (usually 0, or positive if borrowing)"),
                        "healthDelta" to Schema.integer(description = "Health change from -15 to +15"),
                        "happinessDelta" to Schema.integer(description = "Happiness change from -18 to +18"),
                        "smartsDelta" to Schema.integer(description = "Smarts change from -10 to +12"),
                        "looksDelta" to Schema.integer(description = "Looks change from -10 to +10"),
                        "familyDelta" to Schema.integer(description = "Family ties change from -18 to +18")
                    )
                ),
                description = "Exactly 3 distinct choices with meaningful trade-offs."
            )
        )
    )

    private val systemPrompt = content {
        text(
            """
            You are the story director for "Buhay Pinoy", a BitLife-style Filipino life simulator written in natural, lively Taglish (modern English + Tagalog mix).
            Create vivid, funny, culturally authentic Philippine life scenarios appropriate for the character's exact age, city, finances, job, and family life.
            Incorporate real Pinoy touches: Meralco spikes, jeepney/EDSA traffic, typhoon brownouts, tita/tito chismis, utang na loob, fiesta karaoke, BPO graveyard shift, OFW balikbayan boxes, sari-sari store utang, PRC review stress, online live selling, or surprise sideline offers.
            Keep every choice fair, balanced, and realistic in Philippine Pesos (₱). Never use offensive slurs or harmful content.
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = eventSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    @Volatile
    private var appCheckUnavailableInSession: Boolean = false

    suspend fun generateSurpriseEvent(life: SavedLife): Result<LifeEvent> {
        if (appCheckUnavailableInSession) {
            return Result.failure(IllegalStateException("App Check unavailable; using local PinoyPlotTwistDeck."))
        }
        val recentLog = life.parsedJournal().takeLast(3).joinToString(" | ") { "Age ${it.age}: ${it.text}" }
        val themeIdea = PinoyPlotTwistDeck.promptThemes.random()
        val prompt = """
            Generate ONE fresh, unexpected Taglish surprise life event for this Filipino character:
            - Twist Theme Inspiration: $themeIdea
            - Name: ${life.characterName}, Age: ${life.age}, Hometown: ${life.hometown}
            - Family Background: ${life.familyBackground().label}, Parents Alive: ${life.parentsAlive}, Partner: ${life.partnerName.ifBlank { "Single" }}, Kids: ${life.childrenCount}
            - Current Role/Career: ${life.careerTitle} (OFW: ${life.workingAbroad}, Sari-Sari Store Level: ${life.sariSariLevel})
            - Education: ${life.education().label}, Degree: ${life.degree}, PRC Licensed: ${life.prcLicensed}, TESDA: ${life.tesdaCertified}
            - Finances: Cash ₱${life.cashPesos}, Salary ₱${life.monthlySalaryPesos}/mo, 5-6 Debt ₱${life.debt56Pesos}, Unpaid Bills ₱${life.unpaidBillsPesos}, Power Cut: ${life.powerCutActive}
            - Stats (0-100): Health ${life.health}, Happiness ${life.happiness}, Smarts ${life.smarts}, Looks ${life.looks}, Family Ties ${life.familyTies}
            - Recent events: $recentLog
            Make sure the event fits age ${life.age} and reflects realistic Philippine costs & interconnected trade-offs (being rich doesn't guarantee happiness or health). Provide exactly 3 distinct choices.
        """.trimIndent()

        return try {
            val rawJson = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }

            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("AI returned an empty event response."))
            }

            val parsed = parseEventJson(rawJson)
            Result.success(parsed)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI surprise event generation timed out after fallback", e)
            Result.failure(IllegalStateException("Medyo mabagal ang signal—nag-time out ang AI plot twist. Subukan ulit!"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || "too many attempts" in msg || "403" in msg) {
                appCheckUnavailableInSession = true
            }
            Log.w(TAG, "AI event fallback triggered: ${e.message}")
            Result.failure(e)
        }
    }

    private fun parseEventJson(rawJson: String): LifeEvent {
        val obj = JSONObject(rawJson)
        val title = obj.optString("title", "Biglaang Plot Twist!").take(60)
        val category = EventCategory.AI_TWIST
        val story = obj.optString("storyTaglish", "May biglang nangyari sa araw mo sa barangay!")
        val choicesArr = obj.getJSONArray("choices")
        val choices = (0 until choicesArr.length()).map { idx ->
            val c = choicesArr.getJSONObject(idx)
            EventChoice(
                id = "ai_${idx}_${UUID.randomUUID().toString().take(6)}",
                label = c.optString("label", "Sige, gawin na!").take(70),
                outcomeTaglish = c.optString("outcomeTaglish", "Nakalusot ka naman sa sitwasyon."),
                cashDeltaPesos = c.optLong("cashDeltaPesos", 0L).coerceIn(-150_000L, 250_000L),
                debtDeltaPesos = c.optLong("debtDeltaPesos", 0L).coerceIn(-50_000L, 100_000L),
                healthDelta = c.optInt("healthDelta", 0).coerceIn(-25, 25),
                happinessDelta = c.optInt("happinessDelta", 0).coerceIn(-25, 25),
                smartsDelta = c.optInt("smartsDelta", 0).coerceIn(-20, 20),
                looksDelta = c.optInt("looksDelta", 0).coerceIn(-20, 20),
                familyDelta = c.optInt("familyDelta", 0).coerceIn(-25, 25)
            )
        }
        require(choices.isNotEmpty()) { "AI event contained no choices." }
        return LifeEvent(
            id = "ai_${UUID.randomUUID().toString().take(8)}",
            title = title,
            category = category,
            storyTaglish = story,
            choices = choices,
            isAiGenerated = true
        )
    }
}
