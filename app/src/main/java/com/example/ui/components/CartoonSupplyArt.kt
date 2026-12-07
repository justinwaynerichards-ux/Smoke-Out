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
import com.example.model.AccessoryKind
import com.example.model.EffectKind
import com.example.model.EnvironmentKind
import com.example.model.SeshCard
import com.example.model.SeshCategory
import com.example.model.SupplyKind
import com.example.ui.theme.AshGray
import com.example.ui.theme.BasementBoothPurple
import com.example.ui.theme.BumperOrange
import com.example.ui.theme.CarDashCharcoal
import com.example.ui.theme.CarWindshieldBottom
import com.example.ui.theme.CartoonStarYellow
import com.example.ui.theme.ClosetShirtCoral
import com.example.ui.theme.ClosetShirtTeal
import com.example.ui.theme.ComicInkBlack
import com.example.ui.theme.CrystalFacetWhite
import com.example.ui.theme.EmberBright
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmberCore
import com.example.ui.theme.GlassAqua
import com.example.ui.theme.GlassRastaYellow
import com.example.ui.theme.GlassTitaniumGray
import com.example.ui.theme.HammockCanvasCoral
import com.example.ui.theme.HammockGrassGreen
import com.example.ui.theme.HammockSkyTop
import com.example.ui.theme.HerbGreen
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HoloGold
import com.example.ui.theme.LivingLampMagenta
import com.example.ui.theme.LivingSofaGreen
import com.example.ui.theme.PaperHempTan
import com.example.ui.theme.PaperSheetCream
import com.example.ui.theme.RooftopNightBottom
import com.example.ui.theme.RooftopWindowYellow
import com.example.ui.theme.SerratedLeafDark
import com.example.ui.theme.SerratedLeafGreen
import com.example.ui.theme.SeshHeady
import com.example.ui.theme.TerpCaveBgBottom
import com.example.ui.theme.TerpCaveHoneyGold
import com.example.ui.theme.TorchFlameCyan
import com.example.ui.theme.WindCyanBright

internal fun DrawScope.drawUniqueSupplyNonGlass(card: SeshCard) {
    when (card.category) {
        SeshCategory.SUPPLY -> when (card.supplyKind) {
            SupplyKind.PAPERS -> drawUniquePapers(card)
            SupplyKind.LIGHTER -> drawUniqueLighter(card)
            SupplyKind.TORCH -> drawUniqueTorch(card)
            SupplyKind.BUTANE -> drawUniqueButane(card)
            else -> drawUniqueLighter(card)
        }
        SeshCategory.ENVIRONMENT -> drawUniqueEnvArt(card)
        SeshCategory.ACCESSORY -> drawUniqueAccessoryArt(card)
        SeshCategory.EFFECT -> drawUniqueEffectArt(card)
    }
}

