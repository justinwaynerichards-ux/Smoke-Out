package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.JointState
import com.example.model.SeshRarity
import com.example.model.SmokeOffCard
import com.example.ui.theme.AshGray
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.BudOrangeHairs
import com.example.ui.theme.EmberBright
import com.example.ui.theme.EmberCore
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.GlassAqua
import com.example.ui.theme.GlassDropShadow
import com.example.ui.theme.HerbDeepGreen
import com.example.ui.theme.HerbTrichome
import com.example.ui.theme.HoloGold
import com.example.ui.theme.PaperGumGloss
import com.example.ui.theme.PaperHempTan
import com.example.ui.theme.PaperSheetCream
import com.example.ui.theme.SmokeSoftWisp
import com.example.ui.theme.WalnutTrayDark
import com.example.ui.theme.WalnutTrayMid
import com.example.ui.theme.WindCyanBright

/**
 * 2D-with-depth tabletop rolling tray, laid rolling paper, strain-colored herb mound,
 * and tapered joint cone resting naturally on the playmat with cast drop shadows and rolled tray bevels.
 */
@Composable
fun JointRollingPropView(
    joint: JointState,
    onInspectCard: (SmokeOffCard) -> Unit,
    modifier: Modifier = Modifier,
    extinguishedNonce: Long? = null,
    windBlockedNonce: Long? = null,
    propHeight: Dp = 88.dp,
    onReadyAction: (() -> Unit)? = null
) {
    val inspectTarget = joint.flowerCard ?: joint.papersCard
    val isLit = joint.isLit
    val isRolling = joint.isRolling

    val transition = rememberInfiniteTransition(label = "jointAnim")
    val smokeDrift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "smokeDrift"
    )
    val emberGlow by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 420, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emberPulse"
    )
    val rollWobble by transition.animateFloat(
        initialValue = -3.8f,
        targetValue = 3.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rollWobble"
    )

    Column(
        modifier = modifier.then(
            when {
                onReadyAction != null -> Modifier.clickable(onClick = onReadyAction)
                inspectTarget != null -> Modifier.clickable { onInspectCard(inspectTarget) }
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
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val trayPadX = 3.dp.toPx()
                val trayPadY = 3.dp.toPx()
                val trayW = w - trayPadX * 2f
                val trayH = h - trayPadY * 2f

                // 2D-with-depth sleek rolled-lip walnut rolling tray on the playmat
                drawRoundRect(
                    color = GlassDropShadow.copy(alpha = 0.56f),
                    topLeft = Offset(trayPadX + 2.dp.toPx(), trayPadY + 3.dp.toPx()),
                    size = Size(trayW, trayH),
                    cornerRadius = CornerRadius(10.dp.toPx())
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(WalnutTrayMid, WalnutTrayDark)),
                    topLeft = Offset(trayPadX, trayPadY),
                    size = Size(trayW, trayH),
                    cornerRadius = CornerRadius(10.dp.toPx())
                )
                drawRoundRect(
                    color = BrassRimGold.copy(alpha = 0.68f),
                    topLeft = Offset(trayPadX, trayPadY),
                    size = Size(trayW, trayH),
                    cornerRadius = CornerRadius(10.dp.toPx()),
                    style = Stroke(1.3.dp.toPx())
                )
                // Inner recessed tray lip shadow
                drawRoundRect(
                    color = GlassDropShadow.copy(alpha = 0.48f),
                    topLeft = Offset(trayPadX + 3.dp.toPx(), trayPadY + 3.dp.toPx()),
                    size = Size(trayW - 6.dp.toPx(), trayH - 6.dp.toPx()),
                    cornerRadius = CornerRadius(7.dp.toPx()),
                    style = Stroke(1.2.dp.toPx())
                )

                val papers = joint.papersCard ?: return@Canvas
                val fallbackPaper = when (papers.rarity) {
                    SeshRarity.HEADY -> HoloGold
                    SeshRarity.RARE -> GlassAqua.copy(alpha = 0.90f)
                    SeshRarity.UNCOMMON -> PaperHempTan
                    SeshRarity.COMMON -> PaperSheetCream
                }
                val paperForm = papers.artStyleTag.substringBefore(":", "PPR_STD")
                val paperSeed = kotlin.math.abs(papers.id.hashCode())
                val paperColor = resolvePaperColor(papers.artStyleTag, fallbackPaper)
                val cx = w * 0.5f
                val cy = h * 0.52f

                when {
                    joint.isPaperReadyForFlower || isRolling -> {
                        val widthFactor = when (paperForm) {
                            "PPR_KING", "PPR_BOX" -> 0.80f
                            else -> 0.68f
                        }
                        val pw = trayW * widthFactor
                        val ph = if (joint.rollTurnsRemaining == 1) trayH * 0.30f else trayH * 0.44f
                        val wobbleOffset = if (isRolling) rollWobble else 0f
                        val left = cx - pw * 0.5f
                        val top = cy - ph * 0.5f + wobbleOffset

                        rotate(degrees = if (isRolling) -5f + rollWobble * 0.6f else -5f, pivot = Offset(cx, cy)) {
                            // 2D-with-depth soft drop shadow underneath paper
                            if (paperForm == "PPR_CONE") {
                                val coneShadow = Path().apply {
                                    moveTo(left + 2.dp.toPx(), top + ph * 0.16f + 2.5.dp.toPx())
                                    lineTo(left + pw + 2.dp.toPx(), top + 2.5.dp.toPx())
                                    lineTo(left + pw + 2.dp.toPx(), top + ph + 2.5.dp.toPx())
                                    lineTo(left + 2.dp.toPx(), top + ph * 0.84f + 2.5.dp.toPx())
                                    close()
                                }
                                drawPath(coneShadow, GlassDropShadow.copy(alpha = 0.50f))
                                val coneSheet = Path().apply {
                                    moveTo(left, top + ph * 0.16f)
                                    lineTo(left + pw, top)
                                    lineTo(left + pw, top + ph)
                                    lineTo(left, top + ph * 0.84f)
                                    close()
                                }
                                drawPath(coneSheet, Brush.verticalGradient(listOf(paperColor, paperColor.copy(alpha = 0.86f))))
                            } else {
                                drawRoundRect(
                                    color = GlassDropShadow.copy(alpha = 0.50f),
                                    topLeft = Offset(left + 2.dp.toPx(), top + 2.5.dp.toPx()),
                                    size = Size(pw, ph),
                                    cornerRadius = CornerRadius(4f, 4f)
                                )
                                drawRoundRect(
                                    brush = Brush.verticalGradient(listOf(paperColor, paperColor.copy(alpha = 0.86f))),
                                    topLeft = Offset(left, top),
                                    size = Size(pw, ph),
                                    cornerRadius = CornerRadius(4f, 4f)
                                )
                            }
                            // Central V-fold crease line + top shiny gum strip + box foil band
                            drawLine(
                                color = WalnutTrayDark.copy(alpha = 0.22f),
                                start = Offset(left + 14.dp.toPx(), top + ph * 0.5f),
                                end = Offset(left + pw - 3.dp.toPx(), top + ph * 0.5f),
                                strokeWidth = 1.dp.toPx()
                            )
                            drawRect(
                                color = PaperGumGloss.copy(alpha = 0.58f),
                                topLeft = Offset(left, top),
                                size = Size(pw, 3.dp.toPx())
                            )
                            if (paperForm == "PPR_BOX" || paperSeed % 2 == 0) {
                                drawRect(
                                    color = HoloGold.copy(alpha = 0.65f),
                                    topLeft = Offset(left + 12.dp.toPx(), top + ph * 0.42f),
                                    size = Size(3.dp.toPx(), ph * 0.16f)
                                )
                            }
                            drawRect(
                                color = if (paperForm == "PPR_BOX") HoloGold else PaperHempTan,
                                topLeft = Offset(left + 3.dp.toPx(), top + 3.dp.toPx()),
                                size = Size(10.dp.toPx(), ph - 6.dp.toPx())
                            )

                            val flower = joint.flowerCard
                            if (flower != null) {
                                val (strainPrimary, strainAccent) = resolveFlowerPair(
                                    flower.artStyleTag.substringAfter(":", "EMERALD_PURPLE")
                                )
                                val herbColor = if (joint.deadWeedCursed) AshGray else strainPrimary
                                val deepHerb = if (joint.deadWeedCursed) Color.DarkGray else HerbDeepGreen
                                val moundLeft = left + 16.dp.toPx()
                                val moundWidth = pw - 22.dp.toPx()
                                val moundHeight = if (joint.rollTurnsRemaining == 1) ph * 0.48f else ph * 0.64f
                                drawRoundRect(
                                    color = GlassDropShadow.copy(alpha = 0.36f),
                                    topLeft = Offset(moundLeft + 1.dp.toPx(), top + ph * 0.5f - moundHeight * 0.5f + 1.5.dp.toPx()),
                                    size = Size(moundWidth, moundHeight),
                                    cornerRadius = CornerRadius(14f, 14f)
                                )
                                drawRoundRect(
                                    brush = Brush.horizontalGradient(listOf(deepHerb, herbColor, deepHerb)),
                                    topLeft = Offset(moundLeft, top + ph * 0.5f - moundHeight * 0.5f),
                                    size = Size(moundWidth, moundHeight),
                                    cornerRadius = CornerRadius(14f, 14f)
                                )
                                for (i in 0..9) {
                                    val fx = moundLeft + (moundWidth / 10f) * (i + 0.5f)
                                    val fy = top + ph * 0.5f + if (i % 2 == 0) (-1.8).dp.toPx() else 1.8.dp.toPx()
                                    val speckColor = when {
                                        joint.deadWeedCursed -> AshGray
                                        i % 3 == 0 -> BudOrangeHairs
                                        i % 2 == 0 -> strainAccent
                                        else -> HerbTrichome
                                    }
                                    drawCircle(
                                        color = speckColor,
                                        radius = 1.2.dp.toPx(),
                                        center = Offset(fx, fy)
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        val burnFraction = if (isLit) (joint.litTurnsRemaining / 3f).coerceIn(0.45f, 1f) else 1f
                        val lenScale = if (paperForm == "PPR_KING" || paperForm == "PPR_BOX") 0.78f else 0.70f
                        val totalLen = trayW * lenScale * burnFraction
                        val filterW = 12.dp.toPx()
                        val startX = cx - trayW * (lenScale * 0.5f)
                        val endX = startX + totalLen

                        rotate(degrees = -10f, pivot = Offset(cx, cy)) {
                            // 2D-with-depth shadow beneath rolled cone
                            val shadowCone = Path().apply {
                                moveTo(startX + 1.5.dp.toPx(), cy - 1.5.dp.toPx())
                                lineTo(endX + 1.5.dp.toPx(), cy - 4.2.dp.toPx())
                                lineTo(endX + 1.5.dp.toPx(), cy + 8.5.dp.toPx())
                                lineTo(startX + 1.5.dp.toPx(), cy + 5.2.dp.toPx())
                                close()
                            }
                            drawPath(shadowCone, GlassDropShadow.copy(alpha = 0.52f))

                            val conePath = Path().apply {
                                moveTo(startX, cy - 3.2.dp.toPx())
                                lineTo(endX, cy - 6.2.dp.toPx())
                                lineTo(endX, cy + 6.2.dp.toPx())
                                lineTo(startX, cy + 3.2.dp.toPx())
                                close()
                            }
                            drawPath(
                                path = conePath,
                                brush = Brush.verticalGradient(
                                    listOf(paperColor, paperColor.copy(alpha = 0.85f), WalnutTrayMid.copy(alpha = 0.35f)),
                                    startY = cy - 6.dp.toPx(),
                                    endY = cy + 6.dp.toPx()
                                )
                            )
                            drawRect(
                                color = if (paperForm == "PPR_BOX") HoloGold else PaperHempTan,
                                topLeft = Offset(startX, cy - 3.2.dp.toPx()),
                                size = Size(filterW, 6.4.dp.toPx())
                            )
                            if (paperForm == "PPR_BOX" || paperSeed % 2 == 0) {
                                drawLine(
                                    color = BrassRimGold,
                                    start = Offset(startX + filterW, cy - 3.5.dp.toPx()),
                                    end = Offset(startX + filterW, cy + 3.5.dp.toPx()),
                                    strokeWidth = 2f
                                )
                            }
                            drawPath(
                                path = conePath,
                                color = BrassRimGold.copy(alpha = 0.52f),
                                style = Stroke(width = 1.1f, join = StrokeJoin.Round)
                            )
                            if (joint.hasWindShield) {
                                drawRoundRect(
                                    color = WindCyanBright.copy(alpha = 0.85f),
                                    topLeft = Offset(startX - 3.dp.toPx(), cy - 9.dp.toPx()),
                                    size = Size(totalLen + 6.dp.toPx(), 18.dp.toPx()),
                                    cornerRadius = CornerRadius(10f, 10f),
                                    style = Stroke(width = 1.8f)
                                )
                            }

                            if (isLit) {
                                drawCircle(AshGray, radius = 5.dp.toPx(), center = Offset(endX, cy))
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(EmberCore, EmberBright.copy(alpha = emberGlow), Color.Transparent)
                                    ),
                                    radius = 9.5.dp.toPx(),
                                    center = Offset(endX + 1.dp.toPx(), cy)
                                )
                                for (s in 0..3) {
                                    val sp = (smokeDrift + s * 0.25f) % 1f
                                    val sx = endX + 4.dp.toPx() + kotlin.math.sin(sp * 6.28).toFloat() * 5.dp.toPx()
                                    val sy = cy - 6.dp.toPx() - sp * 32.dp.toPx()
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            listOf(SmokeSoftWisp.copy(alpha = (1f - sp) * 0.58f), Color.Transparent)
                                        ),
                                        radius = (4f + sp * 7f).dp.toPx(),
                                        center = Offset(sx, sy)
                                    )
                                }
                            } else {
                                drawLine(
                                    color = PaperHempTan,
                                    start = Offset(endX, cy),
                                    end = Offset(endX + 6.5.dp.toPx(), cy - 2.dp.toPx()),
                                    strokeWidth = 2.4f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }

            if (joint.papersCard == null) {
                Text(
                    text = "Lay Papers on Tray",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrassRimGold
                )
            }

            WindBlowoutOverlay(
                extinguishedNonce = extinguishedNonce,
                windBlockedNonce = windBlockedNonce,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (joint.papersCard != null) {
            val label = when {
                joint.isPaperReadyForFlower -> "${joint.papersCard.name} • Laid Flat"
                joint.deadWeedCursed -> "CURSED JOINT (0p)"
                isLit -> "LIT ${joint.litTurnsRemaining}/3t"
                joint.isRolledReadyToLight -> "ROLLED • Play Lighter!"
                else -> "ROLLING (${joint.rollTurnsRemaining}t)"
            }
            PropStatusPill(
                text = label,
                accent = when {
                    joint.deadWeedCursed -> EmberCoral
                    isLit || joint.isRolledReadyToLight -> HoloGold
                    else -> MaterialTheme.colorScheme.secondary
                },
                modifier = if (inspectTarget != null) Modifier.clickable { onInspectCard(inspectTarget) } else Modifier
            )
        }
    }
}
