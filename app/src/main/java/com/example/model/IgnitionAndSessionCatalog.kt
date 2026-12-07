package com.example.model

private fun sup(
    id: String,
    name: String,
    rarity: SeshRarity,
    kind: SupplyKind,
    bonus: Int,
    label: String,
    desc: String,
    style: String
) = SeshCard(
    id = id, name = name, category = SeshCategory.SUPPLY, rarity = rarity,
    supplyKind = kind, bonusPoints = bonus, specialEffectLabel = label,
    description = desc, artStyleTag = style
)

private fun env(
    id: String,
    name: String,
    rarity: SeshRarity,
    scope: EnvironmentScope,
    kind: EnvironmentKind,
    bonus: Int,
    label: String,
    desc: String,
    style: String
) = SeshCard(
    id = id, name = name, category = SeshCategory.ENVIRONMENT, rarity = rarity,
    environmentScope = scope, environmentKind = kind, bonusPoints = bonus,
    specialEffectLabel = label, description = desc, artStyleTag = style
)

private fun acc(
    id: String,
    name: String,
    rarity: SeshRarity,
    kind: AccessoryKind,
    label: String,
    desc: String,
    style: String
) = SeshCard(
    id = id, name = name, category = SeshCategory.ACCESSORY, rarity = rarity,
    accessoryKind = kind, specialEffectLabel = label, description = desc, artStyleTag = style
)

private fun eff(
    id: String,
    name: String,
    rarity: SeshRarity,
    kind: EffectKind,
    label: String,
    desc: String,
    style: String
) = SeshCard(
    id = id, name = name, category = SeshCategory.EFFECT, rarity = rarity,
    effectKind = kind, specialEffectLabel = label, description = desc, artStyleTag = style
)

