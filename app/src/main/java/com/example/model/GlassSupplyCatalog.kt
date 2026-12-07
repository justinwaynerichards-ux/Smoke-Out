package com.example.model

private fun glass(
    id: String,
    name: String,
    rarity: SeshRarity,
    kind: SupplyKind,
    bonus: Int,
    label: String,
    desc: String,
    style: String
) = SeshCard(
    id = id,
    name = name,
    category = SeshCategory.SUPPLY,
    rarity = rarity,
    supplyKind = kind,
    bonusPoints = bonus,
    specialEffectLabel = label,
    description = desc,
    artStyleTag = style
)

object GlassSupplyCatalog {
    val cards: List<SeshCard> = listOf(
        // ==================== BONGS (36 Unique Styles) ====================
        // Common Bongs (9)
        glass("sesh_bong_common", "Clear Beaker Bong", SeshRarity.COMMON, SupplyKind.BONG, 0, "Baseline flower piece", "Everyday clear glass beaker. Fragile against Break Glass.", "BONG_BEAKER:NONE:CLEAR:AQUA"),
        glass("sesh_bong_c_straight", "Classic Clear Straight Tube", SeshRarity.COMMON, SupplyKind.BONG, 1, "+1 pt on bowl hits", "Tall clean-pull straight cylinder tube.", "BONG_STRAIGHT:NONE:CLEAR:ICE"),
        glass("sesh_bong_c_bubble", "Retro Bubble-Base Bong", SeshRarity.COMMON, SupplyKind.BONG, 2, "+2 pts per bowl", "70s round bulb chamber with flared lip.", "BONG_FLASK:NONE:SMOKE:TEAL"),
        glass("sesh_bong_c_acrylic", "Neon Green Pull-Tube", SeshRarity.COMMON, SupplyKind.BONG, 1, "+1 pt per bowl", "Bright lime party-tube style water pipe.", "BONG_STRAIGHT:NONE:LIME:YELLOW"),
        glass("sesh_bong_c_mini_beaker", "Pocket 8-Inch Mini Beaker", SeshRarity.COMMON, SupplyKind.BONG, 2, "+2 pts per bowl", "Compact travel beaker for fast rips.", "BONG_BEAKER:ICE:COBALT:AQUA"),
        glass("sesh_bong_c_amber_neck", "Amber-Lip Grommet Bong", SeshRarity.COMMON, SupplyKind.BONG, 3, "+3 pts per bowl", "Throwback fumed-lip grommet water pipe.", "BONG_FLASK:NONE:AMBER:GOLD"),
        glass("sesh_bong_c_frost_pink", "Bubblegum Frosted Beaker", SeshRarity.COMMON, SupplyKind.BONG, 3, "+3 pts per bowl", "Sandblasted pastel pink party beaker.", "BONG_BEAKER:NONE:PINK:ICE"),
        glass("sesh_bong_c_smoke_flask", "Smoked-Gray Erlenmeyer Bong", SeshRarity.COMMON, SupplyKind.BONG, 2, "+2 pts per bowl", "Tinted charcoal lab-flask beaker.", "BONG_BEAKER:ICE:SMOKE:ORANGE"),
        glass("sesh_bong_c_teal_bent", "Teal Angled-Neck Water Pipe", SeshRarity.COMMON, SupplyKind.BONG, 3, "+3 pts per bowl", "Ergonomic bent-neck everyday beaker.", "BONG_STRAIGHT:ICE:TEAL:LIME"),

        // Uncommon Bongs (9)
        glass("sesh_bong_uncommon", "Ice-Pinch Percolator Bong", SeshRarity.UNCOMMON, SupplyKind.BONG, 6, "+6 pts on every bowl hit", "Smooth chilled pulls add +6 bonus points per bowl.", "BONG_STRAIGHT:ICE:AQUA:PINK"),
        glass("sesh_bong_u_honeycomb", "Triple-Honeycomb Disc Bong", SeshRarity.UNCOMMON, SupplyKind.BONG, 7, "+7 pts per bowl", "Stacked honeycomb diffuser discs aerate every hit.", "BONG_STRAIGHT:HONEYCOMB:BLUE:GOLD"),
        glass("sesh_bong_u_zong", "Zig-Zag Zong Kink Bong", SeshRarity.UNCOMMON, SupplyKind.BONG, 8, "+8 pts per bowl", "Iconic multi-bend neck catches splash & looks wild.", "BONG_ZONG:ICE:GREEN:GOLD"),
        glass("sesh_bong_u_tree8", "8-Arm Tree-Perc Straight Bong", SeshRarity.UNCOMMON, SupplyKind.BONG, 7, "+7 pts per bowl", "Slotted 8-arm tree perc stacks thick creamy milk.", "BONG_STRAIGHT:TREE:EMERALD:AQUA"),
        glass("sesh_bong_u_showerhead", "Slime-Trim Showerhead Beaker", SeshRarity.UNCOMMON, SupplyKind.BONG, 8, "+8 pts per bowl", "Flared showerhead diffuser with neon slime base.", "BONG_BEAKER:SHOWER:SLIME:PURPLE"),
        glass("sesh_bong_u_inline", "Inline Barrel Tube Bong", SeshRarity.UNCOMMON, SupplyKind.BONG, 9, "+9 pts per bowl", "Horizontal inline perc feeds a vertical ice catcher.", "BONG_INLINE:INLINE:COBALT:TEAL"),
        glass("sesh_bong_u_rasta", "Rasta Stripe Ice Beaker", SeshRarity.UNCOMMON, SupplyKind.BONG, 7, "+7 pts per bowl", "Red, gold & green striped party beaker.", "BONG_BEAKER:ICE:RASTA:GOLD"),
        glass("sesh_bong_u_double_bub", "Double-Chamber Cascader", SeshRarity.UNCOMMON, SupplyKind.BONG, 9, "+9 pts per bowl", "Dual stacked water chambers for cool clean hits.", "BONG_DOUBLE:MATRIX:AQUA:CORAL"),
        glass("sesh_bong_u_galaxy", "Cobalt Glow-Dots Beaker", SeshRarity.UNCOMMON, SupplyKind.BONG, 8, "+8 pts per bowl", "Deep cosmic cobalt glass speckled with glowing dots.", "BONG_BEAKER:HONEYCOMB:COSMIC:GOLD"),

        // Rare Bongs (9)
        glass("sesh_bong_rare", "Double-Matrix Dichro Bong", SeshRarity.RARE, SupplyKind.BONG, 14, "+14 pts per bowl (+20 on Exotics)", "Artisanal dichroic glass boosts bowl hits and Exotic terps.", "BONG_FLASK:MATRIX:PURPLE:GOLD"),
        glass("sesh_bong_r_turbine", "Cyclone Turbine Vortex Bong", SeshRarity.RARE, SupplyKind.BONG, 15, "+15 pts per bowl (+21 Exotics)", "Angled turbine disc spins smoke into a cyclone.", "BONG_STRAIGHT:TURBINE:BLUE:CYAN"),
        glass("sesh_bong_r_swiss", "Swiss-Cheese Perc Pillar", SeshRarity.RARE, SupplyKind.BONG, 16, "+16 pts per bowl (+22 Exotics)", "Perforated Swiss lattice cools massive flower rips.", "BONG_SWISS:SWISS:LAVENDER:GOLD"),
        glass("sesh_bong_r_peyote", "Peyote Pillar Pro Tube", SeshRarity.RARE, SupplyKind.BONG, 17, "+17 pts per bowl", "Four vertical recycling glass pillars zero drag.", "BONG_DOUBLE:TREE:GOLD:EMERALD"),
        glass("sesh_bong_r_roor_gold", "24K Gold-Label Beaker", SeshRarity.RARE, SupplyKind.BONG, 15, "+15 pts per bowl", "9mm thick German-style scientific beaker with gold badge.", "BONG_BEAKER:ICE:CLEAR:GOLD"),
        glass("sesh_bong_r_fritted", "Fritted-Disc Milk Machine", SeshRarity.RARE, SupplyKind.BONG, 14, "+14 pts per bowl", "Sintered glass disc stacks thousands of micro-bubbles.", "BONG_INLINE:HONEYCOMB:PINK:AQUA"),
        glass("sesh_bong_r_glycerin", "Freezable Glycerin Coil Bong", SeshRarity.RARE, SupplyKind.BONG, 16, "+16 pts per bowl", "Detachable frosty neon coil chills smoke below zero.", "BONG_DOUBLE:COIL:TEAL:COSMIC"),
        glass("sesh_bong_r_wigwag_zong", "Worked Wig-Wag Zong", SeshRarity.RARE, SupplyKind.BONG, 15, "+15 pts per bowl", "Hand-spun wig-wag bends across an epic zig-zag neck.", "BONG_ZONG:MATRIX:RED:GOLD"),
        glass("sesh_bong_r_stereo", "Stereo Matrix Imperial Tube", SeshRarity.RARE, SupplyKind.BONG, 17, "+17 pts per bowl", "Dual opposing matrix barrels deliver velvet clouds.", "BONG_STRAIGHT:MATRIX:EMERALD:PINK"),

        // Heady Bongs (9)
        glass("sesh_bong_heady", "Sovereignty-Style Heady Bong", SeshRarity.HEADY, SupplyKind.BONG, 22, "UNBREAKABLE • +22 pts per bowl", "Museum-grade worked glass. Immune to Break Glass effects.", "BONG_BEAKER:MATRIX:HEADY_NEON:HEADY"),
        glass("sesh_bong_h_illadelph", "Worked Pyramid Crown Tube", SeshRarity.HEADY, SupplyKind.BONG, 24, "UNBREAKABLE • +24 pts per bowl", "Full-color worked pyramid perc with crushed opals.", "BONG_CROWN:SHOWER:GOLD:HEADY"),
        glass("sesh_bong_h_kraken", "Kraken Tentacle Heady Beaker", SeshRarity.HEADY, SupplyKind.BONG, 25, "UNBREAKABLE • +25 pts per bowl", "Sculpted octopus tentacles wrapping a cobalt beaker.", "BONG_CROWN:SWISS:COSMIC:HEADY"),
        glass("sesh_bong_h_peyote_heady", "Full-Color Peyote Pillar Heady", SeshRarity.HEADY, SupplyKind.BONG, 26, "UNBREAKABLE • +26 pts per bowl", "Line-worked rainbow pillars & gold-fumed horn crown.", "BONG_DOUBLE:TURBINE:PURPLE:HEADY"),
        glass("sesh_bong_h_swiss_opal", "Opal-Encrusted Swiss Master", SeshRarity.HEADY, SupplyKind.BONG, 24, "UNBREAKABLE • +24 pts per bowl", "Gilson opals inlaid across a multi-hole Swiss perc.", "BONG_SWISS:SWISS:TEAL:HEADY"),
        glass("sesh_bong_h_dino", "Prehistoric Amber Dino Tube", SeshRarity.HEADY, SupplyKind.BONG, 23, "UNBREAKABLE • +23 pts per bowl", "Sculpted spiked dinosaur ridge along the neck.", "BONG_CROWN:TREE:AMBER:HEADY"),
        glass("sesh_bong_h_rasta_king", "Lion Crown Rasta Masterpiece", SeshRarity.HEADY, SupplyKind.BONG, 23, "UNBREAKABLE • +23 pts per bowl", "24K gold fuming layered over rasta linework.", "BONG_ZONG:MATRIX:RASTA:HEADY"),
        glass("sesh_bong_h_cosmic_gate", "Cosmic Nebula Portal Bong", SeshRarity.HEADY, SupplyKind.BONG, 25, "UNBREAKABLE • +25 pts per bowl", "Dichro vortex marbles staring from deep space glass.", "BONG_FLASK:TURBINE:COSMIC:HEADY"),
        glass("sesh_bong_h_slime_monster", "Toxic Slime Horned Monster", SeshRarity.HEADY, SupplyKind.BONG, 24, "UNBREAKABLE • +24 pts per bowl", "Drip-sculpted neon slime & devil horns on heavy borosilicate.", "BONG_CROWN:HONEYCOMB:SLIME:HEADY"),

        // ==================== HAND PIPES (24 Unique Styles) ====================
        // Common Pipes (6)
        glass("sesh_pipe_common", "Classic Spoon Pipe", SeshRarity.COMMON, SupplyKind.HAND_PIPE, 0, "Baseline hand pipe", "Pocket-sized everyday spoon pipe.", "PIPE_SPOON:COBALT:AQUA"),
        glass("sesh_pipe_c_chillum", "Frosted Glass One-Hitter Chillum", SeshRarity.COMMON, SupplyKind.HAND_PIPE, 1, "+1 pt per bowl", "Straight pocket taster chillum.", "PIPE_CHILLUM:CLEAR:TEAL"),
        glass("sesh_pipe_c_steamroller", "Clear Turbo Steamroller", SeshRarity.COMMON, SupplyKind.HAND_PIPE, 2, "+2 pts per bowl", "Open-ended straight tube for punchy hits.", "PIPE_STEAM:SMOKE:ORANGE"),
        glass("sesh_pipe_c_amber_spoon", "Amber-Tinted Pocket Spoon", SeshRarity.COMMON, SupplyKind.HAND_PIPE, 2, "+2 pts per bowl", "Thick glass spoon with warm honey swirl.", "PIPE_SPOON:AMBER:GOLD"),
        glass("sesh_pipe_c_emerald_bat", "Emerald Swirl Bat Pipe", SeshRarity.COMMON, SupplyKind.HAND_PIPE, 1, "+1 pt per bowl", "Compact stealth green glass bat.", "PIPE_CHILLUM:EMERALD:LIME"),
        glass("sesh_pipe_c_pink_spoon", "Bubblegum Ribbon Spoon", SeshRarity.COMMON, SupplyKind.HAND_PIPE, 3, "+3 pts per bowl", "Candy-pink twist ribbon spoon pipe.", "PIPE_SPOON:PINK:ICE"),

        // Uncommon Pipes (6)
        glass("sesh_pipe_uncommon", "Fumed Sherlock Pipe", SeshRarity.UNCOMMON, SupplyKind.HAND_PIPE, 5, "+5 pts on hand pipe bowls", "Silver-fumed glass adds flavor and +5 pts per bowl.", "PIPE_SHERLOCK:AMBER:GOLD"),
        glass("sesh_pipe_u_sidecar", "Cobalt Sidecar Bubbler", SeshRarity.UNCOMMON, SupplyKind.HAND_PIPE, 7, "+7 pts per bowl", "Water-filtered mini sidecar dry-feel bubbler.", "PIPE_SIDECAR:COBALT:ICE"),
        glass("sesh_pipe_u_gandalf", "Starlight Churchwarden Long Pipe", SeshRarity.UNCOMMON, SupplyKind.HAND_PIPE, 6, "+6 pts per bowl", "Extra-long curved wizard stem cools dry smoke.", "PIPE_SHERLOCK:COSMIC:GOLD"),
        glass("sesh_pipe_u_rasta_steam", "Rasta-Striped Steamroller", SeshRarity.UNCOMMON, SupplyKind.HAND_PIPE, 7, "+7 pts per bowl", "Heavy-wall steamroller wrapped in rasta cane.", "PIPE_STEAM:RASTA:GOLD"),
        glass("sesh_pipe_u_hammer_blue", "Ice-Blue Hammer Bubbler", SeshRarity.UNCOMMON, SupplyKind.HAND_PIPE, 8, "+8 pts per bowl", "Self-standing flat-bottom mini hammer.", "PIPE_HAMMER:BLUE:AQUA"),
        glass("sesh_pipe_u_uv_spoon", "UV-Reactive Neon Spoon", SeshRarity.UNCOMMON, SupplyKind.HAND_PIPE, 6, "+6 pts per bowl", "Glows electric lime under blacklight.", "PIPE_SPOON:SLIME:PURPLE"),

        // Rare Pipes (6)
        glass("sesh_pipe_rare", "Wig-Wag Worked Hammer Pipe", SeshRarity.RARE, SupplyKind.HAND_PIPE, 12, "+12 pts on hand pipe bowls", "Vibrant spun glass craftsmanship for standout hits.", "PIPE_HAMMER:RED:GOLD"),
        glass("sesh_pipe_r_dichro_sherlock", "Dichro Honeycomb Sherlock", SeshRarity.RARE, SupplyKind.HAND_PIPE, 14, "+14 pts per bowl", "Glittering dichroic bowl with gold-fumed gooseneck.", "PIPE_SHERLOCK:PURPLE:GOLD"),
        glass("sesh_pipe_r_cane_sidecar", "Venetian Cane Sidecar", SeshRarity.RARE, SupplyKind.HAND_PIPE, 13, "+13 pts per bowl", "Intricate Italian cane lines around a deep chamber.", "PIPE_SIDECAR:TEAL:CORAL"),
        glass("sesh_pipe_r_spiral_steam", "Triple-Marble Steamroller", SeshRarity.RARE, SupplyKind.HAND_PIPE, 13, "+13 pts per bowl", "Three rolled vortex marbles grip cleanly in hand.", "PIPE_STEAM:PURPLE:AQUA"),
        glass("sesh_pipe_r_spiked_chillum", "Horned Opal Chillum", SeshRarity.RARE, SupplyKind.HAND_PIPE, 12, "+12 pts per bowl", "Worked dry taster featuring an inlaid opal.", "PIPE_CHILLUM:GOLD:PINK"),
        glass("sesh_pipe_r_fumed_dragon", "Silver-Fumed Honey Hammer", SeshRarity.RARE, SupplyKind.HAND_PIPE, 15, "+15 pts per bowl", "Color-changing silver-and-gold honeycomb hammer.", "PIPE_HAMMER:AMBER:CYAN"),

        // Heady Pipes (6)
        glass("sesh_pipe_heady", "Sculpted Heady Dry Pipe", SeshRarity.HEADY, SupplyKind.HAND_PIPE, 20, "UNBREAKABLE • +20 pts per bowl", "One-of-a-kind sculpted dry piece. Cannot be broken.", "PIPE_HEADY:NEON:HEADY"),
        glass("sesh_pipe_h_cosmic_sherlock", "Galaxy Marble Wizard Sherlock", SeshRarity.HEADY, SupplyKind.HAND_PIPE, 22, "UNBREAKABLE • +22 pts per bowl", "Deep-space implode vortex marble on bowl crown.", "PIPE_SHERLOCK:COSMIC:HEADY"),
        glass("sesh_pipe_h_kraken_hammer", "Tentacle-Wrapped Heady Hammer", SeshRarity.HEADY, SupplyKind.HAND_PIPE, 21, "UNBREAKABLE • +21 pts per bowl", "Sculpted suction-cup tentacles across teal glass.", "PIPE_HAMMER:TEAL:HEADY"),
        glass("sesh_pipe_h_crown_sidecar", "24K Gold-Fumed Royal Sidecar", SeshRarity.HEADY, SupplyKind.HAND_PIPE, 23, "UNBREAKABLE • +23 pts per bowl", "Museum-grade worked sidecar with floating crown marble.", "PIPE_SIDECAR:GOLD:HEADY"),
        glass("sesh_pipe_h_alien_spoon", "3-Eyed Alien Heady Spoon", SeshRarity.HEADY, SupplyKind.HAND_PIPE, 20, "UNBREAKABLE • +20 pts per bowl", "Sculpted glowing slime-green alien creature spoon.", "PIPE_HEADY:SLIME:HEADY"),
        glass("sesh_pipe_h_dragon_steam", "Fire-Dragon Sculpted Steamroller", SeshRarity.HEADY, SupplyKind.HAND_PIPE, 22, "UNBREAKABLE • +22 pts per bowl", "Flame-tipped horns & fiery dichro scales.", "PIPE_STEAM:RED:HEADY"),

        // ==================== DAB RIGS (32 Unique Styles) ====================
        // Common Rigs (8)
        glass("sesh_rig_common", "Mini Fab Egg Rig", SeshRarity.COMMON, SupplyKind.RIG, 0, "Required base for Banger / Slurper", "Compact baseline dab rig. Ready for quartz attachments.", "RIG_EGG:BLUE:AQUA"),
        glass("sesh_rig_c_puck", "Clear Terp Puck Mini Rig", SeshRarity.COMMON, SupplyKind.RIG, 2, "+2 pts on Rig dabs", "Low-profile wide-base pocket dab rig.", "RIG_CAN:CLEAR:TEAL"),
        glass("sesh_rig_c_dino_egg", "Tinted Green Egg Rig", SeshRarity.COMMON, SupplyKind.RIG, 3, "+3 pts on Rig dabs", "Emerald swiss-hole mini flavor egg.", "RIG_EGG:EMERALD:LIME"),
        glass("sesh_rig_c_drum", "Inline Drum Dab Can", SeshRarity.COMMON, SupplyKind.RIG, 2, "+2 pts on Rig dabs", "Sturdy cylindrical micro rig with bent neck.", "RIG_CAN:SMOKE:ORANGE"),
        glass("sesh_rig_c_shower", "Amber-Rim Showerhead Rig", SeshRarity.COMMON, SupplyKind.RIG, 3, "+3 pts on Rig dabs", "Simple diffused micro rig conserving terpene flavor.", "RIG_BELL:AMBER:GOLD"),
        glass("sesh_rig_c_ball", "Crystal Ball Micro Rig", SeshRarity.COMMON, SupplyKind.RIG, 2, "+2 pts on Rig dabs", "Spherical globe chamber for quick flavor rips.", "RIG_BALL:ICE:COBALT"),
        glass("sesh_rig_c_flask", "Conical Lab Dab Rig", SeshRarity.COMMON, SupplyKind.RIG, 1, "+1 pt on Rig dabs", "Everyday scientific cone rig.", "RIG_BELL:CLEAR:BLUE"),
        glass("sesh_rig_c_pink_can", "Rosy Micro Can Rig", SeshRarity.COMMON, SupplyKind.RIG, 3, "+3 pts on Rig dabs", "Cute pastel-pink single-hole perc rig.", "RIG_CAN:PINK:AQUA"),

        // Uncommon Rigs (8)
        glass("sesh_rig_uncommon", "Tinted Recycler Rig", SeshRarity.UNCOMMON, SupplyKind.RIG, 7, "+7 pts on Rig dab hits", "Continuous water recycling boosts flavor by +7 pts.", "RIG_RECYCLER:EMERALD:PINK"),
        glass("sesh_rig_u_torus", "Cyan Torus Vortex Rig", SeshRarity.UNCOMMON, SupplyKind.RIG, 8, "+8 pts on Rig dabs", "Ring-shaped torus perc keeps water spinning fast.", "RIG_TORUS:BLUE:AQUA"),
        glass("sesh_rig_u_rbr", "Frosted Mini RBR Rig", SeshRarity.UNCOMMON, SupplyKind.RIG, 9, "+9 pts on Rig dabs", "Refined bell recycler delivering splashless drains.", "RIG_BELL:PURPLE:CYAN"),
        glass("sesh_rig_u_dual_egg", "Cobalt Fab-Torso Recycler", SeshRarity.UNCOMMON, SupplyKind.RIG, 8, "+8 pts on Rig dabs", "Perforated egg wall linked to a return tube.", "RIG_EGG:COSMIC:GOLD"),
        glass("sesh_rig_u_ball_fume", "Silver-Fumed Ball Rig", SeshRarity.UNCOMMON, SupplyKind.RIG, 7, "+7 pts on Rig dabs", "Gold & silver fumed sphere with 3-hole diffy.", "RIG_BALL:AMBER:ICE"),
        glass("sesh_rig_u_slime_can", "Toxic Slime Bento Rig", SeshRarity.UNCOMMON, SupplyKind.RIG, 8, "+8 pts on Rig dabs", "Neon lime accents on a heavy-walled flavor can.", "RIG_CAN:SLIME:PURPLE"),
        glass("sesh_rig_u_hourglass", "Hourglass Dual-Drain Rig", SeshRarity.UNCOMMON, SupplyKind.RIG, 9, "+9 pts on Rig dabs", "Twin opposing drain arms whirl water smoothly.", "RIG_KLEIN:TEAL:GOLD"),
        glass("sesh_rig_u_berry_egg", "Crushed-Berry Fab Egg", SeshRarity.UNCOMMON, SupplyKind.RIG, 7, "+7 pts on Rig dabs", "Deep berry-tinted fab egg conserving terps.", "RIG_EGG:RED:PINK"),

        // Rare Rigs (8)
        glass("sesh_rig_rare", "Klein Incycler Artisan Rig", SeshRarity.RARE, SupplyKind.RIG, 15, "+15 pts on Rig dab hits", "Precision vortex pull maximizing terp preservation.", "RIG_KLEIN:AMBER:GOLD"),
        glass("sesh_rig_r_tornado_rbr", "Dichro Tornado RBR", SeshRarity.RARE, SupplyKind.RIG, 16, "+16 pts on Rig dabs", "Spins a smooth funnel of water on every draw.", "RIG_BELL:COSMIC:PINK"),
        glass("sesh_rig_r_dual_uptake", "Dual-Uptake Pro Recycler", SeshRarity.RARE, SupplyKind.RIG, 17, "+17 pts on Rig dabs", "Symmetrical twin uptakes cycle vapor rapidly.", "RIG_RECYCLER:PURPLE:GOLD"),
        glass("sesh_rig_r_torus_opal", "Opal-Marbled Torus Incycler", SeshRarity.RARE, SupplyKind.RIG, 16, "+16 pts on Rig dabs", "Inlaid opal marble on an amber-purple torus body.", "RIG_TORUS:AMBER:CYAN"),
        glass("sesh_rig_r_egg_dichro", "Rainbow Wig-Wag Fab Egg", SeshRarity.RARE, SupplyKind.RIG, 15, "+15 pts on Rig dabs", "Hand-spun wig-wag swiss egg for true hash heads.", "RIG_EGG:RASTA:GOLD"),
        glass("sesh_rig_r_ball_turbine", "Swiss-Sphere Mothership Mini", SeshRarity.RARE, SupplyKind.RIG, 17, "+17 pts on Rig dabs", "Precision laser-cut seed-of-life perc inside a ball rig.", "RIG_BALL:GOLD:EMERALD"),
        glass("sesh_rig_r_fumed_klein", "Royal Blue Fumed Klein", SeshRarity.RARE, SupplyKind.RIG, 16, "+16 pts on Rig dabs", "Deep royal fumed incycler with crisp splash guard.", "RIG_KLEIN:COBALT:AQUA"),
        glass("sesh_rig_r_terp_can", "Artisan Micro Terp Machine", SeshRarity.RARE, SupplyKind.RIG, 15, "+15 pts on Rig dabs", "Tight flavor-savor mini rig built for low-temp rosin.", "RIG_CAN:GOLD:CORAL"),

        // Heady Rigs (8)
        glass("sesh_rig_heady", "Mothership Heady Recycler", SeshRarity.HEADY, SupplyKind.RIG, 24, "UNBREAKABLE • +24 pts on Rig dabs", "Collector-tier heady rig. Immune to Break Glass.", "RIG_RECYCLER:SLIME:HEADY"),
        glass("sesh_rig_h_dino_klein", "Horned Crushed-Opal Klein", SeshRarity.HEADY, SupplyKind.RIG, 26, "UNBREAKABLE • +26 pts on Rig dabs", "Crushed opal tubing sculpted with dragon horns.", "RIG_KLEIN:PURPLE:HEADY"),
        glass("sesh_rig_h_bear_rbr", "24K Bear Mountain Heady RBR", SeshRarity.HEADY, SupplyKind.RIG, 25, "UNBREAKABLE • +25 pts on Rig dabs", "Full gold-fumed funnel RBR signed by the artist.", "RIG_BELL:GOLD:HEADY"),
        glass("sesh_rig_h_nebula_egg", "Nebula Vortex Heady Fab Egg", SeshRarity.HEADY, SupplyKind.RIG, 24, "UNBREAKABLE • +24 pts on Rig dabs", "Space-tech marbles & dichroic cutouts throughout.", "RIG_EGG:COSMIC:HEADY"),
        glass("sesh_rig_h_sakura_torus", "Cherry BlossomWorked Torus", SeshRarity.HEADY, SupplyKind.RIG, 25, "UNBREAKABLE • +25 pts on Rig dabs", "Hand-sculpted pink blossom petals & opal dew.", "RIG_TORUS:PINK:HEADY"),
        glass("sesh_rig_h_slime_ball", "Biohazard Slime Ball Rig", SeshRarity.HEADY, SupplyKind.RIG, 24, "UNBREAKABLE • +24 pts on Rig dabs", "Dripping UV slime glaze over amethyst glass.", "RIG_BALL:SLIME:HEADY"),
        glass("sesh_rig_h_emerald_klein", "Emerald City Faceted Klein", SeshRarity.HEADY, SupplyKind.RIG, 27, "UNBREAKABLE • +27 pts on Rig dabs", "Cold-worked diamond facets across emerald glass.", "RIG_KLEIN:EMERALD:HEADY"),
        glass("sesh_rig_h_gold_can", "King Midas Worked Terp Can", SeshRarity.HEADY, SupplyKind.RIG, 23, "UNBREAKABLE • +23 pts on Rig dabs", "Heavy 24K fumed mini rig built to survive anything.", "RIG_CAN:GOLD:HEADY"),

        // ==================== NECTAR COLLECTORS (16 Unique Styles) ====================
        // Common (4)
        glass("sesh_nectar_common", "Basic Glass Nectar Collector", SeshRarity.COMMON, SupplyKind.NECTAR_COLLECTOR, 0, "2-turn heat • 2/3 base dab points", "Quick honey straw. Fast 2-turn torch heat for 2/3 dab points.", "NECTAR_STRAW:BLUE:AQUA"),
        glass("sesh_nectar_c_silicone", "Silicone-Sleeve Travel Straw", SeshRarity.COMMON, SupplyKind.NECTAR_COLLECTOR, 2, "2-turn heat • +2 pts over 2/3 yield", "Bright lime silicone sleeve grips cleanly.", "NECTAR_STRAW:SLIME:LIME"),
        glass("sesh_nectar_c_mini", "Pocket Micro Quartz Straw", SeshRarity.COMMON, SupplyKind.NECTAR_COLLECTOR, 1, "2-turn heat • +1 pt over 2/3 yield", "Compact clear pocket honey straw.", "NECTAR_STRAW:CLEAR:ICE"),
        glass("sesh_nectar_c_amber", "Amber-Tipped Honey Dabber", SeshRarity.COMMON, SupplyKind.NECTAR_COLLECTOR, 3, "2-turn heat • +3 pts over 2/3 yield", "Warm amber glass body for fast hits.", "NECTAR_STRAW:AMBER:GOLD"),

        // Uncommon (4)
        glass("sesh_nectar_uncommon", "Spill-Guard Nectar Collector", SeshRarity.UNCOMMON, SupplyKind.NECTAR_COLLECTOR, 5, "2-turn heat • +5 pts over 2/3 yield", "Percolated honey straw softens the nectar collector penalty.", "NECTAR_BULB:COBALT:PINK"),
        glass("sesh_nectar_u_shower", "Micro-Tree Water Nectar", SeshRarity.UNCOMMON, SupplyKind.NECTAR_COLLECTOR, 6, "2-turn heat • +6 pts over 2/3 yield", "Internal tree diffuser cools fast torch pulls.", "NECTAR_BULB:TEAL:AQUA"),
        glass("sesh_nectar_u_ruby", "Ruby-Glass Bulb Straw", SeshRarity.UNCOMMON, SupplyKind.NECTAR_COLLECTOR, 6, "2-turn heat • +6 pts over 2/3 yield", "Crimson glass spill-chamber conserves vapor.", "NECTAR_BULB:RED:ORANGE"),
        glass("sesh_nectar_u_uv", "UV Neon Perc Collector", SeshRarity.UNCOMMON, SupplyKind.NECTAR_COLLECTOR, 7, "2-turn heat • +7 pts over 2/3 yield", "Electric purple chamber keeps water tucked safely inside.", "NECTAR_BULB:PURPLE:SLIME"),

        // Rare (4)
        glass("sesh_nectar_rare", "Titanium-Tip Glycerin Nectar", SeshRarity.RARE, SupplyKind.NECTAR_COLLECTOR, 11, "2-turn heat • +11 pts over 2/3 yield", "Chilled glycerin coil makes nectar pulls hit heavy.", "NECTAR_COIL:AQUA:TITANIUM"),
        glass("sesh_nectar_r_coral_coil", "Frost-Core Spiral Collector", SeshRarity.RARE, SupplyKind.NECTAR_COLLECTOR, 12, "2-turn heat • +12 pts over 2/3 yield", "Coral-colored frozen glycerin vortex tube.", "NECTAR_COIL:CORAL:TITANIUM"),
        glass("sesh_nectar_r_gold_ti", "Gold-Anodized Pro Straw", SeshRarity.RARE, SupplyKind.NECTAR_COLLECTOR, 13, "2-turn heat • +13 pts over 2/3 yield", "Precision machined titanium tip with dichro body.", "NECTAR_COIL:GOLD:PURPLE"),
        glass("sesh_nectar_r_cobalt_coil", "Sub-Zero Cobalt Coil Nectar", SeshRarity.RARE, SupplyKind.NECTAR_COLLECTOR, 12, "2-turn heat • +12 pts over 2/3 yield", "Icy blue freezable straw built for monster pulls.", "NECTAR_COIL:COSMIC:ICE"),

        // Heady (4)
        glass("sesh_nectar_heady", "Worked Heady Nectar Collector", SeshRarity.HEADY, SupplyKind.NECTAR_COLLECTOR, 18, "UNBREAKABLE • +18 pts over 2/3 yield", "Unbreakable custom nectar straw (allowed alongside 1 Heady piece).", "NECTAR_HORN:NEON:HEADY"),
        glass("sesh_nectar_h_opal", "Crushed-Opal Horned Collector", SeshRarity.HEADY, SupplyKind.NECTAR_COLLECTOR, 20, "UNBREAKABLE • +20 pts over 2/3 yield", "Spiked horns & shimmering opals wrapping ruby quartz.", "NECTAR_HORN:PURPLE:HEADY"),
        glass("sesh_nectar_h_krak", "Tentacle Reef Heady Straw", SeshRarity.HEADY, SupplyKind.NECTAR_COLLECTOR, 19, "UNBREAKABLE • +19 pts over 2/3 yield", "Ocean-blue coral & tentacles fused over a titanium tip.", "NECTAR_HORN:TEAL:HEADY"),
        glass("sesh_nectar_h_dragon", "24K Dragon-Fang Nectar", SeshRarity.HEADY, SupplyKind.NECTAR_COLLECTOR, 21, "UNBREAKABLE • +21 pts over 2/3 yield", "Sculpted gold-fumed dragon fang honey collector.", "NECTAR_HORN:GOLD:HEADY"),

        // ==================== QUARTZ BANGERS (16 Unique Styles) ====================
        // Common (4)
        glass("sesh_banger_common", "Flat-Top Quartz Banger", SeshRarity.COMMON, SupplyKind.BANGER, 0, "Load dab first, heat 3 turns • Shielded", "Protects loaded dab from table hazards, lost if glass breaks.", "BANGER_FLAT:CLEAR:AQUA"),
        glass("sesh_banger_c_angle", "45-Degree Angled Bucket", SeshRarity.COMMON, SupplyKind.BANGER, 1, "+1 pt • Angled neck quartz", "Classic angled-cut bucket banger.", "BANGER_FLAT:ICE:BLUE"),
        glass("sesh_banger_c_deep", "Deep-Dish Tall Bucket", SeshRarity.COMMON, SupplyKind.BANGER, 2, "+2 pts • Extra deep walls", "Prevents oil splash-over on big dabs.", "BANGER_DEEP:CLEAR:TEAL"),
        glass("sesh_banger_c_round", "Round-Bottom Cold-Start Banger", SeshRarity.COMMON, SupplyKind.BANGER, 3, "+3 pts • Rounded floor", "Smooth curved dish pools resin right in the center.", "BANGER_ROUND:CLEAR:AMBER"),

        // Uncommon (4)
        glass("sesh_banger_uncommon", "Thick-Bottom Quartz Banger", SeshRarity.UNCOMMON, SupplyKind.BANGER, 6, "+6 pts • Load first, heat 3 turns", "Better heat retention gives +6 pts on loaded dabs.", "BANGER_THICK:BLUE:PINK"),
        glass("sesh_banger_u_bevel", "Beveled-Edge Pro Bucket", SeshRarity.UNCOMMON, SupplyKind.BANGER, 7, "+7 pts • Airtight beveled seal", "Angled lip mates flush with bubble caps.", "BANGER_BEVEL:TEAL:GOLD"),
        glass("sesh_banger_u_autospin", "Auto-Spinner Vortex Banger", SeshRarity.UNCOMMON, SupplyKind.BANGER, 8, "+8 pts • Angled airflow holes", "Built-in air slits spin pearls effortlessly.", "BANGER_SPIN:PURPLE:CYAN"),
        glass("sesh_banger_u_core", "Core-Reactor Thermal Bucket", SeshRarity.UNCOMMON, SupplyKind.BANGER, 7, "+7 pts • Center quartz puck", "Raised center reactor keeps oil sizzling longer.", "BANGER_ROUND:AMBER:GOLD"),

        // Rare (4)
        glass("sesh_banger_rare", "Opaque-Bottom Evan Banger", SeshRarity.RARE, SupplyKind.BANGER, 13, "+13 pts • Superior quartz vaporization", "High-end quartz dish boosting dab scores by +13 pts.", "BANGER_OPAQUE:FROST:GOLD"),
        glass("sesh_banger_r_trough", "Halcyon Double-Wall Thermal", SeshRarity.RARE, SupplyKind.BANGER, 14, "+14 pts • Twin insulated walls", "Dual quartz barrier prevents heat loss.", "BANGER_THICK:GOLD:CYAN"),
        glass("sesh_banger_r_grail", "Toro-Style Slit Grail Banger", SeshRarity.RARE, SupplyKind.BANGER, 15, "+15 pts • Side airflow slit", "Precision laser-cut grail engineered for pure terps.", "BANGER_BEVEL:SLIME:GOLD"),
        glass("sesh_banger_r_ruby", "Ruby-Insert Dish Banger", SeshRarity.RARE, SupplyKind.BANGER, 14, "+14 pts • Gemstone dish floor", "Grown synthetic ruby floor maximizes low-temp flavor.", "BANGER_OPAQUE:RED:GOLD"),

        // Heady (4)
        glass("sesh_banger_heady", "Heady Faceted Quartz Banger", SeshRarity.HEADY, SupplyKind.BANGER, 20, "UNBREAKABLE • +20 pts • Shielded dab", "Faceted heady quartz banger. Cannot be broken.", "BANGER_FACETED:PURPLE:HEADY"),
        glass("sesh_banger_h_dichro", "24K Etched Sandblasted Grail", SeshRarity.HEADY, SupplyKind.BANGER, 22, "UNBREAKABLE • +22 pts • Shielded dab", "Deep laser-etched mandala quartz.", "BANGER_FACETED:GOLD:HEADY"),
        glass("sesh_banger_h_opal_cap", "Opal-Inlaid Control Banger", SeshRarity.HEADY, SupplyKind.BANGER, 21, "UNBREAKABLE • +21 pts • Shielded dab", "Glowing opal suspended in solid quartz base.", "BANGER_THICK:CYAN:HEADY"),
        glass("sesh_banger_h_sapphire", "Sapphire-Core Master Bucket", SeshRarity.HEADY, SupplyKind.BANGER, 23, "UNBREAKABLE • +23 pts • Shielded dab", "Blue sapphire floor fused into unbreakable quartz.", "BANGER_FACETED:COSMIC:HEADY"),

        // ==================== TERP SLURPERS (16 Unique Styles) ====================
        // Common (4)
        glass("sesh_slurper_common", "Standard Terp Slurper", SeshRarity.COMMON, SupplyKind.TERP_SLURPER, 6, "Heat 3t first, load after • +6 terp pts", "Heat first then apply exposed dab (+6 terp bonus, table risk).", "SLURPER_STD:CLEAR:PINK"),
        glass("sesh_slurper_c_mini", "Compact Micro-Column Slurper", SeshRarity.COMMON, SupplyKind.TERP_SLURPER, 7, "Heat 3t first • +7 terp pts", "Shorter barrel delivers quick punchy hits.", "SLURPER_STD:ICE:BLUE"),
        glass("sesh_slurper_c_wide", "Wide-Dish Starter Slurper", SeshRarity.COMMON, SupplyKind.TERP_SLURPER, 8, "Heat 3t first • +8 terp pts", "Generous bottom dish catches globs cleanly.", "SLURPER_BLENDER:CLEAR:TEAL"),
        glass("sesh_slurper_c_angled", "45-Degree Classic Slurper", SeshRarity.COMMON, SupplyKind.TERP_SLURPER, 7, "Heat 3t first • +7 terp pts", "Built for angled-joint classic rigs.", "SLURPER_STD:SMOKE:ORANGE"),

        // Uncommon (4)
        glass("sesh_slurper_uncommon", "Marble-Set Terp Slurper", SeshRarity.UNCOMMON, SupplyKind.TERP_SLURPER, 12, "Heat first, load after • +12 terp pts", "Spinning terp pearls vaporize terps for +12 pts.", "SLURPER_MARBLE:RED:PINK"),
        glass("sesh_slurper_u_pillar", "Hollow-Pillar Vortex Slurper", SeshRarity.UNCOMMON, SupplyKind.TERP_SLURPER, 13, "Heat first, load after • +13 terp pts", "Tall quartz pillar sweeps oil evenly up the walls.", "SLURPER_TOWER:BLUE:CYAN"),
        glass("sesh_slurper_u_terp_screw", "Helix Screw-Core Slurper", SeshRarity.UNCOMMON, SupplyKind.TERP_SLURPER, 13, "Heat first, load after • +13 terp pts", "Spiral quartz screw spins oil upward endlessly.", "SLURPER_MARBLE:SLIME:GOLD"),
        glass("sesh_slurper_u_bevel_tower", "Beveled Dish Pearl Slurper", SeshRarity.UNCOMMON, SupplyKind.TERP_SLURPER, 14, "Heat first, load after • +14 terp pts", "Twin ruby pearls whirl cleanly in a beveled dish.", "SLURPER_MARBLE:PURPLE:ICE"),

        // Rare (4)
        glass("sesh_slurper_rare", "Valveless Blender Slurper", SeshRarity.RARE, SupplyKind.TERP_SLURPER, 18, "Heat first, load after • +18 terp pts", "Massive airflow dish maximizing Live Rosin & Sauce.", "SLURPER_BLENDER:GOLD:NEON"),
        glass("sesh_slurper_r_control_tower", "Tall Control-Tower Slurper", SeshRarity.RARE, SupplyKind.TERP_SLURPER, 19, "Heat first, load after • +19 terp pts", "High-surface tower vaporizes giant globs with zero waste.", "SLURPER_TOWER:COSMIC:GOLD"),
        glass("sesh_slurper_r_hourglass", "Hourglass Charmer Slurper", SeshRarity.RARE, SupplyKind.TERP_SLURPER, 20, "Heat first, load after • +20 terp pts", "Pinched waist accelerates vapor spiral & locks in terps.", "SLURPER_HOURGLASS:AMBER:PINK"),
        glass("sesh_slurper_r_facet_blender", "Bevel-Cut Cyclone Blender", SeshRarity.RARE, SupplyKind.TERP_SLURPER, 19, "Heat first, load after • +19 terp pts", "Six angled intake slits create a terpene hurricane.", "SLURPER_BLENDER:TEAL:GOLD"),

        // Heady (4)
        glass("sesh_slurper_heady", "Heady Gold-Fumed Terp Slurper", SeshRarity.HEADY, SupplyKind.TERP_SLURPER, 26, "UNBREAKABLE • +26 terp pts", "Pinnacle heady quartz slurper. Immune to Break Glass.", "SLURPER_TOWER:GOLD:HEADY"),
        glass("sesh_slurper_h_opal_tower", "Crushed-Opal Control Tower", SeshRarity.HEADY, SupplyKind.TERP_SLURPER, 28, "UNBREAKABLE • +28 terp pts", "Opal-studded marble cap + faceted crystal quartz.", "SLURPER_HOURGLASS:PURPLE:HEADY"),
        glass("sesh_slurper_h_ruby_blender", "Ruby-Pillar Heady Blender", SeshRarity.HEADY, SupplyKind.TERP_SLURPER, 27, "UNBREAKABLE • +27 terp pts", "Solid ruby terp pillar inside unbreakable worked quartz.", "SLURPER_BLENDER:RED:HEADY"),
        glass("sesh_slurper_h_rainbow_set", "Full Rainbow Dichro Slurper Set", SeshRarity.HEADY, SupplyKind.TERP_SLURPER, 29, "UNBREAKABLE • +29 terp pts", "Matched marble trio + glowing dichroic dish.", "SLURPER_MARBLE:TEAL:HEADY")
    )
}
