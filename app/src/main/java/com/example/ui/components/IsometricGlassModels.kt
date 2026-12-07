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
import androidx.compose.ui.unit.dp
import com.example.model.StashCard
import com.example.ui.theme.AshGray
import com.example.ui.theme.BorosilicateEdge
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.BudOrangeHairs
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
 * Renders an individual 3D isometric borosilicate Bong or Hand Pipe model directly on the
 * playmat using the exact piece card's artStyleTag shape, perc, glass tint, and packed flower strain.
 */
fun DrawScope.drawIsometricGlassPiece(
    cardId: String,
    artStyleTag: String,
    packedFlower: StashCard?,
    isBowlReady: Boolean,
    deadWeedCursed: Boolean,
    bubblePhase: Float
) {
    val tag = artStyleTag.ifBlank {
        if (cardId.contains("pipe")) "PIPE_SPOON:COBALT:AQUA" else "BONG_BEAKER:NONE:BLUE:AQUA"
    }
    val parts = tag.split(":")
    val form = parts.getOrNull(0).orEmpty()

    if (form.startsWith("PIPE_")) {
        val body = resolveCartoonColor(parts.getOrNull(1).orEmpty(), GlassBlueCartoon)
        val stripe = resolveCartoonColor(parts.getOrNull(2).orEmpty(), GlassAqua)
        drawIsoPipe(
            cardId = cardId,
            shape = form,
            bodyColor = body,
            stripeColor = stripe,
            isRasta = parts.getOrNull(1) == "RASTA",
            isHeady = parts.getOrNull(2) == "HEADY" || cardId.contains("heady"),
            packedFlower = packedFlower,
            isBowlReady = isBowlReady,
            deadWeedCursed = deadWeedCursed
        )
    } else {
        val perc = parts.getOrNull(1) ?: "NONE"
        val glassTint = resolveCartoonColor(parts.getOrNull(2).orEmpty(), GlassBlueCartoon)
        val accentTint = resolveCartoonColor(parts.getOrNull(3).orEmpty(), GlassAqua)
        drawIsoBong(
            cardId = cardId,
            shape = form,
            perc = perc,
            glassTint = glassTint,
            accentTint = accentTint,
            isRasta = parts.getOrNull(2) == "RASTA",
            isHeady = parts.getOrNull(3) == "HEADY" || cardId.contains("heady"),
            packedFlower = packedFlower,
            isBowlReady = isBowlReady,
            deadWeedCursed = deadWeedCursed,
            bubblePhase = bubblePhase
        )
    }
}

