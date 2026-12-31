package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.data.ai.GeminiBookmarkAnalyzer
import com.example.data.local.BookmarkDao
import com.example.data.local.GroceryDao
import com.example.data.local.MealPlanDao
import com.example.data.model.BookmarkCategory
import com.example.data.model.BookmarkEntity
import com.example.data.model.BookmarkPlatform
import com.example.data.model.BookmarkStatus
import com.example.data.model.CustomCategory
import com.example.data.model.DayOfWeekSlot
import com.example.data.model.GroceryItemEntity
import com.example.data.model.MealPlanEntity
import com.example.data.model.customCategoriesToJson
import com.example.data.model.jsonToCustomCategories
import com.example.data.model.stringListToJson
import com.example.util.LinkMetadata
import com.example.util.LinkMetadataFetcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class KeptRepository(
    private val context: Context,
    private val bookmarkDao: BookmarkDao,
    private val mealPlanDao: MealPlanDao,
    private val groceryDao: GroceryDao,
    private val aiAnalyzer: GeminiBookmarkAnalyzer
) {
    val allBookmarks: Flow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks()
    val allMealPlans: Flow<List<MealPlanEntity>> = mealPlanDao.getAllMealPlans()
    val allGroceryItems: Flow<List<GroceryItemEntity>> = groceryDao.getAllGroceryItems()

    private val prefs = context.getSharedPreferences("kept_app_prefs", Context.MODE_PRIVATE)

    private val _customCategories = MutableStateFlow(
        jsonToCustomCategories(prefs.getString(KEY_CUSTOM_CATEGORIES, "[]").orEmpty())
    )
    val customCategories: StateFlow<List<CustomCategory>> = _customCategories.asStateFlow()

    private val _onboardingCompleted = MutableStateFlow(
        prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)
    )
    val onboardingCompleted: StateFlow<Boolean> = _onboardingCompleted.asStateFlow()

    fun completeOnboarding() {
        if (!_onboardingCompleted.value) {
            _onboardingCompleted.value = true
            prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, true).commit()
        }
    }

    suspend fun addCustomCategory(
        displayName: String,
        colorHex: Long,
        iconKey: String
    ): CustomCategory = withContext(Dispatchers.IO) {
        val cleanName = displayName.trim()
        val id = "custom_${UUID.randomUUID().toString().take(8)}"
        val created = CustomCategory(
            id = id,
            displayName = cleanName,
            colorHex = colorHex,
            iconKey = iconKey
        )
        val updated = _customCategories.value + created
        _customCategories.value = updated
        prefs.edit().putString(KEY_CUSTOM_CATEGORIES, customCategoriesToJson(updated)).apply()
        created
    }

    suspend fun deleteCustomCategory(categoryId: String) = withContext(Dispatchers.IO) {
        val updated = _customCategories.value.filterNot { it.id == categoryId }
        _customCategories.value = updated
        prefs.edit().putString(KEY_CUSTOM_CATEGORIES, customCategoriesToJson(updated)).apply()
        // Move any bookmarks that belonged to the deleted custom category safely to OTHER
        bookmarkDao.getAllBookmarksOnce()
            .filter { it.category == categoryId }
            .forEach { bookmarkDao.update(it.copy(category = BookmarkCategory.OTHER.name)) }
    }

    suspend fun purgeLegacySampleData() = withContext(Dispatchers.IO) {
        val samplePurgeDone = prefs.getBoolean(KEY_SAMPLE_PURGE_DONE, false)
        if (!samplePurgeDone) {
            bookmarkDao.deleteSampleBookmarks()
            if (bookmarkDao.count() == 0) {
                mealPlanDao.clearAll()
                groceryDao.clearAll()
            }
            prefs.edit()
                .putBoolean(KEY_SAMPLE_PURGE_DONE, true)
                .remove(KEY_INITIAL_SEED_DONE)
                .apply()
        }
    }

    suspend fun analyzeAndSaveBookmark(
        url: String,
        noteText: String,
        pickedImageUri: Uri?,
        selectedPlatform: String = "",
        selectedCategoryKey: String? = null
    ): BookmarkEntity = withContext(Dispatchers.IO) {
        var savedFilePath = ""
        var resizedBitmap: Bitmap? = null

        if (pickedImageUri != null) {
            val (path, bitmap) = persistAndResizeImage(pickedImageUri)
            savedFilePath = "file:$path"
            resizedBitmap = bitmap
        } else if (url.isNotBlank()) {
            val meta = LinkMetadataFetcher.fetchAndPersist(
                context = context,
                rawUrl = url.trim(),
                platformHint = BookmarkPlatform.fromKey(selectedPlatform)
            )
            savedFilePath = meta.imageRef
        }

        val analyzed = try {
            aiAnalyzer.analyze(
                url = url.trim(),
                noteText = noteText.trim(),
                imageBitmap = resizedBitmap,
                customCategories = _customCategories.value
            )
        } finally {
            resizedBitmap?.recycle()
        }

        val entity = BookmarkEntity(
            title = analyzed.title,
            summary = analyzed.summary,
            category = selectedCategoryKey?.takeIf { it.isNotBlank() } ?: analyzed.categoryKey,
            platform = selectedPlatform.trim(),
            sourceUrl = url.trim(),
            imageRef = savedFilePath,
            tagsJson = stringListToJson(analyzed.tags),
            status = BookmarkStatus.TO_TRY.name,
            personalNotes = noteText.trim(),
            isSample = false,
            createdAt = System.currentTimeMillis(),
            ingredientsJson = stringListToJson(analyzed.ingredients),
            stepsJson = stringListToJson(analyzed.steps),
            prepTime = analyzed.prepTime,
            location = analyzed.location,
            bestTimeToVisit = analyzed.bestTimeToVisit,
            travelNotes = analyzed.travelNotes,
            genre = analyzed.genre,
            releaseYearOrAuthor = analyzed.releaseYearOrAuthor,
            estimatedPrice = analyzed.estimatedPrice,
            brand = analyzed.brand
        )
        val newId = bookmarkDao.insert(entity)
        entity.copy(id = newId)
    }

    suspend fun fetchOriginalMetadata(
        url: String,
        platformHint: BookmarkPlatform? = null
    ): LinkMetadata = LinkMetadataFetcher.fetchAndPersist(
        context = context,
        rawUrl = url,
        platformHint = platformHint
    )

    suspend fun enrichBookmarkWithOriginalMedia(
        bookmarkId: Long,
        url: String,
        platformHint: BookmarkPlatform?,
        replaceGenericTitle: Boolean
    ): Boolean = withContext(Dispatchers.IO) {
        if (url.isBlank()) return@withContext false
        val existing = bookmarkDao.getById(bookmarkId) ?: return@withContext false
        if (existing.imageRef.isNotBlank()) return@withContext false

        val meta = LinkMetadataFetcher.fetchAndPersist(
            context = context,
            rawUrl = url,
            platformHint = platformHint
        )
        if (meta.imageRef.isBlank() && (!replaceGenericTitle || meta.title.isBlank())) {
            return@withContext false
        }

        val updatedTitle = if (replaceGenericTitle && meta.title.isNotBlank()) {
            meta.title
        } else {
            existing.title
        }
        bookmarkDao.update(
            existing.copy(
                imageRef = meta.imageRef.ifBlank { existing.imageRef },
                title = updatedTitle
            )
        )
        meta.imageRef.isNotBlank()
    }

    suspend fun getAllBookmarksOnce(): List<BookmarkEntity> = withContext(Dispatchers.IO) {
        bookmarkDao.getAllBookmarksOnce()
    }

    suspend fun saveManualBookmark(entity: BookmarkEntity): Long = withContext(Dispatchers.IO) {
        bookmarkDao.insert(entity)
    }

    suspend fun updateBookmark(entity: BookmarkEntity) = withContext(Dispatchers.IO) {
        bookmarkDao.update(entity)
    }

    suspend fun deleteBookmark(entity: BookmarkEntity) = withContext(Dispatchers.IO) {
        if (entity.imageRef.startsWith("file:")) {
            val file = File(entity.imageRef.removePrefix("file:"))
            if (file.exists()) file.delete()
        }
        mealPlanDao.deleteByBookmarkId(entity.id)
        bookmarkDao.deleteById(entity.id)
    }

    suspend fun clearAllData() = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "kept_images")
        if (dir.exists()) dir.deleteRecursively()
        mealPlanDao.clearAll()
        groceryDao.clearAll()
        bookmarkDao.clearAll()
    }

    suspend fun assignMealToDay(day: DayOfWeekSlot, recipe: BookmarkEntity) = withContext(Dispatchers.IO) {
        mealPlanDao.insert(
            MealPlanEntity(
                dayOfWeek = day.name,
                bookmarkId = recipe.id,
                bookmarkTitle = recipe.title
            )
        )
        mergeIngredientsIntoGroceryList(recipe)
    }

    suspend fun removeMealPlan(id: Long) = withContext(Dispatchers.IO) {
        mealPlanDao.deleteById(id)
    }

    suspend fun mergeIngredientsIntoGroceryList(recipe: BookmarkEntity): Int = withContext(Dispatchers.IO) {
        val existingNames = groceryDao.getAllGroceryItemsOnce()
            .map { it.name.trim().lowercase() }
            .toSet()

        val toAdd = recipe.ingredients
            .map { it.trim() }
            .filter { it.isNotEmpty() && it.lowercase() !in existingNames }
            .map { ingredient ->
                GroceryItemEntity(
                    name = ingredient,
                    sourceRecipeTitle = recipe.title,
                    isChecked = false
                )
            }
        if (toAdd.isNotEmpty()) {
            groceryDao.insertAll(toAdd)
        }
        toAdd.size
    }

    suspend fun addCustomGroceryItem(name: String) = withContext(Dispatchers.IO) {
        val clean = name.trim()
        if (clean.isNotEmpty()) {
            groceryDao.insert(GroceryItemEntity(name = clean, sourceRecipeTitle = "Custom"))
        }
    }

    suspend fun toggleGroceryItem(item: GroceryItemEntity) = withContext(Dispatchers.IO) {
        groceryDao.update(item.copy(isChecked = !item.isChecked))
    }

    suspend fun deleteGroceryItem(id: Long) = withContext(Dispatchers.IO) {
        groceryDao.deleteById(id)
    }

    suspend fun clearCheckedGroceries() = withContext(Dispatchers.IO) {
        groceryDao.clearChecked()
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val bookmarks = bookmarkDao.getAllBookmarksOnce()
        val meals = mealPlanDao.getAllMealPlansOnce()
        val groceries = groceryDao.getAllGroceryItemsOnce()

        val root = JSONObject()
        root.put("app", "Kept")
        root.put("developer", "ALPHA Developments")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val bArr = JSONArray()
        bookmarks.forEach { b ->
            bArr.put(
                JSONObject().apply {
                    put("title", b.title)
                    put("summary", b.summary)
                    put("category", b.category)
                    put("platform", b.platform)
                    put("sourceUrl", b.sourceUrl)
                    put(
                        "imageRef",
                        if (b.imageRef.startsWith("drawable:") || b.imageRef.startsWith("http")) b.imageRef else ""
                    )
                    put("tagsJson", b.tagsJson)
                    put("status", b.status)
                    put("personalNotes", b.personalNotes)
                    put("isSample", b.isSample)
                    put("createdAt", b.createdAt)
                    put("ingredientsJson", b.ingredientsJson)
                    put("stepsJson", b.stepsJson)
                    put("prepTime", b.prepTime)
                    put("location", b.location)
                    put("bestTimeToVisit", b.bestTimeToVisit)
                    put("travelNotes", b.travelNotes)
                    put("genre", b.genre)
                    put("releaseYearOrAuthor", b.releaseYearOrAuthor)
                    put("estimatedPrice", b.estimatedPrice)
                    put("brand", b.brand)
                }
            )
        }
        root.put("bookmarks", bArr)

        val mArr = JSONArray()
        meals.forEach { m ->
            mArr.put(
                JSONObject().apply {
                    put("dayOfWeek", m.dayOfWeek)
                    put("bookmarkTitle", m.bookmarkTitle)
                }
            )
        }
        root.put("mealPlans", mArr)

        val gArr = JSONArray()
        groceries.forEach { g ->
            gArr.put(
                JSONObject().apply {
                    put("name", g.name)
                    put("sourceRecipeTitle", g.sourceRecipeTitle)
                    put("isChecked", g.isChecked)
                }
            )
        }
        root.put("groceries", gArr)

        val cArr = JSONArray()
        _customCategories.value.forEach { c ->
            cArr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("displayName", c.displayName)
                    put("colorHex", c.colorHex)
                    put("iconKey", c.iconKey)
                }
            )
        }
        root.put("customCategories", cArr)

        root.toString(2)
    }

    suspend fun importBackupJson(jsonString: String): Int = withContext(Dispatchers.IO) {
        val root = JSONObject(jsonString)

        root.optJSONArray("customCategories")?.let { cArr ->
            val importedCustom = jsonToCustomCategories(cArr.toString())
            if (importedCustom.isNotEmpty()) {
                val existingIds = _customCategories.value.map { it.id }.toSet()
                val merged = _customCategories.value + importedCustom.filterNot { it.id in existingIds }
                _customCategories.value = merged
                prefs.edit().putString(KEY_CUSTOM_CATEGORIES, customCategoriesToJson(merged)).apply()
            }
        }
        val knownCustomIds = _customCategories.value.map { it.id }.toSet()

        val bArr = root.optJSONArray("bookmarks") ?: JSONArray()
        var count = 0
        val titleToId = mutableMapOf<String, Long>()

        for (i in 0 until bArr.length()) {
            val obj = bArr.getJSONObject(i)
            val rawCat = obj.optString("category")
            val resolvedCat = if (rawCat in knownCustomIds) rawCat else BookmarkCategory.fromKey(rawCat).name
            val entity = BookmarkEntity(
                title = obj.optString("title", "Untitled Save"),
                summary = obj.optString("summary", ""),
                category = resolvedCat,
                platform = obj.optString("platform", ""),
                sourceUrl = obj.optString("sourceUrl", ""),
                imageRef = obj.optString("imageRef", ""),
                tagsJson = obj.optString("tagsJson", "[]"),
                status = BookmarkStatus.fromKey(obj.optString("status")).name,
                personalNotes = obj.optString("personalNotes", ""),
                isSample = obj.optBoolean("isSample", false),
                createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                ingredientsJson = obj.optString("ingredientsJson", "[]"),
                stepsJson = obj.optString("stepsJson", "[]"),
                prepTime = obj.optString("prepTime", ""),
                location = obj.optString("location", ""),
                bestTimeToVisit = obj.optString("bestTimeToVisit", ""),
                travelNotes = obj.optString("travelNotes", ""),
                genre = obj.optString("genre", ""),
                releaseYearOrAuthor = obj.optString("releaseYearOrAuthor", ""),
                estimatedPrice = obj.optString("estimatedPrice", ""),
                brand = obj.optString("brand", "")
            )
            val id = bookmarkDao.insert(entity)
            titleToId[entity.title] = id
            count++
        }

        val mArr = root.optJSONArray("mealPlans") ?: JSONArray()
        for (i in 0 until mArr.length()) {
            val obj = mArr.getJSONObject(i)
            val title = obj.optString("bookmarkTitle")
            val day = obj.optString("dayOfWeek", DayOfWeekSlot.MON.name)
            val id = titleToId[title] ?: 0L
            if (title.isNotBlank()) {
                mealPlanDao.insert(MealPlanEntity(dayOfWeek = day, bookmarkId = id, bookmarkTitle = title))
            }
        }

        val gArr = root.optJSONArray("groceries") ?: JSONArray()
        for (i in 0 until gArr.length()) {
            val obj = gArr.getJSONObject(i)
            val name = obj.optString("name")
            if (name.isNotBlank()) {
                groceryDao.insert(
                    GroceryItemEntity(
                        name = name,
                        sourceRecipeTitle = obj.optString("sourceRecipeTitle"),
                        isChecked = obj.optBoolean("isChecked", false)
                    )
                )
            }
        }
        count
    }

    private fun persistAndResizeImage(uri: Uri): Pair<String, Bitmap> {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Could not read selected image.")

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)

        val maxDim = 1280
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxDim || bounds.outHeight / sampleSize > maxDim) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
            ?: throw IllegalStateException("Selected file is not a valid image.")

        val dir = File(context.filesDir, "kept_images").apply { mkdirs() }
        val outFile = File(dir, "kept_${UUID.randomUUID()}.jpg")
        FileOutputStream(outFile).use { stream ->
            decoded.compress(Bitmap.CompressFormat.JPEG, 86, stream)
        }

        return outFile.absolutePath to decoded
    }

    companion object {
        private const val KEY_INITIAL_SEED_DONE = "initial_seed_done"
        private const val KEY_SAMPLE_PURGE_DONE = "sample_purge_done"
        private const val KEY_CUSTOM_CATEGORIES = "custom_categories_json"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
    }
}
