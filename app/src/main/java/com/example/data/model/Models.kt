package com.example.data.model

import androidx.compose.ui.graphics.Color
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ui.theme.CatBook
import com.example.ui.theme.CatFashion
import com.example.ui.theme.CatFitness
import com.example.ui.theme.CatMovie
import com.example.ui.theme.CatOther
import com.example.ui.theme.CatRecipe
import com.example.ui.theme.CatShopping
import com.example.ui.theme.CatTech
import com.example.ui.theme.CatTravel
import org.json.JSONArray

enum class BookmarkCategory(
    val displayName: String,
    val shortName: String,
    val moodLabel: String,
    val accentColor: Color
) {
    RECIPES("Recipes", "Recipes", "Hungry", CatRecipe),
    MOVIES_SHOWS("Movies & Shows", "Watch", "Watch something", CatMovie),
    TRAVEL_PLACES("Travel & Places", "Travel", "Plan an escape", CatTravel),
    BOOKS("Books", "Books", "Read something", CatBook),
    SHOPPING("Shopping", "Shop", "Treat myself", CatShopping),
    FITNESS("Fitness", "Fitness", "Work out", CatFitness),
    TECH("Tech", "Tech", "Explore tech", CatTech),
    FASHION("Fashion", "Fashion", "Get styled", CatFashion),
    OTHER("Other", "Other", "Anything else", CatOther);

    companion object {
        fun fromKey(raw: String?): BookmarkCategory {
            if (raw.isNullOrBlank()) return OTHER
            val normalized = raw.trim().uppercase()
            return when {
                normalized.contains("RECIPE") || normalized.contains("FOOD") -> RECIPES
                normalized.contains("MOVIE") || normalized.contains("SHOW") || normalized.contains("TV") -> MOVIES_SHOWS
                normalized.contains("TRAVEL") || normalized.contains("PLACE") -> TRAVEL_PLACES
                normalized.contains("BOOK") || normalized.contains("READ") -> BOOKS
                normalized.contains("SHOP") || normalized.contains("PRODUCT") -> SHOPPING
                normalized.contains("FIT") || normalized.contains("WORKOUT") || normalized.contains("GYM") || normalized.contains("HEALTH") -> FITNESS
                normalized.contains("TECH") || normalized.contains("GADGET") || normalized.contains("SOFTWARE") || normalized.contains("CODING") || normalized.contains("PROGRAMMING") || normalized == "AI" -> TECH
                normalized.contains("FASHION") || normalized.contains("STYLE") || normalized.contains("OUTFIT") || normalized.contains("CLOTH") || normalized.contains("APPAREL") -> FASHION
                else -> entries.firstOrNull { it.name == normalized } ?: OTHER
            }
        }
    }
}

enum class BookmarkPlatform(
    val displayName: String,
    val accentColor: Color
) {
    YOUTUBE("YouTube", Color(0xFFFF3333)),
    X("X", Color(0xFFF4F4F5)),
    INSTAGRAM("Instagram", Color(0xFFE1306C)),
    FACEBOOK("Facebook", Color(0xFF1877F2)),
    TIKTOK("TikTok", Color(0xFF25F4EE)),
    WEB("Web & Other", Color(0xFF60A5FA));

    companion object {
        fun fromKey(raw: String?): BookmarkPlatform? =
            raw?.trim()?.takeIf { it.isNotEmpty() }?.let { key ->
                entries.firstOrNull { it.name.equals(key, ignoreCase = true) }
            }

        fun fromUrl(url: String?): BookmarkPlatform {
            val lower = url.orEmpty().trim().lowercase()
            return when {
                lower.contains("youtube.com") || lower.contains("youtu.be") -> YOUTUBE
                lower.contains("instagram.com") || lower.contains("instagr.am") -> INSTAGRAM
                lower.contains("x.com") || lower.contains("twitter.com") || lower.contains("t.co/") -> X
                lower.contains("facebook.com") || lower.contains("fb.watch") || lower.contains("fb.com") -> FACEBOOK
                lower.contains("tiktok.com") -> TIKTOK
                else -> WEB
            }
        }
    }
}

enum class BookmarkStatus(val label: String) {
    TO_TRY("To Try"),
    IN_PROGRESS("In Progress"),
    DONE("Done");

    companion object {
        fun fromKey(raw: String?): BookmarkStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: TO_TRY
    }
}

enum class DayOfWeekSlot(val shortLabel: String, val fullLabel: String) {
    MON("Mon", "Monday"),
    TUE("Tue", "Tuesday"),
    WED("Wed", "Wednesday"),
    THU("Thu", "Thursday"),
    FRI("Fri", "Friday"),
    SAT("Sat", "Saturday"),
    SUN("Sun", "Sunday")
}

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val summary: String,
    val category: String,                 // BookmarkCategory.name or custom category ID
    val platform: String = "",            // BookmarkPlatform.name (empty = auto-detect from sourceUrl)
    val sourceUrl: String = "",
    val imageRef: String = "",            // "drawable:img_sample_recipe" or "file:/..."
    val tagsJson: String = "[]",
    val status: String = BookmarkStatus.TO_TRY.name,
    val personalNotes: String = "",
    val isSample: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),

    // Recipe-specific
    val ingredientsJson: String = "[]",
    val stepsJson: String = "[]",
    val prepTime: String = "",

    // Travel-specific
    val location: String = "",
    val bestTimeToVisit: String = "",
    val travelNotes: String = "",

    // Movie / Book-specific
    val genre: String = "",
    val releaseYearOrAuthor: String = "",

    // Shopping / Product-specific
    val estimatedPrice: String = "",
    val brand: String = ""
) {
    val categoryEnum: BookmarkCategory
        get() = BookmarkCategory.fromKey(category)

    val platformEnum: BookmarkPlatform
        get() = BookmarkPlatform.fromKey(platform) ?: BookmarkPlatform.fromUrl(sourceUrl)

    val statusEnum: BookmarkStatus
        get() = BookmarkStatus.fromKey(status)

    val tags: List<String>
        get() = jsonToStringList(tagsJson)

    val ingredients: List<String>
        get() = jsonToStringList(ingredientsJson)

    val steps: List<String>
        get() = jsonToStringList(stepsJson)
}

