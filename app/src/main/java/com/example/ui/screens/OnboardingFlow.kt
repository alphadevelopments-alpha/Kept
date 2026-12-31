package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.KeptBlue
import com.example.ui.theme.KeptBlueGlow
import com.example.ui.theme.KeptObsidian
import com.example.ui.theme.KeptTextPrimary
import com.example.ui.theme.KeptTextSecondary
import com.example.ui.theme.KeptTextTertiary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OnboardingFlow(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPager by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KeptObsidian)
    ) {
        // Shared deep cinematic ambient backdrop
        CinematicBackdrop()

        AnimatedContent(
            targetState = showPager,
            transitionSpec = {
                if (targetState) {
                    (fadeIn(tween(380)) + slideInHorizontally(tween(420, easing = FastOutSlowInEasing)) { it / 5 })
                        .togetherWith(fadeOut(tween(260)) + slideOutHorizontally(tween(320)) { -it / 6 })
                } else {
                    (fadeIn(tween(320)) + slideInHorizontally(tween(380)) { -it / 5 })
                        .togetherWith(fadeOut(tween(240)) + slideOutHorizontally(tween(300)) { it / 6 })
                }
            },
            label = "startup_to_pager"
        ) { inPager ->
            if (!inPager) {
                StartupSplashScreen(
                    onStartClick = { showPager = true }
                )
            } else {
                OnboardingPagerScreen(
                    onBackToStartup = { showPager = false },
                    onEnterApp = onFinished
                )
            }
        }
    }
}

@Composable
private fun CinematicBackdrop() {
    val infinite = rememberInfiniteTransition(label = "backdrop_drift")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(color = Color(0xFF07070A))

        // Primary breathing electric blue spotlight behind center logo
        val primaryCenter = Offset(w * (0.48f + 0.06f * drift), h * (0.36f + 0.04f * drift))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    KeptBlue.copy(alpha = 0.24f + 0.07f * drift),
                    KeptBlue.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = primaryCenter,
                radius = w * 0.88f
            ),
            radius = w * 0.88f,
            center = primaryCenter
        )

        // Subtle deep cyan glow near bottom horizon
        val bottomCenter = Offset(w * (0.65f - 0.14f * drift), h * 0.92f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    KeptBlueGlow.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = bottomCenter,
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = bottomCenter
        )
    }
}

