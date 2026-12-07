package com.example.engine

import com.example.model.AccessoryKind
import com.example.model.CardCatalog
import com.example.model.DeckPile
import com.example.model.EffectKind
import com.example.model.EnvironmentKind
import com.example.model.EnvironmentScope
import com.example.model.SeshCard
import com.example.model.SeshCategory
import com.example.model.SeshRarity
import com.example.model.SmokeOffCard
import com.example.model.StashCard
import com.example.model.StrainKind
import com.example.model.StrainRarity
import com.example.model.SupplyKind
import com.example.model.torchMaxUses
import kotlin.math.roundToInt
import kotlin.random.Random

object SmokeOffEngine {

    fun createMatch(
        mode: GameMode,
        player1Name: String,
        player1DeckName: String,
        player1CardIds: List<String>,
        player2Name: String,
        player2DeckName: String,
        player2CardIds: List<String>,
        firstPlayer: PlayerSlot = PlayerSlot.PLAYER_1,
        aiDifficulty: AiDifficulty = AiDifficulty.BALANCED,
        random: Random = Random.Default
    ): MatchState {
        val p1Board = buildInitialBoard(
            slot = PlayerSlot.PLAYER_1,
            displayName = player1Name,
            deckName = player1DeckName,
            isAiBot = false,
            cardIds = player1CardIds,
            random = random
        )
        val p2Board = buildInitialBoard(
            slot = PlayerSlot.PLAYER_2,
            displayName = player2Name,
            deckName = player2DeckName,
            isAiBot = mode == GameMode.AI_BOT,
            cardIds = player2CardIds,
            random = random
        )

        val firstLabel = if (firstPlayer == PlayerSlot.PLAYER_1) p1Board.displayName else p2Board.displayName
        val isBotStarting = mode == GameMode.AI_BOT && firstPlayer == PlayerSlot.PLAYER_2
        val handoff = mode == GameMode.PASS_AND_PLAY

        return MatchState(
            mode = mode,
            aiDifficulty = aiDifficulty,
            firstPlayer = firstPlayer,
            activePlayer = firstPlayer,
            turnNumber = 1,
            roundNumber = 1,
            hasDrawnThisTurn = true, // Turn 1 Draw Rule: Player going first does NOT draw on Turn 1
            awaitingPassHandoff = handoff,
            player1 = p1Board,
            player2 = p2Board,
            logs = listOf(
                MatchLogEntry(
                    id = 1,
                    turnNumber = 1,
                    actor = "System",
                    message = "Match started! $firstLabel goes first (7 cards dealt, no Turn 1 draw)."
                )
            ),
            statusBanner = if (isBotStarting) {
                "${p2Board.displayName} is taking Turn 1..."
            } else {
                "$firstLabel's Turn 1 — No Turn 1 draw. Make your opening plays!"
            }
        )
    }

    private fun buildInitialBoard(
        slot: PlayerSlot,
        displayName: String,
        deckName: String,
        isAiBot: Boolean,
        cardIds: List<String>,
        random: Random
    ): PlayerBoardState {
        val cards = cardIds.mapNotNull { CardCatalog.getCard(it) }
        val stash = cards.filterIsInstance<StashCard>().toMutableList()
        val sesh = cards.filterIsInstance<SeshCard>().toMutableList()
        val hand = SmokeOffScoring.dealProtectedOpeningHand(stash, sesh, random)

        return PlayerBoardState(
            slot = slot,
            displayName = displayName,
            deckName = deckName,
            isAiBot = isAiBot,
            hand = hand,
            stashDeck = stash,
            seshDeck = sesh
        )
    }

    fun confirmPassHandoff(state: MatchState): MatchState =
        state.copy(awaitingPassHandoff = false)

    fun drawCard(state: MatchState, pile: DeckPile): MatchState {
        if (state.isMatchOver || state.hasDrawnThisTurn) return state
        val board = state.activeBoard
        val drawn: SmokeOffCard?
        val updatedBoard = when (pile) {
            DeckPile.STASH -> {
                if (board.stashDeck.isEmpty()) return state
                drawn = board.stashDeck.first()
                board.copy(
                    hand = board.hand + drawn,
                    stashDeck = board.stashDeck.drop(1)
                )
            }
            DeckPile.SESH -> {
                if (board.seshDeck.isEmpty()) return state
                drawn = board.seshDeck.first()
                board.copy(
                    hand = board.hand + drawn,
                    seshDeck = board.seshDeck.drop(1)
                )
            }
        }
        val msg = "${board.displayName} drew ${drawn.name} from ${pile.name.lowercase().replaceFirstChar { it.uppercase() }} Deck."
        return updateBoard(state, updatedBoard)
            .copy(
                hasDrawnThisTurn = true,
                statusBanner = msg
            )
            .withEvent(
                actor = board.slot,
                headline = "${pile.name} DRAW",
                subtitle = msg,
                card = drawn,
                isDraw = true
            )
            .appendLog(board.displayName, msg)
    }

    fun canAct(state: MatchState): Boolean =
        !state.isMatchOver && !state.awaitingPassHandoff && state.hasDrawnThisTurn

    fun canMulligan(state: MatchState): Boolean {
        if (!canAct(state) || state.roundNumber != 1) return false
        val b = state.activeBoard
        return !b.hasUsedMulligan &&
            b.usedPile.isEmpty() &&
            b.grinder.flowerCard == null &&
            b.flowerPiece.pieceCard == null &&
            b.joint.papersCard == null &&
            b.dabZone.rigOrNectarCard == null &&
            b.dabZone.dabToolStrain == null &&
            b.equippedAccessories.isEmpty()
    }

    fun mulliganHand(state: MatchState, random: Random = Random.Default): MatchState {
        if (!canMulligan(state)) return state
        val b = state.activeBoard
        val stashPool = (b.stashDeck + b.hand.filterIsInstance<StashCard>()).toMutableList()
        val seshPool = (b.seshDeck + b.hand.filterIsInstance<SeshCard>()).toMutableList()
        val newHand = SmokeOffScoring.dealProtectedOpeningHand(stashPool, seshPool, random)
        val updated = b.copy(
            hand = newHand,
            stashDeck = stashPool,
            seshDeck = seshPool,
            hasUsedMulligan = true
        )
        val msg = "${b.displayName} mulliganed with protected Setup + Ignition opening draw!"
        return updateBoard(state, updated)
            .copy(statusBanner = msg)
            .withEvent(
                actor = b.slot,
                headline = "MULLIGAN",
                subtitle = msg,
                isDraw = true
            )
            .appendLog(b.displayName, msg)
    }

    fun previewHitBreakdown(
        state: MatchState,
        slot: PlayerSlot,
        pipeline: String,
        useEmergencySpark: Boolean = false
    ): HitPointPreview? =
        SmokeOffScoring.previewBoardHit(state, slot, pipeline, useEmergencySpark)

    fun canEmergencySpark(state: MatchState, targetPipeline: String? = null): Boolean {
        if (!canAct(state) || state.usedEmergencySparkThisTurn) return false
        val board = state.activeBoard
        val hasLighter = board.hand.any { (it as? SeshCard)?.supplyKind == SupplyKind.LIGHTER }
        val bowlFallback = board.flowerPiece.isBowlReady && !hasLighter
        val jointFallback = board.joint.isRolledReadyToLight && !hasLighter

        val dab = board.dabZone
        val rigKind = dab.rigOrNectarCard?.supplyKind
        val attKind = dab.attachmentCard?.supplyKind
        val canHeatDab = rigKind == SupplyKind.NECTAR_COLLECTOR ||
            (rigKind == SupplyKind.RIG && attKind == SupplyKind.BANGER && dab.bangerLoadedDab != null) ||
            (rigKind == SupplyKind.RIG && attKind == SupplyKind.TERP_SLURPER)
        val hasTorchOrRefill = dab.isTorchReadyToIgnite ||
            board.hand.any { (it as? SeshCard)?.supplyKind == SupplyKind.TORCH } ||
            (dab.canRefillWithButane && board.hand.any { (it as? SeshCard)?.supplyKind == SupplyKind.BUTANE })
        val dabFallback = canHeatDab && dab.heatTurnsRemaining == 0 && !dab.isHeatedReady && !hasTorchOrRefill

        return when (targetPipeline) {
            "BOWL" -> bowlFallback
            "JOINT" -> jointFallback
            "DAB" -> dabFallback
            else -> bowlFallback || jointFallback || dabFallback
        }
    }

