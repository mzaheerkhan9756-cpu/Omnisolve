package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.GradeLevel
import com.example.data.SubjectId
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

private const val TAG = "GeminiSolverService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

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

data class StructuredSolution(
    val title: String,
    val givenData: String,
    val formulaUsed: String,
    val steps: List<String>,
    val finalAnswer: String
)

class GeminiSolverService {
    private val solutionSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(
                description = "A concise 2 to 5 word title for the problem solved, e.g. 'Quadratic Equation' or 'Ideal Gas Law'"
            ),
            "givenData" to Schema.string(
                description = "All extracted known values, variables, assumptions, or problem setup. Use LaTeX \$...\$ for math and \\ce{...} for chemical formulas."
            ),
            "formulaUsed" to Schema.string(
                description = "The primary formula, law, theorem, equation, or algorithmic rule used, formatted cleanly using LaTeX \$\$...\$\$ or \$...\$ and \\ce{...} where appropriate."
            ),
            "steps" to Schema.array(
                items = Schema.string(),
                description = "Clear, sequential, pedagogical step-by-step calculations explaining each transformation with LaTeX \$...\$ and \\ce{...} notation."
            ),
            "finalAnswer" to Schema.string(
                description = "The final concise answer with proper units and clean LaTeX/mhchem formatting."
            )
        )
    )

    private val systemPrompt = content {
        text(
            """
            You are OmniSolve, a precise academic problem solver for students from elementary school to university.
            Always adapt the clarity and rigor of your explanation to the requested grade level.
            Format all mathematical expressions, stacked fractions (\frac{a}{b}), roots (\sqrt{x}), exponents (x^2),
            and Greek symbols with clean LaTeX wrapped in $...$ (inline) or $$...$$ (display).
            Format all chemical formulas and reactions using \ce{...} (for example \ce{H2O}, \ce{2H2 + O2 -> 2H2O},
            \ce{N2(g) + 3H2(g) <=> 2NH3(g)}).
            If an image is provided, carefully transcribe the handwritten or printed problem first in givenData and solve it accurately.
            Double-check all arithmetic before writing finalAnswer.
            """.trimIndent()
        )
    }

    private fun buildModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = solutionSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen rejects MINIMAL with HTTP 400; LOW minimizes latency safely.
        buildModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        buildModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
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
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun solveProblem(
        subject: SubjectId,
        gradeLevel: GradeLevel,
        topicTitle: String,
        problemText: String,
        imageBitmap: Bitmap? = null,
        onStatusUpdate: (String) -> Unit = {}
    ): StructuredSolution {
        val promptText = buildString {
            appendLine("Subject: ${subject.title}")
            appendLine("Grade Level: ${gradeLevel.title} (${gradeLevel.gradeRange})")
            appendLine("Topic: $topicTitle")
            if (problemText.isNotBlank()) {
                appendLine("Problem: $problemText")
            } else {
                appendLine("Problem: Solve the problem shown in the attached photo.")
            }
            appendLine("Provide a complete, accurate step-by-step solution.")
        }

        val inputContent = content {
            if (imageBitmap != null) {
                image(imageBitmap)
            }
            text(promptText)
        }

        onStatusUpdate("Analyzing problem…")

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            var notifiedStreaming = false
            model.generateContentStream(inputContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    if (!notifiedStreaming) {
                        notifiedStreaming = true
                        onStatusUpdate("Writing step-by-step derivation…")
                    }
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty response. Please try again.")
        }

        val json = JSONObject(jsonString)
        val title = json.optString("title", topicTitle).ifBlank { topicTitle }
        val givenData = json.optString("givenData", "")
        val formulaUsed = json.optString("formulaUsed", "")
        val stepsArray = json.optJSONArray("steps")
        val steps = if (stepsArray != null) {
            (0 until stepsArray.length()).mapNotNull { idx ->
                stepsArray.optString(idx).takeIf { it.isNotBlank() }
            }
        } else {
            emptyList()
        }
        val finalAnswer = json.optString("finalAnswer", "")

        if (finalAnswer.isBlank() && steps.isEmpty()) {
            throw IllegalStateException("Solution was incomplete. Please refine your prompt and retry.")
        }

        return StructuredSolution(
            title = title,
            givenData = givenData.ifBlank { "Extracted directly from your prompt." },
            formulaUsed = formulaUsed.ifBlank { "Step-by-step logical derivation." },
            steps = steps.ifEmpty { listOf("Evaluated directly to obtain the result below.") },
            finalAnswer = finalAnswer
        )
    }
}
