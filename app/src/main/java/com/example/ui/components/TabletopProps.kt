package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.FlowerPieceState
import com.example.engine.GrinderState
import com.example.model.SmokeOffCard
import com.example.ui.theme.AshGray
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.BudOrangeHairs
import com.example.ui.theme.CharcoalMist
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.GlassDropShadow
import com.example.ui.theme.GrinderAccent
import com.example.ui.theme.GrinderDark
import com.example.ui.theme.HerbDeepGreen
import com.example.ui.theme.HerbGreen
import com.example.ui.theme.HerbTrichome
import com.example.ui.theme.HoloGold
import com.example.ui.theme.TitaniumBody
import com.example.ui.theme.TitaniumHighlight
import com.example.ui.theme.VelvetCardSlate
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * 3D isometric CNC titanium 4-piece herb grinder model sitting directly on the playmat:
 * spins while grinding and opens into a 3D teeth chamber filled with ground herb matching
 * the played flower strain's colors and trichomes when ready.
 */
@Composable
fun GrinderPropView(
    grinder: GrinderState,
    onInspectCard: (SmokeOffCard) -> Unit,
    modifier: Modifier = Modifier,
    propSize: Dp = 74.dp,
    onReadyAction: (() -> Unit)? = null
) {
    val isGrinding = grinder.flowerCard != null && grinder.turnsRemaining > 0
    val isReady = grinder.isReady

    val transition = rememberInfiniteTransition(label = "grinderSpin")
    val twistAngle by transition.animateFloat(
        initialValue = -65f,
        targetValue = 145f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 760, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "grinderTwist"
    )
    val jitter by transition.animateFloat(
        initialValue = -1.1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 120, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "grinderJitter"
    )

    val flower = grinder.flowerCard

    Column(
        modifier = modifier.then(
            when {
                onReadyAction != null -> Modifier.clickable(onClick = onReadyAction)
                flower != null -> Modifier.clickable { onInspectCard(flower) }
                else -> Modifier
            }
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier.size(propSize),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawIsometricGrinderCylinder(if (isGrinding) jitter else 0f)
            }

            // Isometric tilted upper grinder face (spinning CNC lid or open ground bud chamber)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = (-propSize * 0.08f))
                    .graphicsLayer {
                        rotationX = 44f
                        rotationZ = -5f
                        cameraDistance = 10f * density
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val r = size.minDimension * 0.43f
                    val cx = size.width * 0.5f + if (isGrinding) jitter else 0f
                    val cy = size.height * 0.5f

                    if (isReady && flower != null) {
                        val (strainPrimary, strainAccent) = resolveFlowerPair(
                            flower.artStyleTag.substringAfter(":", "EMERALD_PURPLE")
                        )
                        val herbFill = if (grinder.deadWeedCursed) AshGray else strainPrimary
                        val herbShade = if (grinder.deadWeedCursed) Color.DarkGray else HerbDeepGreen

                        drawCircle(
                            color = GrinderAccent.copy(alpha = 0.72f),
                            radius = r + 2.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        // Dark anodized interior bowl + fluffy ground herb pile
                        drawCircle(GlassDropShadow, radius = r * 0.78f, center = Offset(cx, cy))
                        drawCircle(
                            brush = Brush.radialGradient(listOf(strainAccent, herbFill, herbShade)),
                            radius = r * 0.64f,
                            center = Offset(cx, cy)
                        )
                        val seed = abs(flower.id.hashCode())
                        for (hIdx in 0 until 14) {
                            val a = (hIdx * 26.0 + seed % 30) * Math.PI / 180.0
                            val d = r * (0.12f + (hIdx % 4) * 0.12f)
                            val hx = cx + cos(a).toFloat() * d
                            val hy = cy + sin(a).toFloat() * d
                            val speck = when {
                                grinder.deadWeedCursed -> AshGray
                                hIdx % 4 == 0 -> BudOrangeHairs
                                hIdx % 3 == 0 -> HerbTrichome
                                else -> strainAccent
                            }
                            drawCircle(speck.copy(alpha = 0.85f), radius = (1.1f + (hIdx % 2) * 0.5f).dp.toPx(), center = Offset(hx, hy))
                        }

                        // Brushed steel housing collar & 3D CNC diamond teeth ring
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color.Transparent, TitaniumBody.copy(alpha = 0.25f), TitaniumHighlight, GrinderDark),
                                center = Offset(cx, cy),
                                radius = r * 1.05f
                            ),
                            radius = r * 0.87f,
                            center = Offset(cx, cy),
                            style = Stroke(width = r * 0.26f)
                        )
                        for (t in 0 until 12) {
                            rotate(t * 30f, pivot = Offset(cx, cy)) {
                                drawCircle(TitaniumHighlight, radius = 1.6.dp.toPx(), center = Offset(cx, cy - r * 0.68f))
                                drawCircle(GlassDropShadow.copy(alpha = 0.68f), radius = 1.6.dp.toPx(), center = Offset(cx, cy - r * 0.68f), style = Stroke(0.9f))
                            }
                        }
                    } else {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(TitaniumHighlight, TitaniumBody, GrinderDark),
                                center = Offset(cx - r * 0.28f, cy - r * 0.28f),
                                radius = r * 1.45f
                            ),
                            radius = r,
                            center = Offset(cx, cy)
                        )
                        drawCircle(BrassRimGold.copy(alpha = 0.78f), radius = r, center = Offset(cx, cy), style = Stroke(1.4.dp.toPx()))
                        val rot = if (isGrinding) twistAngle else 0f
                        rotate(degrees = rot, pivot = Offset(cx, cy)) {
                            drawCircle(Brush.linearGradient(listOf(TitaniumHighlight, TitaniumBody, GrinderDark)), radius = r * 0.80f, center = Offset(cx, cy))
                            drawCircle(
                                color = if (isGrinding) GrinderAccent else BrassRimGold.copy(alpha = 0.85f),
                                radius = r * 0.54f,
                                center = Offset(cx, cy),
                                style = Stroke(width = 1.8f)
                            )
                            drawCannabisLeaf(
                                center = Offset(cx, cy + r * 0.08f),
                                leafRadius = r * 0.40f,
                                angleDeg = 0f,
                                fillColor = if (isGrinding) HerbGreen else BrassRimGold,
                                shadeColor = GrinderDark
                            )
                        }
                    }

                    for (i in 0 until 24) {
                        rotate(i * 15f, pivot = Offset(cx, cy)) {
                            drawLine(
                                color = GlassDropShadow.copy(alpha = 0.65f),
                                start = Offset(cx, cy - r * 0.99f),
                                end = Offset(cx, cy - r * 0.88f),
                                strokeWidth = 1.5f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }

        if (flower != null) {
            PropStatusPill(
                text = when {
                    grinder.deadWeedCursed -> "CURSED • ${flower.name}"
                    isReady -> "GROUND • ${flower.name}"
                    else -> "GRINDING ${grinder.turnsRemaining}t"
                },
                accent = when {
                    grinder.deadWeedCursed -> EmberCoral
                    isReady -> GrinderAccent
                    else -> HoloGold
                },
                modifier = Modifier.clickable { onInspectCard(flower) }
            )
        } else {
            Text(
                text = "Tap Flower to Grind",
                fontSize = 8.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = CharcoalMist.copy(alpha = 0.85f)
            )
        }
    }
}

