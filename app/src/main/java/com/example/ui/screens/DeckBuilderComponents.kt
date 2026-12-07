package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CardCatalog
import com.example.model.DeckPile
import com.example.model.SeshCard
import com.example.model.SeshRarity
import com.example.model.SmokeOffCard
import com.example.model.StashCard
import com.example.ui.components.CartoonCardArtworkCanvas
import com.example.ui.components.RarityBadge
import com.example.ui.components.accentColor
import com.example.ui.components.rarityLabel
import com.example.ui.theme.ComicYellow
import com.example.ui.theme.NeonLime
import com.example.ui.theme.UvDeepIndigo
import com.example.ui.theme.UvVelvetSurface

internal enum class BuilderFilter(val label: String) {
    ALL("All"),
    STASH_FLOWER("Flower"),
    STASH_DAB("Concentrate"),
    SESH_SUPPLY("Supply"),
    SESH_ENV("Environment"),
    SESH_TAC("Acc & Effect")
}

internal enum class RarityFilter(val label: String) {
    ALL("All Tiers"),
    TIER_1("Boof / Common"),
    TIER_2("Mids / Uncommon"),
    TIER_3("Top / Rare"),
    TIER_4("Exotic / Heady")
}

@Composable
internal fun CountChip(label: String, ok: Boolean) {
    val color = if (ok) NeonLime else ComicYellow
    Surface(
        color = UvDeepIndigo,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.border(1.5.dp, color, RoundedCornerShape(8.dp))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
internal fun DeckCardPickerRow(
    card: SmokeOffCard,
    inDeck: Int,
    owned: Int,
    canAdd: Boolean,
    onInspect: () -> Unit,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    val accent = card.accentColor()
    val isHeady = (card as? SeshCard)?.rarity == SeshRarity.HEADY
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(UvVelvetSurface)
            .border(1.4.dp, if (inDeck > 0) accent else accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .clickable(onClick = onInspect)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(UvDeepIndigo)
                .border(1.5.dp, accent, RoundedCornerShape(10.dp))
        ) {
            CartoonCardArtworkCanvas(
                card = card,
                accent = accent,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RarityBadge(label = card.rarityLabel(), color = accent, isHeady = isHeady)
                Text(
                    text = card.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            val meta = when (card) {
                is StashCard -> {
                    val formatTag = card.concentrateFormat?.displayName ?: card.strainKind.displayName
                    "$formatTag • ${card.basePoints} pts"
                }
                is SeshCard -> card.specialEffectLabel.ifBlank { card.category.displayName }
            }
            Text(
                text = "$meta • Owned: $owned",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onRemove,
                enabled = inDeck > 0,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Filled.Remove, contentDescription = "Remove ${card.name}")
            }
            Text(
                text = "$inDeck",
                style = MaterialTheme.typography.labelMedium,
                color = if (inDeck > 0) NeonLime else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = onAdd,
                enabled = canAdd,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add ${card.name}")
            }
        }
    }
}

internal fun canAddWithoutBreakingHeady(currentIds: List<String>, candidate: SmokeOffCard): Boolean {
    if ((candidate as? SeshCard)?.rarity != SeshRarity.HEADY) return true
    val simulated = currentIds + candidate.id
    return CardCatalog.validateDeck(simulated).headyErrors.isEmpty()
}

internal fun autoFillRemaining(working: MutableList<String>, ownedCounts: Map<String, Int>) {
    val currentCounts = working.groupingBy { it }.eachCount().toMutableMap()
    var stashCount = working.count { CardCatalog.getCard(it)?.pile == DeckPile.STASH }
    var seshCount = working.count { CardCatalog.getCard(it)?.pile == DeckPile.SESH }

    val availableStash = CardCatalog.stashCards.sortedByDescending { it.basePoints }
    while (stashCount < 10) {
        val pick = availableStash.firstOrNull { card ->
            (currentCounts[card.id] ?: 0) < (ownedCounts[card.id] ?: 0)
        } ?: availableStash.first()
        working.add(pick.id)
        currentCounts[pick.id] = (currentCounts[pick.id] ?: 0) + 1
        stashCount++
    }

    val safeSesh = CardCatalog.seshCards.filter { it.rarity != SeshRarity.HEADY }
    while (seshCount < 40) {
        val pick = safeSesh.firstOrNull { card ->
            (currentCounts[card.id] ?: 0) < (ownedCounts[card.id] ?: 0)
        } ?: safeSesh.first()
        working.add(pick.id)
        currentCounts[pick.id] = (currentCounts[pick.id] ?: 0) + 1
        seshCount++
    }
}
