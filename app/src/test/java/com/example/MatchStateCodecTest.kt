package com.example

import com.example.engine.ActiveEnvironment
import com.example.engine.AiDifficulty
import com.example.engine.GameMode
import com.example.engine.HotboxState
import com.example.engine.MatchStateCodec
import com.example.engine.PlayerSlot
import com.example.engine.SmokeOffEngine
import com.example.model.AccessoryKind
import com.example.model.CardCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchStateCodecTest {

    @Test
    fun roundTripPreservesComplexBoardHotboxAndCards() {
        val d1 = CardCatalog.preMadeDecks[0]
        val d2 = CardCatalog.preMadeDecks[2]
        val rig = CardCatalog.getSeshCard("sesh_rig_heady")!!
        val banger = CardCatalog.getSeshCard("sesh_banger_common")!!
        val torch = CardCatalog.getSeshCard("sesh_torch_rare")!!
        val diamonds = CardCatalog.getStashCard("stash_exotic_persy_diamonds")!!
        val car = CardCatalog.getSeshCard("sesh_env_car")!!

        val initial = SmokeOffEngine.createMatch(
            mode = GameMode.ONLINE_VS,
            player1Name = "HostPlayer",
            player1DeckName = d1.name,
            player1CardIds = d1.cardIds,
            player2Name = "GuestPlayer",
            player2DeckName = d2.name,
            player2CardIds = d2.cardIds,
            aiDifficulty = AiDifficulty.BALANCED
        )

        val enriched = initial.copy(
            turnNumber = 6,
            roundNumber = 3,
            totalHitsTaken = 4,
            usedEmergencySparkThisTurn = true,
            usedSeshCycleThisTurn = true,
            player1 = initial.player1.copy(
                score = 142,
                equippedAccessories = setOf(AccessoryKind.SILICONE_BUMPER, AccessoryKind.CARB_CAP),
                dabZone = initial.player1.dabZone.copy(
                    rigOrNectarCard = rig,
                    attachmentCard = banger,
                    bangerLoadedDab = diamonds,
                    activeTorchCard = torch,
                    torchUsesRemaining = 3,
                    torchMaxUses = 5,
                    heatTurnsRemaining = 2
                )
            ),
            hotbox = HotboxState(
                player1Environment = ActiveEnvironment(card = car, owner = PlayerSlot.PLAYER_1, carHitCounter = 2)
            )
        )

        val firestoreMap = MatchStateCodec.toFirestoreMap(enriched)
        val restored = MatchStateCodec.fromFirestoreMap(firestoreMap)

        assertNotNull(restored)
        assertEquals(GameMode.ONLINE_VS, restored!!.mode)
        assertEquals(6, restored.turnNumber)
        assertEquals(3, restored.roundNumber)
        assertEquals(4, restored.totalHitsTaken)
        assertTrue(restored.usedEmergencySparkThisTurn)
        assertTrue(restored.usedSeshCycleThisTurn)
        assertEquals("HostPlayer", restored.player1.displayName)
        assertEquals(142, restored.player1.score)
        assertEquals(rig.id, restored.player1.dabZone.rigOrNectarCard?.id)
        assertEquals(banger.id, restored.player1.dabZone.attachmentCard?.id)
        assertEquals(diamonds.id, restored.player1.dabZone.bangerLoadedDab?.id)
        assertEquals(torch.id, restored.player1.dabZone.activeTorchCard?.id)
        assertEquals(3, restored.player1.dabZone.torchUsesRemaining)
        assertEquals(5, restored.player1.dabZone.torchMaxUses)
        assertEquals(2, restored.player1.dabZone.heatTurnsRemaining)
        assertEquals(setOf(AccessoryKind.SILICONE_BUMPER, AccessoryKind.CARB_CAP), restored.player1.equippedAccessories)
        assertEquals(2, restored.hotbox.player1Environment?.carHitCounter)
        assertEquals(enriched.player1.hand.size, restored.player1.hand.size)
        assertEquals(enriched.player2.stashDeck.size, restored.player2.stashDeck.size)
    }
}
