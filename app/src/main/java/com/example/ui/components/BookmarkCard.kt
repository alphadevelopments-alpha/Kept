package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.data.model.BookmarkCategory
import com.example.data.model.BookmarkEntity
import com.example.data.model.BookmarkPlatform
import com.example.data.model.BookmarkStatus
import com.example.data.model.resolveCategoryDescriptor
import com.example.ui.theme.KeptBlue
import com.example.ui.theme.KeptError
import com.example.ui.theme.KeptSuccess
import com.example.ui.theme.KeptSuccessContainer
import com.example.ui.theme.KeptTextPrimary
import com.example.ui.theme.KeptTextSecondary
import com.example.ui.theme.KeptTextTertiary
import com.example.ui.theme.KeptWarning
import com.example.ui.theme.KeptWarningContainer
import java.io.File

fun categoryIcon(category: BookmarkCategory): ImageVector = when (category) {
    BookmarkCategory.RECIPES -> Icons.Outlined.RestaurantMenu
    BookmarkCategory.MOVIES_SHOWS -> Icons.Outlined.Movie
    BookmarkCategory.TRAVEL_PLACES -> Icons.Outlined.FlightTakeoff
    BookmarkCategory.BOOKS -> Icons.Outlined.MenuBook
    BookmarkCategory.SHOPPING -> Icons.Outlined.ShoppingBag
    BookmarkCategory.FITNESS -> Icons.Outlined.FitnessCenter
    BookmarkCategory.TECH -> Icons.Outlined.Memory
    BookmarkCategory.FASHION -> Icons.Outlined.Checkroom
    BookmarkCategory.OTHER -> Icons.Outlined.Layers
}

