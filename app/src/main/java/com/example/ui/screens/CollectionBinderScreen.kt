package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CardCatalog
import com.example.model.SeshCard
import com.example.model.SeshRarity
import com.example.model.ShopCatalog
import com.example.model.SmokeOffCard
import com.example.model.StashCard
import com.example.model.StrainKind
import com.example.model.StrainRarity
import com.example.ui.components.CartoonCardArtworkCanvas
import com.example.ui.components.ComicPanelCard
import com.example.ui.components.ComicStarburstBadge
import com.example.ui.components.HoloShimmerOverlay
import com.example.ui.components.SmokeOffTradingCard
import com.example.ui.components.accentColor
import com.example.ui.components.rarityLabel
import com.example.ui.theme.BlacklightCyan
import com.example.ui.theme.BlacklightMagenta
import com.example.ui.theme.ComicInkBlack
import com.example.ui.theme.ComicYellow
import com.example.ui.theme.NeonLime
import com.example.ui.theme.UvBlacklightBg
import com.example.ui.theme.UvCardFrame
import com.example.ui.theme.UvDeepIndigo
import com.example.ui.theme.UvInkWhite
import com.example.ui.theme.UvPanelElevated
import com.example.ui.theme.UvVelvetSurface
import com.example.ui.theme.UvVioletBorder

private enum class BinderOwnershipFilter(val label: String) {
    ALL("All"),
    OWNED("Owned"),
    MISSING("Missing")
}

private enum class BinderCategoryFilter(val label: String) {
    ALL("All Cards"),
    FLOWER("Flower"),
    CONCENTRATES("Concentrates"),
    HEADY_GLASS("Heady Glass"),
    SESH_GEAR("Sesh Gear")
}

