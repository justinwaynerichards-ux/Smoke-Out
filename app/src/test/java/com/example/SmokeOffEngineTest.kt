package com.example

import com.example.engine.GameMode
import com.example.engine.PlayerSlot
import com.example.engine.SmokeOffEngine
import com.example.model.CardCatalog
import com.example.model.DeckPile
import com.example.model.SeshCard
import com.example.model.StashCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmokeOffEngineTest {

    @Test
    fun expandedCatalogHas400PlusUniqueCardsAnd12ConcentrateFormats() {
        val all = CardCatalog.allCards
        assertTrue("Expected >= 400 cards (5x-10x expansion), got ${all.size}", all.size >= 400)
        assertEquals("All card IDs must be unique", all.size, all.map { it.id }.toSet().size)
        assertEquals("All card names must be unique", all.size, all.map { it.name }.toSet().size)
        assertTrue("Every card must define an artStyleTag", all.all { it.artStyleTag.isNotBlank() })

        val formats = all.filterIsInstance<StashCard>()
            .mapNotNull { it.concentrateFormat }
            .toSet()
        assertEquals(com.example.model.ConcentrateFormat.entries.toSet(), formats)
    }

    @Test
    fun preMadeDecksAreStrictly50CardsAndHeadyValid() {
        assertEquals(10, CardCatalog.preMadeDecks.size)
        CardCatalog.preMadeDecks.forEach { deck ->
            val result = CardCatalog.validateDeck(deck.cardIds)
            assertEquals("Total size for ${deck.name}", 50, result.totalCount)
            assertEquals("Stash size for ${deck.name}", 10, result.stashCount)
            assertEquals("Sesh size for ${deck.name}", 40, result.seshCount)
            assertTrue("Heady errors for ${deck.name}: ${result.headyErrors}", result.isCompleteAndValid)
        }
    }

    @Test
    fun pureArchetypeDecksHaveZeroDeadCardsAndHighIgnitionDensity() {
        val pureFlowerIds = listOf("premade_bong_ripper", "premade_hotbox_king", "premade_pocket_control", "premade_festival_smoke")
        pureFlowerIds.forEach { deckId ->
            val deck = CardCatalog.preMadeDecks.first { it.id == deckId }
            val cards = deck.cardIds.mapNotNull { CardCatalog.getCard(it) }
            val stash = cards.filterIsInstance<StashCard>()
            val sesh = cards.filterIsInstance<SeshCard>()
            assertTrue("$deckId should only contain Flower stash", stash.all { it.strainKind == com.example.model.StrainKind.FLOWER })
            val lighters = sesh.count { it.supplyKind == com.example.model.SupplyKind.LIGHTER }
            assertTrue("$deckId needs >=13 lighters, had $lighters", lighters >= 13)
            val deadDabGear = sesh.count {
                it.supplyKind in listOf(
                    com.example.model.SupplyKind.RIG,
                    com.example.model.SupplyKind.BANGER,
                    com.example.model.SupplyKind.TERP_SLURPER,
                    com.example.model.SupplyKind.NECTAR_COLLECTOR,
                    com.example.model.SupplyKind.TORCH,
                    com.example.model.SupplyKind.BUTANE
                )
            }
            assertEquals("$deckId must have 0 dab gear", 0, deadDabGear)
        }

        val pureDabIds = listOf("premade_terp_connoisseur", "premade_nectar_speed", "premade_slurper_scientist")
        pureDabIds.forEach { deckId ->
            val deck = CardCatalog.preMadeDecks.first { it.id == deckId }
            val cards = deck.cardIds.mapNotNull { CardCatalog.getCard(it) }
            val stash = cards.filterIsInstance<StashCard>()
            val sesh = cards.filterIsInstance<SeshCard>()
            assertTrue("$deckId should only contain Concentrate stash", stash.all { it.strainKind == com.example.model.StrainKind.CONCENTRATE })
            val torches = sesh.count { it.supplyKind == com.example.model.SupplyKind.TORCH }
            assertTrue("$deckId needs >=12 torches, had $torches", torches >= 12)
            val deadFlowerGear = sesh.count {
                it.supplyKind in listOf(
                    com.example.model.SupplyKind.BONG,
                    com.example.model.SupplyKind.HAND_PIPE,
                    com.example.model.SupplyKind.PAPERS,
                    com.example.model.SupplyKind.LIGHTER
                )
            }
            assertEquals("$deckId must have 0 flower gear", 0, deadFlowerGear)
        }
    }

    @Test
    fun round1MulliganWorksOnceBeforePlays() {
        val d1 = CardCatalog.preMadeDecks.first()
        val d2 = CardCatalog.preMadeDecks[2]
        var state = SmokeOffEngine.createMatch(
            mode = GameMode.AI_BOT,
            player1Name = "P1",
            player1DeckName = d1.name,
            player1CardIds = d1.cardIds,
            player2Name = "Bot",
            player2DeckName = d2.name,
            player2CardIds = d2.cardIds,
            firstPlayer = PlayerSlot.PLAYER_1
        )
        assertTrue(SmokeOffEngine.canMulligan(state))
        state = SmokeOffEngine.mulliganHand(state)
        assertEquals(7, state.player1.hand.size)
        assertEquals(2, state.player1.hand.count { it is StashCard })
        assertFalse("Second mulligan should be blocked", SmokeOffEngine.canMulligan(state))
    }

    @Test
    fun headyLimitsRejectIllegalCombinationsAndAllowNectarCombo() {
        val base = CardCatalog.preMadeDecks.first().cardIds.map { id ->
            if ((CardCatalog.getSeshCard(id)?.rarity) == com.example.model.SeshRarity.HEADY) {
                "sesh_lighter_common"
            } else {
                id
            }
        }.toMutableList()
        // Replace two common sesh cards with Heady Bong + Heady Rig -> MUST fail
        val commonIdx1 = base.indexOfFirst { it == "sesh_lighter_common" }
        val commonIdx2 = base.indexOfLast { it == "sesh_lighter_common" }
        base[commonIdx1] = "sesh_bong_heady"
        base[commonIdx2] = "sesh_rig_heady"
        val invalidMain = CardCatalog.validateDeck(base)
        assertFalse(invalidMain.isCompleteAndValid)
        assertTrue(invalidMain.headyErrors.any { it.contains("Heady Bong") })

        // Replace Heady Rig with Heady Nectar Collector (keeping single Heady Bong)
        val cleanBase = base.map {
            when (it) {
                "sesh_pipe_heady", "sesh_rig_heady" -> "sesh_lighter_common"
                else -> it
            }
        }.toMutableList()
        val idxNectar = cleanBase.indexOfFirst { it == "sesh_lighter_common" }
        cleanBase[idxNectar] = "sesh_nectar_heady"
        val validNectar = CardCatalog.validateDeck(cleanBase)
        assertTrue("Expected Bong + Nectar Heady to pass: ${validNectar.headyErrors}", validNectar.isCompleteAndValid)

        // Adding both Heady Banger and Heady Terp Slurper -> MUST fail
        val slurperTest = cleanBase.toMutableList()
        val s1 = slurperTest.indexOfFirst { it == "sesh_lighter_common" }
        val s2 = slurperTest.indexOfLast { it == "sesh_lighter_common" }
        slurperTest[s1] = "sesh_banger_heady"
        slurperTest[s2] = "sesh_slurper_heady"
        val invalidQuartz = CardCatalog.validateDeck(slurperTest)
        assertFalse(invalidQuartz.isCompleteAndValid)
        assertTrue(invalidQuartz.headyErrors.any { it.contains("Heady Banger") })
    }

    @Test
    fun turn1DrawRuleAndMandatoryStartOfTurnDrawEnforced() {
        val d1 = CardCatalog.preMadeDecks[0]
        val d2 = CardCatalog.preMadeDecks[1]
        var state = SmokeOffEngine.createMatch(
            mode = GameMode.AI_BOT,
            player1Name = "P1",
            player1DeckName = d1.name,
            player1CardIds = d1.cardIds,
            player2Name = "Bot",
            player2DeckName = d2.name,
            player2CardIds = d2.cardIds,
            firstPlayer = PlayerSlot.PLAYER_1
        )
        // P1 Turn 1 skips draw
        assertTrue(state.hasDrawnThisTurn)
        assertEquals(7, state.player1.hand.size)

        // P1 ends Turn 1 -> P2 Turn 1 CAN draw!
        state = SmokeOffEngine.endTurn(state)
        assertEquals(PlayerSlot.PLAYER_2, state.activePlayer)
        assertFalse(state.hasDrawnThisTurn)

        // End turn blocked until mandatory draw
        val blockedEnd = SmokeOffEngine.endTurn(state)
        assertEquals(PlayerSlot.PLAYER_2, blockedEnd.activePlayer)

        state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
        assertTrue(state.hasDrawnThisTurn)
        assertEquals(8, state.player2.hand.size)
    }

    @Test
    fun carEnvironmentEscalatesBonusAndBothPlayerOverridesSingle() {
        val d1 = CardCatalog.preMadeDecks[0]
        var state = SmokeOffEngine.createMatch(
            mode = GameMode.AI_BOT,
            player1Name = "P1",
            player1DeckName = d1.name,
            player1CardIds = d1.cardIds,
            player2Name = "Bot",
            player2DeckName = d1.name,
            player2CardIds = d1.cardIds,
            firstPlayer = PlayerSlot.PLAYER_1
        )

        // Inject Car, Bong, Flower, Lighters into P1 hand
        val car = CardCatalog.getSeshCard("sesh_env_car")!!
        val bong = CardCatalog.getSeshCard("sesh_bong_common")!!
        val brick = CardCatalog.getStashCard("stash_boof_brick_weed")!! // 8 pts
        val lighter = CardCatalog.getSeshCard("sesh_lighter_common")!!
        val livingRoom = CardCatalog.getSeshCard("sesh_env_living_room")!!

        state = state.copy(
            player1 = state.player1.copy(
                hand = listOf(car, bong, brick, lighter, brick, lighter)
            )
        )

        // Play Car, Bong, and Brick Weed to Grinder
        state = SmokeOffEngine.playSeshCard(state, 0) // Car
        assertNotNull(state.hotbox.player1Environment)
        state = SmokeOffEngine.playSeshCard(state, 0) // Bong
        state = SmokeOffEngine.playStashCard(state, 0) // Brick Weed (1t grind)

        // Pass P1 -> P2 -> P1 so grind completes
        state = SmokeOffEngine.endTurn(state)
        state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
        state = SmokeOffEngine.endTurn(state)
        state = SmokeOffEngine.drawCard(state, DeckPile.SESH)

        // Pack bowl (1t prep)
        state = SmokeOffEngine.packBowl(state)
        state = SmokeOffEngine.endTurn(state)
        state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
        state = SmokeOffEngine.endTurn(state)
        state = SmokeOffEngine.drawCard(state, DeckPile.SESH)

        // Hit 1 in Car: +0 bonus -> 8 pts
        val lighterIdx1 = state.player1.hand.indexOfFirst { it.id == lighter.id }
        state = SmokeOffEngine.playSeshCard(state, lighterIdx1, lightTarget = "BOWL")
        assertEquals(8, state.player1.score)
        assertEquals(1, state.hotbox.player1Environment?.carHitCounter)

        // Grind & pack second Brick Weed
        val brickIdx = state.player1.hand.indexOfFirst { it.id == brick.id }
        state = SmokeOffEngine.playStashCard(state, brickIdx)
        state = SmokeOffEngine.endTurn(state)
        state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
        state = SmokeOffEngine.endTurn(state)
        state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
        state = SmokeOffEngine.packBowl(state)
        state = SmokeOffEngine.endTurn(state)
        state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
        state = SmokeOffEngine.endTurn(state)
        state = SmokeOffEngine.drawCard(state, DeckPile.SESH)

        // Hit 2 in Car: +10 bonus -> 8 + 10 = 18 pts (total 26)
        val lighterIdx2 = state.player1.hand.indexOfFirst { it.id == lighter.id }
        state = SmokeOffEngine.playSeshCard(state, lighterIdx2, lightTarget = "BOWL")
        assertEquals(26, state.player1.score)

        // Living Room (Both-Player) clears Car
        state = state.copy(player1 = state.player1.copy(hand = listOf(livingRoom)))
        state = SmokeOffEngine.playSeshCard(state, 0)
        assertNull(state.hotbox.player1Environment)
        assertNotNull(state.hotbox.sharedEnvironment)
    }

    @Test
    fun headyGlassSurvivesBreakGlassWhileNonHeadyBangerLosesLoadedDab() {
        val d1 = CardCatalog.preMadeDecks[1]
        var state = SmokeOffEngine.createMatch(
            mode = GameMode.PASS_AND_PLAY,
            player1Name = "P1",
            player1DeckName = d1.name,
            player1CardIds = d1.cardIds,
            player2Name = "P2",
            player2DeckName = d1.name,
            player2CardIds = d1.cardIds,
            firstPlayer = PlayerSlot.PLAYER_1
        ).copy(awaitingPassHandoff = false)

        val headyRig = CardCatalog.getSeshCard("sesh_rig_heady")!!
        val commonBanger = CardCatalog.getSeshCard("sesh_banger_common")!!
        val dab = CardCatalog.getStashCard("stash_exotic_persy_diamonds")!!
        val breakGlass = CardCatalog.getSeshCard("sesh_eff_break_glass")!!

        // P1 plays Heady Rig + Common Banger + loads Diamonds inside Banger
        state = state.copy(player1 = state.player1.copy(hand = listOf(headyRig, commonBanger, dab)))
        state = SmokeOffEngine.playSeshCard(state, 0) // Heady Rig
        state = SmokeOffEngine.playSeshCard(state, 0) // Common Banger
        state = SmokeOffEngine.playStashCard(state, 0) // Dab on tool
        state = SmokeOffEngine.loadDabIntoBanger(state)
        assertNotNull(state.player1.dabZone.bangerLoadedDab)

        // P2 plays Break Glass -> Heady Rig is untargetable, Common Banger breaks + loses loaded dab!
        state = SmokeOffEngine.endTurn(state).copy(awaitingPassHandoff = false)
        state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
        state = state.copy(player2 = state.player2.copy(hand = listOf(breakGlass)))
        state = SmokeOffEngine.playSeshCard(state, 0)

        assertNotNull("Heady Rig must remain intact", state.player1.dabZone.rigOrNectarCard)
        assertNull("Common Banger must break", state.player1.dabZone.attachmentCard)
        assertNull("Loaded dab inside broken Banger must be lost", state.player1.dabZone.bangerLoadedDab)
        assertEquals(PlayerSlot.PLAYER_1, state.lastEvent?.brokenActor)
        assertEquals("ATTACHMENT", state.lastEvent?.brokenZoneKey)
    }

    @Test
    fun layPaperFirstThenLoadGroundFlowerRollsAndScoresJoint() {
        val d1 = CardCatalog.preMadeDecks[1]
        var state = SmokeOffEngine.createMatch(
            mode = GameMode.PASS_AND_PLAY,
            player1Name = "P1",
            player1DeckName = d1.name,
            player1CardIds = d1.cardIds,
            player2Name = "P2",
            player2DeckName = d1.name,
            player2CardIds = d1.cardIds,
            firstPlayer = PlayerSlot.PLAYER_1
        ).copy(awaitingPassHandoff = false)

        val papers = CardCatalog.getSeshCard("sesh_papers_common")!!
        val flower = CardCatalog.getStashCard("stash_boof_brick_weed")!!
        val lighter = CardCatalog.getSeshCard("sesh_lighter_common")!!

        state = state.copy(player1 = state.player1.copy(hand = listOf(papers, flower, lighter)))

        // 1. Lay Papers flat before flower is ground
        state = SmokeOffEngine.playSeshCard(state, 0)
        assertTrue(state.player1.joint.isPaperReadyForFlower)
        assertNull(state.player1.joint.flowerCard)

        // 2. Grind flower (1 turn)
        state = SmokeOffEngine.playStashCard(state, 0)
        assertEquals(1, state.player1.grinder.turnsRemaining)
        state = SmokeOffEngine.endTurn(state).copy(awaitingPassHandoff = false)
        state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
        state = SmokeOffEngine.endTurn(state).copy(awaitingPassHandoff = false)
        state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
        assertTrue(state.player1.grinder.isReady)

        // 3. Load ground flower onto laid paper -> begins 2-turn roll
        state = SmokeOffEngine.loadFlowerOntoPaper(state)
        assertNull(state.player1.grinder.flowerCard)
        assertTrue(state.player1.joint.isRolling)
        assertEquals(2, state.player1.joint.rollTurnsRemaining)

        // 4. Advance 2 turns for roll to complete
        repeat(2) {
            state = SmokeOffEngine.endTurn(state).copy(awaitingPassHandoff = false)
            state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
            state = SmokeOffEngine.endTurn(state).copy(awaitingPassHandoff = false)
            state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
        }
        assertTrue(state.player1.joint.isRolledReadyToLight)

        // 5. Light and take hit
        val lighterIdx = state.player1.hand.indexOfFirst { it.id == lighter.id }
        state = SmokeOffEngine.playSeshCard(state, lighterIdx, lightTarget = "JOINT")
        assertTrue(state.player1.joint.isLit)
        state = SmokeOffEngine.takeJointHit(state)
        assertTrue(state.player1.score > 0)
    }

    @Test
    fun breakGlassShattersFlowerPieceAndEmitsZoneTarget() {
        val d1 = CardCatalog.preMadeDecks[0]
        var state = SmokeOffEngine.createMatch(
            mode = GameMode.PASS_AND_PLAY,
            player1Name = "P1",
            player1DeckName = d1.name,
            player1CardIds = d1.cardIds,
            player2Name = "P2",
            player2DeckName = d1.name,
            player2CardIds = d1.cardIds,
            firstPlayer = PlayerSlot.PLAYER_1
        ).copy(awaitingPassHandoff = false)

        val commonBong = CardCatalog.getSeshCard("sesh_bong_common")!!
        val breakGlass = CardCatalog.getSeshCard("sesh_eff_break_glass")!!

        state = state.copy(player1 = state.player1.copy(hand = listOf(commonBong)))
        state = SmokeOffEngine.playSeshCard(state, 0)
        assertNotNull(state.player1.flowerPiece.pieceCard)

        state = SmokeOffEngine.endTurn(state).copy(awaitingPassHandoff = false)
        state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
        state = state.copy(player2 = state.player2.copy(hand = listOf(breakGlass)))
        state = SmokeOffEngine.playSeshCard(state, 0)

        assertNull(state.player1.flowerPiece.pieceCard)
        assertEquals(PlayerSlot.PLAYER_1, state.lastEvent?.brokenActor)
        assertEquals("FLOWER_PIECE", state.lastEvent?.brokenZoneKey)
    }

    @Test
    fun matchContinuesPast250PointsUntilBothPlayersRunOutOfStashAndTalliesHighestScore() {
        val d1 = CardCatalog.preMadeDecks[0]
        val bong = CardCatalog.getSeshCard("sesh_bong_heady")!!
        val exotic = CardCatalog.getStashCard("stash_exotic_blue_zushi")!!
        val lighter = CardCatalog.getSeshCard("sesh_lighter_common")!!

        var state = SmokeOffEngine.createMatch(
            mode = GameMode.PASS_AND_PLAY,
            player1Name = "P1",
            player1DeckName = d1.name,
            player1CardIds = d1.cardIds,
            player2Name = "P2",
            player2DeckName = d1.name,
            player2CardIds = d1.cardIds,
            firstPlayer = PlayerSlot.PLAYER_1
        ).copy(awaitingPassHandoff = false)

        // Even with 300+ points, match must NOT end while either player still has Stash cards
        state = state.copy(
            player1 = state.player1.copy(
                score = 310,
                hand = listOf(bong, lighter),
                stashDeck = emptyList(),
                seshDeck = emptyList(),
                flowerPiece = state.player1.flowerPiece.copy(pieceCard = bong, packedFlower = exotic, prepTurnsRemaining = 0)
            ),
            player2 = state.player2.copy(
                score = 120,
                hand = emptyList(),
                stashDeck = emptyList(),
                seshDeck = emptyList()
            )
        )
        assertEquals(1, SmokeOffEngine.remainingStashCount(state.player1))
        assertEquals(0, SmokeOffEngine.remainingStashCount(state.player2))
        state = SmokeOffEngine.endTurn(state).copy(awaitingPassHandoff = false)
        assertFalse("Match should stay open while P1 has Stash remaining", state.isMatchOver)

        // Switch back to P1 and smoke P1's final Stash card -> match must end immediately with P1 winning!
        state = SmokeOffEngine.endTurn(state).copy(awaitingPassHandoff = false)
        val lighterIdx = state.player1.hand.indexOfFirst { it.id == lighter.id }
        state = SmokeOffEngine.playSeshCard(state, lighterIdx, lightTarget = "BOWL")
        assertEquals(0, SmokeOffEngine.remainingStashCount(state.player1))
        assertEquals(1, state.totalHitsTaken)
        assertTrue("Match must end once both players run out of Stash cards", state.isMatchOver)
        assertEquals(PlayerSlot.PLAYER_1, state.winner)
    }

    @Test
    fun putOutJointEmitsExtinguishedOrWindBlockedEvent() {
        val d1 = CardCatalog.preMadeDecks[1]
        val papers = CardCatalog.getSeshCard("sesh_papers_common")!!
        val brick = CardCatalog.getStashCard("stash_boof_brick_weed")!!
        val gust = CardCatalog.getSeshCard("sesh_eff_put_out_joint")!!

        var state = SmokeOffEngine.createMatch(
            mode = GameMode.PASS_AND_PLAY,
            player1Name = "P1",
            player1DeckName = d1.name,
            player1CardIds = d1.cardIds,
            player2Name = "P2",
            player2DeckName = d1.name,
            player2CardIds = d1.cardIds,
            firstPlayer = PlayerSlot.PLAYER_1
        ).copy(awaitingPassHandoff = false)

        // Unshielded lit joint blown out by Sudden Gust of Wind
        state = state.copy(
            activePlayer = PlayerSlot.PLAYER_2,
            hasDrawnThisTurn = true,
            player1 = state.player1.copy(
                joint = com.example.engine.JointState(
                    papersCard = papers,
                    flowerCard = brick,
                    rollTurnsRemaining = 0,
                    isLit = true,
                    litTurnsRemaining = 3,
                    hasWindShield = false
                )
            ),
            player2 = state.player2.copy(hand = listOf(gust))
        )
        state = SmokeOffEngine.playSeshCard(state, 0)
        assertFalse(state.player1.joint.isLit)
        assertEquals(PlayerSlot.PLAYER_1, state.lastEvent?.extinguishedActor)

        // Wind-shielded lit joint blocks Sudden Gust of Wind
        state = state.copy(
            player1 = state.player1.copy(
                joint = com.example.engine.JointState(
                    papersCard = papers,
                    flowerCard = brick,
                    rollTurnsRemaining = 0,
                    isLit = true,
                    litTurnsRemaining = 3,
                    hasWindShield = true
                )
            ),
            player2 = state.player2.copy(hand = listOf(gust))
        )
        state = SmokeOffEngine.playSeshCard(state, 0)
        assertTrue(state.player1.joint.isLit)
        assertEquals(PlayerSlot.PLAYER_1, state.lastEvent?.windBlockedActor)
    }
}