    fun triggerEmergencySpark(state: MatchState, targetPipeline: String? = null): MatchState {
        if (!canEmergencySpark(state, targetPipeline)) return state
        val board = state.activeBoard

        val useBowl = (targetPipeline == null || targetPipeline == "BOWL") && canEmergencySpark(state, "BOWL")
        if (useBowl) {
            return scoreBowlHit(state, board, board.hand, lighter = null, isEmergencySpark = true)
                .copy(usedEmergencySparkThisTurn = true, actionTakenThisTurn = true)
        }

        val useJoint = (targetPipeline == null || targetPipeline == "JOINT") && canEmergencySpark(state, "JOINT")
        if (useJoint) {
            val updated = board.copy(
                joint = board.joint.copy(
                    isLit = true,
                    litTurnsRemaining = 3,
                    hitTakenThisTurn = false,
                    lighterBonusPoints = 0
                )
            )
            val msg = "${board.displayName} sparked an Emergency Matchstick (+0 bonus) to light their Joint!"
            return updateBoard(state, updated)
                .copy(
                    statusBanner = msg,
                    usedEmergencySparkThisTurn = true,
                    actionTakenThisTurn = true
                )
                .withEvent(board.slot, "EMERGENCY SPARK", msg)
                .appendLog(board.displayName, msg)
        }

        if ((targetPipeline == null || targetPipeline == "DAB") && canEmergencySpark(state, "DAB")) {
            val dab = board.dabZone
            val turns = if (dab.rigOrNectarCard?.supplyKind == SupplyKind.NECTAR_COLLECTOR) 2 else 3
            val targetName = if (dab.rigOrNectarCard?.supplyKind == SupplyKind.NECTAR_COLLECTOR) {
                "Nectar Collector"
            } else {
                dab.attachmentCard?.name ?: "Quartz"
            }
            val updated = board.copy(
                dabZone = dab.copy(
                    heatTurnsRemaining = turns,
                    isHeatedReady = false,
                    butaneBonusPoints = 0,
                    emergencyHeated = true
                )
            )
            val msg = "${board.displayName} used Emergency Spark (+0 torch bonus) to heat $targetName ($turns turns)."
            return updateBoard(state, updated)
                .copy(
                    statusBanner = msg,
                    usedEmergencySparkThisTurn = true,
                    actionTakenThisTurn = true
                )
                .withEvent(board.slot, "EMERGENCY HEAT", msg)
                .appendLog(board.displayName, msg)
        }
        return state
    }

    fun canCycleSeshCard(state: MatchState): Boolean =
        canAct(state) &&
            !state.usedSeshCycleThisTurn &&
            state.activeBoard.seshDeck.isNotEmpty() &&
            state.activeBoard.hand.any { it is SeshCard }

    fun cycleSeshCard(state: MatchState, handIndex: Int): MatchState {
        if (!canAct(state) || state.usedSeshCycleThisTurn) return state
        val board = state.activeBoard
        val card = board.hand.getOrNull(handIndex) as? SeshCard ?: return state
        if (board.seshDeck.isEmpty()) return state

        val newHand = board.hand.toMutableList().apply { removeAt(handIndex) }
        val drawn = board.seshDeck.first()
        val updated = board.copy(
            hand = newHand + drawn,
            seshDeck = board.seshDeck.drop(1),
            usedPile = board.usedPile + card
        )
        val msg = "${board.displayName} cycled ${card.name} and drew ${drawn.name} from Sesh Deck."
        return updateBoard(state, updated)
            .copy(
                statusBanner = msg,
                usedSeshCycleThisTurn = true,
                actionTakenThisTurn = true
            )
            .withEvent(board.slot, "SESH CYCLED", msg, card = drawn, isDraw = true)
            .appendLog(board.displayName, msg)
    }

    // === PLAY CARD FROM HAND ===

    fun playStashCard(state: MatchState, handIndex: Int): MatchState {
        if (!canAct(state)) return state
        val board = state.activeBoard
        val card = board.hand.getOrNull(handIndex) as? StashCard ?: return state

        return when (card.strainKind) {
            StrainKind.FLOWER -> {
                if (board.grinder.flowerCard != null) return state
                val newHand = board.hand.toMutableList().apply { removeAt(handIndex) }
                val updated = board.copy(
                    hand = newHand,
                    grinder = GrinderState(flowerCard = card, turnsRemaining = 1)
                )
                val msg = "${board.displayName} placed ${card.name} in Grinder (1 turn to grind)."
                updateBoard(state, updated).copy(statusBanner = msg)
                    .withEvent(board.slot, "GRINDER", msg, card = card)
                    .appendLog(board.displayName, msg)
            }
            StrainKind.CONCENTRATE -> {
                if (board.dabZone.dabToolStrain != null) return state
                val newHand = board.hand.toMutableList().apply { removeAt(handIndex) }
                val updated = board.copy(
                    hand = newHand,
                    dabZone = board.dabZone.copy(dabToolStrain = card)
                )
                val msg = "${board.displayName} prepped ${card.name} on the Dab Tool."
                updateBoard(state, updated).copy(statusBanner = msg)
                    .withEvent(board.slot, "DAB TOOL", msg, card = card)
                    .appendLog(board.displayName, msg)
            }
        }
    }

    fun packBowl(state: MatchState): MatchState {
        if (!canAct(state)) return state
        val board = state.activeBoard
        val ground = board.grinder.flowerCard ?: return state
        if (!board.grinder.isReady) return state
        val piece = board.flowerPiece.pieceCard ?: return state
        if (board.flowerPiece.packedFlower != null) return state

        val updated = board.copy(
            grinder = GrinderState(),
            flowerPiece = board.flowerPiece.copy(
                packedFlower = ground,
                prepTurnsRemaining = 1,
                deadWeedCursed = board.grinder.deadWeedCursed
            )
        )
        val msg = "${board.displayName} packed ${ground.name} into ${piece.name} (1 turn to prep)."
        return updateBoard(state, updated).copy(statusBanner = msg)
            .withEvent(board.slot, "BOWL PACKED", msg, card = ground)
            .appendLog(board.displayName, msg)
    }

    fun loadFlowerOntoPaper(state: MatchState): MatchState {
        if (!canAct(state)) return state
        val board = state.activeBoard
        val ground = board.grinder.flowerCard ?: return state
        if (!board.grinder.isReady) return state
        val papers = board.joint.papersCard ?: return state
        if (board.joint.flowerCard != null) return state

        val updated = board.copy(
            grinder = GrinderState(),
            joint = board.joint.copy(
                flowerCard = ground,
                rollTurnsRemaining = 2,
                deadWeedCursed = board.grinder.deadWeedCursed
            )
        )
        val msg = "${board.displayName} loaded ${ground.name} onto ${papers.name} and started rolling (2 turns to roll)."
        return updateBoard(state, updated).copy(statusBanner = msg)
            .withEvent(board.slot, "ROLLING JOINT", msg, card = ground)
            .appendLog(board.displayName, msg)
    }

    fun loadDabIntoBanger(state: MatchState): MatchState {
        if (!canAct(state)) return state
        val board = state.activeBoard
        val dab = board.dabZone.dabToolStrain ?: return state
        val attach = board.dabZone.attachmentCard ?: return state
        if (attach.supplyKind != SupplyKind.BANGER) return state
        if (board.dabZone.bangerLoadedDab != null || board.dabZone.heatTurnsRemaining > 0 || board.dabZone.isHeatedReady) {
            return state
        }

        val updated = board.copy(
            dabZone = board.dabZone.copy(
                dabToolStrain = null,
                bangerLoadedDab = dab
            )
        )
        val msg = "${board.displayName} loaded ${dab.name} into ${attach.name} before heating (table-shielded!)."
        return updateBoard(state, updated).copy(statusBanner = msg)
            .withEvent(board.slot, "BANGER LOADED", msg, card = dab)
            .appendLog(board.displayName, msg)
    }

