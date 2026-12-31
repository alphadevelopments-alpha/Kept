package com.example.ui.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.BookmarkCategory
import com.example.data.model.BookmarkEntity
import com.example.data.model.BookmarkPlatform
import com.example.data.model.BookmarkStatus
import com.example.data.model.CategoryDescriptor
import com.example.data.model.CustomCategory
import com.example.data.model.DayOfWeekSlot
import com.example.data.model.GroceryItemEntity
import com.example.data.model.MealPlanEntity
import com.example.data.model.allCategoryDescriptors
import com.example.data.model.resolveCategoryDescriptor
import com.example.data.model.stringListToJson
import com.example.data.repository.KeptRepository
import com.example.util.ShareIntentParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "KeptViewModel"

enum class KeptTab(val route: String, val label: String) {
    HOME("home", "Home"),
    PLATFORMS("platforms", "Platforms"),
    CATEGORIES("categories", "Categories"),
    SEARCH("search", "Search")
}

sealed interface AnalyzeUiState {
    data object Idle : AnalyzeUiState
    data object Analyzing : AnalyzeUiState
    data class Error(val message: String) : AnalyzeUiState
}

data class KeptUiState(
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val customCategories: List<CustomCategory> = emptyList(),
    val mealPlans: List<MealPlanEntity> = emptyList(),
    val groceryItems: List<GroceryItemEntity> = emptyList(),
    val selectedCategoryFolderKey: String? = null,
    val selectedPlatformFolder: BookmarkPlatform? = null,
    val searchQuery: String = "",
    val selectedSearchCategoryKey: String? = null,
    val selectedSearchTag: String? = null,
    val analyzeState: AnalyzeUiState = AnalyzeUiState.Idle,
    val activeDetailBookmark: BookmarkEntity? = null,
    val showQuickAddSheet: Boolean = false,
    val showPickerDialog: Boolean = false,
    val pickedBookmark: BookmarkEntity? = null,
    val pickerMoodCategory: BookmarkCategory? = null,
    val plannerSubTab: Int = 0, // 0 = Meals & Groceries, 1 = Trips & Watchlist
    val incomingSharePlatform: BookmarkPlatform? = null
) {
    val allTags: List<String>
        get() = bookmarks
            .flatMap { it.tags }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
            .take(16)

    val categoryDescriptors: List<CategoryDescriptor>
        get() = allCategoryDescriptors(customCategories)

    val categoryCountsByKey: Map<String, Int>
        get() = categoryDescriptors.associate { desc ->
            desc.key to bookmarks.count {
                resolveCategoryDescriptor(it.category, customCategories).key == desc.key
            }
        }

    val platformCounts: Map<BookmarkPlatform, Int>
        get() = BookmarkPlatform.entries.associateWith { platform ->
            bookmarks.count { it.platformEnum == platform }
        }

    val filteredSearchResults: List<BookmarkEntity>
        get() {
            val q = searchQuery.trim().lowercase()
            return bookmarks.filter { item ->
                val resolved = resolveCategoryDescriptor(item.category, customCategories)
                val matchesCategory = selectedSearchCategoryKey == null || resolved.key == selectedSearchCategoryKey
                val matchesTag = selectedSearchTag == null || item.tags.any { it.equals(selectedSearchTag, ignoreCase = true) }
                val matchesQuery = q.isEmpty() ||
                    item.title.lowercase().contains(q) ||
                    item.summary.lowercase().contains(q) ||
                    item.personalNotes.lowercase().contains(q) ||
                    item.location.lowercase().contains(q) ||
                    item.brand.lowercase().contains(q) ||
                    item.genre.lowercase().contains(q) ||
                    item.releaseYearOrAuthor.lowercase().contains(q) ||
                    resolved.displayName.lowercase().contains(q) ||
                    item.tags.any { it.lowercase().contains(q) } ||
                    item.ingredients.any { it.lowercase().contains(q) }
                matchesCategory && matchesTag && matchesQuery
            }
        }
}

