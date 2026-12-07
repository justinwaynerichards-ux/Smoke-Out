package com.example.ui.components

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
import com.example.ui.theme.AshGray
import com.example.ui.theme.BasementNeonPink
import com.example.ui.theme.BudBerryCrimson
import com.example.ui.theme.BudCyanMint
import com.example.ui.theme.BudForestDeep
import com.example.ui.theme.BudLimeBright
import com.example.ui.theme.BudOliveBrick
import com.example.ui.theme.BudOrangeHairs
import com.example.ui.theme.BudPinkPistil
import com.example.ui.theme.BudPurpleFrost
import com.example.ui.theme.CartoonCreamFrame
import com.example.ui.theme.CartoonStarYellow
import com.example.ui.theme.ComicInkBlack
import com.example.ui.theme.CrystalFacetWhite
import com.example.ui.theme.DabGoldenWax
import com.example.ui.theme.EmberBright
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.GlassAqua
import com.example.ui.theme.GlassBlueCartoon
import com.example.ui.theme.GlassCobaltTint
import com.example.ui.theme.GlassCoralGlow
import com.example.ui.theme.GlassCosmicNavy
import com.example.ui.theme.GlassDichroPurple
import com.example.ui.theme.GlassEmeraldTint
import com.example.ui.theme.GlassFumedAmber
import com.example.ui.theme.GlassHeadyNeon
import com.example.ui.theme.GlassIcePink
import com.example.ui.theme.GlassLavenderMist
import com.example.ui.theme.GlassQuartzFrosted
import com.example.ui.theme.GlassRastaRed
import com.example.ui.theme.GlassRastaYellow
import com.example.ui.theme.GlassSlimeGreen
import com.example.ui.theme.GlassSmokeGray
import com.example.ui.theme.GlassTealMint
import com.example.ui.theme.GlassTitaniumGray
import com.example.ui.theme.GlassWigWagRed
import com.example.ui.theme.HerbDeepGreen
import com.example.ui.theme.HerbGreen
import com.example.ui.theme.HerbTrichome
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HoloGold
import com.example.ui.theme.HoloRose
import com.example.ui.theme.LighterBrassGold
import com.example.ui.theme.LighterPlasmaViolet
import com.example.ui.theme.PaperBerryBlue
import com.example.ui.theme.PaperClearCellulose
import com.example.ui.theme.PaperHempTan
import com.example.ui.theme.PaperRosePink
import com.example.ui.theme.PaperSheetCream
import com.example.ui.theme.RarityBoof
import com.example.ui.theme.RarityExotic
import com.example.ui.theme.SerratedLeafDark
import com.example.ui.theme.SerratedLeafGreen
import com.example.ui.theme.SeshHeady
import com.example.ui.theme.SmokeWisp
import com.example.ui.theme.TorchCarbonSlate
import com.example.ui.theme.TorchFlameCyan
import com.example.ui.theme.TorchNeonOrange
import com.example.ui.theme.WaxBubbleSand
import com.example.ui.theme.WaxDarkTrim
import com.example.ui.theme.WaxDiamondIce
import com.example.ui.theme.WaxHoneyAmber
import com.example.ui.theme.WaxIvoryRosin
import com.example.ui.theme.WaxJamRuby
import com.example.ui.theme.WaxPiatellaBrown
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun resolveCartoonColor(key: String, fallback: Color = GlassAqua): Color =
    when (key.uppercase()) {
        "CLEAR" -> GlassAqua
        "FROST", "ICE" -> GlassQuartzFrosted
        "AQUA", "CYAN" -> GlassAqua
        "BLUE" -> GlassBlueCartoon
        "COBALT" -> GlassCobaltTint
        "COSMIC", "INDIGO" -> GlassCosmicNavy
        "TEAL", "MINT" -> GlassTealMint
        "EMERALD" -> GlassEmeraldTint
        "GREEN" -> HerbGreen
        "LIME" -> BudLimeBright
        "SLIME" -> GlassSlimeGreen
        "NEON", "HEADY_NEON" -> GlassHeadyNeon
        "PINK", "HEADY_PINK" -> GlassIcePink
        "ROSE" -> PaperRosePink
        "CORAL" -> GlassCoralGlow
        "RED", "RUBY" -> GlassWigWagRed
        "RASTA" -> GlassRastaRed
        "ORANGE", "TANGERINE" -> TorchNeonOrange
        "AMBER", "HONEY" -> GlassFumedAmber
        "GOLD", "HEADY_GOLD", "BRASS" -> HoloGold
        "YELLOW" -> GlassRastaYellow
        "PURPLE", "VIOLET", "HEADY_PURPLE", "GRAPE" -> GlassDichroPurple
        "LAVENDER" -> GlassLavenderMist
        "MAGENTA" -> BasementNeonPink
        "HEADY", "HEADY_CYAN" -> SeshHeady
        "HEADY_GREEN" -> GlassHeadyNeon
        "SMOKE", "GRAY", "CHARCOAL" -> GlassSmokeGray
        "SILVER", "TITANIUM" -> GlassTitaniumGray
        "SLATE", "CARBON" -> TorchCarbonSlate
        "DARK", "BLACK" -> ComicInkBlack
        "WHITE" -> PaperSheetCream
        "CREAM", "IVORY" -> WaxIvoryRosin
        "HEMP", "TAN", "BAMBOO" -> PaperHempTan
        "BROWN" -> WaxPiatellaBrown
        "OLIVE", "WOOD" -> BudOliveBrick
        "DARK_TRIM" -> WaxDarkTrim
        else -> fallback
    }

