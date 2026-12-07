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
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SavedDeck
import com.example.model.CardCatalog
import com.example.model.DeckPile
import com.example.model.SeshCard
import com.example.model.SeshCategory
import com.example.model.SeshRarity
import com.example.model.SmokeOffCard
import com.example.model.StashCard
import com.example.model.StrainKind
import com.example.model.StrainRarity
import com.example.ui.components.ComicPanelCard
import com.example.ui.components.DeckPreviewThumbnailFan
import com.example.ui.theme.BlacklightCyan
import com.example.ui.theme.ComicInkBlack
import com.example.ui.theme.ComicYellow
import com.example.ui.theme.NeonLime
import com.example.ui.theme.UvDeepIndigo
import com.example.ui.theme.UvPanelElevated
import com.example.ui.theme.UvVelvetSurface
import com.example.ui.theme.UvVioletBorder

@Composable
fun DeckBuilderScreen(
    savedDecks: List<SavedDeck>,
    ownedCounts: Map<String, Int>,
    isBusy: Boolean,
    onSaveDeck: (deckId: String?, name: String, tag: String, cardIds: List<String>, onSuccess: () -> Unit) -> Unit,
    onDeleteDeck: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var editingDeckId by remember { mutableStateOf<String?>(null) }
    var deckName by remember { mutableStateOf("My Smoke Off Deck") }
    var archetypeTag by remember { mutableStateOf("Custom Build") }
    val workingCardIds = remember { mutableStateListOf<String>() }
    var filter by remember { mutableStateOf(BuilderFilter.ALL) }
    var rarityFilter by remember { mutableStateOf(RarityFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var inspectedCard by remember { mutableStateOf<SmokeOffCard?>(null) }

    val validation = remember(workingCardIds.toList()) {
        CardCatalog.validateDeck(workingCardIds.toList())
    }
    val countsInDeck = remember(workingCardIds.toList()) {
        workingCardIds.groupingBy { it }.eachCount()
    }

    val filteredCatalog = remember(filter, rarityFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        CardCatalog.allCards.filter { card ->
            val matchesCategory = when (filter) {
                BuilderFilter.ALL -> true
                BuilderFilter.STASH_FLOWER -> card is StashCard && card.strainKind == StrainKind.FLOWER
                BuilderFilter.STASH_DAB -> card is StashCard && card.strainKind == StrainKind.CONCENTRATE
                BuilderFilter.SESH_SUPPLY -> card is SeshCard && card.category == SeshCategory.SUPPLY
                BuilderFilter.SESH_ENV -> card is SeshCard && card.category == SeshCategory.ENVIRONMENT
                BuilderFilter.SESH_TAC -> card is SeshCard && (card.category == SeshCategory.ACCESSORY || card.category == SeshCategory.EFFECT)
            }
            val matchesRarity = when (rarityFilter) {
                RarityFilter.ALL -> true
                RarityFilter.TIER_1 -> (card as? StashCard)?.rarity == StrainRarity.BOOF || (card as? SeshCard)?.rarity == SeshRarity.COMMON
                RarityFilter.TIER_2 -> (card as? StashCard)?.rarity == StrainRarity.MIDS || (card as? SeshCard)?.rarity == SeshRarity.UNCOMMON
                RarityFilter.TIER_3 -> (card as? StashCard)?.rarity == StrainRarity.TOP_SHELF || (card as? SeshCard)?.rarity == SeshRarity.RARE
                RarityFilter.TIER_4 -> (card as? StashCard)?.rarity == StrainRarity.EXOTIC || (card as? SeshCard)?.rarity == SeshRarity.HEADY
            }
            val matchesSearch = q.isEmpty() ||
                card.name.lowercase().contains(q) ||
                card.description.lowercase().contains(q) ||
                ((card as? StashCard)?.concentrateFormat?.displayName?.lowercase()?.contains(q) == true) ||
                ((card as? SeshCard)?.supplyKind?.displayName?.lowercase()?.contains(q) == true)
            matchesCategory && matchesRarity && matchesSearch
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("deck_builder_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "50-CARD DECK BUILDER",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BlacklightCyan
                )
                Button(
                    onClick = {
                        onSaveDeck(editingDeckId, deckName, archetypeTag, workingCardIds.toList()) {}
                    },
                    enabled = validation.isCompleteAndValid && deckName.isNotBlank() && !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonLime,
                        contentColor = ComicInkBlack
                    ),
                    modifier = Modifier
                        .border(1.5.dp, ComicInkBlack, RoundedCornerShape(10.dp))
                        .testTag("save_deck_button")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("SAVE", fontWeight = FontWeight.ExtraBold)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        "Saved Decks & Pre-Made Templates (${CardCatalog.preMadeDecks.size} Archetypes)",
                        style = MaterialTheme.typography.labelMedium,
                        color = BlacklightCyan
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Surface(
                                color = UvPanelElevated,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .border(1.5.dp, NeonLime, RoundedCornerShape(10.dp))
                                    .clickable {
                                        editingDeckId = null
                                        deckName = "New Custom Deck"
                                        archetypeTag = "Custom Build"
                                        workingCardIds.clear()
                                    }
                            ) {
                                Text(
                                    "+ Blank Deck",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonLime,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                        items(savedDecks) { saved ->
                            Surface(
                                color = if (editingDeckId == saved.id) MaterialTheme.colorScheme.secondaryContainer else UvVelvetSurface,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .border(1.5.dp, if (editingDeckId == saved.id) ComicYellow else UvVioletBorder, RoundedCornerShape(10.dp))
                                    .clickable {
                                        editingDeckId = saved.id
                                        deckName = saved.name
                                        archetypeTag = saved.archetypeTag
                                        workingCardIds.clear()
                                        workingCardIds.addAll(saved.cardIds)
                                    }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                                ) {
                                    Text(saved.name, style = MaterialTheme.typography.labelMedium)
                                    IconButton(
                                        onClick = {
                                            if (editingDeckId == saved.id) editingDeckId = null
                                            onDeleteDeck(saved.id)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = "Delete deck",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                        items(CardCatalog.preMadeDecks) { premade ->
                            Surface(
                                color = UvDeepIndigo,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .border(1.2.dp, ComicYellow.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                    .clickable {
                                        editingDeckId = null
                                        deckName = "${premade.name} Remix"
                                        archetypeTag = premade.archetypeTag
                                        workingCardIds.clear()
                                        workingCardIds.addAll(premade.cardIds)
                                    }
                            ) {
                                Text(
                                    "Clone: ${premade.name}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ComicYellow,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    ComicPanelCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = UvVelvetSurface,
                        borderColor = BlacklightCyan,
                        cornerRadius = 16.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DeckPreviewThumbnailFan(cardIds = workingCardIds.toList())
                                OutlinedTextField(
                                    value = deckName,
                                    onValueChange = { deckName = it.take(40) },
                                    label = { Text("Deck Name") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("deck_name_input")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CountChip("Stash ${validation.stashCount}/10", validation.stashCount == 10)
                                CountChip("Sesh ${validation.seshCount}/40", validation.seshCount == 40)
                                CountChip("Total ${validation.totalCount}/50", validation.isCompleteAndValid)
                            }

                            if (validation.headyErrors.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.14f))
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    validation.headyErrors.forEach { err ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
                                            Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            } else if (validation.isCompleteAndValid) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NeonLime, modifier = Modifier.size(16.dp))
                                    Text(
                                        "Deck is 50/50 valid & obeys all Heady limits!",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NeonLime
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { autoFillRemaining(workingCardIds, ownedCounts) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("auto_fill_deck_button")
                                ) {
                                    Icon(Icons.Filled.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Auto-Fill 50")
                                }
                                OutlinedButton(
                                    onClick = { workingCardIds.clear() },
                                    modifier = Modifier
                                        .weight(0.7f)
                                        .height(48.dp)
                                ) {
                                    Text("Clear")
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
                            placeholder = { Text("Search ${CardCatalog.allCards.size} cards (rosin, bong, slurper, piatella...)") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search cards") },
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
                                .testTag("deck_search_input")
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(BuilderFilter.entries) { item ->
                                FilterChip(
                                    selected = filter == item,
                                    onClick = { filter = item },
                                    label = { Text(item.label, style = MaterialTheme.typography.bodySmall) },
                                    colors = chipColors
                                )
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(RarityFilter.entries) { item ->
                                FilterChip(
                                    selected = rarityFilter == item,
                                    onClick = { rarityFilter = item },
                                    label = { Text(item.label, style = MaterialTheme.typography.bodySmall) },
                                    colors = chipColors
                                )
                            }
                        }

                        Text(
                            text = "Showing ${filteredCatalog.size} of ${CardCatalog.allCards.size} cards",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(filteredCatalog, key = { it.id }) { card ->
                    val inDeck = countsInDeck[card.id] ?: 0
                    val owned = ownedCounts[card.id] ?: 0
                    val isStash = card.pile == DeckPile.STASH
                    val pileFull = if (isStash) validation.stashCount >= 10 else validation.seshCount >= 40
                    val canAdd = !pileFull && inDeck < owned && canAddWithoutBreakingHeady(workingCardIds, card)

                    DeckCardPickerRow(
                        card = card,
                        inDeck = inDeck,
                        owned = owned,
                        canAdd = canAdd,
                        onInspect = { inspectedCard = card },
                        onAdd = { workingCardIds.add(card.id) },
                        onRemove = { workingCardIds.remove(card.id) }
                    )
                }
            }
        }
    }

    val preview = inspectedCard
    if (preview != null) {
        CardInspectDialog(card = preview, onDismiss = { inspectedCard = null })
    }
}
