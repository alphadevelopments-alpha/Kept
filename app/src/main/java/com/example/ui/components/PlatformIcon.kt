package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.BookmarkPlatform

@Composable
fun PlatformBrandIcon(
    platform: BookmarkPlatform,
    tint: Color = platform.accentColor,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    when (platform) {
        BookmarkPlatform.YOUTUBE -> {
            Canvas(modifier = modifier.size(size)) {
                val w = this.size.width
                val h = this.size.height
                val rectTop = h * 0.18f
                val rectHeight = h * 0.64f
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.06f, rectTop),
                    size = Size(w * 0.88f, rectHeight),
                    cornerRadius = CornerRadius(w * 0.2f, w * 0.2f)
                )
                val play = Path().apply {
                    moveTo(w * 0.41f, h * 0.35f)
                    lineTo(w * 0.41f, h * 0.65f)
                    lineTo(w * 0.67f, h * 0.50f)
                    close()
                }
                drawPath(path = play, color = Color(0xFF09090B))
            }
        }

        BookmarkPlatform.X -> {
            Canvas(modifier = modifier.size(size)) {
                val w = this.size.width
                val h = this.size.height
                val leftStroke = Path().apply {
                    moveTo(w * 0.16f, h * 0.14f)
                    lineTo(w * 0.34f, h * 0.14f)
                    lineTo(w * 0.84f, h * 0.86f)
                    lineTo(w * 0.66f, h * 0.86f)
                    close()
                }
                drawPath(path = leftStroke, color = tint)
                drawLine(
                    color = tint,
                    start = Offset(w * 0.82f, h * 0.16f),
                    end = Offset(w * 0.18f, h * 0.84f),
                    strokeWidth = w * 0.105f,
                    cap = StrokeCap.Butt
                )
            }
        }

        BookmarkPlatform.INSTAGRAM -> {
            Canvas(modifier = modifier.size(size)) {
                val w = this.size.width
                val h = this.size.height
                val stroke = w * 0.095f
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.13f, h * 0.13f),
                    size = Size(w * 0.74f, h * 0.74f),
                    cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
                    style = Stroke(width = stroke)
                )
                drawCircle(
                    color = tint,
                    radius = w * 0.185f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = Stroke(width = stroke)
                )
                drawCircle(
                    color = tint,
                    radius = w * 0.055f,
                    center = Offset(w * 0.70f, h * 0.30f)
                )
            }
        }

        BookmarkPlatform.FACEBOOK -> {
            Canvas(modifier = modifier.size(size)) {
                val w = this.size.width
                val h = this.size.height
                drawCircle(
                    color = tint,
                    radius = w * 0.44f,
                    center = Offset(w * 0.50f, h * 0.50f)
                )
                val fStem = Path().apply {
                    moveTo(w * 0.52f, h * 0.90f)
                    lineTo(w * 0.52f, h * 0.39f)
                    quadraticTo(w * 0.52f, h * 0.27f, w * 0.65f, h * 0.27f)
                    lineTo(w * 0.70f, h * 0.27f)
                }
                drawPath(
                    path = fStem,
                    color = Color.White,
                    style = Stroke(
                        width = w * 0.125f,
                        cap = StrokeCap.Butt,
                        join = StrokeJoin.Round
                    )
                )
                drawLine(
                    color = Color.White,
                    start = Offset(w * 0.36f, h * 0.52f),
                    end = Offset(w * 0.68f, h * 0.52f),
                    strokeWidth = w * 0.115f,
                    cap = StrokeCap.Butt
                )
            }
        }

        BookmarkPlatform.TIKTOK -> {
            Canvas(modifier = modifier.size(size)) {
                val w = this.size.width
                val h = this.size.height
                val stroke = w * 0.115f
                drawCircle(
                    color = tint,
                    radius = w * 0.18f,
                    center = Offset(w * 0.37f, h * 0.70f),
                    style = Stroke(width = stroke)
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.54f, h * 0.70f),
                    end = Offset(w * 0.54f, h * 0.18f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                val flag = Path().apply {
                    moveTo(w * 0.54f, h * 0.20f)
                    quadraticTo(w * 0.60f, h * 0.36f, w * 0.78f, h * 0.37f)
                }
                drawPath(
                    path = flag,
                    color = tint,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }

        BookmarkPlatform.WEB -> {
            Icon(
                imageVector = Icons.Outlined.Language,
                contentDescription = platform.displayName,
                tint = tint,
                modifier = modifier.size(size)
            )
        }
    }
}
