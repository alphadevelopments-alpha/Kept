package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AmbientObsidianBackdrop
import com.example.ui.components.BookmarkDetailSheet
import com.example.ui.components.KeptLogoMark
import com.example.ui.components.KeptPickerDialog
import com.example.ui.components.LocalCustomCategories
import com.example.ui.components.PlatformBrandIcon
import com.example.ui.components.QuickAddSheet
import com.example.ui.screens.CollectionsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingFlow
import com.example.ui.screens.PlatformsScreen
import com.example.ui.screens.SearchSettingsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.KeptBlue
import com.example.ui.theme.KeptGlassBorder
import com.example.ui.theme.KeptTextPrimary
import com.example.ui.theme.KeptTextSecondary
import com.example.ui.viewmodel.KeptTab
import com.example.ui.viewmodel.KeptViewModel
import java.io.BufferedReader
import java.io.InputStreamReader

@Composable
fun KeptApp(viewModel: KeptViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by rememberSaveable { mutableStateOf(KeptTab.HOME) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var pendingExportJson by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val payload = pendingExportJson
        pendingExportJson = null
        if (uri != null && payload != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(payload.toByteArray(Charsets.UTF_8))
                }
                viewModel.notifyMessage("Backup exported successfully")
            }.onFailure {
                viewModel.notifyMessage("Could not write backup file")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val text = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BufferedReader(InputStreamReader(stream)).readText()
                }.orEmpty()
                if (text.isNotBlank()) {
                    viewModel.importBackupJson(text)
                }
            }.onFailure {
                viewModel.notifyMessage("Could not read selected file")
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.exportPayloadReady.collect { json ->
            pendingExportJson = json
            exportLauncher.launch("kept_backup.json")
        }
    }

    if (!onboardingCompleted) {
        OnboardingFlow(
            onFinished = { viewModel.completeOnboarding() }
        )
        return
    }

    CompositionLocalProvider(LocalCustomCategories provides uiState.customCategories) {
    AmbientObsidianBackdrop(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = Color(0xFF1D1D25),
                            contentColor = KeptTextPrimary,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                },
                floatingActionButton = {
                    if (!showSettings) {
                        FloatingActionButton(
                            onClick = { viewModel.openQuickAdd() },
                            containerColor = KeptBlue,
                            contentColor = KeptTextPrimary,
                            shape = RoundedCornerShape(18.dp),
                            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                            modifier = Modifier.testTag("fab_quick_add")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.action_quick_add)
                            )
                        }
                    }
                },
                bottomBar = {
                    if (!useRail && !showSettings) {
                        NavigationBar(
                            containerColor = Color(0xE80E0E12),
                            windowInsets = WindowInsets.navigationBars,
                            tonalElevation = 0.dp
                        ) {
                            KeptTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        currentTab = tab
                                        when (tab) {
                                            KeptTab.CATEGORIES -> viewModel.openCategoryFolder(null)
                                            KeptTab.PLATFORMS -> viewModel.openPlatformFolder(null)
                                            else -> Unit
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = KeptBlue,
                                        selectedTextColor = KeptTextPrimary,
                                        indicatorColor = KeptBlue.copy(alpha = 0.18f),
                                        unselectedIconColor = KeptTextSecondary,
                                        unselectedTextColor = KeptTextSecondary
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && !showSettings) {
                        NavigationRail(
                            containerColor = Color(0xDD0D0D11),
                            header = {
                                Spacer(modifier = Modifier.height(12.dp))
                                KeptLogoMark(size = 30.dp)
                                Spacer(modifier = Modifier.height(12.dp))
                            },
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            KeptTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        currentTab = tab
                                        when (tab) {
                                            KeptTab.CATEGORIES -> viewModel.openCategoryFolder(null)
                                            KeptTab.PLATFORMS -> viewModel.openPlatformFolder(null)
                                            else -> Unit
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = KeptBlue,
                                        selectedTextColor = KeptTextPrimary,
                                        indicatorColor = KeptBlue.copy(alpha = 0.18f),
                                        unselectedIconColor = KeptTextSecondary,
                                        unselectedTextColor = KeptTextSecondary
                                    )
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        if (showSettings) {
                            SettingsScreen(
                                uiState = uiState,
                                onBack = { showSettings = false },
                                onExportJson = { viewModel.prepareExportJson() },
                                onImportJson = {
                                    importLauncher.launch(arrayOf("application/json", "*/*"))
                                },
                                onClearAllData = { viewModel.clearAllData() }
                            )
                        } else {
                            when (currentTab) {
                                KeptTab.HOME -> HomeScreen(
                                    uiState = uiState,
                                    onOpenQuickAdd = { viewModel.openQuickAdd() },
                                    onBookmarkClick = { viewModel.openDetail(it) },
                                    onCycleStatus = { viewModel.cycleStatus(it) },
                                    onDeleteBookmark = { viewModel.deleteBookmark(it) },
                                    onOpenSettings = { showSettings = true }
                                )

                                KeptTab.PLATFORMS -> PlatformsScreen(
                                    uiState = uiState,
                                    onSelectPlatform = { viewModel.openPlatformFolder(it) },
                                    onBookmarkClick = { viewModel.openDetail(it) },
                                    onCycleStatus = { viewModel.cycleStatus(it) },
                                    onDeleteBookmark = { viewModel.deleteBookmark(it) },
                                    onOpenQuickAdd = { viewModel.openQuickAdd() }
                                )

                                KeptTab.CATEGORIES -> CollectionsScreen(
                                    uiState = uiState,
                                    onSelectCategory = { viewModel.openCategoryFolder(it) },
                                    onAddCustomCategory = { name, colorHex, iconKey ->
                                        viewModel.addCustomCategory(name, colorHex, iconKey)
                                    },
                                    onDeleteCustomCategory = { id, displayName ->
                                        viewModel.deleteCustomCategory(id, displayName)
                                    },
                                    onBookmarkClick = { viewModel.openDetail(it) },
                                    onCycleStatus = { viewModel.cycleStatus(it) },
                                    onDeleteBookmark = { viewModel.deleteBookmark(it) }
                                )

                                KeptTab.SEARCH -> SearchSettingsScreen(
                                    uiState = uiState,
                                    onQueryChange = { viewModel.updateSearchQuery(it) },
                                    onSelectCategory = { viewModel.selectSearchCategory(it) },
                                    onSelectTag = { viewModel.selectSearchTag(it) },
                                    onBookmarkClick = { viewModel.openDetail(it) },
                                    onCycleStatus = { viewModel.cycleStatus(it) },
                                    onDeleteBookmark = { viewModel.deleteBookmark(it) },
                                    onOpenSettings = { showSettings = true }
                                )
                            }
                        }

                        // Floating banner while processing a shared video from another app
                        val sharePlatform = uiState.incomingSharePlatform
                        androidx.compose.animation.AnimatedVisibility(
                            visible = sharePlatform != null,
                            enter = fadeIn() + slideInVertically { -it },
                            exit = fadeOut() + slideOutVertically { -it },
                            modifier = Modifier
                                .align(androidx.compose.ui.Alignment.TopCenter)
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            if (sharePlatform != null) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color(0xEE14141B),
                                    border = BorderStroke(1.dp, sharePlatform.accentColor.copy(alpha = 0.55f)),
                                    modifier = Modifier.testTag("incoming_share_banner")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = sharePlatform.accentColor,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        PlatformBrandIcon(
                                            platform = sharePlatform,
                                            size = 18.dp
                                        )
                                        Text(
                                            text = "Detecting category for ${sharePlatform.displayName} share…",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = KeptTextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Quick Add Modal Bottom Sheet
    if (uiState.showQuickAddSheet) {
        QuickAddSheet(
            analyzeState = uiState.analyzeState,
            onAnalyzeAndSave = { url, note, uri, platform, catKey ->
                viewModel.analyzeAndSave(
                    url = url,
                    noteText = note,
                    imageUri = uri,
                    platform = platform,
                    categoryKey = catKey
                )
            },
            onSaveQuick = { url, title, note, platform, catKey ->
                viewModel.saveQuickManual(
                    title = title,
                    note = note,
                    url = url,
                    platform = platform,
                    categoryKey = catKey
                )
            },
            onDismiss = { viewModel.closeQuickAdd() }
        )
    }

    // Slide-over Detail Drawer/Sheet
    uiState.activeDetailBookmark?.let { active ->
        BookmarkDetailSheet(
            bookmark = active,
            onDismiss = { viewModel.closeDetail() },
            onUpdate = { title, summary, cat, tags, notes, status, loc, prep, price, brand, genre, creator ->
                viewModel.updateBookmark(
                    bookmark = active,
                    title = title,
                    summary = summary,
                    categoryKey = cat,
                    tagsRaw = tags,
                    personalNotes = notes,
                    status = status,
                    location = loc,
                    prepTime = prep,
                    estimatedPrice = price,
                    brand = brand,
                    genre = genre,
                    releaseYearOrAuthor = creator
                )
            },
            onSetStatus = { status -> viewModel.setStatus(active, status) },
            onAddIngredientsToGrocery = { viewModel.addRecipeToGroceryList(active) },
            onDelete = { viewModel.deleteBookmark(active) }
        )
    }

    // "Let Kept Pick" Modal Dialog
    if (uiState.showPickerDialog) {
        KeptPickerDialog(
            selectedMood = uiState.pickerMoodCategory,
            pickedBookmark = uiState.pickedBookmark,
            onSelectMood = { viewModel.selectPickerMood(it) },
            onPickAnother = { viewModel.repickRandom() },
            onViewDetails = { item ->
                viewModel.closePicker()
                viewModel.openDetail(item)
            },
            onDismiss = { viewModel.closePicker() }
        )
    }
    }
}

private fun tabIcon(tab: KeptTab, selected: Boolean) = when (tab) {
    KeptTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    KeptTab.PLATFORMS -> if (selected) Icons.Rounded.Public else Icons.Outlined.Public
    KeptTab.CATEGORIES -> if (selected) Icons.Rounded.Category else Icons.Outlined.Category
    KeptTab.SEARCH -> if (selected) Icons.Rounded.Search else Icons.Outlined.Search
}
