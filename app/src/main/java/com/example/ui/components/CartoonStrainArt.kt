package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.StashCard
import com.example.model.StrainRarity
import com.example.ui.theme.BudLimeBright
import com.example.ui.theme.BudOrangeHairs
import com.example.ui.theme.BudPinkPistil
import com.example.ui.theme.CrystalFacetWhite
import com.example.ui.theme.GlassDropShadow
import com.example.ui.theme.HerbDeepGreen
import com.example.ui.theme.HerbTrichome
import com.example.ui.theme.HoloGold
import com.example.ui.theme.SerratedLeafDark
import com.example.ui.theme.SerratedLeafGreen
import com.example.ui.theme.StemWoodBrown
import com.example.ui.theme.WaxDarkTrim
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a detailed botanical cannabis flower nug with layered calyx clusters,
 * sugar leaves, orange/pink pistils, and frosted resin trichomes (no cartoon faces).
 */
internal fun DrawScope.drawUniqueFlowerStrain(card: StashCard) {
    val parts = card.artStyleTag.split(":")
    val shape = parts.getOrNull(0) ?: "BUD_ROUND"
    val (mainColor, accentColor) = resolveFlowerPair(parts.getOrNull(1) ?: "EMERALD_PURPLE")

    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.53f
    val r = size.minDimension * 0.30f
    val edgeW = (size.minDimension * 0.022f).coerceIn(1f, 2.2f)
    val seed = abs(card.id.hashCode())

    // Soft ambient shadow beneath nug
    drawOval(
        color = GlassDropShadow.copy(alpha = 0.45f),
        topLeft = Offset(cx - r * 0.85f, cy + r * 0.72f),
        size = Size(r * 1.7f, r * 0.42f)
    )

    if (card.rarity == StrainRarity.EXOTIC || card.rarity == StrainRarity.TOP_SHELF) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    HoloGold.copy(alpha = if (card.rarity == StrainRarity.EXOTIC) 0.28f else 0.16f),
                    accentColor.copy(alpha = 0.14f),
                    Color.Transparent
                )
            ),
            radius = r * 1.6f,
            center = Offset(cx, cy)
        )
    }

    if (shape == "BUD_BRICK") {
        drawCompressedFlowerNug(cx, cy, r, mainColor, accentColor, edgeW)
        return
    }

    // 1. Botanical sugar leaves around the bud with subtle per-card seed tilt
    val leafFill = if (card.rarity == StrainRarity.BOOF) mainColor else SerratedLeafGreen
    val leafShade = if (card.rarity == StrainRarity.BOOF) WaxDarkTrim else SerratedLeafDark
    val tiltA = ((seed % 5) - 2) * 5f
    val tiltB = (((seed / 7) % 5) - 2) * 5f
    drawCannabisLeaf(Offset(cx - r * 0.68f, cy + r * 0.32f), r * 0.54f, -50f + tiltA, leafFill, leafShade)
    drawCannabisLeaf(Offset(cx + r * 0.68f, cy + r * 0.32f), r * 0.54f, 50f - tiltB, leafFill, leafShade)
    drawCannabisLeaf(Offset(cx - r * 0.46f, cy - r * 0.44f), r * 0.38f, -32f + tiltB, accentColor, leafShade)
    drawCannabisLeaf(Offset(cx + r * 0.48f, cy - r * 0.40f), r * 0.38f, 34f + tiltA, leafFill, leafShade)
    if (seed % 3 == 0) {
        drawCannabisLeaf(Offset(cx, cy - r * 0.78f), r * 0.28f, tiltA * 0.6f, accentColor, leafShade)
    }

    // 2. Natural fibrous stem
    val stemPath = Path().apply {
        moveTo(cx - r * 0.12f, cy + r * 0.65f)
        lineTo(cx + r * 0.12f, cy + r * 0.65f)
        lineTo(cx + r * 0.08f, cy + r * 1.08f)
        lineTo(cx - r * 0.07f, cy + r * 1.10f)
        close()
    }
    drawPath(stemPath, brush = Brush.horizontalGradient(listOf(WaxDarkTrim, StemWoodBrown, WaxDarkTrim)))

    // 3. Tapered botanical cola silhouette
    val budWidthScale = when (shape) {
        "BUD_SPEAR" -> 0.78f
        "BUD_CROWN" -> 1.04f
        "BUD_TWIN" -> 1.0f
        else -> 0.92f
    }
    val budHeightScale = when (shape) {
        "BUD_SPEAR" -> 1.18f
        "BUD_CROWN" -> 0.96f
        else -> 1.04f
    }

    val budPath = buildScallopedBudPath(
        cx = cx,
        cy = cy,
        rx = r * 0.88f * budWidthScale,
        ry = r * 0.96f * budHeightScale,
        bumps = if (shape == "BUD_SPEAR") 14 else 12,
        twinTop = shape == "BUD_TWIN",
        seed = seed
    )

    drawPath(
        path = budPath,
        brush = Brush.radialGradient(
            colors = listOf(
                BudLimeBright.copy(alpha = if (card.rarity == StrainRarity.BOOF) 0.30f else 0.88f),
                mainColor,
                HerbDeepGreen.copy(alpha = 0.92f)
            ),
            center = Offset(cx - r * 0.24f, cy - r * 0.30f),
            radius = r * 1.45f
        )
    )

    // Deep botanical purple/emerald calyx clusters
    val calyxCount = 6 + (seed % 4)
    for (i in 0 until calyxCount) {
        val ang = (i * (360 / calyxCount) + seed % 45) * PI / 180.0
        val dist = r * (0.14f + (i % 3) * 0.22f)
        val px = cx + cos(ang).toFloat() * dist
        val py = cy + sin(ang).toFloat() * dist
        val cr = r * (0.19f + ((i + seed) % 3) * 0.045f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    (if (i % 2 == 0) accentColor else mainColor).copy(alpha = 0.72f),
                    HerbDeepGreen.copy(alpha = 0.65f)
                )
            ),
            radius = cr,
            center = Offset(px, py)
        )
        drawArc(
            color = GlassDropShadow.copy(alpha = 0.35f),
            startAngle = (i * 35f) % 180f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(px - cr * 0.8f, py - cr * 0.7f),
            size = Size(cr * 1.6f, cr * 1.4f),
            style = Stroke(width = edgeW * 0.8f, cap = StrokeCap.Round)
        )
    }

    drawPath(budPath, color = HerbDeepGreen.copy(alpha = 0.75f), style = Stroke(edgeW, join = StrokeJoin.Round))

    // 4. Delicate curling amber/pink pistils
    val pistilColor = if (accentColor == BudPinkPistil) BudPinkPistil else BudOrangeHairs
    val hairRoots = listOf(
        Offset(cx - r * 0.44f, cy - r * 0.28f) to Offset(-r * 0.26f, -r * 0.20f),
        Offset(cx + r * 0.44f, cy - r * 0.28f) to Offset(r * 0.26f, -r * 0.20f),
        Offset(cx - r * 0.16f, cy - r * 0.68f) to Offset(-r * 0.12f, -r * 0.28f),
        Offset(cx + r * 0.18f, cy - r * 0.66f) to Offset(r * 0.16f, -r * 0.28f),
        Offset(cx - r * 0.18f, cy + r * 0.10f) to Offset(-r * 0.14f, -r * 0.12f),
        Offset(cx + r * 0.22f, cy + r * 0.16f) to Offset(r * 0.14f, -r * 0.14f),
        Offset(cx, cy - r * 0.22f) to Offset(r * 0.08f, -r * 0.18f)
    )
    hairRoots.forEachIndexed { idx, (start, delta) ->
        val hair = Path().apply {
            moveTo(start.x, start.y)
            cubicTo(
                start.x + delta.x * 0.3f + if (idx % 2 == 0) 4f else -4f,
                start.y + delta.y * 0.5f - 3f,
                start.x + delta.x * 0.8f - if (idx % 2 == 0) 3f else -3f,
                start.y + delta.y * 0.7f + 3f,
                start.x + delta.x,
                start.y + delta.y
            )
        }
        drawPath(hair, color = pistilColor, style = Stroke(edgeW * 0.95f, cap = StrokeCap.Round))
    }

    // 5. Realistic crystalline trichome frost speckles
    if (card.rarity != StrainRarity.BOOF) {
        val trichomeCount = when (card.rarity) {
            StrainRarity.EXOTIC -> 24
            StrainRarity.TOP_SHELF -> 16
            StrainRarity.MIDS -> 10
            StrainRarity.BOOF -> 0
        }
        for (t in 0 until trichomeCount) {
            val ang = (t * 37.0 + seed % 30) * PI / 180.0
            val dist = r * (0.12f + (t % 5) * 0.15f)
            drawCircle(
                color = HerbTrichome.copy(alpha = 0.75f),
                radius = r * (0.022f + (t % 2) * 0.012f),
                center = Offset(cx + cos(ang).toFloat() * dist, cy + sin(ang).toFloat() * dist)
            )
        }
    }
}

