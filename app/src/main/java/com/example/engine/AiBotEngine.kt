package com.example.engine

import com.example.model.AccessoryKind
import com.example.model.DeckPile
import com.example.model.EffectKind
import com.example.model.EnvironmentKind
import com.example.model.EnvironmentScope
import com.example.model.SeshCard
import com.example.model.SeshCategory
import com.example.model.StashCard
import com.example.model.StrainKind
import com.example.model.SupplyKind

object AiBotEngine {

    private val setupKinds = setOf(
        SupplyKind.BONG,
        SupplyKind.HAND_PIPE,
        SupplyKind.PAPERS,
        SupplyKind.RIG,
        SupplyKind.NECTAR_COLLECTOR
    )

    private val ignitionKinds = setOf(SupplyKind.LIGHTER, SupplyKind.TORCH)

    fun takeNextBotStep(state: MatchState): MatchState {
        if (state.isMatchOver || !state.activeBoard.isAiBot) return state
        val diff = state.aiDifficulty

        // 0. Connoisseur Round-1 Mulligan check if opening hand lacks Setup or Ignition
        if (diff == AiDifficulty.CONNOISSEUR && SmokeOffEngine.canMulligan(state)) {
            val bot = state.activeBoard
            val hasSetup = bot.hand.any { (it as? SeshCard)?.supplyKind in setupKinds }
            val hasIgnition = bot.hand.any { (it as? SeshCard)?.supplyKind in ignitionKinds }
            if (!hasSetup || !hasIgnition) {
                return SmokeOffEngine.mulliganHand(state)
            }
        }

        // 1. Mandatory start-of-turn draw
        if (!state.hasDrawnThisTurn) {
            return drawSmartCard(state, diff)
        }

        val bot = state.activeBoard
        val opp = state.inactiveBoard

        // 2. Claim ready scores immediately!
        if (bot.joint.isLit && !bot.joint.hitTakenThisTurn) {
            return SmokeOffEngine.takeJointHit(state)
        }
        if (bot.dabZone.isHeatedReady) {
            val preview = SmokeOffScoring.previewBoardHit(state, bot.slot, "DAB")
            if (preview != null) {
                return SmokeOffEngine.takeDabHit(state)
            }
        }

        // 3. Refill empty or low torch with Butane (1-turn refill)
        if (bot.dabZone.canRefillWithButane && (bot.dabZone.torchNeedsRefill || bot.dabZone.torchUsesRemaining == 0)) {
            val butaneIdx = bot.hand.indexOfFirst { (it as? SeshCard)?.supplyKind == SupplyKind.BUTANE }
            if (butaneIdx >= 0) return SmokeOffEngine.playSeshCard(state, butaneIdx)
        }

        // 4. Offensive Effect cards scaled cleanly by difficulty
        playEffectStep(state, bot, opp, diff)?.let { return it }

        // 5. Light ready Bowl or Joint (EV-prioritized on Connoisseur)
        val lighterIdx = bot.hand.indexOfFirst { (it as? SeshCard)?.supplyKind == SupplyKind.LIGHTER }
        if (lighterIdx >= 0) {
            val jointReady = bot.joint.isRolledReadyToLight
            val bowlReady = bot.flowerPiece.isBowlReady
            if (jointReady || bowlReady) {
                if (jointReady && diff != AiDifficulty.CHILL) {
                    val shieldIdx = bot.hand.indexOfFirst { (it as? SeshCard)?.accessoryKind == AccessoryKind.WIND_SHIELD }
                    if (shieldIdx >= 0 && !bot.joint.hasWindShield) {
                        return SmokeOffEngine.playSeshCard(state, shieldIdx)
                    }
                }
                val pickJoint = when {
                    jointReady && bowlReady && diff == AiDifficulty.CONNOISSEUR -> {
                        val bowlPts = SmokeOffScoring.previewBoardHit(state, bot.slot, "BOWL")?.totalPoints ?: 0
                        val jointHit = SmokeOffScoring.previewBoardHit(state, bot.slot, "JOINT")?.totalPoints ?: 0
                        jointHit * 3 >= bowlPts
                    }
                    jointReady -> true
                    else -> false
                }
                return SmokeOffEngine.playSeshCard(state, lighterIdx, lightTarget = if (pickJoint) "JOINT" else "BOWL")
            }
        }

        // 6. Advance Dab setup (Rig / Nectar / Banger / Slurper / Dab Tool / Load Banger / Torch)
        advanceDabStep(state, bot, diff)?.let { return it }

        // 7. Advance Flower setup (Piece / Grinder / Lay Paper / Load on Paper / Pack Bowl)
        advanceFlowerStep(state, bot, diff)?.let { return it }

        // 8. Play Environment or Defensive Accessories
        playEnvAndDefenseStep(state, bot, diff)?.let { return it }

        // 9. Soft-lock safeguards (Emergency Spark / Sesh Cycle)
        if (!state.usedEmergencySparkThisTurn && SmokeOffEngine.canEmergencySpark(state)) {
            if (SmokeOffEngine.canEmergencySpark(state, "BOWL")) {
                return SmokeOffEngine.triggerEmergencySpark(state, "BOWL")
            }
            if (SmokeOffEngine.canEmergencySpark(state, "JOINT")) {
                return SmokeOffEngine.triggerEmergencySpark(state, "JOINT")
            }
            if (diff != AiDifficulty.CHILL && SmokeOffEngine.canEmergencySpark(state, "DAB")) {
                return SmokeOffEngine.triggerEmergencySpark(state, "DAB")
            }
        }

        if (diff == AiDifficulty.CONNOISSEUR && SmokeOffEngine.canCycleSeshCard(state)) {
            val cycleIdx = findCycleCandidateIndex(bot)
            if (cycleIdx >= 0) {
                return SmokeOffEngine.cycleSeshCard(state, cycleIdx)
            }
        }

        return SmokeOffEngine.endTurn(state)
    }

