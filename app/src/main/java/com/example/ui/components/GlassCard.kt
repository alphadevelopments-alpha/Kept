package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.ui.theme.KeptGlassBorder
import com.example.ui.theme.KeptGlassElevated
import com.example.ui.theme.KeptGlassFill

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    borderColor: Color = KeptGlassBorder,
    accentGlow: Color? = null,
    elevated: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val baseFill = if (elevated) KeptGlassElevated else KeptGlassFill
    Surface(
        modifier = modifier
            .clip(shape)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = if (accentGlow != null) {
                        Brush.verticalGradient(
                            colors = listOf(
                                accentGlow.copy(alpha = 0.14f),
                                baseFill,
                                baseFill
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.05f),
                                baseFill
                            )
                        )
                    }
                )
                .padding(0.dp),
            content = content
        )
    }
}

@Composable
fun AmbientObsidianBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.background(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF172554).copy(alpha = 0.30f),
                    Color(0xFF09090B),
                    Color(0xFF09090B)
                ),
                center = androidx.compose.ui.geometry.Offset(x = 220f, y = 80f),
                radius = 950f
            )
        ),
        content = content
    )
}