@Composable
private fun StartupSplashScreen(
    onStartClick: () -> Unit
) {
    val titleAlpha = remember { Animatable(0f) }
    val titleOffset = remember { Animatable(24f) }
    val captionAlpha = remember { Animatable(0f) }
    val buttonAlpha = remember { Animatable(0f) }
    val buttonOffset = remember { Animatable(28f) }

    LaunchedEffect(Unit) {
        delay(420)
        launch { titleAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing)) }
        launch { titleOffset.animateTo(0f, spring(stiffness = Spring.StiffnessLow)) }
        delay(220)
        launch { captionAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing)) }
        delay(200)
        launch { buttonAlpha.animateTo(1f, tween(480, easing = FastOutSlowInEasing)) }
        launch { buttonOffset.animateTo(0f, spring(stiffness = Spring.StiffnessLow)) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 28.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 460.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1.1f))

            // Cinematic animated logo at center
            CinematicKeptLogo(size = 164.dp)

            Spacer(modifier = Modifier.height(24.dp))

            // Title below logo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.graphicsLayer {
                    alpha = titleAlpha.value
                    translationY = titleOffset.value
                }
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1.6).sp
                    ),
                    color = KeptTextPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(KeptBlue)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Caption below title
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(captionAlpha.value)
            ) {
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        letterSpacing = 0.2.sp
                    ),
                    color = KeptTextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.app_copyright),
                    style = MaterialTheme.typography.labelSmall,
                    color = KeptTextTertiary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.weight(1.25f))

            // Start button at bottom of startup page
            Button(
                onClick = onStartClick,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KeptBlue,
                    contentColor = KeptTextPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .graphicsLayer {
                        alpha = buttonAlpha.value
                        translationY = buttonOffset.value
                    }
                    .testTag("startup_start_button")
            ) {
                Text(
                    text = "Start",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.3.sp
                    ),
                    color = KeptTextPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Start onboarding",
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun CinematicKeptLogo(
    size: Dp = 160.dp,
    modifier: Modifier = Modifier
) {
    val logoScale = remember { Animatable(0.45f) }
    val logoAlpha = remember { Animatable(0f) }
    val ringScale = remember { Animatable(0.68f) }
    val ringAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { logoAlpha.animateTo(1f, tween(480, easing = FastOutSlowInEasing)) }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        delay(260)
        launch { ringAlpha.animateTo(0.85f, tween(180)) }
        launch { ringScale.animateTo(1.52f, tween(950, easing = FastOutSlowInEasing)) }
        delay(220)
        ringAlpha.animateTo(0f, tween(680))
    }

    val infinite = rememberInfiniteTransition(label = "logo_orbit")
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitAngle"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Layered atmospheric glow, rotating orbital arc, and shockwave ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val center = Offset(w / 2f, this.size.height / 2f)
            val outerR = w * 0.45f

            // Multi-tone cyan / blue / violet pulsing ambient aura matching the ribbon K logo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.34f * glowPulse),
                        KeptBlue.copy(alpha = 0.20f * glowPulse),
                        Color(0xFF8B5CF6).copy(alpha = 0.12f * glowPulse),
                        Color.Transparent
                    ),
                    center = center,
                    radius = w * 0.56f
                ),
                radius = w * 0.56f,
                center = center
            )

            // Rotating orbital arc + orbiting beacon dot
            rotate(degrees = orbitAngle, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.55f to Color.Transparent,
                            0.78f to Color(0xFF8B5CF6).copy(alpha = 0.55f),
                            0.90f to KeptBlue.copy(alpha = 0.78f),
                            1.0f to Color(0xFF67E8F9)
                        ),
                        center = center
                    ),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(center.x - outerR * 0.96f, center.y - outerR * 0.96f),
                    size = Size(outerR * 1.92f, outerR * 1.92f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            val rad = Math.toRadians(orbitAngle.toDouble())
            val beaconOffset = Offset(
                x = center.x + (outerR * 0.96f * cos(rad)).toFloat(),
                y = center.y + (outerR * 0.96f * sin(rad)).toFloat()
            )
            drawCircle(
                color = Color(0xFF67E8F9).copy(alpha = 0.65f),
                radius = 5.5.dp.toPx(),
                center = beaconOffset
            )
            drawCircle(
                color = Color.White,
                radius = 2.dp.toPx(),
                center = beaconOffset
            )

            // One-shot shockwave ring on reveal
            if (ringAlpha.value > 0.01f) {
                drawCircle(
                    color = Color(0xFF67E8F9).copy(alpha = ringAlpha.value * 0.65f),
                    radius = outerR * 0.62f * ringScale.value,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        // Floating transparent glowing ribbon K emblem with no background box
        val innerSize = size * 0.72f
        Image(
            painter = painterResource(id = R.drawable.kept_logo_k),
            contentDescription = "Kept logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(innerSize)
                .graphicsLayer {
                    alpha = logoAlpha.value
                    scaleX = logoScale.value
                    scaleY = logoScale.value
                }
        )
    }
}

@Composable
private fun OnboardingPagerScreen(
    onBackToStartup: () -> Unit,
    onEnterApp: () -> Unit
) {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })
    val scope = rememberCoroutineScope()

    BackHandler {
        if (pagerState.currentPage > 0) {
            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
        } else {
            onBackToStartup()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top minimal header with step counter
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "KEPT",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.4.sp
                ),
                color = KeptTextSecondary
            )
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.06f)
            ) {
                Text(
                    text = "${pagerState.currentPage + 1} / 4",
                    style = MaterialTheme.typography.labelMedium,
                    color = KeptTextPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        // 4 Onboarding Pages (controlled by Next / Start buttons)
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = false,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("onboarding_pager")
        ) { page ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.widthIn(max = 520.dp)) {
                    when (page) {
                        0 -> AboutKeptPage()
                        1 -> PlatformsIntroPage()
                        2 -> CategoriesIntroPage()
                        3 -> WelcomeKeptPage()
                    }
                }
            }
        }

        // Bottom indicators + Start button on 4th page
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(horizontal = 24.dp)
                .padding(top = 8.dp, bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Animated dot indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(4) { index ->
                    val selected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (selected) 26.dp else 8.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "dot_width"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(if (selected) KeptBlue else Color.White.copy(alpha = 0.20f))
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (pagerState.currentPage == 3) {
                Button(
                    onClick = onEnterApp,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KeptBlue,
                        contentColor = KeptTextPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("onboarding_enter_app_button")
                ) {
                    Text(
                        text = "Start",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.3.sp
                        ),
                        color = KeptTextPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Enter Kept",
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Button(
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KeptBlue,
                        contentColor = KeptTextPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("onboarding_next_button")
                ) {
                    Text(
                        text = "Next",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.3.sp
                        ),
                        color = KeptTextPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Next page",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
