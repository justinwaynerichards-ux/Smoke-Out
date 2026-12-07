package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SeshCard
import com.example.model.SeshCategory
import com.example.model.SeshRarity
import com.example.model.SmokeOffCard
import com.example.model.StashCard
import com.example.model.StrainKind
import com.example.model.StrainRarity
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.CardFrameDark
import com.example.ui.theme.CardInnerBevel
import com.example.ui.theme.CharcoalMist
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HoloCyan
import com.example.ui.theme.HoloGold
import com.example.ui.theme.HoloRose
import com.example.ui.theme.RarityBoof
import com.example.ui.theme.RarityExotic
import com.example.ui.theme.RarityMids
import com.example.ui.theme.RarityTopShelf
import com.example.ui.theme.SeshCommon
import com.example.ui.theme.SeshHeady
import com.example.ui.theme.SeshRare
import com.example.ui.theme.SeshUncommon
import com.example.ui.theme.VelvetCardSlate
import com.example.ui.theme.VelvetRulesBg
import kotlin.math.abs

fun SmokeOffCard.accentColor(): Color = when (this) {
    is StashCard -> when (rarity) {
        StrainRarity.BOOF -> RarityBoof
        StrainRarity.MIDS -> RarityMids
        StrainRarity.TOP_SHELF -> RarityTopShelf
        StrainRarity.EXOTIC -> RarityExotic
    }
    is SeshCard -> when (rarity) {
        SeshRarity.COMMON -> SeshCommon
        SeshRarity.UNCOMMON -> SeshUncommon
        SeshRarity.RARE -> SeshRare
        SeshRarity.HEADY -> SeshHeady
    }
}

fun SmokeOffCard.rarityLabel(): String = when (this) {
    is StashCard -> rarity.displayName
    is SeshCard -> rarity.displayName
}

fun SmokeOffCard.categoryIcon(): ImageVector = when (this) {
    is StashCard -> if (strainKind == StrainKind.FLOWER) Icons.Filled.Eco else Icons.Filled.Science
    is SeshCard -> when (category) {
        SeshCategory.SUPPLY -> Icons.Filled.LocalFireDepartment
        SeshCategory.ENVIRONMENT -> Icons.Filled.Place
        SeshCategory.ACCESSORY -> Icons.Filled.Shield
        SeshCategory.EFFECT -> Icons.Filled.Bolt
    }
}

fun SmokeOffCard.isFoilCard(): Boolean = when (this) {
    is StashCard -> rarity == StrainRarity.EXOTIC || rarity == StrainRarity.TOP_SHELF
    is SeshCard -> rarity == SeshRarity.HEADY || rarity == SeshRarity.RARE
}

private fun SmokeOffCard.boofFadeAlpha(): Float = when {
    this is StashCard && rarity == StrainRarity.BOOF -> 0.86f
    else -> 1f
}

