package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.GameMode
import com.example.engine.HitPointPreview
import com.example.engine.MatchState
import com.example.engine.PlayerBoardState
import com.example.engine.PlayerSlot
import com.example.engine.SmokeOffScoring
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HoloGold
import com.example.ui.theme.VelvetCardSlate

@Composable
fun ScorePill(name: String, score: Int, stashLeft: Int, isActive: Boolean) {
    Surface(
        color = if (isActive) MaterialTheme.colorScheme.primaryContainer else VelvetCardSlate,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.border(
            1.2.dp,
            if (isActive) MaterialTheme.colorScheme.primary else HairlineBorder,
            RoundedCornerShape(8.dp)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                name.take(10),
                fontSize = 8.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            Text(
                "$score pts",
                fontSize = 11.sp,
                lineHeight = 12.sp,
                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.ExtraBold
            )
            Text("Stash: $stashLeft", fontSize = 7.5.sp, color = HoloGold, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PassHandoffOverlay(
    state: MatchState,
    activeBoard: PlayerBoardState,
    onConfirmPassHandoff: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.5.dp, BrassRimGold.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                "PASS THE DEVICE",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                "${activeBoard.displayName}'s Turn",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${activeBoard.deckName} • Score: ${activeBoard.score} pts\n${
                    if (!state.hasDrawnThisTurn) "Remember: Choose Stash Deck or Sesh Deck to draw first!"
                    else "Turn 1: No draw on first turn."
                }",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onConfirmPassHandoff,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("pass_ready_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Ready — Reveal Hand & Field", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun HitBreakdownDialog(
    preview: HitPointPreview,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(preview.pipelineLabel, color = MaterialTheme.colorScheme.primary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                preview.breakdownLines.forEach { line ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = line.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val deltaText = if (line.delta >= 0) "+${line.delta}" else "${line.delta}"
                        Text(
                            text = deltaText,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (line.delta >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }
                }
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Expected Hit Total",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "+${preview.totalPoints} PTS",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Got It") }
        }
    )
}

@Composable
fun ForfeitConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Flag,
                contentDescription = "Forfeit",
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text("Forfeit Match?") },
        text = {
            Text(
                "Forfeiting immediately ends the match as a loss. Your opponent claims the win and full victory Street Cred.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("confirm_forfeit_button")
            ) {
                Text("Forfeit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Keep Playing") }
        }
    )
}

@Composable
fun MatchOverDialog(
    state: MatchState,
    localSlot: PlayerSlot = PlayerSlot.PLAYER_1,
    onExitMatch: () -> Unit
) {
    val winnerTitle = when {
        state.isTie -> "Deadlock Tie!"
        state.winner == localSlot -> if (state.mode == GameMode.ONLINE_VS) "You Win!" else "${state.boardFor(localSlot).displayName} Wins!"
        else -> "${state.boardFor(state.winner ?: PlayerSlot.PLAYER_2).displayName} Wins!"
    }
    val reasonLine = when (state.finishReason) {
        "DISCONNECT_FORFEIT" -> "Victory by Opponent Disconnect Auto-Forfeit"
        "FORFEIT" -> "Match decided by Forfeit"
        "DEADLOCK" -> "Match ended by mutual Empty Pass Deadlock"
        else -> "All Stash Smoked — Final Score Tally!"
    }
    val reward = SmokeOffScoring.computeMatchRewardBreakdown(state, localSlot)
    val cred = SmokeOffScoring.computeStreetCredBreakdown(state, localSlot)
    AlertDialog(
        onDismissRequest = {},
        icon = {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = "Winner",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(36.dp)
            )
        },
        title = { Text(winnerTitle, textAlign = TextAlign.Center) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "$reasonLine\n${state.player1.displayName}: ${state.player1.score} pts\n${state.player2.displayName}: ${state.player2.score} pts\nTurns: ${state.turnNumber} • Total Hits: ${state.totalHitsTaken}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "+${reward.totalTokens} Terp Tokens",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Base ${reward.baseTokens} + Diff ${reward.difficultyBonusTokens} + Score ${reward.scoreBonusTokens}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider()
                        Text(
                            text = "+${cred.totalCred} Street Cred",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = cred.summaryReason,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onExitMatch,
                modifier = Modifier.testTag("match_over_done_button")
            ) {
                Text("Back to Lounge")
            }
        }
    )
}
