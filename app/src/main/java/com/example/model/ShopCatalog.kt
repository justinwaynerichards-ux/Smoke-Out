package com.example.model

import com.example.data.SaveSlotProfile
import com.example.engine.SmokeOffScoring
import kotlin.random.Random

enum class ShopVenue(
    val title: String,
    val subtitle: String,
    val badge: String
) {
    SMOKE_SHOP("Smoke Shop", "Sesh Booster Packs", "MAIN SHOP"),
    DISPENSARY("Dispensary", "Stash Booster Packs", "MAIN SHOP"),
    THE_DEALER("The Dealer", "Exotic Stash Drops Only", "UNLOCKABLE"),
    GLASS_SHOP("Glass Shop", "Rotating Heady Shelves", "GALLERY")
}

enum class PackSku(
    val venue: ShopVenue,
    val title: String,
    val subtitle: String,
    val cardCount: Int,
    val costTokens: Long,
    val oddsSummary: String,
    val sealTag: String
) {
    SMOKE_HOUSE(
        venue = ShopVenue.SMOKE_SHOP,
        title = "House Sesh Pack",
        subtitle = "Everyday Papers, Lighters & Daily Glass",
        cardCount = 5,
        costTokens = 60L,
        oddsSummary = "3 Common/Uncommon • 1 Uncommon • 1 Uncommon/Rare Sesh (No Heady Glass)",
        sealTag = "DAILY SESH"
    ),
    SMOKE_RESERVE(
        venue = ShopVenue.SMOKE_SHOP,
        title = "Artisan Reserve Pack",
        subtitle = "Slurpers, Pro Torches, Environments & Collector Gear",
        cardCount = 6,
        costTokens = 105L,
        oddsSummary = "2 Common • 2 Uncommon • 1 Guaranteed Rare • 1 Rare/Heady Gear Chase (No Heady Glass)",
        sealTag = "RESERVE SESH"
    ),
    DISPENSARY_EIGHTH(
        venue = ShopVenue.DISPENSARY,
        title = "House Eighth Pack",
        subtitle = "Flower & Extracts (Boof, Mids & Top Shelf)",
        cardCount = 5,
        costTokens = 70L,
        oddsSummary = "2 Boof/Mids • 2 Mids • 1 Guaranteed Top Shelf (No Exotics)",
        sealTag = "HOUSE EIGHTH"
    ),
    DISPENSARY_RESERVE(
        venue = ShopVenue.DISPENSARY,
        title = "Top-Shelf Reserve Pack",
        subtitle = "Curated Top-Shelf Flower, Rosin & Diamonds",
        cardCount = 5,
        costTokens = 125L,
        oddsSummary = "2 Mids • 3 Guaranteed Top Shelf Flower & Concentrates (No Exotics)",
        sealTag = "TOP SHELF"
    ),
    DEALER_EXOTIC_DROP(
        venue = ShopVenue.THE_DEALER,
        title = "Exotic Vault Pack",
        subtitle = "The ONLY Source of Exotic Stash Strains",
        cardCount = 5,
        costTokens = 200L,
        oddsSummary = "1 Mids • 2 Top Shelf • 2 Guaranteed Exotic Stash Drops",
        sealTag = "EXOTIC PLUG"
    )
}

data class GlassShopListing(
    val card: SeshCard,
    val priceTokens: Long,
    val shelfName: String,
    val isPurchasedThisCycle: Boolean,
    val ownedCopies: Int
)

data class CardSourceInfo(
    val shortBadge: String,
    val venue: ShopVenue,
    val detailText: String
)

object ShopCatalog {

    const val DEALER_CRED_REQUIRED = 400L
    const val GLASS_SHOP_CRED_REQUIRED = 800L
    const val GLASS_SHOP_REFRESH_FEE = 35L
    const val GLASS_SHOP_REFRESH_INTERVAL_MS = 15L * 60L * 1000L

    private val glassSupplyKinds = setOf(
        SupplyKind.BONG,
        SupplyKind.HAND_PIPE,
        SupplyKind.RIG,
        SupplyKind.NECTAR_COLLECTOR,
        SupplyKind.BANGER,
        SupplyKind.TERP_SLURPER
    )

    private val headyMainGlassKinds = setOf(SupplyKind.BONG, SupplyKind.RIG)
    private val headyAccentGlassKinds = setOf(
        SupplyKind.HAND_PIPE,
        SupplyKind.NECTAR_COLLECTOR,
        SupplyKind.BANGER,
        SupplyKind.TERP_SLURPER
    )

    val headyGlassPool: List<SeshCard> by lazy {
        CardCatalog.seshCards.filter {
            it.rarity == SeshRarity.HEADY && it.supplyKind in glassSupplyKinds
        }
    }

    val nonGlassSeshPool: List<SeshCard> by lazy {
        CardCatalog.seshCards.filterNot {
            it.rarity == SeshRarity.HEADY && it.supplyKind in glassSupplyKinds
        }
    }