    fun playSeshCard(
        state: MatchState,
        handIndex: Int,
        lightTarget: String? = null, // "BOWL" or "JOINT"
        breakGlassTarget: String? = null // "FLOWER_PIECE", "RIG_OR_NECTAR", "ATTACHMENT"
    ): MatchState {
        if (!canAct(state)) return state
        val board = state.activeBoard
        val card = board.hand.getOrNull(handIndex) as? SeshCard ?: return state

        return when (card.category) {
            SeshCategory.SUPPLY -> playSupplyCard(state, board, handIndex, card, lightTarget)
            SeshCategory.ENVIRONMENT -> playEnvironmentCard(state, board, handIndex, card)
            SeshCategory.ACCESSORY -> playAccessoryCard(state, board, handIndex, card)
            SeshCategory.EFFECT -> playEffectCard(state, board, handIndex, card, breakGlassTarget)
        }
    }

    private fun playSupplyCard(
        state: MatchState,
        board: PlayerBoardState,
        handIndex: Int,
        card: SeshCard,
        lightTarget: String?
    ): MatchState {
        val kind = card.supplyKind ?: return state
        val newHand = board.hand.toMutableList().apply { removeAt(handIndex) }

        return when (kind) {
            SupplyKind.BONG, SupplyKind.HAND_PIPE -> {
                val discarded = listOfNotNull(
                    board.flowerPiece.pieceCard,
                    board.flowerPiece.packedFlower
                )
                val updated = board.copy(
                    hand = newHand,
                    usedPile = board.usedPile + discarded,
                    flowerPiece = FlowerPieceState(pieceCard = card)
                )
                val msg = "${board.displayName} set ${card.name} (${card.rarity.displayName}) in Flower Piece Spot."
                updateBoard(state, updated).copy(statusBanner = msg)
                    .withEvent(board.slot, "FLOWER PIECE", msg, card = card)
                    .appendLog(board.displayName, msg)
            }

            SupplyKind.RIG -> {
                val discarded = listOfNotNull(
                    board.dabZone.rigOrNectarCard,
                    board.dabZone.attachmentCard,
                    board.dabZone.bangerLoadedDab
                )
                val updated = board.copy(
                    hand = newHand,
                    usedPile = board.usedPile + discarded,
                    dabZone = board.dabZone.copy(
                        rigOrNectarCard = card,
                        attachmentCard = null,
                        bangerLoadedDab = null,
                        heatTurnsRemaining = 0,
                        isHeatedReady = false
                    )
                )
                val msg = "${board.displayName} placed ${card.name} (${card.rarity.displayName}) in Rig Spot."
                updateBoard(state, updated).copy(statusBanner = msg)
                    .withEvent(board.slot, "RIG PLACED", msg, card = card)
                    .appendLog(board.displayName, msg)
            }

            SupplyKind.NECTAR_COLLECTOR -> {
                val discarded = listOfNotNull(
                    board.dabZone.rigOrNectarCard,
                    board.dabZone.attachmentCard,
                    board.dabZone.bangerLoadedDab
                )
                val updated = board.copy(
                    hand = newHand,
                    usedPile = board.usedPile + discarded,
                    dabZone = board.dabZone.copy(
                        rigOrNectarCard = card,
                        attachmentCard = null,
                        bangerLoadedDab = null,
                        heatTurnsRemaining = 0,
                        isHeatedReady = false
                    )
                )
                val msg = "${board.displayName} placed ${card.name} (${card.rarity.displayName}) in Dab Piece Spot."
                updateBoard(state, updated).copy(statusBanner = msg)
                    .withEvent(board.slot, "NECTAR COLLECTOR", msg, card = card)
                    .appendLog(board.displayName, msg)
            }

            SupplyKind.BANGER, SupplyKind.TERP_SLURPER -> {
                if (board.dabZone.rigOrNectarCard?.supplyKind != SupplyKind.RIG) return state
                val discarded = listOfNotNull(
                    board.dabZone.attachmentCard,
                    board.dabZone.bangerLoadedDab
                )
                val updated = board.copy(
                    hand = newHand,
                    usedPile = board.usedPile + discarded,
                    dabZone = board.dabZone.copy(
                        attachmentCard = card,
                        bangerLoadedDab = null,
                        heatTurnsRemaining = 0,
                        isHeatedReady = false
                    )
                )
                val msg = "${board.displayName} attached ${card.name} (${card.rarity.displayName}) to Rig."
                updateBoard(state, updated).copy(statusBanner = msg)
                    .withEvent(board.slot, "QUARTZ ATTACHED", msg, card = card)
                    .appendLog(board.displayName, msg)
            }

            SupplyKind.PAPERS -> {
                if (board.joint.papersCard != null) return state
                if (board.grinder.isReady && board.grinder.flowerCard != null) {
                    val flower = board.grinder.flowerCard
                    val updated = board.copy(
                        hand = newHand,
                        grinder = GrinderState(),
                        joint = JointState(
                            papersCard = card,
                            flowerCard = flower,
                            rollTurnsRemaining = 2,
                            deadWeedCursed = board.grinder.deadWeedCursed
                        )
                    )
                    val msg = "${board.displayName} laid ${card.name} & started rolling ${flower.name} (2 turns to roll)."
                    updateBoard(state, updated).copy(statusBanner = msg)
                        .withEvent(board.slot, "ROLLING JOINT", msg, card = card)
                        .appendLog(board.displayName, msg)
                } else {
                    val updated = board.copy(
                        hand = newHand,
                        joint = JointState(papersCard = card)
                    )
                    val msg = "${board.displayName} laid ${card.name} flat on Center Field. Load ground flower when ready!"
                    updateBoard(state, updated).copy(statusBanner = msg)
                        .withEvent(board.slot, "PAPER LAID", msg, card = card)
                        .appendLog(board.displayName, msg)
                }
            }

            SupplyKind.LIGHTER -> {
                val bowlReady = board.flowerPiece.isBowlReady
                val jointReady = board.joint.isRolledReadyToLight
                if (!bowlReady && !jointReady) return state

                val target = when {
                    lightTarget == "JOINT" && jointReady -> "JOINT"
                    lightTarget == "BOWL" && bowlReady -> "BOWL"
                    bowlReady && !jointReady -> "BOWL"
                    jointReady && !bowlReady -> "JOINT"
                    else -> "BOWL"
                }

                if (target == "BOWL") {
                    scoreBowlHit(state, board, newHand, card)
                } else {
                    val updated = board.copy(
                        hand = newHand,
                        usedPile = board.usedPile + card,
                        joint = board.joint.copy(
                            isLit = true,
                            litTurnsRemaining = 3,
                            hitTakenThisTurn = false,
                            lighterBonusPoints = card.bonusPoints
                        )
                    )
                    val msg = "${board.displayName} lit their Joint! Lasts 3 turns — tap Take Joint Hit before ending turn!"
                    updateBoard(state, updated).copy(statusBanner = msg)
                        .withEvent(board.slot, "JOINT LIT!", msg, card = card)
                        .appendLog(board.displayName, msg)
                }
            }

            SupplyKind.TORCH -> {
                val dab = board.dabZone
                if (dab.heatTurnsRemaining > 0 || dab.isHeatedReady) return state
                val maxFuel = card.torchMaxUses()
                val prevTorch = dab.activeTorchCard
                val rigKind = dab.rigOrNectarCard?.supplyKind
                val attachKind = dab.attachmentCard?.supplyKind

                val canHeatNectar = rigKind == SupplyKind.NECTAR_COLLECTOR
                val canHeatBanger = rigKind == SupplyKind.RIG && attachKind == SupplyKind.BANGER && dab.bangerLoadedDab != null
                val canHeatSlurper = rigKind == SupplyKind.RIG && attachKind == SupplyKind.TERP_SLURPER

                if (canHeatNectar || canHeatBanger || canHeatSlurper) {
                    val turns = if (canHeatNectar) 2 else 3
                    val remainingAfterSpark = (maxFuel - 1).coerceAtLeast(0)
                    val updated = board.copy(
                        hand = newHand,
                        usedPile = board.usedPile + listOfNotNull(prevTorch),
                        dabZone = dab.copy(
                            activeTorchCard = card,
                            torchMaxUses = maxFuel,
                            torchUsesRemaining = remainingAfterSpark,
                            torchRefillTurnsRemaining = 0,
                            butaneBonusPoints = 0,
                            heatTurnsRemaining = turns,
                            isHeatedReady = false,
                            torchNeedsRefill = false,
                            emergencyHeated = false
                        )
                    )
                    val targetName = if (canHeatNectar) "Nectar Collector" else dab.attachmentCard?.name ?: "Quartz"
                    val msg = "${board.displayName} sparked ${card.name} ($remainingAfterSpark/$maxFuel fuel left) to heat $targetName ($turns turns)."
                    updateBoard(state, updated).copy(statusBanner = msg)
                        .withEvent(board.slot, "TORCH HEATING", msg, card = card)
                        .appendLog(board.displayName, msg)
                } else {
                    val updated = board.copy(
                        hand = newHand,
                        usedPile = board.usedPile + listOfNotNull(prevTorch),
                        dabZone = dab.copy(
                            activeTorchCard = card,
                            torchMaxUses = maxFuel,
                            torchUsesRemaining = maxFuel,
                            torchRefillTurnsRemaining = 0,
                            butaneBonusPoints = 0,
                            heatTurnsRemaining = 0,
                            isHeatedReady = false,
                            torchNeedsRefill = false,
                            emergencyHeated = false
                        )
                    )
                    val msg = "${board.displayName} equipped ${card.name} ($maxFuel/$maxFuel fuel) on Dab Station."
                    updateBoard(state, updated).copy(statusBanner = msg)
                        .withEvent(board.slot, "TORCH EQUIPPED", msg, card = card)
                        .appendLog(board.displayName, msg)
                }
            }

            SupplyKind.BUTANE -> {
                if (!board.dabZone.canRefillWithButane) return state
                val torchName = board.dabZone.activeTorchCard?.name ?: "Torch"
                val updated = board.copy(
                    hand = newHand,
                    usedPile = board.usedPile + card,
                    dabZone = board.dabZone.copy(
                        torchRefillTurnsRemaining = 1,
                        butaneBonusPoints = card.bonusPoints,
                        heatTurnsRemaining = 0,
                        isHeatedReady = false,
                        emergencyHeated = false
                    )
                )
                val msg = "${board.displayName} refilling $torchName with ${card.name} (ready in 1 turn)."
                updateBoard(state, updated).copy(statusBanner = msg)
                    .withEvent(board.slot, "TORCH REFILLING (1T)", msg, card = card)
                    .appendLog(board.displayName, msg)
            }
        }
    }

