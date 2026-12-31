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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.components.KeptLogoMark
import com.example.ui.theme.KeptBlue
import com.example.ui.theme.KeptDivider
import com.example.ui.theme.KeptError
import com.example.ui.theme.KeptGlassBorder
import com.example.ui.theme.KeptTextPrimary
import com.example.ui.theme.KeptTextSecondary
import com.example.ui.theme.KeptTextTertiary
import com.example.ui.viewmodel.KeptUiState

@Composable
fun SettingsScreen(
    uiState: KeptUiState,
    onBack: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onClearAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var showClearAllDialog by remember { mutableStateOf(false) }

    if (showClearAllDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            containerColor = Color(0xFF181820),
            title = { Text("Clear all local data?", color = KeptTextPrimary) },
            text = {
                Text(
                    "This permanently deletes every saved bookmark, screenshot, meal plan, and grocery item stored on this device.",
                    color = KeptTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearAllDialog = false
                        onClearAllData()
                    },
                    modifier = Modifier.testTag("settings_confirm_clear_all")
                ) {
                    Text(stringResource(R.string.action_clear_all), color = KeptError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllDialog = false }) {
                    Text(stringResource(R.string.action_cancel), color = KeptTextSecondary)
                }
            }
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = KeptTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = KeptTextPrimary
                    )
                }
            }

            // Library summary stats pill
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = KeptGlassBorder
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SummaryStat(count = uiState.bookmarks.size, label = "Saved")
                        SummaryStat(count = uiState.customCategories.size, label = "Custom")
                        SummaryStat(
                            count = uiState.platformCounts.values.count { it > 0 },
                            label = "Platforms"
                        )
                    }
                }
            }

            // Local Storage & Backup Management
            item {
                Text(
                    text = stringResource(R.string.label_data_management),
                    style = MaterialTheme.typography.titleMedium,
                    color = KeptTextPrimary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsActionRow(
                            icon = Icons.Outlined.Download,
                            title = stringResource(R.string.action_export_json),
                            subtitle = "Save bookmarks, custom categories, and settings to a JSON file",
                            accent = KeptBlue,
                            onClick = onExportJson,
                            testTag = "settings_export_button"
                        )
                        HorizontalDivider(color = KeptDivider)
                        SettingsActionRow(
                            icon = Icons.Outlined.Upload,
                            title = stringResource(R.string.action_import_json),
                            subtitle = "Restore items from a previous Kept JSON backup",
                            accent = KeptBlue,
                            onClick = onImportJson,
                            testTag = "settings_import_button"
                        )
                        HorizontalDivider(color = KeptDivider)
                        SettingsActionRow(
                            icon = Icons.Outlined.DeleteForever,
                            title = stringResource(R.string.action_clear_all),
                            subtitle = "Erase all saved items stored on this device",
                            accent = KeptError,
                            onClick = { showClearAllDialog = true },
                            testTag = "settings_clear_all_button"
                        )
                    }
                }
            }

            // About Kept & Copyright Card
            item {
                Text(
                    text = stringResource(R.string.label_about),
                    style = MaterialTheme.typography.titleMedium,
                    color = KeptTextPrimary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = KeptGlassBorder
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        KeptLogoMark(size = 40.dp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Kept — ${stringResource(R.string.app_tagline)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = KeptTextPrimary
                            )
                            Text(
                                text = stringResource(R.string.app_credit),
                                style = MaterialTheme.typography.bodySmall,
                                color = KeptBlue
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Local-first storage · No sign-in required · Powered by Gemini AI",
                                style = MaterialTheme.typography.labelSmall,
                                color = KeptTextTertiary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.app_copyright),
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

@Composable
private fun SummaryStat(
    count: Int,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$count",
            style = MaterialTheme.typography.headlineMedium,
            color = KeptTextPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = KeptTextSecondary
        )
    }
}

@Composable
internal fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = KeptTextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = KeptTextSecondary
                )
            }
        }
    }
}