private data class LocalFilters(
    val selectedCategoryFolderKey: String? = null,
    val selectedPlatformFolder: BookmarkPlatform? = null,
    val searchQuery: String = "",
    val selectedSearchCategoryKey: String? = null,
    val selectedSearchTag: String? = null,
    val analyzeState: AnalyzeUiState = AnalyzeUiState.Idle,
    val activeDetailBookmarkId: Long? = null,
    val showQuickAddSheet: Boolean = false,
    val showPickerDialog: Boolean = false,
    val pickedBookmarkId: Long? = null,
    val pickerMoodCategory: BookmarkCategory? = null,
    val plannerSubTab: Int = 0,
    val incomingSharePlatform: BookmarkPlatform? = null
)

class KeptViewModel(
    private val repository: KeptRepository
) : ViewModel() {

    val onboardingCompleted: StateFlow<Boolean> = repository.onboardingCompleted

    private val filters = MutableStateFlow(LocalFilters())

    fun completeOnboarding() {
        repository.completeOnboarding()
    }

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessages: SharedFlow<String> = _toastMessages.asSharedFlow()

    private val _exportPayloadReady = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val exportPayloadReady: SharedFlow<String> = _exportPayloadReady.asSharedFlow()

    val uiState: StateFlow<KeptUiState> = combine(
        repository.allBookmarks,
        repository.customCategories,
        repository.allMealPlans,
        repository.allGroceryItems,
        filters
    ) { bookmarks, customCategories, mealPlans, groceries, f ->
        val activeDetail = f.activeDetailBookmarkId?.let { id ->
            bookmarks.firstOrNull { it.id == id }
        }
        val picked = f.pickedBookmarkId?.let { id ->
            bookmarks.firstOrNull { it.id == id }
        }
        KeptUiState(
            bookmarks = bookmarks,
            customCategories = customCategories,
            mealPlans = mealPlans,
            groceryItems = groceries,
            selectedCategoryFolderKey = f.selectedCategoryFolderKey,
            selectedPlatformFolder = f.selectedPlatformFolder,
            searchQuery = f.searchQuery,
            selectedSearchCategoryKey = f.selectedSearchCategoryKey,
            selectedSearchTag = f.selectedSearchTag,
            analyzeState = f.analyzeState,
            activeDetailBookmark = activeDetail,
            showQuickAddSheet = f.showQuickAddSheet,
            showPickerDialog = f.showPickerDialog,
            pickedBookmark = picked,
            pickerMoodCategory = f.pickerMoodCategory,
            plannerSubTab = f.plannerSubTab,
            incomingSharePlatform = f.incomingSharePlatform
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KeptUiState()
    )

    init {
        viewModelScope.launch {
            try {
                repository.purgeLegacySampleData()
                backfillMissingOriginalCovers()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to clean up legacy sample data", e)
            }
        }
    }

    private suspend fun backfillMissingOriginalCovers() {
        val missing = repository.getAllBookmarksOnce()
            .filter { it.imageRef.isBlank() && it.sourceUrl.isNotBlank() }
        for (item in missing) {
            runCatching {
                val isGenericTitle = item.title.startsWith("Saved ", ignoreCase = true) ||
                    item.title.startsWith("YouTube:", ignoreCase = true) ||
                    item.title.startsWith("Instagram:", ignoreCase = true) ||
                    item.title.startsWith("TikTok:", ignoreCase = true) ||
                    item.title.startsWith("Facebook:", ignoreCase = true) ||
                    item.title.startsWith("X:", ignoreCase = true)
                repository.enrichBookmarkWithOriginalMedia(
                    bookmarkId = item.id,
                    url = item.sourceUrl,
                    platformHint = item.platformEnum,
                    replaceGenericTitle = isGenericTitle
                )
            }
        }
    }

    fun openQuickAdd() {
        filters.value = filters.value.copy(
            showQuickAddSheet = true,
            analyzeState = AnalyzeUiState.Idle
        )
    }

    fun closeQuickAdd() {
        if (filters.value.analyzeState is AnalyzeUiState.Analyzing) return
        filters.value = filters.value.copy(
            showQuickAddSheet = false,
            analyzeState = AnalyzeUiState.Idle
        )
    }

    fun analyzeAndSave(
        url: String,
        noteText: String,
        imageUri: Uri?,
        platform: BookmarkPlatform? = null,
        categoryKey: String? = null
    ) {
        if (url.isBlank() && noteText.isBlank() && imageUri == null) {
            filters.value = filters.value.copy(
                analyzeState = AnalyzeUiState.Error("Paste a link, write a quick note, or attach a screenshot first.")
            )
            return
        }
        viewModelScope.launch {
            filters.value = filters.value.copy(
                analyzeState = AnalyzeUiState.Analyzing
            )
            try {
                val saved = repository.analyzeAndSaveBookmark(
                    url = url,
                    noteText = noteText,
                    pickedImageUri = imageUri,
                    selectedPlatform = platform?.name.orEmpty(),
                    selectedCategoryKey = categoryKey
                )
                filters.value = filters.value.copy(
                    analyzeState = AnalyzeUiState.Idle,
                    showQuickAddSheet = false,
                    activeDetailBookmarkId = saved.id
                )
                val resolved = resolveCategoryDescriptor(saved.category, repository.customCategories.value)
                _toastMessages.tryEmit("Kept in ${saved.platformEnum.displayName} · ${resolved.displayName}")
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI analysis timed out", e)
                filters.value = filters.value.copy(
                    analyzeState = AnalyzeUiState.Error("AI analysis timed out. Please try again.")
                )
                _toastMessages.tryEmit("AI analysis timed out. Try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI analysis failed", e)
                val msg = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Could not analyze this item with Gemini AI."
                filters.value = filters.value.copy(
                    analyzeState = AnalyzeUiState.Error(msg)
                )
                _toastMessages.tryEmit(msg)
            }
        }
    }

    fun handleIncomingShare(
        url: String,
        noteText: String,
        imageUri: Uri?,
        detectedPlatform: BookmarkPlatform
    ) {
        repository.completeOnboarding()
        viewModelScope.launch {
            filters.value = filters.value.copy(incomingSharePlatform = detectedPlatform)
            try {
                val saved = repository.analyzeAndSaveBookmark(
                    url = url,
                    noteText = noteText,
                    pickedImageUri = imageUri,
                    selectedPlatform = detectedPlatform.name,
                    selectedCategoryKey = null
                )
                val resolved = resolveCategoryDescriptor(saved.category, repository.customCategories.value)
                filters.value = filters.value.copy(
                    incomingSharePlatform = null,
                    activeDetailBookmarkId = saved.id
                )
                _toastMessages.tryEmit("Saved from ${detectedPlatform.displayName} into ${resolved.displayName}")
            } catch (e: CancellationException) {
                filters.value = filters.value.copy(incomingSharePlatform = null)
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "AI share categorization failed; saving with smart keyword detection", e)
                val customCats = repository.customCategories.value
                val fallbackCatKey = ShareIntentParser.detectFallbackCategoryKey(url, noteText, customCats)
                val resolved = resolveCategoryDescriptor(fallbackCatKey, customCats)
                val title = ShareIntentParser.deriveSharedTitle(url, noteText, detectedPlatform)
                val summary = noteText.trim().ifBlank {
                    "Shared from ${detectedPlatform.displayName} and auto-sorted into ${resolved.displayName}."
                }
                val tags = listOf(
                    detectedPlatform.displayName.lowercase().replace(" ", ""),
                    resolved.shortName.lowercase().replace(" ", "")
                ).distinct()
                val newId = repository.saveManualBookmark(
                    BookmarkEntity(
                        title = title,
                        summary = summary,
                        category = resolved.key,
                        platform = detectedPlatform.name,
                        sourceUrl = url.trim(),
                        tagsJson = stringListToJson(tags),
                        personalNotes = noteText.trim(),
                        isSample = false
                    )
                )
                filters.value = filters.value.copy(
                    incomingSharePlatform = null,
                    activeDetailBookmarkId = newId
                )
                _toastMessages.tryEmit("Saved from ${detectedPlatform.displayName} into ${resolved.displayName}")
                if (url.isNotBlank()) {
                    viewModelScope.launch {
                        runCatching {
                            repository.enrichBookmarkWithOriginalMedia(
                                bookmarkId = newId,
                                url = url.trim(),
                                platformHint = detectedPlatform,
                                replaceGenericTitle = true
                            )
                        }
                    }
                }
            }
        }
    }

    fun saveQuickManual(
        title: String,
        note: String,
        url: String,
        platform: BookmarkPlatform,
        categoryKey: String
    ) {
        val cleanUrl = url.trim()
        val cleanTitle = title.trim()
        val cleanNote = note.trim()
        if (cleanUrl.isBlank() && cleanTitle.isBlank() && cleanNote.isBlank()) {
            filters.value = filters.value.copy(
                analyzeState = AnalyzeUiState.Error("Please paste a link or enter a title first.")
            )
            return
        }
        viewModelScope.launch {
            val resolved = resolveCategoryDescriptor(categoryKey, uiState.value.customCategories)
            val finalTitle = cleanTitle.ifBlank {
                deriveTitleFromLink(cleanUrl, platform, resolved.shortName)
            }
            val finalSummary = cleanNote.ifBlank {
                if (cleanUrl.isNotBlank()) {
                    "Saved from ${platform.displayName} into ${resolved.displayName}."
                } else {
                    "Saved to ${platform.displayName} · ${resolved.displayName}."
                }
            }
            val tagList = buildList {
                add(platform.displayName.lowercase().replace(" ", ""))
                add(resolved.shortName.lowercase().replace(" ", ""))
            }.distinct()
            val newId = repository.saveManualBookmark(
                BookmarkEntity(
                    title = finalTitle,
                    summary = finalSummary,
                    category = resolved.key,
                    platform = platform.name,
                    sourceUrl = cleanUrl,
                    tagsJson = stringListToJson(tagList),
                    personalNotes = cleanNote,
                    isSample = false
                )
            )
            filters.value = filters.value.copy(
                showQuickAddSheet = false,
                analyzeState = AnalyzeUiState.Idle,
                activeDetailBookmarkId = null
            )
            _toastMessages.tryEmit("Saved to ${platform.displayName} · ${resolved.displayName}")
            if (cleanUrl.isNotBlank()) {
                viewModelScope.launch {
                    runCatching {
                        repository.enrichBookmarkWithOriginalMedia(
                            bookmarkId = newId,
                            url = cleanUrl,
                            platformHint = platform,
                            replaceGenericTitle = cleanTitle.isBlank()
                        )
                    }
                }
            }
        }
    }

    private fun deriveTitleFromLink(
        url: String,
        platform: BookmarkPlatform,
        categoryShortName: String
    ): String {
        if (url.isBlank()) return "${platform.displayName} $categoryShortName"
        val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        val parsed = runCatching { Uri.parse(normalized) }.getOrNull()
        val host = parsed?.host?.removePrefix("www.").orEmpty()
        val lastSegment = parsed?.pathSegments?.lastOrNull { it.isNotBlank() }
            ?.replace("-", " ")
            ?.replace("_", " ")
            ?.takeIf { it.length in 3..42 && !it.all { ch -> ch.isDigit() } }
        return when {
            lastSegment != null -> "${platform.displayName}: ${lastSegment.replaceFirstChar { it.uppercase() }}"
            host.isNotBlank() && platform == BookmarkPlatform.WEB -> host
            else -> "Saved ${platform.displayName} link"
        }
    }

    fun openDetail(bookmark: BookmarkEntity) {
        filters.value = filters.value.copy(activeDetailBookmarkId = bookmark.id)
    }

    fun closeDetail() {
        filters.value = filters.value.copy(activeDetailBookmarkId = null)
    }

    fun updateBookmark(
        bookmark: BookmarkEntity,
        title: String,
        summary: String,
        categoryKey: String,
        tagsRaw: String,
        personalNotes: String,
        status: BookmarkStatus,
        location: String = bookmark.location,
        prepTime: String = bookmark.prepTime,
        estimatedPrice: String = bookmark.estimatedPrice,
        brand: String = bookmark.brand,
        genre: String = bookmark.genre,
        releaseYearOrAuthor: String = bookmark.releaseYearOrAuthor
    ) {
        viewModelScope.launch {
            val tagsList = tagsRaw.split(",")
                .map { it.trim().removePrefix("#").lowercase() }
                .filter { it.isNotEmpty() }
                .distinct()
            repository.updateBookmark(
                bookmark.copy(
                    title = title.trim().ifBlank { bookmark.title },
                    summary = summary.trim(),
                    category = categoryKey,
                    tagsJson = stringListToJson(tagsList),
                    personalNotes = personalNotes.trim(),
                    status = status.name,
                    location = location.trim(),
                    prepTime = prepTime.trim(),
                    estimatedPrice = estimatedPrice.trim(),
                    brand = brand.trim(),
                    genre = genre.trim(),
                    releaseYearOrAuthor = releaseYearOrAuthor.trim()
                )
            )
            _toastMessages.tryEmit("Updated \"${title.trim().ifBlank { bookmark.title }}\"")
        }
    }

    fun cycleStatus(bookmark: BookmarkEntity) {
        val next = when (bookmark.statusEnum) {
            BookmarkStatus.TO_TRY -> BookmarkStatus.IN_PROGRESS
            BookmarkStatus.IN_PROGRESS -> BookmarkStatus.DONE
            BookmarkStatus.DONE -> BookmarkStatus.TO_TRY
        }
        viewModelScope.launch {
            repository.updateBookmark(bookmark.copy(status = next.name))
            _toastMessages.tryEmit("Marked as ${next.label}")
        }
    }

    fun setStatus(bookmark: BookmarkEntity, status: BookmarkStatus) {
        viewModelScope.launch {
            repository.updateBookmark(bookmark.copy(status = status.name))
        }
    }

    fun deleteBookmark(bookmark: BookmarkEntity) {
        viewModelScope.launch {
            repository.deleteBookmark(bookmark)
            if (filters.value.activeDetailBookmarkId == bookmark.id) {
                filters.value = filters.value.copy(activeDetailBookmarkId = null)
            }
            _toastMessages.tryEmit("Deleted \"${bookmark.title}\"")
        }
    }

    fun openCategoryFolder(categoryKey: String?) {
        filters.value = filters.value.copy(selectedCategoryFolderKey = categoryKey)
    }

    fun addCustomCategory(name: String, colorHex: Long, iconKey: String) {
        viewModelScope.launch {
            val created = repository.addCustomCategory(name, colorHex, iconKey)
            _toastMessages.tryEmit("Created \"${created.displayName}\"")
        }
    }

    fun deleteCustomCategory(categoryId: String, displayName: String) {
        viewModelScope.launch {
            repository.deleteCustomCategory(categoryId)
            filters.value = filters.value.copy(
                selectedCategoryFolderKey = null,
                selectedSearchCategoryKey = if (filters.value.selectedSearchCategoryKey == categoryId) null else filters.value.selectedSearchCategoryKey
            )
            _toastMessages.tryEmit("Removed \"$displayName\" (items moved to Other)")
        }
    }

    fun openPlatformFolder(platform: BookmarkPlatform?) {
        filters.value = filters.value.copy(selectedPlatformFolder = platform)
    }

    fun updateSearchQuery(query: String) {
        filters.value = filters.value.copy(searchQuery = query)
    }

    fun selectSearchCategory(categoryKey: String?) {
        val next = if (filters.value.selectedSearchCategoryKey == categoryKey) null else categoryKey
        filters.value = filters.value.copy(selectedSearchCategoryKey = next)
    }

    fun selectSearchTag(tag: String?) {
        val next = if (filters.value.selectedSearchTag == tag) null else tag
        filters.value = filters.value.copy(selectedSearchTag = next)
    }

    fun openPicker() {
        val currentCat = filters.value.pickerMoodCategory
        val pool = uiState.value.bookmarks.filter { currentCat == null || it.categoryEnum == currentCat }
        val choice = pool.randomOrNull()
        filters.value = filters.value.copy(
            showPickerDialog = true,
            pickedBookmarkId = choice?.id
        )
    }

    fun closePicker() {
        filters.value = filters.value.copy(showPickerDialog = false)
    }

    fun selectPickerMood(category: BookmarkCategory?) {
        val pool = uiState.value.bookmarks.filter { category == null || it.categoryEnum == category }
        val choice = pool.randomOrNull()
        filters.value = filters.value.copy(
            pickerMoodCategory = category,
            pickedBookmarkId = choice?.id
        )
    }

    fun repickRandom() {
        val currentCat = filters.value.pickerMoodCategory
        val currentId = filters.value.pickedBookmarkId
        val pool = uiState.value.bookmarks.filter { currentCat == null || it.categoryEnum == currentCat }
        val next = if (pool.size > 1) {
            pool.filter { it.id != currentId }.randomOrNull()
        } else {
            pool.firstOrNull()
        }
        filters.value = filters.value.copy(pickedBookmarkId = next?.id)
    }

    fun setPlannerSubTab(index: Int) {
        filters.value = filters.value.copy(plannerSubTab = index)
    }

    fun assignMealToDay(day: DayOfWeekSlot, recipe: BookmarkEntity) {
        viewModelScope.launch {
            repository.assignMealToDay(day, recipe)
            _toastMessages.tryEmit("Planned for ${day.fullLabel} & merged groceries")
        }
    }

    fun removeMealPlan(planId: Long) {
        viewModelScope.launch {
            repository.removeMealPlan(planId)
        }
    }

    fun addRecipeToGroceryList(recipe: BookmarkEntity) {
        viewModelScope.launch {
            val added = repository.mergeIngredientsIntoGroceryList(recipe)
            if (added > 0) {
                _toastMessages.tryEmit("Added $added ingredients to Grocery List")
            } else {
                _toastMessages.tryEmit("All ingredients are already on your list")
            }
        }
    }

    fun addCustomGrocery(name: String) {
        viewModelScope.launch {
            repository.addCustomGroceryItem(name)
        }
    }

    fun toggleGrocery(item: GroceryItemEntity) {
        viewModelScope.launch {
            repository.toggleGroceryItem(item)
        }
    }

    fun deleteGrocery(id: Long) {
        viewModelScope.launch {
            repository.deleteGroceryItem(id)
        }
    }

    fun clearCheckedGroceries() {
        viewModelScope.launch {
            repository.clearCheckedGroceries()
            _toastMessages.tryEmit("Cleared checked groceries")
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            filters.value = filters.value.copy(activeDetailBookmarkId = null, pickedBookmarkId = null)
            _toastMessages.tryEmit("All local data cleared")
        }
    }

    fun prepareExportJson() {
        viewModelScope.launch {
            try {
                val json = repository.exportBackupJson()
                _exportPayloadReady.tryEmit(json)
            } catch (e: Exception) {
                Log.e(TAG, "Export failed", e)
                _toastMessages.tryEmit("Export failed: ${e.localizedMessage}")
            }
        }
    }

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            try {
                val imported = repository.importBackupJson(json)
                _toastMessages.tryEmit("Imported $imported items")
            } catch (e: Exception) {
                Log.e(TAG, "Import failed", e)
                _toastMessages.tryEmit("Invalid backup file")
            }
        }
    }

    fun notifyMessage(message: String) {
        _toastMessages.tryEmit(message)
    }

    class Factory(private val repository: KeptRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KeptViewModel(repository) as T
        }
    }
}
