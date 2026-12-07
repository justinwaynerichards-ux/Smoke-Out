package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Token
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SaveSlotProfile
import com.example.engine.SmokeOffScoring
import com.example.model.GlassShopListing
import com.example.model.PackSku
import com.example.model.ShopCatalog
import com.example.model.ShopVenue
import com.example.model.SmokeOffCard
import com.example.ui.components.ComicPanelCard
import com.example.ui.components.ComicStarburstBadge
import com.example.ui.components.HoloShimmerOverlay
import com.example.ui.theme.BlacklightCyan
import com.example.ui.theme.ComicYellow
import com.example.ui.theme.NeonLime
import com.example.ui.theme.RarityExotic
import com.example.ui.theme.SeshHeady
import com.example.ui.theme.UvBlacklightBg
import com.example.ui.theme.UvDeepIndigo
import com.example.ui.theme.UvVelvetSurface
import com.example.ui.theme.UvVioletBorder
import com.example.ui.viewmodel.PackPullSession
import kotlinx.coroutines.delay

@Composable
fun PackOpeningScreen(
    activeSlot: SaveSlotProfile?,
    ownedCounts: Map<String, Int>,
    packSession: PackPullSession?,
    isBusy: Boolean,
    onOpenPack: (PackSku) -> Unit,
    onRefreshGlassShop: () -> Unit,
    onCheckAutoRefresh: () -> Unit,
    onBuyGlassPiece: (GlassShopListing) -> Unit,
    onClearReveal: () -> Unit,
    onOpenBinder: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedVenue by remember { mutableStateOf(ShopVenue.SMOKE_SHOP) }
    var inspectedCard by remember { mutableStateOf<SmokeOffCard?>(null) }

    BackHandler {
        if (packSession != null) onClearReveal() else onBack()
    }

    if (packSession != null) {
        PackOpeningStage(
            session = packSession,
            ownedCounts = ownedCounts,
            onCompleteAndCollect = onClearReveal,
            onInspectCard = { inspectedCard = it },
            modifier = modifier
        )
        inspectedCard?.let { CardInspectDialog(card = it, onDismiss = { inspectedCard = null }) }
        return
    }

    val tokens = activeSlot?.terpTokens ?: 0L
    val streetCred = activeSlot?.streetCred ?: 0L
    val rank = SmokeOffScoring.rankForCred(streetCred)
    val dealerUnlocked = ShopCatalog.isDealerUnlocked(activeSlot)
    val glassUnlocked = ShopCatalog.isGlassShopUnlocked(activeSlot)

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(selectedVenue, activeSlot?.glassShopRefreshEpochMs, glassUnlocked) {
        if (selectedVenue == ShopVenue.GLASS_SHOP && glassUnlocked) {
            onCheckAutoRefresh()
            while (true) {
                nowMs = System.currentTimeMillis()
                onCheckAutoRefresh()
                delay(1000L)
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(UvVelvetSurface.copy(alpha = 0.92f))
                    .border(1.dp, UvVioletBorder)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("pack_shop_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = "SHOPS & GALLERY",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ComicYellow
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onOpenBinder,
                        modifier = Modifier.testTag("shop_open_binder")
                    ) {
                        Icon(
                            Icons.Filled.CollectionsBookmark,
                            contentDescription = "Open Collection Binder",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    Surface(
                        color = UvDeepIndigo,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.border(1.3.dp, NeonLime, RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            text = "$streetCred Cred (${rank.title})",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonLime,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.border(1.5.dp, ComicYellow, RoundedCornerShape(10.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.Token,
                                contentDescription = "Terp Tokens",
                                tint = ComicYellow,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "$tokens",
                                style = MaterialTheme.typography.labelMedium,
                                color = ComicYellow
                            )
                        }
                    }
                }
            }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(UvDeepIndigo.copy(alpha = 0.85f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ShopVenue.entries) { venue ->
                    val isLocked = (venue == ShopVenue.THE_DEALER && !dealerUnlocked) ||
                        (venue == ShopVenue.GLASS_SHOP && !glassUnlocked)
                    val isSelected = selectedVenue == venue
                    val accent = venueAccent(venue)
                    Surface(
                        color = if (isSelected) accent.copy(alpha = 0.24f) else UvVelvetSurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .border(
                                width = if (isSelected) 2.dp else 1.2.dp,
                                color = if (isSelected) accent else UvVioletBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedVenue = venue }
                            .testTag("shop_tab_${venue.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isLocked) {
                                Icon(
                                    Icons.Filled.Lock,
                                    contentDescription = "Locked",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                            } else if (venue == ShopVenue.GLASS_SHOP) {
                                Icon(
                                    Icons.Filled.Diamond,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = venue.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isLocked) "Locked" else venue.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    ComicPanelCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = venueAccent(selectedVenue),
                        cornerRadius = 18.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_comic_shops_marquee_1796578482959),
                                contentDescription = "Blacklight Strip Mall Shops",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            HoloShimmerOverlay(tint = venueAccent(selectedVenue), alpha = 0.14f)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                UvBlacklightBg.copy(alpha = 0.90f),
                                                UvBlacklightBg.copy(alpha = 0.45f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                                    .padding(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.align(Alignment.CenterStart),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    ComicStarburstBadge(
                                        text = selectedVenue.subtitle,
                                        containerColor = venueAccent(selectedVenue)
                                    )
                                    Text(
                                        text = selectedVenue.title.uppercase(),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                when (selectedVenue) {
                    ShopVenue.SMOKE_SHOP, ShopVenue.DISPENSARY -> {
                        val packs = ShopCatalog.packsForVenue(selectedVenue)
                        item {
                            VenueHeaderBanner(
                                venue = selectedVenue,
                                detail = if (selectedVenue == ShopVenue.SMOKE_SHOP) {
                                    "Sesh gear, rolling papers, lighters, torches, butane & environments. Unowned cards drop first!"
                                } else {
                                    "Flower & Concentrate strains across Boof, Mids & Top Shelf. Exotic strains live only with The Dealer."
                                }
                            )
                        }
                        items(packs, key = { it.name }) { sku ->
                            ShopPackCard(
                                sku = sku,
                                tokens = tokens,
                                isBusy = isBusy,
                                onBuyAndRip = { onOpenPack(sku) }
                            )
                        }
                    }
                    ShopVenue.THE_DEALER -> {
                        if (!dealerUnlocked) {
                            item {
                                LockedVenueShutterCard(
                                    title = "The Dealer • ${ShopCatalog.DEALER_CRED_REQUIRED} Cred",
                                    subtitle = "Exclusive plug for Exotic-tier Flower & Hash Rosin Vault Packs. Earn Street Cred by winning matches.",
                                    progressText = ShopCatalog.dealerProgressSummary(activeSlot),
                                    currentCred = streetCred,
                                    requiredCred = ShopCatalog.DEALER_CRED_REQUIRED,
                                    accent = RarityExotic
                                )
                            }
                        } else {
                            item {
                                VenueHeaderBanner(
                                    venue = ShopVenue.THE_DEALER,
                                    detail = "Exotic Vault Drops — the ONLY shop carrying Exotic Stash strains. Unowned-first protection active."
                                )
                            }
                            items(ShopCatalog.packsForVenue(ShopVenue.THE_DEALER), key = { it.name }) { sku ->
                                ShopPackCard(
                                    sku = sku,
                                    tokens = tokens,
                                    isBusy = isBusy,
                                    onBuyAndRip = { onOpenPack(sku) }
                                )
                            }
                        }
                    }
                    ShopVenue.GLASS_SHOP -> {
                        if (!glassUnlocked) {
                            item {
                                LockedVenueShutterCard(
                                    title = "Glass Shop • ${ShopCatalog.GLASS_SHOP_CRED_REQUIRED} Cred",
                                    subtitle = "Browse rotating shelves stocked with unbreakable 1-of-1 Heady Bongs, Rigs, Pipes & Quartz.",
                                    progressText = ShopCatalog.glassShopProgressSummary(activeSlot),
                                    currentCred = streetCred,
                                    requiredCred = ShopCatalog.GLASS_SHOP_CRED_REQUIRED,
                                    accent = SeshHeady
                                )
                            }
                        } else {
                            val refreshAt = activeSlot?.glassShopRefreshEpochMs ?: nowMs
                            val elapsed = (nowMs - refreshAt).coerceAtLeast(0L)
                            val remainingSec = ((ShopCatalog.GLASS_SHOP_REFRESH_INTERVAL_MS - elapsed) / 1000L).coerceAtLeast(0L)
                            val mins = remainingSec / 60L
                            val secs = remainingSec % 60L
                            val stock = ShopCatalog.generateGlassShopShelves(
                                seed = activeSlot?.glassShopSeed ?: 1L,
                                ownedCounts = ownedCounts,
                                boughtIds = activeSlot?.glassShopBoughtIds ?: emptyList()
                            )
                            val grouped = stock.groupBy { it.shelfName }

                            item {
                                ComicPanelCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = UvVelvetSurface,
                                    borderColor = SeshHeady,
                                    cornerRadius = 16.dp
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "HEADY GLASS DISPLAY SHELVES",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = SeshHeady
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    Icons.Filled.Schedule,
                                                    contentDescription = null,
                                                    tint = BlacklightCyan,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Restocks in %02d:%02d".format(mins, secs),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = BlacklightCyan
                                                )
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = onRefreshGlassShop,
                                            enabled = tokens >= ShopCatalog.GLASS_SHOP_REFRESH_FEE && !isBusy,
                                            modifier = Modifier.testTag("glass_shop_refresh_button")
                                        ) {
                                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("${ShopCatalog.GLASS_SHOP_REFRESH_FEE}")
                                        }
                                    }
                                }
                            }

                            grouped.forEach { (shelfTitle, listings) ->
                                item(key = shelfTitle) {
                                    GlassShopWalnutShelf(
                                        shelfTitle = shelfTitle,
                                        listings = listings,
                                        tokens = tokens,
                                        isBusy = isBusy,
                                        onInspect = { inspectedCard = it.card },
                                        onBuy = onBuyGlassPiece
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    inspectedCard?.let { detail ->
        CardInspectDialog(card = detail, onDismiss = { inspectedCard = null })
    }
}