internal fun resolveFlowerPair(paletteKey: String): Pair<Color, Color> {
    val parts = paletteKey.split("_")
    val first = parts.firstOrNull().orEmpty()
    val second = parts.getOrNull(1).orEmpty()
    val primary = when (first) {
        "MINT" -> BudCyanMint
        "RAINBOW" -> BudLimeBright
        "DEEP", "DARK" -> BudForestDeep
        "CHERRY", "CRIMSON" -> BudBerryCrimson
        "GOLD", "YELLOW", "TROPICAL", "SUN" -> CartoonStarYellow
        "PINK", "MAGENTA" -> BudPinkPistil
        "LAVENDER", "PURPLE", "VIOLET", "GRAPE" -> BudPurpleFrost
        "ORANGE", "TANGERINE" -> BudOrangeHairs
        "SNOW", "FROST", "ICE", "CREAM" -> HerbTrichome
        "COBALT" -> GlassCobaltTint
        "RUBY" -> GlassRastaRed
        "NEON" -> GlassHeadyNeon
        "AMBER" -> GlassFumedAmber
        "EMERALD", "AURORA" -> HerbGreen
        "FOREST" -> HerbDeepGreen
        "CITRUS" -> BudLimeBright
        "BERRY" -> BudBerryCrimson
        "OLIVE", "SAGE", "LIGHT" -> BudOliveBrick
        "DRY", "TAN", "WOOD", "RUST" -> RarityBoof
        else -> HerbGreen
    }
    val accent = when (second) {
        "PURPLE", "VIOLET" -> BudPurpleFrost
        "LIME" -> BudLimeBright
        "CITRUS", "GOLD" -> HoloGold
        "FROST", "SNOW" -> HerbTrichome
        "MINT" -> BudCyanMint
        "ORANGE" -> BudOrangeHairs
        "BERRY", "PINK" -> BudPinkPistil
        "DARK", "BROWN", "GRAY" -> WaxDarkTrim
        "EMERALD", "GREEN" -> HerbDeepGreen
        "AMBER" -> WaxHoneyAmber
        "TAN", "OLIVE" -> RarityBoof
        "CREAM" -> CartoonCreamFrame
        else -> RarityExotic
    }
    return primary to accent
}