@Composable
fun CollectionBinderScreen(
    ownedCounts: Map<String, Int>,
    onNavigateToShops: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var ownershipFilter by remember { mutableStateOf(BinderOwnershipFilter.ALL) }
    var categoryFilter by remember { mutableStateOf(BinderCategoryFilter.ALL) }
    var rarityFilter by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var inspectedMissing by remember { mutableStateOf<SmokeOffCard?>(null) }
    var inspectedOwned by remember { mutableStateOf<SmokeOffCard?>(null) }

    val allCards = CardCatalog.allCards
    val ownedUniqueCount = remember(ownedCounts) { allCards.count { (ownedCounts[it.id] ?: 0) > 0 } }
    val exoticOwned = remember(ownedCounts) { ShopCatalog.exoticStashPool.count { (ownedCounts[it.id] ?: 0) > 0 } }
    val headyGlassOwned = remember(ownedCounts) { ShopCatalog.headyGlassPool.count { (ownedCounts[it.id] ?: 0) > 0 } }

    val filteredCards = remember(ownershipFilter, categoryFilter, rarityFilter, searchQuery, ownedCounts) {
        val q = searchQuery.trim().lowercase()
        allCards.filter { card ->
            val owned = (ownedCounts[card.id] ?: 0) > 0
            val matchesOwn = when (ownershipFilter) {
                BinderOwnershipFilter.ALL -> true
                BinderOwnershipFilter.OWNED -> owned
                BinderOwnershipFilter.MISSING -> !owned
            }
            val matchesCat = when (categoryFilter) {
                BinderCategoryFilter.ALL -> true
                BinderCategoryFilter.FLOWER -> card is StashCard && card.strainKind == StrainKind.FLOWER
                BinderCategoryFilter.CONCENTRATES -> card is StashCard && card.strainKind == StrainKind.CONCENTRATE
                BinderCategoryFilter.HEADY_GLASS -> ShopCatalog.isHeadyGlassCard(card)
                BinderCategoryFilter.SESH_GEAR -> card is SeshCard && !ShopCatalog.isHeadyGlassCard(card)
            }
            val matchesRarity = when (rarityFilter) {
                "TIER_1" -> (card as? StashCard)?.rarity == StrainRarity.BOOF || (card as? SeshCard)?.rarity == SeshRarity.COMMON
                "TIER_2" -> (card as? StashCard)?.rarity == StrainRarity.MIDS || (card as? SeshCard)?.rarity == SeshRarity.UNCOMMON
                "TIER_3" -> (card as? StashCard)?.rarity == StrainRarity.TOP_SHELF || (card as? SeshCard)?.rarity == SeshRarity.RARE
                "EXOTIC" -> (card as? StashCard)?.rarity == StrainRarity.EXOTIC
                "HEADY" -> (card as? SeshCard)?.rarity == SeshRarity.HEADY
                else -> true
            }
            val matchesSearch = q.isEmpty() ||
                card.name.lowercase().contains(q) ||
                card.description.lowercase().contains(q)
            matchesOwn && matchesCat && matchesRarity && matchesSearch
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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("binder_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = "COLLECTION BINDER",
                        style = MaterialTheme.typography.headlineSmall,
                        color = BlacklightMagenta
                    )
                }
                OutlinedButton(
                    onClick = onNavigateToShops,
                    modifier = Modifier.testTag("binder_visit_shops")
                ) {
                    Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Shops")
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    val pct = (ownedUniqueCount.toFloat() / allCards.size.coerceAtLeast(1)).coerceIn(0f, 1f)
                    ComicPanelCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = UvVelvetSurface,
                        borderColor = BlacklightMagenta,
                        cornerRadius = 18.dp
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            HoloShimmerOverlay(tint = BlacklightMagenta, alpha = 0.12f, modifier = Modifier.matchParentSize())
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.verticalGradient(listOf(UvPanelElevated.copy(alpha = 0.7f), UvVelvetSurface)))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "MASTER CATALOG COMPLETION",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = UvInkWhite
                                    )
                                    ComicStarburstBadge(
                                        text = "$ownedUniqueCount / ${allCards.size}",
                                        containerColor = ComicYellow
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { pct },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .border(1.dp, ComicInkBlack, RoundedCornerShape(5.dp)),
                                    color = NeonLime,
                                    trackColor = UvDeepIndigo
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Exotic Stash: $exoticOwned / ${ShopCatalog.exoticStashPool.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BlacklightMagenta
                                    )
                                    Text(
                                        text = "Heady Glass: $headyGlassOwned / ${ShopCatalog.headyGlassPool.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BlacklightCyan
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    val chipColors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = UvPanelElevated,
                        selectedLabelColor = ComicYellow
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search owned & missing cards...") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("binder_search_input")
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(BinderOwnershipFilter.entries) { opt ->
                                FilterChip(
                                    selected = ownershipFilter == opt,
                                    onClick = { ownershipFilter = opt },
                                    label = { Text(opt.label) },
                                    colors = chipColors,
                                    modifier = Modifier.testTag("binder_own_${opt.name.lowercase()}")
                                )
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(BinderCategoryFilter.entries) { cat ->
                                FilterChip(
                                    selected = categoryFilter == cat,
                                    onClick = { categoryFilter = cat },
                                    label = { Text(cat.label) },
                                    colors = chipColors
                                )
                            }
                        }

                        val rarities = listOf(
                            "ALL" to "All Rarity",
                            "TIER_1" to "Boof / Common",
                            "TIER_2" to "Mids / Uncommon",
                            "TIER_3" to "Top Shelf / Rare",
                            "EXOTIC" to "Exotic Stash",
                            "HEADY" to "Heady Gear"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(rarities) { (key, title) ->
                                FilterChip(
                                    selected = rarityFilter == key,
                                    onClick = { rarityFilter = key },
                                    label = { Text(title) },
                                    colors = chipColors
                                )
                            }
                        }

                        Text(
                            text = "Showing ${filteredCards.size} sleeves",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(filteredCards.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { rowCards ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowCards.forEach { card ->
                            val qty = ownedCounts[card.id] ?: 0
                            if (qty > 0) {
                                SmokeOffTradingCard(
                                    card = card,
                                    badgeRight = "x$qty",
                                    compact = false,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(220.dp)
                                        .clickable { inspectedOwned = card }
                                        .testTag("binder_card_${card.id}")
                                )
                            } else {
                                MissingBinderSleeve(
                                    card = card,
                                    onClick = { inspectedMissing = card },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(220.dp)
                                        .testTag("binder_missing_${card.id}")
                                )
                            }
                        }
                        if (rowCards.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    inspectedOwned?.let { CardInspectDialog(card = it, onDismiss = { inspectedOwned = null }) }

    inspectedMissing?.let { missing ->
        val source = ShopCatalog.cardSourceInfo(missing)
        AlertDialog(
            onDismissRequest = { inspectedMissing = null },
            title = { Text(missing.name, color = missing.accentColor()) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${missing.rarityLabel()} • Not Yet Owned",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(text = missing.description, style = MaterialTheme.typography.bodySmall)
                    Surface(
                        color = missing.accentColor().copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, missing.accentColor().copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "WHERE TO FIND: ${source.shortBadge.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = missing.accentColor(),
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = source.detailText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    inspectedMissing = null
                    onNavigateToShops()
                }) {
                    Text("Go to Shops")
                }
            },
            dismissButton = {
                TextButton(onClick = { inspectedMissing = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun MissingBinderSleeve(
    card: SmokeOffCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = card.accentColor()
    val source = ShopCatalog.cardSourceInfo(card)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(UvCardFrame.copy(alpha = 0.90f))
            .border(1.4.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = card.name,
                style = MaterialTheme.typography.labelMedium,
                color = UvInkWhite.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Missing card",
                tint = accent.copy(alpha = 0.85f),
                modifier = Modifier.size(14.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 4.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(UvBlacklightBg.copy(alpha = 0.80f)),
            contentAlignment = Alignment.Center
        ) {
            CartoonCardArtworkCanvas(
                card = card,
                accent = accent,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.20f)
            )
            ComicStarburstBadge(
                text = "UNCOLLECTED",
                containerColor = accent.copy(alpha = 0.85f),
                contentColor = ComicInkBlack
            )
        }

        Surface(
            color = accent.copy(alpha = 0.16f),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(0.9.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
        ) {
            Text(
                text = source.shortBadge,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            )
        }
    }
}