    fun igniteTorchFromBoard(state: MatchState): MatchState {
        if (!canAct(state)) return state
        val board = state.activeBoard
        val dab = board.dabZone
        val torch = dab.activeTorchCard ?: return state
        if (!dab.isTorchReadyToIgnite || dab.heatTurnsRemaining > 0 || dab.isHeatedReady) return state

        val rigKind = dab.rigOrNectarCard?.supplyKind
        val attachKind = dab.attachmentCard?.supplyKind
        val canHeatNectar = rigKind == SupplyKind.NECTAR_COLLECTOR
        val canHeatBanger = rigKind == SupplyKind.RIG && attachKind == SupplyKind.BANGER && dab.bangerLoadedDab != null
        val canHeatSlurper = rigKind == SupplyKind.RIG && attachKind == SupplyKind.TERP_SLURPER
        if (!canHeatNectar && !canHeatBanger && !canHeatSlurper) return state

        val turns = if (canHeatNectar) 2 else 3
        val remaining = (dab.torchUsesRemaining - 1).coerceAtLeast(0)
        val updated = board.copy(
            dabZone = dab.copy(
                torchUsesRemaining = remaining,
                heatTurnsRemaining = turns,
                isHeatedReady = false,
                torchNeedsRefill = false,
                emergencyHeated = false
            )
        )
        val targetName = if (canHeatNectar) "Nectar Collector" else dab.attachmentCard?.name ?: "Quartz"
        val msg = "${board.displayName} sparked ${torch.name} ($remaining/${dab.torchMaxUses} fuel left) to heat $targetName ($turns turns)."
        return updateBoard(state, updated).copy(statusBanner = msg)
            .withEvent(board.slot, "TORCH HEATING", msg, card = torch)
            .appendLog(board.displayName, msg)
    }

    private fun scoreBowlHit(
        state: MatchState,
        board: PlayerBoardState,
        handAfterLighter: List<SmokeOffCard>,
        lighter: SeshCard?,
        isEmergencySpark: Boolean = false
    ): MatchState {
        val flower = board.flowerPiece.packedFlower ?: return state
        val piece = board.flowerPiece.pieceCard ?: return state
        val (preview, updatedHotbox) = SmokeOffScoring.computeBowlHit(
            state = state,
            board = board,
            lighter = lighter,
            isEmergencySpark = isEmergencySpark
        ) ?: return state

        val awarded = preview.totalPoints
        val curseNote = if (board.flowerPiece.deadWeedCursed) " (Dead Weed -50%!)" else ""
        val sparkNote = if (isEmergencySpark) " via Emergency Spark" else ""
        val detail = "${board.displayName} ripped ${flower.name} out of ${piece.name}$sparkNote for +$awarded pts$curseNote!"

        val usedAdditions = listOfNotNull(flower, lighter)
        val updatedBoard = board.copy(
            score = board.score + awarded,
            hand = handAfterLighter,
            usedPile = board.usedPile + usedAdditions,
            flowerPiece = board.flowerPiece.copy(
                packedFlower = null,
                prepTurnsRemaining = 0,
                deadWeedCursed = false
            )
        )
        return checkVictory(
            updateBoard(state.copy(hotbox = updatedHotbox), updatedBoard)
                .copy(
                    statusBanner = detail,
                    totalHitsTaken = state.totalHitsTaken + 1,
                    actionTakenThisTurn = true
                )
                .withEvent(board.slot, if (isEmergencySpark) "EMERGENCY RIP!" else "BOWL RIPPED!", detail, card = flower, pointsAwarded = awarded)
                .appendLog(board.displayName, detail)
        )
    }

    fun takeJointHit(state: MatchState): MatchState {
        if (!canAct(state)) return state
        val board = state.activeBoard
        val j = board.joint
        if (!j.isLit || j.hitTakenThisTurn || j.litTurnsRemaining <= 0) return state
        val flower = j.flowerCard ?: return state

        val (preview, updatedHotbox) = SmokeOffScoring.computeJointHit(
            state = state,
            board = board
        ) ?: return state
        val awarded = preview.totalPoints
        val curseNote = if (j.deadWeedCursed) " (Dead Weed -50%!)" else ""
        val detail = "${board.displayName} hit their ${flower.name} Joint (${j.litTurnsRemaining}t left) for +$awarded pts$curseNote!"

        val updatedBoard = board.copy(
            score = board.score + awarded,
            joint = j.copy(
                hitTakenThisTurn = true,
                deadWeedCursed = false,
                lighterBonusPoints = 0
            )
        )
        return checkVictory(
            updateBoard(state.copy(hotbox = updatedHotbox), updatedBoard)
                .copy(
                    statusBanner = detail,
                    totalHitsTaken = state.totalHitsTaken + 1,
                    actionTakenThisTurn = true
                )
                .withEvent(board.slot, "JOINT HIT!", detail, card = flower, pointsAwarded = awarded)
                .appendLog(board.displayName, detail)
        )
    }

