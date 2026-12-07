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
import com.example.ui.theme.AshGray
import com.example.ui.theme.BorosilicateEdge
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.CrystalFacetWhite
import com.example.ui.theme.EmberBright
import com.example.ui.theme.EmberCore
import com.example.ui.theme.GlassAqua
import com.example.ui.theme.GlassBlueCartoon
import com.example.ui.theme.GlassDropShadow
import com.example.ui.theme.GlassQuartzFrosted
import com.example.ui.theme.GlassRastaYellow
import com.example.ui.theme.GlassWater
import com.example.ui.theme.HerbDeepGreen
import com.example.ui.theme.HerbGreen
import com.example.ui.theme.HerbTrichome
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HoloGold
import com.example.ui.theme.HoloRose
import com.example.ui.theme.SeshHeady
import com.example.ui.theme.SmokeSoftWisp
import com.example.ui.theme.WalnutTrayDark

/**
 * Renders photorealistic blown borosilicate glass Bongs, Hand Pipes, Dab Rigs, and
 * Nectar Collectors with layered wall refraction, specular glass highlights, frosted joints,
 * water meniscus & bubbles, and subtle rising vapor wisps.
 */
fun DrawScope.drawUniqueCartoonGlass(
    cardId: String,
    artStyleTag: String = "",
    hasPackedFlower: Boolean = false,
    isBowlReady: Boolean = false,
    deadWeedCursed: Boolean = false,
    bubblePhase: Float = 0.4f,
    isHeating: Boolean = false,
    isHeatedReady: Boolean = false,
    heatPulse: Float = 0.8f
) {
    val tag = artStyleTag.ifBlank { inferLegacyGlassStyle(cardId) }
    val parts = tag.split(":")
    val form = parts.getOrNull(0).orEmpty()

    when {
        form.startsWith("BONG_") -> {
            val perc = parts.getOrNull(1) ?: "NONE"
            val glassTint = resolveCartoonColor(parts.getOrNull(2).orEmpty(), GlassBlueCartoon)
            val accentTint = resolveCartoonColor(parts.getOrNull(3).orEmpty(), GlassAqua)
            drawBorosilicateBong(
                shape = form,
                perc = perc,
                glassTint = glassTint,
                accentTint = accentTint,
                isRasta = parts.getOrNull(2) == "RASTA",
                isHeady = parts.getOrNull(3) == "HEADY" || cardId.contains("heady"),
                hasPackedFlower = hasPackedFlower,
                isBowlReady = isBowlReady,
                deadWeedCursed = deadWeedCursed,
                bubblePhase = bubblePhase
            )
        }
        form.startsWith("PIPE_") -> {
            val bodyColor = resolveCartoonColor(parts.getOrNull(1).orEmpty(), GlassBlueCartoon)
            val stripeColor = resolveCartoonColor(parts.getOrNull(2).orEmpty(), GlassAqua)
            drawBorosilicatePipe(
                shape = form,
                bodyColor = bodyColor,
                stripeColor = stripeColor,
                isRasta = parts.getOrNull(1) == "RASTA",
                isHeady = parts.getOrNull(2) == "HEADY" || cardId.contains("heady"),
                hasPackedFlower = hasPackedFlower,
                isBowlReady = isBowlReady,
                deadWeedCursed = deadWeedCursed
            )
        }
        form.startsWith("RIG_") -> {
            val bodyColor = resolveCartoonColor(parts.getOrNull(1).orEmpty(), GlassBlueCartoon)
            val trimColor = resolveCartoonColor(parts.getOrNull(2).orEmpty(), GlassAqua)
            drawStylizedRig(
                shape = form,
                bodyColor = bodyColor,
                trimColor = trimColor,
                isRasta = parts.getOrNull(1) == "RASTA",
                isHeady = parts.getOrNull(2) == "HEADY" || cardId.contains("heady"),
                bubblePhase = bubblePhase
            )
        }
        form.startsWith("NECTAR_") -> {
            val bodyColor = resolveCartoonColor(parts.getOrNull(1).orEmpty(), GlassBlueCartoon)
            val trimColor = resolveCartoonColor(parts.getOrNull(2).orEmpty(), GlassAqua)
            drawStylizedNectar(
                shape = form,
                bodyColor = bodyColor,
                trimColor = trimColor,
                isHeady = parts.getOrNull(2) == "HEADY" || cardId.contains("heady"),
                isHeating = isHeating,
                isHeatedReady = isHeatedReady,
                heatPulse = heatPulse
            )
        }
        else -> drawBorosilicateBong(
            shape = "BONG_BEAKER",
            perc = "NONE",
            glassTint = GlassBlueCartoon,
            accentTint = GlassAqua,
            isRasta = false,
            isHeady = false,
            hasPackedFlower = hasPackedFlower,
            isBowlReady = isBowlReady,
            deadWeedCursed = deadWeedCursed,
            bubblePhase = bubblePhase
        )
    }
}

