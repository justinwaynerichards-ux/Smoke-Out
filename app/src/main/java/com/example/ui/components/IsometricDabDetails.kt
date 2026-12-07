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
import androidx.compose.ui.unit.dp
import com.example.model.ConcentrateFormat
import com.example.model.SeshCard
import com.example.model.StashCard
import com.example.ui.theme.BorosilicateEdge
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.CrystalFacetWhite
import com.example.ui.theme.DabGoldenWax
import com.example.ui.theme.GlassDropShadow
import com.example.ui.theme.GlassQuartzFrosted
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HoloGold
import com.example.ui.theme.PaperSheetCream
import com.example.ui.theme.SeshHeady
import com.example.ui.theme.TitaniumBody
import com.example.ui.theme.TitaniumHighlight
import com.example.ui.theme.TorchCarbonSlate
import com.example.ui.theme.TorchFlameCyan
import com.example.ui.theme.WaxBubbleSand
import com.example.ui.theme.WaxDarkTrim
import com.example.ui.theme.WaxDiamondIce
import com.example.ui.theme.WaxHoneyAmber
import com.example.ui.theme.WaxIvoryRosin
import kotlin.math.abs

/**
 * Draws the 4 distinct 3D isometric Butane Torch forms (TRC_POCKET, TRC_ANGLE, TRC_PRO, TRC_DUAL)
 * plus per-card grip/badge details and fuel pips on both field and cards.
 */
