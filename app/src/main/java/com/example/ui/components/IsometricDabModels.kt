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
import com.example.ui.theme.EmberBright
import com.example.ui.theme.EmberCore
import com.example.ui.theme.GlassAqua
import com.example.ui.theme.GlassBlueCartoon
import com.example.ui.theme.GlassDropShadow
import com.example.ui.theme.GlassQuartzFrosted
import com.example.ui.theme.GlassRastaYellow
import com.example.ui.theme.GlassTitaniumGray
import com.example.ui.theme.GlassWater
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HoloGold
import com.example.ui.theme.PaperSheetCream
import com.example.ui.theme.SeshHeady
import com.example.ui.theme.SmokeSoftWisp
import com.example.ui.theme.TitaniumBody
import com.example.ui.theme.TitaniumHighlight
import com.example.ui.theme.TorchCarbonSlate
import com.example.ui.theme.TorchFlameCyan
import com.example.ui.theme.WalnutTrayDark
import com.example.ui.theme.WaxDarkTrim
import com.example.ui.theme.WaxDiamondIce
import com.example.ui.theme.WaxHoneyAmber

/**
 * Renders an individual 3D isometric Dab Rig or Nectar Collector model directly on the playmat,
 * plus attached 3D Quartz Banger / Terp Slurper, 2D-with-depth concentrate parchment, and 3D torch.
 */
fun DrawScope.drawIsometricDabStation(
    rigCard: SeshCard?,
    attachmentCard: SeshCard?,
    dabCard: StashCard?,
    bangerLoadedDab: StashCard?,
    torchCard: SeshCard?,
    torchUsesRemaining: Int,
    torchMaxUses: Int,
    isRefillingTorch: Boolean,
    isHeating: Boolean,
    isHeatedReady: Boolean,
    heatPulse: Float,
    bubblePhase: Float
) {
    val w = size.width
    val h = size.height
    val hasTorch = torchCard != null
    val rigCx = if (hasTorch) w * 0.34f else w * 0.42f

    // 1. 3D Isometric Rig or Nectar Collector
    if (rigCard != null) {
        val parts = rigCard.artStyleTag.split(":")
        val form = parts.getOrNull(0).orEmpty()
        val bodyColor = resolveCartoonColor(parts.getOrNull(1).orEmpty(), GlassBlueCartoon)
        val trimColor = resolveCartoonColor(parts.getOrNull(2).orEmpty(), GlassAqua)
        val isHeady = parts.getOrNull(2) == "HEADY" || rigCard.id.contains("heady")

        if (form.startsWith("NECTAR_")) {
            drawIsoNectarCollector(
                cardId = rigCard.id,
                shape = form,
                bodyColor = bodyColor,
                trimColor = trimColor,
                isHeady = isHeady,
                isHeating = isHeating,
                isHeatedReady = isHeatedReady,
                heatPulse = heatPulse
            )
        } else {
            drawIsoRigBody(
                cardId = rigCard.id,
                cx = rigCx,
                shape = form,
                bodyColor = bodyColor,
                trimColor = trimColor,
                isRasta = parts.getOrNull(1) == "RASTA",
                isHeady = isHeady,
                bubblePhase = bubblePhase
            )
        }
    }

    // 2. Attached 3D Isometric Quartz Banger / Terp Slurper
    if (attachmentCard != null) {
        val attCx = if (rigCard != null) rigCx + w * 0.26f else w * 0.42f
        val attCy = h * 0.42f
        drawIsoQuartzAttachment(
            cardId = attachmentCard.id,
            artStyleTag = attachmentCard.artStyleTag,
            cx = attCx,
            cy = attCy,
            scaleSize = size.minDimension * 0.44f,
            loadedDab = bangerLoadedDab,
            isHeating = isHeating,
            isHeatedReady = isHeatedReady,
            heatPulse = heatPulse
        )
    }

    // 3. 2D-with-Depth Parchment / Concentrate Dish when concentrate is staged on tool or alone
    if (dabCard != null && bangerLoadedDab == null) {
        drawConcentrateParchment2DWithDepth(
            dab = dabCard,
            center = Offset(if (rigCard == null && attachmentCard == null) w * 0.44f else w * 0.17f, h * 0.74f),
            dishSize = size.minDimension * 0.34f
        )
    }

    // 4. 3D Isometric Butane Torch Cylinder
    if (torchCard != null) {
        val flameTarget = Offset(
            if (attachmentCard != null) rigCx + w * 0.26f else rigCx - w * 0.08f,
            if (attachmentCard != null) h * 0.44f else h * 0.72f
        )
        drawIsoButaneTorch(
            torch = torchCard,
            usesRemaining = torchUsesRemaining,
            maxUses = torchMaxUses,
            isRefilling = isRefillingTorch,
            isHeating = isHeating,
            heatPulse = heatPulse,
            jetTarget = flameTarget
        )
    }
}