    fun takeDabHit(state: MatchState): MatchState {
        if (!canAct(state)) return state
        val board = state.activeBoard
        val dabZone = board.dabZone
        if (!dabZone.isHeatedReady) return state

        val rigOrNectar = dabZone.rigOrNectarCard ?: return state
        val torch = dabZone.activeTorchCard
        val torchDepleted = !dabZone.emergencyHeated && torch != null && dabZone.torchUsesRemaining <= 0

        val (preview, updatedHotbox) = SmokeOffScoring.computeDabHit(state, board) ?: return state
        val awarded = preview.totalPoints

        return when {
            rigOrNectar.supplyKind == SupplyKind.NECTAR_COLLECTOR -> {
                val strain = dabZone.dabToolStrain ?: return state
                val updatedBoard = board.copy(
                    score = board.score + awarded,
                    usedPile = board.usedPile + strain,
                    dabZone = dabZone.copy(
                        dabToolStrain = null,
                        butaneBonusPoints = 0,
                        heatTurnsRemaining = 0,
                        isHeatedReady = false,
                        emergencyHeated = false,
                        torchNeedsRefill = torchDepleted
                    )
                )
                val msg = "${board.displayName} dabbed ${strain.name} via Nectar Collector (0.75x) for +$awarded pts!"
                checkVictory(
                    updateBoard(state.copy(hotbox = updatedHotbox), updatedBoard)
                        .copy(
                            statusBanner = msg,
                            totalHitsTaken = state.totalHitsTaken + 1,
                            actionTakenThisTurn = true
                        )
                        .withEvent(board.slot, "NECTAR DAB!", msg, card = strain, pointsAwarded = awarded)
                        .appendLog(board.displayName, msg)
                )
            }

            dabZone.attachmentCard?.supplyKind == SupplyKind.BANGER -> {
                val strain = dabZone.bangerLoadedDab ?: return state
                val updatedBoard = board.copy(
                    score = board.score + awarded,
                    usedPile = board.usedPile + strain,
                    dabZone = dabZone.copy(
                        bangerLoadedDab = null,
                        butaneBonusPoints = 0,
                        heatTurnsRemaining = 0,
                        isHeatedReady = false,
                        emergencyHeated = false,
                        torchNeedsRefill = torchDepleted
                    )
                )
                val msg = "${board.displayName} took 3-turn Banger dab (1.50x) of ${strain.name} for +$awarded pts!"
                checkVictory(
                    updateBoard(state.copy(hotbox = updatedHotbox), updatedBoard)
                        .copy(
                            statusBanner = msg,
                            totalHitsTaken = state.totalHitsTaken + 1,
                            actionTakenThisTurn = true
                        )
                        .withEvent(board.slot, "BANGER DAB!", msg, card = strain, pointsAwarded = awarded)
                        .appendLog(board.displayName, msg)
                )
            }

            dabZone.attachmentCard?.supplyKind == SupplyKind.TERP_SLURPER -> {
                val strain = dabZone.dabToolStrain ?: return state
                val updatedBoard = board.copy(
                    score = board.score + awarded,
                    usedPile = board.usedPile + strain,
                    dabZone = dabZone.copy(
                        dabToolStrain = null,
                        butaneBonusPoints = 0,
                        heatTurnsRemaining = 0,
                        isHeatedReady = false,
                        emergencyHeated = false,
                        torchNeedsRefill = torchDepleted
                    )
                )
                val msg = "${board.displayName} dropped ${strain.name} into 3-turn Terp Slurper (1.75x) for +$awarded pts!"
                checkVictory(
                    updateBoard(state.copy(hotbox = updatedHotbox), updatedBoard)
                        .copy(
                            statusBanner = msg,
                            totalHitsTaken = state.totalHitsTaken + 1,
                            actionTakenThisTurn = true
                        )
                        .withEvent(board.slot, "SLURPER DAB!", msg, card = strain, pointsAwarded = awarded)
                        .appendLog(board.displayName, msg)
                )
            }

            else -> state
        }
    }

    // === ENVIRONMENTS ===

    private fun playEnvironmentCard(
        state: MatchState,
        board: PlayerBoardState,
        handIndex: Int,
        card: SeshCard
    ): MatchState {
        val scope = card.environmentScope ?: return state
        val newHand = board.hand.toMutableList().apply { removeAt(handIndex) }
        var nextState = updateBoard(state, board.copy(hand = newHand))

        when (scope) {
            EnvironmentScope.BOTH_PLAYERS -> {
                // Destroys all existing single-player & shared environments
                nextState = discardEnvToOwner(nextState, nextState.hotbox.sharedEnvironment)
                nextState = discardEnvToOwner(nextState, nextState.hotbox.player1Environment)
                nextState = discardEnvToOwner(nextState, nextState.hotbox.player2Environment)

                nextState = nextState.copy(
                    hotbox = HotboxState(
                        sharedEnvironment = ActiveEnvironment(card = card, owner = board.slot)
                    )
                )
                val msg = "${board.displayName} moved the sesh to ${card.name} (Shared)! Single-player hotboxes cleared."
                return nextState.copy(statusBanner = msg)
                    .withEvent(board.slot, "HOTBOX SET", msg, card = card)
                    .appendLog(board.displayName, msg)
            }

            EnvironmentScope.SINGLE_PLAYER -> {
                // Overrides any active Both-Player environment OR replaces only this player's Single-Player environment
                nextState = discardEnvToOwner(nextState, nextState.hotbox.sharedEnvironment)
                val currentOwn = if (board.slot == PlayerSlot.PLAYER_1) {
                    nextState.hotbox.player1Environment
                } else {
                    nextState.hotbox.player2Environment
                }
                nextState = discardEnvToOwner(nextState, currentOwn)

                val newEnv = ActiveEnvironment(card = card, owner = board.slot)
                val updatedHotbox = if (board.slot == PlayerSlot.PLAYER_1) {
                    nextState.hotbox.copy(sharedEnvironment = null, player1Environment = newEnv)
                } else {
                    nextState.hotbox.copy(sharedEnvironment = null, player2Environment = newEnv)
                }
                val msg = "${board.displayName} hotboxed ${card.name} (Self-Only)!"
                return nextState.copy(hotbox = updatedHotbox, statusBanner = msg)
                    .withEvent(board.slot, "SOLO HOTBOX", msg, card = card)
                    .appendLog(board.displayName, msg)
            }
        }
    }

    private fun discardEnvToOwner(state: MatchState, env: ActiveEnvironment?): MatchState {
        if (env == null) return state
        val ownerBoard = state.boardFor(env.owner)
        return updateBoard(state, ownerBoard.copy(usedPile = ownerBoard.usedPile + env.card))
    }

    // === DEFENSIVE ACCESSORIES ===

    private fun playAccessoryCard(
        state: MatchState,
        board: PlayerBoardState,
        handIndex: Int,
        card: SeshCard
    ): MatchState {
        val acc = card.accessoryKind ?: return state
        val newHand = board.hand.toMutableList().apply { removeAt(handIndex) }

        return if (acc == AccessoryKind.WIND_SHIELD) {
            if (board.joint.papersCard == null || board.joint.hasWindShield) return state
            val updated = board.copy(
                hand = newHand,
                usedPile = board.usedPile + card,
                joint = board.joint.copy(hasWindShield = true)
            )
            val suffix = if (board.joint.isLit) "while burning!" else "before lighting!"
            val msg = "${board.displayName} equipped Wind Shield onto their Joint $suffix"
            updateBoard(state, updated).copy(statusBanner = msg)
                .withEvent(board.slot, "SHIELD EQUIPPED", msg, card = card)
                .appendLog(board.displayName, msg)
        } else {
            if (acc in board.equippedAccessories) return state
            val updated = board.copy(
                hand = newHand,
                usedPile = board.usedPile + card,
                equippedAccessories = board.equippedAccessories + acc
            )
            val msg = "${board.displayName} equipped ${card.name} in Center Field!"
            updateBoard(state, updated).copy(statusBanner = msg)
                .withEvent(board.slot, "DEFENSE EQUIPPED", msg, card = card)
                .appendLog(board.displayName, msg)
        }
    }

    // === OFFENSIVE EFFECT CARDS ===

