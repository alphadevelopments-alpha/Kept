package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CategoryDescriptor
import com.example.data.model.CustomCategory
import com.example.ui.theme.KeptBlue
import com.example.ui.theme.KeptGlassBorder
import com.example.ui.theme.KeptTextPrimary
import com.example.ui.theme.KeptTextSecondary

val LocalCustomCategories = compositionLocalOf<List<CustomCategory>> { emptyList() }

val customCategoryIcons: List<Pair<String, ImageVector>> = listOf(
    "star" to Icons.Outlined.StarOutline,
    "music" to Icons.Outlined.MusicNote,
    "code" to Icons.Outlined.Code,
    "camera" to Icons.Outlined.CameraAlt,
    "palette" to Icons.Outlined.Palette,
    "games" to Icons.Outlined.SportsEsports,
    "heart" to Icons.Outlined.FavoriteBorder,
    "bolt" to Icons.Outlined.Bolt,
    "work" to Icons.Outlined.WorkOutline,
    "home" to Icons.Outlined.Home,
    "pets" to Icons.Outlined.Pets,
    "coffee" to Icons.Outlined.Coffee
)

val customCategoryColors: List<Long> = listOf(
    0xFF3B82F6L, // Electric Blue
    0xFF4ADE80L, // Fresh Emerald
    0xFF2DD4BFL, // Teal
    0xFFA78BFAL, // Violet
    0xFFF472B6L, // Rose
    0xFFFB923CL, // Warm Amber
    0xFF38BDF8L, // Sky Glow
    0xFFFBBF24L  // Gold
)

fun customIconForKey(key: String?): ImageVector =
    customCategoryIcons.firstOrNull { it.first == key }?.second ?: Icons.Outlined.StarOutline

fun descriptorIcon(descriptor: CategoryDescriptor): ImageVector =
    descriptor.builtIn?.let { categoryIcon(it) } ?: customIconForKey(descriptor.iconKey)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCategoryDialog(
    onCreate: (name: String, colorHex: Long, iconKey: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedColor by remember { mutableLongStateOf(customCategoryColors.first()) }
    var selectedIcon by remember { mutableStateOf(customCategoryIcons.first().first) }
    val previewColor = Color(selectedColor)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xF5121218),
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
                    Text(
                        text = "Add your own category",
                        style = MaterialTheme.typography.headlineSmall,
                        color = KeptTextPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = KeptTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Live preview card chip
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = previewColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, previewColor.copy(alpha = 0.42f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = previewColor.copy(alpha = 0.22f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = customIconForKey(selectedIcon),
                                    contentDescription = null,
                                    tint = previewColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = name.trim().ifBlank { "Your Category" },
                            style = MaterialTheme.typography.titleMedium,
                            color = KeptTextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 28) name = it },
                    label = { Text("Category name") },
                    placeholder = { Text("e.g., Gaming, Music, Coding, Coffee") },
                    singleLine = true,
                    colors = keptTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_category_name_input")
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Icon",
                    style = MaterialTheme.typography.labelMedium,
                    color = KeptTextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    customCategoryIcons.forEach { (key, icon) ->
                        val isSelected = selectedIcon == key
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) previewColor.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.05f),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) previewColor else KeptGlassBorder
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedIcon = key }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = key,
                                    tint = if (isSelected) previewColor else KeptTextSecondary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Color",
                    style = MaterialTheme.typography.labelMedium,
                    color = KeptTextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    customCategoryColors.forEach { hex ->
                        val color = Color(hex)
                        val isSelected = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(color)
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "Selected color",
                                    tint = Color(0xFF09090B),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, KeptGlassBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = KeptTextPrimary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val trimmed = name.trim()
                            if (trimmed.isNotEmpty()) {
                                onCreate(trimmed, selectedColor, selectedIcon)
                            }
                        },
                        enabled = name.trim().isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = KeptBlue),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_category_create_button")
                    ) {
                        Text("Create", color = KeptTextPrimary)
                    }
                }
            }
        }
    }
}