private fun DrawScope.drawIsoRigBody(
    cardId: String,
    cx: Float,
    shape: String,
    bodyColor: Color,
    trimColor: Color,
    isRasta: Boolean,
    isHeady: Boolean,
    bubblePhase: Float
) {
    val w = size.width
    val h = size.height
    val wallW = (size.minDimension * 0.024f).coerceIn(1.1f, 2.2f)
    val wall = Stroke(width = wallW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val baseW = w * 0.32f
    val baseRy = h * 0.08f
    val botY = h * 0.85f

    // Tabletop contact shadow + 3D Puck Foot
    drawOval(GlassDropShadow.copy(alpha = 0.56f), Offset(cx - baseW * 0.58f + 2.dp.toPx(), botY - baseRy * 0.4f + 2.dp.toPx()), Size(baseW * 1.18f, baseRy * 1.6f))
    drawOval(
        brush = Brush.horizontalGradient(listOf(bodyColor.copy(alpha = 0.72f), BorosilicateEdge.copy(alpha = 0.5f), trimColor.copy(alpha = 0.72f))),
        topLeft = Offset(cx - baseW * 0.52f, botY - baseRy * 0.55f),
        size = Size(baseW * 1.04f, baseRy * 1.3f)
    )
    drawOval(BorosilicateEdge.copy(alpha = 0.72f), Offset(cx - baseW * 0.52f, botY - baseRy * 0.55f), Size(baseW * 1.04f, baseRy * 1.3f), style = Stroke(wallW))

    if (isHeady) {
        drawCircle(Brush.radialGradient(listOf(SeshHeady.copy(alpha = 0.25f), HoloCyan.copy(alpha = 0.10f), Color.Transparent)), size.minDimension * 0.42f, Offset(cx, h * 0.52f))
    }

    // Recycler loop
    if (shape in listOf("RIG_RECYCLER", "RIG_KLEIN", "RIG_TORUS")) {
        val loopPath = Path().apply {
            moveTo(cx - w * 0.07f, h * 0.44f)
            cubicTo(cx - w * 0.24f, h * 0.36f, cx - w * 0.24f, h * 0.76f, cx - w * 0.07f, h * 0.76f)
        }
        drawPath(loopPath, BorosilicateEdge.copy(alpha = 0.62f), style = Stroke(wallW * 3.6f, cap = StrokeCap.Round))
        drawPath(loopPath, trimColor.copy(alpha = 0.72f), style = Stroke(wallW * 2.0f, cap = StrokeCap.Round))
    }

    val chTop = h * 0.40f
    val chH = h * 0.44f
    val chW = if (shape == "RIG_CAN") w * 0.32f else w * 0.28f
    val bodyBrush = Brush.horizontalGradient(listOf(bodyColor.copy(alpha = 0.58f), BorosilicateEdge.copy(alpha = 0.22f), trimColor.copy(alpha = 0.50f)))

    when (shape) {
        "RIG_BALL", "RIG_TORUS" -> {
            val r = size.minDimension * 0.20f
            drawCircle(bodyBrush, r, Offset(cx, h * 0.63f))
            drawOval(GlassWater.copy(alpha = 0.58f), Offset(cx - r * 0.78f, h * 0.62f), Size(r * 1.56f, r * 0.55f))
            drawCircle(BorosilicateEdge.copy(alpha = 0.76f), r, Offset(cx, h * 0.63f), style = wall)
            if (shape == "RIG_TORUS") drawCircle(GlassDropShadow.copy(alpha = 0.6f), r * 0.36f, Offset(cx, h * 0.63f))
        }
        "RIG_BELL" -> {
            val bell = Path().apply {
                moveTo(cx - chW * 0.24f, chTop)
                lineTo(cx + chW * 0.24f, chTop)
                lineTo(cx + chW * 0.54f, botY - baseRy * 0.2f)
                quadraticTo(cx, botY + baseRy * 0.5f, cx - chW * 0.54f, botY - baseRy * 0.2f)
                close()
            }
            drawPath(bell, bodyBrush)
            drawOval(GlassWater.copy(alpha = 0.55f), Offset(cx - chW * 0.44f, h * 0.68f), Size(chW * 0.88f, baseRy))
            drawPath(bell, BorosilicateEdge.copy(alpha = 0.76f), style = wall)
        }
        else -> {
            val corner = chW * if (shape == "RIG_EGG") 0.5f else 0.3f
            drawRoundRect(bodyBrush, Offset(cx - chW * 0.5f, chTop), Size(chW, chH), CornerRadius(corner))
            drawOval(GlassWater.copy(alpha = 0.60f), Offset(cx - chW * 0.42f, h * 0.64f), Size(chW * 0.84f, baseRy * 1.1f))
            if (isRasta) drawLine(GlassRastaYellow.copy(alpha = 0.8f), Offset(cx - chW * 0.36f, h * 0.56f), Offset(cx + chW * 0.36f, h * 0.56f), strokeWidth = 2.4f)
            drawRoundRect(BorosilicateEdge.copy(alpha = 0.76f), Offset(cx - chW * 0.5f, chTop), Size(chW, chH), CornerRadius(corner), style = wall)
            drawLine(Color.White.copy(alpha = 0.72f), Offset(cx - chW * 0.30f, chTop + 3.dp.toPx()), Offset(cx - chW * 0.30f, botY - 4.dp.toPx()), strokeWidth = wallW, cap = StrokeCap.Round)
        }
    }

    val bY = h * 0.78f - (bubblePhase % 1f) * h * 0.13f
    drawCircle(BorosilicateEdge.copy(alpha = 0.8f), w * 0.016f, Offset(cx - chW * 0.14f, bY), style = Stroke(1f))
    drawRigArtisanAccents(cardId, cx, chTop, chW, chH, bodyColor, trimColor, isHeady)

    // Curved 3D Gooseneck Mouthpiece + Elliptical Opening
    val mouthPos = Offset(cx - w * 0.11f, h * 0.15f)
    val neckPath = Path().apply {
        moveTo(cx, chTop)
        quadraticTo(cx, h * 0.24f, mouthPos.x, mouthPos.y)
    }
    drawPath(neckPath, BorosilicateEdge.copy(alpha = 0.70f), style = Stroke(wallW * 4.2f, cap = StrokeCap.Round))
    drawPath(neckPath, bodyColor.copy(alpha = 0.62f), style = Stroke(wallW * 2.6f, cap = StrokeCap.Round))
    drawOval(BorosilicateEdge.copy(alpha = 0.9f), Offset(mouthPos.x - w * 0.045f, mouthPos.y - h * 0.025f), Size(w * 0.09f, h * 0.05f))
    drawOval(GlassDropShadow, Offset(mouthPos.x - w * 0.028f, mouthPos.y - h * 0.015f), Size(w * 0.056f, h * 0.03f))

    // 3D Joint Arm holding attachment
    drawLine(BorosilicateEdge.copy(alpha = 0.70f), Offset(cx + chW * 0.45f, h * 0.60f), Offset(cx + w * 0.25f, h * 0.52f), strokeWidth = wallW * 3.0f, cap = StrokeCap.Round)
    drawLine(GlassQuartzFrosted.copy(alpha = 0.86f), Offset(cx + w * 0.19f, h * 0.55f), Offset(cx + w * 0.25f, h * 0.52f), strokeWidth = wallW * 3.5f, cap = StrokeCap.Round)
}

private fun DrawScope.drawIsoNectarCollector(
    cardId: String,
    shape: String,
    bodyColor: Color,
    trimColor: Color,
    isHeady: Boolean,
    isHeating: Boolean,
    isHeatedReady: Boolean,
    heatPulse: Float
) {
    val w = size.width
    val h = size.height
    val wallW = (size.minDimension * 0.025f).coerceIn(1.2f, 2.3f)
    val tipPos = Offset(w * 0.18f, h * 0.76f)
    val mouthPos = Offset(w * 0.56f, h * 0.22f)

    drawOval(GlassDropShadow.copy(alpha = 0.5f), Offset(w * 0.14f, h * 0.72f), Size(w * 0.44f, h * 0.12f))
    if (isHeady) drawCircle(Brush.radialGradient(listOf(SeshHeady.copy(alpha = 0.24f), Color.Transparent)), size.minDimension * 0.42f, Offset(w * 0.37f, h * 0.49f))
    if (isHeatedReady || isHeating) drawCartoonSmokePlume(mouthPos, w * 0.20f, h * 0.15f, SmokeSoftWisp, trimColor)

    drawLine(BorosilicateEdge.copy(alpha = 0.62f), tipPos, mouthPos, strokeWidth = wallW * 5.8f, cap = StrokeCap.Round)
    drawLine(bodyColor.copy(alpha = 0.78f), tipPos, mouthPos, strokeWidth = wallW * 4.2f, cap = StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.64f), Offset(tipPos.x, tipPos.y - 2f), Offset(mouthPos.x, mouthPos.y - 2f), strokeWidth = wallW, cap = StrokeCap.Round)
    drawOval(GlassDropShadow, Offset(mouthPos.x - 3.dp.toPx(), mouthPos.y - 2.dp.toPx()), Size(6.dp.toPx(), 4.dp.toPx()))

    val mid = Offset((tipPos.x + mouthPos.x) * 0.5f, (tipPos.y + mouthPos.y) * 0.5f)
    if (shape in listOf("NECTAR_BULB", "NECTAR_COIL", "NECTAR_HORN")) {
        drawOval(trimColor.copy(alpha = 0.68f), Offset(mid.x - w * 0.11f, mid.y - h * 0.10f), Size(w * 0.22f, h * 0.20f))
        if (shape != "NECTAR_BULB") drawOval(GlassWater.copy(alpha = 0.55f), Offset(mid.x - w * 0.07f, mid.y - h * 0.06f), Size(w * 0.14f, h * 0.12f))
        drawOval(BorosilicateEdge.copy(alpha = 0.8f), Offset(mid.x - w * 0.11f, mid.y - h * 0.10f), Size(w * 0.22f, h * 0.20f), style = Stroke(wallW))
    }

    if (shape == "NECTAR_HORN" || kotlin.math.abs(cardId.hashCode()) % 2 == 0) {
        drawCircle(Brush.radialGradient(listOf(CrystalFacetWhite, trimColor)), size.minDimension * 0.052f, Offset(mid.x - w * 0.06f, mid.y - h * 0.06f))
    }

    val tipColor = when {
        isHeating || isHeatedReady -> EmberBright.copy(alpha = heatPulse)
        trimColor == GlassTitaniumGray || shape == "NECTAR_COIL" -> GlassTitaniumGray
        else -> GlassQuartzFrosted
    }
    drawCircle(tipColor, size.minDimension * 0.075f, tipPos)
    drawCircle(BorosilicateEdge.copy(alpha = 0.85f), size.minDimension * 0.075f, tipPos, style = Stroke(wallW))
}