@Composable
fun BookmarkImageView(
    imageRef: String,
    category: BookmarkCategory,
    contentDescription: String,
    modifier: Modifier = Modifier,
    platform: BookmarkPlatform? = null,
    sourceUrl: String = ""
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current

    val modelData: Any? = remember(imageRef) {
        when {
            imageRef.startsWith("drawable:") -> {
                val resName = imageRef.removePrefix("drawable:")
                val resId = context.resources.getIdentifier(resName, "drawable", context.packageName)
                if (resId != 0) resId else null
            }
            imageRef.startsWith("file:") -> {
                val f = File(imageRef.removePrefix("file:"))
                if (f.exists()) f else null
            }
            imageRef.startsWith("http://", ignoreCase = true) ||
                imageRef.startsWith("https://", ignoreCase = true) -> imageRef
            else -> null
        }
    }

    if (modelData != null) {
        val previewPainter = if (isPreview && modelData is Int) {
            painterResource(modelData)
        } else {
            null
        }
        SubcomposeAsyncImage(
            model = modelData,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
            loading = {
                MinimalCoverPlaceholder(
                    platform = platform,
                    sourceUrl = sourceUrl,
                    isLoading = true,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize()
                )
            },
            error = {
                if (previewPainter != null) {
                    androidx.compose.foundation.Image(
                        painter = previewPainter,
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    MinimalCoverPlaceholder(
                        platform = platform,
                        sourceUrl = sourceUrl,
                        isLoading = false,
                        contentDescription = contentDescription,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        )
    } else {
        MinimalCoverPlaceholder(
            platform = platform,
            sourceUrl = sourceUrl,
            isLoading = false,
            contentDescription = contentDescription,
            modifier = modifier
        )
    }
}

@Composable
private fun MinimalCoverPlaceholder(
    platform: BookmarkPlatform?,
    sourceUrl: String,
    isLoading: Boolean,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val resolvedPlatform = platform ?: if (sourceUrl.isNotBlank()) BookmarkPlatform.fromUrl(sourceUrl) else null
    val hostLabel = remember(sourceUrl) {
        if (sourceUrl.isBlank()) ""
        else runCatching {
            val normalized = if (sourceUrl.startsWith("http")) sourceUrl else "https://$sourceUrl"
            android.net.Uri.parse(normalized).host?.removePrefix("www.").orEmpty()
        }.getOrDefault("")
    }

    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF14151C),
                    Color(0xFF0E0F14),
                    Color(0xFF09090D)
                )
            )
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (resolvedPlatform != null) {
                PlatformBrandIcon(
                    platform = resolvedPlatform,
                    size = 28.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.Link,
                    contentDescription = contentDescription,
                    tint = KeptTextTertiary,
                    modifier = Modifier.size(28.dp)
                )
            }
            if (!isLoading && hostLabel.isNotBlank()) {
                Text(
                    text = hostLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = KeptTextTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookmarkCard(
    bookmark: BookmarkEntity,
    onClick: () -> Unit,
    onCycleStatus: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customCategories = LocalCustomCategories.current
    val descriptor = remember(bookmark.category, customCategories) {
        resolveCategoryDescriptor(bookmark.category, customCategories)
    }
    val category = bookmark.categoryEnum
    val status = bookmark.statusEnum
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = Color(0xFF181820),
            title = { Text("Delete saved item?", color = KeptTextPrimary) },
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
                    modifier = Modifier.testTag("bookmark_confirm_delete_btn_${bookmark.id}")
                ) {
                    Text("Delete", color = KeptError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = KeptTextSecondary)
                }
            }
        )
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bookmark_card_${bookmark.id}"),
        onClick = onClick,
        accentGlow = descriptor.accentColor.copy(alpha = 0.45f)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Hero thumbnail with floating category badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            ) {
                BookmarkImageView(
                    imageRef = bookmark.imageRef,
                    category = category,
                    contentDescription = bookmark.title,
                    platform = bookmark.platformEnum,
                    sourceUrl = bookmark.sourceUrl,
                    modifier = Modifier.fillMaxSize()
                )
                // Soft bottom scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    Color(0xCC09090B)
                                )
                            )
                        )
                )

                // Category & Platform badges
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xBB09090B),
                        border = BorderStroke(1.dp, descriptor.accentColor.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = descriptorIcon(descriptor),
                                contentDescription = null,
                                tint = descriptor.accentColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = descriptor.shortName,
                                style = MaterialTheme.typography.labelMedium,
                                color = KeptTextPrimary
                            )
                        }
                    }

                    val platform = bookmark.platformEnum
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xBB09090B),
                        border = BorderStroke(1.dp, platform.accentColor.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PlatformBrandIcon(
                                platform = platform,
                                size = 13.dp
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = platform.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = KeptTextPrimary
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = bookmark.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = KeptTextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onCycleStatus,
                            modifier = Modifier.testTag("bookmark_status_btn_${bookmark.id}")
                        ) {
                            Icon(
                                imageVector = when (status) {
                                    BookmarkStatus.DONE -> Icons.Rounded.CheckCircle
                                    BookmarkStatus.IN_PROGRESS -> Icons.Rounded.Schedule
                                    BookmarkStatus.TO_TRY -> Icons.Outlined.CheckCircle
                                },
                                contentDescription = "Cycle status (${status.label})",
                                tint = when (status) {
                                    BookmarkStatus.DONE -> KeptSuccess
                                    BookmarkStatus.IN_PROGRESS -> KeptWarning
                                    BookmarkStatus.TO_TRY -> KeptTextTertiary
                                },
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.testTag("bookmark_delete_btn_${bookmark.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete ${bookmark.title}",
                                tint = KeptError.copy(alpha = 0.85f),
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = bookmark.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = KeptTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Contextual quick meta line
                val metaHint = when (category) {
                    BookmarkCategory.RECIPES -> bookmark.prepTime.takeIf { it.isNotBlank() }?.let { "Prep: $it" }
                        ?: if (bookmark.ingredients.isNotEmpty()) "${bookmark.ingredients.size} ingredients" else null
                    BookmarkCategory.TRAVEL_PLACES -> bookmark.location.takeIf { it.isNotBlank() }
                    BookmarkCategory.MOVIES_SHOWS, BookmarkCategory.BOOKS -> listOf(
                        bookmark.genre,
                        bookmark.releaseYearOrAuthor
                    ).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { null }
                    BookmarkCategory.SHOPPING -> listOf(
                        bookmark.brand,
                        bookmark.estimatedPrice
                    ).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { null }
                    BookmarkCategory.FITNESS, BookmarkCategory.TECH, BookmarkCategory.FASHION, BookmarkCategory.OTHER -> null
                }

                if (metaHint != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = metaHint,
                        style = MaterialTheme.typography.labelMedium,
                        color = category.accentColor
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        bookmark.tags.take(3).forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.06f)
                            ) {
                                Text(
                                    text = "#$tag",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KeptTextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    val (pillBg, pillFg) = when (status) {
                        BookmarkStatus.DONE -> KeptSuccessContainer to KeptSuccess
                        BookmarkStatus.IN_PROGRESS -> KeptWarningContainer to KeptWarning
                        BookmarkStatus.TO_TRY -> KeptBlue.copy(alpha = 0.14f) to KeptBlue
                    }
                    Surface(
                        shape = CircleShape,
                        color = pillBg
                    ) {
                        Text(
                            text = status.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = pillFg,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
