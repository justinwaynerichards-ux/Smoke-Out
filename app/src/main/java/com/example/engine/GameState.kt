package com.example.engine

import com.example.model.AccessoryKind
import com.example.model.SeshCard
import com.example.model.StashCard

enum class GameMode {
    AI_BOT,
    PASS_AND_PLAY,
    ONLINE_VS
}

enum class AiDifficulty(
    val title: String,
    val tagline: String,
    val stepDelayMs: Long,
    val winBonusTokens: Long,
    val lossBonusTokens: Long
) {
    CHILL("Chill", "Laid-back sesh, forgiving plays", 920L, 0L, 0L),
    BALANCED("Balanced", "Smart ratios & solid defense", 760L, 15L, 5L),
    CONNOISSEUR("Connoisseur", "Optimal 3t Rigs & snipe timing", 600L, 35L, 15L)
}

enum class PlayerSlot(val label: String) {
    PLAYER_1("Player 1"),
    PLAYER_2("Player 2")
}

data class GrinderState(
    val flowerCard: StashCard? = null,
    val turnsRemaining: Int = 0,
    val deadWeedCursed: Boolean = false
) {
    val isReady: Boolean get() = flowerCard != null && turnsRemaining == 0
}

data class FlowerPieceState(
    val pieceCard: SeshCard? = null,
    val packedFlower: StashCard? = null,
    val prepTurnsRemaining: Int = 0,
    val deadWeedCursed: Boolean = false
) {
    val isBowlReady: Boolean get() = pieceCard != null && packedFlower != null && prepTurnsRemaining == 0
}

data class JointState(
    val papersCard: SeshCard? = null,
    val flowerCard: StashCard? = null,
    val rollTurnsRemaining: Int = 0,
    val isLit: Boolean = false,
    val litTurnsRemaining: Int = 0,
    val hitTakenThisTurn: Boolean = false,
    val hasWindShield: Boolean = false,
    val deadWeedCursed: Boolean = false,
    val lighterBonusPoints: Int = 0
) {
    val isPaperReadyForFlower: Boolean get() = papersCard != null && flowerCard == null
    val isRolling: Boolean get() = papersCard != null && flowerCard != null && rollTurnsRemaining > 0 && !isLit
    val isRolledReadyToLight: Boolean get() = papersCard != null && flowerCard != null && rollTurnsRemaining == 0 && !isLit
}

data class DabZoneState(
    val rigOrNectarCard: SeshCard? = null, // Rig OR Nectar Collector
    val attachmentCard: SeshCard? = null,  // Banger OR Terp Slurper (requires Rig)
    val dabToolStrain: StashCard? = null,  // Exposed on Dab Tool Spot
    val bangerLoadedDab: StashCard? = null, // Shielded inside Banger
    val activeTorchCard: SeshCard? = null,
    val torchUsesRemaining: Int = 0,
    val torchMaxUses: Int = 0,
    val torchRefillTurnsRemaining: Int = 0,
    val butaneBonusPoints: Int = 0,
    val heatTurnsRemaining: Int = 0,
    val isHeatedReady: Boolean = false,
    val torchNeedsRefill: Boolean = false,
    val emergencyHeated: Boolean = false
) {
    val isTorchReadyToIgnite: Boolean
        get() = activeTorchCard != null &&
            torchUsesRemaining > 0 &&
            torchRefillTurnsRemaining == 0 &&
            !torchNeedsRefill

    val canRefillWithButane: Boolean
        get() = activeTorchCard != null &&
            torchRefillTurnsRemaining == 0 &&
            (torchNeedsRefill || torchUsesRemaining < torchMaxUses)
}

data class ActiveEnvironment(
    val card: SeshCard,
    val owner: PlayerSlot,
    val carHitCounter: Int = 0
)

data class HotboxState(
    val sharedEnvironment: ActiveEnvironment? = null,
    val player1Environment: ActiveEnvironment? = null,
    val player2Environment: ActiveEnvironment? = null
)

data class PlayerBoardState(
    val slot: PlayerSlot,
    val displayName: String,
    val deckName: String,
    val isAiBot: Boolean = false,
    val score: Int = 0,
    val hand: List<com.example.model.SmokeOffCard> = emptyList(),
    val stashDeck: List<StashCard> = emptyList(),
    val seshDeck: List<SeshCard> = emptyList(),
    val usedPile: List<com.example.model.SmokeOffCard> = emptyList(),
    val grinder: GrinderState = GrinderState(),
    val flowerPiece: FlowerPieceState = FlowerPieceState(),
    val joint: JointState = JointState(),
    val dabZone: DabZoneState = DabZoneState(),
    val equippedAccessories: Set<AccessoryKind> = emptySet(),
    val hasUsedMulligan: Boolean = false
)

data class MatchLogEntry(
    val id: Int,
    val turnNumber: Int,
    val actor: String,
    val message: String
)

data class MatchEventVisual(
    val nonce: Long,
    val actor: PlayerSlot,
    val headline: String,
    val subtitle: String,
    val card: com.example.model.SmokeOffCard? = null,
    val pointsAwarded: Int = 0,
    val isDraw: Boolean = false,
    val isDisruption: Boolean = false,
    val brokenActor: PlayerSlot? = null,
    val brokenZoneKey: String? = null,
    val extinguishedActor: PlayerSlot? = null,
    val windBlockedActor: PlayerSlot? = null,
    val bumperBlockedActor: PlayerSlot? = null
)

data class MatchState(
    val mode: GameMode,
    val aiDifficulty: AiDifficulty = AiDifficulty.BALANCED,
    val firstPlayer: PlayerSlot = PlayerSlot.PLAYER_1,
    val activePlayer: PlayerSlot = PlayerSlot.PLAYER_1,
    val turnNumber: Int = 1,
    val roundNumber: Int = 1,
    val totalHitsTaken: Int = 0,
    val consecutiveEmptyPasses: Int = 0,
    val actionTakenThisTurn: Boolean = false,
    val usedEmergencySparkThisTurn: Boolean = false,
    val usedSeshCycleThisTurn: Boolean = false,
    val hasDrawnThisTurn: Boolean = true, // P1 Turn 1 skips draw!
    val awaitingPassHandoff: Boolean = false,
    val player1: PlayerBoardState,
    val player2: PlayerBoardState,
    val hotbox: HotboxState = HotboxState(),
    val logs: List<MatchLogEntry> = emptyList(),
    val statusBanner: String = "Player 1 Turn 1 — No Turn 1 draw. Play from hand!",
    val lastEvent: MatchEventVisual? = null,
    val isMatchOver: Boolean = false,
    val winner: PlayerSlot? = null,
    val isTie: Boolean = false,
    val finishReason: String? = null
) {
    fun boardFor(slot: PlayerSlot): PlayerBoardState =
        if (slot == PlayerSlot.PLAYER_1) player1 else player2

    fun opponentOf(slot: PlayerSlot): PlayerSlot =
        if (slot == PlayerSlot.PLAYER_1) PlayerSlot.PLAYER_2 else PlayerSlot.PLAYER_1

    val activeBoard: PlayerBoardState get() = boardFor(activePlayer)
    val inactiveBoard: PlayerBoardState get() = boardFor(opponentOf(activePlayer))
}
