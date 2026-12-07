package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.engine.MatchState
import com.example.engine.PlayerBoardState
import com.example.engine.SmokeOffEngine
import com.example.model.AccessoryKind
import com.example.model.EffectKind
import com.example.model.SeshCard
import com.example.model.SmokeOffCard
import com.example.model.StashCard
import com.example.model.StrainKind
import com.example.model.SupplyKind
import com.example.model.torchMaxUses
import com.example.ui.components.SmokeOffTradingCard
import com.example.ui.components.accentColor

@Composable
fun CardInspectDialog(
    card: SmokeOffCard,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(card.name, color = card.accentColor())
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    SmokeOffTradingCard(
                        card = card,
                        modifier = Modifier.size(width = 186.dp, height = 248.dp)
                    )
                }
                Text(
                    text = card.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun HandCardPlayDialog(
    card: SmokeOffCard,
    board: PlayerBoardState,
    opponent: PlayerBoardState,
    canAct: Boolean,
    needsDraw: Boolean,
    canCycleSesh: Boolean = false,
    onDismiss: () -> Unit,
    onPlayStash: () -> Unit,
    onPlaySesh: (String?, String?) -> Unit,
    onCycleSesh: () -> Unit = {}
) {
    val blockReason = when {
        needsDraw -> "Mandatory Draw Phase: Tap STASH or SESH Deck first!"
        !canAct -> "Wait for your turn."
        card is StashCard && card.strainKind == StrainKind.FLOWER && board.grinder.flowerCard != null ->
            "Grinder already holds ${board.grinder.flowerCard.name}."
        card is StashCard && card.strainKind == StrainKind.CONCENTRATE && board.dabZone.dabToolStrain != null ->
            "Dab Tool already holds ${board.dabZone.dabToolStrain.name}."
        card is SeshCard && card.supplyKind in listOf(SupplyKind.BANGER, SupplyKind.TERP_SLURPER) &&
            board.dabZone.rigOrNectarCard?.supplyKind != SupplyKind.RIG ->
            "Play a Dab Rig in the Top-Right Spot before attaching ${card.name}."
        card is SeshCard && card.supplyKind == SupplyKind.PAPERS && board.joint.papersCard != null ->
            "Papers / Joint are already in Center Field."
        card is SeshCard && card.supplyKind == SupplyKind.LIGHTER && !board.flowerPiece.isBowlReady && !board.joint.isRolledReadyToLight ->
            "Need a packed Bowl (prepped 1t) or rolled Joint (rolled 2t) ready to light."
        card is SeshCard && card.supplyKind == SupplyKind.TORCH &&
            (board.dabZone.heatTurnsRemaining > 0 || board.dabZone.isHeatedReady) ->
            "Finish or take your current heated dab before swapping Torches."
        card is SeshCard && card.supplyKind == SupplyKind.BUTANE && !board.dabZone.canRefillWithButane -> when {
            board.dabZone.activeTorchCard == null -> "Equip a Torch on Dab Station before refilling with Butane."
            board.dabZone.torchRefillTurnsRemaining > 0 -> "Your Torch is already refilling (ready next turn)."
            else -> "Your Torch is already at full fuel (${board.dabZone.torchUsesRemaining}/${board.dabZone.torchMaxUses})."
        }
        card is SeshCard && card.accessoryKind == AccessoryKind.WIND_SHIELD &&
            (board.joint.papersCard == null || board.joint.hasWindShield) ->
            "Equip Wind Shield onto an active Joint in Center Field."
        card is SeshCard && card.accessoryKind != null && card.accessoryKind != AccessoryKind.WIND_SHIELD &&
            card.accessoryKind in board.equippedAccessories ->
            "${card.name} is already equipped."
        card is SeshCard && card.effectKind == EffectKind.BREAK_GLASS &&
            SmokeOffEngine.getBreakableGlassTargets(opponent).isEmpty() ->
            "Opponent has no non-Heady glass to break!"
        card is SeshCard && card.effectKind == EffectKind.TABLE_DAB_HAZARD &&
            opponent.dabZone.dabToolStrain == null ->
            "Opponent has no exposed dab on their Dab Tool / table (loaded Banger dabs are shielded)."
        card is SeshCard && card.effectKind == EffectKind.PUT_OUT_JOINT && !opponent.joint.isLit ->
            "Opponent does not have a lit Joint."
        card is SeshCard && card.effectKind == EffectKind.DEAD_WEED &&
            opponent.flowerPiece.packedFlower == null && opponent.joint.flowerCard == null && opponent.grinder.flowerCard == null ->
            "Opponent has no active Flower to curse."
        card is SeshCard && card.effectKind == EffectKind.FORGOT_REFILL_TORCH &&
            opponent.dabZone.heatTurnsRemaining <= 0 && !opponent.dabZone.isHeatedReady ->
            "Opponent is not currently heating a dab piece."
        else -> null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(card.name, color = card.accentColor())
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmokeOffTradingCard(
                    card = card,
                    modifier = Modifier.size(width = 166.dp, height = 216.dp)
                )
                Text(card.description, style = MaterialTheme.typography.bodySmall)
                if (blockReason != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = blockReason,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (blockReason == null) {
                when {
                    card is StashCard -> {
                        Button(onClick = onPlayStash, modifier = Modifier.testTag("confirm_play_card")) {
                            Text(if (card.strainKind == StrainKind.FLOWER) "Grind Flower" else "Prep on Dab Tool")
                        }
                    }
                    card is SeshCard && card.supplyKind == SupplyKind.LIGHTER &&
                        board.flowerPiece.isBowlReady && board.joint.isRolledReadyToLight -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onPlaySesh("BOWL", null) }) { Text("Light Bowl") }
                            Button(onClick = { onPlaySesh("JOINT", null) }) { Text("Light Joint") }
                        }
                    }
                    card is SeshCard && card.effectKind == EffectKind.BREAK_GLASS -> {
                        val targets = SmokeOffEngine.getBreakableGlassTargets(opponent)
                        if (targets.size > 1) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                targets.forEach { (key, label) ->
                                    Button(onClick = { onPlaySesh(null, key) }) {
                                        Text("Break $label")
                                    }
                                }
                            }
                        } else {
                            Button(onClick = { onPlaySesh(null, targets.firstOrNull()?.first) }) {
                                Text("Break ${targets.firstOrNull()?.second ?: "Glass"}")
                            }
                        }
                    }
                    card is SeshCard && card.supplyKind == SupplyKind.PAPERS -> {
                        Button(
                            onClick = { onPlaySesh(null, null) },
                            modifier = Modifier.testTag("confirm_play_card")
                        ) {
                            Text(if (board.grinder.isReady) "Lay Paper & Load Bud" else "Lay Paper on Tray")
                        }
                    }
                    card is SeshCard && card.supplyKind == SupplyKind.TORCH -> {
                        Button(
                            onClick = { onPlaySesh(null, null) },
                            modifier = Modifier.testTag("confirm_play_card")
                        ) {
                            val fuel = card.torchMaxUses()
                            Text(if (canPlayTorch(board)) "Equip & Spark (${fuel}u)" else "Equip Torch (${fuel}u)")
                        }
                    }
                    card is SeshCard && card.supplyKind == SupplyKind.BUTANE -> {
                        Button(
                            onClick = { onPlaySesh(null, null) },
                            modifier = Modifier.testTag("confirm_play_card")
                        ) {
                            Text("Refill Torch (1t)")
                        }
                    }
                    else -> {
                        Button(
                            onClick = { onPlaySesh(null, null) },
                            modifier = Modifier.testTag("confirm_play_card")
                        ) {
                            Text("Play Card")
                        }
                    }
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (card is SeshCard && canCycleSesh && canAct && !needsDraw) {
                    OutlinedButton(
                        onClick = onCycleSesh,
                        modifier = Modifier.testTag("cycle_sesh_button")
                    ) {
                        Text("Cycle (+1)")
                    }
                }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}