object IgnitionAndSessionCatalog {
    val cards: List<SeshCard> = listOf(
        // ==================== LIGHTERS (16 Qualities & Styles) ====================
        sup("sesh_lighter_common", "Classic Flint Lighter", SeshRarity.COMMON, SupplyKind.LIGHTER, 0, "Lights prepared Bowl or Joint", "Essential spark to light your Bong, Hand Pipe, or Joint.", "LTR_FLINT:CORAL"),
        sup("sesh_lighter_c_lime", "Electric-Lime Disposable Lighter", SeshRarity.COMMON, SupplyKind.LIGHTER, 1, "Lights Bowl or Joint • +1 pt", "Bright neon lime pocket lighter everyone tries to pocket.", "LTR_FLINT:LIME"),
        sup("sesh_lighter_c_cobalt", "Cobalt Corner-Store Bic", SeshRarity.COMMON, SupplyKind.LIGHTER, 2, "Lights Bowl or Joint • +2 pts", "Dependable blue pocket spark.", "LTR_FLINT:BLUE"),
        sup("sesh_lighter_c_white", "Lucky White Classic Lighter", SeshRarity.COMMON, SupplyKind.LIGHTER, 1, "Lights Bowl or Joint • +1 pt", "Bold choice — proves superstition wrong.", "LTR_FLINT:WHITE"),
        sup("sesh_lighter_uncommon", "Hemp-Wick Wrapped Lighter", SeshRarity.UNCOMMON, SupplyKind.LIGHTER, 6, "Lights Bowl/Joint • +6 clean-burn pts", "Beeswax hemp wick gives cleaner flavor and +6 pts on light.", "LTR_FLINT:HEMP"),
        sup("sesh_lighter_u_clipper", "Refillable Poker Clipper", SeshRarity.UNCOMMON, SupplyKind.LIGHTER, 5, "Lights Bowl/Joint • +5 pts", "Pull-out flint poker doubles as a bowl packer.", "LTR_CLIPPER:PINK"),
        sup("sesh_lighter_u_rasta", "Rasta-Wrapped Clipper", SeshRarity.UNCOMMON, SupplyKind.LIGHTER, 6, "Lights Bowl/Joint • +6 pts", "Classic rasta print cylinder lighter.", "LTR_CLIPPER:RASTA"),
        sup("sesh_lighter_u_jet_soft", "Angled Pipe-Flame Lighter", SeshRarity.UNCOMMON, SupplyKind.LIGHTER, 7, "Lights Bowl/Joint • +7 pts", "Tilted nozzle aims cleanly into deep bong bowls.", "LTR_CLIPPER:GOLD"),
        sup("sesh_lighter_rare", "Brushed Brass Windproof Flip", SeshRarity.RARE, SupplyKind.LIGHTER, 10, "Lights Bowl/Joint • +10 pts", "Iconic flip-top windproof chimney flame.", "LTR_FLIP:BRASS"),
        sup("sesh_lighter_r_plasma", "Dual-Arc Plasma Zapper", SeshRarity.RARE, SupplyKind.LIGHTER, 11, "Lights Bowl/Joint • +11 pts", "Butane-free purple electric arc ignores breezes.", "LTR_PLASMA:VIOLET"),
        sup("sesh_lighter_r_chrome", "Engraved Leaf Silver Flip", SeshRarity.RARE, SupplyKind.LIGHTER, 10, "Lights Bowl/Joint • +10 pts", "Mirror-chrome flip lighter engraved with twin leaves.", "LTR_FLIP:SILVER"),
        sup("sesh_lighter_r_quartz_wand", "Glow-Tip Glass Soldering Wand", SeshRarity.RARE, SupplyKind.LIGHTER, 12, "Lights Bowl/Joint • +12 pts", "Pure flameless quartz heat preserves 100% flower terps.", "LTR_PLASMA:CYAN"),
        sup("sesh_lighter_h_dragon", "24K Dragon Engraved Flip", SeshRarity.HEADY, SupplyKind.LIGHTER, 15, "Lights Bowl/Joint • +15 pts", "Collector-grade gold flip lighter with emerald inlay.", "LTR_FLIP:HEADY_GOLD"),
        sup("sesh_lighter_h_opal_plasma", "Opal-Set Tesla Arc Lighter", SeshRarity.HEADY, SupplyKind.LIGHTER, 16, "Lights Bowl/Joint • +16 pts", "Custom iridescent violet plasma arc.", "LTR_PLASMA:HEADY_PURPLE"),
        sup("sesh_lighter_h_glass_wand", "Heady Dichro Herb Iron", SeshRarity.HEADY, SupplyKind.LIGHTER, 15, "Lights Bowl/Joint • +15 pts", "Heady worked-glass handle ceramic herb lighter.", "LTR_CLIPPER:HEADY_NEON"),
        sup("sesh_lighter_h_king_wick", "Royal Gold Beeswax Dispenser", SeshRarity.HEADY, SupplyKind.LIGHTER, 14, "Lights Bowl/Joint • +14 pts", "Refillable brass spool wrapped in organic gold beeswax.", "LTR_FLIP:HEADY_GREEN"),

        // ==================== TORCHES (16 Qualities & Styles — Refillable Fuel by Rarity) ====================
        sup("sesh_torch_common", "Pocket Butane Torch", SeshRarity.COMMON, SupplyKind.TORCH, 0, "2 uses • Refillable with Butane", "Common Torch holds 2 heat uses before needing a 1-turn Butane refill.", "TRC_POCKET:AQUA"),
        sup("sesh_torch_c_mini_red", "Crimson Micro-Jet Torch", SeshRarity.COMMON, SupplyKind.TORCH, 2, "2 uses • +2 pts • Refillable", "Compact single-jet torch (2 uses before 1-turn Butane refill, +2 dab pts).", "TRC_POCKET:RED"),
        sup("sesh_torch_c_yellow", "Hazard-Yellow Utility Torch", SeshRarity.COMMON, SupplyKind.TORCH, 3, "2 uses • +3 pts • Refillable", "Sturdy mini torch holding 2 uses before refill (+3 pts when dabbed).", "TRC_POCKET:GOLD"),
        sup("sesh_torch_c_clear_tank", "See-Through Fuel Tank Torch", SeshRarity.COMMON, SupplyKind.TORCH, 2, "2 uses • +2 pts • Refillable", "Windowed butane tank holding 2 uses before needing Butane (+2 pts).", "TRC_POCKET:SMOKE"),
        sup("sesh_torch_u_culinary", "Chef Creme-Brulee Pro Torch", SeshRarity.UNCOMMON, SupplyKind.TORCH, 5, "3 uses • +5 pts • Refillable", "Uncommon wide-tank torch holding 3 heat uses before refill (+5 dab pts).", "TRC_ANGLE:SLATE"),
        sup("sesh_torch_u_neon_blue", "Ice-Blue Ergonomic Trigger Torch", SeshRarity.UNCOMMON, SupplyKind.TORCH, 6, "3 uses • +6 pts • Refillable", "Grip-molded trigger jet holding 3 uses before refill (+6 dab pts).", "TRC_ANGLE:BLUE"),
        sup("sesh_torch_u_slime", "Toxic-Green Dual-Flame Torch", SeshRarity.UNCOMMON, SupplyKind.TORCH, 7, "3 uses • +7 pts • Refillable", "Twin parallel jets holding 3 uses before refill (+7 dab pts).", "TRC_ANGLE:SLIME"),
        sup("sesh_torch_u_purple", "Ultraviolet Pocket Blaster", SeshRarity.UNCOMMON, SupplyKind.TORCH, 6, "3 uses • +6 pts • Refillable", "Metallic purple blaster holding 3 heat uses before refill (+6 dab pts).", "TRC_POCKET:PURPLE"),
        sup("sesh_torch_rare", "Blazer Big Shot Torch", SeshRarity.RARE, SupplyKind.TORCH, 8, "5 uses • +8 pts • Refillable", "Rare pro tank holding 5 heat uses before needing a 1-turn Butane refill (+8 pts).", "TRC_PRO:GOLD"),
        sup("sesh_torch_r_blazer_neon", "Neon Green Blazer GT8000", SeshRarity.RARE, SupplyKind.TORCH, 10, "5 uses • +10 pts • Refillable", "Iconic anodized green Big Shot with 5-use fuel capacity (+10 dab pts).", "TRC_PRO:NEON"),
        sup("sesh_torch_r_vector", "Vector Nitro Dual-Jet", SeshRarity.RARE, SupplyKind.TORCH, 11, "5 uses • +11 pts • Refillable", "Heavy chrome dual-flame tabletop torch with 5-use tank (+11 dab pts).", "TRC_DUAL:SILVER"),
        sup("sesh_torch_r_carbon", "Carbon-Fiber Race Torch", SeshRarity.RARE, SupplyKind.TORCH, 12, "5 uses • +12 pts • Refillable", "Carbon-wrapped high-output nozzle with 5-use fuel tank (+12 dab pts).", "TRC_PRO:CARBON"),
        sup("sesh_torch_h_24k_blazer", "24K Gold-Plated Big Shot", SeshRarity.HEADY, SupplyKind.TORCH, 16, "7 uses • +16 pts • Refillable", "Heady 24K gold tank holds 7 heat uses before refill (+16 dab pts).", "TRC_PRO:HEADY_GOLD"),
        sup("sesh_torch_h_custom_marble", "Opal-Inlaid Custom Torch", SeshRarity.HEADY, SupplyKind.TORCH, 17, "7 uses • +17 pts • Refillable", "Hand-worked dichro shield guarding a 7-use turbo tank (+17 dab pts).", "TRC_DUAL:HEADY_PURPLE"),
        sup("sesh_torch_h_blazer_pink", "Sakura Splatter Big Shot", SeshRarity.HEADY, SupplyKind.TORCH, 15, "7 uses • +15 pts • Refillable", "Limited artist-splatter Blazer holding 7 heat uses (+15 dab pts).", "TRC_PRO:HEADY_PINK"),
        sup("sesh_torch_h_twin_turbine", "Twin-Turbine Master Burner", SeshRarity.HEADY, SupplyKind.TORCH, 18, "7 uses • +18 pts • Refillable", "Dual-burner 7-use giant reservoir for monster slurper dabs (+18 pts).", "TRC_DUAL:HEADY_CYAN"),

        // ==================== ROLLING PAPERS (16 Styles) ====================
        sup("sesh_papers_common", "1¼ Classic Rolling Papers", SeshRarity.COMMON, SupplyKind.PAPERS, 0, "2-turn roll • 3-turn lit joint", "Roll with ground flower (2 turns). Burns for 3 active hit turns.", "PPR_STD:WHITE"),
        sup("sesh_papers_c_unbleached", "Unbleached Kraft 1¼ Papers", SeshRarity.COMMON, SupplyKind.PAPERS, 1, "+1 pt per joint hit (3 turns)", "Natural tan unbleached slow-burn papers.", "PPR_STD:HEMP"),
        sup("sesh_papers_c_king", "King-Size Party Pack", SeshRarity.COMMON, SupplyKind.PAPERS, 2, "+2 pts per joint hit (3 turns)", "Extra-long white papers for bigger cones.", "PPR_KING:WHITE"),
        sup("sesh_papers_c_bamboo", "Crisp Bamboo Rolling Sheets", SeshRarity.COMMON, SupplyKind.PAPERS, 2, "+2 pts per joint hit (3 turns)", "Smooth plant-fiber papers that ash clean white.", "PPR_STD:BAMBOO"),
        sup("sesh_papers_uncommon", "Organic Hemp King Slims", SeshRarity.UNCOMMON, SupplyKind.PAPERS, 4, "+4 pts per joint hit (3 turns)", "Slow even hemp burn adding +4 pts to each of your 3 hits.", "PPR_KING:HEMP"),
        sup("sesh_papers_u_blueberry", "Blueberry Terp-Infused Papers", SeshRarity.UNCOMMON, SupplyKind.PAPERS, 5, "+5 pts per joint hit (3 turns)", "Sweet berry-printed papers brightening every puff.", "PPR_STD:BLUE"),
        sup("sesh_papers_u_pineapple", "Pineapple Express Hemp Wraps", SeshRarity.UNCOMMON, SupplyKind.PAPERS, 5, "+5 pts per joint hit (3 turns)", "Juicy tropical slow-burn wraps.", "PPR_KING:GOLD"),
        sup("sesh_papers_u_clear", "Crystal Clear Cellulose Papers", SeshRarity.UNCOMMON, SupplyKind.PAPERS, 6, "+6 pts per joint hit (3 turns)", "Transparent plant cellulose lets you watch the flower burn.", "PPR_CONE:CLEAR"),
        sup("sesh_papers_rare", "Ultra-Thin Rice Cones", SeshRarity.RARE, SupplyKind.PAPERS, 8, "+8 pts per joint hit (3 turns)", "Zero paper taste — lets pure exotic flavor shine.", "PPR_CONE:RICE"),
        sup("sesh_papers_r_rose", "Hand-Rolled Pink Rose Blunts", SeshRarity.RARE, SupplyKind.PAPERS, 9, "+9 pts per joint hit (3 turns)", "Real fragrant rose-petal cones for royal burns.", "PPR_CONE:ROSE"),
        sup("sesh_papers_r_palm", "Cordia Palm Leaf Corn-Husk Roll", SeshRarity.RARE, SupplyKind.PAPERS, 10, "+10 pts per joint hit (3 turns)", "Thick slow-burning natural palm leaf with corn-husk filter.", "PPR_KING:EMERALD"),
        sup("sesh_papers_r_black_ethereal", "Raw Black Ultra-Thin Reserve", SeshRarity.RARE, SupplyKind.PAPERS, 9, "+9 pts per joint hit (3 turns)", "Double-pressed paper thin enough to see straight through.", "PPR_KING:DARK"),
        sup("sesh_papers_heady", "24K Gold-Leaf Reserve Papers", SeshRarity.HEADY, SupplyKind.PAPERS, 14, "+14 pts per joint hit (3 turns)", "Ultra-luxe gold leaf papers for massive 3-turn joint scores.", "PPR_BOX:GOLD"),
        sup("sesh_papers_h_hash_hole", "Rosin-Core Hash Hole Cone", SeshRarity.HEADY, SupplyKind.PAPERS, 16, "+16 pts per joint hit (3 turns)", "Pre-lined with a center donut snake for insane clouds.", "PPR_BOX:PURPLE"),
        sup("sesh_papers_h_glass_tip", "Heady Glass-Tipped Reserve Roll", SeshRarity.HEADY, SupplyKind.PAPERS, 15, "+15 pts per joint hit (3 turns)", "Reusable worked spiral glass crutch + ultra-thin rice sheet.", "PPR_BOX:CYAN"),
        sup("sesh_papers_h_platinum", "Platinum-Foil Celebratory Cone", SeshRarity.HEADY, SupplyKind.PAPERS, 15, "+15 pts per joint hit (3 turns)", "Shimmering silver-leaf collector cone.", "PPR_BOX:SILVER"),

        // ==================== BUTANE REFILLS (8 Variants — 1-Turn Refill) ====================
        sup("sesh_butane_common", "Refined 11x Butane Can", SeshRarity.COMMON, SupplyKind.BUTANE, 0, "1-turn Torch refill", "Takes 1 turn to refill your equipped Torch back to full fuel capacity.", "BTN:RED"),
        sup("sesh_butane_c_5x", "Standard 5x Torch Fuel", SeshRarity.COMMON, SupplyKind.BUTANE, 0, "1-turn Torch refill", "Everyday butane canister (1 turn to refill your equipped Torch).", "BTN:BLUE"),
        sup("sesh_butane_c_mini", "Travel-Size Butane Canister", SeshRarity.COMMON, SupplyKind.BUTANE, 0, "1-turn Torch refill", "Pocket refill can (takes 1 turn to refill your Torch).", "BTN:LIME"),
        sup("sesh_butane_u_14x", "14x Ultra-Pure Cryo Butane", SeshRarity.UNCOMMON, SupplyKind.BUTANE, 3, "1-turn refill • +3 dab pts", "Zero-clogging fuel: refills Torch in 1 turn & adds +3 pts on next dab.", "BTN:GOLD"),
        sup("sesh_butane_u_green", "Eco-Clean Propane/Butane Mix", SeshRarity.UNCOMMON, SupplyKind.BUTANE, 4, "1-turn refill • +4 dab pts", "Crisp cyan burn: refills Torch in 1 turn (+4 pts on next dab).", "BTN:EMERALD"),
        sup("sesh_butane_r_zero", "Zero-Impurity Lab Grade Fuel", SeshRarity.RARE, SupplyKind.BUTANE, 6, "1-turn refill • +6 dab pts", "Lab-grade fuel: refills Torch in 1 turn (+6 pts on next dab).", "BTN:PURPLE"),
        sup("sesh_butane_r_blazer", "Blazer Factory Reserve Can", SeshRarity.RARE, SupplyKind.BUTANE, 7, "1-turn refill • +7 dab pts", "Tuned for pro torches: refills Torch in 1 turn (+7 pts on next dab).", "BTN:NEON"),
        sup("sesh_butane_h_platinum", "99.999% N-Butane Gold Tank", SeshRarity.HEADY, SupplyKind.BUTANE, 10, "1-turn refill • +10 dab pts", "Collector-grade pressurized gas: refills Torch in 1 turn (+10 dab pts).", "BTN:HEADY"),

        // ==================== HOTBOX ENVIRONMENTS (16 Spots) ====================
        env("sesh_env_car", "Hotboxed Sedan (Car)", SeshRarity.UNCOMMON, EnvironmentScope.SINGLE_PLAYER, EnvironmentKind.CAR, 0, "Self-Only • Hit 1:+0, Hit 2:+10, Hit 3:+20...", "Single-player hotbox. Every consecutive hit adds +10 more bonus pts!", "ENV_CAR:BLUE"),
        env("sesh_env_van", "Shag-Carpet Camper Van", SeshRarity.RARE, EnvironmentScope.SINGLE_PLAYER, EnvironmentKind.CAR, 0, "Self-Only • Escalating +10 per hit", "Rolled-up windows & retro van seats trap thick clouds.", "ENV_CAR:GOLD"),
        env("sesh_env_closet", "Walk-In Closet", SeshRarity.UNCOMMON, EnvironmentScope.SINGLE_PLAYER, EnvironmentKind.WALK_IN_CLOSET, 10, "Self-Only • +10 pts on every Joint hit", "Tight personal hotbox amplifying every Joint hit by +10 pts.", "ENV_CLOSET:TEAL"),
        env("sesh_env_sauna_closet", "Cedar Coat Closet", SeshRarity.RARE, EnvironmentScope.SINGLE_PLAYER, EnvironmentKind.WALK_IN_CLOSET, 14, "Self-Only • +14 pts on every Joint hit", "Cramped cedar hideaway locking in sweet joint smoke.", "ENV_CLOSET:GOLD"),
        env("sesh_env_hammock", "Backyard Hammock", SeshRarity.RARE, EnvironmentScope.SINGLE_PLAYER, EnvironmentKind.BACKYARD_HAMMOCK, 8, "Self-Only • +8 Flower & blocks wind", "Breezy chill spot sheltering your flower hits (+8 pts).", "ENV_HAMMOCK:CORAL"),
        env("sesh_env_treehouse", "Canopy Treehouse Hammock", SeshRarity.HEADY, EnvironmentScope.SINGLE_PLAYER, EnvironmentKind.BACKYARD_HAMMOCK, 13, "Self-Only • +13 Flower & blocks wind", "Elevated sunny treetop hideaway safe from wind gusts.", "ENV_HAMMOCK:HEADY"),
        env("sesh_env_dab_mat", "Terp Cave Dab Station", SeshRarity.RARE, EnvironmentScope.SINGLE_PLAYER, EnvironmentKind.DAB_STATION_MAT, 14, "Self-Only • +14 pts on all Dabs", "Personal quartz station boosting all dabs by +14 pts.", "ENV_TERPCAVE:PURPLE"),
        env("sesh_env_lab_mat", "Glass-Collector Terp Bar", SeshRarity.HEADY, EnvironmentScope.SINGLE_PLAYER, EnvironmentKind.DAB_STATION_MAT, 18, "Self-Only • +18 pts on all Dabs", "Heated mood-mat bar elevating every rosin dab.", "ENV_TERPCAVE:HEADY"),
        env("sesh_env_living_room", "Living Room Couch", SeshRarity.COMMON, EnvironmentScope.BOTH_PLAYERS, EnvironmentKind.LIVING_ROOM, 10, "Shared • Clears solo • +10 Bong/Rig", "Shared Living Room overrides solo envs. Both get +10 on Bong/Rig.", "ENV_LIVING:GREEN"),
        env("sesh_env_penthouse", "Penthouse Sectional Couch", SeshRarity.RARE, EnvironmentScope.BOTH_PLAYERS, EnvironmentKind.LIVING_ROOM, 14, "Shared • Clears solo • +14 Bong/Rig", "Deep velvet couch with lava lamps glowing across the arena.", "ENV_LIVING:GOLD"),
        env("sesh_env_rooftop", "Windy Rooftop Patio", SeshRarity.RARE, EnvironmentScope.BOTH_PLAYERS, EnvironmentKind.ROOFTOP_PATIO, 15, "Shared • +15 Dabs • Unshielded Joints -6", "Shared skyline spot: dabs thrive (+15), unshielded joints lose 6 pts.", "ENV_ROOFTOP:INDIGO"),
        env("sesh_env_skybar", "Skyline Penthouse Terrace", SeshRarity.HEADY, EnvironmentScope.BOTH_PLAYERS, EnvironmentKind.ROOFTOP_PATIO, 19, "Shared • +19 Dabs • Unshielded Joints -6", "High-altitude city lights fueling giant low-temp rigs.", "ENV_ROOFTOP:HEADY"),
        env("sesh_env_basement", "Velvet Basement Lounge", SeshRarity.UNCOMMON, EnvironmentScope.BOTH_PLAYERS, EnvironmentKind.BASEMENT_LOUNGE, 8, "Shared • Clears solo • +8 pts all hits", "Cozy shared smoke lounge giving both players +8 pts per hit.", "ENV_BASEMENT:PINK"),
        env("sesh_env_arcade", "Retro Neon Arcade Lounge", SeshRarity.RARE, EnvironmentScope.BOTH_PLAYERS, EnvironmentKind.BASEMENT_LOUNGE, 12, "Shared • Clears solo • +12 pts all hits", "Blacklights & retro neon booths boost every sesh hit.", "ENV_BASEMENT:CYAN"),
        env("sesh_env_festival", "Mainstage Festival Lawn", SeshRarity.RARE, EnvironmentScope.BOTH_PLAYERS, EnvironmentKind.FESTIVAL_LAWN, 11, "Shared • Clears solo • +11 pts all hits", "Open-air grass & laser lights uniting the whole crowd.", "ENV_FESTIVAL:MAGENTA"),
        env("sesh_env_vip_tent", "Headliner VIP Grass Lounge", SeshRarity.HEADY, EnvironmentScope.BOTH_PLAYERS, EnvironmentKind.FESTIVAL_LAWN, 15, "Shared • Clears solo • +15 pts all hits", "Backstage turf & stage smoke boosting both players.", "ENV_FESTIVAL:HEADY"),

        // ==================== ACCESSORIES (12 Defensive Variants) ====================
        acc("sesh_acc_wind_shield", "Joint Wind-Guard Sleeve", SeshRarity.UNCOMMON, AccessoryKind.WIND_SHIELD, "Equip to Joint • Blocks Put Out Joint", "Attaches in Center Field to block wind-based Put Out Joint cards.", "ACC_WIND:CYAN"),
        acc("sesh_acc_wind_tip", "Glass Wind-Dome Filter Tip", SeshRarity.RARE, AccessoryKind.WIND_SHIELD, "Equip to Joint • Blocks Put Out Joint", "Aerodynamic glass shell protecting your lit cone.", "ACC_WIND:GOLD"),
        acc("sesh_acc_wind_hood", "Metal Joint Snuffer-Guard", SeshRarity.COMMON, AccessoryKind.WIND_SHIELD, "Equip to Joint • Blocks Put Out Joint", "Perforated metal mesh shields your cherry from gusts.", "ACC_WIND:SILVER"),
        acc("sesh_acc_silicone_bumper", "Silicone Glass Bumper", SeshRarity.UNCOMMON, AccessoryKind.SILICONE_BUMPER, "Equip to Glass • Blocks 1 Break Glass", "Cushions your Bong/Rig/Banger/Slurper against 1 Break Glass attack.", "ACC_BUMP:ORANGE"),
        acc("sesh_acc_cork_mat", "Cork Mood-Mat Base Pad", SeshRarity.COMMON, AccessoryKind.SILICONE_BUMPER, "Equip to Glass • Blocks 1 Break Glass", "Shock-absorbing cork base prevents accidental tip-overs.", "ACC_BUMP:TAN"),
        acc("sesh_acc_kevlar_sleeve", "Padded Pelican Guard Ring", SeshRarity.RARE, AccessoryKind.SILICONE_BUMPER, "Equip to Glass • Blocks 1 Break Glass", "Heavy-duty shock bumper protecting prized glass.", "ACC_BUMP:PURPLE"),
        acc("sesh_acc_carb_cap", "Bubble Carb Cap Dome", SeshRarity.UNCOMMON, AccessoryKind.CARB_CAP, "Equip to Dab • Blocks 1 Table Hazard", "Covers exposed dab on Dab Tool or Terp Slurper against hazards.", "ACC_CAP:AQUA"),
        acc("sesh_acc_spinner_cap", "Opal Vortex Spinner Cap", SeshRarity.RARE, AccessoryKind.CARB_CAP, "Equip to Dab • Blocks 1 Table Hazard", "Keeps dust & cat hair clean off your quartz dish.", "ACC_CAP:GOLD"),
        acc("sesh_acc_silicone_stand", "Magnetic Dab Tool Cap", SeshRarity.COMMON, AccessoryKind.CARB_CAP, "Equip to Dab • Blocks 1 Table Hazard", "Protective silicone sleeve guarding prepped concentrates.", "ACC_CAP:GREEN"),
        acc("sesh_acc_moisture_pack", "62% Terp Moisture Pack", SeshRarity.UNCOMMON, AccessoryKind.MOISTURE_PACK, "Equip to Flower • Blocks 1 Dead Weed", "Keeps your ground flower & bowls fresh, blocking Dead Weed.", "ACC_MOIST:GREEN"),
        acc("sesh_acc_hydro_stone", "Terracotta Hydro-Stone Seal", SeshRarity.COMMON, AccessoryKind.MOISTURE_PACK, "Equip to Flower • Blocks 1 Dead Weed", "Rehydrates crispy bud & blocks Dead Weed.", "ACC_MOIST:TAN"),
        acc("sesh_acc_uv_vault", "UV Stash-Vault Jar", SeshRarity.RARE, AccessoryKind.MOISTURE_PACK, "Equip to Flower • Blocks 1 Dead Weed", "Airtight UV shield locking in fresh flower terps.", "ACC_MOIST:VIOLET"),

        // ==================== DISRUPTION EFFECTS (12 Variants) ====================
        eff("sesh_eff_break_glass", "Butterfingers! Break Glass", SeshRarity.RARE, EffectKind.BREAK_GLASS, "Shatters non-Heady glass", "Destroys opponent's non-Heady glass piece. Unbreakable Heady glass is safe.", "EFF_BREAK:AQUA"),
        eff("sesh_eff_elbow_knock", "Clumsy Elbow Knock!", SeshRarity.RARE, EffectKind.BREAK_GLASS, "Shatters non-Heady glass", "Knocks opponent's non-Heady glass straight off the table!", "EFF_BREAK:RED"),
        eff("sesh_eff_tile_drop", "Concrete Tile Drop!", SeshRarity.UNCOMMON, EffectKind.BREAK_GLASS, "Shatters non-Heady glass", "Gravity claims another everyday clear piece.", "EFF_BREAK:GOLD"),
        eff("sesh_eff_table_hazard", "Cat Hair on the Dab Mat", SeshRarity.UNCOMMON, EffectKind.TABLE_DAB_HAZARD, "Destroys exposed Dab", "Ruins exposed dab on opponent's table. Loaded Banger dabs are shielded!", "EFF_HAZARD:YELLOW"),
        eff("sesh_eff_carpet_drop", "Carpet Fuzz Disaster!", SeshRarity.COMMON, EffectKind.TABLE_DAB_HAZARD, "Destroys exposed Dab", "Dab tool rolled into carpet lint — ruined!", "EFF_HAZARD:BROWN"),
        eff("sesh_eff_dog_tail", "Dog Tail Mat Swipe!", SeshRarity.UNCOMMON, EffectKind.TABLE_DAB_HAZARD, "Destroys exposed Dab", "Happy tail knocks exposed rosin straight off the tool.", "EFF_HAZARD:ORANGE"),
        eff("sesh_eff_put_out_joint", "Sudden Gust of Wind", SeshRarity.UNCOMMON, EffectKind.PUT_OUT_JOINT, "Extinguishes lit Joint", "Puts out an active lit Joint unless protected by a Wind Shield.", "EFF_WIND:CYAN"),
        eff("sesh_eff_ac_blast", "AC Vent Cross-Breeze", SeshRarity.COMMON, EffectKind.PUT_OUT_JOINT, "Extinguishes lit Joint", "Strong fan gust snuffs out any unshielded cherry.", "EFF_WIND:BLUE"),
        eff("sesh_eff_dead_weed", "Dead Weed Curse", SeshRarity.RARE, EffectKind.DEAD_WEED, "Flower hit scores 0 pts", "Turns opponent's active flower dead — yielding 0 points on hit.", "EFF_DEAD:GRAY"),
        eff("sesh_eff_dry_crumble_curse", "Bone-Dry Hay Curse", SeshRarity.UNCOMMON, EffectKind.DEAD_WEED, "Flower hit scores 0 pts", "Harsh dry leaf curse zeroes out opponent's next bowl/joint.", "EFF_DEAD:OLIVE"),
        eff("sesh_eff_forgot_torch", "Forgot to Refill Torch", SeshRarity.RARE, EffectKind.FORGOT_REFILL_TORCH, "Ends heat-up; needs Butane/Torch", "Cuts off opponent's dab heat-up until they refill or swap torch.", "EFF_TORCH:CORAL"),
        eff("sesh_eff_click_no_spark", "Click-Click Empty Nozzle!", SeshRarity.UNCOMMON, EffectKind.FORGOT_REFILL_TORCH, "Ends heat-up; needs Butane/Torch", "Piezo clicks empty — opponent must refuel with Butane or new Torch.", "EFF_TORCH:ORANGE")
    )
}
