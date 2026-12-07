package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PackSku
import com.example.model.SeshCard
import com.example.model.SeshRarity
import com.example.model.ShopVenue
import com.example.model.SmokeOffCard
import com.example.model.StashCard
import com.example.model.StrainRarity
import com.example.model.SupplyKind
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.CardFrameDark
import com.example.ui.theme.CharcoalMist
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.DeepAmethyst
import com.example.ui.theme.DeepPine
import com.example.ui.theme.ElectricEmerald
import com.example.ui.theme.EmberBright
import com.example.ui.theme.EmberCore
import com.example.ui.theme.ExoticAmethyst
import com.example.ui.theme.GlassDropShadow
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HoloGold
import com.example.ui.theme.HoloRose
import com.example.ui.theme.LoungeVelvet
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.RarityExotic
import com.example.ui.theme.RarityTopShelf
import com.example.ui.theme.SeshHeady
import com.example.ui.theme.SeshRare
import com.example.ui.theme.SlateEmerald
import com.example.ui.theme.SmokeSoftWisp
import com.example.ui.theme.TerpGold
import com.example.ui.theme.WalnutTrayDark

fun PackSku.foilColors(): Triple<Color, Color, Color> = when (this) {
    PackSku.SMOKE_HOUSE -> Triple(SlateEmerald, ElectricEmerald, HoloCyan)
    PackSku.SMOKE_RESERVE -> Triple(CardFrameDark, TerpGold, SeshRare)
    PackSku.DISPENSARY_EIGHTH -> Triple(DeepPine, RarityTopShelf, ElectricEmerald)
    PackSku.DISPENSARY_RESERVE -> Triple(LoungeVelvet, TerpGold, RarityTopShelf)
    PackSku.DEALER_EXOTIC_DROP -> Triple(DeepAmethyst, RarityExotic, HoloRose)
}

