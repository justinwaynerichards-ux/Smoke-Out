package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BlacklightCyan
import com.example.ui.theme.BlacklightMagenta
import com.example.ui.theme.ComicInkBlack
import com.example.ui.theme.ComicShadowInk
import com.example.ui.theme.ComicYellow
import com.example.ui.theme.EmberBright
import com.example.ui.theme.NeonLime
import com.example.ui.theme.UvBlacklightBg
import com.example.ui.theme.UvDeepIndigo
import com.example.ui.theme.UvVelvetSurface
import com.example.ui.theme.UvVioletBorder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated Psychedelic Blacklight UV & drifting smoke/sparks backdrop behind all Lounge menus.
 */
@Composable
fun BlacklightAmbientBackdrop(
    modifier: Modifier = Modifier,
    accentPrimary: Color = BlacklightMagenta,
    accentSecondary: Color = BlacklightCyan
) {
    val infinite = rememberInfiniteTransition(label = "blacklightBackdrop")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "smokeDrift"
    )
    val sparkCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkCycle"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                listOf(UvBlacklightBg, UvDeepIndigo, UvVelvetSurface, UvBlacklightBg)
            )
        )

        drawCircle(
            brush = Brush.radialGradient(
                listOf(accentPrimary.copy(alpha = 0.22f), Color.Transparent)
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.12f, h * 0.10f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(accentSecondary.copy(alpha = 0.16f), Color.Transparent)
            ),
            radius = w * 0.58f,
            center = Offset(w * 0.90f, h * 0.48f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(NeonLime.copy(alpha = 0.10f), Color.Transparent)
            ),
            radius = w * 0.52f,
            center = Offset(w * 0.25f, h * 0.88f)
        )

        val dotStep = 22.dp.toPx()
        var row = 0
        var y = 14.dp.toPx()
        while (y < h * 0.26f) {
            val offsetX = if (row % 2 == 0) 0f else dotStep * 0.5f
            var x = offsetX + 10.dp.toPx()
            val alpha = (0.11f * (1f - y / (h * 0.26f))).coerceAtLeast(0.01f)
            while (x < w) {
                drawCircle(
                    color = UvVioletBorder.copy(alpha = alpha),
                    radius = 2.2.dp.toPx(),
                    center = Offset(x, y)
                )
                x += dotStep
            }
            y += dotStep * 0.85f
            row++
        }

        val twoPi = (PI * 2.0).toFloat()
        for (band in 0 until 4) {
            val baseX = w * (0.16f + band * 0.23f)
            val phaseOffset = band * 1.4f + drift * twoPi
            val waveAmp = w * (0.06f + band * 0.014f)
            val path = Path().apply {
                moveTo(baseX + sin(phaseOffset) * waveAmp, h * 1.06f)
                cubicTo(
                    baseX - cos(phaseOffset + 0.8f) * waveAmp * 1.4f,
                    h * 0.72f,
                    baseX + sin(phaseOffset + 1.9f) * waveAmp * 1.5f,
                    h * 0.38f,
                    baseX + cos(phaseOffset + 3.1f) * waveAmp,
                    -h * 0.06f
                )
            }
            val ribbonColor = when (band % 3) {
                0 -> NeonLime.copy(alpha = 0.09f)
                1 -> BlacklightCyan.copy(alpha = 0.09f)
                else -> BlacklightMagenta.copy(alpha = 0.08f)
            }
            drawPath(
                path = path,
                color = ribbonColor,
                style = Stroke(width = (18 + band * 5).dp.toPx(), cap = StrokeCap.Round)
            )
        }

        for (i in 0 until 16) {
            val seed = (i * 0.6180339f) % 1f
            val progress = (sparkCycle + seed) % 1f
            val sparkY = h * (1.02f - progress * 1.08f)
            val sway = sin((progress * twoPi) + i) * 14.dp.toPx()
            val sparkX = w * (0.08f + ((i * 19) % 85) / 100f) + sway
            val alpha = sin(progress * PI.toFloat()).coerceIn(0f, 1f) * 0.72f
            val sparkColor = when (i % 4) {
                0 -> ComicYellow
                1 -> NeonLime
                2 -> BlacklightCyan
                else -> EmberBright
            }
            val r = (2.0f + (i % 3) * 1.1f).dp.toPx()
            drawCircle(
                color = sparkColor.copy(alpha = alpha * 0.30f),
                radius = r * 2.5f,
                center = Offset(sparkX, sparkY)
            )
            drawCircle(
                color = sparkColor.copy(alpha = alpha),
                radius = r,
                center = Offset(sparkX, sparkY)
            )
        }
    }
}

/**
 * Tactile retro comic panel container with hard comic-ink drop shadow, border, and spring bounce.
 */
@Composable
fun ComicPanelCard(
    modifier: Modifier = Modifier,
    containerColor: Color = UvVelvetSurface,
    borderColor: Color = UvVioletBorder,
    shadowColor: Color = ComicShadowInk,
    cornerRadius: Dp = 18.dp,
    borderWidth: Dp = 2.dp,
    shadowOffset: Dp = 4.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "comicPanelScale"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .clip(shape)
                .background(shadowColor)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(containerColor)
                .border(borderWidth, borderColor, shape)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = onClick
                        )
                    } else {
                        Modifier
                    }
                ),
            content = content
        )
    }
}

/**
 * Animated diagonal holographic sheen overlay for featured banners, packs, and rare tiles.
 */
@Composable
fun HoloShimmerOverlay(
    modifier: Modifier = Modifier,
    tint: Color = BlacklightCyan,
    alpha: Float = 0.20f
) {
    val infinite = rememberInfiniteTransition(label = "holoOverlay")
    val shift by infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "holoSweep"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val xStart = w * shift
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    tint.copy(alpha = alpha * 0.7f),
                    Color.White.copy(alpha = alpha),
                    BlacklightMagenta.copy(alpha = alpha * 0.6f),
                    Color.Transparent
                ),
                start = Offset(xStart - w * 0.25f, 0f),
                end = Offset(xStart + w * 0.35f, h)
            )
        )
    }
}

/**
 * Angled retro comic badge pill with crisp comic ink border.
 */
@Composable
fun ComicStarburstBadge(
    text: String,
    containerColor: Color = ComicYellow,
    contentColor: Color = ComicInkBlack,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .border(1.5.dp, ComicInkBlack, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}
