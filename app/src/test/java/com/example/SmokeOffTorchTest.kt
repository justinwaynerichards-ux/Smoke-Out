package com.example

import com.example.engine.GameMode
import com.example.engine.PlayerSlot
import com.example.engine.SmokeOffEngine
import com.example.model.CardCatalog
import com.example.model.DeckPile
import com.example.model.torchMaxUses
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmokeOffTorchTest {

    @Test
    fun torchFuelCapacityScalesWithRarity() {
        val common = CardCatalog.getSeshCard("sesh_torch_common")!!
        val uncommon = CardCatalog.getSeshCard("sesh_torch_u_culinary")!!
        val rare = CardCatalog.getSeshCard("sesh_torch_rare")!!
        val heady = CardCatalog.getSeshCard("sesh_torch_h_24k_blazer")!!

        assertEquals(2, common.torchMaxUses())
        assertEquals(3, uncommon.torchMaxUses())
        assertEquals(5, rare.torchMaxUses())
        assertEquals(7, heady.torchMaxUses())
    }

    @Test
    fun torchStaysEquippedAcrossDabsUntilDepletedAndRefillsInOneTurnWithButane() {
        val deck = CardCatalog.preMadeDecks.first { it.id == "premade_nectar_speed" }
        var state = SmokeOffEngine.createMatch(
            mode = GameMode.PASS_AND_PLAY,
            player1Name = "P1",
            player1DeckName = deck.name,
            player1CardIds = deck.cardIds,
            player2Name = "P2",
            player2DeckName = deck.name,
            player2CardIds = deck.cardIds,
            firstPlayer = PlayerSlot.PLAYER_1
        ).copy(awaitingPassHandoff = false)

        val nectar = CardCatalog.getSeshCard("sesh_nectar_common")!!
        val commonTorch = CardCatalog.getSeshCard("sesh_torch_common")!! // 2 uses max
        val butane = CardCatalog.getSeshCard("sesh_butane_u_14x")!!       // +3 bonus pts, 1-turn refill
        val dab = CardCatalog.getStashCard("stash_exotic_persy_diamonds")!!

        // 1. Play Nectar Collector, Dab strain, and Common Torch (2 max uses -> consumes 1 immediately!)
        state = state.copy(
            player1 = state.player1.copy(
                hand = listOf(nectar, dab, commonTorch, dab, butane, dab)
            )
        )
        state = SmokeOffEngine.playSeshCard(state, 0) // Nectar Collector
        state = SmokeOffEngine.playStashCard(state, 0) // Dab on tool
        state = SmokeOffEngine.playSeshCard(state, 0) // Torch played -> equips & sparks (1/2 remaining)

        assertNotNull("Torch must remain equipped on Dab Station", state.player1.dabZone.activeTorchCard)
        assertEquals(2, state.player1.dabZone.torchMaxUses)
        assertEquals(1, state.player1.dabZone.torchUsesRemaining)
        assertFalse(state.player1.dabZone.torchNeedsRefill)
        assertEquals(2, state.player1.dabZone.heatTurnsRemaining)

        // Advance 2 rounds so Nectar heat finishes & take Dab 1 (Torch stays equipped!)
        repeat(2) {
            state = SmokeOffEngine.endTurn(state).copy(awaitingPassHandoff = false)
            state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
            state = SmokeOffEngine.endTurn(state).copy(awaitingPassHandoff = false)
            state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
        }
        assertTrue(state.player1.dabZone.isHeatedReady)

        state = SmokeOffEngine.takeDabHit(state)
        assertNotNull("Torch must NOT be discarded after dabbing", state.player1.dabZone.activeTorchCard)
        assertEquals(1, state.player1.dabZone.torchUsesRemaining)
        assertTrue(state.player1.dabZone.isTorchReadyToIgnite)

        // 2. Stage second dab & spark directly from equipped board Torch (consumes 2nd & final use -> 0/2)
        val dabIdx2 = state.player1.hand.indexOfFirst { it.id == dab.id }
        state = SmokeOffEngine.playStashCard(state, dabIdx2)
        state = SmokeOffEngine.igniteTorchFromBoard(state)
        assertEquals(0, state.player1.dabZone.torchUsesRemaining)
        assertEquals(2, state.player1.dabZone.heatTurnsRemaining)
        assertFalse("Empty torch cannot ignite again before refill", state.player1.dabZone.isTorchReadyToIgnite)

        // Advance 2 rounds, take Dab 2 -> Torch remains equipped at 0/2 (torchNeedsRefill = true)
        repeat(2) {
            state = SmokeOffEngine.endTurn(state).copy(awaitingPassHandoff = false)
            state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
            state = SmokeOffEngine.endTurn(state).copy(awaitingPassHandoff = false)
            state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
        }
        state = SmokeOffEngine.takeDabHit(state)

        assertNotNull("Depleted torch remains mounted on Dab Station awaiting Butane", state.player1.dabZone.activeTorchCard)
        assertEquals(0, state.player1.dabZone.torchUsesRemaining)
        assertTrue(state.player1.dabZone.torchNeedsRefill)
        assertTrue(state.player1.dabZone.canRefillWithButane)

        // Igniting empty torch from board must be blocked
        val beforeEmptySpark = state.player1.score
        val blockedState = SmokeOffEngine.igniteTorchFromBoard(state)
        assertEquals(0, blockedState.player1.dabZone.heatTurnsRemaining)
        assertEquals(beforeEmptySpark, blockedState.player1.score)

        // 3. Play Butane -> starts 1-turn refill (still cannot ignite immediately on same turn)
        val butaneIdx = state.player1.hand.indexOfFirst { it.id == butane.id }
        state = SmokeOffEngine.playSeshCard(state, butaneIdx)
        assertEquals(1, state.player1.dabZone.torchRefillTurnsRemaining)
        assertFalse(state.player1.dabZone.isTorchReadyToIgnite)
        assertEquals(butane.bonusPoints, state.player1.dabZone.butaneBonusPoints)

        // 4. Advance one full round -> start of P1 next turn completes 1-turn Butane refill!
        state = SmokeOffEngine.endTurn(state).copy(awaitingPassHandoff = false)
        state = SmokeOffEngine.drawCard(state, DeckPile.SESH)
        state = SmokeOffEngine.endTurn(state).copy(awaitingPassHandoff = false)
        state = SmokeOffEngine.drawCard(state, DeckPile.SESH)

        assertEquals(0, state.player1.dabZone.torchRefillTurnsRemaining)
        assertEquals(2, state.player1.dabZone.torchUsesRemaining)
        assertFalse(state.player1.dabZone.torchNeedsRefill)
        assertTrue(state.player1.dabZone.isTorchReadyToIgnite)
    }
}
