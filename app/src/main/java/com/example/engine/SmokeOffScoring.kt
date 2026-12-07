package com.example.engine

import com.example.model.EnvironmentKind
import com.example.model.SeshCard
import com.example.model.SmokeOffCard
import com.example.model.StashCard
import com.example.model.StrainRarity
import com.example.model.SupplyKind
import kotlin.math.roundToInt
import kotlin.random.Random

data class HitBonusLine(
    val label: String,
    val delta: Int
)

data class HitPointPreview(
    val pipelineKey: String,
    val pipelineLabel: String,
    val totalPoints: Int,
    val breakdownLines: List<HitBonusLine>,
    val isEmergencySpark: Boolean = false
)

data class MatchRewardBreakdown(
    val baseTokens: Long,
    val difficultyBonusTokens: Long,
    val scoreBonusTokens: Long,
    val totalTokens: Long
)

enum class StreetCredRank(
    val title: String,
    val minCred: Long
) {
    COUCH_ROLLER("Couch Roller", 0L),
    SESSION_REGULAR("Session Regular", 150L),
    DEALERS_CIRCLE("Dealer's Circle", 400L),
    HEADY_COLLECTOR("Heady Collector", 800L),
    TERP_LEGEND("Terp Legend", 1500L)
}

data class StreetCredBreakdown(
    val baseCred: Long,
    val dominanceBonusCred: Long,
    val scoreBonusCred: Long,
    val totalCred: Long,
    val summaryReason: String
)

object SmokeOffScoring {

    const val DEFENSE_COUNTERPLAY_BONUS = 5

    private val setupSupplyKinds = setOf(
        SupplyKind.BONG,
        SupplyKind.HAND_PIPE,
        SupplyKind.PAPERS,
        SupplyKind.RIG,
        SupplyKind.NECTAR_COLLECTOR
    )

    private val ignitionSupplyKinds = setOf(
        SupplyKind.LIGHTER,
        SupplyKind.TORCH
    )

    private val exoticBonusBongIds = setOf(
        "sesh_bong_rare",
        "sesh_bong_r_turbine",
        "sesh_bong_r_swiss"
    )

    fun hasBackyardHammock(hotbox: HotboxState, slot: PlayerSlot): Boolean {
        val ownEnv = if (slot == PlayerSlot.PLAYER_1) hotbox.player1Environment else hotbox.player2Environment
        return ownEnv?.card?.environmentKind == EnvironmentKind.BACKYARD_HAMMOCK
    }

    fun calculateAndAdvanceEnvBonus(
        hotbox: HotboxState,
        slot: PlayerSlot,
        isFlower: Boolean,
        isBongOrRig: Boolean,
        isJoint: Boolean,
        isJointWindShielded: Boolean,
        isConcentrate: Boolean
    ): Pair<Int, HotboxState> {
        val shared = hotbox.sharedEnvironment
        if (shared != null) {
            val bonus = when (shared.card.environmentKind) {
                EnvironmentKind.LIVING_ROOM -> if (isBongOrRig) shared.card.bonusPoints else 0
                EnvironmentKind.ROOFTOP_PATIO -> when {
                    isConcentrate -> shared.card.bonusPoints
                    isJoint && !isJointWindShielded -> -6
                    else -> 0
                }
                EnvironmentKind.BASEMENT_LOUNGE,
                EnvironmentKind.FESTIVAL_LAWN -> shared.card.bonusPoints
                else -> 0
            }
            return bonus to hotbox
        }

        val ownEnv = if (slot == PlayerSlot.PLAYER_1) hotbox.player1Environment else hotbox.player2Environment
        if (ownEnv == null) return 0 to hotbox

        return when (ownEnv.card.environmentKind) {
            EnvironmentKind.CAR -> {
                val bonus = ownEnv.carHitCounter * 10
                val updatedEnv = ownEnv.copy(carHitCounter = ownEnv.carHitCounter + 1)
                val newHotbox = if (slot == PlayerSlot.PLAYER_1) {
                    hotbox.copy(player1Environment = updatedEnv)
                } else {
                    hotbox.copy(player2Environment = updatedEnv)
                }
                bonus to newHotbox
            }
            EnvironmentKind.WALK_IN_CLOSET -> {
                (if (isJoint) ownEnv.card.bonusPoints else 0) to hotbox
            }
            EnvironmentKind.BACKYARD_HAMMOCK -> {
                (if (isFlower) ownEnv.card.bonusPoints else 0) to hotbox
            }
            EnvironmentKind.DAB_STATION_MAT -> {
                (if (isConcentrate) ownEnv.card.bonusPoints else 0) to hotbox
            }
            else -> 0 to hotbox
        }
    }

