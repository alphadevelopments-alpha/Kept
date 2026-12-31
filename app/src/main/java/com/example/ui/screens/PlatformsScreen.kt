package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BookmarkEntity
import com.example.data.model.BookmarkPlatform
import com.example.data.model.allCategoryDescriptors
import com.example.data.model.resolveCategoryDescriptor
import com.example.ui.components.BookmarkCard
import com.example.ui.components.GlassCard
import com.example.ui.components.PlatformBrandIcon
import com.example.ui.components.descriptorIcon
import com.example.ui.theme.KeptBlue
import com.example.ui.theme.KeptGlassBorder
import com.example.ui.theme.KeptTextPrimary
import com.example.ui.theme.KeptTextSecondary
import com.example.ui.viewmodel.KeptUiState

@Composable
fun PlatformsScreen(
    uiState: KeptUiState,
    onSelectPlatform: (BookmarkPlatform?) -> Unit,
    onBookmarkClick: (BookmarkEntity) -> Unit,
    onCycleStatus: (BookmarkEntity) -> Unit,
    onDeleteBookmark: (BookmarkEntity) -> Unit,
    onOpenQuickAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activePlatform = uiState.selectedPlatformFolder

    if (activePlatform != null) {
        var selectedCategoryKey by remember(activePlatform) { mutableStateOf<String?>(null) }

        BackHandler {
            if (selectedCategoryKey != null) {
                selectedCategoryKey = null
            } else {
                onSelectPlatform(null)
            }
        }

        val platformItems = remember(uiState.bookmarks, activePlatform) {
            uiState.bookmarks.filter { it.platformEnum == activePlatform }
        }

        // Compute only the categories that actually have items in this selected platform
        val presentCategories = remember(platformItems, uiState.customCategories) {
            if (platformItems.isEmpty()) {
                emptyList()
            } else {
                val countsByKey = platformItems
                    .groupingBy { resolveCategoryDescriptor(it.category, uiState.customCategories).key }
                    .eachCount()
                allCategoryDescriptors(uiState.customCategories)
                    .filter { (countsByKey[it.key] ?: 0) > 0 }
                    .map { descriptor -> descriptor to (countsByKey[descriptor.key] ?: 0) }
            }
        }

        // If the last item in the active category filter was deleted, reset cleanly to All
        LaunchedEffect(presentCategories, selectedCategoryKey) {
            if (selectedCategoryKey != null && presentCategories.none { it.first.key == selectedCategoryKey }) {
                selectedCategoryKey = null
            }
        }

        val displayedItems = remember(platformItems, selectedCategoryKey, uiState.customCategories) {
            if (selectedCategoryKey == null) {
                platformItems
            } else {
                platformItems.filter {
                    resolveCategoryDescriptor(it.category, uiState.customCategories).key == selectedCategoryKey
                }
            }
        }

        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onSelectPlatform(null) },
                            modifier = Modifier.testTag("platforms_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to platforms",
                                tint = KeptTextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        PlatformBrandIcon(
                            platform = activePlatform,
                            size = 24.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = activePlatform.displayName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = KeptTextPrimary
                            )
                            Text(
                                text = "${displayedItems.size} saved" + if (selectedCategoryKey != null) {
                                    " in ${presentCategories.firstOrNull { it.first.key == selectedCategoryKey }?.first?.shortName.orEmpty()}"
                                } else {
                                    ""
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = KeptTextSecondary
                            )
                        }
                    }
                }

                // Show category filter strip ONLY when this platform has saved videos/items
                if (presentCategories.isNotEmpty()) {
                    item {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Categories",
                                style = MaterialTheme.typography.labelMedium,
                                color = KeptTextSecondary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // "All" chip to show all videos in this platform
                                val allSelected = selectedCategoryKey == null
                                Surface(
                                    onClick = { selectedCategoryKey = null },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (allSelected) activePlatform.accentColor.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                                    border = BorderStroke(
                                        width = if (allSelected) 1.5.dp else 1.dp,
                                        color = if (allSelected) activePlatform.accentColor.copy(alpha = 0.85f) else KeptGlassBorder
                                    ),
                                    modifier = Modifier.testTag("platform_cat_chip_all")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "All (${platformItems.size})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (allSelected) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (allSelected) KeptTextPrimary else KeptTextSecondary
                                        )
                                    }
                                }

                                // Only categories that contain at least 1 saved item in this platform
                                presentCategories.forEach { (descriptor, count) ->
                                    val isSelected = selectedCategoryKey == descriptor.key
                                    val accent = descriptor.accentColor
                                    Surface(
                                        onClick = {
                                            selectedCategoryKey = if (isSelected) null else descriptor.key
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) accent.copy(alpha = 0.85f) else KeptGlassBorder
                                        ),
                                        modifier = Modifier.testTag("platform_cat_chip_${descriptor.key}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = descriptorIcon(descriptor),
                                                contentDescription = descriptor.displayName,
                                                tint = if (isSelected) accent else KeptTextSecondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "${descriptor.shortName} ($count)",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                color = if (isSelected) KeptTextPrimary else KeptTextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (displayedItems.isEmpty()) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentGlow = activePlatform.accentColor
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                PlatformBrandIcon(
                                    platform = activePlatform,
                                    size = 40.dp
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "No saves from ${activePlatform.displayName} yet",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = KeptTextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Paste a ${activePlatform.displayName} link using + and choose a category to organize it here.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = KeptTextSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                Button(
                                    onClick = onOpenQuickAdd,
                                    colors = ButtonDefaults.buttonColors(containerColor = KeptBlue),
                                    modifier = Modifier.testTag("platform_empty_add_button")
                                ) {
                                    Text("Add a link", color = KeptTextPrimary)
                                }
                            }
                        }
                    }
                } else {
                    items(displayedItems, key = { it.id }) { item ->
                        BookmarkCard(
                            bookmark = item,
                            onClick = { onBookmarkClick(item) },
                            onCycleStatus = { onCycleStatus(item) },
                            onDelete = { onDeleteBookmark(item) }
                        )
                    }
                }
            }
        }
    } else {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 104.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(span = { GridItemSpan(2) }) {
                    Column(modifier = Modifier.padding(bottom = 6.dp)) {
                        Text(
                            text = stringResource(R.string.label_platforms),
                            style = MaterialTheme.typography.displaySmall,
                            color = KeptTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Browse everything you saved by source app.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = KeptTextSecondary
                        )
                    }
                }

                items(BookmarkPlatform.entries, key = { it.name }) { platform ->
                    val count = uiState.platformCounts[platform] ?: 0
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .testTag("platform_card_${platform.name}"),
                        accentGlow = platform.accentColor,
                        borderColor = platform.accentColor.copy(alpha = 0.28f),
                        onClick = { onSelectPlatform(platform) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = platform.accentColor.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, platform.accentColor.copy(alpha = 0.34f)),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        PlatformBrandIcon(
                                            platform = platform,
                                            size = 24.dp
                                        )
                                    }
                                }
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = KeptTextPrimary
                                )
                            }

                            Column {
                                Text(
                                    text = platform.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = KeptTextPrimary
                                )
                                Text(
                                    text = if (count == 1) "1 item" else "$count items",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KeptTextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