@Composable
fun BoosterPackFoilWrapper(
    sku: PackSku,
    ripProgress: Float,
    modifier: Modifier = Modifier
) {
    val (baseBg, foilPrimary, foilAccent) = sku.foilColors()
    val shimmer = rememberInfiniteTransition(label = "packShimmer")
    val gleamX by shimmer.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "packGleam"
    )
    val clampedRip = ripProgress.coerceIn(0f, 1f)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val padX = w * 0.08f
            val packW = w - padX * 2f
            val crimpH = h * 0.11f
            val tearY = crimpH + h * 0.06f

            // Drop shadow behind foil wrapper
            drawRoundRect(
                color = GlassDropShadow.copy(alpha = 0.65f),
                topLeft = Offset(padX + 6.dp.toPx(), h * 0.05f + 8.dp.toPx()),
                size = Size(packW, h * 0.90f),
                cornerRadius = CornerRadius(14.dp.toPx())
            )

            // Main foil body (below tear line)
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(baseBg, foilPrimary.copy(alpha = 0.55f), baseBg),
                    start = Offset(padX, tearY),
                    end = Offset(padX + packW, h * 0.94f)
                ),
                topLeft = Offset(padX, tearY - 4.dp.toPx()),
                size = Size(packW, h * 0.94f - tearY),
                cornerRadius = CornerRadius(12.dp.toPx())
            )

            // Animated metallic gleam sweep
            val gleamStart = padX + packW * gleamX
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.20f),
                        foilAccent.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    startX = gleamStart - packW * 0.25f,
                    endX = gleamStart + packW * 0.25f
                ),
                topLeft = Offset(padX, tearY),
                size = Size(packW, h * 0.92f - tearY)
            )

            // Foil border & emblem ring
            drawRoundRect(
                color = foilAccent.copy(alpha = 0.82f),
                topLeft = Offset(padX, tearY - 2.dp.toPx()),
                size = Size(packW, h * 0.92f - tearY),
                cornerRadius = CornerRadius(12.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(foilPrimary.copy(alpha = 0.48f), foilAccent.copy(alpha = 0.14f), Color.Transparent)
                ),
                radius = packW * 0.36f,
                center = Offset(w * 0.5f, h * 0.54f)
            )
            drawCircle(
                color = foilAccent.copy(alpha = 0.7f),
                radius = packW * 0.24f,
                center = Offset(w * 0.5f, h * 0.54f),
                style = Stroke(width = 1.6.dp.toPx())
            )

            // Bottom crimp ridges
            val botCrimpTop = h * 0.88f
            drawRoundRect(
                color = baseBg.copy(alpha = 0.95f),
                topLeft = Offset(padX, botCrimpTop),
                size = Size(packW, h * 0.06f),
                cornerRadius = CornerRadius(6.dp.toPx())
            )
            for (i in 1..14) {
                val rx = padX + packW * (i / 15f)
                drawLine(
                    color = foilAccent.copy(alpha = 0.45f),
                    start = Offset(rx, botCrimpTop + 2.dp.toPx()),
                    end = Offset(rx, botCrimpTop + h * 0.055f),
                    strokeWidth = 1.5.dp.toPx()
                )
            }

            // Top foil crimp cap (slides/peels up and right as user swipes!)
            val liftY = -clampedRip * h * 0.16f
            val tiltX = clampedRip * packW * 0.18f
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(foilPrimary, foilAccent, foilPrimary)),
                topLeft = Offset(padX + tiltX, h * 0.04f + liftY),
                size = Size(packW, crimpH),
                cornerRadius = CornerRadius(8.dp.toPx())
            )
            for (i in 1..14) {
                val rx = padX + tiltX + packW * (i / 15f)
                drawLine(
                    color = baseBg.copy(alpha = 0.55f),
                    start = Offset(rx, h * 0.05f + liftY),
                    end = Offset(rx, h * 0.04f + crimpH - 2.dp.toPx() + liftY),
                    strokeWidth = 1.6.dp.toPx()
                )
            }

            // Perforated tear strip + active rip progress sparks
            drawLine(
                color = Color.White.copy(alpha = 0.72f),
                start = Offset(padX + 6.dp.toPx(), tearY),
                end = Offset(padX + packW - 6.dp.toPx(), tearY),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
            )
            if (clampedRip > 0.02f) {
                val tearEndX = padX + packW * clampedRip
                drawLine(
                    color = EmberCore,
                    start = Offset(padX, tearY),
                    end = Offset(tearEndX, tearY),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(EmberCore, EmberBright, Color.Transparent)),
                    radius = 12.dp.toPx(),
                    center = Offset(tearEndX, tearY)
                )
                // Smoke puff emerging from ripped seam
                val smokePath = Path().apply {
                    moveTo(padX + packW * 0.15f, tearY)
                    quadraticTo(tearEndX * 0.7f, tearY - 18.dp.toPx() * clampedRip, tearEndX, tearY - 6.dp.toPx())
                }
                drawPath(smokePath, SmokeSoftWisp.copy(alpha = 0.55f * clampedRip), style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .padding(top = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                color = ObsidianEmerald.copy(alpha = 0.85f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.border(1.dp, foilAccent, RoundedCornerShape(8.dp))
            ) {
                Text(
                    text = sku.sealTag,
                    style = MaterialTheme.typography.labelSmall,
                    color = foilAccent,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Text(
                text = sku.title.uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = CharcoalMist,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${sku.cardCount} CARDS • ${sku.venue.title.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = foilAccent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Renders an individual Heady Glass/Quartz piece in 3D isometric gallery lighting on Glass Shop shelves.
 */
@Composable
fun GlassPieceDisplayArt(
    card: SeshCard,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "glassGallery")
    val bubblePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "galleryBubble"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Gallery spotlight behind the piece
        drawCircle(
            brush = Brush.radialGradient(
                listOf(SeshHeady.copy(alpha = 0.24f), HoloCyan.copy(alpha = 0.12f), Color.Transparent)
            ),
            radius = size.minDimension * 0.48f,
            center = Offset(w * 0.5f, h * 0.46f)
        )
        // Dark velvet shelf pad ellipse
        drawOval(
            color = WalnutTrayDark.copy(alpha = 0.85f),
            topLeft = Offset(w * 0.14f, h * 0.78f),
            size = Size(w * 0.72f, h * 0.16f)
        )
        drawOval(
            color = BrassRimGold.copy(alpha = 0.55f),
            topLeft = Offset(w * 0.14f, h * 0.78f),
            size = Size(w * 0.72f, h * 0.16f),
            style = Stroke(1.2.dp.toPx())
        )

        when (card.supplyKind) {
            SupplyKind.BONG, SupplyKind.HAND_PIPE -> {
                drawIsometricGlassPiece(
                    cardId = card.id,
                    artStyleTag = card.artStyleTag,
                    packedFlower = null,
                    isBowlReady = false,
                    deadWeedCursed = false,
                    bubblePhase = bubblePhase
                )
            }
            SupplyKind.RIG, SupplyKind.NECTAR_COLLECTOR -> {
                drawIsometricDabStation(
                    rigCard = card,
                    attachmentCard = null,
                    dabCard = null,
                    bangerLoadedDab = null,
                    torchCard = null,
                    torchUsesRemaining = 0,
                    torchMaxUses = 0,
                    isRefillingTorch = false,
                    isHeating = false,
                    isHeatedReady = false,
                    heatPulse = 0.4f,
                    bubblePhase = bubblePhase
                )
            }
            SupplyKind.BANGER, SupplyKind.TERP_SLURPER -> {
                drawIsoQuartzAttachment(
                    cardId = card.id,
                    artStyleTag = card.artStyleTag,
                    cx = w * 0.52f,
                    cy = h * 0.50f,
                    scaleSize = size.minDimension * 0.74f,
                    loadedDab = null,
                    isHeating = false,
                    isHeatedReady = false,
                    heatPulse = 0.4f
                )
            }
            else -> Unit
        }
    }
}

/**
 * Interactive 3D Y-axis flip card for the pack reveal ritual.
 */
@Composable
fun FlippablePackCard(
    card: SmokeOffCard,
    isFlipped: Boolean,
    isNew: Boolean,
    ownedCount: Int,
    onFlip: () -> Unit,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotationY by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "cardFlip"
    )
    val hintAura = when {
        card is StashCard && card.rarity == StrainRarity.EXOTIC -> RarityExotic
        card is SeshCard && card.rarity == SeshRarity.HEADY -> SeshHeady
        card.isFoilCard() -> HoloGold
        else -> null
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                this.rotationY = rotationY
                cameraDistance = 14f * density
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable { if (isFlipped) onInspect() else onFlip() }
            .testTag("pack_card_${card.id}")
    ) {
        if (rotationY <= 90f) {
            SmokeOffCardBack(
                label = "TAP TO FLIP",
                highlightBorder = hintAura,
                modifier = Modifier.fillMaxSize()
            )
            if (hintAura != null) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(ObsidianEmerald.copy(alpha = 0.85f))
                        .border(0.8.dp, hintAura, RoundedCornerShape(6.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = hintAura,
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = if (card is StashCard && card.rarity == StrainRarity.EXOTIC) "EXOTIC" else "FOIL",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = hintAura
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { this.rotationY = 180f }
            ) {
                SmokeOffTradingCard(
                    card = card,
                    badgeRight = "x${ownedCount.coerceAtLeast(1)}",
                    compact = false,
                    modifier = Modifier.fillMaxSize()
                )
                if (isNew) {
                    Surface(
                        color = HoloGold,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .border(1.dp, DarkGoldText, RoundedCornerShape(6.dp))
                    ) {
                        Text(
                            text = "NEW!",
                            style = MaterialTheme.typography.labelSmall,
                            color = DarkGoldText,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