    fun activeEnvironmentName(hotbox: HotboxState, slot: PlayerSlot): String? {
        val shared = hotbox.sharedEnvironment
        if (shared != null) return shared.card.name
        val own = if (slot == PlayerSlot.PLAYER_1) hotbox.player1Environment else hotbox.player2Environment
        return own?.card?.name
    }

    fun computeBowlHit(
        state: MatchState,
        board: PlayerBoardState,
        lighter: SeshCard?,
        isEmergencySpark: Boolean = false
    ): Pair<HitPointPreview, HotboxState>? {
        val flower = board.flowerPiece.packedFlower ?: return null
        val piece = board.flowerPiece.pieceCard ?: return null

        val lines = mutableListOf<HitBonusLine>()
        lines += HitBonusLine(flower.name, flower.basePoints)
        if (piece.bonusPoints != 0) {
            lines += HitBonusLine(piece.name, piece.bonusPoints)
        }
        val exoticBongBonus = if (piece.id in exoticBonusBongIds && flower.rarity == StrainRarity.EXOTIC) 6 else 0
        if (exoticBongBonus != 0) {
            lines += HitBonusLine("Exotic Glass Synergy", exoticBongBonus)
        }
        val lighterBonus = if (isEmergencySpark) 0 else (lighter?.bonusPoints ?: 0)
        if (lighterBonus != 0) {
            lines += HitBonusLine(lighter?.name ?: "Lighter", lighterBonus)
        } else if (isEmergencySpark) {
            lines += HitBonusLine("Emergency Spark", 0)
        }

        val (envBonus, updatedHotbox) = calculateAndAdvanceEnvBonus(
            hotbox = state.hotbox,
            slot = board.slot,
            isFlower = true,
            isBongOrRig = true,
            isJoint = false,
            isJointWindShielded = false,
            isConcentrate = false
        )
        if (envBonus != 0) {
            lines += HitBonusLine(activeEnvironmentName(state.hotbox, board.slot) ?: "Hotbox", envBonus)
        }

        val raw = lines.sumOf { it.delta }.coerceAtLeast(0)
        val finalPoints = if (board.flowerPiece.deadWeedCursed) {
            val halved = (raw * 0.5).roundToInt().coerceAtLeast(0)
            val penalty = halved - raw
            if (penalty != 0) {
                lines += HitBonusLine("Dead Weed (-50%)", penalty)
            }
            halved
        } else {
            raw
        }

        return HitPointPreview(
            pipelineKey = if (isEmergencySpark) "EMERGENCY_BOWL" else "BOWL",
            pipelineLabel = "${piece.name} Bowl",
            totalPoints = finalPoints,
            breakdownLines = lines,
            isEmergencySpark = isEmergencySpark
        ) to updatedHotbox
    }