private fun buildScallopedBudPath(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    bumps: Int,
    twinTop: Boolean,
    seed: Int
): Path {
    val path = Path()
    for (i in 0 until bumps) {
        val a0 = (i.toFloat() / bumps) * 2.0 * PI - PI / 2.0
        val aMid = ((i + 0.5f) / bumps) * 2.0 * PI - PI / 2.0
        val a1 = ((i + 1f) / bumps) * 2.0 * PI - PI / 2.0

        fun radiusAt(angle: Double): Pair<Float, Float> {
            val sinA = sin(angle).toFloat()
            val taper = if (sinA < 0f) 0.72f + 0.28f * (1f + sinA) else 1.0f - sinA * 0.14f
            val twinDip = if (twinTop && sinA < -0.78f) 0.76f else 1.0f
            val jitter = 0.92f + ((abs(seed + (angle * 10).toInt()) % 17) / 100f)
            return (rx * taper * jitter) to (ry * twinDip * jitter)
        }

        val (rx0, ry0) = radiusAt(a0)
        val (rxMid, ryMid) = radiusAt(aMid)
        val (rx1, ry1) = radiusAt(a1)
        val x0 = cx + cos(a0).toFloat() * rx0
        val y0 = cy + sin(a0).toFloat() * ry0
        val xm = cx + cos(aMid).toFloat() * rxMid * 1.24f
        val ym = cy + sin(aMid).toFloat() * ryMid * 1.24f
        val x1 = cx + cos(a1).toFloat() * rx1
        val y1 = cy + sin(a1).toFloat() * ry1

        if (i == 0) path.moveTo(x0, y0)
        path.quadraticTo(xm, ym, x1, y1)
    }
    path.close()
    return path
}

