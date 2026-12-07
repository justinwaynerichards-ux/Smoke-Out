package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.ActiveEnvironment
import com.example.engine.HotboxState
import com.example.engine.PlayerSlot
import com.example.model.EnvironmentKind
import com.example.model.SmokeOffCard
import com.example.ui.components.PlacedZoneCardBadge
import com.example.ui.components.PlaymatZoneSlot
import com.example.ui.theme.BrassRimGold
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MatFeltOverlay
import com.example.ui.theme.MatZoneSlot

@Composable
fun HotboxZoneCard(
    hotbox: HotboxState,
    activeSlot: PlayerSlot,
    p1Name: String,
    p2Name: String,
    onInspectCard: (SmokeOffCard) -> Unit
) {
    val shared = hotbox.sharedEnvironment
    PlaymatZoneSlot(
        modifier = Modifier.fillMaxWidth(),
        accent = MaterialTheme.colorScheme.tertiary,
        surfaceColor = MatFeltOverlay.copy(alpha = 0.46f),
        borderColor = (if (shared != null) BrassRimGold else HairlineBorder).copy(alpha = 0.65f),
        borderWidth = 1.dp,
        cornerRadius = 11.dp,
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
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Place,
                    contentDescription = "Hotbox Zone",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "HOTBOX ZONE",
                    fontSize = 9.5.sp,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Text(
                text = if (shared != null) "Shared Arena Active" else "Personal Spots",
                fontSize = 8.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (shared != null) {
            EnvSlotPill(
                label = "SHARED • ${if (shared.owner == PlayerSlot.PLAYER_1) p1Name else p2Name}",
                env = shared,
                highlight = true,
                onInspectCard = onInspectCard,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                EnvSlotPill(
                    label = p1Name,
                    env = hotbox.player1Environment,
                    highlight = activeSlot == PlayerSlot.PLAYER_1,
                    onInspectCard = onInspectCard,
                    modifier = Modifier.weight(1f)
                )
                EnvSlotPill(
                    label = p2Name,
                    env = hotbox.player2Environment,
                    highlight = activeSlot == PlayerSlot.PLAYER_2,
                    onInspectCard = onInspectCard,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun EnvSlotPill(
    label: String,
    env: ActiveEnvironment?,
    highlight: Boolean,
    onInspectCard: (SmokeOffCard) -> Unit,
    modifier: Modifier = Modifier
) {
    val border = if (env != null && highlight) {
        MaterialTheme.colorScheme.primary
    } else {
        HairlineBorder
    }
    PlaymatZoneSlot(
        modifier = modifier,
        accent = border,
        surfaceColor = MatZoneSlot.copy(alpha = 0.36f),
        borderColor = border.copy(alpha = 0.55f),
        borderWidth = 1.dp,
        cornerRadius = 8.dp,
        contentPadding = 4.dp,
        dashedOutline = true
    ) {
        Text(
            text = label,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
        if (env == null) {
            Text(
                text = "Open Spot",
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        } else {
            val detail = if (env.card.environmentKind == EnvironmentKind.CAR) {
                "Hits: ${env.carHitCounter} • Next +${env.carHitCounter * 10} pts"
            } else {
                env.card.specialEffectLabel
            }
            PlacedZoneCardBadge(
                card = env.card,
                subBadge = detail,
                onInspect = { onInspectCard(env.card) }
            )
        }
    }
}