private fun inferLegacyGlassStyle(cardId: String): String = when {
    cardId.contains("bong") -> "BONG_BEAKER:NONE:BLUE:AQUA"
    cardId.contains("pipe") -> "PIPE_SPOON:COBALT:AQUA"
    cardId.contains("rig") -> "RIG_EGG:BLUE:AQUA"
    cardId.contains("nectar") -> "NECTAR_STRAW:BLUE:AQUA"
    cardId.contains("banger") -> "BANGER_FLAT:CLEAR:AQUA"
    cardId.contains("slurper") -> "SLURPER_STD:CLEAR:PINK"
    else -> "BONG_BEAKER:NONE:BLUE:AQUA"
}

private fun DrawScope.drawBorosilicateBong(
    shape: String,
    perc: String,
    glassTint: Color,
    accentTint: Color,
    isRasta: Boolean,
    isHeady: Boolean,
    hasPackedFlower: Boolean,
    isBowlReady: Boolean,
    deadWeedCursed: Boolean,
    bubblePhase: Float
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.42f
    val wallW = (size.minDimension * 0.022f).coerceIn(1.1f, 2.2f)
    val wallStroke = Stroke(width = wallW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val neckW = w * 0.19f
    val baseW = when (shape) {
        "BONG_STRAIGHT" -> w * 0.30f
        "BONG_INLINE" -> w * 0.56f
        "BONG_FLASK" -> w * 0.50f
        else -> w * 0.52f
    }
    val topY = h * 0.14f
    val midY = h * 0.52f
    val botY = h * 0.89f

    // Grounded tabletop contact shadow
    drawOval(
        color = GlassDropShadow.copy(alpha = 0.55f),
        topLeft = Offset(cx - baseW * 0.56f, botY - h * 0.03f),
        size = Size(baseW * 1.12f, h * 0.10f)
    )

    if (isHeady) {
        drawCircle(
            brush = Brush.radialGradient(listOf(SeshHeady.copy(alpha = 0.26f), HoloCyan.copy(alpha = 0.12f), Color.Transparent)),
            radius = size.minDimension * 0.48f,
            center = Offset(cx, h * 0.54f)
        )
    }

    if (isBowlReady) {
        drawCartoonSmokePlume(
            start = Offset(cx, topY),
            widthSpan = w * 0.30f,
            heightSpan = h * 0.15f,
            tint = SmokeSoftWisp.copy(alpha = 0.72f),
            accent = accentTint
        )
    }

    val bodyPath = Path().apply {
        when (shape) {
            "BONG_STRAIGHT" -> {
                moveTo(cx - neckW * 0.55f, topY)
                lineTo(cx + neckW * 0.55f, topY)
                lineTo(cx + neckW * 0.55f, botY - h * 0.04f)
                lineTo(cx + baseW * 0.62f, botY)
                lineTo(cx - baseW * 0.62f, botY)
                lineTo(cx - neckW * 0.55f, botY - h * 0.04f)
                close()
            }
            "BONG_FLASK", "BONG_SWISS" -> {
                moveTo(cx - neckW * 0.48f, topY)
                lineTo(cx + neckW * 0.48f, topY)
                lineTo(cx + neckW * 0.48f, h * 0.46f)
                cubicTo(cx + baseW * 0.64f, h * 0.56f, cx + baseW * 0.64f, botY, cx, botY)
                cubicTo(cx - baseW * 0.64f, botY, cx - baseW * 0.64f, h * 0.56f, cx - neckW * 0.48f, h * 0.46f)
                close()
            }
            "BONG_ZONG" -> {
                moveTo(cx - neckW * 0.45f, topY)
                lineTo(cx + neckW * 0.45f, topY)
                lineTo(cx + neckW * 0.15f, h * 0.30f)
                lineTo(cx + neckW * 0.72f, h * 0.45f)
                lineTo(cx + baseW * 0.48f, botY - h * 0.04f)
                quadraticTo(cx, botY + h * 0.03f, cx - baseW * 0.48f, botY - h * 0.04f)
                lineTo(cx - neckW * 0.15f, h * 0.46f)
                lineTo(cx - neckW * 0.75f, h * 0.30f)
                close()
            }
            "BONG_INLINE" -> {
                moveTo(cx - neckW * 0.46f, topY)
                lineTo(cx + neckW * 0.46f, topY)
                lineTo(cx + neckW * 0.46f, h * 0.64f)
                lineTo(cx + baseW * 0.54f, h * 0.64f)
                lineTo(cx + baseW * 0.54f, botY)
                lineTo(cx - baseW * 0.54f, botY)
                lineTo(cx - baseW * 0.54f, h * 0.64f)
                lineTo(cx - neckW * 0.46f, h * 0.64f)
                close()
            }
            "BONG_DOUBLE", "BONG_CROWN" -> {
                moveTo(cx - neckW * 0.50f, topY)
                lineTo(cx + neckW * 0.50f, topY)
                lineTo(cx + neckW * 0.50f, h * 0.36f)
                cubicTo(cx + neckW * 0.95f, h * 0.42f, cx + neckW * 0.95f, h * 0.54f, cx + neckW * 0.50f, h * 0.58f)
                lineTo(cx + baseW * 0.52f, botY - h * 0.04f)
                quadraticTo(cx, botY + h * 0.03f, cx - baseW * 0.52f, botY - h * 0.04f)
                lineTo(cx - neckW * 0.50f, h * 0.58f)
                cubicTo(cx - neckW * 0.95f, h * 0.54f, cx - neckW * 0.95f, h * 0.42f, cx - neckW * 0.50f, h * 0.36f)
                close()
            }
            else -> {
                moveTo(cx - neckW * 0.5f, topY)
                lineTo(cx + neckW * 0.5f, topY)
                lineTo(cx + neckW * 0.5f, midY)
                lineTo(cx + baseW * 0.5f, botY - h * 0.05f)
                quadraticTo(cx, botY + h * 0.03f, cx - baseW * 0.5f, botY - h * 0.05f)
                lineTo(cx - neckW * 0.5f, midY)
                close()
            }
        }
    }

    // Translucent cylindrical borosilicate glass body
    drawPath(
        path = bodyPath,
        brush = Brush.horizontalGradient(
            listOf(
                glassTint.copy(alpha = 0.52f),
                BorosilicateEdge.copy(alpha = 0.16f),
                accentTint.copy(alpha = 0.32f),
                glassTint.copy(alpha = 0.48f)
            )
        )
    )

    // Thick clear glass puck foot at base
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(BorosilicateEdge.copy(alpha = 0.52f), glassTint.copy(alpha = 0.32f), BorosilicateEdge.copy(alpha = 0.48f))),
        topLeft = Offset(cx - baseW * 0.52f, botY - h * 0.04f),
        size = Size(baseW * 1.04f, h * 0.055f),
        cornerRadius = CornerRadius(6f)
    )

    // Realistic water chamber & curved meniscus surface
    val waterTop = h * 0.69f
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(GlassWater.copy(alpha = 0.55f), HoloCyan.copy(alpha = 0.34f))),
        topLeft = Offset(cx - baseW * 0.42f, waterTop),
        size = Size(baseW * 0.84f, botY - waterTop - h * 0.035f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawLine(
        color = CrystalFacetWhite.copy(alpha = 0.72f),
        start = Offset(cx - baseW * 0.36f, waterTop + 2f),
        end = Offset(cx + baseW * 0.36f, waterTop + 2f),
        strokeWidth = 1.6f
    )
    for (b in 0..4) {
        val bp = (bubblePhase + b * 0.21f) % 1f
        val bx = cx + (b - 2f) * baseW * 0.11f
        val by = botY - h * 0.06f - bp * h * 0.14f
        val br = size.minDimension * (0.018f + (b % 2) * 0.008f)
        drawCircle(BorosilicateEdge.copy(alpha = (1f - bp) * 0.75f), radius = br, center = Offset(bx, by), style = Stroke(1.1f))
    }

    // Internal Perc details in realistic quartz/borosilicate
    when (perc) {
        "ICE" -> {
            for (iy in listOf(h * 0.24f, h * 0.33f)) {
                drawRoundRect(GlassAqua.copy(alpha = 0.52f), Offset(cx - neckW * 0.30f, iy), Size(neckW * 0.60f, neckW * 0.42f), CornerRadius(4f))
                drawRoundRect(CrystalFacetWhite.copy(alpha = 0.65f), Offset(cx - neckW * 0.30f, iy), Size(neckW * 0.60f, neckW * 0.42f), CornerRadius(4f), style = Stroke(1f))
            }
        }
        "HONEYCOMB", "TURBINE" -> {
            val count = if (perc == "HONEYCOMB") 3 else 1
            for (i in 0 until count) {
                val py = h * (0.44f + i * 0.08f)
                drawLine(accentTint.copy(alpha = 0.85f), Offset(cx - neckW * 0.46f, py), Offset(cx + neckW * 0.46f, py), strokeWidth = 3.5f, cap = StrokeCap.Round)
            }
        }
        "TREE", "SHOWER", "MATRIX", "INLINE" -> {
            drawRoundRect(BorosilicateEdge.copy(alpha = 0.65f), Offset(cx - neckW * 0.40f, h * 0.48f), Size(neckW * 0.80f, h * 0.07f), CornerRadius(3f))
            for (a in -1..1) {
                drawLine(accentTint.copy(alpha = 0.8f), Offset(cx + a * neckW * 0.24f, h * 0.55f), Offset(cx + a * neckW * 0.24f, h * 0.67f), strokeWidth = 2.2f)
            }
        }
        "COIL" -> {
            for (c in 0..3) {
                val cy = h * (0.24f + c * 0.07f)
                drawArc(accentTint.copy(alpha = 0.85f), 0f, 180f, false, Offset(cx - neckW * 0.36f, cy), Size(neckW * 0.72f, h * 0.05f), style = Stroke(3f))
            }
        }
        "SWISS" -> {
            drawCircle(GlassDropShadow.copy(alpha = 0.55f), radius = neckW * 0.14f, center = Offset(cx - neckW * 0.18f, h * 0.62f))
            drawCircle(BorosilicateEdge.copy(alpha = 0.7f), radius = neckW * 0.14f, center = Offset(cx - neckW * 0.18f, h * 0.62f), style = Stroke(1.3f))
            drawCircle(GlassDropShadow.copy(alpha = 0.55f), radius = neckW * 0.14f, center = Offset(cx + neckW * 0.20f, h * 0.66f))
            drawCircle(BorosilicateEdge.copy(alpha = 0.7f), radius = neckW * 0.14f, center = Offset(cx + neckW * 0.20f, h * 0.66f), style = Stroke(1.3f))
        }
    }

    if (isRasta) {
        drawLine(GlassRastaYellow.copy(alpha = 0.75f), Offset(cx - baseW * 0.28f, h * 0.64f), Offset(cx + baseW * 0.28f, h * 0.64f), strokeWidth = 2.5f)
        drawLine(HerbGreen.copy(alpha = 0.75f), Offset(cx - baseW * 0.32f, h * 0.70f), Offset(cx + baseW * 0.32f, h * 0.70f), strokeWidth = 2.5f)
    }

    if (isHeady || shape == "BONG_CROWN") {
        drawCircle(
            brush = Brush.radialGradient(listOf(CrystalFacetWhite, HoloGold, SeshHeady)),
            radius = baseW * 0.09f,
            center = Offset(cx, h * 0.56f)
        )
        drawCircle(BrassRimGold, radius = baseW * 0.095f, center = Offset(cx, h * 0.56f), style = Stroke(1.2f))
    }

    // Borosilicate glass walls + double curved specular refraction streaks
    drawPath(bodyPath, color = BorosilicateEdge.copy(alpha = 0.68f), style = wallStroke)
    drawLine(
        color = Color.White.copy(alpha = 0.78f),
        start = Offset(cx - neckW * 0.32f, topY + h * 0.05f),
        end = Offset(cx - neckW * 0.32f, midY - h * 0.02f),
        strokeWidth = wallW * 1.15f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color.White.copy(alpha = 0.56f),
        start = Offset(cx - neckW * 0.30f, midY + h * 0.04f),
        end = Offset(cx - baseW * 0.36f, botY - h * 0.08f),
        strokeWidth = wallW * 1.1f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = BorosilicateEdge.copy(alpha = 0.45f),
        start = Offset(cx + neckW * 0.34f, topY + h * 0.08f),
        end = Offset(cx + neckW * 0.34f, midY),
        strokeWidth = wallW * 0.7f,
        cap = StrokeCap.Round
    )

    // Flared borosilicate mouthpiece rim
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(accentTint.copy(alpha = 0.75f), BorosilicateEdge.copy(alpha = 0.85f), accentTint.copy(alpha = 0.75f))),
        topLeft = Offset(cx - neckW * 0.64f, topY - h * 0.02f),
        size = Size(neckW * 1.28f, h * 0.052f),
        cornerRadius = CornerRadius(8f)
    )
    drawRoundRect(BorosilicateEdge.copy(alpha = 0.7f), Offset(cx - neckW * 0.64f, topY - h * 0.02f), Size(neckW * 1.28f, h * 0.052f), CornerRadius(8f), style = Stroke(1.2f))

    // Frosted 14mm Ground-Glass Joint + Downstem + Slide Bowl
    val bowlX = cx + baseW * 0.58f
    val bowlY = h * 0.49f
    drawLine(BorosilicateEdge.copy(alpha = 0.55f), Offset(cx + neckW * 0.40f, h * 0.72f), Offset(bowlX, bowlY), strokeWidth = wallW * 3.4f, cap = StrokeCap.Round)
    drawLine(glassTint.copy(alpha = 0.62f), Offset(cx + neckW * 0.40f, h * 0.72f), Offset(bowlX, bowlY), strokeWidth = wallW * 2.0f, cap = StrokeCap.Round)
    drawLine(GlassQuartzFrosted.copy(alpha = 0.82f), Offset(bowlX - w * 0.05f, bowlY + h * 0.03f), Offset(bowlX, bowlY), strokeWidth = wallW * 3.8f, cap = StrokeCap.Round)

    val bowlW = w * 0.16f
    val bowlPath = Path().apply {
        moveTo(bowlX - bowlW * 0.5f, bowlY - h * 0.055f)
        lineTo(bowlX + bowlW * 0.5f, bowlY - h * 0.055f)
        lineTo(bowlX + bowlW * 0.22f, bowlY + h * 0.055f)
        lineTo(bowlX - bowlW * 0.22f, bowlY + h * 0.055f)
        close()
    }
    drawPath(bowlPath, brush = Brush.horizontalGradient(listOf(accentTint.copy(alpha = 0.85f), BorosilicateEdge.copy(alpha = 0.7f))))
    drawPath(bowlPath, color = BorosilicateEdge.copy(alpha = 0.75f), style = wallStroke)

    if (hasPackedFlower) {
        val herb = if (deadWeedCursed) AshGray else HerbGreen
        drawOval(
            brush = Brush.radialGradient(listOf(HerbTrichome, herb, HerbDeepGreen)),
            topLeft = Offset(bowlX - w * 0.06f, bowlY - h * 0.095f),
            size = Size(w * 0.12f, h * 0.055f)
        )
        if (isBowlReady) {
            drawCircle(
                brush = Brush.radialGradient(listOf(EmberCore, EmberBright.copy(alpha = 0.85f), Color.Transparent)),
                radius = w * 0.075f,
                center = Offset(bowlX, bowlY - h * 0.075f)
            )
        }
    }
}

