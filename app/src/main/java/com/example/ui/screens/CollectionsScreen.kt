package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BookmarkEntity
import com.example.data.model.resolveCategoryDescriptor
import com.example.ui.components.AddCategoryDialog
import com.example.ui.components.BookmarkCard
import com.example.ui.components.GlassCard
import com.example.ui.components.descriptorIcon
import com.example.ui.theme.KeptBlue
import com.example.ui.theme.KeptError
import com.example.ui.theme.KeptTextPrimary
import com.example.ui.theme.KeptTextSecondary
import com.example.ui.viewmodel.KeptUiState

@Composable
fun CollectionsScreen(
    uiState: KeptUiState,
    onSelectCategory: (String?) -> Unit,
    onAddCustomCategory: (name: String, colorHex: Long, iconKey: String) -> Unit,
    onDeleteCustomCategory: (id: String, displayName: String) -> Unit,
    onBookmarkClick: (BookmarkEntity) -> Unit,
    onCycleStatus: (BookmarkEntity) -> Unit,
    onDeleteBookmark: (BookmarkEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var showDeleteCategoryConfirm by remember { mutableStateOf(false) }

    val descriptors = uiState.categoryDescriptors
    val activeKey = uiState.selectedCategoryFolderKey
    val activeDescriptor = remember(activeKey, descriptors) {
        activeKey?.let { key -> descriptors.firstOrNull { it.key == key } }
    }

    if (showAddCategoryDialog) {
        AddCategoryDialog(
            onCreate = { name, colorHex, iconKey ->
                showAddCategoryDialog = false
                onAddCustomCategory(name, colorHex, iconKey)
            },
            onDismiss = { showAddCategoryDialog = false }
        )
    }

    if (activeDescriptor != null) {
        BackHandler { onSelectCategory(null) }

        if (showDeleteCategoryConfirm && activeDescriptor.isCustom) {
            AlertDialog(
                onDismissRequest = { showDeleteCategoryConfirm = false },
                containerColor = Color(0xFF181820),
                title = { Text("Delete \"${activeDescriptor.displayName}\"?", color = KeptTextPrimary) },
                text = {
                    Text(
                        "Any saved items inside this category will safely move to Other.",
                        color = KeptTextSecondary
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteCategoryConfirm = false
                            onDeleteCustomCategory(activeDescriptor.key, activeDescriptor.displayName)
                        }
                    ) {
                        Text("Delete", color = KeptError)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteCategoryConfirm = false }) {
                        Text("Cancel", color = KeptTextSecondary)
                    }
                }
            )
        }

        val folderItems = uiState.bookmarks.filter {
            resolveCategoryDescriptor(it.category, uiState.customCategories).key == activeDescriptor.key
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = { onSelectCategory(null) },
                                modifier = Modifier.testTag("collections_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back to categories",
                                    tint = KeptTextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = descriptorIcon(activeDescriptor),
                                contentDescription = null,
                                tint = activeDescriptor.accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = activeDescriptor.displayName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = KeptTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${folderItems.size} saved",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = KeptTextSecondary
                                )
                            }
                        }

                        if (activeDescriptor.isCustom) {
                            IconButton(
                                onClick = { showDeleteCategoryConfirm = true },
                                modifier = Modifier.testTag("delete_custom_category_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete custom category",
                                    tint = KeptError.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                if (folderItems.isEmpty()) {
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentGlow = activeDescriptor.accentColor
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = descriptorIcon(activeDescriptor),
                                    contentDescription = null,
                                    tint = activeDescriptor.accentColor,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = stringResource(R.string.empty_folder_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = KeptTextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.empty_folder_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = KeptTextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(folderItems, key = { it.id }) { item ->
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
                            text = stringResource(R.string.label_smart_folders),
                            style = MaterialTheme.typography.displaySmall,
                            color = KeptTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Kept AI sorts every link, note, and screenshot automatically.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = KeptTextSecondary
                        )
                    }
                }

                items(descriptors, key = { it.key }) { descriptor ->
                    val count = uiState.categoryCountsByKey[descriptor.key] ?: 0
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .testTag("folder_card_${descriptor.key}"),
                        accentGlow = descriptor.accentColor,
                        borderColor = descriptor.accentColor.copy(alpha = 0.28f),
                        onClick = { onSelectCategory(descriptor.key) }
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
                                    color = descriptor.accentColor.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, descriptor.accentColor.copy(alpha = 0.35f)),
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = descriptorIcon(descriptor),
                                            contentDescription = descriptor.displayName,
                                            tint = descriptor.accentColor,
                                            modifier = Modifier.size(22.dp)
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
                                    text = descriptor.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = KeptTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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

                // "Add your own category" card
                item(key = "add_custom_category") {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(148.dp)
                            .testTag("add_custom_category_card"),
                        accentGlow = KeptBlue,
                        borderColor = KeptBlue.copy(alpha = 0.45f),
                        onClick = { showAddCategoryDialog = true }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = KeptBlue.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, KeptBlue.copy(alpha = 0.45f)),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "Add your own category",
                                        tint = KeptBlue,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Add your own",
                                style = MaterialTheme.typography.titleMedium,
                                color = KeptTextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Create a category",
                                style = MaterialTheme.typography.labelSmall,
                                color = KeptTextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