    fun computeJointHit(
        state: MatchState,
        board: PlayerBoardState,
        lighterForUnlit: SeshCard? = null,
        isEmergencySpark: Boolean = false
    ): Pair<HitPointPreview, HotboxState>? {
        val j = board.joint
        val flower = j.flowerCard ?: return null
        val papers = j.papersCard ?: return null

        val isHitOne = !j.isLit || j.litTurnsRemaining >= 3
        val perTurnBase = (flower.basePoints * 0.42f).roundToInt()
        val paperBonus = if (isHitOne) papers.bonusPoints else (papers.bonusPoints / 2)
        val lighterBonus = when {
            isEmergencySpark -> 0
            !j.isLit -> lighterForUnlit?.bonusPoints ?: 0
            else -> j.lighterBonusPoints
        }

        val windProtected = j.hasWindShield || hasBackyardHammock(state.hotbox, board.slot)
        val (envBonus, updatedHotbox) = calculateAndAdvanceEnvBonus(
            hotbox = state.hotbox,
            slot = board.slot,
            isFlower = true,
            isBongOrRig = false,
            isJoint = true,
            isJointWindShielded = windProtected,
            isConcentrate = false
        )

        val lines = mutableListOf<HitBonusLine>()
        lines += HitBonusLine("${flower.name} (0.42x puff)", perTurnBase)
        if (paperBonus != 0) {
            val suffix = if (isHitOne) "" else " (50%)"
            lines += HitBonusLine("${papers.name}$suffix", paperBonus)
        }
        if (lighterBonus != 0) {
            val lighterLabel = if (!j.isLit) (lighterForUnlit?.name ?: "Lighter") else "First-Light Lighter"
            lines += HitBonusLine(lighterLabel, lighterBonus)
        } else if (isEmergencySpark) {
            lines += HitBonusLine("Emergency Spark", 0)
        }
        if (envBonus != 0) {
            lines += HitBonusLine(activeEnvironmentName(state.hotbox, board.slot) ?: "Hotbox", envBonus)
        }

        val raw = lines.sumOf { it.delta }.coerceAtLeast(0)
        val finalPoints = if (j.deadWeedCursed) {
            val halved = (raw * 0.5).roundToInt().coerceAtLeast(0)
            val penalty = halved - raw
            if (penalty != 0) {
                lines += HitBonusLine("Dead Weed (-50%)", penalty)
            }
            halved
        } else {
            raw
        }

        return HitPointPreview(
            pipelineKey = if (isEmergencySpark) "EMERGENCY_JOINT" else "JOINT",
            pipelineLabel = if (j.isLit) "Joint Puff (${j.litTurnsRemaining}t left)" else "Joint Hit 1 of 3",
            totalPoints = finalPoints,
            breakdownLines = lines,
            isEmergencySpark = isEmergencySpark
        ) to updatedHotbox
    }