    private fun drawSmartCard(state: MatchState, diff: AiDifficulty): MatchState {
        val board = state.activeBoard
        val stashInHand = board.hand.count { it is StashCard }
        val chooseStash = when {
            board.stashDeck.isEmpty() -> false
            board.seshDeck.isEmpty() -> true
            diff == AiDifficulty.CHILL -> stashInHand <= 1 && board.grinder.flowerCard == null
            diff == AiDifficulty.CONNOISSEUR -> {
                val hasPendingStash = board.grinder.flowerCard != null ||
                    board.flowerPiece.packedFlower != null ||
                    board.dabZone.dabToolStrain != null ||
                    board.dabZone.bangerLoadedDab != null
                stashInHand == 0 && !hasPendingStash
            }
            else -> stashInHand == 0 && board.grinder.flowerCard == null && board.dabZone.dabToolStrain == null
        }
        return SmokeOffEngine.drawCard(state, if (chooseStash) DeckPile.STASH else DeckPile.SESH)
    }

    private fun playEffectStep(
        state: MatchState,
        bot: PlayerBoardState,
        opp: PlayerBoardState,
        diff: AiDifficulty
    ): MatchState? {
        if (diff == AiDifficulty.CHILL && (state.turnNumber % 3 != 0)) {
            return null
        }
        bot.hand.forEachIndexed { idx, card ->
            val sesh = card as? SeshCard ?: return@forEachIndexed
            if (sesh.category != SeshCategory.EFFECT) return@forEachIndexed
            when (sesh.effectKind) {
                EffectKind.PUT_OUT_JOINT -> if (opp.joint.isLit) {
                    if (diff != AiDifficulty.CONNOISSEUR || !opp.joint.hasWindShield) {
                        return SmokeOffEngine.playSeshCard(state, idx)
                    }
                }
                EffectKind.FORGOT_REFILL_TORCH -> {
                    val timingMatch = if (diff == AiDifficulty.CONNOISSEUR) {
                        opp.dabZone.isHeatedReady || opp.dabZone.heatTurnsRemaining == 1
                    } else {
                        opp.dabZone.heatTurnsRemaining > 0 || opp.dabZone.isHeatedReady
                    }
                    if (timingMatch) return SmokeOffEngine.playSeshCard(state, idx)
                }
                EffectKind.TABLE_DAB_HAZARD -> if (opp.dabZone.dabToolStrain != null) {
                    return SmokeOffEngine.playSeshCard(state, idx)
                }
                EffectKind.BREAK_GLASS -> {
                    val targets = SmokeOffEngine.getBreakableGlassTargets(opp)
                    if (targets.isNotEmpty()) {
                        val preferred = if (diff == AiDifficulty.CONNOISSEUR && opp.dabZone.bangerLoadedDab != null &&
                            targets.any { it.first == "ATTACHMENT" }
                        ) {
                            "ATTACHMENT"
                        } else null
                        return SmokeOffEngine.playSeshCard(state, idx, breakGlassTarget = preferred)
                    }
                }
                EffectKind.DEAD_WEED -> if (opp.flowerPiece.packedFlower != null || opp.joint.flowerCard != null) {
                    return SmokeOffEngine.playSeshCard(state, idx)
                }
                null -> Unit
            }
        }
        return null
    }