    val nonExoticStashPool: List<StashCard> by lazy {
        CardCatalog.stashCards.filter { it.rarity != StrainRarity.EXOTIC }
    }

    val exoticStashPool: List<StashCard> by lazy {
        CardCatalog.stashCards.filter { it.rarity == StrainRarity.EXOTIC }
    }

    fun packsForVenue(venue: ShopVenue): List<PackSku> =
        PackSku.entries.filter { it.venue == venue }

    fun isDealerUnlocked(slot: SaveSlotProfile?): Boolean =
        (slot?.streetCred ?: 0L) >= DEALER_CRED_REQUIRED

    fun isGlassShopUnlocked(slot: SaveSlotProfile?): Boolean =
        (slot?.streetCred ?: 0L) >= GLASS_SHOP_CRED_REQUIRED

    fun dealerProgressSummary(slot: SaveSlotProfile?): String {
        val cred = slot?.streetCred ?: 0L
        val rank = SmokeOffScoring.rankForCred(cred).title
        val left = (DEALER_CRED_REQUIRED - cred).coerceAtLeast(0L)
        return if (left == 0L) {
            "Unlocked ($rank • $cred Cred)"
        } else {
            "$cred / $DEALER_CRED_REQUIRED Street Cred ($rank). Need $left more Cred from wins — no Token bypass."
        }
    }

    fun glassShopProgressSummary(slot: SaveSlotProfile?): String {
        val cred = slot?.streetCred ?: 0L
        val rank = SmokeOffScoring.rankForCred(cred).title
        val left = (GLASS_SHOP_CRED_REQUIRED - cred).coerceAtLeast(0L)
        return if (left == 0L) {
            "Unlocked ($rank • $cred Cred)"
        } else {
            "$cred / $GLASS_SHOP_CRED_REQUIRED Street Cred ($rank). Need $left more Cred from wins — no Token bypass."
        }
    }

    fun isHeadyGlassCard(card: SmokeOffCard): Boolean =
        card is SeshCard && card.rarity == SeshRarity.HEADY && card.supplyKind in glassSupplyKinds

    fun cardSourceInfo(card: SmokeOffCard): CardSourceInfo = when {
        card is StashCard && card.rarity == StrainRarity.EXOTIC -> CardSourceInfo(
            shortBadge = "Dealer Exclusive",
            venue = ShopVenue.THE_DEALER,
            detailText = "Available ONLY in Exotic Vault Packs from The Dealer."
        )
        card is StashCard -> CardSourceInfo(
            shortBadge = "Dispensary Packs",
            venue = ShopVenue.DISPENSARY,
            detailText = "Found in Dispensary House Eighth & Top-Shelf Reserve Packs."
        )
        isHeadyGlassCard(card) -> CardSourceInfo(
            shortBadge = "Glass Shop Shelf",
            venue = ShopVenue.GLASS_SHOP,
            detailText = "Sold individually on The Glass Shop's rotating Heady display shelves."
        )
        card is SeshCard && card.rarity == SeshRarity.HEADY -> CardSourceInfo(
            shortBadge = "Smoke Shop Reserve",
            venue = ShopVenue.SMOKE_SHOP,
            detailText = "Collector chase pull in Smoke Shop Artisan Reserve Packs."
        )
        else -> CardSourceInfo(
            shortBadge = "Smoke Shop Packs",
            venue = ShopVenue.SMOKE_SHOP,
            detailText = "Found in Smoke Shop House & Artisan Reserve Packs."
        )
    }

    fun priceForHeadyGlass(card: SeshCard): Long = when (card.supplyKind) {
        SupplyKind.BONG, SupplyKind.RIG ->
            (170L + (card.bonusPoints - 22).coerceAtLeast(0) * 12L).coerceIn(160L, 230L)
        SupplyKind.TERP_SLURPER ->
            (185L + (card.bonusPoints - 25).coerceAtLeast(0) * 12L).coerceIn(175L, 240L)
        else ->
            (145L + (card.bonusPoints - 18).coerceAtLeast(0) * 10L).coerceIn(140L, 200L)
    }

    fun generateGlassShopShelves(
        seed: Long,
        ownedCounts: Map<String, Int>,
        boughtIds: List<String>
    ): List<GlassShopListing> {
        val rng = Random(seed)
        val boughtSet = boughtIds.toSet()

        val mainPieces = pickShelfItems(
            pool = headyGlassPool.filter { it.supplyKind in headyMainGlassKinds },
            count = 3,
            ownedCounts = ownedCounts,
            random = rng
        )
        val accentPieces = pickShelfItems(
            pool = headyGlassPool.filter { it.supplyKind in headyAccentGlassKinds },
            count = 3,
            ownedCounts = ownedCounts,
            random = rng
        )

        val topShelf = mainPieces.map { card ->
            GlassShopListing(
                card = card,
                priceTokens = priceForHeadyGlass(card),
                shelfName = "Top Shelf • Headliner Glass",
                isPurchasedThisCycle = card.id in boughtSet,
                ownedCopies = ownedCounts[card.id] ?: 0
            )
        }
        val bottomShelf = accentPieces.map { card ->
            GlassShopListing(
                card = card,
                priceTokens = priceForHeadyGlass(card),
                shelfName = "Collector Shelf • Pipes, Nectars & Quartz",
                isPurchasedThisCycle = card.id in boughtSet,
                ownedCopies = ownedCounts[card.id] ?: 0
            )
        }
        return topShelf + bottomShelf
    }