internal fun resolveConcentratePair(paletteKey: String): Pair<Color, Color> {
    val parts = paletteKey.split("_")
    val first = parts.firstOrNull().orEmpty()
    val second = parts.getOrNull(1).orEmpty()
    val body = when (first) {
        "GOLD", "SUN", "YELLOW" -> DabGoldenWax
        "ICE", "DIAMOND", "CLEAR" -> WaxDiamondIce
        "CARAMEL", "HONEY", "AMBER" -> WaxHoneyAmber
        "BLONDE", "CREAM", "IVORY", "BANANA" -> WaxIvoryRosin
        "RUBY", "CRIMSON" -> WaxJamRuby
        "MINT", "LIME" -> BudCyanMint
        "PINK" -> GlassIcePink
        "CYAN" -> HoloCyan
        "VIOLET", "PURPLE" -> GlassDichroPurple
        "ORANGE", "TANGERINE" -> EmberBright
        "BLUE" -> GlassBlueCartoon
        "EMERALD" -> GlassEmeraldTint
        "BROWN", "DARK", "CHARCOAL", "BLACK" -> WaxDarkTrim
        "GRAY", "OLIVE", "TAN" -> WaxPiatellaBrown
        else -> DabGoldenWax
    }
    val trim = when (second) {
        "GOLD", "TROPIC" -> HoloGold
        "AMBER" -> WaxHoneyAmber
        "SPARKLE", "CRYSTAL", "ICE" -> WaxDiamondIce
        "CREAM", "IVORY" -> WaxIvoryRosin
        "GREEN", "LIME" -> HerbGreen
        "EMERALD" -> GlassEmeraldTint
        "HONEY" -> DabGoldenWax
        "RUBY" -> WaxJamRuby
        "TAN" -> WaxBubbleSand
        "BROWN", "TRIM" -> WaxDarkTrim
        "OLIVE" -> BudOliveBrick
        "GRAY" -> AshGray
        else -> CartoonStarYellow
    }
    return body to trim
}

/**
 * Psychedelic comic-book sunburst, swirl arcs, and twinkling stars matching the playmat art
 * without muddying the background drawable underneath.
 */
internal fun DrawScope.drawCardBackdropPattern(seed: Int, accent: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val absSeed = abs(seed)
    val style = absSeed % 4

    // Soft glowing center halo behind the card illustration
    drawCircle(
        brush = Brush.radialGradient(
            listOf(accent.copy(alpha = 0.34f), Color.Transparent),
            center = Offset(cx, cy),
            radius = size.maxDimension * 0.54f
        ),
        radius = size.maxDimension * 0.54f,
        center = Offset(cx, cy)
    )

    when (style) {
        0 -> {
            // Psychedelic sunburst rays
            val count = 12
            for (i in 0 until count) {
                val a = (i * 360f / count) * (Math.PI / 180.0)
                val ex = cx + cos(a).toFloat() * size.maxDimension * 0.66f
                val ey = cy + sin(a).toFloat() * size.maxDimension * 0.66f
                drawLine(accent.copy(alpha = 0.22f), Offset(cx, cy), Offset(ex, ey), strokeWidth = 3f, cap = StrokeCap.Round)
            }
        }
        1 -> {
            // Groovy corner smoke curls
            val curl = Path().apply {
                moveTo(0f, h * 0.26f)
                cubicTo(w * 0.24f, h * 0.06f, w * 0.28f, h * 0.38f, w * 0.42f, h * 0.14f)
            }
            drawPath(curl, color = HoloCyan.copy(alpha = 0.26f), style = Stroke(3.2f, cap = StrokeCap.Round))
            val curl2 = Path().apply {
                moveTo(w, h * 0.78f)
                cubicTo(w * 0.74f, h * 0.94f, w * 0.70f, h * 0.66f, w * 0.58f, h * 0.88f)
            }
            drawPath(curl2, color = HoloRose.copy(alpha = 0.26f), style = Stroke(3.2f, cap = StrokeCap.Round))
        }
        2 -> {
            // Twin cosmic rings
            drawCircle(accent.copy(alpha = 0.26f), radius = size.minDimension * 0.38f, center = Offset(cx, cy), style = Stroke(2.2f))
            drawCircle(HoloGold.copy(alpha = 0.22f), radius = size.minDimension * 0.46f, center = Offset(cx, cy), style = Stroke(1.6f))
        }
        else -> {
            // Retro swirling nebula ribbon
            drawArc(
                color = accent.copy(alpha = 0.25f),
                startAngle = -35f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(w * 0.12f, h * 0.14f),
                size = Size(w * 0.76f, h * 0.72f),
                style = Stroke(3f, cap = StrokeCap.Round)
            )
        }
    }

    // Corner 4-point cartoon sparkles
    drawCartoonStar(Offset(w * 0.14f, h * 0.16f), size.minDimension * 0.055f, HoloGold.copy(alpha = 0.85f))
    drawCartoonStar(Offset(w * 0.86f, h * 0.20f), size.minDimension * 0.045f, CrystalFacetWhite.copy(alpha = 0.78f))
    if (absSeed % 2 == 0) {
        drawCartoonStar(Offset(w * 0.84f, h * 0.82f), size.minDimension * 0.050f, HoloCyan.copy(alpha = 0.80f))
    }
}

