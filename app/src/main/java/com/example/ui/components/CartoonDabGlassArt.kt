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
import com.example.ui.theme.BorosilicateEdge
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.CrystalFacetWhite
import com.example.ui.theme.DabGoldenWax
import com.example.ui.theme.EmberBright
import com.example.ui.theme.EmberCore
import com.example.ui.theme.GlassAqua
import com.example.ui.theme.GlassDropShadow
import com.example.ui.theme.GlassQuartzFrosted
import com.example.ui.theme.GlassRastaYellow
import com.example.ui.theme.GlassTitaniumGray
import com.example.ui.theme.GlassWater
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HoloGold
import com.example.ui.theme.SeshHeady
import com.example.ui.theme.SmokeSoftWisp
import com.example.ui.theme.TorchFlameCyan

/**
 * Renders photorealistic borosilicate Dab Rigs, Recycler loops, Nectar Collectors,
 * beveled Quartz Bangers, and Terp Slurpers with glowing ruby pearls and amber wax.
 */
fun DrawScope.drawUniqueCartoonAttachment(
    cardId: String,
    artStyleTag: String = "",
    cx: Float,
    cy: Float,
    scaleSize: Float,
    hasLoadedDab: Boolean = false,
    isHeating: Boolean = false,
    isHeatedReady: Boolean = false,
    heatPulse: Float = 0.8f
) {
    val wallW = (scaleSize * 0.045f).coerceIn(1f, 2f)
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
        Brush.verticalGradient(listOf(EmberCore.copy(alpha = heatPulse * 0.72f), EmberBright.copy(alpha = heatPulse * 0.56f)))
    } else {
        Brush.horizontalGradient(listOf(BorosilicateEdge.copy(alpha = 0.45f), bodyColor.copy(alpha = 0.24f), rimColor.copy(alpha = 0.42f)))
    }
    val isSlurper = form.startsWith("SLURPER_") || cardId.contains("slurper")

    if (isHeatedReady || isHeating) {
        drawCartoonSmokePlume(
            start = Offset(cx, cy - scaleSize * 0.34f),
            widthSpan = scaleSize * 0.52f,
            heightSpan = scaleSize * 0.30f,
            tint = SmokeSoftWisp.copy(alpha = 0.70f),
            accent = rimColor
        )
    }

    if (!isSlurper) {
        val bw = scaleSize * if (form == "BANGER_DEEP") 0.52f else 0.60f
        val bh = scaleSize * if (form == "BANGER_DEEP") 0.78f else 0.66f
        val left = cx - bw * 0.5f
        val top = cy - bh * 0.5f
        val corner = if (form == "BANGER_ROUND") scaleSize * 0.28f else scaleSize * 0.12f

        drawRoundRect(glassBrush, Offset(left, top), Size(bw, bh), CornerRadius(corner))
        when (form) {
            "BANGER_THICK", "BANGER_OPAQUE" -> {
                val baseColor = if (form == "BANGER_OPAQUE") GlassQuartzFrosted else rimColor.copy(alpha = 0.65f)
                drawRect(baseColor.copy(alpha = 0.75f), Offset(left + 2f, top + bh * 0.68f), Size(bw - 4f, bh * 0.28f))
            }
            "BANGER_SPIN" -> {
                drawCircle(EmberBright, radius = scaleSize * 0.085f, center = Offset(cx, top + bh * 0.72f))
                drawCircle(CrystalFacetWhite, radius = scaleSize * 0.03f, center = Offset(cx - 2f, top + bh * 0.68f))
            }
            "BANGER_FACETED" -> {
                drawLine(SeshHeady.copy(alpha = 0.65f), Offset(left, top + bh * 0.34f), Offset(left + bw, top + bh * 0.66f), strokeWidth = 1.6f)
                drawCircle(HoloGold, radius = scaleSize * 0.095f, center = Offset(cx + bw * 0.20f, top + bh * 0.65f))
            }
            else -> Unit
        }
        drawLine(Color.White.copy(alpha = 0.80f), Offset(left + bw * 0.18f, top + bh * 0.14f), Offset(left + bw * 0.18f, top + bh * 0.74f), strokeWidth = 1.8f, cap = StrokeCap.Round)
        drawRoundRect(BorosilicateEdge.copy(alpha = 0.75f), Offset(left, top), Size(bw, bh), CornerRadius(corner), style = wall)
        drawLine(rimColor, Offset(left - 2f, top), Offset(left + bw + 2f, top), strokeWidth = (scaleSize * 0.07f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
        if (hasLoadedDab) {
            drawCircle(
                brush = Brush.radialGradient(listOf(HoloGold, DabGoldenWax)),
                radius = scaleSize * 0.16f,
                center = Offset(cx, top + bh * 0.62f)
            )
        }
    } else {
        val colW = scaleSize * when (form) {
            "SLURPER_TOWER" -> 0.32f
            "SLURPER_BLENDER" -> 0.44f
            else -> 0.36f
        }
        val colH = scaleSize * if (form == "SLURPER_TOWER") 0.74f else 0.64f
        val dishW = scaleSize * if (form == "SLURPER_BLENDER") 0.90f else 0.76f
        val colLeft = cx - colW * 0.5f
        val top = cy - scaleSize * 0.42f

        drawRoundRect(glassBrush, Offset(colLeft, top), Size(colW, colH), CornerRadius(scaleSize * 0.08f))
        drawLine(Color.White.copy(alpha = 0.75f), Offset(colLeft + colW * 0.22f, top + colH * 0.14f), Offset(colLeft + colW * 0.22f, top + colH * 0.82f), strokeWidth = 1.5f, cap = StrokeCap.Round)
        drawRoundRect(BorosilicateEdge.copy(alpha = 0.75f), Offset(colLeft, top), Size(colW, colH), CornerRadius(scaleSize * 0.08f), style = wall)
        drawRoundRect(rimColor.copy(alpha = 0.75f), Offset(cx - dishW * 0.5f, top + colH - scaleSize * 0.08f), Size(dishW, scaleSize * 0.20f), CornerRadius(scaleSize * 0.1f))
        drawRoundRect(BorosilicateEdge.copy(alpha = 0.75f), Offset(cx - dishW * 0.5f, top + colH - scaleSize * 0.08f), Size(dishW, scaleSize * 0.20f), CornerRadius(scaleSize * 0.1f), style = wall)

        if (form != "SLURPER_BLENDER") {
            drawCircle(brush = Brush.radialGradient(listOf(CrystalFacetWhite, rimColor)), radius = scaleSize * 0.14f, center = Offset(cx, top - scaleSize * 0.04f))
        }
        drawCircle(EmberBright, radius = scaleSize * 0.075f, center = Offset(cx - scaleSize * 0.12f, top + colH - scaleSize * 0.01f))
        drawCircle(CrystalFacetWhite.copy(alpha = 0.85f), radius = scaleSize * 0.025f, center = Offset(cx - scaleSize * 0.14f, top + colH - scaleSize * 0.03f))
    }

    if (isHeating) {
        drawCircle(TorchFlameCyan.copy(alpha = heatPulse * 0.55f), radius = scaleSize * 0.34f, center = Offset(cx + scaleSize * 0.14f, cy + scaleSize * 0.32f))
    }
}

internal fun DrawScope.drawStylizedRig(
    shape: String,
    bodyColor: Color,
    trimColor: Color,
    isRasta: Boolean,
    isHeady: Boolean,
    bubblePhase: Float = 0.4f
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.38f
    val wallW = (size.minDimension * 0.022f).coerceIn(1.1f, 2.2f)
    val wall = Stroke(width = wallW, cap = StrokeCap.Round, join = StrokeJoin.Round)

    drawOval(
        color = GlassDropShadow.copy(alpha = 0.52f),
        topLeft = Offset(cx - w * 0.22f, h * 0.83f),
        size = Size(w * 0.44f, h * 0.11f)
    )

    if (isHeady) {
        drawCircle(
            brush = Brush.radialGradient(listOf(SeshHeady.copy(alpha = 0.24f), HoloCyan.copy(alpha = 0.10f), Color.Transparent)),
            radius = size.minDimension * 0.46f,
            center = Offset(cx, h * 0.54f)
        )
    }

    if (shape in listOf("RIG_RECYCLER", "RIG_KLEIN", "RIG_TORUS")) {
        val loopPath = Path().apply {
            moveTo(cx - w * 0.10f, h * 0.46f)
            cubicTo(cx - w * 0.32f, h * 0.38f, cx - w * 0.30f, h * 0.78f, cx - w * 0.10f, h * 0.78f)
        }
        drawPath(loopPath, color = BorosilicateEdge.copy(alpha = 0.55f), style = Stroke(width = wallW * 3.8f, cap = StrokeCap.Round))
        drawPath(loopPath, color = trimColor.copy(alpha = 0.65f), style = Stroke(width = wallW * 2.0f, cap = StrokeCap.Round))
    }

    val chamberTop = h * 0.42f
    val chamberH = h * 0.46f
    val chamberW = if (shape == "RIG_CAN") w * 0.40f else w * 0.36f
    val bodyBrush = Brush.horizontalGradient(
        listOf(bodyColor.copy(alpha = 0.50f), BorosilicateEdge.copy(alpha = 0.18f), trimColor.copy(alpha = 0.44f))
    )

    when (shape) {
        "RIG_BALL" -> {
            val r = size.minDimension * 0.22f
            drawCircle(brush = bodyBrush, radius = r, center = Offset(cx, h * 0.64f))
            drawArc(GlassWater.copy(alpha = 0.58f), 0f, 180f, true, Offset(cx - r * 0.9f, h * 0.64f - r * 0.7f), Size(r * 1.8f, r * 1.6f))
            drawCircle(BorosilicateEdge.copy(alpha = 0.70f), radius = r, center = Offset(cx, h * 0.64f), style = wall)
        }
        "RIG_TORUS" -> {
            drawCircle(brush = bodyBrush, radius = w * 0.20f, center = Offset(cx, h * 0.64f))
            drawCircle(BorosilicateEdge.copy(alpha = 0.70f), radius = w * 0.20f, center = Offset(cx, h * 0.64f), style = wall)
            drawCircle(GlassDropShadow.copy(alpha = 0.55f), radius = w * 0.07f, center = Offset(cx, h * 0.64f))
        }
        "RIG_BELL" -> {
            val bell = Path().apply {
                moveTo(cx - chamberW * 0.22f, chamberTop)
                lineTo(cx + chamberW * 0.22f, chamberTop)
                lineTo(cx + chamberW * 0.56f, h * 0.88f)
                lineTo(cx - chamberW * 0.56f, h * 0.88f)
                close()
            }
            drawPath(bell, brush = bodyBrush)
            drawPath(bell, color = BorosilicateEdge.copy(alpha = 0.70f), style = wall)
        }
        else -> {
            val corner = chamberW * if (shape == "RIG_EGG") 0.5f else 0.28f
            drawRoundRect(bodyBrush, Offset(cx - chamberW * 0.5f, chamberTop), Size(chamberW, chamberH), CornerRadius(corner))
            drawRoundRect(GlassWater.copy(alpha = 0.56f), Offset(cx - chamberW * 0.45f, h * 0.65f), Size(chamberW * 0.90f, h * 0.20f), CornerRadius(corner * 0.7f))
            drawLine(CrystalFacetWhite.copy(alpha = 0.65f), Offset(cx - chamberW * 0.36f, h * 0.65f), Offset(cx + chamberW * 0.36f, h * 0.65f), strokeWidth = 1.4f)
            if (isRasta) {
                drawLine(GlassRastaYellow.copy(alpha = 0.75f), Offset(cx - chamberW * 0.4f, h * 0.56f), Offset(cx + chamberW * 0.4f, h * 0.56f), strokeWidth = 2.4f)
            }
            drawRoundRect(BorosilicateEdge.copy(alpha = 0.70f), Offset(cx - chamberW * 0.5f, chamberTop), Size(chamberW, chamberH), CornerRadius(corner), style = wall)
            drawLine(Color.White.copy(alpha = 0.68f), Offset(cx - chamberW * 0.32f, chamberTop + h * 0.05f), Offset(cx - chamberW * 0.32f, h * 0.82f), strokeWidth = wallW, cap = StrokeCap.Round)
        }
    }

    val bY = h * 0.80f - (bubblePhase % 1f) * h * 0.14f
    drawCircle(BorosilicateEdge.copy(alpha = 0.75f), radius = w * 0.018f, center = Offset(cx - chamberW * 0.16f, bY), style = Stroke(1f))
    if (isHeady) {
        drawCircle(brush = Brush.radialGradient(listOf(CrystalFacetWhite, HoloGold)), radius = w * 0.045f, center = Offset(cx, h * 0.54f))
    }

    val neckPath = Path().apply {
        moveTo(cx, chamberTop)
        quadraticTo(cx, h * 0.24f, cx - w * 0.12f, h * 0.14f)
    }
    drawPath(neckPath, color = BorosilicateEdge.copy(alpha = 0.65f), style = Stroke(width = wallW * 4.2f, cap = StrokeCap.Round))
    drawPath(neckPath, color = bodyColor.copy(alpha = 0.55f), style = Stroke(width = wallW * 2.6f, cap = StrokeCap.Round))

    // Frosted joint arm
    drawLine(BorosilicateEdge.copy(alpha = 0.65f), Offset(cx + chamberW * 0.48f, h * 0.60f), Offset(cx + chamberW * 0.74f, h * 0.54f), strokeWidth = wallW * 3.2f, cap = StrokeCap.Round)
    drawLine(GlassQuartzFrosted.copy(alpha = 0.78f), Offset(cx + chamberW * 0.58f, h * 0.58f), Offset(cx + chamberW * 0.74f, h * 0.54f), strokeWidth = wallW * 3.6f, cap = StrokeCap.Round)
}

internal fun DrawScope.drawStylizedNectar(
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
    val wallW = (size.minDimension * 0.025f).coerceIn(1.2f, 2.4f)
    val tipPos = Offset(w * 0.22f, h * 0.76f)
    val mouthPos = Offset(w * 0.70f, h * 0.22f)

    if (isHeady) {
        drawCircle(
            brush = Brush.radialGradient(listOf(SeshHeady.copy(alpha = 0.25f), Color.Transparent)),
            radius = size.minDimension * 0.44f,
            center = Offset(w * 0.46f, h * 0.5f)
        )
    }

    if (isHeatedReady || isHeating) {
        drawCartoonSmokePlume(mouthPos, w * 0.20f, h * 0.14f, SmokeSoftWisp, trimColor)
    }
    drawLine(BorosilicateEdge.copy(alpha = 0.55f), tipPos, mouthPos, strokeWidth = wallW * 6f, cap = StrokeCap.Round)
    drawLine(bodyColor.copy(alpha = 0.72f), tipPos, mouthPos, strokeWidth = wallW * 4.2f, cap = StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.60f), Offset(tipPos.x, tipPos.y - 2f), Offset(mouthPos.x, mouthPos.y - 2f), strokeWidth = wallW, cap = StrokeCap.Round)

    val mid = Offset(w * 0.46f, h * 0.49f)
    when (shape) {
        "NECTAR_BULB" -> {
            drawCircle(trimColor.copy(alpha = 0.62f), radius = size.minDimension * 0.16f, center = mid)
            drawCircle(BorosilicateEdge.copy(alpha = 0.75f), radius = size.minDimension * 0.16f, center = mid, style = Stroke(wallW))
        }
        "NECTAR_COIL", "NECTAR_HORN" -> {
            drawCircle(trimColor.copy(alpha = 0.62f), radius = size.minDimension * 0.18f, center = mid)
            drawCircle(GlassWater.copy(alpha = 0.55f), radius = size.minDimension * 0.12f, center = mid)
            drawCircle(BorosilicateEdge.copy(alpha = 0.75f), radius = size.minDimension * 0.18f, center = mid, style = Stroke(wallW))
        }
    }

    val tipColor = when {
        isHeating || isHeatedReady -> EmberBright.copy(alpha = heatPulse)
        trimColor == GlassTitaniumGray || shape == "NECTAR_COIL" -> GlassTitaniumGray
        else -> GlassQuartzFrosted
    }
    drawCircle(tipColor, radius = size.minDimension * 0.08f, center = tipPos)
    drawCircle(BorosilicateEdge.copy(alpha = 0.8f), radius = size.minDimension * 0.08f, center = tipPos, style = Stroke(wallW))
}