    private fun playEffectCard(
        state: MatchState,
        board: PlayerBoardState,
        handIndex: Int,
        card: SeshCard,
        breakGlassTarget: String?
    ): MatchState {
        val eff = card.effectKind ?: return state
        val oppSlot = state.opponentOf(board.slot)
        val opp = state.boardFor(oppSlot)
        val newHand = board.hand.toMutableList().apply { removeAt(handIndex) }

        return when (eff) {
            EffectKind.BREAK_GLASS -> {
                val targetKey = pickBreakableGlassTarget(opp, breakGlassTarget) ?: return state
                val updatedActor = board.copy(hand = newHand, usedPile = board.usedPile + card)

                if (AccessoryKind.SILICONE_BUMPER in opp.equippedAccessories) {
                    val defBonus = SmokeOffScoring.DEFENSE_COUNTERPLAY_BONUS
                    val updatedOpp = opp.copy(
                        score = opp.score + defBonus,
                        equippedAccessories = opp.equippedAccessories - AccessoryKind.SILICONE_BUMPER
                    )
                    val msg = "${board.displayName} played Break Glass, but ${opp.displayName}'s Silicone Bumper saved it (+$defBonus DEF bonus)!"
                    updateBoard(updateBoard(state, updatedActor), updatedOpp)
                        .copy(statusBanner = msg, actionTakenThisTurn = true)
                        .withEvent(
                            actor = board.slot,
                            headline = "BLOCKED +$defBonus!",
                            subtitle = msg,
                            card = card,
                            isDisruption = true,
                            bumperBlockedActor = oppSlot
                        )
                        .appendLog(board.displayName, msg)
                } else {
                    val (updatedOpp, brokenName) = destroyGlassTarget(opp, targetKey)
                    val msg = "${board.displayName} shattered ${opp.displayName}'s $brokenName!"
                    checkVictory(
                        updateBoard(updateBoard(state, updatedActor), updatedOpp)
                            .copy(statusBanner = msg, actionTakenThisTurn = true)
                            .withEvent(
                                actor = board.slot,
                                headline = "GLASS SHATTERED!",
                                subtitle = msg,
                                card = card,
                                isDisruption = true,
                                brokenActor = oppSlot,
                                brokenZoneKey = targetKey
                            )
                            .appendLog(board.displayName, msg)
                    )
                }
            }

            EffectKind.TABLE_DAB_HAZARD -> {
                val exposedDab = opp.dabZone.dabToolStrain ?: return state
                val updatedActor = board.copy(hand = newHand, usedPile = board.usedPile + card)
                if (AccessoryKind.CARB_CAP in opp.equippedAccessories) {
                    val defBonus = SmokeOffScoring.DEFENSE_COUNTERPLAY_BONUS
                    val updatedOpp = opp.copy(
                        score = opp.score + defBonus,
                        equippedAccessories = opp.equippedAccessories - AccessoryKind.CARB_CAP
                    )
                    val msg = "${board.displayName} triggered Table Dab Hazard, but ${opp.displayName}'s Carb Cap blocked it (+$defBonus DEF bonus)!"
                    updateBoard(updateBoard(state, updatedActor), updatedOpp)
                        .copy(statusBanner = msg, actionTakenThisTurn = true)
                        .withEvent(board.slot, "BLOCKED +$defBonus!", msg, card = card, isDisruption = true)
                        .appendLog(board.displayName, msg)
                } else {
                    val updatedOpp = opp.copy(
                        usedPile = opp.usedPile + exposedDab,
                        dabZone = opp.dabZone.copy(dabToolStrain = null)
                    )
                    val msg = "${board.displayName} knocked ${opp.displayName}'s exposed ${exposedDab.name} onto the floor!"
                    checkVictory(
                        updateBoard(updateBoard(state, updatedActor), updatedOpp)
                            .copy(statusBanner = msg, actionTakenThisTurn = true)
                            .withEvent(board.slot, "DAB LOST!", msg, card = card, isDisruption = true)
                            .appendLog(board.displayName, msg)
                    )
                }
            }

            EffectKind.PUT_OUT_JOINT -> {
                if (!opp.joint.isLit) return state
                val updatedActor = board.copy(hand = newHand, usedPile = board.usedPile + card)
                val protected = opp.joint.hasWindShield || SmokeOffScoring.hasBackyardHammock(state.hotbox, oppSlot)
                if (protected) {
                    val msg = "${board.displayName} blew wind at ${opp.displayName}'s Joint, but Wind Protection held strong!"
                    updateBoard(state, updatedActor)
                        .copy(statusBanner = msg, actionTakenThisTurn = true)
                        .withEvent(
                            actor = board.slot,
                            headline = "WIND BLOCKED!",
                            subtitle = msg,
                            card = card,
                            isDisruption = true,
                            windBlockedActor = oppSlot
                        )
                        .appendLog(board.displayName, msg)
                } else {
                    val discarded = listOfNotNull(opp.joint.papersCard, opp.joint.flowerCard)
                    val updatedOpp = opp.copy(
                        usedPile = opp.usedPile + discarded,
                        joint = JointState()
                    )
                    val msg = "${board.displayName} extinguished ${opp.displayName}'s lit Joint!"
                    checkVictory(
                        updateBoard(updateBoard(state, updatedActor), updatedOpp)
                            .copy(statusBanner = msg, actionTakenThisTurn = true)
                            .withEvent(
                                actor = board.slot,
                                headline = "JOINT BLOWN OUT!",
                                subtitle = msg,
                                card = card,
                                isDisruption = true,
                                extinguishedActor = oppSlot
                            )
                            .appendLog(board.displayName, msg)
                    )
                }
            }

            EffectKind.DEAD_WEED -> {
                val hasTargetFlower = opp.flowerPiece.packedFlower != null ||
                    opp.joint.flowerCard != null ||
                    opp.grinder.flowerCard != null
                if (!hasTargetFlower) return state

                val updatedActor = board.copy(hand = newHand, usedPile = board.usedPile + card)
                if (AccessoryKind.MOISTURE_PACK in opp.equippedAccessories) {
                    val defBonus = SmokeOffScoring.DEFENSE_COUNTERPLAY_BONUS
                    val updatedOpp = opp.copy(
                        score = opp.score + defBonus,
                        equippedAccessories = opp.equippedAccessories - AccessoryKind.MOISTURE_PACK
                    )
                    val msg = "${board.displayName} played Dead Weed, but ${opp.displayName}'s Moisture Pack saved the flower (+$defBonus DEF bonus)!"
                    updateBoard(updateBoard(state, updatedActor), updatedOpp)
                        .copy(statusBanner = msg, actionTakenThisTurn = true)
                        .withEvent(board.slot, "BLOCKED +$defBonus!", msg, card = card, isDisruption = true)
                        .appendLog(board.displayName, msg)
                } else {
                    val updatedOpp = when {
                        opp.flowerPiece.packedFlower != null -> opp.copy(
                            flowerPiece = opp.flowerPiece.copy(deadWeedCursed = true)
                        )
                        opp.joint.flowerCard != null -> opp.copy(
                            joint = opp.joint.copy(deadWeedCursed = true)
                        )
                        else -> opp.copy(
                            grinder = opp.grinder.copy(deadWeedCursed = true)
                        )
                    }
                    val msg = "${board.displayName} hit ${opp.displayName}'s flower with Dead Weed (-50% pts next hit)!"
                    updateBoard(updateBoard(state, updatedActor), updatedOpp)
                        .copy(statusBanner = msg, actionTakenThisTurn = true)
                        .withEvent(board.slot, "DEAD WEED (-50%)!", msg, card = card, isDisruption = true)
                        .appendLog(board.displayName, msg)
                }
            }

            EffectKind.FORGOT_REFILL_TORCH -> {
                if (opp.dabZone.heatTurnsRemaining <= 0 && !opp.dabZone.isHeatedReady) return state
                val updatedActor = board.copy(hand = newHand, usedPile = board.usedPile + card)
                val nextFuel = (opp.dabZone.torchUsesRemaining - 2).coerceAtLeast(0)
                val needsRefillNow = opp.dabZone.activeTorchCard != null && nextFuel == 0
                val updatedOpp = opp.copy(
                    dabZone = opp.dabZone.copy(
                        heatTurnsRemaining = 0,
                        isHeatedReady = false,
                        emergencyHeated = false,
                        torchUsesRemaining = nextFuel,
                        torchRefillTurnsRemaining = 0,
                        butaneBonusPoints = 0,
                        torchNeedsRefill = needsRefillNow
                    )
                )
                val fuelSummary = if (needsRefillNow) {
                    "Torch empty (0/${opp.dabZone.torchMaxUses}, needs Butane)!"
                } else {
                    "Torch cooled & drained 2 fuel (${nextFuel}/${opp.dabZone.torchMaxUses} left)!"
                }
                val msg = "${board.displayName}: Forgot to Refill Torch! ${opp.displayName}'s $fuelSummary"
                updateBoard(updateBoard(state, updatedActor), updatedOpp)
                    .copy(statusBanner = msg, actionTakenThisTurn = true)
                    .withEvent(board.slot, "HEAT INTERRUPTED!", msg, card = card, isDisruption = true)
                    .appendLog(board.displayName, msg)
            }
        }
    }