private fun DrawScope.drawIsoBong(
    cardId: String,
    shape: String,
    perc: String,
    glassTint: Color,
    accentTint: Color,
    isRasta: Boolean,
    isHeady: Boolean,
    packedFlower: StashCard?,
    isBowlReady: Boolean,
    deadWeedCursed: Boolean,
    bubblePhase: Float
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.44f
    val wallW = (size.minDimension * 0.024f).coerceIn(1.1f, 2.2f)
    val wallStroke = Stroke(width = wallW, cap = StrokeCap.Round, join = StrokeJoin.Round)

    val neckR = w * 0.11f
    val baseR = when (shape) {
        "BONG_STRAIGHT" -> w * 0.17f
        "BONG_INLINE" -> w * 0.28f
        "BONG_FLASK", "BONG_SWISS" -> w * 0.25f
        else -> w * 0.26f
    }
    val topY = h * 0.16f
    val midY = h * 0.50f
    val botY = h * 0.86f
    val baseIsoRy = baseR * 0.36f
    val neckIsoRy = neckR * 0.42f

    // Elliptical cast shadow on the playmat
    drawOval(
        color = GlassDropShadow.copy(alpha = 0.58f),
        topLeft = Offset(cx - baseR * 1.05f + 2.dp.toPx(), botY - baseIsoRy + 2.5.dp.toPx()),
        size = Size(baseR * 2.22f, baseIsoRy * 2.2f)
    )

    if (isHeady) {
        drawCircle(
            brush = Brush.radialGradient(listOf(SeshHeady.copy(alpha = 0.26f), HoloCyan.copy(alpha = 0.10f), Color.Transparent)),
            radius = size.minDimension * 0.44f,
            center = Offset(cx, h * 0.54f)
        )
    }

    if (isBowlReady) {
        drawCartoonSmokePlume(
            start = Offset(cx, topY - 2.dp.toPx()),
            widthSpan = w * 0.28f,
            heightSpan = h * 0.18f,
            tint = SmokeSoftWisp.copy(alpha = 0.78f),
            accent = accentTint
        )
    }

    // 3D Glass Puck Base (bottom ellipse + cylinder wall + top rim)
    drawOval(
        brush = Brush.horizontalGradient(listOf(glassTint.copy(alpha = 0.75f), BorosilicateEdge.copy(alpha = 0.55f), glassTint.copy(alpha = 0.72f))),
        topLeft = Offset(cx - baseR * 1.06f, botY - baseIsoRy * 0.8f),
        size = Size(baseR * 2.12f, baseIsoRy * 2.0f)
    )
    drawOval(
        color = BorosilicateEdge.copy(alpha = 0.78f),
        topLeft = Offset(cx - baseR * 1.06f, botY - baseIsoRy * 0.8f),
        size = Size(baseR * 2.12f, baseIsoRy * 2.0f),
        style = Stroke(wallW)
    )

    // Main 3D Glass Body Silhouette with curved bottom ellipse
    val bodyPath = Path().apply {
        when (shape) {
            "BONG_STRAIGHT" -> {
                moveTo(cx - neckR, topY)
                lineTo(cx + neckR, topY)
                lineTo(cx + neckR, botY - baseIsoRy * 0.4f)
                quadraticTo(cx, botY + baseIsoRy * 1.0f, cx - neckR, botY - baseIsoRy * 0.4f)
                close()
            }
            "BONG_FLASK", "BONG_SWISS" -> {
                moveTo(cx - neckR * 0.9f, topY)
                lineTo(cx + neckR * 0.9f, topY)
                lineTo(cx + neckR * 0.9f, h * 0.44f)
                cubicTo(cx + baseR * 1.12f, h * 0.54f, cx + baseR * 1.06f, botY, cx, botY + baseIsoRy * 0.7f)
                cubicTo(cx - baseR * 1.06f, botY, cx - baseR * 1.12f, h * 0.54f, cx - neckR * 0.9f, h * 0.44f)
                close()
            }
            "BONG_ZONG" -> {
                moveTo(cx - neckR * 0.9f, topY)
                lineTo(cx + neckR * 0.9f, topY)
                lineTo(cx + neckR * 0.25f, h * 0.30f)
                lineTo(cx + neckR * 1.4f, h * 0.45f)
                lineTo(cx + baseR * 0.92f, botY - baseIsoRy * 0.2f)
                quadraticTo(cx, botY + baseIsoRy * 0.9f, cx - baseR * 0.92f, botY - baseIsoRy * 0.2f)
                lineTo(cx - neckR * 0.28f, h * 0.46f)
                lineTo(cx - neckR * 1.38f, h * 0.30f)
                close()
            }
            "BONG_INLINE" -> {
                moveTo(cx - neckR * 0.9f, topY)
                lineTo(cx + neckR * 0.9f, topY)
                lineTo(cx + neckR * 0.9f, h * 0.62f)
                lineTo(cx + baseR * 0.96f, h * 0.62f)
                lineTo(cx + baseR * 0.96f, botY - baseIsoRy * 0.2f)
                quadraticTo(cx, botY + baseIsoRy * 0.8f, cx - baseR * 0.96f, botY - baseIsoRy * 0.2f)
                lineTo(cx - baseR * 0.96f, h * 0.62f)
                lineTo(cx - neckR * 0.9f, h * 0.62f)
                close()
            }
            "BONG_DOUBLE", "BONG_CROWN" -> {
                moveTo(cx - neckR, topY)
                lineTo(cx + neckR, topY)
                lineTo(cx + neckR, h * 0.36f)
                cubicTo(cx + neckR * 1.8f, h * 0.42f, cx + neckR * 1.8f, h * 0.54f, cx + neckR, h * 0.58f)
                lineTo(cx + baseR * 0.95f, botY - baseIsoRy * 0.2f)
                quadraticTo(cx, botY + baseIsoRy * 0.9f, cx - baseR * 0.95f, botY - baseIsoRy * 0.2f)
                lineTo(cx - neckR, h * 0.58f)
                cubicTo(cx - neckR * 1.8f, h * 0.54f, cx - neckR * 1.8f, h * 0.42f, cx - neckR, h * 0.36f)
                close()
            }
            else -> { // Classic 3D Beaker Bong
                moveTo(cx - neckR, topY)
                lineTo(cx + neckR, topY)
                lineTo(cx + neckR, midY)
                lineTo(cx + baseR * 0.96f, botY - baseIsoRy * 0.2f)
                quadraticTo(cx, botY + baseIsoRy * 0.95f, cx - baseR * 0.96f, botY - baseIsoRy * 0.2f)
                lineTo(cx - neckR, midY)
                close()
            }
        }
    }

    // 3D Cylindrical Shading on Glass Body
    drawPath(
        path = bodyPath,
        brush = Brush.horizontalGradient(
            listOf(
                glassTint.copy(alpha = 0.62f),
                BorosilicateEdge.copy(alpha = 0.20f),
                accentTint.copy(alpha = 0.34f),
                glassTint.copy(alpha = 0.58f)
            ),
            startX = cx - baseR,
            endX = cx + baseR
        )
    )

    // 3D Isometric Water Chamber & Curved Elliptical Water Surface Meniscus
    val waterTop = h * 0.67f
    val waterW = if (shape == "BONG_STRAIGHT") neckR * 1.78f else baseR * 1.62f
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(GlassWater.copy(alpha = 0.60f), HoloCyan.copy(alpha = 0.38f))),
        topLeft = Offset(cx - waterW * 0.5f, waterTop),
        size = Size(waterW, botY - waterTop),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawOval(
        brush = Brush.radialGradient(listOf(CrystalFacetWhite.copy(alpha = 0.72f), GlassWater.copy(alpha = 0.55f))),
        topLeft = Offset(cx - waterW * 0.46f, waterTop - baseIsoRy * 0.45f),
        size = Size(waterW * 0.92f, baseIsoRy * 1.0f)
    )
    drawOval(
        color = CrystalFacetWhite.copy(alpha = 0.75f),
        topLeft = Offset(cx - waterW * 0.46f, waterTop - baseIsoRy * 0.45f),
        size = Size(waterW * 0.92f, baseIsoRy * 1.0f),
        style = Stroke(1.1f)
    )

    // Animated rising bubbles inside water chamber
    for (b in 0..4) {
        val bp = (bubblePhase + b * 0.21f) % 1f
        val bx = cx + (b - 2f) * waterW * 0.14f
        val by = botY - h * 0.04f - bp * h * 0.14f
        val br = size.minDimension * (0.018f + (b % 2) * 0.008f)
        drawCircle(BorosilicateEdge.copy(alpha = (1f - bp) * 0.80f), radius = br, center = Offset(bx, by), style = Stroke(1.1f))
    }

    // Internal 3D Perc Elements
    when (perc) {
        "ICE" -> {
            for (iy in listOf(h * 0.24f, h * 0.33f)) {
                drawRoundRect(GlassAqua.copy(alpha = 0.55f), Offset(cx - neckR * 0.56f, iy), Size(neckR * 1.12f, neckR * 0.75f), CornerRadius(3f))
                drawRoundRect(CrystalFacetWhite.copy(alpha = 0.7f), Offset(cx - neckR * 0.56f, iy), Size(neckR * 1.12f, neckR * 0.75f), CornerRadius(3f), style = Stroke(1f))
            }
        }
        "HONEYCOMB", "TURBINE" -> {
            val count = if (perc == "HONEYCOMB") 2 else 1
            for (i in 0 until count) {
                val py = h * (0.43f + i * 0.08f)
                drawOval(accentTint.copy(alpha = 0.80f), Offset(cx - neckR * 0.84f, py - neckIsoRy * 0.4f), Size(neckR * 1.68f, neckIsoRy * 0.9f))
                drawOval(BorosilicateEdge.copy(alpha = 0.8f), Offset(cx - neckR * 0.84f, py - neckIsoRy * 0.4f), Size(neckR * 1.68f, neckIsoRy * 0.9f), style = Stroke(1f))
            }
        }
        "TREE", "SHOWER", "MATRIX", "INLINE" -> {
            drawOval(BorosilicateEdge.copy(alpha = 0.68f), Offset(cx - neckR * 0.78f, h * 0.47f), Size(neckR * 1.56f, neckIsoRy))
            for (a in -1..1) {
                drawLine(accentTint.copy(alpha = 0.85f), Offset(cx + a * neckR * 0.44f, h * 0.50f), Offset(cx + a * neckR * 0.44f, h * 0.64f), strokeWidth = 2.1f)
            }
        }
        "COIL" -> {
            for (c in 0..3) {
                val cy = h * (0.24f + c * 0.07f)
                drawArc(accentTint.copy(alpha = 0.88f), 0f, 180f, false, Offset(cx - neckR * 0.68f, cy), Size(neckR * 1.36f, neckIsoRy), style = Stroke(2.6f))
            }
        }
        "SWISS" -> {
            drawCircle(GlassDropShadow.copy(alpha = 0.58f), radius = neckR * 0.26f, center = Offset(cx - neckR * 0.35f, h * 0.60f))
            drawCircle(BorosilicateEdge.copy(alpha = 0.75f), radius = neckR * 0.26f, center = Offset(cx - neckR * 0.35f, h * 0.60f), style = Stroke(1.2f))
            drawCircle(GlassDropShadow.copy(alpha = 0.58f), radius = neckR * 0.26f, center = Offset(cx + neckR * 0.38f, h * 0.64f))
            drawCircle(BorosilicateEdge.copy(alpha = 0.75f), radius = neckR * 0.26f, center = Offset(cx + neckR * 0.38f, h * 0.64f), style = Stroke(1.2f))
        }
    }

    if (isRasta) {
        drawArc(GlassRastaYellow.copy(alpha = 0.82f), 0f, 180f, false, Offset(cx - baseR * 0.55f, h * 0.58f), Size(baseR * 1.1f, baseIsoRy), style = Stroke(2.4f))
        drawArc(HerbGreen.copy(alpha = 0.82f), 0f, 180f, false, Offset(cx - baseR * 0.62f, h * 0.64f), Size(baseR * 1.24f, baseIsoRy), style = Stroke(2.4f))
    }

    if (isHeady || shape == "BONG_CROWN") {
        drawCircle(Brush.radialGradient(listOf(CrystalFacetWhite, HoloGold, SeshHeady)), radius = baseR * 0.18f, center = Offset(cx, h * 0.55f))
        drawCircle(BrassRimGold, radius = baseR * 0.19f, center = Offset(cx, h * 0.55f), style = Stroke(1.1f))
    }

    drawBongArtisanAccents(
        cardId = cardId,
        cx = cx,
        neckR = neckR,
        baseR = baseR,
        topY = topY,
        midY = midY,
        botY = botY,
        glassTint = glassTint,
        accentTint = accentTint,
        isHeady = isHeady
    )

    // Outer borosilicate edges & specular vertical sheen
    drawPath(bodyPath, color = BorosilicateEdge.copy(alpha = 0.75f), style = wallStroke)
    drawLine(Color.White.copy(alpha = 0.82f), Offset(cx - neckR * 0.60f, topY + h * 0.05f), Offset(cx - neckR * 0.60f, midY), strokeWidth = wallW * 1.1f, cap = StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.56f), Offset(cx - neckR * 0.55f, midY + h * 0.04f), Offset(cx - baseR * 0.68f, botY - h * 0.05f), strokeWidth = wallW, cap = StrokeCap.Round)

    // 3D Elliptical Flared Mouthpiece Rim + Dark Inner Opening
    drawOval(
        brush = Brush.horizontalGradient(listOf(accentTint.copy(alpha = 0.85f), BorosilicateEdge, accentTint.copy(alpha = 0.85f))),
        topLeft = Offset(cx - neckR * 1.24f, topY - neckIsoRy * 0.9f),
        size = Size(neckR * 2.48f, neckIsoRy * 1.85f)
    )
    drawOval(
        color = GlassDropShadow.copy(alpha = 0.88f),
        topLeft = Offset(cx - neckR * 0.82f, topY - neckIsoRy * 0.54f),
        size = Size(neckR * 1.64f, neckIsoRy * 1.05f)
    )
    drawOval(
        color = BorosilicateEdge.copy(alpha = 0.85f),
        topLeft = Offset(cx - neckR * 1.24f, topY - neckIsoRy * 0.9f),
        size = Size(neckR * 2.48f, neckIsoRy * 1.85f),
        style = Stroke(wallW)
    )

    // 3D Angled Downstem + Conical Bowl Piece + Packed Herb Dome
    val bowlX = cx + baseR * 1.04f
    val bowlY = h * 0.49f
    drawLine(BorosilicateEdge.copy(alpha = 0.62f), Offset(cx + neckR * 0.65f, h * 0.70f), Offset(bowlX, bowlY), strokeWidth = wallW * 3.2f, cap = StrokeCap.Round)
    drawLine(glassTint.copy(alpha = 0.66f), Offset(cx + neckR * 0.65f, h * 0.70f), Offset(bowlX, bowlY), strokeWidth = wallW * 1.9f, cap = StrokeCap.Round)
    drawLine(GlassQuartzFrosted.copy(alpha = 0.86f), Offset(bowlX - w * 0.045f, bowlY + h * 0.03f), Offset(bowlX, bowlY), strokeWidth = wallW * 3.6f, cap = StrokeCap.Round)

    val bowlW = w * 0.16f
    val bowlH = h * 0.09f
    val bowlPath = Path().apply {
        moveTo(bowlX - bowlW * 0.5f, bowlY - bowlH * 0.45f)
        lineTo(bowlX + bowlW * 0.5f, bowlY - bowlH * 0.45f)
        lineTo(bowlX + bowlW * 0.22f, bowlY + bowlH * 0.65f)
        lineTo(bowlX - bowlW * 0.22f, bowlY + bowlH * 0.65f)
        close()
    }
    drawPath(bowlPath, brush = Brush.horizontalGradient(listOf(accentTint.copy(alpha = 0.90f), BorosilicateEdge.copy(alpha = 0.75f))))
    drawPath(bowlPath, color = BorosilicateEdge.copy(alpha = 0.80f), style = wallStroke)
    drawOval(WalnutTrayDark, Offset(bowlX - bowlW * 0.48f, bowlY - bowlH * 0.66f), Size(bowlW * 0.96f, bowlH * 0.46f))

    if (packedFlower != null) {
        val (strainPrimary, strainAccent) = resolveFlowerPair(packedFlower.artStyleTag.substringAfter(":", "EMERALD_PURPLE"))
        val herbMain = if (deadWeedCursed) AshGray else strainPrimary
        val herbDeep = if (deadWeedCursed) Color.DarkGray else HerbDeepGreen
        drawOval(
            brush = Brush.radialGradient(listOf(if (deadWeedCursed) AshGray else HerbTrichome, herbMain, herbDeep)),
            topLeft = Offset(bowlX - bowlW * 0.42f, bowlY - bowlH * 0.76f),
            size = Size(bowlW * 0.84f, bowlH * 0.56f)
        )
        if (!deadWeedCursed) {
            drawCircle(strainAccent, radius = 1.3.dp.toPx(), center = Offset(bowlX - 2.dp.toPx(), bowlY - bowlH * 0.55f))
            drawCircle(BudOrangeHairs, radius = 1.1.dp.toPx(), center = Offset(bowlX + 2.dp.toPx(), bowlY - bowlH * 0.48f))
        }
        if (isBowlReady) {
            drawCircle(
                brush = Brush.radialGradient(listOf(EmberCore, EmberBright.copy(alpha = 0.90f), Color.Transparent)),
                radius = bowlW * 0.56f,
                center = Offset(bowlX, bowlY - bowlH * 0.55f)
            )
        }
    }
}