private fun DrawScope.drawUniquePapers(card: SeshCard) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.56f
    val ink = Stroke((size.minDimension * 0.042f).coerceIn(2f, 3.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val form = card.artStyleTag.substringBefore(":", "PPR_STD")
    val packColor = resolvePaperColor(card.artStyleTag, PaperSheetCream)
    val packW = if (form == "PPR_KING") w * 0.72f else w * 0.64f
    val packH = if (form == "PPR_BOX") h * 0.44f else h * 0.38f

    rotate(-9f, pivot = Offset(cx, cy)) {
        // Booklet cover with cel-shaded gradient
        drawRoundRect(
            brush = Brush.linearGradient(listOf(packColor, packColor.copy(alpha = 0.78f))),
            topLeft = Offset(cx - packW * 0.5f, cy - packH * 0.5f),
            size = Size(packW, packH),
            cornerRadius = CornerRadius(8f)
        )
        // Foil ribbon band keyed to card ID & PPR_BOX trim
        val seed = kotlin.math.abs(card.id.hashCode())
        if (form == "PPR_BOX" || seed % 2 == 0) {
            drawRect(HoloGold.copy(alpha = 0.72f), Offset(cx - packW * 0.5f, cy - packH * 0.18f), Size(packW, packH * 0.14f))
        }
        // Pulled sheet or pre-rolled cone sticking out top
        if (form == "PPR_CONE") {
            val cone = Path().apply {
                moveTo(cx - packW * 0.25f, cy - h * 0.20f)
                lineTo(cx + packW * 0.32f, cy - h * 0.36f)
                lineTo(cx + packW * 0.24f, cy - h * 0.14f)
                close()
            }
            drawPath(cone, color = Color.White)
            drawPath(cone, color = ComicInkBlack, style = Stroke(1.8f))
        } else {
            drawRect(PaperSheetCream, Offset(cx - packW * 0.35f, cy - packH * 0.74f), Size(packW * 0.70f, packH * 0.34f))
            drawRect(Color.White, Offset(cx - packW * 0.35f, cy - packH * 0.74f), Size(packW * 0.70f, packH * 0.08f))
            drawRect(ComicInkBlack, Offset(cx - packW * 0.35f, cy - packH * 0.74f), Size(packW * 0.70f, packH * 0.34f), style = Stroke(1.8f))
        }
        drawRoundRect(ComicInkBlack, Offset(cx - packW * 0.5f, cy - packH * 0.5f), Size(packW, packH), CornerRadius(8f), style = ink)

        // Cannabis leaf stamp on front of booklet
        drawCannabisLeaf(
            center = Offset(cx, cy + packH * 0.08f),
            leafRadius = size.minDimension * 0.14f,
            angleDeg = ((seed % 3) - 1) * 12f,
            fillColor = if (form == "PPR_BOX") HoloGold else SerratedLeafGreen,
            shadeColor = SerratedLeafDark
        )
    }
}

private fun DrawScope.drawUniqueLighter(card: SeshCard) {
    val (bodyColor, trimColor, form) = resolveLighterColors(card.artStyleTag)
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val ink = Stroke((size.minDimension * 0.044f).coerceIn(2f, 3.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val bodyW = if (form == "LTR_CLIPPER") w * 0.32f else if (form == "LTR_FLIP") w * 0.42f else w * 0.36f
    val bodyH = h * 0.46f
    val top = h * 0.42f

    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(bodyColor, bodyColor.copy(alpha = 0.78f))),
        topLeft = Offset(cx - bodyW * 0.5f, top),
        size = Size(bodyW, bodyH),
        cornerRadius = CornerRadius(if (form == "LTR_CLIPPER") 18f else 8f)
    )
    if (card.artStyleTag.contains("HEMP")) {
        for (i in 0..2) {
            val y = top + bodyH * (0.24f + i * 0.22f)
            drawLine(PaperHempTan, Offset(cx - bodyW * 0.48f, y), Offset(cx + bodyW * 0.48f, y), strokeWidth = 4.2f)
        }
    } else if (card.artStyleTag.contains("RASTA")) {
        drawLine(GlassRastaYellow, Offset(cx - bodyW * 0.45f, top + bodyH * 0.45f), Offset(cx + bodyW * 0.45f, top + bodyH * 0.45f), strokeWidth = 4f)
        drawLine(HerbGreen, Offset(cx - bodyW * 0.45f, top + bodyH * 0.65f), Offset(cx + bodyW * 0.45f, top + bodyH * 0.65f), strokeWidth = 4f)
    } else {
        drawCannabisLeaf(Offset(cx, top + bodyH * 0.56f), bodyW * 0.34f, 0f, trimColor, ComicInkBlack)
    }
    drawLine(Color.White.copy(alpha = 0.68f), Offset(cx - bodyW * 0.28f, top + 6f), Offset(cx - bodyW * 0.28f, top + bodyH - 6f), strokeWidth = 2.4f, cap = StrokeCap.Round)
    drawRoundRect(ComicInkBlack, Offset(cx - bodyW * 0.5f, top), Size(bodyW, bodyH), CornerRadius(if (form == "LTR_CLIPPER") 18f else 8f), style = ink)

    // Metallic Chimney / Flip lid
    if (form == "LTR_FLIP") {
        rotate(-35f, pivot = Offset(cx - bodyW * 0.5f, top)) {
            drawRoundRect(trimColor, Offset(cx - bodyW * 0.5f, top - h * 0.14f), Size(bodyW * 0.96f, h * 0.13f), CornerRadius(4f))
            drawRoundRect(ComicInkBlack, Offset(cx - bodyW * 0.5f, top - h * 0.14f), Size(bodyW * 0.96f, h * 0.13f), CornerRadius(4f), style = Stroke(1.8f))
        }
    } else {
        drawRoundRect(GlassTitaniumGray, Offset(cx - bodyW * 0.36f, top - h * 0.08f), Size(bodyW * 0.72f, h * 0.09f), CornerRadius(3f))
        drawRoundRect(ComicInkBlack, Offset(cx - bodyW * 0.36f, top - h * 0.08f), Size(bodyW * 0.72f, h * 0.09f), CornerRadius(3f), style = Stroke(1.4f))
    }

    if (form == "LTR_PLASMA") {
        drawLine(trimColor, Offset(cx - w * 0.10f, top - h * 0.06f), Offset(cx, h * 0.16f), strokeWidth = 3.6f, cap = StrokeCap.Round)
        drawLine(trimColor, Offset(cx + w * 0.10f, top - h * 0.06f), Offset(cx, h * 0.16f), strokeWidth = 3.6f, cap = StrokeCap.Round)
        drawCartoonStar(Offset(cx, h * 0.16f), w * 0.08f, CrystalFacetWhite, withInk = true)
    } else {
        val flame = Path().apply {
            moveTo(cx, h * 0.08f)
            cubicTo(cx + w * 0.16f, h * 0.24f, cx + w * 0.12f, top - h * 0.04f, cx, top - h * 0.04f)
            cubicTo(cx - w * 0.12f, top - h * 0.04f, cx - w * 0.16f, h * 0.24f, cx, h * 0.08f)
            close()
        }
        drawPath(flame, brush = Brush.verticalGradient(listOf(EmberCore, EmberBright)))
        drawPath(flame, color = ComicInkBlack, style = Stroke(1.8f))
        drawCircle(CrystalFacetWhite, radius = w * 0.042f, center = Offset(cx, h * 0.28f))
    }
}

private fun DrawScope.drawUniqueTorch(card: SeshCard) {
    val (bodyColor, flameColor, form) = resolveTorchColors(card.artStyleTag)
    val w = size.width
    val h = size.height
    val cx = w * 0.42f
    val ink = Stroke((size.minDimension * 0.042f).coerceIn(2f, 3.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val tankW = if (form == "TRC_PRO" || form == "TRC_DUAL") w * 0.40f else w * 0.34f
    val tankH = h * 0.48f

    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(bodyColor, bodyColor.copy(alpha = 0.72f))),
        topLeft = Offset(cx - tankW * 0.5f, h * 0.38f),
        size = Size(tankW, tankH),
        cornerRadius = CornerRadius(10f)
    )
    if (form == "TRC_PRO") {
        drawRect(GlassTitaniumGray, Offset(cx - tankW * 0.56f, h * 0.80f), Size(tankW * 1.12f, h * 0.08f))
    }
    drawLine(Color.White.copy(alpha = 0.65f), Offset(cx - tankW * 0.25f, h * 0.44f), Offset(cx - tankW * 0.25f, h * 0.78f), strokeWidth = 2.4f, cap = StrokeCap.Round)
    drawRoundRect(ComicInkBlack, Offset(cx - tankW * 0.5f, h * 0.38f), Size(tankW, tankH), CornerRadius(10f), style = ink)

    drawLine(ComicInkBlack, Offset(cx, h * 0.38f), Offset(cx + w * 0.22f, h * 0.26f), strokeWidth = 6.5f, cap = StrokeCap.Round)
    val jet = Path().apply {
        moveTo(cx + w * 0.22f, h * 0.26f)
        lineTo(cx + w * 0.46f, h * 0.10f)
        lineTo(cx + w * 0.28f, h * 0.34f)
        close()
    }
    drawPath(jet, brush = Brush.linearGradient(listOf(flameColor, EmberCore)))
    drawPath(jet, color = ComicInkBlack, style = Stroke(1.6f))
    if (form == "TRC_DUAL") {
        val jet2 = Path().apply {
            moveTo(cx + w * 0.20f, h * 0.32f)
            lineTo(cx + w * 0.44f, h * 0.22f)
            lineTo(cx + w * 0.26f, h * 0.38f)
            close()
        }
        drawPath(jet2, color = HoloCyan)
    }
}

private fun DrawScope.drawUniqueButane(card: SeshCard) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val ink = Stroke((size.minDimension * 0.042f).coerceIn(2f, 3.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val bandColor = resolveCartoonColor(card.artStyleTag.substringAfter(":", "RED"), EmberCoral)
    drawRoundRect(PaperSheetCream, Offset(cx - w * 0.22f, h * 0.28f), Size(w * 0.44f, h * 0.60f), CornerRadius(8f))
    drawRect(bandColor, Offset(cx - w * 0.22f, h * 0.44f), Size(w * 0.44f, h * 0.22f))
    drawLine(Color.White.copy(alpha = 0.7f), Offset(cx - w * 0.12f, h * 0.32f), Offset(cx - w * 0.12f, h * 0.82f), strokeWidth = 2.2f, cap = StrokeCap.Round)
    drawRoundRect(ComicInkBlack, Offset(cx - w * 0.22f, h * 0.28f), Size(w * 0.44f, h * 0.60f), CornerRadius(8f), style = ink)
    drawLine(ComicInkBlack, Offset(cx, h * 0.28f), Offset(cx, h * 0.13f), strokeWidth = 4.2f, cap = StrokeCap.Round)
    drawCircle(EmberCore, radius = w * 0.06f, center = Offset(cx, h * 0.55f))
    if (kotlin.math.abs(card.id.hashCode()) % 2 == 0) {
        drawCircle(HoloGold, radius = w * 0.035f, center = Offset(cx, h * 0.36f))
    }
}

private fun DrawScope.drawUniqueEnvArt(card: SeshCard) {
    val w = size.width
    val h = size.height
    val ink = Stroke(2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val tint = resolveCartoonColor(card.artStyleTag.substringAfter(":", "BLUE"), GlassAqua)
    drawCartoonSmokePlume(Offset(w * 0.18f, h * 0.22f), w * 0.42f, h * 0.12f, CrystalFacetWhite, tint)
    when (card.environmentKind) {
        EnvironmentKind.CAR -> {
            drawRoundRect(CarWindshieldBottom, Offset(w * 0.12f, h * 0.24f), Size(w * 0.76f, h * 0.44f), CornerRadius(10f))
            drawRoundRect(ComicInkBlack, Offset(w * 0.12f, h * 0.24f), Size(w * 0.76f, h * 0.44f), CornerRadius(10f), style = ink)
            drawRect(CarDashCharcoal, Offset(w * 0.12f, h * 0.56f), Size(w * 0.76f, h * 0.24f))
            drawCircle(tint, radius = w * 0.14f, center = Offset(w * 0.34f, h * 0.62f), style = Stroke(3.8f))
        }
        EnvironmentKind.WALK_IN_CLOSET -> {
            drawRoundRect(ClosetShirtTeal, Offset(w * 0.18f, h * 0.30f), Size(w * 0.26f, h * 0.48f), CornerRadius(8f))
            drawRoundRect(ComicInkBlack, Offset(w * 0.18f, h * 0.30f), Size(w * 0.26f, h * 0.48f), CornerRadius(8f), style = ink)
            drawRoundRect(if (tint == HoloGold) HoloGold else ClosetShirtCoral, Offset(w * 0.54f, h * 0.30f), Size(w * 0.28f, h * 0.48f), CornerRadius(8f))
            drawRoundRect(ComicInkBlack, Offset(w * 0.54f, h * 0.30f), Size(w * 0.28f, h * 0.48f), CornerRadius(8f), style = ink)
        }
        EnvironmentKind.BACKYARD_HAMMOCK -> {
            drawRoundRect(HammockSkyTop, Offset(w * 0.1f, h * 0.18f), Size(w * 0.8f, h * 0.62f), CornerRadius(10f))
            drawRoundRect(ComicInkBlack, Offset(w * 0.1f, h * 0.18f), Size(w * 0.8f, h * 0.62f), CornerRadius(10f), style = ink)
            drawArc(if (tint == SeshHeady) SeshHeady else HammockCanvasCoral, 10f, 160f, false, Offset(w * 0.16f, h * 0.36f), Size(w * 0.68f, h * 0.36f), style = Stroke(6f))
        }
        EnvironmentKind.DAB_STATION_MAT -> {
            drawRoundRect(TerpCaveBgBottom, Offset(w * 0.14f, h * 0.22f), Size(w * 0.72f, h * 0.56f), CornerRadius(10f))
            drawCircle(if (tint == SeshHeady) SeshHeady else TerpCaveHoneyGold, radius = size.minDimension * 0.24f, center = Offset(w * 0.5f, h * 0.52f))
            drawCircle(ComicInkBlack, radius = size.minDimension * 0.24f, center = Offset(w * 0.5f, h * 0.52f), style = ink)
        }
        EnvironmentKind.LIVING_ROOM -> {
            drawRoundRect(if (tint == HoloGold) HoloGold else LivingSofaGreen, Offset(w * 0.16f, h * 0.40f), Size(w * 0.68f, h * 0.36f), CornerRadius(10f))
            drawRoundRect(ComicInkBlack, Offset(w * 0.16f, h * 0.40f), Size(w * 0.68f, h * 0.36f), CornerRadius(10f), style = ink)
            drawOval(LivingLampMagenta, Offset(w * 0.72f, h * 0.18f), Size(w * 0.12f, h * 0.24f))
        }
        EnvironmentKind.ROOFTOP_PATIO -> {
            drawRoundRect(RooftopNightBottom, Offset(w * 0.1f, h * 0.18f), Size(w * 0.8f, h * 0.64f), CornerRadius(10f))
            drawRect(RooftopWindowYellow, Offset(w * 0.26f, h * 0.42f), Size(w * 0.15f, h * 0.14f))
            drawRect(tint, Offset(w * 0.56f, h * 0.34f), Size(w * 0.16f, h * 0.16f))
        }
        EnvironmentKind.FESTIVAL_LAWN -> {
            drawRect(HammockGrassGreen, Offset(w * 0.12f, h * 0.56f), Size(w * 0.76f, h * 0.24f))
            drawRoundRect(tint, Offset(w * 0.22f, h * 0.24f), Size(w * 0.56f, h * 0.34f), CornerRadius(8f))
            drawRoundRect(ComicInkBlack, Offset(w * 0.22f, h * 0.24f), Size(w * 0.56f, h * 0.34f), CornerRadius(8f), style = ink)
        }
        EnvironmentKind.BASEMENT_LOUNGE, null -> {
            drawRoundRect(BasementBoothPurple, Offset(w * 0.18f, h * 0.34f), Size(w * 0.64f, h * 0.42f), CornerRadius(10f))
            drawRoundRect(tint, Offset(w * 0.28f, h * 0.18f), Size(w * 0.44f, h * 0.12f), CornerRadius(8f), style = Stroke(3f))
            drawRoundRect(ComicInkBlack, Offset(w * 0.18f, h * 0.34f), Size(w * 0.64f, h * 0.42f), CornerRadius(10f), style = ink)
        }
    }
}

private fun DrawScope.drawUniqueAccessoryArt(card: SeshCard) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.52f
    val ink = Stroke((size.minDimension * 0.040f).coerceIn(1.8f, 3.4f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val defaultFill = when (card.accessoryKind) {
        AccessoryKind.WIND_SHIELD -> WindCyanBright
        AccessoryKind.SILICONE_BUMPER -> BumperOrange
        AccessoryKind.CARB_CAP -> GlassAqua
        AccessoryKind.MOISTURE_PACK, null -> HerbGreen
    }
    val fill = resolveCartoonColor(card.artStyleTag.substringAfter(":", ""), defaultFill)
    when (card.accessoryKind) {
        AccessoryKind.WIND_SHIELD -> {
            // Aerodynamic perforated cone guard shielding a glowing joint tip
            val cone = Path().apply {
                moveTo(w * 0.18f, h * 0.60f)
                lineTo(w * 0.78f, h * 0.30f)
                lineTo(w * 0.84f, h * 0.46f)
                lineTo(w * 0.26f, h * 0.76f)
                close()
            }
            drawPath(cone, Brush.linearGradient(listOf(fill, CrystalFacetWhite, fill.copy(alpha = 0.75f))))
            drawPath(cone, ComicInkBlack, style = ink)
            drawCircle(EmberCore, size.minDimension * 0.08f, Offset(w * 0.64f, h * 0.45f))
        }
        AccessoryKind.SILICONE_BUMPER -> {
            // Cushioned 3D isometric silicone guard ring
            val r = size.minDimension * 0.32f
            drawOval(fill.copy(alpha = 0.88f), Offset(cx - r, cy - r * 0.45f), Size(r * 2f, r * 0.90f), style = Stroke(size.minDimension * 0.14f))
            drawOval(ComicInkBlack, Offset(cx - r, cy - r * 0.45f), Size(r * 2f, r * 0.90f), style = Stroke(2f))
            drawCannabisLeaf(Offset(cx, cy), r * 0.55f, 0f, CrystalFacetWhite, ComicInkBlack)
        }
        AccessoryKind.CARB_CAP -> {
            // Glass bubble / opal spinner carb cap
            val r = size.minDimension * 0.24f
            drawCircle(Brush.radialGradient(listOf(CrystalFacetWhite, fill)), r, Offset(cx, cy))
            drawCircle(ComicInkBlack, r, Offset(cx, cy), style = ink)
            drawRoundRect(fill, Offset(cx - r * 0.28f, cy - r * 1.48f), Size(r * 0.56f, r * 0.58f), CornerRadius(6f))
            drawRoundRect(ComicInkBlack, Offset(cx - r * 0.28f, cy - r * 1.48f), Size(r * 0.56f, r * 0.58f), CornerRadius(6f), style = Stroke(1.8f))
            drawLine(GlassAqua, Offset(cx, cy + r), Offset(cx, h * 0.84f), strokeWidth = 4f, cap = StrokeCap.Round)
        }
        AccessoryKind.MOISTURE_PACK, null -> {
            // 62% Humidity pouch / terracotta stone vault
            val pw = w * 0.54f
            val ph = h * 0.62f
            drawRoundRect(Brush.verticalGradient(listOf(fill, PaperHempTan)), Offset(cx - pw * 0.5f, cy - ph * 0.5f), Size(pw, ph), CornerRadius(9f))
            drawRoundRect(ComicInkBlack, Offset(cx - pw * 0.5f, cy - ph * 0.5f), Size(pw, ph), CornerRadius(9f), style = ink)
            drawCannabisLeaf(Offset(cx, cy + ph * 0.06f), size.minDimension * 0.16f, 0f, CrystalFacetWhite, ComicInkBlack)
        }
    }
}

private fun DrawScope.drawUniqueEffectArt(card: SeshCard) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.52f
    val ink = Stroke((size.minDimension * 0.040f).coerceAtLeast(1.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val defaultColor = when (card.effectKind) {
        EffectKind.BREAK_GLASS -> GlassAqua
        EffectKind.PUT_OUT_JOINT -> WindCyanBright
        EffectKind.DEAD_WEED -> AshGray
        EffectKind.FORGOT_REFILL_TORCH -> EmberCoral
        EffectKind.TABLE_DAB_HAZARD, null -> CartoonStarYellow
    }
    val starColor = resolveCartoonColor(card.artStyleTag.substringAfter(":", ""), defaultColor)
    when (card.effectKind) {
        EffectKind.BREAK_GLASS -> {
            // Jagged shattering borosilicate glass shards
            for (i in 0..3) {
                val shard = Path().apply {
                    val ox = w * (0.24f + i * 0.14f)
                    val oy = h * (0.28f + (i % 2) * 0.18f)
                    moveTo(ox, oy)
                    lineTo(ox + w * 0.18f, oy - h * 0.10f)
                    lineTo(ox + w * 0.10f, oy + h * 0.20f)
                    close()
                }
                drawPath(shard, Brush.linearGradient(listOf(CrystalFacetWhite, starColor)))
                drawPath(shard, ComicInkBlack, style = Stroke(1.6f, join = StrokeJoin.Round))
            }
            drawCartoonStar(Offset(cx, cy), size.minDimension * 0.14f, EmberBright, withInk = true)
        }
        EffectKind.PUT_OUT_JOINT -> {
            // Swirling blue gust streaks blowing across a dimmed ember
            for (row in 0..2) {
                val y = h * (0.32f + row * 0.18f)
                drawLine(starColor, Offset(w * 0.14f, y), Offset(w * 0.78f, y - h * 0.05f), strokeWidth = 4.2f, cap = StrokeCap.Round)
                drawCircle(CrystalFacetWhite, 4.5f, Offset(w * 0.80f, y - h * 0.05f), style = Stroke(2.2f))
            }
        }
        EffectKind.DEAD_WEED -> {
            // Wilted ash-gray leaf with dry brown stem
            drawCannabisLeaf(Offset(cx, cy + h * 0.06f), size.minDimension * 0.28f, -18f, AshGray, ComicInkBlack)
            drawLine(EmberCoral, Offset(w * 0.24f, h * 0.24f), Offset(w * 0.76f, h * 0.78f), strokeWidth = 3.5f, cap = StrokeCap.Round)
        }
        EffectKind.FORGOT_REFILL_TORCH -> {
            // Empty torch head clicking with sparks (no flame)
            drawRoundRect(GlassTitaniumGray, Offset(cx - w * 0.14f, h * 0.44f), Size(w * 0.28f, h * 0.40f), CornerRadius(8f))
            drawRoundRect(ComicInkBlack, Offset(cx - w * 0.14f, h * 0.44f), Size(w * 0.28f, h * 0.40f), CornerRadius(8f), style = ink)
            drawLine(ComicInkBlack, Offset(cx, h * 0.44f), Offset(cx + w * 0.18f, h * 0.30f), strokeWidth = 5.5f, cap = StrokeCap.Round)
            drawCartoonStar(Offset(cx + w * 0.24f, h * 0.24f), size.minDimension * 0.10f, starColor, withInk = true)
        }
        EffectKind.TABLE_DAB_HAZARD, null -> {
            // Fuzz & dust hazard swirling onto exposed wax blob
            drawCircle(starColor, size.minDimension * 0.18f, Offset(cx, cy + h * 0.08f))
            drawCircle(ComicInkBlack, size.minDimension * 0.18f, Offset(cx, cy + h * 0.08f), style = ink)
            drawLine(EmberCoral, Offset(w * 0.22f, h * 0.24f), Offset(w * 0.78f, h * 0.74f), strokeWidth = 3.6f, cap = StrokeCap.Round)
            drawCartoonStar(Offset(w * 0.26f, h * 0.28f), size.minDimension * 0.08f, HoloGold, withInk = true)
        }
    }
}