@Composable
fun OpponentSummaryDialog(
    opponent: PlayerBoardState,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("${opponent.displayName} • ${opponent.score} pts")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Hand: ${opponent.hand.size} cards | Stash: ${opponent.stashDeck.size} | Sesh: ${opponent.seshDeck.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("Flower Piece: ${opponent.flowerPiece.pieceCard?.name ?: "None"}", style = MaterialTheme.typography.bodyMedium)
                Text("Packed Bowl: ${opponent.flowerPiece.packedFlower?.name ?: "None"}", style = MaterialTheme.typography.bodyMedium)
                Text("Grinder: ${opponent.grinder.flowerCard?.name ?: "Empty"}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Joint: ${when {
                        opponent.joint.isPaperReadyForFlower -> "${opponent.joint.papersCard?.name} (Laid Flat)"
                        opponent.joint.isLit -> "LIT (${opponent.joint.litTurnsRemaining}t left)${if (opponent.joint.hasWindShield) " [Wind Shielded]" else ""}"
                        opponent.joint.isRolling -> "Rolling (${opponent.joint.rollTurnsRemaining}t)"
                        opponent.joint.isRolledReadyToLight -> "Rolled (Unlit)"
                        else -> "None"
                    }}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Dab Piece: ${opponent.dabZone.rigOrNectarCard?.name ?: "None"} | Quartz: ${opponent.dabZone.attachmentCard?.name ?: "None"}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Dab Tool: ${opponent.dabZone.dabToolStrain?.name ?: "Empty"} | Loaded Banger: ${opponent.dabZone.bangerLoadedDab?.name ?: "Empty"}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Torch & Heat: ${when {
                        opponent.dabZone.torchRefillTurnsRemaining > 0 -> "Refilling ${opponent.dabZone.activeTorchCard?.name ?: "Torch"} (1t)"
                        opponent.dabZone.torchNeedsRefill -> "${opponent.dabZone.activeTorchCard?.name ?: "Torch"} Empty (0/${opponent.dabZone.torchMaxUses})"
                        opponent.dabZone.isHeatedReady -> "HEATED READY • Torch ${opponent.dabZone.torchUsesRemaining}/${opponent.dabZone.torchMaxUses}"
                        opponent.dabZone.heatTurnsRemaining > 0 -> "Heating (${opponent.dabZone.heatTurnsRemaining}t) • Fuel ${opponent.dabZone.torchUsesRemaining}/${opponent.dabZone.torchMaxUses}"
                        opponent.dabZone.activeTorchCard != null -> "${opponent.dabZone.activeTorchCard.name} (${opponent.dabZone.torchUsesRemaining}/${opponent.dabZone.torchMaxUses} fuel)"
                        else -> "No Torch Equipped"
                    }}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Shields: ${opponent.equippedAccessories.joinToString { it.displayName }.ifBlank { "None" }}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun MatchLogDialog(
    state: MatchState,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Smoke Off Log") },
        text = {
            LazyColumn(
                modifier = Modifier.height(300.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(state.logs.reversed()) { entry ->
                    Text(
                        text = "[T${entry.turnNumber}] ${entry.message}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun UsedPileDialog(
    board: PlayerBoardState,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${board.displayName}'s Used Pile (${board.usedPile.size})") },
        text = {
            if (board.usedPile.isEmpty()) {
                Text("No cards used or discarded yet.")
            } else {
                LazyColumn(
                    modifier = Modifier.height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(board.usedPile.reversed()) { usedCard ->
                        Text(
                            text = "• ${usedCard.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = usedCard.accentColor()
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

private fun canPlayTorch(board: PlayerBoardState): Boolean {
    val d = board.dabZone
    if (d.heatTurnsRemaining > 0 || d.isHeatedReady) return false
    val rigKind = d.rigOrNectarCard?.supplyKind
    val attKind = d.attachmentCard?.supplyKind
    return rigKind == SupplyKind.NECTAR_COLLECTOR ||
        (rigKind == SupplyKind.RIG && attKind == SupplyKind.BANGER && d.bangerLoadedDab != null) ||
        (rigKind == SupplyKind.RIG && attKind == SupplyKind.TERP_SLURPER)
}
