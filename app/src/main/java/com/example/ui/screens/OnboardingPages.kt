package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BookmarkCategory
import com.example.data.model.BookmarkPlatform
import com.example.ui.components.GlassCard
import com.example.ui.components.PlatformBrandIcon
import com.example.ui.components.categoryIcon
import com.example.ui.theme.KeptBlue
import com.example.ui.theme.KeptGlassBorder
import com.example.ui.theme.KeptSuccess
import com.example.ui.theme.KeptTextPrimary
import com.example.ui.theme.KeptTextSecondary

@Composable
fun AboutKeptPage() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = KeptBlue.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, KeptBlue.copy(alpha = 0.4f))
        ) {
            Text(
                text = "ABOUT KEPT",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                color = KeptBlue,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Save everything worth keeping.",
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.Bold,
                lineHeight = 36.sp
            ),
            color = KeptTextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Kept turns scattered links, reels, notes, and videos into one clean library you will actually revisit and use.",
            style = MaterialTheme.typography.bodyLarge,
            color = KeptTextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(26.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureHighlightRow(
                icon = Icons.Outlined.Share,
                accent = KeptBlue,
                title = "Save in one tap",
                subtitle = "Share straight from any app or tap + to paste a link and choose where it belongs."
            )
            FeatureHighlightRow(
                icon = Icons.Outlined.AutoAwesome,
                accent = Color(0xFFA78BFA),
                title = "Smart AI sorting",
                subtitle = "Gemini AI reads shared links, notes, and screenshots to pick the right category automatically."
            )
            FeatureHighlightRow(
                icon = Icons.Outlined.Lock,
                accent = KeptSuccess,
                title = "Private & no login",
                subtitle = "Everything stays locally on your device. No account, no passwords, ready right away."
            )
        }
    }
}

@Composable
private fun FeatureHighlightRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.25f),
        accentGlow = accent.copy(alpha = 0.3f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = KeptTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = KeptTextSecondary
                )
            }
        }
    }
}

@Composable
fun PlatformsIntroPage() {
    val platforms = BookmarkPlatform.entries
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = KeptBlue.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, KeptBlue.copy(alpha = 0.4f))
        ) {
            Text(
                text = "${platforms.size} PLATFORMS",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                color = KeptBlue,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Share from 6 platforms.",
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.Bold,
                lineHeight = 36.sp
            ),
            color = KeptTextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Tap Share or Send on any video or post and choose Kept. It automatically detects where it came from.",
            style = MaterialTheme.typography.bodyLarge,
            color = KeptTextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Clean 2-column grid of all 6 supported platforms
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            platforms.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { platform ->
                        GlassCard(
                            modifier = Modifier.weight(1f),
                            accentGlow = platform.accentColor.copy(alpha = 0.35f),
                            borderColor = platform.accentColor.copy(alpha = 0.30f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = platform.accentColor.copy(alpha = 0.16f),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        PlatformBrandIcon(
                                            platform = platform,
                                            size = 22.dp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = platform.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = KeptTextPrimary
                                )
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoriesIntroPage() {
    val builtIn = BookmarkCategory.entries
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = KeptBlue.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, KeptBlue.copy(alpha = 0.4f))
        ) {
            Text(
                text = "SMART CATEGORIES",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                color = KeptBlue,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Every save finds its folder.",
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.Bold,
                lineHeight = 36.sp
            ),
            color = KeptTextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "${builtIn.size} built-in categories ready to go — plus you can create your own custom categories anytime.",
            style = MaterialTheme.typography.bodyLarge,
            color = KeptTextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            builtIn.forEach { cat ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cat.accentColor.copy(alpha = 0.13f),
                    border = BorderStroke(1.dp, cat.accentColor.copy(alpha = 0.36f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = categoryIcon(cat),
                            contentDescription = cat.displayName,
                            tint = cat.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = cat.displayName,
                            style = MaterialTheme.typography.labelLarge,
                            color = KeptTextPrimary
                        )
                    }
                }
            }

            // Highlight custom category support
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = KeptBlue.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, KeptBlue.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Add your own category",
                        tint = KeptBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Add your own",
                        style = MaterialTheme.typography.labelLarge,
                        color = KeptTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun WelcomeKeptPage() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CinematicKeptLogo(size = 138.dp)

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Welcome to Kept",
            style = MaterialTheme.typography.displayMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1).sp
            ),
            color = KeptTextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Your clean personal vault is ready. Share your first video, save a link, and build a library you'll actually enjoy using.",
            style = MaterialTheme.typography.bodyLarge,
            color = KeptTextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("No Sign-In", "AI Ready", "Local-First").forEach { badge ->
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, KeptGlassBorder)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = KeptTextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}