internal fun DrawScope.drawIsoQuartzAttachment(
    cardId: String,
    artStyleTag: String,
    cx: Float,
    cy: Float,
    scaleSize: Float,
    loadedDab: StashCard?,
    isHeating: Boolean,
    isHeatedReady: Boolean,
    heatPulse: Float
) {
    val wallW = (scaleSize * 0.048f).coerceIn(1f, 2f)
    val wall = Stroke(width = wallW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val parts = artStyleTag.split(":")
    val form = parts.getOrNull(0).orEmpty()
    val bodyColor = resolveCartoonColor(parts.getOrNull(1).orEmpty(), GlassAqua)
    val rimColor = when {
        isHeating || isHeatedReady -> EmberCore
        parts.getOrNull(2) == "HEADY" || cardId.contains("heady") -> BrassRimGold
        else -> resolveCartoonColor(parts.getOrNull(2).orEmpty(), BorosilicateEdge)
    }
    val glassBrush = if (isHeating || isHeatedReady) {
        Brush.verticalGradient(listOf(EmberCore.copy(alpha = heatPulse * 0.76f), EmberBright.copy(alpha = heatPulse * 0.58f)))
    } else {
        Brush.horizontalGradient(listOf(BorosilicateEdge.copy(alpha = 0.52f), bodyColor.copy(alpha = 0.28f), rimColor.copy(alpha = 0.46f)))
    }
    val isSlurper = form.startsWith("SLURPER_") || cardId.contains("slurper")

    if (isHeatedReady || isHeating) {
        drawCartoonSmokePlume(Offset(cx, cy - scaleSize * 0.36f), scaleSize * 0.54f, scaleSize * 0.32f, SmokeSoftWisp, rimColor)
    }

    if (!isSlurper) {
        val bw = scaleSize * if (form == "BANGER_DEEP") 0.54f else 0.62f
        val bh = scaleSize * if (form == "BANGER_DEEP") 0.76f else 0.64f
        val left = cx - bw * 0.5f
        val top = cy - bh * 0.5f
        val rad = CornerRadius(if (form == "BANGER_ROUND") bw * 0.46f else bw * 0.25f)

        // Quartz neck elbow stem
        drawLine(BorosilicateEdge.copy(alpha = 0.65f), Offset(left - bw * 0.34f, top + bh * 0.62f), Offset(left + 2f, top + bh * 0.62f), strokeWidth = wallW * 2.6f, cap = StrokeCap.Round)
        drawRoundRect(glassBrush, Offset(left, top), Size(bw, bh), rad)
        if (form in listOf("BANGER_THICK", "BANGER_OPAQUE", "BANGER_BEVEL")) {
            val baseC = if (form == "BANGER_OPAQUE") GlassQuartzFrosted else rimColor.copy(alpha = 0.65f)
            drawRect(baseC.copy(alpha = 0.78f), Offset(left + 2f, top + bh * 0.68f), Size(bw - 4f, bh * 0.26f))
        } else if (form == "BANGER_SPIN" || form == "BANGER_FACETED") {
            drawCircle(if (form == "BANGER_SPIN") EmberBright else HoloGold, scaleSize * 0.085f, Offset(cx, top + bh * 0.70f))
        }
        drawLine(Color.White.copy(alpha = 0.85f), Offset(left + bw * 0.20f, top + bh * 0.16f), Offset(left + bw * 0.20f, top + bh * 0.76f), strokeWidth = 1.6f, cap = StrokeCap.Round)
        drawRoundRect(BorosilicateEdge.copy(alpha = 0.82f), Offset(left, top), Size(bw, bh), rad, style = wall)
        if (kotlin.math.abs(cardId.hashCode()) % 2 == 0) {
            drawCircle(rimColor.copy(alpha = 0.8f), scaleSize * 0.055f, Offset(cx + bw * 0.42f, top + bh * 0.35f))
        }
        // Elliptical 3D quartz bucket top rim
        drawOval(BorosilicateEdge.copy(alpha = 0.88f), Offset(left, top - bh * 0.14f), Size(bw, bh * 0.28f), style = Stroke(wallW))
        drawOval(GlassDropShadow.copy(alpha = 0.68f), Offset(left + bw * 0.14f, top - bh * 0.09f), Size(bw * 0.72f, bh * 0.18f))

        if (loadedDab != null) {
            val (waxBody, waxTrim) = resolveConcentratePair(loadedDab.artStyleTag.substringAfter(":", "GOLD_AMBER"))
            drawOval(Brush.radialGradient(listOf(waxTrim, waxBody)), Offset(cx - bw * 0.28f, top + bh * 0.54f), Size(bw * 0.56f, bh * 0.24f))
        }
    } else {
        val colW = scaleSize * when (form) {
            "SLURPER_TOWER" -> 0.32f
            "SLURPER_HOURGLASS" -> 0.26f
            else -> 0.40f
        }
        val colH = scaleSize * 0.66f
        val dishW = scaleSize * if (form == "SLURPER_BLENDER") 0.90f else 0.78f
        val colLeft = cx - colW * 0.5f
        val top = cy - scaleSize * 0.42f

        drawRoundRect(glassBrush, Offset(colLeft, top), Size(colW, colH), CornerRadius(colW * 0.25f))
        drawRoundRect(BorosilicateEdge.copy(alpha = 0.8f), Offset(colLeft, top), Size(colW, colH), CornerRadius(colW * 0.25f), style = wall)
        if (form == "SLURPER_HOURGLASS") {
            drawOval(rimColor.copy(alpha = 0.65f), Offset(cx - colW * 0.78f, top + colH * 0.34f), Size(colW * 1.56f, scaleSize * 0.18f))
        }
        // Bottom 3D elliptical terp slurper dish
        drawOval(rimColor.copy(alpha = 0.78f), Offset(cx - dishW * 0.5f, top + colH - scaleSize * 0.10f), Size(dishW, scaleSize * 0.24f))
        drawOval(BorosilicateEdge.copy(alpha = 0.85f), Offset(cx - dishW * 0.5f, top + colH - scaleSize * 0.10f), Size(dishW, scaleSize * 0.24f), style = wall)
        if (form != "SLURPER_BLENDER") {
            drawCircle(Brush.radialGradient(listOf(CrystalFacetWhite, rimColor)), scaleSize * 0.13f, Offset(cx, top - scaleSize * 0.04f))
        }
        drawCircle(EmberBright, scaleSize * 0.07f, Offset(cx - scaleSize * 0.12f, top + colH - scaleSize * 0.01f))
        if (kotlin.math.abs(cardId.hashCode()) % 2 == 0) {
            drawCircle(HoloGold, scaleSize * 0.055f, Offset(cx + scaleSize * 0.14f, top + colH - scaleSize * 0.01f))
        }
    }
}

internal fun DrawScope.drawIsoButaneTorch(
    torch: SeshCard,
    usesRemaining: Int,
    maxUses: Int,
    isRefilling: Boolean,
    isHeating: Boolean,
    heatPulse: Float,
    jetTarget: Offset,
    cxOverride: Float? = null,
    tankWOverride: Float? = null
) {
    val w = size.width
    val h = size.height
    val tx = cxOverride ?: (w * 0.85f)
    val tankW = tankWOverride ?: (w * 0.15f).coerceAtLeast(13.dp.toPx())
    val tankH = h * 0.46f
    val tankTop = h * 0.42f
    drawIsoButaneTorchForm(
        torch = torch,
        tx = tx,
        tankTop = tankTop,
        tankW = tankW,
        tankH = tankH,
        usesRemaining = usesRemaining,
        maxUses = maxUses,
        isRefilling = isRefilling,
        isHeating = isHeating,
        heatPulse = heatPulse,
        jetTarget = jetTarget
    )
}