/**
 * Draws an unmistakable 5-blade serrated cartoon cannabis leaf with central veins & comic outline.
 */
internal fun DrawScope.drawCannabisLeaf(
    center: Offset,
    leafRadius: Float,
    angleDeg: Float = 0f,
    fillColor: Color = SerratedLeafGreen,
    shadeColor: Color = SerratedLeafDark
) {
    rotate(angleDeg, pivot = center) {
        val ink = Stroke((leafRadius * 0.095f).coerceIn(1.2f, 2.8f), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val blades = listOf(
            -68f to 0.56f,
            -34f to 0.82f,
            0f to 1.0f,
            34f to 0.82f,
            68f to 0.56f
        )
        // Tiny stem
        drawLine(
            color = shadeColor,
            start = Offset(center.x, center.y),
            end = Offset(center.x, center.y + leafRadius * 0.34f),
            strokeWidth = (leafRadius * 0.11f).coerceAtLeast(1.4f),
            cap = StrokeCap.Round
        )
        blades.forEach { (deg, lenScale) ->
            rotate(deg, pivot = center) {
                val len = leafRadius * lenScale
                val halfW = len * 0.21f
                val bladePath = Path().apply {
                    moveTo(center.x, center.y)
                    // Left serrated teeth up to tip
                    lineTo(center.x - halfW * 0.85f, center.y - len * 0.26f)
                    lineTo(center.x - halfW * 0.52f, center.y - len * 0.30f)
                    lineTo(center.x - halfW * 1.0f, center.y - len * 0.54f)
                    lineTo(center.x - halfW * 0.45f, center.y - len * 0.60f)
                    lineTo(center.x - halfW * 0.62f, center.y - len * 0.78f)
                    lineTo(center.x, center.y - len)
                    // Right serrated teeth down to stem
                    lineTo(center.x + halfW * 0.62f, center.y - len * 0.78f)
                    lineTo(center.x + halfW * 0.45f, center.y - len * 0.60f)
                    lineTo(center.x + halfW * 1.0f, center.y - len * 0.54f)
                    lineTo(center.x + halfW * 0.52f, center.y - len * 0.30f)
                    lineTo(center.x + halfW * 0.85f, center.y - len * 0.26f)
                    close()
                }
                drawPath(
                    path = bladePath,
                    brush = Brush.verticalGradient(
                        listOf(fillColor, shadeColor),
                        startY = center.y - len,
                        endY = center.y
                    )
                )
                drawPath(path = bladePath, color = shadeColor.copy(alpha = 0.75f), style = ink)
                drawLine(
                    color = HerbTrichome.copy(alpha = 0.45f),
                    start = center,
                    end = Offset(center.x, center.y - len * 0.80f),
                    strokeWidth = (leafRadius * 0.045f).coerceAtLeast(1f)
                )
            }
        }
    }
}

/**
 * Draws a soft 4-point highlight sparkle.
 */
internal fun DrawScope.drawCartoonStar(center: Offset, radius: Float, color: Color, withInk: Boolean = false) {
    val inner = radius * 0.34f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path, color = color)
    if (withInk) {
        drawPath(path, color = CrystalFacetWhite.copy(alpha = 0.65f), style = Stroke(0.9f, join = StrokeJoin.Round))
    }
}

/**
 * Draws a faceted crystal trichome / diamond shard with bright highlight facet.
 */
internal fun DrawScope.drawFacetedCrystal(
    center: Offset,
    crystalH: Float,
    crystalW: Float,
    angleDeg: Float,
    fillColor: Color
) {
    rotate(angleDeg, pivot = center) {
        val path = Path().apply {
            moveTo(center.x, center.y - crystalH * 0.55f)
            lineTo(center.x + crystalW * 0.5f, center.y - crystalH * 0.14f)
            lineTo(center.x + crystalW * 0.42f, center.y + crystalH * 0.45f)
            lineTo(center.x, center.y + crystalH * 0.55f)
            lineTo(center.x - crystalW * 0.42f, center.y + crystalH * 0.45f)
            lineTo(center.x - crystalW * 0.5f, center.y - crystalH * 0.14f)
            close()
        }
        drawPath(path, brush = Brush.linearGradient(listOf(CrystalFacetWhite, fillColor.copy(alpha = 0.85f))))
        drawLine(
            color = Color.White.copy(alpha = 0.88f),
            start = Offset(center.x, center.y - crystalH * 0.52f),
            end = Offset(center.x - crystalW * 0.12f, center.y + crystalH * 0.42f),
            strokeWidth = 1.4f
        )
        drawPath(path, color = CrystalFacetWhite.copy(alpha = 0.55f), style = Stroke(1f, join = StrokeJoin.Round))
    }
}

