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
import com.example.model.ConcentrateFormat
import com.example.model.StashCard
import com.example.model.StrainRarity
import com.example.ui.theme.BorosilicateEdge
import com.example.ui.theme.CrystalFacetWhite
import com.example.ui.theme.DabGoldenWax
import com.example.ui.theme.GlassDropShadow
import com.example.ui.theme.GlassQuartzFrosted
import com.example.ui.theme.HoloGold
import com.example.ui.theme.PaperHempTan
import com.example.ui.theme.PaperSheetCream
import com.example.ui.theme.WalnutTrayDark
import com.example.ui.theme.WaxDarkTrim
import com.example.ui.theme.WaxDiamondIce
import com.example.ui.theme.WaxHoneyAmber
import com.example.ui.theme.WaxIvoryRosin

/**
 * Draws realistic extract jars, crystalline THCA diamonds, fresh-press rosin, and cured hash
 * with glass specular walls and translucent resin refraction.
 */
internal fun DrawScope.drawUniqueConcentrate(card: StashCard) {
    val paletteKey = card.artStyleTag.substringAfter(":", "GOLD_AMBER")
    val (bodyColor, trimColor) = resolveConcentratePair(paletteKey)
    val format = card.concentrateFormat ?: ConcentrateFormat.LIVE_RESIN

    val seed = kotlin.math.abs(card.id.hashCode())
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.56f
    val edge = Stroke((size.minDimension * 0.025f).coerceIn(1.2f, 2.2f), cap = StrokeCap.Round, join = StrokeJoin.Round)

    if (card.rarity == StrainRarity.EXOTIC || card.rarity == StrainRarity.TOP_SHELF) {
        drawCircle(
            brush = Brush.radialGradient(listOf(trimColor.copy(alpha = 0.28f), Color.Transparent)),
            radius = size.minDimension * 0.48f,
            center = Offset(cx, cy)
        )
    }

    when (format) {
        ConcentrateFormat.SHATTER -> {
            rotate(((seed % 5) - 2) * 6f, pivot = Offset(cx, cy)) {
                val shard = Path().apply {
                    moveTo(w * 0.14f, h * 0.34f)
                    lineTo(w * (0.54f + (seed % 3) * 0.05f), h * 0.18f)
                    lineTo(w * 0.86f, h * 0.40f)
                    lineTo(w * 0.72f, h * 0.84f)
                    lineTo(w * 0.22f, h * 0.78f)
                    close()
                }
                drawPath(shard, brush = Brush.linearGradient(listOf(trimColor.copy(alpha = 0.90f), bodyColor, WaxHoneyAmber.copy(alpha = 0.92f))))
                drawLine(Color.White.copy(alpha = 0.72f), Offset(w * 0.44f, h * 0.24f), Offset(w * 0.32f, h * 0.58f), strokeWidth = 2.2f, cap = StrokeCap.Round)
                drawPath(shard, color = WaxDarkTrim.copy(alpha = 0.65f), style = edge)
            }
        }
        ConcentrateFormat.CRUMBLE -> {
            val shift = ((seed % 3) - 1) * 0.04f
            val nugs = listOf(
                Offset(cx - w * (0.14f + shift), cy + h * 0.04f) to 0.19f,
                Offset(cx + w * (0.15f - shift), cy + h * 0.08f) to 0.18f,
                Offset(cx + shift * w, cy - h * 0.13f) to 0.21f
            )
            nugs.forEach { (pos, sc) ->
                val nr = size.minDimension * sc
                drawCircle(brush = Brush.radialGradient(listOf(trimColor, bodyColor)), radius = nr, center = pos)
                drawCircle(WaxDarkTrim.copy(alpha = 0.45f), radius = nr, center = pos, style = edge)
                drawCircle(Color.White.copy(alpha = 0.42f), radius = nr * 0.18f, center = Offset(pos.x - nr * 0.22f, pos.y - nr * 0.24f))
            }
        }
        ConcentrateFormat.DIAMONDS_SAUCE -> {
            drawGlassExtractJar(w, h, cx, cy, WaxHoneyAmber, trimColor, seed, edge)
            drawFacetedCrystal(Offset(cx - w * 0.12f, cy + h * 0.02f), h * 0.22f, w * 0.16f, -14f + (seed % 10), WaxDiamondIce)
            drawFacetedCrystal(Offset(cx + w * 0.11f, cy + h * 0.04f), h * 0.20f, w * 0.15f, 16f - (seed % 8), CrystalFacetWhite)
            drawFacetedCrystal(Offset(cx, cy - h * 0.04f), h * 0.25f, w * 0.17f, 2f, WaxDiamondIce)
        }
        ConcentrateFormat.PIATELLA_HASH -> {
            rotate(-8f + (seed % 4) * 3f, pivot = Offset(cx, cy)) {
                val pw = w * 0.76f
                val ph = h * 0.52f
                drawRoundRect(PaperSheetCream.copy(alpha = 0.90f), Offset(cx - pw * 0.5f, cy - ph * 0.5f), Size(pw, ph), CornerRadius(6f))
                val bw = w * 0.58f
                val bh = h * 0.36f
                drawRoundRect(brush = Brush.linearGradient(listOf(bodyColor, WaxDarkTrim)), Offset(cx - bw * 0.5f, cy - bh * 0.5f), Size(bw, bh), CornerRadius(8f))
                drawLine(trimColor.copy(alpha = 0.8f), Offset(cx - bw * 0.35f, cy - bh * 0.16f), Offset(cx + bw * 0.32f, cy + bh * 0.16f), strokeWidth = 3.2f, cap = StrokeCap.Round)
            }
        }
        ConcentrateFormat.FULL_MELT_HASH -> {
            val mound = Path().apply {
                moveTo(w * 0.14f, h * 0.80f)
                quadraticTo(cx + ((seed % 3) - 1) * w * 0.05f, h * 0.18f, w * 0.86f, h * 0.80f)
                close()
            }
            drawPath(mound, brush = Brush.verticalGradient(listOf(trimColor, bodyColor)))
            drawPath(mound, color = WaxDarkTrim.copy(alpha = 0.55f), style = edge)
            for (s in 0..3) {
                drawCircle(Color.White.copy(alpha = 0.6f), 1.8f, Offset(cx + (s - 1.5f) * w * 0.10f, cy + h * 0.08f))
            }
        }
        ConcentrateFormat.FRESH_PRESS -> {
            rotate(((seed % 3) - 1) * 8f, pivot = Offset(cx, cy)) {
                val taffy = Path().apply {
                    moveTo(w * 0.18f, h * 0.70f)
                    cubicTo(w * 0.30f, h * 0.18f, w * 0.70f, h * 0.84f, w * 0.84f, h * 0.28f)
                }
                drawPath(taffy, color = WalnutTrayDark.copy(alpha = 0.5f), style = Stroke(size.minDimension * 0.20f, cap = StrokeCap.Round))
                drawPath(taffy, brush = Brush.horizontalGradient(listOf(trimColor, bodyColor)), style = Stroke(size.minDimension * 0.15f, cap = StrokeCap.Round))
                drawPath(taffy, color = Color.White.copy(alpha = 0.65f), style = Stroke(size.minDimension * 0.035f, cap = StrokeCap.Round))
            }
        }
        ConcentrateFormat.DRY_SIFT_ROSIN -> {
            val coinR = size.minDimension * 0.29f
            drawCircle(brush = Brush.radialGradient(listOf(trimColor, bodyColor)), radius = coinR, center = Offset(cx, cy))
            drawCircle(WaxDarkTrim.copy(alpha = 0.6f), radius = coinR, center = Offset(cx, cy), style = edge)
            drawCannabisLeaf(Offset(cx, cy + coinR * 0.10f), coinR * 0.56f, ((seed % 5) - 2) * 8f, WaxIvoryRosin, WaxDarkTrim)
        }
        else -> {
            drawGlassExtractJar(w, h, cx, cy, bodyColor, trimColor, seed, edge)
            if (format == ConcentrateFormat.TERP_SUGAR) {
                for (s in 0..4) {
                    drawFacetedCrystal(Offset(cx + (s - 2) * w * 0.09f, cy + (s % 2) * h * 0.06f), h * 0.14f, w * 0.10f, s * 18f + (seed % 15), GlassQuartzFrosted)
                }
            } else {
                drawArc(
                    color = WaxIvoryRosin.copy(alpha = 0.78f),
                    startAngle = 190f + (seed % 30),
                    sweepAngle = 145f,
                    useCenter = false,
                    topLeft = Offset(cx - w * 0.16f, cy - h * 0.04f),
                    size = Size(w * 0.32f, h * 0.16f),
                    style = Stroke(2.2f, cap = StrokeCap.Round)
                )
            }
        }
    }
}