@Composable
fun RarityBadge(
    label: String,
    color: Color,
    isHeady: Boolean = false
) {
    Surface(
        color = color.copy(alpha = 0.22f),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.border(1.2.dp, color, RoundedCornerShape(8.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (isHeady) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = "Unbreakable Heady",
                    tint = color,
                    modifier = Modifier.size(11.dp)
                )
            }
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

/**
 * Photorealistic luxury emerald-velvet & brushed-gold TCG card showcasing crisp
 * real cannabis nug, extract jar, and blown-glass artwork in an obsidian beveled frame.
 */
@Composable
fun SmokeOffTradingCard(
    card: SmokeOffCard,
    modifier: Modifier = Modifier,
    badgeRight: String? = null,
    isSelected: Boolean = false,
    compact: Boolean = false
) {
    val accent = card.accentColor()
    val isHeady = (card as? SeshCard)?.rarity == SeshRarity.HEADY
    val isExotic = (card as? StashCard)?.rarity == StrainRarity.EXOTIC
    val showHolo = isHeady || isExotic

    val shimmerShift = if (showHolo) {
        val infiniteTransition = rememberInfiniteTransition(label = "holo")
        val shift by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 320f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "holoShift"
        )
        shift
    } else 0f

    val borderBrush = when {
        showHolo -> Brush.linearGradient(
            colors = listOf(accent, HoloGold, HoloCyan, HoloRose, accent),
            start = Offset(shimmerShift, 0f),
            end = Offset(shimmerShift + 180f, 240f)
        )
        isSelected -> Brush.linearGradient(listOf(HoloGold, MaterialTheme.colorScheme.primary))
        else -> Brush.linearGradient(listOf(BrassRimGold.copy(alpha = 0.72f), accent.copy(alpha = 0.85f)))
    }

    val pointGem = when {
        badgeRight != null -> badgeRight
        card is StashCard -> "${card.basePoints}"
        card is SeshCard && card.bonusPoints > 0 -> "+${card.bonusPoints}"
        card is SeshCard && card.category == SeshCategory.EFFECT -> "ATK"
        card is SeshCard && card.category == SeshCategory.ACCESSORY -> "DEF"
        card is SeshCard && card.category == SeshCategory.ENVIRONMENT -> "ENV"
        else -> "GEAR"
    }

    val outerShape = RoundedCornerShape(if (compact) 10.dp else 14.dp)
    val innerShape = RoundedCornerShape(if (compact) 8.dp else 11.dp)

    Box(
        modifier = modifier
            .shadow(if (isSelected) 16.dp else 8.dp, outerShape)
            .clip(outerShape)
            .background(
                Brush.linearGradient(
                    listOf(CardInnerBevel, CardFrameDark, VelvetCardSlate)
                )
            )
            .border(
                width = when {
                    isSelected -> 2.4.dp
                    showHolo -> 2.0.dp
                    else -> 1.4.dp
                },
                brush = borderBrush,
                shape = outerShape
            )
            .padding(if (compact) 3.dp else 5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(innerShape)
                .background(VelvetCardSlate)
                .border(0.9.dp, HairlineBorder, innerShape)
                .padding(if (compact) 3.dp else 5.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Luxury Emerald Header Plate + Brushed Gold Corner Gem
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(5.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(CardInnerBevel, VelvetRulesBg)
                        )
                    )
                    .border(0.9.dp, accent.copy(alpha = 0.75f), RoundedCornerShape(5.dp))
                    .padding(horizontal = if (compact) 3.5.dp else 5.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = card.name,
                    fontSize = if (compact) 7.8.sp else 11.5.sp,
                    lineHeight = if (compact) 9.5.sp else 13.sp,
                    color = CharcoalMist,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(2.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (card is StashCard) BrassRimGold else accent)
                        .border(0.8.dp, CardFrameDark, CircleShape)
                        .padding(horizontal = if (compact) 3.5.dp else 5.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pointGem,
                        fontSize = if (compact) 7.2.sp else 10.sp,
                        color = DarkGoldText,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(Modifier.height(if (compact) 2.dp else 4.dp))

            // 2. Unique Procedural / 3D Isometric Artwork Window (Matches Field Models 1-to-1)
            val tintSeed = abs(card.id.hashCode()) % 5
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CardFrameDark)
                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
            ) {
                CartoonCardArtworkCanvas(
                    card = card,
                    accent = accent,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(card.boofFadeAlpha())
                )
                // Delicate ambient edge vignette + subtle strain/piece tint glaze without hiding details
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    accent.copy(alpha = if (tintSeed == 0) 0.04f else 0.11f),
                                    VelvetCardSlate.copy(alpha = 0.34f)
                                )
                            )
                        )
                )

                if (isHeady) {
                    Surface(
                        color = VelvetCardSlate.copy(alpha = 0.86f),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(3.dp)
                            .border(0.8.dp, SeshHeady, RoundedCornerShape(4.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = "Unbreakable",
                                tint = SeshHeady,
                                modifier = Modifier.size(8.dp)
                            )
                            if (!compact) {
                                Text(
                                    text = "HEADY",
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SeshHeady
                                )
                            }
                        }
                    }
                } else if (card.isFoilCard()) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = HoloGold,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(3.dp)
                            .size(if (compact) 9.dp else 12.dp)
                    )
                }

                if (!compact) {
                    Icon(
                        imageVector = card.categoryIcon(),
                        contentDescription = null,
                        tint = accent.copy(alpha = 0.90f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                            .size(14.dp)
                    )
                }
            }

            Spacer(Modifier.height(if (compact) 2.dp else 3.5.dp))

            // 3. Rarity / Subtype Pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(accent.copy(alpha = 0.18f))
                    .border(0.7.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 3.dp, vertical = 1.dp)
            ) {
                Text(
                    text = card.subtypeTag(),
                    fontSize = if (compact) 6.4.sp else 8.8.sp,
                    lineHeight = if (compact) 8.sp else 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!compact) {
                Spacer(Modifier.height(3.dp))
                val ruleText = when (card) {
                    is StashCard -> card.terpProfile
                    is SeshCard -> card.specialEffectLabel.ifBlank { card.description }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(5.dp))
                        .background(VelvetRulesBg)
                        .border(0.8.dp, HairlineBorder, RoundedCornerShape(5.dp))
                        .padding(horizontal = 5.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = ruleText,
                        fontSize = 9.5.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = CharcoalMist,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SmokeOffMiniCard(
    card: SmokeOffCard,
    modifier: Modifier = Modifier,
    badgeRight: String? = null,
    isSelected: Boolean = false
) {
    SmokeOffTradingCard(
        card = card,
        modifier = modifier,
        badgeRight = badgeRight,
        isSelected = isSelected,
        compact = true
    )
}