    private fun advanceDabStep(state: MatchState, bot: PlayerBoardState, diff: AiDifficulty): MatchState? {
        if (bot.dabZone.rigOrNectarCard == null) {
            val preferredRig = if (diff == AiDifficulty.CONNOISSEUR) {
                bot.hand.indexOfFirst { (it as? SeshCard)?.supplyKind == SupplyKind.RIG }
                    .takeIf { it >= 0 }
            } else null
            val rigIdx = preferredRig ?: bot.hand.indexOfFirst {
                val sk = (it as? SeshCard)?.supplyKind
                sk == SupplyKind.RIG || sk == SupplyKind.NECTAR_COLLECTOR
            }
            if (rigIdx >= 0) return SmokeOffEngine.playSeshCard(state, rigIdx)
        }
        if (bot.dabZone.rigOrNectarCard?.supplyKind == SupplyKind.RIG && bot.dabZone.attachmentCard == null) {
            val attIdx = if (diff == AiDifficulty.CONNOISSEUR) {
                bot.hand.indexOfFirst { (it as? SeshCard)?.supplyKind == SupplyKind.TERP_SLURPER }
                    .takeIf { it >= 0 }
                    ?: bot.hand.indexOfFirst { (it as? SeshCard)?.supplyKind == SupplyKind.BANGER }
            } else {
                bot.hand.indexOfFirst {
                    val sk = (it as? SeshCard)?.supplyKind
                    sk == SupplyKind.BANGER || sk == SupplyKind.TERP_SLURPER
                }
            }
            if (attIdx >= 0) return SmokeOffEngine.playSeshCard(state, attIdx)
        }
        if (bot.dabZone.dabToolStrain == null) {
            val concIdx = bot.hand.indexOfFirst { (it as? StashCard)?.strainKind == StrainKind.CONCENTRATE }
            if (concIdx >= 0) return SmokeOffEngine.playStashCard(state, concIdx)
        }
        if (bot.dabZone.attachmentCard?.supplyKind == SupplyKind.BANGER &&
            bot.dabZone.dabToolStrain != null &&
            bot.dabZone.bangerLoadedDab == null &&
            bot.dabZone.heatTurnsRemaining == 0 &&
            !bot.dabZone.isHeatedReady
        ) {
            return SmokeOffEngine.loadDabIntoBanger(state)
        }
        if (bot.dabZone.heatTurnsRemaining == 0 && !bot.dabZone.isHeatedReady) {
            val sparked = SmokeOffEngine.igniteTorchFromBoard(state)
            if (sparked != state) return sparked

            val hasButaneInHand = bot.hand.any { (it as? SeshCard)?.supplyKind == SupplyKind.BUTANE }
            val needsFreshTorch = bot.dabZone.activeTorchCard == null ||
                (bot.dabZone.torchNeedsRefill && !hasButaneInHand && bot.dabZone.torchRefillTurnsRemaining == 0)
            if (needsFreshTorch) {
                val torchIdx = bot.hand.indexOfFirst { (it as? SeshCard)?.supplyKind == SupplyKind.TORCH }
                if (torchIdx >= 0) {
                    val next = SmokeOffEngine.playSeshCard(state, torchIdx)
                    if (next != state) return next
                }
            }
        }
        return null
    }