private fun DrawScope.drawIsoPipe(
    cardId: String,
    shape: String,
    bodyColor: Color,
    stripeColor: Color,
    isRasta: Boolean,
    isHeady: Boolean,
    packedFlower: StashCard?,
    isBowlReady: Boolean,
    deadWeedCursed: Boolean
) {
    val w = size.width
    val h = size.height
    val wallW = (size.minDimension * 0.025f).coerceIn(1.2f, 2.3f)
    val bowlCenter = Offset(w * 0.30f, h * 0.60f)

    // Cast shadow on playmat
    drawOval(
        color = GlassDropShadow.copy(alpha = 0.55f),
        topLeft = Offset(w * 0.14f, h * 0.68f),
        size = Size(w * 0.68f, h * 0.18f)
    )

    if (isHeady) {
        drawCircle(
            brush = Brush.radialGradient(listOf(SeshHeady.copy(alpha = 0.25f), HoloRose.copy(alpha = 0.12f), Color.Transparent)),
            radius = size.minDimension * 0.42f,
            center = Offset(w * 0.50f, h * 0.54f)
        )
    }

    when (shape) {
        "PIPE_CHILLUM", "PIPE_STEAM" -> {
            val thick = if (shape == "PIPE_STEAM") wallW * 7f else wallW * 4.8f
            val p1 = Offset(w * 0.18f, h * 0.62f)
            val p2 = Offset(w * 0.82f, h * 0.36f)
            if (isBowlReady) drawCartoonSmokePlume(p1, w * 0.24f, h * 0.16f, SmokeSoftWisp, stripeColor)
            drawLine(BorosilicateEdge.copy(alpha = 0.62f), p1, p2, strokeWidth = thick + wallW * 1.4f, cap = StrokeCap.Round)
            drawLine(bodyColor.copy(alpha = 0.78f), p1, p2, strokeWidth = thick, cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.64f), Offset(p1.x, p1.y - thick * 0.22f), Offset(p2.x, p2.y - thick * 0.22f), strokeWidth = wallW, cap = StrokeCap.Round)
            if (isRasta) drawLine(GlassRastaYellow.copy(alpha = 0.85f), p1, p2, strokeWidth = thick * 0.25f, cap = StrokeCap.Round)
            drawOval(GlassDropShadow, Offset(p2.x - thick * 0.34f, p2.y - thick * 0.24f), Size(thick * 0.68f, thick * 0.48f))
            if (packedFlower != null) {
                val (strainMain, _) = resolveFlowerPair(packedFlower.artStyleTag.substringAfter(":", "EMERALD_PURPLE"))
                drawCircle(if (deadWeedCursed) AshGray else strainMain, radius = w * 0.068f, center = p1)
                if (isBowlReady) drawCircle(EmberBright, radius = w * 0.09f, center = p1, style = Stroke(2f))
            }
        }
        else -> {
            val stemEnd = Offset(w * 0.82f, if (shape == "PIPE_SHERLOCK") h * 0.24f else h * 0.44f)
            if (isBowlReady) drawCartoonSmokePlume(bowlCenter, w * 0.24f, h * 0.18f, SmokeSoftWisp, stripeColor)
            if (shape == "PIPE_HAMMER" || shape == "PIPE_SIDECAR") {
                val baseX = if (shape == "PIPE_HAMMER") bowlCenter.x - w * 0.08f else bowlCenter.x + w * 0.04f
                drawRoundRect(bodyColor.copy(alpha = 0.72f), Offset(baseX, bowlCenter.y), Size(w * 0.16f, h * 0.26f), CornerRadius(7f))
                drawOval(BorosilicateEdge.copy(alpha = 0.7f), Offset(baseX, bowlCenter.y + h * 0.20f), Size(w * 0.16f, h * 0.08f))
                drawRoundRect(BorosilicateEdge.copy(alpha = 0.72f), Offset(baseX, bowlCenter.y), Size(w * 0.16f, h * 0.26f), CornerRadius(7f), style = Stroke(wallW))
            }
            val stemPath = Path().apply {
                moveTo(bowlCenter.x, bowlCenter.y)
                if (shape == "PIPE_SHERLOCK") {
                    cubicTo(w * 0.50f, h * 0.82f, w * 0.62f, h * 0.20f, stemEnd.x, stemEnd.y)
                } else {
                    lineTo(stemEnd.x, stemEnd.y)
                }
            }
            drawPath(stemPath, color = BorosilicateEdge.copy(alpha = 0.62f), style = Stroke(width = wallW * 5.8f, cap = StrokeCap.Round))
            drawPath(stemPath, color = bodyColor.copy(alpha = 0.78f), style = Stroke(width = wallW * 4.2f, cap = StrokeCap.Round))
            drawPath(stemPath, color = stripeColor.copy(alpha = 0.74f), style = Stroke(width = wallW * 1.4f, cap = StrokeCap.Round))

            // 3D Bulbous Isometric Spoon Bowl + Elliptical Top Opening
            val r = size.minDimension * 0.20f
            drawOval(
                brush = Brush.radialGradient(listOf(BorosilicateEdge.copy(alpha = 0.55f), bodyColor.copy(alpha = 0.88f))),
                topLeft = Offset(bowlCenter.x - r, bowlCenter.y - r * 0.78f),
                size = Size(r * 2.0f, r * 1.56f)
            )
            drawOval(BorosilicateEdge.copy(alpha = 0.76f), Offset(bowlCenter.x - r, bowlCenter.y - r * 0.78f), Size(r * 2.0f, r * 1.56f), style = Stroke(wallW))
            drawPipeArtisanAccents(cardId, bowlCenter, stemEnd, bodyColor, stripeColor, isHeady)
            drawOval(WalnutTrayDark, Offset(bowlCenter.x - r * 0.56f, bowlCenter.y - r * 0.52f), Size(r * 1.12f, r * 0.66f))
            if (packedFlower != null) {
                val (strainMain, strainAccent) = resolveFlowerPair(packedFlower.artStyleTag.substringAfter(":", "EMERALD_PURPLE"))
                drawOval(
                    brush = Brush.radialGradient(listOf(if (deadWeedCursed) AshGray else strainAccent, if (deadWeedCursed) AshGray else strainMain)),
                    topLeft = Offset(bowlCenter.x - r * 0.50f, bowlCenter.y - r * 0.52f),
                    size = Size(r * 1.0f, r * 0.60f)
                )
                if (isBowlReady) {
                    drawCircle(Brush.radialGradient(listOf(EmberCore, EmberBright, Color.Transparent)), radius = r * 0.66f, center = Offset(bowlCenter.x, bowlCenter.y - r * 0.22f))
                }
            }
        }
    }
}
