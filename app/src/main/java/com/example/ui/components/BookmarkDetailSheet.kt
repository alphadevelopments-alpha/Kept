package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BookmarkCategory
import com.example.data.model.BookmarkEntity
import com.example.data.model.BookmarkStatus
import com.example.data.model.allCategoryDescriptors
import com.example.data.model.resolveCategoryDescriptor
import com.example.ui.theme.KeptBlue
import com.example.ui.theme.KeptDivider
import com.example.ui.theme.KeptError
import com.example.ui.theme.KeptGlassBorder
import com.example.ui.theme.KeptSuccess
import com.example.ui.theme.KeptTextPrimary
import com.example.ui.theme.KeptTextSecondary
import com.example.ui.theme.KeptWarning

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BookmarkDetailSheet(
    bookmark: BookmarkEntity,
    onDismiss: () -> Unit,
    onUpdate: (
        title: String,
        summary: String,
        categoryKey: String,
        tagsRaw: String,
        personalNotes: String,
        status: BookmarkStatus,
        location: String,
        prepTime: String,
        estimatedPrice: String,
        brand: String,
        genre: String,
        releaseYearOrAuthor: String
    ) -> Unit,
    onSetStatus: (BookmarkStatus) -> Unit,
    onAddIngredientsToGrocery: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val customCategories = LocalCustomCategories.current
    val categoryDescriptors = remember(customCategories) { allCategoryDescriptors(customCategories) }
    val descriptor = remember(bookmark.category, customCategories) {
        resolveCategoryDescriptor(bookmark.category, customCategories)
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var isEditing by remember(bookmark.id) { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    var editTitle by remember(bookmark) { mutableStateOf(bookmark.title) }
    var editSummary by remember(bookmark) { mutableStateOf(bookmark.summary) }
    var editCategoryKey by remember(bookmark, descriptor.key) { mutableStateOf(descriptor.key) }
    var editTags by remember(bookmark) { mutableStateOf(bookmark.tags.joinToString(", ")) }
    var editNotes by remember(bookmark) { mutableStateOf(bookmark.personalNotes) }
    var editStatus by remember(bookmark) { mutableStateOf(bookmark.statusEnum) }
    var editLocation by remember(bookmark) { mutableStateOf(bookmark.location) }
    var editPrepTime by remember(bookmark) { mutableStateOf(bookmark.prepTime) }
    var editPrice by remember(bookmark) { mutableStateOf(bookmark.estimatedPrice) }
    var editBrand by remember(bookmark) { mutableStateOf(bookmark.brand) }
    var editGenre by remember(bookmark) { mutableStateOf(bookmark.genre) }
    var editCreator by remember(bookmark) { mutableStateOf(bookmark.releaseYearOrAuthor) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = Color(0xFF181820),
            title = { Text("Delete bookmark?", color = KeptTextPrimary) },
            text = {
                Text(
                    "\"${bookmark.title}\" will be permanently removed from your local Kept library.",
                    color = KeptTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    modifier = Modifier.testTag("detail_confirm_delete_button")
                ) {
                    Text(stringResource(R.string.action_delete), color = KeptError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel), color = KeptTextSecondary)
                }
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF121217),
        contentColor = KeptTextPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.22f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
        ) {
            // Top controls row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = descriptor.accentColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, descriptor.accentColor.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = descriptorIcon(descriptor),
                                contentDescription = null,
                                tint = descriptor.accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = descriptor.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = KeptTextPrimary,
                                maxLines = 1
                            )
                        }
                    }

                    val platform = bookmark.platformEnum
                    Surface(
                        shape = CircleShape,
                        color = platform.accentColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, platform.accentColor.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PlatformBrandIcon(
                                platform = platform,
                                size = 14.dp
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = platform.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                color = KeptTextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                Row {
                    IconButton(
                        onClick = { isEditing = !isEditing },
                        modifier = Modifier.testTag("detail_edit_toggle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.action_edit),
                            tint = if (isEditing) KeptBlue else KeptTextSecondary
                        )
                    }
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("detail_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = KeptError.copy(alpha = 0.85f)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = KeptTextSecondary
                        )
                    }
                }
            }

            if (isEditing) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Edit Details",
                        style = MaterialTheme.typography.headlineSmall,
                        color = KeptTextPrimary
                    )
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("Title") },
                        singleLine = true,
                        colors = keptTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editSummary,
                        onValueChange = { editSummary = it },
                        label = { Text("Summary") },
                        minLines = 2,
                        maxLines = 4,
                        colors = keptTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Category", style = MaterialTheme.typography.labelMedium, color = KeptTextSecondary)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categoryDescriptors.forEach { desc ->
                            FilterChip(
                                selected = editCategoryKey == desc.key,
                                onClick = { editCategoryKey = desc.key },
                                label = { Text(desc.shortName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = desc.accentColor.copy(alpha = 0.25f),
                                    selectedLabelColor = KeptTextPrimary
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = editTags,
                        onValueChange = { editTags = it },
                        label = { Text("Tags (comma separated)") },
                        singleLine = true,
                        colors = keptTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editNotes,
                        onValueChange = { editNotes = it },
                        label = { Text("Personal Notes") },
                        minLines = 2,
                        colors = keptTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    val editBuiltIn = BookmarkCategory.entries.firstOrNull { it.name == editCategoryKey }
                    when (editBuiltIn) {
                        BookmarkCategory.RECIPES -> {
                            OutlinedTextField(
                                value = editPrepTime,
                                onValueChange = { editPrepTime = it },
                                label = { Text("Prep Time") },
                                singleLine = true,
                                colors = keptTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        BookmarkCategory.TRAVEL_PLACES -> {
                            OutlinedTextField(
                                value = editLocation,
                                onValueChange = { editLocation = it },
                                label = { Text("Location / City") },
                                singleLine = true,
                                colors = keptTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        BookmarkCategory.MOVIES_SHOWS, BookmarkCategory.BOOKS -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = editGenre,
                                    onValueChange = { editGenre = it },
                                    label = { Text("Genre") },
                                    singleLine = true,
                                    colors = keptTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = editCreator,
                                    onValueChange = { editCreator = it },
                                    label = { Text(if (editBuiltIn == BookmarkCategory.BOOKS) "Author" else "Year") },
                                    singleLine = true,
                                    colors = keptTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        BookmarkCategory.SHOPPING -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = editBrand,
                                    onValueChange = { editBrand = it },
                                    label = { Text("Brand") },
                                    singleLine = true,
                                    colors = keptTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = editPrice,
                                    onValueChange = { editPrice = it },
                                    label = { Text("Est. Price") },
                                    singleLine = true,
                                    colors = keptTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        BookmarkCategory.FITNESS, BookmarkCategory.TECH, BookmarkCategory.FASHION, BookmarkCategory.OTHER, null -> Unit
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            onUpdate(
                                editTitle, editSummary, editCategoryKey, editTags, editNotes,
                                editStatus, editLocation, editPrepTime, editPrice,
                                editBrand, editGenre, editCreator
                            )
                            isEditing = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KeptBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("detail_save_edit_button")
                    ) {
                        Text(stringResource(R.string.action_save_changes), color = KeptTextPrimary)
                    }
                }
            } else {
                // Read view
                if (bookmark.imageRef.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    BookmarkImageView(
                        imageRef = bookmark.imageRef,
                        category = bookmark.categoryEnum,
                        contentDescription = bookmark.title,
                        platform = bookmark.platformEnum,
                        sourceUrl = bookmark.sourceUrl,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(18.dp))
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = bookmark.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = KeptTextPrimary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Status selector chips
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BookmarkStatus.entries.forEach { st ->
                            val selected = bookmark.statusEnum == st
                            val accent = when (st) {
                                BookmarkStatus.DONE -> KeptSuccess
                                BookmarkStatus.IN_PROGRESS -> KeptWarning
                                BookmarkStatus.TO_TRY -> KeptBlue
                            }
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    editStatus = st
                                    onSetStatus(st)
                                },
                                label = { Text(st.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.22f),
                                    selectedLabelColor = KeptTextPrimary
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // AI Summary GlassCard
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = stringResource(R.string.label_ai_summary).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = KeptBlue
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = bookmark.summary,
                                style = MaterialTheme.typography.bodyLarge,
                                color = KeptTextPrimary
                            )
                        }
                    }

                    // Open in source platform button
                    if (bookmark.sourceUrl.isNotBlank()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                val normalized = if (bookmark.sourceUrl.startsWith("http")) {
                                    bookmark.sourceUrl
                                } else {
                                    "https://${bookmark.sourceUrl}"
                                }
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KeptBlue,
                                contentColor = KeptTextPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("detail_open_source_button")
                        ) {
                            Text(
                                text = stringResource(R.string.action_click_to_see),
                                style = MaterialTheme.typography.titleMedium,
                                color = KeptTextPrimary,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                contentDescription = stringResource(R.string.action_click_to_see),
                                tint = KeptTextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Category-specific extracted metadata
                    when (descriptor.builtIn) {
                        BookmarkCategory.RECIPES -> {
                            if (bookmark.prepTime.isNotBlank()) {
                                Spacer(modifier = Modifier.height(14.dp))
                                MetaRow(icon = Icons.Outlined.Schedule, label = "Prep Time", value = bookmark.prepTime)
                            }
                            if (bookmark.ingredients.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.label_ingredients),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = KeptTextPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = onAddIngredientsToGrocery,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = KeptBlue),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("detail_add_to_grocery_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AddShoppingCart,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.action_add_to_grocery), color = KeptTextPrimary)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        bookmark.ingredients.forEachIndexed { idx, item ->
                                            Text(
                                                text = "•  $item",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = KeptTextPrimary,
                                                modifier = Modifier.padding(vertical = 4.dp)
                                            )
                                            if (idx < bookmark.ingredients.lastIndex) {
                                                HorizontalDivider(color = KeptDivider)
                                            }
                                        }
                                    }
                                }
                            }
                            if (bookmark.steps.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = stringResource(R.string.label_steps),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = KeptTextPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        bookmark.steps.forEachIndexed { idx, step ->
                                            Row(verticalAlignment = Alignment.Top) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = KeptBlue.copy(alpha = 0.2f),
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = "${idx + 1}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = KeptBlue
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = step,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = KeptTextPrimary,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        BookmarkCategory.TRAVEL_PLACES -> {
                            if (bookmark.location.isNotBlank() || bookmark.bestTimeToVisit.isNotBlank() || bookmark.travelNotes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(14.dp))
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (bookmark.location.isNotBlank()) {
                                            MetaRow(Icons.Outlined.Place, "Location", bookmark.location)
                                        }
                                        if (bookmark.bestTimeToVisit.isNotBlank()) {
                                            MetaRow(Icons.Outlined.Schedule, "Best Time", bookmark.bestTimeToVisit)
                                        }
                                        if (bookmark.travelNotes.isNotBlank()) {
                                            Text(
                                                text = bookmark.travelNotes,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = KeptTextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        BookmarkCategory.MOVIES_SHOWS, BookmarkCategory.BOOKS -> {
                            if (bookmark.genre.isNotBlank() || bookmark.releaseYearOrAuthor.isNotBlank()) {
                                Spacer(modifier = Modifier.height(14.dp))
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Genre", style = MaterialTheme.typography.labelSmall, color = KeptTextSecondary)
                                            Text(bookmark.genre.ifBlank { "—" }, style = MaterialTheme.typography.titleMedium, color = KeptTextPrimary)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                if (bookmark.categoryEnum == BookmarkCategory.BOOKS) "Author" else "Year",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = KeptTextSecondary
                                            )
                                            Text(
                                                bookmark.releaseYearOrAuthor.ifBlank { "—" },
                                                style = MaterialTheme.typography.titleMedium,
                                                color = KeptTextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        BookmarkCategory.SHOPPING -> {
                            if (bookmark.brand.isNotBlank() || bookmark.estimatedPrice.isNotBlank()) {
                                Spacer(modifier = Modifier.height(14.dp))
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Brand", style = MaterialTheme.typography.labelSmall, color = KeptTextSecondary)
                                            Text(bookmark.brand.ifBlank { "—" }, style = MaterialTheme.typography.titleMedium, color = KeptTextPrimary)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Estimated Price", style = MaterialTheme.typography.labelSmall, color = KeptTextSecondary)
                                            Text(
                                                bookmark.estimatedPrice.ifBlank { "—" },
                                                style = MaterialTheme.typography.titleMedium,
                                                color = KeptSuccess
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        BookmarkCategory.FITNESS, BookmarkCategory.TECH, BookmarkCategory.FASHION, BookmarkCategory.OTHER, null -> Unit
                    }

                    // Tags
                    if (bookmark.tags.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            bookmark.tags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.White.copy(alpha = 0.08f)
                                ) {
                                    Text(
                                        text = "#$tag",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = KeptTextSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Personal Notes
                    if (bookmark.personalNotes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.label_personal_notes),
                            style = MaterialTheme.typography.titleMedium,
                            color = KeptTextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = bookmark.personalNotes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = KeptTextSecondary,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = KeptBlue,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.labelMedium,
            color = KeptTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = KeptTextPrimary
        )
    }
}
