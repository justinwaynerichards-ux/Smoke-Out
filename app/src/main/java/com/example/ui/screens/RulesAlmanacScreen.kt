package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.MatchRecord
import com.example.ui.components.ComicPanelCard
import com.example.ui.components.ComicStarburstBadge
import com.example.ui.theme.BlacklightCyan
import com.example.ui.theme.ComicOrangeBurst
import com.example.ui.theme.ComicYellow
import com.example.ui.theme.NeonLime
import com.example.ui.theme.UvDeepIndigo
import com.example.ui.theme.UvVelvetSurface
import com.example.ui.theme.UvVioletBorder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesAlmanacScreen(
    matchHistory: List<MatchRecord>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    var selectedTab by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(UvVelvetSurface.copy(alpha = 0.92f))
                    .border(1.dp, UvVioletBorder)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("almanac_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "RULES ALMANAC & LOGS",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ComicOrangeBurst
                )
            }

            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = UvDeepIndigo,
                contentColor = ComicYellow
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Rules & Pipelines") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Match History (${matchHistory.size})") }
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        RuleSectionCard(
                            title = "1. Deck Rules, Turn 1 Draw & Protected Hands",
                            accent = NeonLime,
                            body = "• Every deck is strictly 50 cards: 10 Stash (Strains) + 40 Sesh (Supply, Environment, Accessory, Effect).\n• Protected opening hand & Round-1 Mulligan guarantee Stash + Setup Gear + Ignition tools.\n• Player going first skips Turn 1 draw; opponent draws Turn 1. Match ends when all Stash is smoked (highest score wins!)."
                        )
                    }
                    item {
                        RuleSectionCard(
                            title = "2. Flower Pipelines & Soft-Lock Safeguards",
                            accent = BlacklightCyan,
                            body = "• Bong / Pipe (1.00x): Grind (1t) -> Pack (1t) -> Light to score.\n• Joint (0.42x/hit, 3t): Grind (1t) -> Roll (2t) -> Light for 3 hits (50% Paper bonus on Hits 2–3). Wind Shield works before or while lit!\n• Out of Lighters or Torches? Trigger Emergency Spark (+0 bonus, 1/turn) or Sesh Cycle (discard 1 Sesh -> draw 1, 1/turn) to never stall!"
                        )
                    }
                    item {
                        RuleSectionCard(
                            title = "3. 3-Turn Rigs, Nectars, Torches & Counterplay",
                            accent = ComicYellow,
                            body = "• 3-Turn Banger (1.50x) & 3-Turn Terp Slurper (1.75x) deal huge payouts for their 3-turn heat investment vs fast 2-turn Nectar Collectors (0.75x).\n• Refillable Torches keep fuel across dabs (2/3/5/7 uses) and refill in 1t with Butane.\n• Silicone Bumpers, Coasters & Wind Shields award +5 DEF bonus points whenever blocking opponent disruption!"
                        )
                    }
                    item {
                        RuleSectionCard(
                            title = "4. Cloud Save Files & Strict Street Cred",
                            accent = ComicOrangeBurst,
                            body = "• Manage up to 4 switchable Cloud Save Files with separate Tokens, Cred, Collections, Decks & Logs.\n• Street Cred comes ONLY from victories (Chill +45, Balanced +85, Connoisseur +140 AI; 2P +60; Online VS +100, plus margin & score bonuses). Ties/losses give 0 Cred.\n• Unlocks strictly by Cred (no Token bypass): The Dealer at 400 Cred, The Glass Shop at 800 Cred."
                        )
                    }
                    item {
                        RuleSectionCard(
                            title = "5. Online VS Quick Match & Private Rooms",
                            accent = MaterialTheme.colorScheme.tertiary,
                            body = "• Quick Match pairs you globally with an enforced 60s turn timer that auto-skips on timeout.\n• Private Rooms generate a 6-character code with custom host turn timers (Off / 30s / 45s / 60s / 90s / 120s).\n• Online wins grant Ranked Street Cred & Tokens to your active Save File. Disconnects trigger a 45s Auto-Forfeit Win countdown."
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (matchHistory.isEmpty()) {
                        item {
                            RuleSectionCard(
                                title = "No Matches Yet",
                                accent = ComicYellow,
                                body = "Finish an AI Bot, Pass & Play, or Online VS Smoke Off match to earn Terp Tokens & Street Cred!"
                            )
                        }
                    } else {
                        items(matchHistory, key = { it.id }) { record ->
                            val modeTag = if (record.mode == "AI_BOT") "AI (${record.aiDifficulty})" else record.mode
                            ComicPanelCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = UvVelvetSurface,
                                borderColor = NeonLime,
                                cornerRadius = 14.dp
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = record.winnerLabel,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = NeonLime
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (record.streetCredEarned > 0) {
                                                ComicStarburstBadge(
                                                    text = "+${record.streetCredEarned} CRED",
                                                    containerColor = BlacklightCyan
                                                )
                                            }
                                            ComicStarburstBadge(
                                                text = "${record.player1Score} - ${record.player2Score}",
                                                containerColor = ComicYellow
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${record.player1DeckName} vs ${record.player2DeckName} • ${record.turnsPlayed} turns ($modeTag)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleSectionCard(
    title: String,
    accent: Color,
    body: String
) {
    ComicPanelCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = UvVelvetSurface,
        borderColor = accent,
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = accent)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
