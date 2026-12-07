package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardCatalog
import com.example.model.SeshCard
import com.example.model.SmokeOffCard
import com.example.model.StashCard
import com.example.ui.theme.BlacklightCyan
import com.example.ui.theme.BlacklightMagenta
import com.example.ui.theme.ComicOrangeBurst
import com.example.ui.theme.ComicYellow
import com.example.ui.theme.NeonLime
import com.example.ui.theme.UvBlacklightBg
import com.example.ui.theme.UvCardFrame
import com.example.ui.theme.UvMutedLavender
import com.example.ui.theme.UvVioletBorder

/**
 * Fans up to 3 signature cards from a deck as mini comic thumbnails for Match Setup & Deck Preview.
 */
@Composable
fun DeckPreviewThumbnailFan(
    cardIds: List<String>,
    modifier: Modifier = Modifier
) {
    val previewCards: List<SmokeOffCard> = remember(cardIds) {
        val cards = cardIds.mapNotNull { CardCatalog.getCard(it) }.distinctBy { it.id }
        val topStash = cards.filterIsInstance<StashCard>().maxByOrNull { it.basePoints }
        val topSesh = cards.filterIsInstance<SeshCard>()
            .sortedByDescending { it.rarity.ordinal * 10 + it.bonusPoints }
            .firstOrNull()
        val extra = cards.firstOrNull { it.id != topStash?.id && it.id != topSesh?.id }
        listOfNotNull(topSesh, topStash, extra).ifEmpty {
            CardCatalog.allCards.take(3)
        }
    }

    Box(
        modifier = modifier.size(width = 96.dp, height = 62.dp),
        contentAlignment = Alignment.Center
    ) {
        previewCards.forEachIndexed { idx, card ->
            val rot = when (idx) {
                0 -> -11f
                1 -> 0f
                else -> 11f
            }
            val offX = when (idx) {
                0 -> (-20).dp
                1 -> 0.dp
                else -> 20.dp
            }
            val offY = if (idx == 1) (-2).dp else 4.dp
            val accent = card.accentColor()
            Box(
                modifier = Modifier
                    .offset(x = offX, y = offY)
                    .size(width = 38.dp, height = 52.dp)
                    .graphicsLayer { rotationZ = rot }
                    .clip(RoundedCornerShape(7.dp))
                    .background(UvCardFrame)
                    .border(1.5.dp, accent, RoundedCornerShape(7.dp))
                    .padding(2.dp)
            ) {
                CartoonCardArtworkCanvas(
                    card = card,
                    accent = accent,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(5.dp))
                )
            }
        }
    }
}

data class LoungeNavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val accentColor: Color
)

@Composable
fun BlacklightLoungeBottomBar(
    currentRoute: String?,
    onSelectRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val destinations = remember {
        listOf(
            LoungeNavDestination(
                route = "home",
                label = "Lounge",
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                accentColor = NeonLime
            ),
            LoungeNavDestination(
                route = "pack_shop",
                label = "Shops",
                selectedIcon = Icons.Filled.Storefront,
                unselectedIcon = Icons.Outlined.Storefront,
                accentColor = ComicYellow
            ),
            LoungeNavDestination(
                route = "collection_binder",
                label = "Binder",
                selectedIcon = Icons.Filled.CollectionsBookmark,
                unselectedIcon = Icons.Outlined.CollectionsBookmark,
                accentColor = BlacklightMagenta
            ),
            LoungeNavDestination(
                route = "deck_builder",
                label = "Decks",
                selectedIcon = Icons.Filled.Layers,
                unselectedIcon = Icons.Outlined.Layers,
                accentColor = BlacklightCyan
            ),
            LoungeNavDestination(
                route = "almanac",
                label = "Almanac",
                selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
                unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
                accentColor = ComicOrangeBurst
            )
        )
    }

    val barShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(barShape)
            .background(UvBlacklightBg.copy(alpha = 0.94f))
            .border(width = 1.5.dp, color = UvVioletBorder, shape = barShape)
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            destinations.forEach { dest ->
                val selected = currentRoute == dest.route
                val pillColor by animateColorAsState(
                    targetValue = if (selected) dest.accentColor.copy(alpha = 0.22f) else Color.Transparent,
                    label = "navPillBg"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (selected) dest.accentColor else UvMutedLavender,
                    label = "navIconTint"
                )
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.06f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "navItemScale"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(RoundedCornerShape(14.dp))
                        .background(pillColor)
                        .then(
                            if (selected) {
                                Modifier.border(1.5.dp, dest.accentColor, RoundedCornerShape(14.dp))
                            } else {
                                Modifier
                            }
                        )
                        .clickable { onSelectRoute(dest.route) }
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                        .testTag("bottom_nav_${dest.route}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = dest.label,
                        tint = contentColor,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = dest.label,
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