@Entity(tableName = "meal_plans")
data class MealPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayOfWeek: String,                // DayOfWeekSlot.name
    val bookmarkId: Long,
    val bookmarkTitle: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "grocery_items")
data class GroceryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sourceRecipeTitle: String = "",
    val isChecked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class CustomCategory(
    val id: String,
    val displayName: String,
    val colorHex: Long,
    val iconKey: String = "star"
) {
    val accentColor: Color
        get() = Color(colorHex)
}

data class CategoryDescriptor(
    val key: String,
    val displayName: String,
    val shortName: String,
    val accentColor: Color,
    val iconKey: String? = null,
    val builtIn: BookmarkCategory? = null
) {
    val isCustom: Boolean
        get() = builtIn == null
}

fun allCategoryDescriptors(customCategories: List<CustomCategory>): List<CategoryDescriptor> {
    val builtIn = BookmarkCategory.entries.map { cat ->
        CategoryDescriptor(
            key = cat.name,
            displayName = cat.displayName,
            shortName = cat.shortName,
            accentColor = cat.accentColor,
            builtIn = cat
        )
    }
    val custom = customCategories.map { c ->
        CategoryDescriptor(
            key = c.id,
            displayName = c.displayName,
            shortName = c.displayName,
            accentColor = c.accentColor,
            iconKey = c.iconKey,
            builtIn = null
        )
    }
    // Keep "Other" last for a natural reading order
    val withoutOther = builtIn.filter { it.builtIn != BookmarkCategory.OTHER }
    val other = builtIn.filter { it.builtIn == BookmarkCategory.OTHER }
    return withoutOther + custom + other
}

fun resolveCategoryDescriptor(
    rawKey: String?,
    customCategories: List<CustomCategory>
): CategoryDescriptor {
    if (!rawKey.isNullOrBlank()) {
        customCategories.firstOrNull { it.id == rawKey }?.let { c ->
            return CategoryDescriptor(
                key = c.id,
                displayName = c.displayName,
                shortName = c.displayName,
                accentColor = c.accentColor,
                iconKey = c.iconKey,
                builtIn = null
            )
        }
    }
    val fallback = BookmarkCategory.fromKey(rawKey)
    return CategoryDescriptor(
        key = fallback.name,
        displayName = fallback.displayName,
        shortName = fallback.shortName,
        accentColor = fallback.accentColor,
        builtIn = fallback
    )
}

data class AnalyzedBookmarkResult(
    val title: String,
    val summary: String,
    val category: BookmarkCategory,
    val categoryKey: String = category.name,
    val tags: List<String>,
    val ingredients: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val prepTime: String = "",
    val location: String = "",
    val bestTimeToVisit: String = "",
    val travelNotes: String = "",
    val genre: String = "",
    val releaseYearOrAuthor: String = "",
    val estimatedPrice: String = "",
    val brand: String = ""
)

fun stringListToJson(items: List<String>): String {
    val array = JSONArray()
    items.map { it.trim() }.filter { it.isNotEmpty() }.forEach { array.put(it) }
    return array.toString()
}

fun jsonToStringList(raw: String): List<String> {
    if (raw.isBlank()) return emptyList()
    return try {
        val array = JSONArray(raw)
        (0 until array.length()).mapNotNull { i ->
            array.optString(i).takeIf { it.isNotBlank() }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

fun customCategoriesToJson(items: List<CustomCategory>): String {
    val array = JSONArray()
    items.forEach { c ->
        array.put(
            org.json.JSONObject().apply {
                put("id", c.id)
                put("displayName", c.displayName)
                put("colorHex", c.colorHex)
                put("iconKey", c.iconKey)
            }
        )
    }
    return array.toString()
}

fun jsonToCustomCategories(raw: String): List<CustomCategory> {
    if (raw.isBlank()) return emptyList()
    return try {
        val array = JSONArray(raw)
        (0 until array.length()).mapNotNull { i ->
            val obj = array.optJSONObject(i) ?: return@mapNotNull null
            val id = obj.optString("id").takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val name = obj.optString("displayName").takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val color = obj.optLong("colorHex", 0xFF3B82F6L)
            val icon = obj.optString("iconKey", "star").ifBlank { "star" }
            CustomCategory(id = id, displayName = name, colorHex = color, iconKey = icon)
        }
    } catch (_: Exception) {
        emptyList()
    }
}