    fun computeDabHit(
        state: MatchState,
        board: PlayerBoardState
    ): Pair<HitPointPreview, HotboxState>? {
        val dabZone = board.dabZone
        val rigOrNectar = dabZone.rigOrNectarCard ?: return null
        val torch = if (dabZone.emergencyHeated) null else dabZone.activeTorchCard
        val extraFuelBonus = if (dabZone.emergencyHeated) 0 else dabZone.butaneBonusPoints

        return when {
            rigOrNectar.supplyKind == SupplyKind.NECTAR_COLLECTOR -> {
                val strain = dabZone.dabToolStrain ?: return null
                val scaledBase = (strain.basePoints * 0.75f).roundToInt()
                val (envBonus, updatedHotbox) = calculateAndAdvanceEnvBonus(
                    hotbox = state.hotbox,
                    slot = board.slot,
                    isFlower = false,
                    isBongOrRig = false,
                    isJoint = false,
                    isJointWindShielded = false,
                    isConcentrate = true
                )
                val lines = buildList {
                    add(HitBonusLine("${strain.name} (0.75x Nectar)", scaledBase))
                    if (rigOrNectar.bonusPoints != 0) add(HitBonusLine(rigOrNectar.name, rigOrNectar.bonusPoints))
                    if ((torch?.bonusPoints ?: 0) != 0) add(HitBonusLine(torch?.name ?: "Torch", torch?.bonusPoints ?: 0))
                    if (extraFuelBonus != 0) add(HitBonusLine("Butane Fuel Bonus", extraFuelBonus))
                    if (dabZone.emergencyHeated) add(HitBonusLine("Emergency Spark Heat", 0))
                    if (envBonus != 0) add(HitBonusLine(activeEnvironmentName(state.hotbox, board.slot) ?: "Hotbox", envBonus))
                }
                HitPointPreview(
                    pipelineKey = "DAB_NECTAR",
                    pipelineLabel = "Nectar Collector Dab",
                    totalPoints = lines.sumOf { it.delta }.coerceAtLeast(0),
                    breakdownLines = lines,
                    isEmergencySpark = dabZone.emergencyHeated
                ) to updatedHotbox
            }

            dabZone.attachmentCard?.supplyKind == SupplyKind.BANGER -> {
                val strain = dabZone.bangerLoadedDab ?: return null
                val banger = dabZone.attachmentCard
                val scaledBase = (strain.basePoints * 1.50f).roundToInt()
                val (envBonus, updatedHotbox) = calculateAndAdvanceEnvBonus(
                    hotbox = state.hotbox,
                    slot = board.slot,
                    isFlower = false,
                    isBongOrRig = true,
                    isJoint = false,
                    isJointWindShielded = false,
                    isConcentrate = true
                )
                val lines = buildList {
                    add(HitBonusLine("${strain.name} (1.50x 3t Rig)", scaledBase))
                    if (rigOrNectar.bonusPoints != 0) add(HitBonusLine(rigOrNectar.name, rigOrNectar.bonusPoints))
                    if (banger.bonusPoints != 0) add(HitBonusLine(banger.name, banger.bonusPoints))
                    if ((torch?.bonusPoints ?: 0) != 0) add(HitBonusLine(torch?.name ?: "Torch", torch?.bonusPoints ?: 0))
                    if (extraFuelBonus != 0) add(HitBonusLine("Butane Fuel Bonus", extraFuelBonus))
                    if (dabZone.emergencyHeated) add(HitBonusLine("Emergency Spark Heat", 0))
                    if (envBonus != 0) add(HitBonusLine(activeEnvironmentName(state.hotbox, board.slot) ?: "Hotbox", envBonus))
                }
                HitPointPreview(
                    pipelineKey = "DAB_BANGER",
                    pipelineLabel = "3-Turn Banger Dab",
                    totalPoints = lines.sumOf { it.delta }.coerceAtLeast(0),
                    breakdownLines = lines,
                    isEmergencySpark = dabZone.emergencyHeated
                ) to updatedHotbox
            }

            dabZone.attachmentCard?.supplyKind == SupplyKind.TERP_SLURPER -> {
                val strain = dabZone.dabToolStrain ?: return null
                val slurper = dabZone.attachmentCard
                val scaledBase = (strain.basePoints * 1.75f).roundToInt()
                val (envBonus, updatedHotbox) = calculateAndAdvanceEnvBonus(
                    hotbox = state.hotbox,
                    slot = board.slot,
                    isFlower = false,
                    isBongOrRig = true,
                    isJoint = false,
                    isJointWindShielded = false,
                    isConcentrate = true
                )
                val lines = buildList {
                    add(HitBonusLine("${strain.name} (1.75x Slurper)", scaledBase))
                    if (rigOrNectar.bonusPoints != 0) add(HitBonusLine(rigOrNectar.name, rigOrNectar.bonusPoints))
                    if (slurper.bonusPoints != 0) add(HitBonusLine(slurper.name, slurper.bonusPoints))
                    if ((torch?.bonusPoints ?: 0) != 0) add(HitBonusLine(torch?.name ?: "Torch", torch?.bonusPoints ?: 0))
                    if (extraFuelBonus != 0) add(HitBonusLine("Butane Fuel Bonus", extraFuelBonus))
                    if (dabZone.emergencyHeated) add(HitBonusLine("Emergency Spark Heat", 0))
                    if (envBonus != 0) add(HitBonusLine(activeEnvironmentName(state.hotbox, board.slot) ?: "Hotbox", envBonus))
                }
                HitPointPreview(
                    pipelineKey = "DAB_SLURPER",
                    pipelineLabel = "3-Turn Terp Slurper Dab",
                    totalPoints = lines.sumOf { it.delta }.coerceAtLeast(0),
                    breakdownLines = lines,
                    isEmergencySpark = dabZone.emergencyHeated
                ) to updatedHotbox
            }

            else -> null
        }
    }

