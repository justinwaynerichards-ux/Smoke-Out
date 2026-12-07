package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OnlineMatchRoom
import com.example.ui.components.ComicStarburstBadge
import com.example.ui.theme.BlacklightCyan
import com.example.ui.theme.BlacklightMagenta
import com.example.ui.theme.ComicInkBlack
import com.example.ui.theme.ComicYellow
import com.example.ui.theme.NeonLime
import com.example.ui.theme.UvDeepIndigo
import com.example.ui.theme.UvPanelElevated
import com.example.ui.theme.UvVioletBorder
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun OnlineLobbySection(
    selectedDeck: DeckChoice,
    onlineRoom: OnlineMatchRoom?,
    rejoinableMatch: OnlineMatchRoom?,
    isSearching: Boolean,
    onCycleDeck: () -> Unit,
    onQuickMatch: () -> Unit,
    onHostPrivateRoom: (Long) -> Unit,
    onJoinPrivateRoom: (String) -> Unit,
    onCancelWaitingRoom: () -> Unit,
    onResumeOnlineMatch: (String) -> Unit
) {
    val context = LocalContext.current
    var privateTimerSec by remember { mutableLongStateOf(45L) }
    var joinCodeInput by remember { mutableStateOf("") }
    var copiedCode by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (rejoinableMatch != null && rejoinableMatch.status == "ACTIVE" && rejoinableMatch.matchId != onlineRoom?.matchId) {
            Surface(
                color = NeonLime.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, NeonLime, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ACTIVE ONLINE MATCH", style = MaterialTheme.typography.labelLarge, color = NeonLime)
                        Text(
                            "${rejoinableMatch.hostName} vs ${rejoinableMatch.guestName} (T${rejoinableMatch.turnNumber})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Button(
                        onClick = { onResumeOnlineMatch(rejoinableMatch.matchId) },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = ComicInkBlack),
                        modifier = Modifier.height(48.dp).testTag("rejoin_online_match_button")
                    ) {
                        Text("Rejoin", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        if (onlineRoom != null && onlineRoom.status == "WAITING") {
            val isPrivate = !onlineRoom.publicRoom
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(UvDeepIndigo)
                    .border(2.dp, if (isPrivate) BlacklightMagenta else BlacklightCyan, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ComicStarburstBadge(
                    text = if (isPrivate) "PRIVATE ROOM WAITING" else "PUBLIC QUICK MATCH QUEUE",
                    containerColor = if (isPrivate) BlacklightMagenta else BlacklightCyan,
                    contentColor = ComicInkBlack
                )
                if (isPrivate) {
                    Text(
                        text = onlineRoom.roomCode,
                        fontSize = 32.sp,
                        letterSpacing = 6.sp,
                        fontWeight = FontWeight.Black,
                        color = ComicYellow,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("private_room_code_display")
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                val manager = context.getSystemService(ClipboardManager::class.java)
                                manager?.setPrimaryClip(ClipData.newPlainText("Smoke Off Room Code", onlineRoom.roomCode))
                                copiedCode = true
                            },
                            modifier = Modifier.height(48.dp).testTag("copy_room_code_button")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Code", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (copiedCode) "Copied!" else "Copy Code")
                        }
                    }
                } else {
                    CircularProgressIndicator(color = BlacklightCyan, modifier = Modifier.size(30.dp))
                    Text(
                        text = "Matching players with 60s Turn Timer...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "Deck: ${onlineRoom.hostDeckName} • Timer: ${if (onlineRoom.turnTimerSec == 0L) "Off" else "${onlineRoom.turnTimerSec}s"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ComicYellow
                )
                OutlinedButton(
                    onClick = onCancelWaitingRoom,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("cancel_online_room_button")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cancel Lobby")
                }
            }
            return@Column
        }

        VisualDeckSelectorRow(
            label = "YOUR ONLINE RANKED DECK",
            selected = selectedDeck,
            accent = BlacklightCyan,
            onNext = onCycleDeck,
            testTag = "online_deck_cycle"
        )

        Button(
            onClick = onQuickMatch,
            enabled = !isSearching,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .border(2.dp, ComicInkBlack, RoundedCornerShape(14.dp))
                .testTag("quick_match_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = BlacklightCyan,
                contentColor = ComicInkBlack
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (isSearching) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ComicInkBlack, strokeWidth = 2.dp)
            } else {
                Icon(Icons.Filled.Public, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("QUICK MATCH (60s TIMER)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(UvDeepIndigo)
                .border(1.4.dp, UvVioletBorder, RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Key, contentDescription = null, tint = BlacklightMagenta, modifier = Modifier.size(18.dp))
                Text("PRIVATE ROOM CODES", style = MaterialTheme.typography.labelLarge, color = BlacklightMagenta)
            }

            Text("Turn Timer:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(0L to "Off", 30L to "30s", 45L to "45s", 60L to "60s", 90L to "90s", 120L to "120s").forEach { (sec, label) ->
                    FilterChip(
                        selected = privateTimerSec == sec,
                        onClick = { privateTimerSec = sec },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = UvPanelElevated,
                            selectedLabelColor = ComicYellow
                        )
                    )
                }
            }

            Button(
                onClick = { onHostPrivateRoom(privateTimerSec) },
                enabled = !isSearching,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("host_private_room_button"),
                colors = ButtonDefaults.buttonColors(containerColor = BlacklightMagenta, contentColor = ComicInkBlack)
            ) {
                Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("HOST PRIVATE CODE", fontWeight = FontWeight.ExtraBold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = joinCodeInput,
                    onValueChange = { raw ->
                        joinCodeInput = raw.uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }.take(6)
                    },
                    singleLine = true,
                    placeholder = { Text("6-CHAR CODE") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("join_room_code_input")
                )
                Button(
                    onClick = { onJoinPrivateRoom(joinCodeInput) },
                    enabled = joinCodeInput.length == 6 && !isSearching,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = ComicInkBlack),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("join_private_room_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Join")
                    Text("Join", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
