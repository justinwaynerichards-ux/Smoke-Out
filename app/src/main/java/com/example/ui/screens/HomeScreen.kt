package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Token
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OnlineMatchRoom
import com.example.data.SaveSlotProfile
import com.example.data.SavedDeck
import com.example.data.UserAccountRoot
import com.example.engine.AiDifficulty
import com.example.engine.GameMode
import com.example.engine.PlayerSlot
import com.example.engine.SmokeOffScoring
import com.example.model.CardCatalog
import com.example.model.PreMadeDeck
import com.example.ui.components.ComicPanelCard
import com.example.ui.components.ComicStarburstBadge
import com.example.ui.components.HoloShimmerOverlay
import com.example.ui.theme.BlacklightCyan
import com.example.ui.theme.BlacklightMagenta
import com.example.ui.theme.ComicInkBlack
import com.example.ui.theme.ComicOrangeBurst
import com.example.ui.theme.ComicYellow
import com.example.ui.theme.NeonLime
import com.example.ui.theme.UvBlacklightBg
import com.example.ui.theme.UvPanelElevated
import com.example.ui.theme.UvVelvetSurface
import kotlin.random.Random

data class DeckChoice(
    val id: String,
    val name: String,
    val subtitle: String,
    val cardIds: List<String>,
    val tagline: String = ""
)