private fun DrawScope.drawBorosilicatePipe(
    shape: String,
    bodyColor: Color,
    stripeColor: Color,
    isRasta: Boolean,
    isHeady: Boolean,
    hasPackedFlower: Boolean,
    isBowlReady: Boolean,
    deadWeedCursed: Boolean
) {
    val w = size.width
    val h = size.height
    val wallW = (size.minDimension * 0.025f).coerceIn(1.2f, 2.4f)
    val bowlCenter = Offset(w * 0.30f, h * 0.58f)

    if (isHeady) {
        drawCircle(
            brush = Brush.radialGradient(listOf(SeshHeady.copy(alpha = 0.28f), HoloRose.copy(alpha = 0.12f), Color.Transparent)),
            radius = size.minDimension * 0.44f,
            center = Offset(w * 0.5f, h * 0.54f)
        )
    }

    when (shape) {
        "PIPE_CHILLUM", "PIPE_STEAM" -> {
            val thick = if (shape == "PIPE_STEAM") wallW * 7f else wallW * 4.8f
            val p1 = Offset(w * 0.16f, h * 0.64f)
            val p2 = Offset(w * 0.84f, h * 0.36f)
            if (isBowlReady) drawCartoonSmokePlume(p2, w * 0.24f, h * 0.14f, SmokeSoftWisp, stripeColor)
            drawLine(BorosilicateEdge.copy(alpha = 0.55f), p1, p2, strokeWidth = thick + wallW * 1.4f, cap = StrokeCap.Round)
            drawLine(bodyColor.copy(alpha = 0.72f), p1, p2, strokeWidth = thick, cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.58f), Offset(p1.x, p1.y - thick * 0.22f), Offset(p2.x, p2.y - thick * 0.22f), strokeWidth = wallW, cap = StrokeCap.Round)
            if (isRasta) drawLine(GlassRastaYellow.copy(alpha = 0.8f), p1, p2, strokeWidth = thick * 0.26f, cap = StrokeCap.Round)
            if (hasPackedFlower) {
                drawCircle(if (deadWeedCursed) AshGray else HerbGreen, radius = w * 0.068f, center = p1)
                if (isBowlReady) drawCircle(EmberBright, radius = w * 0.088f, center = p1, style = Stroke(2f))
            }
        }
        else -> {
            val stemEnd = Offset(w * 0.82f, if (shape == "PIPE_SHERLOCK") h * 0.24f else h * 0.46f)
            if (isBowlReady) drawCartoonSmokePlume(stemEnd, w * 0.22f, h * 0.14f, SmokeSoftWisp, stripeColor)
            if (shape == "PIPE_HAMMER" || shape == "PIPE_SIDECAR") {
                val baseX = if (shape == "PIPE_HAMMER") bowlCenter.x - w * 0.08f else bowlCenter.x + w * 0.04f
                drawRoundRect(bodyColor.copy(alpha = 0.65f), Offset(baseX, bowlCenter.y), Size(w * 0.16f, h * 0.28f), CornerRadius(8f))
                drawRoundRect(BorosilicateEdge.copy(alpha = 0.68f), Offset(baseX, bowlCenter.y), Size(w * 0.16f, h * 0.28f), CornerRadius(8f), style = Stroke(wallW))
            }
            val stemPath = Path().apply {
                moveTo(bowlCenter.x, bowlCenter.y)
                if (shape == "PIPE_SHERLOCK") {
                    cubicTo(w * 0.50f, h * 0.82f, w * 0.62f, h * 0.20f, stemEnd.x, stemEnd.y)
                } else {
                    lineTo(stemEnd.x, stemEnd.y)
                }
            }
            drawPath(stemPath, color = BorosilicateEdge.copy(alpha = 0.56f), style = Stroke(width = wallW * 6f, cap = StrokeCap.Round))
            drawPath(stemPath, color = bodyColor.copy(alpha = 0.72f), style = Stroke(width = wallW * 4.4f, cap = StrokeCap.Round))
            drawPath(stemPath, color = stripeColor.copy(alpha = 0.70f), style = Stroke(width = wallW * 1.4f, cap = StrokeCap.Round))

            val r = size.minDimension * 0.20f
            drawCircle(brush = Brush.radialGradient(listOf(BorosilicateEdge.copy(alpha = 0.5f), bodyColor.copy(alpha = 0.82f))), radius = r, center = bowlCenter)
            drawCircle(BorosilicateEdge.copy(alpha = 0.72f), radius = r, center = bowlCenter, style = Stroke(wallW))
            drawCircle(WalnutTrayDark, radius = r * 0.50f, center = bowlCenter)
            if (hasPackedFlower) {
                drawCircle(if (deadWeedCursed) AshGray else HerbGreen, radius = r * 0.46f, center = bowlCenter)
                if (isBowlReady) {
                    drawCircle(
                        brush = Brush.radialGradient(listOf(EmberCore, EmberBright, Color.Transparent)),
                        radius = r * 0.72f,
                        center = bowlCenter
                    )
                }
            }
        }
    }
}
