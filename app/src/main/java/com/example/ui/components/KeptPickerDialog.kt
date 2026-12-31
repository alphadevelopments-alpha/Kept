package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.BookmarkCategory
import com.example.data.model.BookmarkEntity
import com.example.ui.theme.KeptBlue
import com.example.ui.theme.KeptGlassBorder
import com.example.ui.theme.KeptObsidian
import com.example.ui.theme.KeptTextPrimary
import com.example.ui.theme.KeptTextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KeptPickerDialog(
    selectedMood: BookmarkCategory?,
    pickedBookmark: BookmarkEntity?,
    onSelectMood: (BookmarkCategory?) -> Unit,
    onPickAnother: () -> Unit,
    onViewDetails: (BookmarkEntity) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xF0121218),
            border = BorderStroke(1.dp, KeptGlassBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = KeptBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_let_kept_pick),
                            style = MaterialTheme.typography.headlineSmall,
                            color = KeptTextPrimary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = KeptTextSecondary
                        )
                    }
                }

                Text(
                    text = "Pick a mood and stop scrolling through old saves.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KeptTextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedMood == null,
                        onClick = { onSelectMood(null) },
                        label = { Text("Surprise me") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = KeptBlue.copy(alpha = 0.24f),
                            selectedLabelColor = KeptTextPrimary
                        )
                    )
                    BookmarkCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedMood == cat,
                            onClick = { onSelectMood(cat) },
                            label = { Text(cat.moodLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = cat.accentColor.copy(alpha = 0.24f),
                                selectedLabelColor = KeptTextPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                AnimatedContent(
                    targetState = pickedBookmark,
                    transitionSpec = {
                        (fadeIn(spring()) + scaleIn(initialScale = 0.94f)) togetherWith fadeOut()
                    },
                    label = "picked_item_reveal"
                ) { item ->
                    if (item == null) {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            elevated = false
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Casino,
                                    contentDescription = null,
                                    tint = KeptTextSecondary,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "No saves match this mood yet.",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = KeptTextPrimary
                                )
                                Text(
                                    text = "Try \"Surprise me\" or save something new.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KeptTextSecondary
                                )
                            }
                        }
                    } else {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = item.categoryEnum.accentColor.copy(alpha = 0.45f),
                            accentGlow = item.categoryEnum.accentColor
                        ) {
                            Column {
                                BookmarkImageView(
                                    imageRef = item.imageRef,
                                    category = item.categoryEnum,
                                    contentDescription = item.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                                )
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = item.categoryEnum.displayName.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = item.categoryEnum.accentColor
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = KeptTextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.summary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = KeptTextSecondary,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onPickAnother,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("picker_reroll_button"),
                        border = BorderStroke(1.dp, KeptGlassBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = KeptTextPrimary)
                    ) {
                        Text(stringResource(R.string.action_pick_another))
                    }
                    Button(
                        onClick = { pickedBookmark?.let(onViewDetails) },
                        enabled = pickedBookmark != null,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("picker_view_details_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KeptBlue,
                            contentColor = KeptObsidian
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.action_view_details),
                            color = KeptTextPrimary
                        )
                    }
                }
            }
        }
    }
}
