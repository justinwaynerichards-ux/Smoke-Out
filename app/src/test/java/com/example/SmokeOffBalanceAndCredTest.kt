package com.example

import com.example.data.SaveSlotProfile
import com.example.engine.AiBotEngine
import com.example.engine.AiDifficulty
import com.example.engine.GameMode
import com.example.engine.JointState
import com.example.engine.PlayerSlot
import com.example.engine.SmokeOffEngine
import com.example.engine.SmokeOffScoring
import com.example.model.AccessoryKind
import com.example.model.CardCatalog
import com.example.model.DeckPile
import com.example.model.SeshCard
import com.example.model.ShopCatalog
import com.example.model.StashCard
import com.example.model.SupplyKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SmokeOffBalanceAndCredTest {

    @Test
    fun threeTurnRigsOutscaleNectarCollectorForEqualConcentrate() {
        val deck = CardCatalog.preMadeDecks.first { it.id == "premade_terp_connoisseur" }
        val nectar = CardCatalog.getSeshCard("sesh_nectar_common")!!
        val rig = CardCatalog.getSeshCard("sesh_rig_common")!!
        val banger = CardCatalog.getSeshCard("sesh_banger_common")!!
        val slurper = CardCatalog.getSeshCard("sesh_slurper_common")!!
        val diamonds = CardCatalog.getStashCard("stash_exotic_persy_diamonds")!!

        val baseState = SmokeOffEngine.createMatch(
            mode = GameMode.PASS_AND_PLAY,
            player1Name = "P1",
            player1DeckName = deck.name,
            player1CardIds = deck.cardIds,
            player2Name = "P2",
            player2DeckName = deck.name,
            player2CardIds = deck.cardIds
        ).copy(awaitingPassHandoff = false)

        val nectarBoard = baseState.player1.copy(
            dabZone = baseState.player1.dabZone.copy(
                rigOrNectarCard = nectar,
                dabToolStrain = diamonds,
                isHeatedReady = true
            )
        )
        val bangerBoard = baseState.player1.copy(
            dabZone = baseState.player1.dabZone.copy(
                rigOrNectarCard = rig,
                attachmentCard = banger,
                bangerLoadedDab = diamonds,
                isHeatedReady = true
            )
        )
        val slurperBoard = baseState.player1.copy(
            dabZone = baseState.player1.dabZone.copy(
                rigOrNectarCard = rig,
                attachmentCard = slurper,
                dabToolStrain = diamonds,
                isHeatedReady = true
            )
        )

        val nectarPts = SmokeOffScoring.computeDabHit(baseState, nectarBoard)!!.first.totalPoints
        val bangerPts = SmokeOffScoring.computeDabHit(baseState, bangerBoard)!!.first.totalPoints
        val slurperPts = SmokeOffScoring.computeDabHit(baseState, slurperBoard)!!.first.totalPoints

        assertTrue("Banger 1.50x ($bangerPts) must beat Nectar 0.75x ($nectarPts)", bangerPts > nectarPts)
        assertTrue("Terp Slurper 1.75x ($slurperPts) must beat Banger 1.50x ($bangerPts)", slurperPts > bangerPts)
    }

    @Test
    fun emergencySparkBreaksLighterAndTorchSoftLocksWithZeroBonus() {
        val deck = CardCatalog.preMadeDecks[0]
        val bong = CardCatalog.getSeshCard("sesh_bong_common")!!
        val flower = CardCatalog.getStashCard("stash_mids_blue_dream")!!
        val papers = CardCatalog.getSeshCard("sesh_papers_common")!!

        var state = SmokeOffEngine.createMatch(
            mode = GameMode.PASS_AND_PLAY,
            player1Name = "P1",
            player1DeckName = deck.name,
            player1CardIds = deck.cardIds,
            player2Name = "P2",
            player2DeckName = deck.name,
            player2CardIds = deck.cardIds
        ).copy(awaitingPassHandoff = false)

        // Player has a ready Bowl and ZERO lighters in hand -> Emergency Spark allowed once per turn!
        state = state.copy(
            player1 = state.player1.copy(
                hand = listOf(papers),
                flowerPiece = state.player1.flowerPiece.copy(
                    pieceCard = bong,
                    packedFlower = flower,
                    prepTurnsRemaining = 0
                ),
                joint = JointState(
                    papersCard = papers,
                    flowerCard = flower,
                    rollTurnsRemaining = 0
                )
            )
        )

        assertTrue(SmokeOffEngine.canEmergencySpark(state, "BOWL"))
        val expectedBowlPts = SmokeOffEngine.previewHitBreakdown(state, PlayerSlot.PLAYER_1, "BOWL", useEmergencySpark = true)!!.totalPoints
        state = SmokeOffEngine.triggerEmergencySpark(state, "BOWL")

        assertEquals(expectedBowlPts, state.player1.score)
        assertTrue(state.usedEmergencySparkThisTurn)
        assertFalse("Emergency Spark is strictly 1/turn", SmokeOffEngine.canEmergencySpark(state, "JOINT"))
    }

    @Test
    fun seshCycleDiscardsOneSeshAndDrawsReplacementOncePerTurn() {
        val deck = CardCatalog.preMadeDecks[0]
        var state = SmokeOffEngine.createMatch(
            mode = GameMode.PASS_AND_PLAY,
            player1Name = "P1",
            player1DeckName = deck.name,
            player1CardIds = deck.cardIds,
            player2Name = "P2",
            player2DeckName = deck.name,
            player2CardIds = deck.cardIds
        ).copy(awaitingPassHandoff = false)

        val seshIdx = state.player1.hand.indexOfFirst { it is SeshCard }
        assertTrue(seshIdx >= 0)
        assertTrue(SmokeOffEngine.canCycleSeshCard(state))
        val deckSizeBefore = state.player1.seshDeck.size
        val handSizeBefore = state.player1.hand.size

        state = SmokeOffEngine.cycleSeshCard(state, seshIdx)
        assertEquals(handSizeBefore, state.player1.hand.size)
        assertEquals(deckSizeBefore - 1, state.player1.seshDeck.size)
        assertEquals(1, state.player1.usedPile.size)
        assertFalse("Second Sesh Cycle same turn must be blocked", SmokeOffEngine.canCycleSeshCard(state))
    }

    @Test
    fun windShieldWorksOnAlreadyLitJointAndAwardsDefenseBonus() {
        val deck = CardCatalog.preMadeDecks[1]
        val papers = CardCatalog.getSeshCard("sesh_papers_common")!!
        val flower = CardCatalog.getStashCard("stash_boof_brick_weed")!!
        val shield = CardCatalog.getSeshCard("sesh_acc_wind_shield")!!
        val gust = CardCatalog.getSeshCard("sesh_eff_put_out_joint")!!

        var state = SmokeOffEngine.createMatch(
            mode = GameMode.PASS_AND_PLAY,
            player1Name = "P1",
            player1DeckName = deck.name,
            player1CardIds = deck.cardIds,
            player2Name = "P2",
            player2DeckName = deck.name,
            player2CardIds = deck.cardIds
        ).copy(awaitingPassHandoff = false)

        state = state.copy(
            player1 = state.player1.copy(
                hand = listOf(shield),
                joint = JointState(
                    papersCard = papers,
                    flowerCard = flower,
                    rollTurnsRemaining = 0,
                    isLit = true,
                    litTurnsRemaining = 3,
                    hasWindShield = false
                )
            )
        )

        state = SmokeOffEngine.playSeshCard(state, 0)
        assertTrue("Wind Shield must attach onto an already lit Joint", state.player1.joint.hasWindShield)

        // P2 plays Sudden Gust of Wind -> P1 keeps Joint lit via Wind Shield
        state = state.copy(
            activePlayer = PlayerSlot.PLAYER_2,
            hasDrawnThisTurn = true,
            player2 = state.player2.copy(hand = listOf(gust))
        )
        state = SmokeOffEngine.playSeshCard(state, 0)
        assertTrue(state.player1.joint.isLit)
        assertEquals(PlayerSlot.PLAYER_1, state.lastEvent?.windBlockedActor)

        // Moisture Pack blocks Dead Weed and awards +5 DEF counterplay bonus
        val pack = CardCatalog.getSeshCard("sesh_acc_moisture_pack")!!
        val deadWeed = CardCatalog.getSeshCard("sesh_eff_dead_weed")!!
        val scoreBefore = state.player1.score
        state = state.copy(
            activePlayer = PlayerSlot.PLAYER_2,
            hasDrawnThisTurn = true,
            player1 = state.player1.copy(equippedAccessories = setOf(AccessoryKind.MOISTURE_PACK)),
            player2 = state.player2.copy(hand = listOf(deadWeed))
        )
        state = SmokeOffEngine.playSeshCard(state, 0)
        assertEquals(scoreBefore + SmokeOffScoring.DEFENSE_COUNTERPLAY_BONUS, state.player1.score)
        assertFalse(state.player1.joint.deadWeedCursed)
    }

    @Test
    fun protectedOpeningHandGuaranteesSetupAndIgnitionWhenPresentInDeck() {
        val deck = CardCatalog.preMadeDecks.first { it.id == "premade_bong_ripper" }
        val cards = deck.cardIds.mapNotNull { CardCatalog.getCard(it) }
        val setupKinds = setOf(
            SupplyKind.BONG,
            SupplyKind.HAND_PIPE,
            SupplyKind.PAPERS,
            SupplyKind.RIG,
            SupplyKind.NECTAR_COLLECTOR
        )
        val ignitionKinds = setOf(SupplyKind.LIGHTER, SupplyKind.TORCH)

        repeat(20) { seed ->
            val stashPool = cards.filterIsInstance<StashCard>().toMutableList()
            val seshPool = cards.filterIsInstance<SeshCard>().toMutableList()
            val hand = SmokeOffScoring.dealProtectedOpeningHand(stashPool, seshPool, Random(seed))
            assertEquals(7, hand.size)
            assertTrue(hand.any { it is StashCard })
            assertTrue("Protected hand missing setup piece on seed $seed", hand.any { (it as? SeshCard)?.supplyKind in setupKinds })
            assertTrue("Protected hand missing ignition on seed $seed", hand.any { (it as? SeshCard)?.supplyKind in ignitionKinds })
        }
    }

    @Test
    fun streetCredGatesShopsStrictlyAt400And800WithWinsOnlyPayout() {
        assertEquals(400L, ShopCatalog.DEALER_CRED_REQUIRED)
        assertEquals(800L, ShopCatalog.GLASS_SHOP_CRED_REQUIRED)
        assertFalse(ShopCatalog.isDealerUnlocked(SaveSlotProfile(streetCred = 399L)))
        assertTrue(ShopCatalog.isDealerUnlocked(SaveSlotProfile(streetCred = 400L)))
        assertFalse(ShopCatalog.isGlassShopUnlocked(SaveSlotProfile(streetCred = 799L)))
        assertTrue(ShopCatalog.isGlassShopUnlocked(SaveSlotProfile(streetCred = 800L)))

        val d = CardCatalog.preMadeDecks[0]
        val base = SmokeOffEngine.createMatch(
            mode = GameMode.AI_BOT,
            player1Name = "You",
            player1DeckName = d.name,
            player1CardIds = d.cardIds,
            player2Name = "AI",
            player2DeckName = d.name,
            player2CardIds = d.cardIds,
            aiDifficulty = AiDifficulty.CHILL
        )

        val chillWin = SmokeOffScoring.computeStreetCredBreakdown(
            base.copy(
                aiDifficulty = AiDifficulty.CHILL,
                isMatchOver = true,
                winner = PlayerSlot.PLAYER_1,
                player1 = base.player1.copy(score = 200),
                player2 = base.player2.copy(score = 190)
            ),
            PlayerSlot.PLAYER_1
        )
        val balancedWin = SmokeOffScoring.computeStreetCredBreakdown(
            base.copy(
                aiDifficulty = AiDifficulty.BALANCED,
                isMatchOver = true,
                winner = PlayerSlot.PLAYER_1,
                player1 = base.player1.copy(score = 200),
                player2 = base.player2.copy(score = 190)
            ),
            PlayerSlot.PLAYER_1
        )
        val connoisseurWin = SmokeOffScoring.computeStreetCredBreakdown(
            base.copy(
                aiDifficulty = AiDifficulty.CONNOISSEUR,
                isMatchOver = true,
                winner = PlayerSlot.PLAYER_1,
                player1 = base.player1.copy(score = 200),
                player2 = base.player2.copy(score = 190)
            ),
            PlayerSlot.PLAYER_1
        )
        val lossCred = SmokeOffScoring.computeStreetCredBreakdown(
            base.copy(isMatchOver = true, winner = PlayerSlot.PLAYER_2),
            PlayerSlot.PLAYER_1
        )
        val tieCred = SmokeOffScoring.computeStreetCredBreakdown(
            base.copy(isMatchOver = true, isTie = true),
            PlayerSlot.PLAYER_1
        )

        assertTrue(connoisseurWin.totalCred > balancedWin.totalCred)
        assertTrue(balancedWin.totalCred > chillWin.totalCred)
        assertEquals(0L, lossCred.totalCred)
        assertEquals(0L, tieCred.totalCred)

        val onlineEarlyForfeit = SmokeOffScoring.computeStreetCredBreakdown(
            base.copy(
                mode = GameMode.ONLINE_VS,
                turnNumber = 2,
                isMatchOver = true,
                winner = PlayerSlot.PLAYER_1,
                finishReason = "FORFEIT"
            ),
            PlayerSlot.PLAYER_1
        )
        assertEquals(50L, onlineEarlyForfeit.totalCred)
    }

    @Test
    fun resolveForfeitAndBotDifficultiesBehaveDeterministically() {
        val d = CardCatalog.preMadeDecks[0]
        val initial = SmokeOffEngine.createMatch(
            mode = GameMode.AI_BOT,
            player1Name = "You",
            player1DeckName = d.name,
            player1CardIds = d.cardIds,
            player2Name = "AI",
            player2DeckName = d.name,
            player2CardIds = d.cardIds,
            firstPlayer = PlayerSlot.PLAYER_2,
            aiDifficulty = AiDifficulty.CONNOISSEUR
        )
        val afterStep = AiBotEngine.takeNextBotStep(initial)
        assertNotNull(afterStep)

        val forfeited = SmokeOffEngine.resolveForfeit(initial, PlayerSlot.PLAYER_1, "FORFEIT")
        assertTrue(forfeited.isMatchOver)
        assertEquals(PlayerSlot.PLAYER_2, forfeited.winner)
        assertEquals("FORFEIT", forfeited.finishReason)
    }
}
