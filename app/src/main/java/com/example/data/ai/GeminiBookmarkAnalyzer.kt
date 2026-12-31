package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.AnalyzedBookmarkResult
import com.example.data.model.BookmarkCategory
import com.example.data.model.CustomCategory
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

private const val TAG = "GeminiBookmarkAnalyzer"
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

class GeminiBookmarkAnalyzer {

    private val bookmarkSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Clean, concise title for the saved bookmark"),
            "summary" to Schema.string(description = "Helpful 1 to 2 sentence summary of what this item is and why it is worth keeping"),
            "category" to Schema.string(
                description = "Category key: one of RECIPES, MOVIES_SHOWS, TRAVEL_PLACES, BOOKS, SHOPPING, FITNESS, TECH, FASHION, OTHER, or one of the user's custom category ids listed in the prompt"
            ),
            "tags" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 concise lowercase tags without hash symbols"
            ),
            "ingredients" to Schema.array(
                items = Schema.string(),
                description = "Recipe ingredients with quantities if category is RECIPES, otherwise empty array"
            ),
            "steps" to Schema.array(
                items = Schema.string(),
                description = "Concise recipe preparation steps if category is RECIPES, otherwise empty array"
            ),
            "prepTime" to Schema.string(description = "Estimated prep/cook time if RECIPES, e.g. 25 min"),
            "location" to Schema.string(description = "City and country if TRAVEL_PLACES, e.g. Kyoto, Japan"),
            "bestTimeToVisit" to Schema.string(description = "Best season or time of day to visit if TRAVEL_PLACES"),
            "travelNotes" to Schema.string(description = "Practical travel tip if TRAVEL_PLACES"),
            "genre" to Schema.string(description = "Genre if MOVIES_SHOWS or BOOKS"),
            "releaseYearOrAuthor" to Schema.string(description = "Release year for movies/shows or author name for books"),
            "estimatedPrice" to Schema.string(description = "Estimated price string if SHOPPING, e.g. $129"),
            "brand" to Schema.string(description = "Brand name if SHOPPING")
        ),
        optionalProperties = listOf(
            "ingredients",
            "steps",
            "prepTime",
            "location",
            "bestTimeToVisit",
            "travelNotes",
            "genre",
            "releaseYearOrAuthor",
            "estimatedPrice",
            "brand"
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = bookmarkSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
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
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun analyze(
        url: String,
        noteText: String,
        imageBitmap: Bitmap?,
        customCategories: List<CustomCategory> = emptyList()
    ): AnalyzedBookmarkResult {
        val customLine = if (customCategories.isNotEmpty()) {
            val formatted = customCategories.joinToString(", ") { "${it.id} (${it.displayName})" }
            "Or one of the user's custom categories: $formatted."
        } else ""
        val promptInstructions = buildString {
            appendLine("You are Kept AI, a smart bookmarking and lifestyle organizer assistant.")
            appendLine("Analyze the user's saved link, caption/note, and/or attached screenshot.")
            appendLine("If a URL is from a restricted social platform (like Instagram, TikTok, or X) and cannot be fetched directly, gracefully infer the content from the URL slug, domain, user note, and attached screenshot.")
            appendLine("Classify it into exactly one category key: RECIPES, MOVIES_SHOWS, TRAVEL_PLACES, BOOKS, SHOPPING, FITNESS, TECH, FASHION, or OTHER. $customLine")
            appendLine("Return rich, practical structured metadata matching the JSON schema. For recipes, include realistic ingredients and steps if mentioned or clearly depicted. Keep tags concise (3-5 lowercase words, no #).")
            if (url.isNotBlank()) {
                appendLine()
                appendLine("Source URL: ${url.trim()}")
            }
            if (noteText.isNotBlank()) {
                appendLine()
                appendLine("User note / caption: ${noteText.trim()}")
            }
            if (imageBitmap != null) {
                appendLine()
                appendLine("An image or screenshot is attached. Extract all visible text, dishes, locations, titles, authors, prices, or brands carefully.")
            }
        }

        val inputContent = content {
            if (imageBitmap != null) {
                image(imageBitmap)
            }
            text(promptInstructions)
        }

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(inputContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Kept AI returned an empty response. Please try again.")
        }

        return parseResult(jsonString, customCategories)
    }

    private fun parseResult(
        jsonString: String,
        customCategories: List<CustomCategory>
    ): AnalyzedBookmarkResult {
        val json = JSONObject(jsonString)
        val title = json.optString("title").ifBlank { "Untitled Save" }
        val summary = json.optString("summary").ifBlank { "Saved to your Kept inbox for later." }
        val rawCategory = json.optString("category").trim()
        val matchedCustom = customCategories.firstOrNull {
            it.id.equals(rawCategory, ignoreCase = true) ||
                it.displayName.equals(rawCategory, ignoreCase = true)
        }
        val category = if (matchedCustom != null) BookmarkCategory.OTHER else BookmarkCategory.fromKey(rawCategory)
        val categoryKey = matchedCustom?.id ?: category.name

        val tags = mutableListOf<String>()
        json.optJSONArray("tags")?.let { arr ->
            for (i in 0 until arr.length()) {
                arr.optString(i).trim().removePrefix("#").lowercase()
                    .takeIf { it.isNotEmpty() }
                    ?.let { tags.add(it) }
            }
        }

        val ingredients = mutableListOf<String>()
        json.optJSONArray("ingredients")?.let { arr ->
            for (i in 0 until arr.length()) {
                arr.optString(i).trim().takeIf { it.isNotEmpty() }?.let { ingredients.add(it) }
            }
        }

        val steps = mutableListOf<String>()
        json.optJSONArray("steps")?.let { arr ->
            for (i in 0 until arr.length()) {
                arr.optString(i).trim().takeIf { it.isNotEmpty() }?.let { steps.add(it) }
            }
        }

        return AnalyzedBookmarkResult(
            title = title,
            summary = summary,
            category = category,
            categoryKey = categoryKey,
            tags = tags.distinct().take(5),
            ingredients = ingredients,
            steps = steps,
            prepTime = json.optString("prepTime"),
            location = json.optString("location"),
            bestTimeToVisit = json.optString("bestTimeToVisit"),
            travelNotes = json.optString("travelNotes"),
            genre = json.optString("genre"),
            releaseYearOrAuthor = json.optString("releaseYearOrAuthor"),
            estimatedPrice = json.optString("estimatedPrice"),
            brand = json.optString("brand")
        )
    }
}
