package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.SmokeOffCard
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.CharcoalMist
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.GlassDropShadow
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HoloGold
import com.example.ui.theme.MatZoneSlot
import com.example.ui.theme.VelvetCardSlate

/**
 * Physical 3D stacked TCG card deck sitting on the emerald playmat for Stash Deck & Sesh Deck.
 */
@Composable
fun PhysicalCardDeckStack(
    title: String,
    count: Int,
    accent: Color,
    isDrawPhase: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp = 56.dp,
    cardHeight: Dp = 76.dp
) {
    val pulseAlpha = if (isDrawPhase) {
        val transition = rememberInfiniteTransition(label = "deckPulse")
        val a by transition.animateFloat(
            initialValue = 0.55f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(620, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "deckGlow"
        )
        a
    } else 0f

    val visibleLayers = when {
        count <= 0 -> 0
        count <= 4 -> 1
        count <= 12 -> 2
        count <= 24 -> 3
        else -> 4
    }

    Column(
        modifier = modifier.clickable(enabled = isDrawPhase && count > 0, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = cardWidth + 10.dp, height = cardHeight + 10.dp)
                .tabletopCardDepth(tiltX = 12f, tiltZ = -3f),
            contentAlignment = Alignment.Center
        ) {
            if (count == 0) {
                Box(
                    modifier = Modifier
                        .size(width = cardWidth, height = cardHeight)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MatZoneSlot.copy(alpha = 0.6f))
                        .border(1.2.dp, HairlineBorder, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "EMPTY",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent.copy(alpha = 0.75f)
                    )
                }
            } else {
                for (layer in visibleLayers downTo 1) {
                    val shift = (layer * 1.9).dp
                    Box(
                        modifier = Modifier
                            .offset(x = shift, y = shift)
                            .size(width = cardWidth, height = cardHeight)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (layer % 2 == 0) VelvetCardSlate else BrassRimGold.copy(alpha = 0.55f))
                            .border(1.dp, GlassDropShadow, RoundedCornerShape(8.dp))
                    )
                }

                val topShape = RoundedCornerShape(8.dp)
                Box(
                    modifier = Modifier
                        .offset(y = if (isDrawPhase) (-3).dp else 0.dp)
                        .size(width = cardWidth, height = cardHeight)
                        .shadow(if (isDrawPhase) 10.dp else 4.dp, topShape)
                        .clip(topShape)
                        .background(VelvetCardSlate)
                        .border(
                            width = if (isDrawPhase) 2.2.dp else 1.4.dp,
                            color = if (isDrawPhase) accent.copy(alpha = pulseAlpha) else BrassRimGold.copy(alpha = 0.75f),
                            shape = topShape
                        )
                        .padding(1.5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(6.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_card_back_1796440073156),
                            contentDescription = "$title Deck",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            color = VelvetCardSlate.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 4.dp)
                                .border(0.9.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                        ) {
                            Text(
                                text = title,
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(VelvetCardSlate)
                                .border(1.1.dp, if (isDrawPhase) HoloGold else accent, CircleShape)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "$count",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CharcoalMist
                            )
                        }
                    }
                }
            }
        }

        if (isDrawPhase && count > 0) {
            Surface(
                color = accent,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.border(1.dp, BrassRimGold, RoundedCornerShape(6.dp))
            ) {
                Text(
                    text = "DRAW!",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkGoldText,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
    }
}

/**
 * Face-up Used / Discarded card pile rendered with the photorealistic card artwork & velvet frame.
 */
@Composable
fun UsedCardPileStack(
    usedPile: List<SmokeOffCard>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardWidth: Dp = 54.dp,
    cardHeight: Dp = 74.dp
) {
    val topCard = usedPile.lastOrNull()
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = cardWidth + 10.dp, height = cardHeight + 10.dp)
                .tabletopCardDepth(tiltX = 12f, tiltZ = -3f),
            contentAlignment = Alignment.Center
        ) {
            if (topCard == null) {
                Box(
                    modifier = Modifier
                        .size(width = cardWidth, height = cardHeight)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MatZoneSlot.copy(alpha = 0.6f))
                        .border(1.2.dp, HairlineBorder, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "USED",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            } else {
                val underLayers = usedPile.size.coerceAtMost(3)
                for (i in underLayers downTo 1) {
                    val rot = if (i % 2 == 0) -4f else 3f
                    Box(
                        modifier = Modifier
                            .rotate(rot)
                            .offset(x = (i * 1.6).dp, y = (i * 1.6).dp)
                            .size(width = cardWidth, height = cardHeight)
                            .clip(RoundedCornerShape(8.dp))
                            .background(VelvetCardSlate)
                            .border(1.dp, BrassRimGold.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                    )
                }
                val accent = topCard.accentColor()
                Box(
                    modifier = Modifier
                        .rotate(-3f)
                        .size(width = cardWidth, height = cardHeight)
                        .shadow(4.dp, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                        .background(VelvetCardSlate)
                        .border(1.4.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                        .padding(1.5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(6.dp))
                    ) {
                        CartoonCardArtworkCanvas(
                            card = topCard,
                            accent = accent,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Surface(
                        color = VelvetCardSlate.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(2.dp)
                    ) {
                        Text(
                            text = topCard.name,
                            fontSize = 6.5.sp,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(VelvetCardSlate)
                            .border(1.dp, accent, CircleShape)
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "${usedPile.size}",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CharcoalMist
                        )
                    }
                }
            }
        }
        Surface(
            color = VelvetCardSlate.copy(alpha = 0.82f),
            shape = RoundedCornerShape(5.dp)
        ) {
            Text(
                text = "USED (${usedPile.size})",
                fontSize = 7.5.sp,
                fontWeight = FontWeight.Bold,
                color = CharcoalMist,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
            )
        }
    }
}
