package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.MatchEventVisual
import com.example.engine.PlayerBoardState
import com.example.model.SmokeOffCard
import com.example.ui.components.DabSetupPropView
import com.example.ui.components.FlowerPiecePropView
import com.example.ui.components.GrinderPropView
import com.example.ui.components.JointRollingPropView
import com.example.ui.components.PlaymatZoneSlot
import com.example.ui.components.SmokeOffCardBack
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HoloGold
import com.example.ui.theme.MatFeltOverlay
import com.example.ui.theme.MatZoneSlot
import com.example.ui.theme.VelvetCardSlate

/**
 * Renders the opponent's full live playmat side at the top of the tabletop so the entire
 * opponent field is always visible on screen without scrolling.
 */
@Composable
fun OpponentBoardSection(
    opponent: PlayerBoardState,
    isOpponentTurn: Boolean,
    lastEvent: MatchEventVisual?,
    onInspectCard: (SmokeOffCard) -> Unit,
    modifier: Modifier = Modifier,
    propHeight: Dp = 54.dp
) {
    val borderColor = if (isOpponentTurn) MaterialTheme.colorScheme.secondary else HairlineBorder
    val oppFlowerShatter = if (lastEvent?.brokenActor == opponent.slot && lastEvent.brokenZoneKey == "FLOWER_PIECE") {
        lastEvent.nonce
    } else null
    val oppDabShatter = if (lastEvent?.brokenActor == opponent.slot &&
        (lastEvent.brokenZoneKey == "RIG_OR_NECTAR" || lastEvent.brokenZoneKey == "ATTACHMENT")
    ) lastEvent.nonce else null
    val oppExtinguished = if (lastEvent?.extinguishedActor == opponent.slot) lastEvent.nonce else null
    val oppWindBlocked = if (lastEvent?.windBlockedActor == opponent.slot) lastEvent.nonce else null
    val oppBumperBlocked = if (lastEvent?.bumperBlockedActor == opponent.slot) lastEvent.nonce else null

    PlaymatZoneSlot(
        modifier = modifier
            .fillMaxWidth()
            .testTag("opponent_playmat_section"),
        accent = if (isOpponentTurn) MaterialTheme.colorScheme.secondary else BrassRimGold,
        surfaceColor = MatFeltOverlay.copy(alpha = 0.42f),
        borderColor = borderColor.copy(alpha = 0.65f),
        borderWidth = if (isOpponentTurn) 1.6.dp else 1.dp,
        cornerRadius = 12.dp,
        contentPadding = 5.dp,
        dashedOutline = false
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (opponent.isAiBot) Icons.Filled.SmartToy else Icons.Filled.SportsEsports,
                    contentDescription = opponent.displayName,
                    tint = if (isOpponentTurn) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = opponent.displayName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isOpponentTurn) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isOpponentTurn) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "ACTING",
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    text = "St:${opponent.stashDeck.size} Se:${opponent.seshDeck.size} Us:${opponent.usedPile.size}",
                    fontSize = 8.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val visibleBacks = opponent.hand.size.coerceIn(0, 4)
                if (visibleBacks > 0) {
                    Box(modifier = Modifier.width((15 + (visibleBacks - 1) * 6).dp).height(22.dp)) {
                        for (i in 0 until visibleBacks) {
                            SmokeOffCardBack(
                                modifier = Modifier
                                    .size(width = 15.dp, height = 21.dp)
                                    .offset(x = (i * 6).dp)
                            )
                        }
                    }
                }
                Surface(
                    color = VelvetCardSlate,
                    shape = RoundedCornerShape(5.dp),
                    modifier = Modifier.border(1.dp, BrassRimGold.copy(alpha = 0.78f), RoundedCornerShape(5.dp))
                ) {
                    Text(
                        text = "${opponent.hand.size} hand",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = HoloGold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Top
        ) {
            OpponentMiniZone(title = "OPP FLOWER", modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FlowerPiecePropView(
                        flowerPiece = opponent.flowerPiece,
                        shatterNonce = oppFlowerShatter,
                        bumperBlockedNonce = oppBumperBlocked,
                        onInspectCard = onInspectCard,
                        propHeight = propHeight,
                        modifier = Modifier.weight(1f)
                    )
                    if (opponent.grinder.flowerCard != null) {
                        GrinderPropView(
                            grinder = opponent.grinder,
                            onInspectCard = onInspectCard,
                            propSize = (propHeight * 0.78f).coerceAtLeast(36.dp),
                            modifier = Modifier.weight(0.75f)
                        )
                    }
                }
            }

            OpponentMiniZone(title = "OPP TRAY", modifier = Modifier.weight(1f)) {
                JointRollingPropView(
                    joint = opponent.joint,
                    extinguishedNonce = oppExtinguished,
                    windBlockedNonce = oppWindBlocked,
                    onInspectCard = onInspectCard,
                    propHeight = propHeight,
                    modifier = Modifier.fillMaxWidth()
                )
                if (opponent.equippedAccessories.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Opponent Shields",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(10.dp)
                        )
                        Text(
                            text = opponent.equippedAccessories.joinToString { it.displayName.substringBefore(" ") },
                            fontSize = 7.5.sp,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            OpponentMiniZone(title = "OPP DAB", modifier = Modifier.weight(1f)) {
                DabSetupPropView(
                    dab = opponent.dabZone,
                    shatterNonce = oppDabShatter,
                    bumperBlockedNonce = oppBumperBlocked,
                    onInspectCard = onInspectCard,
                    propHeight = propHeight,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun OpponentMiniZone(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    PlaymatZoneSlot(
        modifier = modifier,
        title = title,
        accent = MaterialTheme.colorScheme.onSurfaceVariant,
        surfaceColor = MatZoneSlot.copy(alpha = 0.34f),
        borderColor = HairlineBorder.copy(alpha = 0.50f),
        cornerRadius = 9.dp,
        contentPadding = 4.dp,
        dashedOutline = true
    ) {
        content()
    }
}
