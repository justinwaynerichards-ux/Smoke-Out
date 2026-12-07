package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.BorosilicateEdge
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.CrystalFacetWhite
import com.example.ui.theme.GlassWater
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HoloGold
import com.example.ui.theme.HoloRose
import com.example.ui.theme.SeshHeady
import kotlin.math.abs

/**
 * Adds unique per-card artisan glasswork details (worked marbles, fumed neck collars,
 * dichroic bands, and opal cabochons) keyed by cardId so every individual glass piece
 * in the 200+ card catalog has its own recognizable visual signature on both cards and field.
 */
internal fun DrawScope.drawBongArtisanAccents(
    cardId: String,
    cx: Float,
    neckR: Float,
    baseR: Float,
    topY: Float,
    midY: Float,
    botY: Float,
    glassTint: Color,
    accentTint: Color,
    isHeady: Boolean
) {
    val seed = abs(cardId.hashCode())
    val bandStyle = seed % 4
    val marbleSide = if (seed % 2 == 0) -1f else 1f
    val wallW = (size.minDimension * 0.022f).coerceIn(1f, 2f)

    // Fumed / worked neck collar rings
    val bandCount = 1 + (seed % 3)
    for (i in 0 until bandCount) {
        val by = topY + (midY - topY) * (0.28f + i * 0.20f)
        val bandColor = when ((seed + i) % 3) {
            0 -> accentTint
            1 -> glassTint
            else -> BrassRimGold
        }
        drawArc(
            color = bandColor.copy(alpha = 0.85f),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - neckR * 1.04f, by),
            size = Size(neckR * 2.08f, neckR * 0.42f),
            style = Stroke(width = wallW * 1.35f, cap = StrokeCap.Round)
        )
    }

    // Side-worked glass marble / opal cabochon / spiral accent
    val marbleY = midY + (botY - midY) * (0.34f + (seed % 3) * 0.14f)
    val marbleX = cx + marbleSide * (baseR * 0.56f)
    val marbleR = (baseR * (0.14f + (seed % 2) * 0.04f)).coerceAtLeast(2.2f)
    when (bandStyle) {
        0 -> {
            drawCircle(
                brush = Brush.radialGradient(listOf(CrystalFacetWhite, accentTint, glassTint)),
                radius = marbleR,
                center = Offset(marbleX, marbleY)
            )
            drawCircle(BorosilicateEdge.copy(alpha = 0.82f), marbleR, Offset(marbleX, marbleY), style = Stroke(1f))
        }
        1 -> {
            // Twin stacked dew-drop opals
            for (d in 0..1) {
                val dy = marbleY + (d - 0.5f) * marbleR * 1.5f
                drawCircle(
                    brush = Brush.radialGradient(listOf(CrystalFacetWhite, if (isHeady) SeshHeady else HoloCyan, accentTint)),
                    radius = marbleR * 0.72f,
                    center = Offset(marbleX, dy)
                )
            }
        }
        2 -> {
            // Wig-wag crest ring on chamber front
            drawOval(
                color = accentTint.copy(alpha = 0.72f),
                topLeft = Offset(cx - baseR * 0.34f, marbleY - marbleR * 0.7f),
                size = Size(baseR * 0.68f, marbleR * 1.4f),
                style = Stroke(wallW * 1.15f)
            )
            drawCircle(HoloGold.copy(alpha = 0.85f), radius = marbleR * 0.55f, center = Offset(cx, marbleY))
        }
        else -> {
            // Horned spike + dichro gleam on neck
            drawCircle(
                brush = Brush.radialGradient(listOf(CrystalFacetWhite, HoloRose, accentTint)),
                radius = marbleR * 0.88f,
                center = Offset(cx + marbleSide * neckR * 0.92f, topY + (midY - topY) * 0.55f)
            )
        }
    }

    if (isHeady) {
        drawCircle(HoloGold.copy(alpha = 0.78f), radius = marbleR * 0.42f, center = Offset(cx - marbleSide * baseR * 0.42f, botY - (botY - midY) * 0.24f))
    }
}

/**
 * Adds unique per-card cane stripes, vortex marbles, and fumed ribs to hand pipes.
 */
internal fun DrawScope.drawPipeArtisanAccents(
    cardId: String,
    bowlCenter: Offset,
    stemEnd: Offset,
    bodyColor: Color,
    stripeColor: Color,
    isHeady: Boolean
) {
    val seed = abs(cardId.hashCode())
    val r = size.minDimension * 0.20f
    val wallW = (size.minDimension * 0.022f).coerceIn(1f, 2f)

    // Unique marble dots or spiral dots along bowl exterior
    val dotCount = 2 + (seed % 3)
    for (i in 0 until dotCount) {
        val frac = (i + 1f) / (dotCount + 1f)
        val mx = bowlCenter.x + (stemEnd.x - bowlCenter.x) * (0.28f + frac * 0.44f)
        val my = bowlCenter.y + (stemEnd.y - bowlCenter.y) * (0.28f + frac * 0.44f)
        drawCircle(
            brush = Brush.radialGradient(listOf(CrystalFacetWhite, if (i % 2 == 0) stripeColor else HoloGold)),
            radius = wallW * 1.85f,
            center = Offset(mx, my - wallW * 1.3f)
        )
    }

    // Bowl exterior worked swirl or opal badge
    val badgePos = Offset(bowlCenter.x - r * 0.52f, bowlCenter.y + r * 0.24f)
    drawCircle(
        brush = Brush.radialGradient(listOf(CrystalFacetWhite, if (isHeady) SeshHeady else stripeColor, bodyColor)),
        radius = r * (0.22f + (seed % 2) * 0.05f),
        center = badgePos
    )
    drawCircle(BorosilicateEdge.copy(alpha = 0.75f), r * 0.24f, badgePos, style = Stroke(0.9f))
    if (seed % 3 == 0) {
        drawArc(
            color = GlassWater.copy(alpha = 0.65f),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(bowlCenter.x - r * 0.8f, bowlCenter.y - r * 0.3f),
            size = Size(r * 1.6f, r * 0.9f),
            style = Stroke(wallW * 0.9f, cap = StrokeCap.Round)
        )
    }
}