    fun getBreakableGlassTargets(opp: PlayerBoardState): List<Pair<String, String>> {
        val list = mutableListOf<Pair<String, String>>()
        val fp = opp.flowerPiece.pieceCard
        if (fp != null && fp.rarity != SeshRarity.HEADY) {
            list += "FLOWER_PIECE" to fp.name
        }
        val rig = opp.dabZone.rigOrNectarCard
        if (rig != null && rig.rarity != SeshRarity.HEADY) {
            list += "RIG_OR_NECTAR" to rig.name
        }
        val att = opp.dabZone.attachmentCard
        if (att != null && att.rarity != SeshRarity.HEADY) {
            list += "ATTACHMENT" to att.name
        }
        return list
    }

    private fun pickBreakableGlassTarget(opp: PlayerBoardState, requested: String?): String? {
        val options = getBreakableGlassTargets(opp)
        if (options.isEmpty()) return null
        if (requested != null && options.any { it.first == requested }) return requested
        // Priority: attachment with loaded dab -> rig -> flower piece
        return if (opp.dabZone.bangerLoadedDab != null && options.any { it.first == "ATTACHMENT" }) {
            "ATTACHMENT"
        } else {
            options.first().first
        }
    }

    private fun destroyGlassTarget(opp: PlayerBoardState, targetKey: String): Pair<PlayerBoardState, String> {
        return when (targetKey) {
            "FLOWER_PIECE" -> {
                val piece = opp.flowerPiece.pieceCard
                val discarded = listOfNotNull(piece, opp.flowerPiece.packedFlower)
                opp.copy(
                    usedPile = opp.usedPile + discarded,
                    flowerPiece = FlowerPieceState()
                ) to (piece?.name ?: "Flower Piece")
            }
            "RIG_OR_NECTAR" -> {
                val rig = opp.dabZone.rigOrNectarCard
                val discarded = listOfNotNull(
                    rig,
                    opp.dabZone.attachmentCard,
                    opp.dabZone.bangerLoadedDab
                )
                val suffix = if (opp.dabZone.bangerLoadedDab != null) " (+ loaded dab!)" else ""
                opp.copy(
                    usedPile = opp.usedPile + discarded,
                    dabZone = opp.dabZone.copy(
                        rigOrNectarCard = null,
                        attachmentCard = null,
                        bangerLoadedDab = null,
                        heatTurnsRemaining = 0,
                        isHeatedReady = false
                    )
                ) to ((rig?.name ?: "Rig") + suffix)
            }
            else -> {
                val att = opp.dabZone.attachmentCard
                val discarded = listOfNotNull(att, opp.dabZone.bangerLoadedDab)
                val suffix = if (opp.dabZone.bangerLoadedDab != null) " (+ loaded ${opp.dabZone.bangerLoadedDab.name}!)" else ""
                opp.copy(
                    usedPile = opp.usedPile + discarded,
                    dabZone = opp.dabZone.copy(
                        attachmentCard = null,
                        bangerLoadedDab = null,
                        heatTurnsRemaining = 0,
                        isHeatedReady = false
                    )
                ) to ((att?.name ?: "Quartz") + suffix)
            }
        }
    }

    // === END TURN & START-OF-TURN TIMERS ===

    fun endTurn(state: MatchState): MatchState {
        if (!canAct(state)) return state
        val endingBoard = state.activeBoard
        val events = mutableListOf<String>()

        // 1. Clean up missed completion-turn dabs (torch remains equipped on board with remaining uses)
        var updatedEnding = endingBoard
        if (updatedEnding.dabZone.isHeatedReady) {
            val d = updatedEnding.dabZone
            updatedEnding = updatedEnding.copy(
                dabZone = d.copy(
                    isHeatedReady = false,
                    heatTurnsRemaining = 0,
                    butaneBonusPoints = 0,
                    emergencyHeated = false,
                    torchNeedsRefill = d.activeTorchCard != null && d.torchUsesRemaining <= 0
                )
            )
            events += "${endingBoard.displayName} missed the dab window — piece cooled down!"
        }

        // 2. Lit Joint burns down at end of turn
        if (updatedEnding.joint.isLit) {
            val remaining = updatedEnding.joint.litTurnsRemaining - 1
            if (remaining <= 0) {
                val roach = listOfNotNull(updatedEnding.joint.papersCard, updatedEnding.joint.flowerCard)
                updatedEnding = updatedEnding.copy(
                    usedPile = updatedEnding.usedPile + roach,
                    joint = JointState()
                )
                events += "${endingBoard.displayName}'s Joint finished burning."
            } else {
                updatedEnding = updatedEnding.copy(
                    joint = updatedEnding.joint.copy(
                        litTurnsRemaining = remaining,
                        hitTakenThisTurn = false
                    )
                )
            }
        }

        var nextState = updateBoard(state, updatedEnding)

        val nextEmptyPasses = if (state.actionTakenThisTurn) 0 else state.consecutiveEmptyPasses + 1
        val bothDecksCompletelyEmpty = nextState.player1.stashDeck.isEmpty() &&
            nextState.player2.stashDeck.isEmpty() &&
            nextState.player1.seshDeck.isEmpty() &&
            nextState.player2.seshDeck.isEmpty()
        val anyScoringPathLeft = hasAnyPlayableScoringPath(nextState.player1) ||
            hasAnyPlayableScoringPath(nextState.player2)

        // End game cleanly when both players run out of Stash OR hit a true deadlock with no scoring plays left
        if (areBothPlayersOutOfStash(nextState)) {
            return finalizeByScore(nextState, reason = "STASH_COMPLETE")
        }
        if (nextEmptyPasses >= 4 && (bothDecksCompletelyEmpty || !anyScoringPathLeft)) {
            return finalizeByScore(nextState, reason = "DEADLOCK")
        }

        // Advance turn / round
        val nextSlot = state.opponentOf(state.activePlayer)
        val nextTurn = state.turnNumber + 1
        val nextRound = if (nextSlot == state.firstPlayer) state.roundNumber + 1 else state.roundNumber

        // 3. Tick Start-of-Turn timers for incoming player
        var incoming = nextState.boardFor(nextSlot)
        if (incoming.grinder.turnsRemaining > 0) {
            val nextGrind = incoming.grinder.turnsRemaining - 1
            incoming = incoming.copy(grinder = incoming.grinder.copy(turnsRemaining = nextGrind))
            if (nextGrind == 0) events += "${incoming.displayName}'s flower finished grinding!"
        }
        if (incoming.flowerPiece.prepTurnsRemaining > 0) {
            val nextPrep = incoming.flowerPiece.prepTurnsRemaining - 1
            incoming = incoming.copy(flowerPiece = incoming.flowerPiece.copy(prepTurnsRemaining = nextPrep))
            if (nextPrep == 0) events += "${incoming.displayName}'s bowl is packed & ready to light!"
        }
        if (incoming.joint.rollTurnsRemaining > 0) {
            val nextRoll = incoming.joint.rollTurnsRemaining - 1
            incoming = incoming.copy(joint = incoming.joint.copy(rollTurnsRemaining = nextRoll))
            if (nextRoll == 0) events += "${incoming.displayName}'s Joint is rolled & ready to light!"
        }
        if (incoming.dabZone.heatTurnsRemaining > 0) {
            val nextHeat = incoming.dabZone.heatTurnsRemaining - 1
            val readyNow = nextHeat == 0
            incoming = incoming.copy(
                dabZone = incoming.dabZone.copy(
                    heatTurnsRemaining = nextHeat,
                    isHeatedReady = readyNow
                )
            )
            if (readyNow) events += "${incoming.displayName}'s dab piece is HOT — take your dab this turn!"
        }
        if (incoming.dabZone.torchRefillTurnsRemaining > 0) {
            val nextRefill = incoming.dabZone.torchRefillTurnsRemaining - 1
            val refilledNow = nextRefill == 0
            val restoredFuel = if (refilledNow) {
                incoming.dabZone.activeTorchCard?.torchMaxUses() ?: incoming.dabZone.torchMaxUses
            } else {
                incoming.dabZone.torchUsesRemaining
            }
            incoming = incoming.copy(
                dabZone = incoming.dabZone.copy(
                    torchRefillTurnsRemaining = nextRefill,
                    torchUsesRemaining = restoredFuel,
                    torchNeedsRefill = if (refilledNow) false else incoming.dabZone.torchNeedsRefill
                )
            )
            if (refilledNow) {
                events += "${incoming.displayName}'s Torch is refilled ($restoredFuel/$restoredFuel fuel)!"
            }
        }

        nextState = updateBoard(nextState, incoming)

        val bothDecksEmpty = incoming.stashDeck.isEmpty() && incoming.seshDeck.isEmpty()
        // Turn 1 Draw Rule: Player going second CAN draw on Turn 1; only first player Turn 1 skipped
        val needsMandatoryDraw = !bothDecksEmpty

        val summaryNote = if (events.isNotEmpty()) events.joinToString(" ") else "${incoming.displayName}'s turn."
        val handoffNeeded = state.mode == GameMode.PASS_AND_PLAY

        nextState = nextState.copy(
            activePlayer = nextSlot,
            turnNumber = nextTurn,
            roundNumber = nextRound,
            consecutiveEmptyPasses = nextEmptyPasses,
            actionTakenThisTurn = false,
            usedEmergencySparkThisTurn = false,
            usedSeshCycleThisTurn = false,
            hasDrawnThisTurn = !needsMandatoryDraw,
            awaitingPassHandoff = handoffNeeded,
            statusBanner = if (needsMandatoryDraw) {
                "${incoming.displayName}: Draw from Stash or Sesh Deck first!"
            } else {
                summaryNote
            }
        )
        events.forEach { msg -> nextState = nextState.appendLog("Turn $nextTurn", msg) }
        return nextState
    }