    private fun pickShelfItems(
        pool: List<SeshCard>,
        count: Int,
        ownedCounts: Map<String, Int>,
        random: Random
    ): List<SeshCard> {
        if (pool.isEmpty()) return emptyList()
        val unowned = pool.filter { (ownedCounts[it.id] ?: 0) == 0 }.shuffled(random)
        val owned = pool.filter { (ownedCounts[it.id] ?: 0) > 0 }.shuffled(random)
        return (unowned + owned).take(count)
    }

    /**
     * Draws a booster pack adhering strictly to each venue's exclusive card pool and
     * prioritizing unowned cards first before allowing duplicates.
     */
    fun openPack(
        sku: PackSku,
        ownedCounts: Map<String, Int>,
        random: Random = Random.Default
    ): List<SmokeOffCard> {
        val pulledInPack = mutableMapOf<String, Int>()
        val result = mutableListOf<SmokeOffCard>()

        fun pickFrom(pool: List<SmokeOffCard>): SmokeOffCard {
            val unowned = pool.filter {
                (ownedCounts[it.id] ?: 0) + (pulledInPack[it.id] ?: 0) == 0
            }
            val picked = when {
                unowned.isNotEmpty() -> unowned.random(random)
                else -> {
                    val freshInPack = pool.filter { (pulledInPack[it.id] ?: 0) == 0 }
                    (freshInPack.ifEmpty { pool }).random(random)
                }
            }
            pulledInPack[picked.id] = (pulledInPack[picked.id] ?: 0) + 1
            return picked
        }

        val commonSesh = nonGlassSeshPool.filter { it.rarity == SeshRarity.COMMON }
        val uncommonSesh = nonGlassSeshPool.filter { it.rarity == SeshRarity.UNCOMMON }
        val rareSesh = nonGlassSeshPool.filter { it.rarity == SeshRarity.RARE }
        val nonGlassHeadySesh = nonGlassSeshPool.filter { it.rarity == SeshRarity.HEADY }

        val boofStash = nonExoticStashPool.filter { it.rarity == StrainRarity.BOOF }
        val midsStash = nonExoticStashPool.filter { it.rarity == StrainRarity.MIDS }
        val topShelfStash = nonExoticStashPool.filter { it.rarity == StrainRarity.TOP_SHELF }
        val exoticFlower = exoticStashPool.filter { it.strainKind == StrainKind.FLOWER }
        val exoticDab = exoticStashPool.filter { it.strainKind == StrainKind.CONCENTRATE }

        when (sku) {
            PackSku.SMOKE_HOUSE -> {
                result += pickFrom(commonSesh)
                result += pickFrom(commonSesh)
                result += pickFrom(if (random.nextFloat() < 0.65f) uncommonSesh else commonSesh)
                result += pickFrom(uncommonSesh)
                result += pickFrom(if (random.nextFloat() < 0.35f) rareSesh else uncommonSesh)
            }
            PackSku.SMOKE_RESERVE -> {
                result += pickFrom(commonSesh)
                result += pickFrom(commonSesh)
                result += pickFrom(uncommonSesh)
                result += pickFrom(uncommonSesh)
                result += pickFrom(rareSesh)
                val collectorPool = if (random.nextFloat() < 0.28f && nonGlassHeadySesh.isNotEmpty()) {
                    nonGlassHeadySesh
                } else {
                    rareSesh
                }
                result += pickFrom(collectorPool)
            }
            PackSku.DISPENSARY_EIGHTH -> {
                result += pickFrom(if (random.nextFloat() < 0.5f) boofStash else midsStash)
                result += pickFrom(if (random.nextFloat() < 0.7f) midsStash else boofStash)
                result += pickFrom(midsStash)
                result += pickFrom(midsStash)
                result += pickFrom(topShelfStash)
            }
            PackSku.DISPENSARY_RESERVE -> {
                result += pickFrom(midsStash)
                result += pickFrom(midsStash)
                result += pickFrom(topShelfStash.filter { it.strainKind == StrainKind.FLOWER }.ifEmpty { topShelfStash })
                result += pickFrom(topShelfStash.filter { it.strainKind == StrainKind.CONCENTRATE }.ifEmpty { topShelfStash })
                result += pickFrom(topShelfStash)
            }
            PackSku.DEALER_EXOTIC_DROP -> {
                result += pickFrom(midsStash)
                result += pickFrom(topShelfStash)
                result += pickFrom(topShelfStash)
                result += pickFrom(exoticFlower.ifEmpty { exoticStashPool })
                result += pickFrom(exoticDab.ifEmpty { exoticStashPool })
            }
        }
        return result
    }
}