private fun DrawScope.drawCompressedFlowerNug(
    cx: Float,
    cy: Float,
    r: Float,
    mainColor: Color,
    accentColor: Color,
    edgeW: Float
) {
    drawCannabisLeaf(Offset(cx - r * 0.78f, cy + r * 0.28f), r * 0.40f, -65f, mainColor, WaxDarkTrim)
    drawLine(StemWoodBrown, Offset(cx + r * 0.4f, cy - r * 0.3f), Offset(cx + r * 0.98f, cy - r * 0.60f), strokeWidth = 2.6f, cap = StrokeCap.Round)
    drawLine(StemWoodBrown, Offset(cx - r * 0.4f, cy + r * 0.35f), Offset(cx - r * 0.90f, cy + r * 0.66f), strokeWidth = 2.6f, cap = StrokeCap.Round)

    val bw = r * 1.78f
    val bh = r * 1.22f
    rotate(-7f, pivot = Offset(cx, cy)) {
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(mainColor, WaxDarkTrim)),
            topLeft = Offset(cx - bw * 0.5f, cy - bh * 0.5f),
            size = Size(bw, bh),
            cornerRadius = CornerRadius(7f)
        )
        for (i in 0..7) {
            drawCircle(
                color = if (i % 2 == 0) StemWoodBrown.copy(alpha = 0.7f) else accentColor.copy(alpha = 0.55f),
                radius = r * 0.06f,
                center = Offset(cx - bw * 0.36f + i * bw * 0.10f, cy + ((i % 2) * 2 - 1) * bh * 0.22f)
            )
        }
        drawRoundRect(WaxDarkTrim, Offset(cx - bw * 0.5f, cy - bh * 0.5f), Size(bw, bh), CornerRadius(7f), style = Stroke(edgeW))
    }
}
