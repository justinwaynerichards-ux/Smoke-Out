package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AshGray
import com.example.ui.theme.BorosilicateEdge
import com.example.ui.theme.BumperOrange
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.GlassDropShadow
import com.example.ui.theme.GlassShardTint
import com.example.ui.theme.SmokeSoftWisp
import com.example.ui.theme.VelvetCardSlate
import com.example.ui.theme.WindCyanBright
import com.example.ui.theme.WindCyanLight
import com.example.ui.theme.WindGustWhite

/**
 * Refractive borosilicate Break Glass shatter animation: radial fracture lines,
 * tumbling crystalline glass shards with specular highlights, and a velvet Shattered badge.
 */
@Composable
fun GlassShatterOverlay(
    shatterNonce: Long?,
    modifier: Modifier = Modifier
) {
    var activeNonce by remember { mutableStateOf<Long?>(null) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(shatterNonce) {
        if (shatterNonce != null && shatterNonce > 0L) {
            activeNonce = shatterNonce
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(durationMillis = 1150))
            activeNonce = null
        }
    }

    if (activeNonce == null) return
    val p = progress.value

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.48f
            val alpha = (1f - p * 0.85f).coerceIn(0f, 1f)

            if (p < 0.7f) {
                val webAlpha = (1f - p / 0.7f).coerceIn(0f, 1f)
                val rays = listOf(0f, 38f, 82f, 130f, 185f, 228f, 275f, 322f)
                rays.forEach { deg ->
                    val rad = Math.toRadians(deg.toDouble())
                    val reach = (size.minDimension * 0.48f) * (0.35f + p * 1.15f)
                    val endX = cx + kotlin.math.cos(rad).toFloat() * reach
                    val endY = cy + kotlin.math.sin(rad).toFloat() * reach
                    drawLine(
                        color = GlassDropShadow.copy(alpha = webAlpha * 0.75f),
                        start = Offset(cx, cy),
                        end = Offset(endX, endY),
                        strokeWidth = 3.6f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White.copy(alpha = webAlpha * 0.92f),
                        start = Offset(cx, cy),
                        end = Offset(endX, endY),
                        strokeWidth = 1.8f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Tumbling borosilicate shards
            for (i in 0 until 14) {
                val angleDeg = (i * 27 + 12) % 360
                val rad = Math.toRadians(angleDeg.toDouble())
                val speed = 0.25f + (i % 4) * 0.14f
                val dist = size.minDimension * speed * (p * 1.8f)
                val gravity = p * p * size.height * 0.58f
                val sx = cx + kotlin.math.cos(rad).toFloat() * dist
                val sy = cy + kotlin.math.sin(rad).toFloat() * dist + gravity
                val shardSize = 6.5.dp.toPx() + (i % 3) * 2.2.dp.toPx()

                rotate(degrees = p * (150f + i * 38f), pivot = Offset(sx, sy)) {
                    val path = Path().apply {
                        moveTo(sx, sy - shardSize)
                        lineTo(sx + shardSize * 0.7f, sy + shardSize * 0.35f)
                        lineTo(sx - shardSize * 0.58f, sy + shardSize * 0.72f)
                        close()
                    }
                    drawPath(
                        path = path,
                        brush = Brush.linearGradient(
                            listOf(Color.White.copy(alpha = alpha * 0.9f), GlassShardTint.copy(alpha = alpha * 0.75f))
                        )
                    )
                    drawPath(
                        path = path,
                        color = BorosilicateEdge.copy(alpha = alpha * 0.9f),
                        style = Stroke(width = 1.4f)
                    )
                }
            }
        }

        Surface(
            color = VelvetCardSlate.copy(alpha = (0.94f - p * 0.55f).coerceIn(0f, 1f)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .alpha((1f - p * 0.8f).coerceIn(0f, 1f))
                .rotate(-4f)
                .border(1.4.dp, EmberCoral, RoundedCornerShape(8.dp))
        ) {
            Text(
                text = "SHATTERED!",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = EmberCoral,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
    }
}

/**
 * Translucent gust animation when Put Out Joint sweeps across the Rolling Tray,
 * or glowing cyan Wind Shield dome deflection when protected.
 */
@Composable
fun WindBlowoutOverlay(
    extinguishedNonce: Long?,
    windBlockedNonce: Long?,
    modifier: Modifier = Modifier
) {
    val activeTrigger = when {
        extinguishedNonce != null && extinguishedNonce > 0L -> extinguishedNonce to false
        windBlockedNonce != null && windBlockedNonce > 0L -> windBlockedNonce to true
        else -> null
    }
    var current by remember { mutableStateOf<Pair<Long, Boolean>?>(null) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(activeTrigger?.first) {
        if (activeTrigger != null) {
            current = activeTrigger
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(durationMillis = 1200))
            current = null
        }
    }

    val state = current ?: return
    val blocked = state.second
    val p = progress.value

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val alpha = (1f - p * 0.85f).coerceIn(0f, 1f)

            val sweepX = if (blocked) {
                if (p < 0.45f) w * (0.05f + p * 0.8f) else w * (0.41f - (p - 0.45f) * 0.55f)
            } else {
                w * (-0.1f + p * 1.15f)
            }

            for (lineIdx in 0..2) {
                val baseY = h * (0.28f + lineIdx * 0.22f)
                val gustPath = Path().apply {
                    moveTo(sweepX - w * 0.26f, baseY)
                    cubicTo(
                        sweepX - w * 0.12f,
                        baseY - h * 0.12f,
                        sweepX + w * 0.08f,
                        baseY + h * 0.12f,
                        sweepX + w * 0.20f,
                        baseY - h * 0.04f
                    )
                }
                drawPath(
                    path = gustPath,
                    color = (if (lineIdx == 1) WindGustWhite else WindCyanBright).copy(alpha = alpha * 0.9f),
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                )
            }

            if (blocked) {
                drawArc(
                    color = WindCyanLight.copy(alpha = alpha * 0.9f),
                    startAngle = 110f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.34f, h * 0.14f),
                    size = Size(w * 0.44f, h * 0.72f),
                    style = Stroke(width = 4.2f, cap = StrokeCap.Round)
                )
            } else {
                for (c in 0..4) {
                    val cx = w * (0.58f + c * 0.07f + p * 0.22f)
                    val cy = h * (0.54f - p * 0.28f - (c % 2) * 0.08f)
                    val rad = (4.5f + p * 7f + c * 1.5f).dp.toPx()
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                (if (c % 2 == 0) AshGray else SmokeSoftWisp).copy(alpha = alpha * 0.78f),
                                Color.Transparent
                            )
                        ),
                        radius = rad,
                        center = Offset(cx, cy)
                    )
                }
            }
        }

        Surface(
            color = VelvetCardSlate.copy(alpha = 0.92f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .alpha((1f - p * 0.75f).coerceIn(0f, 1f))
                .border(1.4.dp, if (blocked) WindCyanLight else WindCyanBright, RoundedCornerShape(8.dp))
        ) {
            Text(
                text = if (blocked) "WIND BLOCKED!" else "BLOWN OUT!",
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (blocked) WindCyanLight else WindGustWhite,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

/**
 * Silicone Bumper shield pop when Break Glass is deflected.
 */
@Composable
fun BumperBlockOverlay(
    bumperBlockedNonce: Long?,
    modifier: Modifier = Modifier
) {
    var activeNonce by remember { mutableStateOf<Long?>(null) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(bumperBlockedNonce) {
        if (bumperBlockedNonce != null && bumperBlockedNonce > 0L) {
            activeNonce = bumperBlockedNonce
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(durationMillis = 1000))
            activeNonce = null
        }
    }

    if (activeNonce == null) return
    val p = progress.value
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Surface(
            color = VelvetCardSlate.copy(alpha = 0.94f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .alpha((1f - p * 0.75f).coerceIn(0f, 1f))
                .border(1.5.dp, BumperOrange, RoundedCornerShape(8.dp))
        ) {
            Text(
                text = "BUMPER SAVED!",
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = BumperOrange,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