internal fun DrawScope.drawIsoButaneTorchForm(
    torch: SeshCard,
    tx: Float,
    tankTop: Float,
    tankW: Float,
    tankH: Float,
    usesRemaining: Int,
    maxUses: Int,
    isRefilling: Boolean,
    isHeating: Boolean,
    heatPulse: Float,
    jetTarget: Offset
) {
    val seed = abs(torch.id.hashCode())
    val (bodyTint, flameTint, form) = resolveTorchColors(torch.artStyleTag)

    // Base cast shadow & wide pedestal for TRC_PRO / TRC_DUAL
    val baseSpan = when (form) {
        "TRC_PRO" -> tankW * 1.48f
        "TRC_DUAL" -> tankW * 1.38f
        else -> tankW * 1.18f
    }
    drawOval(
        color = GlassDropShadow.copy(alpha = 0.68f),
        topLeft = Offset(tx - baseSpan * 0.48f, tankTop + tankH - 2.dp.toPx()),
        size = Size(baseSpan, 6.5.dp.toPx())
    )
    if (form == "TRC_PRO" || form == "TRC_DUAL") {
        drawOval(
            brush = Brush.horizontalGradient(listOf(TorchCarbonSlate, TitaniumHighlight, TorchCarbonSlate)),
            topLeft = Offset(tx - baseSpan * 0.48f, tankTop + tankH - 3.5.dp.toPx()),
            size = Size(baseSpan, 5.5.dp.toPx())
        )
    }

    // 3D Cylindrical tank body (slanted slightly for TRC_ANGLE pistol grip)
    val tilt = if (form == "TRC_ANGLE") -10f else 0f
    rotate(tilt, pivot = Offset(tx, tankTop + tankH * 0.7f)) {
        drawRect(
            brush = Brush.horizontalGradient(listOf(TorchCarbonSlate, bodyTint, TitaniumHighlight, TitaniumBody, TorchCarbonSlate)),
            topLeft = Offset(tx - tankW * 0.5f, tankTop),
            size = Size(tankW, tankH)
        )
        drawOval(
            brush = Brush.horizontalGradient(listOf(TorchCarbonSlate, bodyTint, TitaniumBody)),
            topLeft = Offset(tx - tankW * 0.5f, tankTop + tankH - 2.5.dp.toPx()),
            size = Size(tankW, 5.dp.toPx())
        )

        // Unique grip ridges / carbon wrap / windowed gauge per torch form & card ID
        val gripLines = if (form == "TRC_POCKET") 3 else 4
        for (k in 1..gripLines) {
            val ky = tankTop + tankH * (k * 0.18f)
            drawArc(
                TitaniumHighlight.copy(alpha = 0.36f),
                0f, 180f, false,
                Offset(tx - tankW * 0.48f, ky - 2.dp.toPx()),
                Size(tankW * 0.96f, 4.dp.toPx()),
                style = Stroke(0.95f)
            )
        }
        if (seed % 2 == 0) {
            drawRect(
                BrassRimGold.copy(alpha = 0.55f),
                Offset(tx - tankW * 0.44f, tankTop + tankH * 0.14f),
                Size(tankW * 0.88f, 2.dp.toPx())
            )
        }

        // Brass crown cap
        drawOval(BrassRimGold, Offset(tx - tankW * 0.5f, tankTop - 2.5.dp.toPx()), Size(tankW, 5.dp.toPx()))
        drawOval(BrassRimGold.copy(alpha = 0.85f), Offset(tx - tankW * 0.34f, tankTop - 5.dp.toPx()), Size(tankW * 0.68f, 4.dp.toPx()))

        // Unique burner barrels
        val nozzleBase = Offset(tx, tankTop - 3.dp.toPx())
        val nozzleTip = Offset(tx - tankW * (if (form == "TRC_PRO") 0.88f else 0.70f), tankTop - 9.dp.toPx())
        drawLine(TitaniumHighlight, nozzleBase, nozzleTip, strokeWidth = 3.2.dp.toPx(), cap = StrokeCap.Round)

        if (form == "TRC_DUAL") {
            val secondBase = Offset(tx + tankW * 0.14f, tankTop + 2.dp.toPx())
            val secondTip = Offset(tx - tankW * 0.60f, tankTop - 3.5.dp.toPx())
            drawLine(TitaniumBody, secondBase, secondTip, strokeWidth = 2.6.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(BrassRimGold, 1.5.dp.toPx(), secondTip)
        } else if (form == "TRC_ANGLE") {
            // Angled trigger guard wing
            drawLine(bodyTint, Offset(tx - tankW * 0.5f, tankTop + 4.dp.toPx()), Offset(tx - tankW * 0.85f, tankTop + tankH * 0.35f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        }

        // Fuel gauge pips
        val pipCount = maxUses.coerceAtLeast(1).coerceAtMost(7)
        val pipSpacing = (tankH * 0.70f) / pipCount
        for (i in 0 until pipCount) {
            val filled = i < usesRemaining
            val py = tankTop + tankH * 0.82f - i * pipSpacing
            val pipColor = when {
                isRefilling -> BrassRimGold.copy(alpha = heatPulse)
                filled -> TorchFlameCyan
                else -> TorchCarbonSlate.copy(alpha = 0.6f)
            }
            drawCircle(pipColor, radius = 1.55.dp.toPx(), center = Offset(tx, py))
        }

        if (isHeating) {
            drawLine(flameTint.copy(alpha = heatPulse), nozzleTip, jetTarget, strokeWidth = 5.2.dp.toPx(), cap = StrokeCap.Round)
            drawLine(Color.White, nozzleTip, Offset((nozzleTip.x + jetTarget.x) * 0.5f, (nozzleTip.y + jetTarget.y) * 0.5f), strokeWidth = 2.0.dp.toPx(), cap = StrokeCap.Round)
            if (form == "TRC_DUAL") {
                val secondTip = Offset(tx - tankW * 0.60f, tankTop - 3.5.dp.toPx())
                drawLine(HoloCyan.copy(alpha = heatPulse), secondTip, jetTarget, strokeWidth = 3.2.dp.toPx(), cap = StrokeCap.Round)
            }
        }
    }
}

/**
 * 2D-with-depth concentrate parchment, resin jar slab, coin, or crumble resting on the dab mat,
 * differentiated by ConcentrateFormat and cardId seed.
 */
internal fun DrawScope.drawConcentrateParchment2DWithDepth(
    dab: StashCard,
    center: Offset,
    dishSize: Float
) {
    val seed = abs(dab.id.hashCode())
    val (body, trim) = resolveConcentratePair(dab.artStyleTag.substringAfter(":", "GOLD_AMBER"))
    val format = dab.concentrateFormat ?: ConcentrateFormat.LIVE_RESIN
    val pw = dishSize * 1.18f
    val ph = dishSize * 0.86f
    val tilt = -10f + (seed % 5) * 2.5f

    rotate(tilt, pivot = center) {
        drawRoundRect(
            color = GlassDropShadow.copy(alpha = 0.56f),
            topLeft = Offset(center.x - pw * 0.5f + 2.dp.toPx(), center.y - ph * 0.5f + 2.5.dp.toPx()),
            size = Size(pw, ph),
            cornerRadius = CornerRadius(4f)
        )
        drawRoundRect(
            color = PaperSheetCream.copy(alpha = 0.94f),
            topLeft = Offset(center.x - pw * 0.5f, center.y - ph * 0.5f),
            size = Size(pw, ph),
            cornerRadius = CornerRadius(4f)
        )
        drawRoundRect(
            color = WaxDarkTrim.copy(alpha = 0.45f),
            topLeft = Offset(center.x - pw * 0.5f, center.y - ph * 0.5f),
            size = Size(pw, ph),
            cornerRadius = CornerRadius(4f),
            style = Stroke(1f)
        )

        when (format) {
            ConcentrateFormat.DIAMONDS_SAUCE -> {
                drawFacetedCrystal(Offset(center.x - pw * 0.12f, center.y), ph * 0.58f, pw * 0.34f, -12f, WaxDiamondIce)
                drawFacetedCrystal(Offset(center.x + pw * 0.12f, center.y + ph * 0.04f), ph * 0.52f, pw * 0.30f, 14f, trim)
            }
            ConcentrateFormat.SHATTER -> {
                val shard = Path().apply {
                    moveTo(center.x - pw * 0.34f, center.y - ph * 0.10f)
                    lineTo(center.x + pw * 0.12f, center.y - ph * 0.32f)
                    lineTo(center.x + pw * 0.36f, center.y + ph * 0.18f)
                    lineTo(center.x - pw * 0.22f, center.y + ph * 0.28f)
                    close()
                }
                drawPath(shard, Brush.linearGradient(listOf(trim, body, WaxHoneyAmber)))
                drawPath(shard, WaxDarkTrim.copy(alpha = 0.55f), style = Stroke(1f))
            }
            ConcentrateFormat.CRUMBLE, ConcentrateFormat.FULL_MELT_HASH -> {
                for (n in 0..2) {
                    val nx = center.x + (n - 1) * pw * 0.20f
                    val ny = center.y + ((n % 2) - 0.5f) * ph * 0.16f
                    val nr = dishSize * (0.13f + (n % 2) * 0.03f)
                    drawCircle(Brush.radialGradient(listOf(trim, body)), nr, Offset(nx, ny))
                    drawCircle(WaxDarkTrim.copy(alpha = 0.45f), nr, Offset(nx, ny), style = Stroke(0.9f))
                }
            }
            ConcentrateFormat.DRY_SIFT_ROSIN, ConcentrateFormat.PIATELLA_HASH -> {
                val coinR = dishSize * 0.24f
                drawCircle(Brush.radialGradient(listOf(trim, body, WaxDarkTrim)), coinR, center)
                drawCircle(WaxBubbleSand.copy(alpha = 0.65f), coinR * 0.72f, center, style = Stroke(1f))
            }
            else -> {
                drawOval(
                    brush = Brush.radialGradient(listOf(trim, body, DabGoldenWax)),
                    topLeft = Offset(center.x - pw * 0.32f, center.y - ph * 0.26f),
                    size = Size(pw * 0.64f, ph * 0.52f)
                )
                drawCircle(WaxIvoryRosin.copy(alpha = 0.72f), radius = dishSize * 0.08f, center = Offset(center.x - pw * 0.10f, center.y - ph * 0.08f))
            }
        }
    }
}

/**
 * Adds unique per-card glass marbles, opal cores, and fumed ribs to 3D Dab Rigs.
 */
internal fun DrawScope.drawRigArtisanAccents(
    cardId: String,
    cx: Float,
    chTop: Float,
    chW: Float,
    chH: Float,
    bodyColor: Color,
    trimColor: Color,
    isHeady: Boolean
) {
    val seed = abs(cardId.hashCode())
    val r = (chW * 0.14f).coerceAtLeast(2.2f)
    val opalCenter = Offset(cx + (if (seed % 2 == 0) 1f else -1f) * chW * 0.28f, chTop + chH * (0.34f + (seed % 3) * 0.12f))
    drawCircle(
        brush = Brush.radialGradient(listOf(CrystalFacetWhite, if (isHeady) SeshHeady else trimColor, bodyColor)),
        radius = r,
        center = opalCenter
    )
    drawCircle(BorosilicateEdge.copy(alpha = 0.8f), r, opalCenter, style = Stroke(0.9f))
    if (seed % 3 == 0) {
        drawCircle(HoloGold.copy(alpha = 0.75f), r * 0.58f, Offset(cx, chTop + chH * 0.20f))
    }
}
