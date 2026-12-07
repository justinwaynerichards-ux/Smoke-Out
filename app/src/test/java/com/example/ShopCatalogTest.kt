package com.example

import com.example.model.CardCatalog
import com.example.model.PackSku
import com.example.model.SeshCard
import com.example.model.SeshRarity
import com.example.model.ShopCatalog
import com.example.model.StashCard
import com.example.model.StrainRarity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ShopCatalogTest {

    @Test
    fun starterCollectionExcludesExoticStashAndHeadySesh() {
        val starter = CardCatalog.starterCollectionCounts()
        val exoticOwned = ShopCatalog.exoticStashPool.count { (starter[it.id] ?: 0) > 0 }
        val headyOwned = CardCatalog.seshCards
            .filter { it.rarity == SeshRarity.HEADY }
            .count { (starter[it.id] ?: 0) > 0 }
        assertEquals("Exotic Stash must start at 0 so Dealer is exclusive", 0, exoticOwned)
        assertEquals("Heady Sesh must start at 0", 0, headyOwned)
    }

    @Test
    fun smokeShopPacksStrictlyContainNonGlassHeadyOrLowerSeshCards() {
        val rng = Random(1234L)
        repeat(25) {
            listOf(PackSku.SMOKE_HOUSE, PackSku.SMOKE_RESERVE).forEach { sku ->
                val pulls = ShopCatalog.openPack(sku, emptyMap(), rng)
                assertEquals(sku.cardCount, pulls.size)
                assertTrue("Smoke Shop must pull only Sesh cards", pulls.all { it is SeshCard })
                assertFalse(
                    "Smoke Shop must NEVER pull Heady Glass/Quartz",
                    pulls.any { ShopCatalog.isHeadyGlassCard(it) }
                )
            }
        }
    }

    @Test
    fun dispensaryPacksNeverDropExoticsWhileDealerDropsExotics() {
        val rng = Random(999L)
        repeat(25) {
            listOf(PackSku.DISPENSARY_EIGHTH, PackSku.DISPENSARY_RESERVE).forEach { sku ->
                val pulls = ShopCatalog.openPack(sku, emptyMap(), rng)
                assertEquals(sku.cardCount, pulls.size)
                assertTrue("Dispensary must pull only Stash cards", pulls.all { it is StashCard })
                assertFalse(
                    "Dispensary must NEVER drop Exotic Stash",
                    pulls.any { (it as StashCard).rarity == StrainRarity.EXOTIC }
                )
            }
        }

        val dealerPulls = ShopCatalog.openPack(PackSku.DEALER_EXOTIC_DROP, emptyMap(), rng)
        val exoticCount = dealerPulls.count { (it as? StashCard)?.rarity == StrainRarity.EXOTIC }
        assertEquals(PackSku.DEALER_EXOTIC_DROP.cardCount, dealerPulls.size)
        assertTrue("Dealer pack must guarantee >= 2 Exotic Stash cards", exoticCount >= 2)
    }

    @Test
    fun unownedFirstDuplicateProtectionPrioritizesMissingCards() {
        val allExotics = ShopCatalog.exoticStashPool
        // Mark every exotic EXCEPT the last 2 as owned
        val targetUnowned = allExotics.takeLast(2).map { it.id }.toSet()
        val ownedMap = allExotics.dropLast(2).associate { it.id to 3 }

        val pulls = ShopCatalog.openPack(PackSku.DEALER_EXOTIC_DROP, ownedMap, Random(42L))
        val pulledExotics = pulls
            .filterIsInstance<StashCard>()
            .filter { it.rarity == StrainRarity.EXOTIC }
            .map { it.id }
            .toSet()

        assertTrue(
            "Expected unowned exotic protection to pull from $targetUnowned, got $pulledExotics",
            pulledExotics.any { it in targetUnowned }
        )
    }

    @Test
    fun glassShopShelvesShowSixHeadyGlassPiecesAndTrackPurchases() {
        val sampleId = ShopCatalog.headyGlassPool.first().id
        val stock = ShopCatalog.generateGlassShopShelves(
            seed = 777L,
            ownedCounts = mapOf(sampleId to 1),
            boughtIds = listOf(sampleId)
        )
        assertEquals(6, stock.size)
        assertTrue(stock.all { ShopCatalog.isHeadyGlassCard(it.card) })
        // Since sampleId is owned and there are >= 6 unowned Heady pieces, unowned-first should omit sampleId from shelves
        assertFalse("Shelf rotation should prioritize unowned Heady Glass first", stock.any { it.card.id == sampleId })
    }
}