/**
 * Draws soft layered translucent vapor wisps rising from a piece or joint.
 */
internal fun DrawScope.drawCartoonSmokePlume(
    start: Offset,
    widthSpan: Float,
    heightSpan: Float,
    tint: Color = SmokeWisp,
    accent: Color = HoloCyan
) {
    val wisps = listOf(
        Offset(start.x, start.y) to widthSpan * 0.22f,
        Offset(start.x + widthSpan * 0.16f, start.y - heightSpan * 0.28f) to widthSpan * 0.28f,
        Offset(start.x + widthSpan * 0.34f, start.y - heightSpan * 0.56f) to widthSpan * 0.34f,
        Offset(start.x + widthSpan * 0.54f, start.y - heightSpan * 0.74f) to widthSpan * 0.28f
    )
    wisps.forEachIndexed { idx, (pos, r) ->
        val fade = (1f - idx * 0.18f).coerceAtLeast(0.25f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(
                    tint.copy(alpha = 0.42f * fade),
                    accent.copy(alpha = 0.12f * fade),
                    Color.Transparent
                )
            ),
            radius = r,
            center = pos
        )
    }
}

internal fun resolvePaperColor(artStyleTag: String, fallback: Color): Color {
    val key = artStyleTag.substringAfter(":", "").uppercase()
    return when (key) {
        "WHITE", "RICE" -> PaperSheetCream
        "HEMP", "BAMBOO" -> PaperHempTan
        "BLUE" -> PaperBerryBlue
        "GOLD" -> HoloGold
        "CLEAR" -> PaperClearCellulose
        "ROSE" -> PaperRosePink
        "EMERALD" -> HerbDeepGreen
        "DARK" -> TorchCarbonSlate
        "PURPLE" -> GlassDichroPurple
        "CYAN" -> GlassAqua
        "SILVER" -> GlassTitaniumGray
        else -> fallback
    }
}

internal fun resolveLighterColors(artStyleTag: String): Triple<Color, Color, String> {
    val parts = artStyleTag.split(":")
    val form = parts.getOrNull(0) ?: "LTR_FLINT"
    val col = parts.getOrNull(1) ?: "CORAL"
    val body = when (col) {
        "CORAL" -> EmberCoral
        "LIME" -> BudLimeBright
        "BLUE" -> GlassCobaltTint
        "WHITE" -> PaperSheetCream
        "HEMP" -> HerbGreen
        "PINK" -> GlassIcePink
        "RASTA" -> GlassRastaRed
        "GOLD" -> GlassFumedAmber
        "BRASS" -> LighterBrassGold
        "VIOLET", "HEADY_PURPLE" -> LighterPlasmaViolet
        "SILVER" -> GlassTitaniumGray
        "CYAN" -> GlassAqua
        "HEADY_GOLD" -> HoloGold
        "HEADY_NEON" -> GlassHeadyNeon
        "HEADY_GREEN" -> HerbGreen
        else -> EmberCoral
    }
    val trim = when (col) {
        "HEMP" -> PaperHempTan
        "RASTA" -> GlassRastaYellow
        "HEADY_GOLD", "HEADY_PURPLE", "HEADY_NEON", "HEADY_GREEN" -> SeshHeady
        "VIOLET", "CYAN" -> TorchFlameCyan
        else -> HoloGold
    }
    return Triple(body, trim, form)
}

internal fun resolveTorchColors(artStyleTag: String): Triple<Color, Color, String> {
    val parts = artStyleTag.split(":")
    val form = parts.getOrNull(0) ?: "TRC_POCKET"
    val col = parts.getOrNull(1) ?: "AQUA"
    val body = resolveCartoonColor(col, GlassAqua)
    val flame = when {
        col.contains("HEADY") || col == "NEON" -> SeshHeady
        col == "PURPLE" -> GlassLavenderMist
        else -> TorchFlameCyan
    }
    return Triple(body, flame, form)
}