    private fun hasAnyPlayableScoringPath(board: PlayerBoardState): Boolean {
        if (remainingStashCount(board) == 0) return false
        val allAvailableSesh = board.hand.filterIsInstance<SeshCard>() + board.seshDeck
        val hasFlowerStash = board.grinder.flowerCard != null ||
            board.flowerPiece.packedFlower != null ||
            board.joint.flowerCard != null ||
            board.stashDeck.any { it.strainKind == StrainKind.FLOWER } ||
            board.hand.any { (it as? StashCard)?.strainKind == StrainKind.FLOWER }
        val hasFlowerOutlet = board.flowerPiece.pieceCard != null ||
            board.joint.papersCard != null ||
            allAvailableSesh.any {
                it.supplyKind == SupplyKind.BONG ||
                    it.supplyKind == SupplyKind.HAND_PIPE ||
                    it.supplyKind == SupplyKind.PAPERS
            }
        if (hasFlowerStash && hasFlowerOutlet) return true

        val hasConcStash = board.dabZone.dabToolStrain != null ||
            board.dabZone.bangerLoadedDab != null ||
            board.stashDeck.any { it.strainKind == StrainKind.CONCENTRATE } ||
            board.hand.any { (it as? StashCard)?.strainKind == StrainKind.CONCENTRATE }
        val hasDabOutlet = board.dabZone.rigOrNectarCard != null ||
            allAvailableSesh.any {
                it.supplyKind == SupplyKind.RIG || it.supplyKind == SupplyKind.NECTAR_COLLECTOR
            }
        return hasConcStash && hasDabOutlet
    }

    fun remainingStashCount(board: PlayerBoardState): Int {
        var count = board.stashDeck.size + board.hand.count { it is StashCard }
        if (board.grinder.flowerCard != null) count++
        if (board.flowerPiece.packedFlower != null) count++
        if (board.joint.flowerCard != null) count++
        if (board.dabZone.dabToolStrain != null) count++
        if (board.dabZone.bangerLoadedDab != null) count++
        return count
    }

    private fun areBothPlayersOutOfStash(state: MatchState): Boolean =
        remainingStashCount(state.player1) == 0 && remainingStashCount(state.player2) == 0

    private fun checkVictory(state: MatchState): MatchState {
        if (state.isMatchOver) return state
        if (!areBothPlayersOutOfStash(state)) return state
        return finalizeByScore(state, reason = "STASH_COMPLETE")
    }

    fun skipExpiredTurn(state: MatchState): MatchState {
        if (state.isMatchOver) return state
        val activeName = state.activeBoard.displayName
        val prepped = if (!state.hasDrawnThisTurn) {
            state.copy(
                hasDrawnThisTurn = true,
                statusBanner = "$activeName timed out — Turn skipped!"
            ).appendLog(activeName, "Turn timer expired (missed draw) — turn skipped!")
        } else {
            state.appendLog(activeName, "Turn timer expired — turn skipped!")
        }
        return endTurn(prepped).copy(
            statusBanner = "$activeName's turn timer expired — skipped!"
        )
    }

    fun resolveForfeit(
        state: MatchState,
        forfeitingSlot: PlayerSlot,
        reason: String = "FORFEIT"
    ): MatchState {
        if (state.isMatchOver) return state
        val winnerSlot = state.opponentOf(forfeitingSlot)
        val loserName = state.boardFor(forfeitingSlot).displayName
        val winnerName = state.boardFor(winnerSlot).displayName
        val msg = if (reason == "DISCONNECT_FORFEIT") {
            "$loserName disconnected past grace window. $winnerName wins by Auto-Forfeit!"
        } else {
            "$loserName forfeited the match. $winnerName wins!"
        }
        return state.copy(
            isMatchOver = true,
            winner = winnerSlot,
            isTie = false,
            finishReason = reason,
            awaitingPassHandoff = false,
            statusBanner = msg
        ).appendLog("Match End", msg)
    }

    private fun finalizeByScore(state: MatchState, reason: String = "STASH_COMPLETE"): MatchState {
        val p1 = state.player1.score
        val p2 = state.player2.score
        val prefix = if (reason == "DEADLOCK") "Deadlock resolved!" else "All Stash smoked!"
        val (winner, isTie, msg) = when {
            p1 > p2 -> Triple(PlayerSlot.PLAYER_1, false, "$prefix ${state.player1.displayName} wins ($p1 - $p2)!")
            p2 > p1 -> Triple(PlayerSlot.PLAYER_2, false, "$prefix ${state.player2.displayName} wins ($p2 - $p1)!")
            else -> Triple(null, true, "$prefix Tie at $p1 - $p2!")
        }
        return state.copy(
            isMatchOver = true,
            winner = winner,
            isTie = isTie,
            finishReason = reason,
            awaitingPassHandoff = false,
            statusBanner = msg
        ).appendLog("Match End", msg)
    }

    private fun updateBoard(state: MatchState, updated: PlayerBoardState): MatchState =
        if (updated.slot == PlayerSlot.PLAYER_1) {
            state.copy(player1 = updated, actionTakenThisTurn = true)
        } else {
            state.copy(player2 = updated, actionTakenThisTurn = true)
        }

    private fun MatchState.withEvent(
        actor: PlayerSlot,
        headline: String,
        subtitle: String,
        card: SmokeOffCard? = null,
        pointsAwarded: Int = 0,
        isDraw: Boolean = false,
        isDisruption: Boolean = false,
        brokenActor: PlayerSlot? = null,
        brokenZoneKey: String? = null,
        extinguishedActor: PlayerSlot? = null,
        windBlockedActor: PlayerSlot? = null,
        bumperBlockedActor: PlayerSlot? = null
    ): MatchState {
        val nextNonce = (lastEvent?.nonce ?: 0L) + 1L
        return copy(
            lastEvent = MatchEventVisual(
                nonce = nextNonce,
                actor = actor,
                headline = headline,
                subtitle = subtitle,
                card = card,
                pointsAwarded = pointsAwarded,
                isDraw = isDraw,
                isDisruption = isDisruption,
                brokenActor = brokenActor,
                brokenZoneKey = brokenZoneKey,
                extinguishedActor = extinguishedActor,
                windBlockedActor = windBlockedActor,
                bumperBlockedActor = bumperBlockedActor
            )
        )
    }

    private fun MatchState.appendLog(actor: String, msg: String): MatchState {
        val nextId = (logs.lastOrNull()?.id ?: 0) + 1
        return copy(logs = (logs + MatchLogEntry(nextId, turnNumber, actor, msg)).takeLast(60))
    }
}
