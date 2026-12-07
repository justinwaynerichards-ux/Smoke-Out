package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.SeshCard
import com.example.model.SeshCategory
import com.example.model.SmokeOffCard
import com.example.model.StashCard
import com.example.model.StrainKind
import com.example.model.SupplyKind
import com.example.model.torchMaxUses
import com.example.ui.theme.CardFrameDark
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.VelvetCardSlate
import com.example.ui.theme.VelvetRulesBg
import kotlin.math.abs

fun SmokeOffCard.subtypeTag(): String = when (this) {
    is StashCard -> if (strainKind == StrainKind.FLOWER) {
        "FLOWER • ${rarity.displayName.uppercase()}"
    } else {
        "${concentrateFormat?.displayName?.uppercase() ?: "DAB"} • ${rarity.displayName.uppercase()}"
    }
    is SeshCard -> when (category) {
        SeshCategory.SUPPLY -> "${supplyKind?.displayName?.uppercase() ?: "SUPPLY"} • ${rarity.displayName.uppercase()}"
        SeshCategory.ENVIRONMENT -> "HOTBOX • ${environmentScope?.name?.replace("_", " ") ?: "ENV"}"
        SeshCategory.ACCESSORY -> "SHIELD • ${accessoryKind?.displayName?.uppercase() ?: "DEFENSE"}"
        SeshCategory.EFFECT -> "DISRUPTION • ${rarity.displayName.uppercase()}"
    }
}

/**
 * Renders a 100% unique custom illustration for every card:
 * - Bongs, Pipes, Rigs, Nectar Collectors, Bangers, Slurpers, and Torches render their
 *   exact 3D isometric field model so card image and tabletop piece match 1-to-1.
 * - Flower, Concentrates, Papers, Lighters, Butane, Hotboxes, Shields, and Effects render
 *   bespoke procedural illustrations seeded by artStyleTag and card ID.
 */
@Composable
fun CartoonCardArtworkCanvas(
    card: SmokeOffCard,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(VelvetRulesBg, CardFrameDark, ObsidianEmerald),
                center = Offset(size.width * 0.5f, size.height * 0.45f),
                radius = size.maxDimension * 0.85f
            )
        )
        val seed = abs(card.id.hashCode())
        drawCardBackdropPattern(seed = seed, accent = accent)

        when (card) {
            is StashCard -> {
                if (card.strainKind == StrainKind.FLOWER) {
                    drawUniqueFlowerStrain(card)
                } else {
                    drawUniqueConcentrate(card)
                }
            }
            is SeshCard -> when (card.category) {
                SeshCategory.SUPPLY -> when (card.supplyKind) {
                    SupplyKind.BONG,
                    SupplyKind.HAND_PIPE -> drawIsometricGlassPiece(
                        cardId = card.id,
                        artStyleTag = card.artStyleTag,
                        packedFlower = null,
                        isBowlReady = false,
                        deadWeedCursed = false,
                        bubblePhase = (seed % 10) / 10f
                    )
                    SupplyKind.RIG,
                    SupplyKind.NECTAR_COLLECTOR -> drawIsometricDabStation(
                        rigCard = card,
                        attachmentCard = null,
                        dabCard = null,
                        bangerLoadedDab = null,
                        torchCard = null,
                        torchUsesRemaining = 0,
                        torchMaxUses = 1,
                        isRefillingTorch = false,
                        isHeating = false,
                        isHeatedReady = false,
                        heatPulse = 0.8f,
                        bubblePhase = (seed % 10) / 10f
                    )
                    SupplyKind.BANGER,
                    SupplyKind.TERP_SLURPER -> drawIsoQuartzAttachment(
                        cardId = card.id,
                        artStyleTag = card.artStyleTag,
                        cx = size.width * 0.52f,
                        cy = size.height * 0.52f,
                        scaleSize = size.minDimension * 0.72f,
                        loadedDab = null,
                        isHeating = false,
                        isHeatedReady = false,
                        heatPulse = 0.8f
                    )
                    SupplyKind.TORCH -> drawIsoButaneTorch(
                        torch = card,
                        usesRemaining = card.torchMaxUses(),
                        maxUses = card.torchMaxUses(),
                        isRefilling = false,
                        isHeating = true,
                        heatPulse = 0.92f,
                        jetTarget = Offset(size.width * 0.16f, size.height * 0.18f),
                        cxOverride = size.width * 0.62f,
                        tankWOverride = size.width * 0.24f
                    )
                    else -> drawUniqueSupplyNonGlass(card)
                }
                SeshCategory.ENVIRONMENT,
                SeshCategory.ACCESSORY,
                SeshCategory.EFFECT -> drawUniqueSupplyNonGlass(card)
            }
        }
    }
}

@Composable
fun CardVectorEmblem(
    card: SmokeOffCard,
    accent: Color,
    size: Dp = 30.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .background(VelvetCardSlate.copy(alpha = 0.92f), CircleShape)
            .border(1.2.dp, accent, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        CartoonCardArtworkCanvas(
            card = card,
            accent = accent,
            modifier = Modifier.size(size * 0.76f)
        )
    }
}