/**
 * Field Flower Piece model rendering each played Bong or Hand Pipe as its own unique
 * 3D isometric borosilicate glass piece standing directly on the playmat.
 */
@Composable
fun FlowerPiecePropView(
    flowerPiece: FlowerPieceState,
    shatterNonce: Long?,
    bumperBlockedNonce: Long? = null,
    onInspectCard: (SmokeOffCard) -> Unit,
    modifier: Modifier = Modifier,
    propHeight: Dp = 90.dp,
    onReadyAction: (() -> Unit)? = null
) {
    val piece = flowerPiece.pieceCard
    val accent = piece?.accentColor() ?: MaterialTheme.colorScheme.primary

    val bubblePhase by rememberInfiniteTransition(label = "bongBubbles").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubbleOffset"
    )

    Column(
        modifier = modifier.then(
            when {
                onReadyAction != null -> Modifier.clickable(onClick = onReadyAction)
                piece != null -> Modifier.clickable { onInspectCard(piece) }
                else -> Modifier
            }
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(propHeight),
            contentAlignment = Alignment.Center
        ) {
            if (piece != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIsometricGlassPiece(
                        cardId = piece.id,
                        artStyleTag = piece.artStyleTag,
                        packedFlower = flowerPiece.packedFlower,
                        isBowlReady = flowerPiece.isBowlReady,
                        deadWeedCursed = flowerPiece.deadWeedCursed,
                        bubblePhase = bubblePhase
                    )
                }
            } else {
                Text(
                    text = "Play Bong / Pipe",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CharcoalMist.copy(alpha = 0.78f)
                )
            }

            GlassShatterOverlay(
                shatterNonce = shatterNonce,
                modifier = Modifier.fillMaxSize()
            )
            BumperBlockOverlay(
                bumperBlockedNonce = bumperBlockedNonce,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (piece != null) {
            val status = when {
                flowerPiece.deadWeedCursed -> "CURSED BOWL (0p)"
                flowerPiece.isBowlReady -> "BOWL READY • Light!"
                flowerPiece.packedFlower != null -> "Prepping (${flowerPiece.prepTurnsRemaining}t)"
                else -> piece.name
            }
            PropStatusPill(
                text = status,
                accent = when {
                    flowerPiece.deadWeedCursed -> EmberCoral
                    flowerPiece.isBowlReady -> HoloGold
                    else -> accent
                },
                modifier = Modifier.clickable { onInspectCard(piece) }
            )
        }
    }
}

@Composable
internal fun PropStatusPill(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = VelvetCardSlate.copy(alpha = 0.90f),
        shape = RoundedCornerShape(6.dp),
        modifier = modifier.border(1.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(6.dp))
    ) {
        Text(
            text = text,
            fontSize = 8.sp,
            lineHeight = 10.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}
