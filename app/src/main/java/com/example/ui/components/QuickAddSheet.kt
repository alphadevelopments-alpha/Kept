package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.BookmarkCategory
import com.example.data.model.BookmarkPlatform
import com.example.data.model.allCategoryDescriptors
import com.example.ui.theme.KeptBlue
import com.example.ui.theme.KeptError
import com.example.ui.theme.KeptErrorContainer
import com.example.ui.theme.KeptGlassBorder
import com.example.ui.theme.KeptTextPrimary
import com.example.ui.theme.KeptTextSecondary
import com.example.ui.theme.KeptTextTertiary
import com.example.ui.viewmodel.AnalyzeUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickAddSheet(
    analyzeState: AnalyzeUiState,
    onAnalyzeAndSave: (
        url: String,
        note: String,
        imageUri: Uri?,
        platform: BookmarkPlatform,
        categoryKey: String
    ) -> Unit,
    onSaveQuick: (
        url: String,
        title: String,
        note: String,
        platform: BookmarkPlatform,
        categoryKey: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clipboardManager = LocalClipboardManager.current
    val customCategories = LocalCustomCategories.current
    val categoryDescriptors = remember(customCategories) { allCategoryDescriptors(customCategories) }

    var urlInput by remember { mutableStateOf("") }
    var titleInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    var selectedPlatform by remember { mutableStateOf(BookmarkPlatform.YOUTUBE) }
    var platformPickedManually by remember { mutableStateOf(false) }
    var selectedCategoryKey by remember { mutableStateOf(BookmarkCategory.OTHER.name) }

    var useAiMode by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    val isAnalyzing = analyzeState is AnalyzeUiState.Analyzing

    fun handleUrlChange(newValue: String) {
        urlInput = newValue
        if (!platformPickedManually && newValue.isNotBlank()) {
            val detected = BookmarkPlatform.fromUrl(newValue)
            if (detected != BookmarkPlatform.WEB) {
                selectedPlatform = detected
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isAnalyzing) onDismiss() },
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (useAiMode) Icons.Outlined.AutoAwesome else Icons.Outlined.BookmarkAdd,
                        contentDescription = null,
                        tint = KeptBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save to Kept",
                        style = MaterialTheme.typography.headlineSmall,
                        color = KeptTextPrimary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    enabled = !isAnalyzing
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = KeptTextSecondary
                    )
                }
            }

            Text(
                text = if (useAiMode) {
                    "Paste a link or attach a screenshot — Gemini AI extracts details while keeping your chosen platform and category."
                } else {
                    "Paste a link, pick a platform and category, then hit Save."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = KeptTextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedVisibility(visible = isAnalyzing) {
                AiAnalyzingSkeleton()
            }

            AnimatedVisibility(visible = !isAnalyzing) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // 1. Paste Link input
                    Text(
                        text = "Link",
                        style = MaterialTheme.typography.labelLarge,
                        color = KeptTextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { handleUrlChange(it) },
                        placeholder = { Text("Paste link here (YouTube, Instagram, X…)") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Link,
                                contentDescription = null,
                                tint = KeptBlue
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    val pasted = clipboardManager.getText()?.text.orEmpty().trim()
                                    if (pasted.isNotEmpty()) {
                                        handleUrlChange(pasted)
                                    }
                                },
                                modifier = Modifier.testTag("quick_add_paste_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentPaste,
                                    contentDescription = "Paste link from clipboard",
                                    tint = KeptBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = keptTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_add_url_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. Select Platform
                    Text(
                        text = "Select Platform",
                        style = MaterialTheme.typography.labelLarge,
                        color = KeptTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BookmarkPlatform.entries.forEach { platform ->
                            val isSelected = selectedPlatform == platform
                            val accent = platform.accentColor
                            Surface(
                                onClick = {
                                    selectedPlatform = platform
                                    platformPickedManually = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) accent.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.05f),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) accent.copy(alpha = 0.85f) else KeptGlassBorder
                                ),
                                modifier = Modifier.testTag("quick_add_platform_${platform.name}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PlatformBrandIcon(
                                        platform = platform,
                                        size = 18.dp
                                    )
                                    Spacer(modifier = Modifier.width(7.dp))
                                    Text(
                                        text = platform.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (isSelected) KeptTextPrimary else KeptTextSecondary
                                    )
                                    if (isSelected) {
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected",
                                            tint = accent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. Select Category (includes custom categories)
                    Text(
                        text = "Select Category",
                        style = MaterialTheme.typography.labelLarge,
                        color = KeptTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        categoryDescriptors.forEach { desc ->
                            val isSelected = selectedCategoryKey == desc.key
                            val accent = desc.accentColor
                            Surface(
                                onClick = { selectedCategoryKey = desc.key },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) accent.copy(alpha = 0.85f) else KeptGlassBorder
                                ),
                                modifier = Modifier.testTag("quick_add_category_${desc.key}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = descriptorIcon(desc),
                                        contentDescription = null,
                                        tint = if (isSelected) accent else KeptTextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = desc.shortName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (isSelected) KeptTextPrimary else KeptTextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Optional title & note
                    if (!useAiMode) {
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            label = { Text("Title (optional)") },
                            placeholder = { Text("e.g., Quick Pasta Reel") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Title,
                                    contentDescription = null,
                                    tint = KeptTextTertiary
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = keptTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_add_title_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("Note or caption (optional)") },
                        placeholder = { Text("Why you saved this…") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Notes,
                                contentDescription = null,
                                tint = KeptTextTertiary
                            )
                        },
                        minLines = if (useAiMode) 2 else 1,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        colors = keptTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_add_note_input")
                    )

                    if (useAiMode) {
                        Spacer(modifier = Modifier.height(12.dp))
                        if (selectedImageUri != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(16.dp))
                            ) {
                                AsyncImage(
                                    model = selectedImageUri,
                                    contentDescription = "Attached screenshot preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.matchParentSize()
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(0xBB09090B),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                ) {
                                    IconButton(
                                        onClick = { selectedImageUri = null }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Remove image",
                                            tint = KeptTextPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                border = BorderStroke(1.dp, KeptGlassBorder),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = KeptTextPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("quick_add_attach_photo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = KeptBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Attach Screenshot or Photo")
                            }
                        }
                    }

                    if (analyzeState is AnalyzeUiState.Error) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = KeptErrorContainer,
                            border = BorderStroke(1.dp, KeptError.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = KeptError,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = analyzeState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KeptTextPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    val selectedCatName = categoryDescriptors
                        .firstOrNull { it.key == selectedCategoryKey }?.shortName ?: "Other"

                    Button(
                        onClick = {
                            if (useAiMode) {
                                onAnalyzeAndSave(
                                    urlInput,
                                    noteInput,
                                    selectedImageUri,
                                    selectedPlatform,
                                    selectedCategoryKey
                                )
                            } else {
                                onSaveQuick(
                                    urlInput,
                                    titleInput,
                                    noteInput,
                                    selectedPlatform,
                                    selectedCategoryKey
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KeptBlue,
                            contentColor = KeptTextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("quick_add_submit_button")
                    ) {
                        Icon(
                            imageVector = if (useAiMode) Icons.Outlined.AutoAwesome else Icons.Outlined.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (useAiMode) {
                                stringResource(R.string.action_analyze_and_save)
                            } else {
                                "Save to ${selectedPlatform.displayName} · $selectedCatName"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        TextButton(
                            onClick = { useAiMode = !useAiMode },
                            modifier = Modifier.testTag("quick_add_toggle_ai_button")
                        ) {
                            Text(
                                text = if (useAiMode) {
                                    "Back to quick save"
                                } else {
                                    "Or attach screenshot & analyze with AI"
                                },
                                style = MaterialTheme.typography.labelMedium,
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
private fun AiAnalyzingSkeleton() {
    val transition = rememberInfiniteTransition(label = "ai_shimmer")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        borderColor = KeptBlue.copy(alpha = 0.45f),
        accentGlow = KeptBlue
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    color = KeptBlue,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.ai_analyzing_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = KeptTextPrimary
                    )
                    Text(
                        text = stringResource(R.string.ai_analyzing_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = KeptTextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(16.dp)
                    .alpha(pulse)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.14f))
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .alpha(pulse)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.10f))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(12.dp)
                    .alpha(pulse)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.10f))
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(22.dp)
                            .alpha(pulse)
                            .clip(RoundedCornerShape(999.dp))
                            .background(KeptBlue.copy(alpha = 0.25f))
                    )
                }
            }
        }
    }
}

@Composable
fun keptTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = KeptBlue,
    unfocusedBorderColor = KeptGlassBorder,
    focusedTextColor = KeptTextPrimary,
    unfocusedTextColor = KeptTextPrimary,
    focusedLabelColor = KeptBlue,
    unfocusedLabelColor = KeptTextSecondary,
    cursorColor = KeptBlue,
    focusedContainerColor = Color(0xFF181820),
    unfocusedContainerColor = Color(0xFF16161C)
)