    fun previewBoardHit(
        state: MatchState,
        slot: PlayerSlot,
        pipeline: String,
        useEmergencySpark: Boolean = false
    ): HitPointPreview? {
        val board = state.boardFor(slot)
        val lighter = board.hand.firstOrNull { (it as? SeshCard)?.supplyKind == SupplyKind.LIGHTER } as? SeshCard
        return when (pipeline) {
            "BOWL" -> computeBowlHit(state, board, lighter, isEmergencySpark = useEmergencySpark)?.first
            "JOINT" -> computeJointHit(state, board, lighterForUnlit = lighter, isEmergencySpark = useEmergencySpark)?.first
            "DAB" -> computeDabHit(state, board)?.first
            else -> null
        }
    }

    fun dealProtectedOpeningHand(
        stashPool: MutableList<StashCard>,
        seshPool: MutableList<SeshCard>,
        random: Random
    ): List<SmokeOffCard> {
        stashPool.shuffle(random)
        seshPool.shuffle(random)

        val hand = mutableListOf<SmokeOffCard>()
        repeat(2) { if (stashPool.isNotEmpty()) hand += stashPool.removeAt(0) }

        val targetSeshCount = minOf(5, seshPool.size)
        val pickedIndices = (0 until targetSeshCount).toMutableList()

        fun hasSetup(): Boolean = pickedIndices.any { seshPool[it].supplyKind in setupSupplyKinds }
        fun hasIgnition(): Boolean = pickedIndices.any { seshPool[it].supplyKind in ignitionSupplyKinds }

        if (!hasSetup()) {
            val deckSetupIdx = (targetSeshCount until seshPool.size)
                .firstOrNull { seshPool[it].supplyKind in setupSupplyKinds }
            val replaceSlot = pickedIndices.indexOfLast { seshPool[it].supplyKind !in ignitionSupplyKinds }
            if (deckSetupIdx != null && replaceSlot >= 0) {
                pickedIndices[replaceSlot] = deckSetupIdx
            }
        }

        if (!hasIgnition()) {
            val deckIgniteIdx = (targetSeshCount until seshPool.size)
                .firstOrNull { seshPool[it].supplyKind in ignitionSupplyKinds && it !in pickedIndices }
            val replaceSlot = pickedIndices.indexOfLast { seshPool[it].supplyKind !in setupSupplyKinds }
            if (deckIgniteIdx != null && replaceSlot >= 0) {
                pickedIndices[replaceSlot] = deckIgniteIdx
            }
        }

        val chosenSesh = pickedIndices.sortedDescending().map { idx -> seshPool.removeAt(idx) }.shuffled(random)
        hand += chosenSesh

        while (hand.size < 7 && (stashPool.isNotEmpty() || seshPool.isNotEmpty())) {
            if (seshPool.isNotEmpty()) hand += seshPool.removeAt(0)
            else if (stashPool.isNotEmpty()) hand += stashPool.removeAt(0)
        }
        return hand
    }

    fun rankForCred(cred: Long): StreetCredRank =
        StreetCredRank.entries.lastOrNull { cred >= it.minCred } ?: StreetCredRank.COUCH_ROLLER

    fun nextCredMilestone(cred: Long): Pair<String, Long>? = when {
        cred < 400L -> "The Dealer" to 400L
        cred < 800L -> "The Glass Shop" to 800L
        cred < 1500L -> "Terp Legend" to 1500L
        else -> null
    }

