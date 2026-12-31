package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.LocalGroceryStore
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BookmarkCategory
import com.example.data.model.BookmarkEntity
import com.example.data.model.BookmarkStatus
import com.example.data.model.DayOfWeekSlot
import com.example.data.model.GroceryItemEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.keptTextFieldColors
import com.example.ui.theme.CatTravel
import com.example.ui.theme.KeptBlue
import com.example.ui.theme.KeptDivider
import com.example.ui.theme.KeptGlassBorder
import com.example.ui.theme.KeptSuccess
import com.example.ui.theme.KeptTextPrimary
import com.example.ui.theme.KeptTextSecondary
import com.example.ui.theme.KeptTextTertiary
import com.example.ui.theme.KeptWarning
import com.example.ui.viewmodel.KeptUiState

@Composable
fun PlannerScreen(
    uiState: KeptUiState,
    onSelectSubTab: (Int) -> Unit,
    onAssignMeal: (DayOfWeekSlot, BookmarkEntity) -> Unit,
    onRemoveMeal: (Long) -> Unit,
    onAddCustomGrocery: (String) -> Unit,
    onToggleGrocery: (GroceryItemEntity) -> Unit,
    onDeleteGrocery: (Long) -> Unit,
    onClearCheckedGroceries: () -> Unit,
    onSetStatus: (BookmarkEntity, BookmarkStatus) -> Unit,
    onBookmarkClick: (BookmarkEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var pickingDay by remember { mutableStateOf<DayOfWeekSlot?>(null) }
    var newGroceryInput by remember { mutableStateOf("") }
    var selectedCityFilter by remember { mutableStateOf<String?>(null) }

    val recipes = remember(uiState.bookmarks) {
        uiState.bookmarks.filter { it.categoryEnum == BookmarkCategory.RECIPES }
    }
    val travelSpots = remember(uiState.bookmarks) {
        uiState.bookmarks.filter { it.categoryEnum == BookmarkCategory.TRAVEL_PLACES }
    }
    val cities = remember(travelSpots) {
        travelSpots.mapNotNull { it.location.trim().takeIf { l -> l.isNotEmpty() } }.distinct()
    }
    val watchlist = remember(uiState.bookmarks) {
        uiState.bookmarks.filter {
            it.categoryEnum == BookmarkCategory.MOVIES_SHOWS || it.categoryEnum == BookmarkCategory.BOOKS
        }
    }

    if (pickingDay != null) {
        val day = pickingDay!!
        AlertDialog(
            onDismissRequest = { pickingDay = null },
            containerColor = Color(0xFF181820),
            title = { Text("Plan for ${day.fullLabel}", color = KeptTextPrimary) },
            text = {
                if (recipes.isEmpty()) {
                    Text(
                        "Save a recipe first to assign it to your weekly meal plan.",
                        color = KeptTextSecondary
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Ingredients will automatically merge into your grocery list.",
                            style = MaterialTheme.typography.bodySmall,
                            color = KeptTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        recipes.forEach { recipe ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF22222B),
                                border = BorderStroke(1.dp, KeptGlassBorder),
                                onClick = {
                                    onAssignMeal(day, recipe)
                                    pickingDay = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.RestaurantMenu,
                                        contentDescription = null,
                                        tint = BookmarkCategory.RECIPES.accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = recipe.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = KeptTextPrimary
                                        )
                                        if (recipe.ingredients.isNotEmpty()) {
                                            Text(
                                                text = "${recipe.ingredients.size} ingredients",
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
            },
            confirmButton = {
                TextButton(onClick = { pickingDay = null }) {
                    Text(stringResource(R.string.action_close), color = KeptTextSecondary)
                }
            }
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Action Planner",
                        style = MaterialTheme.typography.displaySmall,
                        color = KeptTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Turn saved inspiration into meals, groceries, trips, and watchlists.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KeptTextSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            stringResource(R.string.label_meal_planner),
                            stringResource(R.string.label_trip_watchlist)
                        ).forEachIndexed { index, title ->
                            SegmentedButton(
                                selected = uiState.plannerSubTab == index,
                                onClick = { onSelectSubTab(index) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = 2),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = KeptBlue.copy(alpha = 0.24f),
                                    activeContentColor = KeptTextPrimary,
                                    inactiveContainerColor = Color(0xFF14141A),
                                    inactiveContentColor = KeptTextSecondary,
                                    activeBorderColor = KeptBlue.copy(alpha = 0.5f),
                                    inactiveBorderColor = KeptGlassBorder
                                ),
                                modifier = Modifier.testTag("planner_subtab_$index")
                            ) {
                                Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            if (uiState.plannerSubTab == 0) {
                // Weekly Meal Planner
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Weekly Meal Plan",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = KeptTextPrimary
                                )
                                Text(
                                    text = "${uiState.mealPlans.size} planned",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KeptBlue
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            DayOfWeekSlot.entries.forEachIndexed { idx, day ->
                                val plans = uiState.mealPlans.filter { it.dayOfWeek == day.name }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (plans.isNotEmpty()) KeptBlue.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f),
                                        modifier = Modifier.width(48.dp)
                                    ) {
                                        Text(
                                            text = day.shortLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (plans.isNotEmpty()) KeptBlue else KeptTextSecondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (plans.isEmpty()) {
                                            Text(
                                                text = "Unplanned",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = KeptTextTertiary
                                            )
                                        } else {
                                            plans.forEach { plan ->
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = plan.bookmarkTitle,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = KeptTextPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    IconButton(onClick = { onRemoveMeal(plan.id) }) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.Close,
                                                            contentDescription = "Remove meal",
                                                            tint = KeptTextTertiary,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    IconButton(
                                        onClick = { pickingDay = day },
                                        modifier = Modifier.testTag("planner_add_day_${day.name}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Add,
                                            contentDescription = "Assign recipe to ${day.fullLabel}",
                                            tint = KeptBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                if (idx < DayOfWeekSlot.entries.lastIndex) {
                                    HorizontalDivider(color = KeptDivider)
                                }
                            }
                        }
                    }
                }

                // Grocery Checklist
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.LocalGroceryStore,
                                contentDescription = null,
                                tint = KeptBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Grocery Checklist",
                                style = MaterialTheme.typography.headlineSmall,
                                color = KeptTextPrimary
                            )
                        }
                        if (uiState.groceryItems.any { it.isChecked }) {
                            TextButton(
                                onClick = onClearCheckedGroceries,
                                modifier = Modifier.testTag("grocery_clear_checked_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.action_clear_checked),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = KeptTextSecondary
                                )
                            }
                        }
                    }
                }

                // Add custom grocery input
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newGroceryInput,
                            onValueChange = { newGroceryInput = it },
                            placeholder = { Text("Add grocery item…") },
                            singleLine = true,
                            colors = keptTextFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("grocery_add_input")
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = KeptBlue,
                            onClick = {
                                if (newGroceryInput.isNotBlank()) {
                                    onAddCustomGrocery(newGroceryInput)
                                    newGroceryInput = ""
                                }
                            },
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("grocery_add_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = "Add grocery item",
                                    tint = KeptTextPrimary
                                )
                            }
                        }
                    }
                }

                if (uiState.groceryItems.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = stringResource(R.string.empty_grocery_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = KeptTextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.empty_grocery_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KeptTextSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(uiState.groceryItems, key = { it.id }) { item ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onToggleGrocery(item) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.isChecked,
                                    onCheckedChange = { onToggleGrocery(item) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = KeptSuccess,
                                        uncheckedColor = KeptTextTertiary,
                                        checkmarkColor = Color(0xFF09090B)
                                    )
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = if (item.isChecked) KeptTextTertiary else KeptTextPrimary
                                    )
                                    if (item.sourceRecipeTitle.isNotBlank()) {
                                        Text(
                                            text = item.sourceRecipeTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = KeptTextTertiary
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteGrocery(item.id) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Delete grocery item",
                                        tint = KeptTextTertiary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Trips & Watchlist Tracker
                item {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.FlightTakeoff,
                                contentDescription = null,
                                tint = CatTravel,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Saved Travel Spots",
                                style = MaterialTheme.typography.headlineSmall,
                                color = KeptTextPrimary
                            )
                        }
                        if (cities.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = selectedCityFilter == null,
                                    onClick = { selectedCityFilter = null },
                                    label = { Text("All Cities") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CatTravel.copy(alpha = 0.22f),
                                        selectedLabelColor = KeptTextPrimary
                                    )
                                )
                                cities.forEach { city ->
                                    FilterChip(
                                        selected = selectedCityFilter == city,
                                        onClick = { selectedCityFilter = if (selectedCityFilter == city) null else city },
                                        label = { Text(city) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = CatTravel.copy(alpha = 0.22f),
                                            selectedLabelColor = KeptTextPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                val filteredTravel = travelSpots.filter {
                    selectedCityFilter == null || it.location.equals(selectedCityFilter, ignoreCase = true)
                }
                if (filteredTravel.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = stringResource(R.string.empty_tracker_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = KeptTextSecondary,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(filteredTravel, key = { "travel_${it.id}" }) { spot ->
                        TrackerItemCard(
                            item = spot,
                            subtitle = spot.location.ifBlank { spot.bestTimeToVisit },
                            onClick = { onBookmarkClick(spot) },
                            onSetStatus = { onSetStatus(spot, it) }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Watchlist & Reading List",
                        style = MaterialTheme.typography.headlineSmall,
                        color = KeptTextPrimary
                    )
                }

                if (watchlist.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Save a movie, show, or book to track your progress here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = KeptTextSecondary,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(watchlist, key = { "watch_${it.id}" }) { item ->
                        TrackerItemCard(
                            item = item,
                            subtitle = listOf(item.genre, item.releaseYearOrAuthor)
                                .filter { it.isNotBlank() }
                                .joinToString(" · "),
                            onClick = { onBookmarkClick(item) },
                            onSetStatus = { onSetStatus(item, it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackerItemCard(
    item: BookmarkEntity,
    subtitle: String,
    onClick: () -> Unit,
    onSetStatus: (BookmarkStatus) -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentGlow = item.categoryEnum.accentColor.copy(alpha = 0.35f),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = KeptTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = item.categoryEnum.accentColor
                        )
                    }
                }
                Icon(
                    imageVector = if (item.statusEnum == BookmarkStatus.DONE) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = item.statusEnum.label,
                    tint = if (item.statusEnum == BookmarkStatus.DONE) KeptSuccess else KeptTextTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BookmarkStatus.entries.forEach { st ->
                    val accent = when (st) {
                        BookmarkStatus.DONE -> KeptSuccess
                        BookmarkStatus.IN_PROGRESS -> KeptWarning
                        BookmarkStatus.TO_TRY -> KeptBlue
                    }
                    FilterChip(
                        selected = item.statusEnum == st,
                        onClick = { onSetStatus(st) },
                        label = { Text(st.label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent.copy(alpha = 0.22f),
                            selectedLabelColor = KeptTextPrimary
                        )
                    )
                }
            }
        }
    }
}
