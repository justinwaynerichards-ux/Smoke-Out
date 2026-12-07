package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.GlassShopListing
import com.example.model.PackSku
import com.example.model.ShopVenue
import com.example.ui.components.BoosterPackFoilWrapper
import com.example.ui.components.ComicPanelCard
import com.example.ui.components.ComicStarburstBadge
import com.example.ui.components.GlassPieceDisplayArt
import com.example.ui.components.HoloShimmerOverlay
import com.example.ui.components.foilColors
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.ComicInkBlack
import com.example.ui.theme.RarityExotic
import com.example.ui.theme.SeshHeady
import com.example.ui.theme.UvDeepIndigo
import com.example.ui.theme.UvInkWhite
import com.example.ui.theme.UvVelvetSurface
import com.example.ui.theme.WalnutTrayDark
import com.example.ui.theme.WalnutTrayMid

@Composable
fun VenueHeaderBanner(
    venue: ShopVenue,
    detail: String
) {
    val accent = venueAccent(venue)
    ComicPanelCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = UvVelvetSurface,
        borderColor = accent,
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(UvVelvetSurface, accent.copy(alpha = 0.16f))))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = venue.title.uppercase(), style = MaterialTheme.typography.titleLarge, color = accent)
            Text(text = detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ShopPackCard(
    sku: PackSku,
    tokens: Long,
    isBusy: Boolean,
    onBuyAndRip: () -> Unit
) {
    val (_, _, foilAccent) = sku.foilColors()
    val canAfford = tokens >= sku.costTokens
    ComicPanelCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = UvVelvetSurface,
        borderColor = foilAccent,
        cornerRadius = 18.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            HoloShimmerOverlay(tint = foilAccent, alpha = 0.10f, modifier = Modifier.matchParentSize())
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BoosterPackFoilWrapper(
                    sku = sku,
                    ripProgress = 0f,
                    modifier = Modifier.size(width = 104.dp, height = 148.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ComicStarburstBadge(
                        text = sku.sealTag,
                        containerColor = foilAccent,
                        contentColor = ComicInkBlack
                    )
                    Text(
                        text = sku.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = sku.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = foilAccent
                    )
                    Text(
                        text = sku.oddsSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(2.dp))
                    Button(
                        onClick = onBuyAndRip,
                        enabled = canAfford && !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .border(1.8.dp, ComicInkBlack, RoundedCornerShape(12.dp))
                            .testTag("buy_pack_${sku.name.lowercase()}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = foilAccent,
                            contentColor = ComicInkBlack
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = ComicInkBlack,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (canAfford) "RIP • ${sku.costTokens} TOKENS" else "NEED ${sku.costTokens} TOKENS",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LockedVenueShutterCard(
    title: String,
    subtitle: String,
    progressText: String,
    currentCred: Long,
    requiredCred: Long,
    accent: Color
) {
    val progressFraction = (currentCred.toFloat() / requiredCred.toFloat()).coerceIn(0f, 1f)
    ComicPanelCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = UvVelvetSurface,
        borderColor = accent,
        cornerRadius = 20.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = accent, modifier = Modifier.size(42.dp))
            Text(text = title.uppercase(), style = MaterialTheme.typography.headlineSmall, color = accent)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            LinearProgressIndicator(
                progress = { progressFraction },
                color = accent,
                trackColor = UvDeepIndigo,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .testTag("cred_unlock_progress")
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.MilitaryTech, contentDescription = "Street Cred", tint = accent, modifier = Modifier.size(18.dp))
                Text(
                    text = progressText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun GlassShopWalnutShelf(
    shelfTitle: String,
    listings: List<GlassShopListing>,
    tokens: Long,
    isBusy: Boolean,
    onInspect: (GlassShopListing) -> Unit,
    onBuy: (GlassShopListing) -> Unit
) {
    ComicPanelCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = WalnutTrayDark,
        borderColor = BrassRimGold,
        cornerRadius = 18.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(WalnutTrayDark, WalnutTrayMid, WalnutTrayDark)))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = shelfTitle.uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = BrassRimGold,
                fontWeight = FontWeight.ExtraBold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listings.forEach { item ->
                    val canAfford = tokens >= item.priceTokens
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(UvDeepIndigo.copy(alpha = 0.92f))
                            .border(
                                width = 1.6.dp,
                                color = if (item.isPurchasedThisCycle) MaterialTheme.colorScheme.primary else SeshHeady,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onInspect(item) }
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        GlassPieceDisplayArt(
                            card = item.card,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(106.dp)
                        )
                        Text(
                            text = item.card.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = UvInkWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "+${item.card.bonusPoints} pts • Owned x${item.ownedCopies}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SeshHeady
                        )
                        Button(
                            onClick = { onBuy(item) },
                            enabled = !item.isPurchasedThisCycle && canAfford && !isBusy,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .border(1.5.dp, ComicInkBlack, RoundedCornerShape(10.dp))
                                .testTag("buy_glass_${item.card.id}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (item.isPurchasedThisCycle) MaterialTheme.colorScheme.primary else SeshHeady,
                                contentColor = ComicInkBlack
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            if (item.isPurchasedThisCycle) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("SOLD", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold)
                            } else {
                                Text("${item.priceTokens}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Brush.horizontalGradient(listOf(BrassRimGold.copy(alpha = 0.35f), BrassRimGold, BrassRimGold.copy(alpha = 0.35f))))
            )
        }
    }
}

@Composable
fun venueAccent(venue: ShopVenue): Color = when (venue) {
    ShopVenue.SMOKE_SHOP -> MaterialTheme.colorScheme.primary
    ShopVenue.DISPENSARY -> MaterialTheme.colorScheme.secondary
    ShopVenue.THE_DEALER -> RarityExotic
    ShopVenue.GLASS_SHOP -> SeshHeady
}