@Composable
fun HomeScreen(
    accountRoot: UserAccountRoot?,
    activeSlot: SaveSlotProfile?,
    saveSlots: List<SaveSlotProfile>,
    savedDecks: List<SavedDeck>,
    ownedTotalUnique: Int,
    onlineRoom: OnlineMatchRoom?,
    rejoinableMatch: OnlineMatchRoom?,
    isOnlineSearching: Boolean,
    isBusy: Boolean,
    onStartMatch: (
        mode: GameMode,
        p1Deck: DeckChoice,
        p2Deck: DeckChoice,
        firstPlayer: PlayerSlot,
        aiDifficulty: AiDifficulty
    ) -> Unit,
    onQuickMatch: (DeckChoice) -> Unit,
    onHostPrivateRoom: (DeckChoice, Long) -> Unit,
    onJoinPrivateRoom: (String, DeckChoice) -> Unit,
    onCancelOnlineLobby: () -> Unit,
    onResumeOnlineMatch: (String) -> Unit,
    onSwitchSaveSlot: (String) -> Unit,
    onCreateSaveSlot: (String) -> Unit,
    onRenameSaveSlot: (String, String) -> Unit,
    onDeleteSaveSlot: (String) -> Unit,
    onOpenDeckBuilder: () -> Unit,
    onOpenPacks: () -> Unit,
    onOpenBinder: () -> Unit,
    onOpenAlmanac: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allDeckChoices = remember(savedDecks) {
        val custom = savedDecks.map {
            DeckChoice(it.id, it.name, "Custom • ${it.archetypeTag}", it.cardIds)
        }
        val premade = CardCatalog.preMadeDecks.map { d: PreMadeDeck ->
            DeckChoice(d.id, d.name, d.archetypeTag, d.cardIds, d.tagline)
        }
        custom + premade
    }

    var selectedMode by remember { mutableStateOf(GameMode.AI_BOT) }
    var aiDifficulty by remember { mutableStateOf(AiDifficulty.BALANCED) }
    var p1DeckIndex by remember(allDeckChoices.size) { mutableIntStateOf(0) }
    var p2DeckIndex by remember(allDeckChoices.size) {
        val dabIdx = allDeckChoices.indexOfFirst { it.id == "premade_terp_connoisseur" }
        mutableIntStateOf(if (dabIdx >= 0) dabIdx else if (allDeckChoices.size > 1) 1 else 0)
    }
    var firstOption by remember { mutableStateOf("P1") }
    var showSaveSlotsDialog by remember { mutableStateOf(false) }

    val safeP1 = allDeckChoices.getOrElse(p1DeckIndex) { allDeckChoices.first() }
    val safeP2 = allDeckChoices.getOrElse(p2DeckIndex) { allDeckChoices.first() }
    val cred = activeSlot?.streetCred ?: 0L
    val rank = SmokeOffScoring.rankForCred(cred)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Lounge Header with Save File Switcher + Tokens
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(2.dp, ComicYellow, CircleShape)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_comic_auth_emblem_1796578482281),
                                contentDescription = stringResource(R.string.app_name),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.app_name).uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = NeonLime
                            )
                            Surface(
                                color = UvPanelElevated,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .border(1.dp, BlacklightCyan.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showSaveSlotsDialog = true }
                                    .testTag("open_save_slots_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FolderOpen,
                                        contentDescription = "Manage Save Files",
                                        tint = BlacklightCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${activeSlot?.slotName ?: "Main Career"} • $cred Cred",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BlacklightCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.border(1.8.dp, ComicYellow, RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Token,
                                    contentDescription = "Terp Tokens",
                                    tint = ComicYellow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${activeSlot?.terpTokens ?: 300}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ComicYellow
                                )
                            }
                        }

                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = stringResource(R.string.sign_out),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Psychedelic Blacklight Hero Banner with Rank & Cred
            item {
                ComicPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = BlacklightMagenta,
                    cornerRadius = 20.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(178.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_blacklight_lounge_hero_1796578481169),
                            contentDescription = "Smoke Off Blacklight Lounge",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        HoloShimmerOverlay(tint = BlacklightCyan, alpha = 0.14f)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            UvBlacklightBg.copy(alpha = 0.35f),
                                            UvBlacklightBg.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                                .padding(14.dp)
                        ) {
                            ComicStarburstBadge(
                                text = "${rank.title.uppercase()} • $cred CRED",
                                containerColor = ComicYellow,
                                modifier = Modifier.align(Alignment.TopStart)
                            )
                            ComicStarburstBadge(
                                text = "${activeSlot?.matchesWon ?: 0}W / ${activeSlot?.matchesPlayed ?: 0}G",
                                containerColor = NeonLime,
                                modifier = Modifier.align(Alignment.TopEnd)
                            )
                            Column(
                                modifier = Modifier.align(Alignment.BottomStart),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = accountRoot?.displayName?.let { "$it • HEAD-TO-HEAD" } ?: "ROLL, TORCH, HOTBOX & DISRUPT",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "$ownedTotalUnique / ${CardCatalog.allCards.size} Binder Cards • Save: ${activeSlot?.slotName ?: "Main"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BlacklightCyan
                                )
                            }
                        }
                    }
                }
            }

            // Match Setup Comic Panel (AI Bot, Pass & Play, Online VS)
            item {
                ComicPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = UvVelvetSurface,
                    borderColor = NeonLime,
                    cornerRadius = 20.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "START A SMOKE OFF",
                                style = MaterialTheme.typography.headlineSmall,
                                color = ComicYellow
                            )
                            ComicStarburstBadge(
                                text = "10 / 40 DECKS",
                                containerColor = BlacklightCyan
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ModeOptionButton(
                                selected = selectedMode == GameMode.AI_BOT,
                                icon = Icons.Filled.SmartToy,
                                label = "AI Bot",
                                accent = NeonLime,
                                onClick = { selectedMode = GameMode.AI_BOT },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_ai_bot")
                            )
                            ModeOptionButton(
                                selected = selectedMode == GameMode.PASS_AND_PLAY,
                                icon = Icons.Filled.SportsEsports,
                                label = "Pass 2P",
                                accent = BlacklightMagenta,
                                onClick = { selectedMode = GameMode.PASS_AND_PLAY },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_pass_play")
                            )
                            ModeOptionButton(
                                selected = selectedMode == GameMode.ONLINE_VS,
                                icon = Icons.Filled.Public,
                                label = "Online VS",
                                accent = BlacklightCyan,
                                onClick = { selectedMode = GameMode.ONLINE_VS },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_online_vs")
                            )
                        }

                        if (selectedMode == GameMode.ONLINE_VS) {
                            OnlineLobbySection(
                                selectedDeck = safeP1,
                                onlineRoom = onlineRoom,
                                rejoinableMatch = rejoinableMatch,
                                isSearching = isOnlineSearching,
                                onCycleDeck = { p1DeckIndex = (p1DeckIndex + 1) % allDeckChoices.size },
                                onQuickMatch = { onQuickMatch(safeP1) },
                                onHostPrivateRoom = { timerSec -> onHostPrivateRoom(safeP1, timerSec) },
                                onJoinPrivateRoom = { code -> onJoinPrivateRoom(code, safeP1) },
                                onCancelWaitingRoom = onCancelOnlineLobby,
                                onResumeOnlineMatch = onResumeOnlineMatch
                            )
                        } else {
                            if (selectedMode == GameMode.AI_BOT) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "AI Difficulty (${aiDifficulty.tagline}):",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ComicYellow
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val credBase = mapOf(
                                            AiDifficulty.CHILL to "+45 Cred",
                                            AiDifficulty.BALANCED to "+85 Cred",
                                            AiDifficulty.CONNOISSEUR to "+140 Cred"
                                        )
                                        AiDifficulty.entries.forEach { diff ->
                                            FilterChip(
                                                selected = aiDifficulty == diff,
                                                onClick = { aiDifficulty = diff },
                                                label = {
                                                    Text(
                                                        "${diff.title} (${credBase[diff]})",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("ai_diff_${diff.name.lowercase()}"),
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = UvPanelElevated,
                                                    selectedLabelColor = NeonLime
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            VisualDeckSelectorRow(
                                label = "PLAYER 1 DECK",
                                selected = safeP1,
                                accent = NeonLime,
                                onNext = { p1DeckIndex = (p1DeckIndex + 1) % allDeckChoices.size },
                                testTag = "p1_deck_cycle"
                            )

                            VisualDeckSelectorRow(
                                label = if (selectedMode == GameMode.AI_BOT) "AI BOT DECK" else "PLAYER 2 DECK",
                                selected = safeP2,
                                accent = BlacklightMagenta,
                                onNext = { p2DeckIndex = (p2DeckIndex + 1) % allDeckChoices.size },
                                testTag = "p2_deck_cycle"
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "1st Turn:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                listOf(
                                    "P1" to "P1",
                                    "P2" to if (selectedMode == GameMode.AI_BOT) "Bot" else "P2",
                                    "FLIP" to "Coin Flip"
                                ).forEach { (key, title) ->
                                    FilterChip(
                                        selected = firstOption == key,
                                        onClick = { firstOption = key },
                                        label = { Text(title, style = MaterialTheme.typography.bodySmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = UvPanelElevated,
                                            selectedLabelColor = ComicYellow
                                        )
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    val resolvedFirst = when (firstOption) {
                                        "P2" -> PlayerSlot.PLAYER_2
                                        "FLIP" -> if (Random.nextBoolean()) PlayerSlot.PLAYER_1 else PlayerSlot.PLAYER_2
                                        else -> PlayerSlot.PLAYER_1
                                    }
                                    onStartMatch(selectedMode, safeP1, safeP2, resolvedFirst, aiDifficulty)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .border(2.dp, ComicInkBlack, RoundedCornerShape(14.dp))
                                    .testTag("start_match_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonLime,
                                    contentColor = ComicInkBlack
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (selectedMode == GameMode.AI_BOT) {
                                        "PLAY VS. ${aiDifficulty.title.uppercase()} AI"
                                    } else {
                                        "LAUNCH PASS & PLAY"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            // Quick Lounge Shortcuts
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HubActionCard(
                        title = "Deck Builder",
                        subtitle = "${savedDecks.size} custom • 10/40 rules",
                        icon = Icons.Filled.Layers,
                        accent = BlacklightCyan,
                        onClick = onOpenDeckBuilder,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_deck_builder")
                    )
                    HubActionCard(
                        title = "Shops & Packs",
                        subtitle = "Cred unlocks: 400 / 800",
                        icon = Icons.Filled.Storefront,
                        accent = ComicYellow,
                        onClick = onOpenPacks,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_pack_shop")
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HubActionCard(
                        title = "Collection Binder",
                        subtitle = "$ownedTotalUnique/${CardCatalog.allCards.size} owned",
                        icon = Icons.Filled.CollectionsBookmark,
                        accent = BlacklightMagenta,
                        onClick = onOpenBinder,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_collection_binder")
                    )
                    HubActionCard(
                        title = "Almanac & Logs",
                        subtitle = "${activeSlot?.matchesPlayed ?: 0} matches",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        accent = ComicOrangeBurst,
                        onClick = onOpenAlmanac,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_almanac")
                    )
                }
            }
        }
    }

    if (showSaveSlotsDialog) {
        SaveSlotsDialog(
            activeSlotId = activeSlot?.slotId ?: "slot_1",
            saveSlots = saveSlots,
            isBusy = isBusy,
            onSwitchSlot = onSwitchSaveSlot,
            onCreateSlot = onCreateSaveSlot,
            onRenameSlot = onRenameSaveSlot,
            onDeleteSlot = onDeleteSaveSlot,
            onDismiss = { showSaveSlotsDialog = false }
        )
    }
}