    fun computeMatchRewardBreakdown(
        state: MatchState,
        forSlot: PlayerSlot = PlayerSlot.PLAYER_1
    ): MatchRewardBreakdown {
        val didWin = !state.isTie && state.winner == forSlot
        val base = when (state.mode) {
            GameMode.ONLINE_VS -> when {
                state.isTie -> 100L
                didWin -> 150L
                else -> 85L
            }
            else -> when {
                state.isTie -> 95L
                didWin -> 125L
                else -> 75L
            }
        }
        val difficultyBonus = if (state.mode == GameMode.AI_BOT) {
            if (didWin) {
                state.aiDifficulty.winBonusTokens
            } else {
                state.aiDifficulty.lossBonusTokens
            }
        } else {
            0L
        }
        val myScore = state.boardFor(forSlot).score
        val scoreBonus = when {
            myScore >= 300 -> 20L
            myScore >= 200 -> 10L
            else -> 0L
        }
        return MatchRewardBreakdown(
            baseTokens = base,
            difficultyBonusTokens = difficultyBonus,
            scoreBonusTokens = scoreBonus,
            totalTokens = base + difficultyBonus + scoreBonus
        )
    }

    fun computeStreetCredBreakdown(
        state: MatchState,
        forSlot: PlayerSlot = PlayerSlot.PLAYER_1
    ): StreetCredBreakdown {
        val didWin = !state.isTie && state.winner == forSlot
        if (!didWin) {
            return StreetCredBreakdown(
                baseCred = 0L,
                dominanceBonusCred = 0L,
                scoreBonusCred = 0L,
                totalCred = 0L,
                summaryReason = if (state.isTie) "Tie match — 0 Cred" else "Only wins build Street Cred"
            )
        }

        val myScore = state.boardFor(forSlot).score
        val oppScore = state.boardFor(state.opponentOf(forSlot)).score
        val margin = (myScore - oppScore).coerceAtLeast(0)

        val scoreBonus = when {
            myScore >= 360 -> 35L
            myScore >= 260 -> 20L
            myScore >= 180 -> 10L
            else -> 0L
        }

        return when (state.mode) {
            GameMode.AI_BOT -> {
                val base = when (state.aiDifficulty) {
                    AiDifficulty.CHILL -> 45L
                    AiDifficulty.BALANCED -> 85L
                    AiDifficulty.CONNOISSEUR -> 140L
                }
                val domBonus = when {
                    margin >= 80 -> 35L
                    margin >= 40 -> 20L
                    margin >= 15 -> 10L
                    else -> 0L
                }
                StreetCredBreakdown(
                    baseCred = base,
                    dominanceBonusCred = domBonus,
                    scoreBonusCred = scoreBonus,
                    totalCred = base + domBonus + scoreBonus,
                    summaryReason = "${state.aiDifficulty.title} AI Win (+$margin margin)"
                )
            }

            GameMode.PASS_AND_PLAY -> {
                val base = 60L
                val domBonus = when {
                    margin >= 80 -> 60L
                    margin >= 30 -> 35L
                    else -> 15L
                }
                StreetCredBreakdown(
                    baseCred = base,
                    dominanceBonusCred = domBonus,
                    scoreBonusCred = scoreBonus,
                    totalCred = base + domBonus + scoreBonus,
                    summaryReason = "2P Victory (+$margin margin)"
                )
            }

            GameMode.ONLINE_VS -> {
                val isForfeit = state.finishReason == "FORFEIT" || state.finishReason == "DISCONNECT_FORFEIT"
                val base = when {
                    !isForfeit -> 100L
                    state.turnNumber < 3 -> 50L
                    else -> 75L
                }
                val domBonus = if (isForfeit && state.turnNumber < 3) {
                    0L
                } else {
                    when {
                        margin >= 80 -> 65L
                        margin >= 30 -> 35L
                        else -> 15L
                    }
                }
                val adjScoreBonus = if (isForfeit && state.turnNumber < 3) 0L else scoreBonus
                val label = when (state.finishReason) {
                    "DISCONNECT_FORFEIT" -> "Online Auto-Forfeit Win"
                    "FORFEIT" -> "Online Opponent Forfeited"
                    else -> "Online Ranked Win (+$margin margin)"
                }
                StreetCredBreakdown(
                    baseCred = base,
                    dominanceBonusCred = domBonus,
                    scoreBonusCred = adjScoreBonus,
                    totalCred = base + domBonus + adjScoreBonus,
                    summaryReason = label
                )
            }
        }
    }
}