private fun DrawScope.drawGlassExtractJar(
    w: Float,
    h: Float,
    cx: Float,
    cy: Float,
    waxColor: Color,
    rimHighlight: Color,
    seed: Int,
    edge: Stroke
) {
    val jarW = w * 0.60f
    val jarH = h * 0.48f
    val jarLeft = cx - jarW * 0.5f
    val jarTop = cy - jarH * 0.34f

    drawOval(
        color = GlassDropShadow.copy(alpha = 0.42f),
        topLeft = Offset(jarLeft, jarTop + jarH * 0.86f),
        size = Size(jarW, jarH * 0.26f)
    )
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(BorosilicateEdge.copy(alpha = 0.36f), Color.Transparent, BorosilicateEdge.copy(alpha = 0.28f))),
        topLeft = Offset(jarLeft, jarTop),
        size = Size(jarW, jarH),
        cornerRadius = CornerRadius(size.minDimension * 0.12f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(waxColor, DabGoldenWax, WaxHoneyAmber)),
        topLeft = Offset(jarLeft + 3f, jarTop + jarH * 0.34f),
        size = Size(jarW - 6f, jarH * 0.62f),
        cornerRadius = CornerRadius(size.minDimension * 0.09f)
    )
    drawRoundRect(BorosilicateEdge.copy(alpha = 0.6f), Offset(jarLeft + jarW * 0.10f, jarTop - jarH * 0.14f), Size(jarW * 0.80f, jarH * 0.16f), CornerRadius(5f))
    val lidColor = if (seed % 2 == 0) PaperHempTan else rimHighlight
    drawRoundRect(lidColor, Offset(jarLeft + jarW * 0.18f, jarTop - jarH * 0.32f), Size(jarW * 0.64f, jarH * 0.22f), CornerRadius(5f))
    drawRoundRect(rimHighlight.copy(alpha = 0.55f), Offset(jarLeft, jarTop), Size(jarW, jarH), CornerRadius(size.minDimension * 0.12f), style = edge)
    drawLine(Color.White.copy(alpha = 0.72f), Offset(jarLeft + jarW * 0.15f, jarTop + jarH * 0.14f), Offset(jarLeft + jarW * 0.15f, jarTop + jarH * 0.80f), strokeWidth = 2f, cap = StrokeCap.Round)
}
