package com.example.model

enum class DeckPile {
    STASH,
    SESH
}

enum class StrainKind(val displayName: String) {
    FLOWER("Flower"),
    CONCENTRATE("Concentrate")
}

enum class StrainRarity(
    val displayName: String,
    val tierLabel: String,
    val communityNote: String
) {
    BOOF("Boof", "Tier 1", "Harsh brick weed, trim shatter & reggie shake — lowest yield."),
    MIDS("Mids", "Tier 2", "Serviceable everyday dispensary pick — moderate yield."),
    TOP_SHELF("Top Shelf", "Tier 3", "Crowd-favorite dispensary top shelf — high yield."),
    EXOTIC("Exotics", "Tier 4", "Terp-hunter grail & hype drop — highest yield.")
}

enum class ConcentrateFormat(val displayName: String, val textureNote: String) {
    SHATTER("Shatter", "Glass-like, brittle amber snap"),
    WAX_BUDDER("Wax / Budder", "Soft, creamy & whipped butter"),
    CRUMBLE("Crumble", "Dry, porous honeycomb texture"),
    TERP_SUGAR("Terp Sugar", "Wet granular crystals in terp glaze"),
    LIVE_RESIN("Live Resin", "Fresh-frozen, loud terp-forward extract"),
    LIVE_ROSIN("Live Rosin", "Solventless heat & pressure cold-cure"),
    FRESH_PRESS("Fresh Press Rosin", "Glassy taffy snap straight off the press"),
    SOLVENTLESS_JAM("Solventless Jam", "Warm-cured bubbling berry-jam consistency"),
    FULL_MELT_HASH("Full-Melt Bubble Hash", "6-star ice-water washed trichome heads"),
    PIATELLA_HASH("Piatella Cured Hash", "Aged cold-cured full-melt hash slab"),
    DRY_SIFT_ROSIN("Dry Sift Rosin", "Static-sifted golden trichome press"),
    DIAMONDS_SAUCE("Diamonds & Sauce", "Crystalline THCA boulders in terp sauce")
}

enum class SeshRarity(
    val displayName: String,
    val tierNumber: Int,
    val isUnbreakable: Boolean,
    val visualStyleLabel: String
) {
    COMMON("Common", 1, false, "Standard Clear / Everyday"),
    UNCOMMON("Uncommon", 2, false, "Tinted / Worked Accent"),
    RARE("Rare", 3, false, "Dichroic Artisan Pro"),
    HEADY("Heady", 4, true, "Unbreakable Heady Masterwork")
}

enum class SeshCategory(val displayName: String) {
    SUPPLY("Supply"),
    ENVIRONMENT("Environment"),
    ACCESSORY("Accessory"),
    EFFECT("Effect")
}

enum class SupplyKind(val displayName: String) {
    BONG("Bong"),
    HAND_PIPE("Hand Pipe"),
    RIG("Dab Rig"),
    NECTAR_COLLECTOR("Nectar Collector"),
    BANGER("Quartz Banger"),
    TERP_SLURPER("Terp Slurper"),
    PAPERS("Rolling Papers"),
    LIGHTER("Lighter"),
    TORCH("Torch"),
    BUTANE("Butane Refill")
}

enum class EnvironmentScope(val displayName: String) {
    SINGLE_PLAYER("Single-Player (Self)"),
    BOTH_PLAYERS("Both-Players (Shared)")
}

enum class EnvironmentKind(val displayName: String) {
    CAR("Hotboxed Car"),
    WALK_IN_CLOSET("Walk-In Closet"),
    BACKYARD_HAMMOCK("Backyard Hammock"),
    DAB_STATION_MAT("Dab Station Mat"),
    LIVING_ROOM("Living Room"),
    ROOFTOP_PATIO("Rooftop Patio"),
    BASEMENT_LOUNGE("Basement Lounge"),
    FESTIVAL_LAWN("Festival Lawn")
}

enum class AccessoryKind(val displayName: String, val targetDescription: String) {
    WIND_SHIELD("Wind Shield", "Joint (Pre-Light) — Blocks Put Out Joint"),
    SILICONE_BUMPER("Silicone Bumper", "Glass Setup — Blocks 1 Break Glass"),
    CARB_CAP("Carb Cap Shield", "Dab Tool / Slurper — Blocks 1 Dab Hazard"),
    MOISTURE_PACK("Moisture Pack", "Flower Setup — Blocks 1 Dead Weed")
}

enum class EffectKind(val displayName: String, val targetDescription: String) {
    BREAK_GLASS("Break Glass", "Shatters non-Heady glass piece (+ loaded banger dab)"),
    TABLE_DAB_HAZARD("Table Dab Hazard", "Destroys exposed dab on Dab Tool or Terp Slurper"),
    PUT_OUT_JOINT("Put Out Joint", "Extinguishes opponent's lit Joint unless Wind Shielded"),
    DEAD_WEED("Dead Weed", "Marks opponent's active flower Dead (0 pts next hit)"),
    FORGOT_REFILL_TORCH("Forgot to Refill Torch", "Cancels active heat-up & requires Butane/new Torch")
}

sealed interface SmokeOffCard {
    val id: String
    val name: String
    val pile: DeckPile
    val description: String
    val artStyleTag: String
}

data class StashCard(
    override val id: String,
    override val name: String,
    val strainKind: StrainKind,
    val rarity: StrainRarity,
    val basePoints: Int,
    val concentrateFormat: ConcentrateFormat? = null,
    val terpProfile: String,
    override val description: String,
    override val artStyleTag: String = ""
) : SmokeOffCard {
    override val pile: DeckPile = DeckPile.STASH
}

data class SeshCard(
    override val id: String,
    override val name: String,
    val category: SeshCategory,
    val rarity: SeshRarity,
    val supplyKind: SupplyKind? = null,
    val bonusPoints: Int = 0,
    val specialEffectLabel: String = "",
    val environmentScope: EnvironmentScope? = null,
    val environmentKind: EnvironmentKind? = null,
    val accessoryKind: AccessoryKind? = null,
    val effectKind: EffectKind? = null,
    override val description: String,
    override val artStyleTag: String = ""
) : SmokeOffCard {
    override val pile: DeckPile = DeckPile.SESH
}

data class PreMadeDeck(
    val id: String,
    val name: String,
    val archetypeTag: String,
    val tagline: String,
    val cardIds: List<String>
)

data class DeckValidationResult(
    val totalCount: Int,
    val stashCount: Int,
    val seshCount: Int,
    val headyErrors: List<String>,
    val isCompleteAndValid: Boolean
)

fun SeshCard.torchMaxUses(): Int = when (rarity) {
    SeshRarity.COMMON -> 2
    SeshRarity.UNCOMMON -> 3
    SeshRarity.RARE -> 5
    SeshRarity.HEADY -> 7
}