    private fun advanceFlowerStep(state: MatchState, bot: PlayerBoardState, diff: AiDifficulty): MatchState? {
        if (bot.flowerPiece.pieceCard == null) {
            val fpIdx = bot.hand.indexOfFirst {
                val sk = (it as? SeshCard)?.supplyKind
                sk == SupplyKind.BONG || sk == SupplyKind.HAND_PIPE
            }
            if (fpIdx >= 0) return SmokeOffEngine.playSeshCard(state, fpIdx)
        }
        if (bot.grinder.flowerCard == null) {
            val flIdx = bot.hand.indexOfFirst { (it as? StashCard)?.strainKind == StrainKind.FLOWER }
            if (flIdx >= 0) return SmokeOffEngine.playStashCard(state, flIdx)
        }
        if (bot.joint.papersCard == null && (bot.grinder.isReady || bot.flowerPiece.pieceCard == null)) {
            val papersIdx = bot.hand.indexOfFirst { (it as? SeshCard)?.supplyKind == SupplyKind.PAPERS }
            if (papersIdx >= 0) return SmokeOffEngine.playSeshCard(state, papersIdx)
        }
        if (bot.grinder.isReady) {
            val bowlOpen = bot.flowerPiece.pieceCard != null && bot.flowerPiece.packedFlower == null
            val trayOpen = bot.joint.isPaperReadyForFlower
            if (diff == AiDifficulty.CONNOISSEUR && bowlOpen && trayOpen) {
                val hasLighter = bot.hand.any { (it as? SeshCard)?.supplyKind == SupplyKind.LIGHTER }
                return if (hasLighter) SmokeOffEngine.packBowl(state) else SmokeOffEngine.loadFlowerOntoPaper(state)
            }
            if (trayOpen) return SmokeOffEngine.loadFlowerOntoPaper(state)
            if (bowlOpen) return SmokeOffEngine.packBowl(state)
        }
        return null
    }

    private fun playEnvAndDefenseStep(state: MatchState, bot: PlayerBoardState, diff: AiDifficulty): MatchState? {
        val envIdx = bot.hand.indexOfFirst { (it as? SeshCard)?.category == SeshCategory.ENVIRONMENT }
        if (envIdx >= 0) {
            val ownEnv = if (bot.slot == PlayerSlot.PLAYER_1) state.hotbox.player1Environment else state.hotbox.player2Environment
            val shared = state.hotbox.sharedEnvironment
            val canOverride = shared == null && ownEnv == null
            val shouldOverrideHostileShared = diff == AiDifficulty.CONNOISSEUR &&
                shared != null &&
                shared.card.environmentKind == EnvironmentKind.ROOFTOP_PATIO &&
                bot.joint.isLit &&
                !bot.joint.hasWindShield
            val isHelpfulShared = (bot.hand[envIdx] as? SeshCard)?.environmentScope == EnvironmentScope.BOTH_PLAYERS && shared == null
            if (canOverride || shouldOverrideHostileShared || isHelpfulShared) {
                return SmokeOffEngine.playSeshCard(state, envIdx)
            }
        }

        val accIdx = bot.hand.indexOfFirst {
            val s = it as? SeshCard
            s?.category == SeshCategory.ACCESSORY &&
                s.accessoryKind != AccessoryKind.WIND_SHIELD &&
                s.accessoryKind !in bot.equippedAccessories
        }
        if (accIdx >= 0) return SmokeOffEngine.playSeshCard(state, accIdx)

        val windShieldIdx = bot.hand.indexOfFirst { (it as? SeshCard)?.accessoryKind == AccessoryKind.WIND_SHIELD }
        if (windShieldIdx >= 0 && bot.joint.papersCard != null && !bot.joint.hasWindShield) {
            return SmokeOffEngine.playSeshCard(state, windShieldIdx)
        }
        return null
    }

    private fun findCycleCandidateIndex(bot: PlayerBoardState): Int {
        if (bot.hand.size <= 2) return -1
        return bot.hand.indexOfFirst { card ->
            val s = card as? SeshCard ?: return@indexOfFirst false
            when (s.supplyKind) {
                SupplyKind.BUTANE -> bot.dabZone.activeTorchCard == null
                SupplyKind.BANGER, SupplyKind.TERP_SLURPER -> bot.dabZone.rigOrNectarCard?.supplyKind != SupplyKind.RIG
                else -> s.category == SeshCategory.ACCESSORY && s.accessoryKind in bot.equippedAccessories
            }
        }
    }
}
