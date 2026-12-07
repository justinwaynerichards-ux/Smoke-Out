package com.example.engine

import com.example.model.AccessoryKind
import com.example.model.CardCatalog
import com.example.model.SeshCard
import com.example.model.StashCard

/**
 * Bidirectional native-Map codec for synchronizing MatchState in Firestore /onlineMatches/{matchId}
 * without raw JSON string blobs, reconstructing cards deterministically from CardCatalog by ID.
 */
object MatchStateCodec {

    fun toFirestoreMap(state: MatchState): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "mode" to state.mode.name,
            "aiDifficulty" to state.aiDifficulty.name,
            "firstPlayer" to state.firstPlayer.name,
            "activePlayer" to state.activePlayer.name,
            "turnNumber" to state.turnNumber.toLong(),
            "roundNumber" to state.roundNumber.toLong(),
            "totalHitsTaken" to state.totalHitsTaken.toLong(),
            "consecutiveEmptyPasses" to state.consecutiveEmptyPasses.toLong(),
            "actionTakenThisTurn" to state.actionTakenThisTurn,
            "usedEmergencySparkThisTurn" to state.usedEmergencySparkThisTurn,
            "usedSeshCycleThisTurn" to state.usedSeshCycleThisTurn,
            "hasDrawnThisTurn" to state.hasDrawnThisTurn,
            "statusBanner" to state.statusBanner.take(180),
            "isMatchOver" to state.isMatchOver,
            "isTie" to state.isTie,
            "player1" to boardToMap(state.player1),
            "player2" to boardToMap(state.player2),
            "hotbox" to hotboxToMap(state.hotbox),
            "logs" to state.logs.takeLast(30).map { entry ->
                mapOf(
                    "id" to entry.id.toLong(),
                    "turnNumber" to entry.turnNumber.toLong(),
                    "actor" to entry.actor,
                    "message" to entry.message
                )
            }
        )
        state.winner?.let { map["winner"] = it.name }
        state.finishReason?.let { map["finishReason"] = it }
        state.lastEvent?.let { ev ->
            val evMap = mutableMapOf<String, Any>(
                "nonce" to ev.nonce,
                "actor" to ev.actor.name,
                "headline" to ev.headline,
                "subtitle" to ev.subtitle,
                "pointsAwarded" to ev.pointsAwarded.toLong(),
                "isDraw" to ev.isDraw,
                "isDisruption" to ev.isDisruption
            )
            ev.card?.id?.let { evMap["cardId"] = it }
            ev.brokenActor?.let { evMap["brokenActor"] = it.name }
            ev.brokenZoneKey?.let { evMap["brokenZoneKey"] = it }
            ev.extinguishedActor?.let { evMap["extinguishedActor"] = it.name }
            ev.windBlockedActor?.let { evMap["windBlockedActor"] = it.name }
            ev.bumperBlockedActor?.let { evMap["bumperBlockedActor"] = it.name }
            map["lastEvent"] = evMap
        }
        return map
    }

    @Suppress("UNCHECKED_CAST")
    fun fromFirestoreMap(raw: Map<String, Any?>): MatchState? {
        val p1Raw = raw["player1"] as? Map<String, Any?> ?: return null
        val p2Raw = raw["player2"] as? Map<String, Any?> ?: return null
        val p1 = boardFromMap(p1Raw, PlayerSlot.PLAYER_1) ?: return null
        val p2 = boardFromMap(p2Raw, PlayerSlot.PLAYER_2) ?: return null

        val mode = enumOrDefault(raw["mode"] as? String, GameMode.ONLINE_VS)
        val diff = enumOrDefault(raw["aiDifficulty"] as? String, AiDifficulty.BALANCED)
        val firstPlayer = enumOrDefault(raw["firstPlayer"] as? String, PlayerSlot.PLAYER_1)
        val activePlayer = enumOrDefault(raw["activePlayer"] as? String, PlayerSlot.PLAYER_1)

        val logs = (raw["logs"] as? List<*>)?.mapNotNull { item ->
            val m = item as? Map<String, Any?> ?: return@mapNotNull null
            MatchLogEntry(
                id = numInt(m["id"], 0),
                turnNumber = numInt(m["turnNumber"], 1),
                actor = m["actor"] as? String ?: "Log",
                message = m["message"] as? String ?: ""
            )
        } ?: emptyList()

        val lastEv = (raw["lastEvent"] as? Map<String, Any?>)?.let { ev ->
            MatchEventVisual(
                nonce = numLong(ev["nonce"], 0L),
                actor = enumOrDefault(ev["actor"] as? String, PlayerSlot.PLAYER_1),
                headline = ev["headline"] as? String ?: "",
                subtitle = ev["subtitle"] as? String ?: "",
                card = (ev["cardId"] as? String)?.let { CardCatalog.getCard(it) },
                pointsAwarded = numInt(ev["pointsAwarded"], 0),
                isDraw = ev["isDraw"] as? Boolean ?: false,
                isDisruption = ev["isDisruption"] as? Boolean ?: false,
                brokenActor = (ev["brokenActor"] as? String)?.let { enumOrDefault(it, PlayerSlot.PLAYER_1) },
                brokenZoneKey = ev["brokenZoneKey"] as? String,
                extinguishedActor = (ev["extinguishedActor"] as? String)?.let { enumOrDefault(it, PlayerSlot.PLAYER_1) },
                windBlockedActor = (ev["windBlockedActor"] as? String)?.let { enumOrDefault(it, PlayerSlot.PLAYER_1) },
                bumperBlockedActor = (ev["bumperBlockedActor"] as? String)?.let { enumOrDefault(it, PlayerSlot.PLAYER_1) }
            )
        }

        return MatchState(
            mode = mode,
            aiDifficulty = diff,
            firstPlayer = firstPlayer,
            activePlayer = activePlayer,
            turnNumber = numInt(raw["turnNumber"], 1),
            roundNumber = numInt(raw["roundNumber"], 1),
            totalHitsTaken = numInt(raw["totalHitsTaken"], 0),
            consecutiveEmptyPasses = numInt(raw["consecutiveEmptyPasses"], 0),
            actionTakenThisTurn = raw["actionTakenThisTurn"] as? Boolean ?: false,
            usedEmergencySparkThisTurn = raw["usedEmergencySparkThisTurn"] as? Boolean ?: false,
            usedSeshCycleThisTurn = raw["usedSeshCycleThisTurn"] as? Boolean ?: false,
            hasDrawnThisTurn = raw["hasDrawnThisTurn"] as? Boolean ?: true,
            awaitingPassHandoff = false,
            player1 = p1,
            player2 = p2,
            hotbox = hotboxFromMap(raw["hotbox"] as? Map<String, Any?>),
            logs = logs,
            statusBanner = raw["statusBanner"] as? String ?: "Online Smoke Off",
            lastEvent = lastEv,
            isMatchOver = raw["isMatchOver"] as? Boolean ?: false,
            winner = (raw["winner"] as? String)?.let { enumOrDefault(it, PlayerSlot.PLAYER_1) },
            isTie = raw["isTie"] as? Boolean ?: false,
            finishReason = raw["finishReason"] as? String
        )
    }

    private fun boardToMap(b: PlayerBoardState): Map<String, Any> {
        val m = mutableMapOf<String, Any>(
            "slot" to b.slot.name,
            "displayName" to b.displayName,
            "deckName" to b.deckName,
            "score" to b.score.toLong(),
            "handIds" to b.hand.map { it.id },
            "stashDeckIds" to b.stashDeck.map { it.id },
            "seshDeckIds" to b.seshDeck.map { it.id },
            "usedPileIds" to b.usedPile.map { it.id },
            "equippedAccessories" to b.equippedAccessories.map { it.name },
            "hasUsedMulligan" to b.hasUsedMulligan,
            "grinder" to buildMap {
                b.grinder.flowerCard?.id?.let { put("flowerCardId", it) }
                put("turnsRemaining", b.grinder.turnsRemaining.toLong())
                put("deadWeedCursed", b.grinder.deadWeedCursed)
            },
            "flowerPiece" to buildMap {
                b.flowerPiece.pieceCard?.id?.let { put("pieceCardId", it) }
                b.flowerPiece.packedFlower?.id?.let { put("packedFlowerId", it) }
                put("prepTurnsRemaining", b.flowerPiece.prepTurnsRemaining.toLong())
                put("deadWeedCursed", b.flowerPiece.deadWeedCursed)
            },
            "joint" to buildMap {
                b.joint.papersCard?.id?.let { put("papersCardId", it) }
                b.joint.flowerCard?.id?.let { put("flowerCardId", it) }
                put("rollTurnsRemaining", b.joint.rollTurnsRemaining.toLong())
                put("isLit", b.joint.isLit)
                put("litTurnsRemaining", b.joint.litTurnsRemaining.toLong())
                put("hitTakenThisTurn", b.joint.hitTakenThisTurn)
                put("hasWindShield", b.joint.hasWindShield)
                put("deadWeedCursed", b.joint.deadWeedCursed)
                put("lighterBonusPoints", b.joint.lighterBonusPoints.toLong())
            },
            "dabZone" to buildMap {
                b.dabZone.rigOrNectarCard?.id?.let { put("rigOrNectarId", it) }
                b.dabZone.attachmentCard?.id?.let { put("attachmentId", it) }
                b.dabZone.dabToolStrain?.id?.let { put("dabToolStrainId", it) }
                b.dabZone.bangerLoadedDab?.id?.let { put("bangerLoadedDabId", it) }
                b.dabZone.activeTorchCard?.id?.let { put("activeTorchId", it) }
                put("torchUsesRemaining", b.dabZone.torchUsesRemaining.toLong())
                put("torchMaxUses", b.dabZone.torchMaxUses.toLong())
                put("torchRefillTurnsRemaining", b.dabZone.torchRefillTurnsRemaining.toLong())
                put("butaneBonusPoints", b.dabZone.butaneBonusPoints.toLong())
                put("heatTurnsRemaining", b.dabZone.heatTurnsRemaining.toLong())
                put("isHeatedReady", b.dabZone.isHeatedReady)
                put("torchNeedsRefill", b.dabZone.torchNeedsRefill)
                put("emergencyHeated", b.dabZone.emergencyHeated)
            }
        )
        return m
    }

    private fun boardFromMap(raw: Map<String, Any?>, fallbackSlot: PlayerSlot): PlayerBoardState? {
        val gRaw = raw["grinder"] as? Map<String, Any?> ?: emptyMap()
        val fRaw = raw["flowerPiece"] as? Map<String, Any?> ?: emptyMap()
        val jRaw = raw["joint"] as? Map<String, Any?> ?: emptyMap()
        val dRaw = raw["dabZone"] as? Map<String, Any?> ?: emptyMap()

        val hand = (raw["handIds"] as? List<*>)?.mapNotNull { id -> (id as? String)?.let { CardCatalog.getCard(it) } } ?: emptyList()
        val stashDeck = (raw["stashDeckIds"] as? List<*>)?.mapNotNull { id -> (id as? String)?.let { CardCatalog.getStashCard(it) } } ?: emptyList()
        val seshDeck = (raw["seshDeckIds"] as? List<*>)?.mapNotNull { id -> (id as? String)?.let { CardCatalog.getSeshCard(it) } } ?: emptyList()
        val usedPile = (raw["usedPileIds"] as? List<*>)?.mapNotNull { id -> (id as? String)?.let { CardCatalog.getCard(it) } } ?: emptyList()
        val accessories = (raw["equippedAccessories"] as? List<*>)
            ?.mapNotNull { name -> (name as? String)?.let { enumValues<AccessoryKind>().firstOrNull { k -> k.name == it } } }
            ?.toSet()
            ?: emptySet()

        return PlayerBoardState(
            slot = enumOrDefault(raw["slot"] as? String, fallbackSlot),
            displayName = raw["displayName"] as? String ?: fallbackSlot.label,
            deckName = raw["deckName"] as? String ?: "Deck",
            isAiBot = false,
            score = numInt(raw["score"], 0),
            hand = hand,
            stashDeck = stashDeck,
            seshDeck = seshDeck,
            usedPile = usedPile,
            grinder = GrinderState(
                flowerCard = (gRaw["flowerCardId"] as? String)?.let { CardCatalog.getStashCard(it) },
                turnsRemaining = numInt(gRaw["turnsRemaining"], 0),
                deadWeedCursed = gRaw["deadWeedCursed"] as? Boolean ?: false
            ),
            flowerPiece = FlowerPieceState(
                pieceCard = (fRaw["pieceCardId"] as? String)?.let { CardCatalog.getSeshCard(it) },
                packedFlower = (fRaw["packedFlowerId"] as? String)?.let { CardCatalog.getStashCard(it) },
                prepTurnsRemaining = numInt(fRaw["prepTurnsRemaining"], 0),
                deadWeedCursed = fRaw["deadWeedCursed"] as? Boolean ?: false
            ),
            joint = JointState(
                papersCard = (jRaw["papersCardId"] as? String)?.let { CardCatalog.getSeshCard(it) },
                flowerCard = (jRaw["flowerCardId"] as? String)?.let { CardCatalog.getStashCard(it) },
                rollTurnsRemaining = numInt(jRaw["rollTurnsRemaining"], 0),
                isLit = jRaw["isLit"] as? Boolean ?: false,
                litTurnsRemaining = numInt(jRaw["litTurnsRemaining"], 0),
                hitTakenThisTurn = jRaw["hitTakenThisTurn"] as? Boolean ?: false,
                hasWindShield = jRaw["hasWindShield"] as? Boolean ?: false,
                deadWeedCursed = jRaw["deadWeedCursed"] as? Boolean ?: false,
                lighterBonusPoints = numInt(jRaw["lighterBonusPoints"], 0)
            ),
            dabZone = DabZoneState(
                rigOrNectarCard = (dRaw["rigOrNectarId"] as? String)?.let { CardCatalog.getSeshCard(it) },
                attachmentCard = (dRaw["attachmentId"] as? String)?.let { CardCatalog.getSeshCard(it) },
                dabToolStrain = (dRaw["dabToolStrainId"] as? String)?.let { CardCatalog.getStashCard(it) },
                bangerLoadedDab = (dRaw["bangerLoadedDabId"] as? String)?.let { CardCatalog.getStashCard(it) },
                activeTorchCard = (dRaw["activeTorchId"] as? String)?.let { CardCatalog.getSeshCard(it) },
                torchUsesRemaining = numInt(dRaw["torchUsesRemaining"], 0),
                torchMaxUses = numInt(dRaw["torchMaxUses"], 0),
                torchRefillTurnsRemaining = numInt(dRaw["torchRefillTurnsRemaining"], 0),
                butaneBonusPoints = numInt(dRaw["butaneBonusPoints"], 0),
                heatTurnsRemaining = numInt(dRaw["heatTurnsRemaining"], 0),
                isHeatedReady = dRaw["isHeatedReady"] as? Boolean ?: false,
                torchNeedsRefill = dRaw["torchNeedsRefill"] as? Boolean ?: false,
                emergencyHeated = dRaw["emergencyHeated"] as? Boolean ?: false
            ),
            equippedAccessories = accessories,
            hasUsedMulligan = raw["hasUsedMulligan"] as? Boolean ?: false
        )
    }

    private fun hotboxToMap(h: HotboxState): Map<String, Any> = buildMap {
        h.sharedEnvironment?.let { put("shared", activeEnvToMap(it)) }
        h.player1Environment?.let { put("p1", activeEnvToMap(it)) }
        h.player2Environment?.let { put("p2", activeEnvToMap(it)) }
    }

    @Suppress("UNCHECKED_CAST")
    private fun hotboxFromMap(raw: Map<String, Any?>?): HotboxState {
        if (raw == null) return HotboxState()
        return HotboxState(
            sharedEnvironment = activeEnvFromMap(raw["shared"] as? Map<String, Any?>),
            player1Environment = activeEnvFromMap(raw["p1"] as? Map<String, Any?>),
            player2Environment = activeEnvFromMap(raw["p2"] as? Map<String, Any?>)
        )
    }

    private fun activeEnvToMap(e: ActiveEnvironment): Map<String, Any> = mapOf(
        "cardId" to e.card.id,
        "owner" to e.owner.name,
        "carHitCounter" to e.carHitCounter.toLong()
    )

    private fun activeEnvFromMap(raw: Map<String, Any?>?): ActiveEnvironment? {
        if (raw == null) return null
        val card = (raw["cardId"] as? String)?.let { CardCatalog.getSeshCard(it) } ?: return null
        return ActiveEnvironment(
            card = card,
            owner = enumOrDefault(raw["owner"] as? String, PlayerSlot.PLAYER_1),
            carHitCounter = numInt(raw["carHitCounter"], 0)
        )
    }

    private fun numInt(v: Any?, default: Int): Int = (v as? Number)?.toInt() ?: default
    private fun numLong(v: Any?, default: Long): Long = (v as? Number)?.toLong() ?: default

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T =
        enumValues<T>().firstOrNull { it.name == raw } ?: default
}
