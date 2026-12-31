package com.example.util

import android.content.Intent
import android.net.Uri
import android.os.Build
import com.example.data.model.BookmarkCategory
import com.example.data.model.BookmarkPlatform
import com.example.data.model.CustomCategory

data class SharedIncomingItem(
    val url: String,
    val noteText: String,
    val imageUri: Uri?,
    val detectedPlatform: BookmarkPlatform
)

object ShareIntentParser {

    private val URL_REGEX = Regex("""https?://[^\s<>"]+""", RegexOption.IGNORE_CASE)

    fun extract(intent: Intent?, referrerUri: Uri?): SharedIncomingItem? {
        if (intent == null || intent.action != Intent.ACTION_SEND) return null
        if ((intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) return null

        val extraText = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty().trim()
        val extraSubject = intent.getStringExtra(Intent.EXTRA_SUBJECT).orEmpty().trim()
        val imageUri = readStreamUri(intent)

        val extractedUrl = URL_REGEX.find(extraText)?.value
            ?.trimEnd('.', ',', ';', ')', ']')
            .orEmpty()

        val cleanedText = if (extractedUrl.isNotBlank()) {
            extraText.replace(extractedUrl, "").trim()
        } else {
            extraText
        }

        val combinedNote = listOf(extraSubject, cleanedText)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString("\n")
            .trim()

        if (extractedUrl.isBlank() && combinedNote.isBlank() && imageUri == null) {
            return null
        }

        val urlPlatform = BookmarkPlatform.fromUrl(extractedUrl)
        val referrerPlatform = detectPlatformFromReferrer(referrerUri)
        val finalPlatform = when {
            urlPlatform != BookmarkPlatform.WEB -> urlPlatform
            referrerPlatform != null -> referrerPlatform
            else -> BookmarkPlatform.WEB
        }

        return SharedIncomingItem(
            url = extractedUrl,
            noteText = combinedNote,
            imageUri = imageUri,
            detectedPlatform = finalPlatform
        )
    }

    private fun readStreamUri(intent: Intent): Uri? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_STREAM) as? Uri
        }
    }

    fun detectPlatformFromReferrer(referrer: Uri?): BookmarkPlatform? {
        val raw = referrer?.toString().orEmpty().lowercase()
        if (raw.isBlank()) return null
        return when {
            raw.contains("youtube") -> BookmarkPlatform.YOUTUBE
            raw.contains("instagram") -> BookmarkPlatform.INSTAGRAM
            raw.contains("twitter") || raw.contains("x.android") || raw.contains("com.x.") -> BookmarkPlatform.X
            raw.contains("facebook") || raw.contains("fb.") || raw.contains("katana") || raw.contains("orca") -> BookmarkPlatform.FACEBOOK
            raw.contains("tiktok") || raw.contains("musically") || raw.contains("ss.android.ugc.trill") -> BookmarkPlatform.TIKTOK
            else -> null
        }
    }

    /**
     * Local fallback category classifier used if Gemini AI is unavailable/offline
     * so shared videos are never lost and still land in the best-matching category.
     */
    fun detectFallbackCategoryKey(
        url: String,
        noteText: String,
        customCategories: List<CustomCategory>
    ): String {
        val corpus = "$url $noteText".lowercase()

        // 1. Check user custom categories first if their name appears directly in the shared text/URL
        customCategories.firstOrNull { custom ->
            val name = custom.displayName.trim().lowercase()
            name.length >= 3 && corpus.contains(name)
        }?.let { return it.id }

        // 2. Built-in keyword matching
        return when {
            containsAny(corpus, "recipe", "cook", "cooking", "pasta", "ramen", "bake", "baking", "food", "meal", "dinner", "lunch", "breakfast", "dessert", "cake", "chicken", "biryani", "curry", "soup", "salad", "pizza", "kitchen", "ingredients", "chef") ->
                BookmarkCategory.RECIPES.name

            containsAny(corpus, "workout", "fitness", "gym", "exercise", "training", "cardio", "abs", "pushup", "squat", "yoga", "pilates", "running", "marathon", "strength", "bicep", "chest", "protein", "hiit", "stretch", "calisthenics") ->
                BookmarkCategory.FITNESS.name

            containsAny(corpus, "movie", "trailer", "film", "cinema", "netflix", "series", "season", "episode", "show", "documentary", "anime", "teaser", "actor", "director", "review", "watch", "hbo", "disney", "primevideo", "imdb") ->
                BookmarkCategory.MOVIES_SHOWS.name

            containsAny(corpus, "travel", "trip", "vacation", "tour", "hotel", "flight", "beach", "mountain", "itinerary", "explore", "vlog", "resort", "city", "temple", "kyoto", "tokyo", "paris", "bali", "goa", "dubai", "london", "airport", "places to visit") ->
                BookmarkCategory.TRAVEL_PLACES.name

            containsAny(corpus, "book", "novel", "author", "reading", "audiobook", "summary", "chapter", "biography", "fiction", "nonfiction", "kindle", "goodreads", "bestseller", "library", "literature") ->
                BookmarkCategory.BOOKS.name

            containsAny(corpus, "tech", "technology", "gadget", "iphone", "android", "laptop", "macbook", "smartphone", "phone", "pc", "gpu", "cpu", "software", "coding", "programming", "developer", "hardware", "camera", "headphone", "earbuds", "smartwatch", "robotics", "electronics", "specs", "setup", "desk setup") ->
                BookmarkCategory.TECH.name

            containsAny(corpus, "fashion", "outfit", "style", "styling", "clothing", "clothes", "dress", "streetwear", "sneakers", "wardrobe", "lookbook", "ootd", "menswear", "womenswear", "thrift", "accessories", "tailoring", "wear", "jacket", "denim", "kurta", "saree") ->
                BookmarkCategory.FASHION.name

            containsAny(corpus, "shop", "shopping", "buy", "product", "amazon", "flipkart", "unboxing", "deal", "discount", "price", "shoes", "skincare", "haul", "link in bio", "sale", "store", "order", "gift") ->
                BookmarkCategory.SHOPPING.name

            else -> BookmarkCategory.OTHER.name
        }
    }

    fun deriveSharedTitle(url: String, noteText: String, platform: BookmarkPlatform): String {
        val firstLine = noteText
            .lineSequence()
            .map { it.trim() }
            .firstOrNull { it.isNotEmpty() }
        if (!firstLine.isNullOrBlank()) {
            return if (firstLine.length > 72) firstLine.take(69).trimEnd() + "…" else firstLine
        }
        if (url.isNotBlank()) {
            val parsed = runCatching { Uri.parse(url) }.getOrNull()
            val slug = parsed?.pathSegments?.lastOrNull { it.isNotBlank() }
                ?.replace("-", " ")
                ?.replace("_", " ")
                ?.takeIf { it.length in 3..42 && !it.all { ch -> ch.isDigit() } }
            if (slug != null) {
                return "${platform.displayName}: ${slug.replaceFirstChar { it.uppercase() }}"
            }
        }
        return "Shared ${platform.displayName} video"
    }

    private fun containsAny(text: String, vararg keywords: String): Boolean =
        keywords.any { text.contains(it) }
}
