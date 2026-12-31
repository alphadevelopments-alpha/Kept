package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BookmarkEntity
import com.example.ui.components.BookmarkCard
import com.example.ui.components.GlassCard
import com.example.ui.components.keptTextFieldColors
import com.example.ui.theme.KeptBlue
import com.example.ui.theme.KeptTextPrimary
import com.example.ui.theme.KeptTextSecondary
import com.example.ui.viewmodel.KeptUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchSettingsScreen(
    uiState: KeptUiState,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSelectTag: (String?) -> Unit,
    onBookmarkClick: (BookmarkEntity) -> Unit,
    onCycleStatus: (BookmarkEntity) -> Unit,
    onDeleteBookmark: (BookmarkEntity) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val results = uiState.filteredSearchResults
    val isFiltering = uiState.searchQuery.isNotBlank() ||
        uiState.selectedSearchCategoryKey != null ||
        uiState.selectedSearchTag != null

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Search",
                            style = MaterialTheme.typography.displaySmall,
                            color = KeptTextPrimary
                        )
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("search_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                tint = KeptTextSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onQueryChange,
                        placeholder = { Text(stringResource(R.string.label_search_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = KeptBlue
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Clear search",
                                        tint = KeptTextSecondary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = keptTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_query_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Category filter chips (built-in + custom)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.categoryDescriptors.forEach { desc ->
                            FilterChip(
                                selected = uiState.selectedSearchCategoryKey == desc.key,
                                onClick = { onSelectCategory(desc.key) },
                                label = { Text(desc.shortName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = desc.accentColor.copy(alpha = 0.25f),
                                    selectedLabelColor = KeptTextPrimary
                                )
                            )
                        }
                    }

                    // Tag filter chips
                    if (uiState.allTags.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            uiState.allTags.take(10).forEach { tag ->
                                FilterChip(
                                    selected = uiState.selectedSearchTag == tag,
                                    onClick = { onSelectTag(tag) },
                                    label = { Text("#$tag", style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = KeptBlue.copy(alpha = 0.24f),
                                        selectedLabelColor = KeptTextPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (isFiltering) {
                item {
                    Text(
                        text = "${results.size} matching ${if (results.size == 1) "item" else "items"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = KeptTextSecondary
                    )
                }

                if (results.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = stringResource(R.string.empty_search_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = KeptTextPrimary
                                )
                                Text(
                                    text = stringResource(R.string.empty_search_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KeptTextSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(results, key = { "res_${it.id}" }) { item ->
                        BookmarkCard(
                            bookmark = item,
                            onClick = { onBookmarkClick(item) },
                            onCycleStatus = { onCycleStatus(item) },
                            onDelete = { onDeleteBookmark(item) }
                        )
                    }
                }
            } else {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = KeptBlue,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Find anything you saved",
                                style = MaterialTheme.typography.titleMedium,
                                color = KeptTextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Type a keyword, pick a category, or tap a #tag above.",
                                style = MaterialTheme.typography.bodySmall,
                                color = KeptTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
