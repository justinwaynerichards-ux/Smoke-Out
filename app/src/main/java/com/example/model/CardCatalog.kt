package com.example.model

import kotlin.random.Random

object CardCatalog {

    val stashCards: List<StashCard> = FlowerStrainCatalog.cards + ConcentrateStrainCatalog.cards
    val seshCards: List<SeshCard> = GlassSupplyCatalog.cards + IgnitionAndSessionCatalog.cards
    val allCards: List<SmokeOffCard> = stashCards + seshCards

    private val cardMap: Map<String, SmokeOffCard> = allCards.associateBy { it.id }

    fun getCard(id: String): SmokeOffCard? = cardMap[id]
    fun getStashCard(id: String): StashCard? = cardMap[id] as? StashCard
    fun getSeshCard(id: String): SeshCard? = cardMap[id] as? SeshCard

    fun validateDeck(cardIds: List<String>): DeckValidationResult {
        val cards = cardIds.mapNotNull { getCard(it) }
        val stashCount = cards.count { it.pile == DeckPile.STASH }
        val seshCount = cards.count { it.pile == DeckPile.SESH }
        val headyErrors = mutableListOf<String>()

        val headySeshCards = cards.filterIsInstance<SeshCard>().filter { it.rarity == SeshRarity.HEADY }

        val headyCounts = headySeshCards.groupingBy { it.id }.eachCount()
        headyCounts.filter { it.value > 1 }.forEach { (id, count) ->
            val name = getCard(id)?.name ?: id
            headyErrors += "Only 1 copy of Heady \"$name\" allowed ($count in deck)."
        }

        val headyBangersOrSlurpers = headySeshCards.count {
            it.supplyKind == SupplyKind.BANGER || it.supplyKind == SupplyKind.TERP_SLURPER
        }
        if (headyBangersOrSlurpers > 1) {
            headyErrors += "Cannot combine Heady Banger and Heady Terp Slurper (max 1 total)."
        }

        val headyMainPieces = headySeshCards.count {
            it.supplyKind == SupplyKind.BONG ||
                it.supplyKind == SupplyKind.RIG ||
                it.supplyKind == SupplyKind.HAND_PIPE
        }
        if (headyMainPieces > 1) {
            headyErrors += "Cannot combine Heady Bong, Heady Rig, or Heady Hand Pipe (max 1 total)."
        }

        val headyNectars = headySeshCards.count { it.supplyKind == SupplyKind.NECTAR_COLLECTOR }
        if (headyNectars > 1) {
            headyErrors += "Only 1 Heady Nectar Collector allowed per deck."
        }

        val isComplete = cardIds.size == 50 &&
            cards.size == 50 &&
            stashCount == 10 &&
            seshCount == 40 &&
            headyErrors.isEmpty()

        return DeckValidationResult(
            totalCount = cardIds.size,
            stashCount = stashCount,
            seshCount = seshCount,
            headyErrors = headyErrors,
            isCompleteAndValid = isComplete
        )
    }

    private fun buildDeckList(entries: List<Pair<String, Int>>): List<String> =
        entries.flatMap { (id, count) -> List(count) { id } }

    val preMadeDecks: List<PreMadeDeck> = listOf(
        PreMadeDeck(
            id = "premade_bong_ripper",
            name = "Bong Ripper",
            archetypeTag = "Pure Flower • Bongs & Lighters",
            tagline = "100% Flower Stash with 8 distinct Bongs, 14 Lighters across 4 tiers, Living Rooms & Bumpers.",
            cardIds = buildDeckList(
                listOf(
                    "stash_exotic_blue_zushi" to 1, "stash_exotic_permanent_marker" to 1,
                    "stash_exotic_cap_junky" to 1, "stash_exotic_blue_lobster" to 1,
                    "stash_top_gary_payton" to 1, "stash_top_gelato41" to 1,
                    "stash_top_og_kush" to 1, "stash_top_chemdawg" to 1,
                    "stash_mids_gg4" to 1, "stash_mids_northern_lights" to 1,
                    "sesh_bong_common" to 1, "sesh_bong_c_straight" to 1,
                    "sesh_bong_uncommon" to 2, "sesh_bong_u_honeycomb" to 1,
                    "sesh_bong_rare" to 1, "sesh_bong_r_swiss" to 1, "sesh_bong_heady" to 1,
                    "sesh_lighter_common" to 4, "sesh_lighter_c_cobalt" to 2,
                    "sesh_lighter_uncommon" to 3, "sesh_lighter_u_clipper" to 2,
                    "sesh_lighter_rare" to 2, "sesh_lighter_h_dragon" to 1,
                    "sesh_env_living_room" to 2, "sesh_env_car" to 2, "sesh_env_hammock" to 2,
                    "sesh_acc_silicone_bumper" to 2, "sesh_acc_cork_mat" to 1,
                    "sesh_acc_moisture_pack" to 3,
                    "sesh_eff_break_glass" to 2, "sesh_eff_elbow_knock" to 1, "sesh_eff_dead_weed" to 3
                )
            )
        ),
        PreMadeDeck(
            id = "premade_hotbox_king",
            name = "Hotbox King",
            archetypeTag = "Pure Flower • Joints & Cars",
            tagline = "Roll exotic Zushi, RS-11 & Zoap in Gold, Rose & Hemp papers inside hotboxed cars.",
            cardIds = buildDeckList(
                listOf(
                    "stash_exotic_blue_zushi" to 1, "stash_exotic_rainbow_beltz" to 1,
                    "stash_exotic_lcg" to 1, "stash_exotic_rs11" to 1,
                    "stash_exotic_zoap" to 1, "stash_top_runtz" to 1,
                    "stash_top_wedding_cake" to 1, "stash_top_gelato33" to 1,
                    "stash_mids_blue_dream" to 1, "stash_mids_super_lemon_haze" to 1,
                    "sesh_papers_common" to 2, "sesh_papers_c_king" to 2,
                    "sesh_papers_uncommon" to 2, "sesh_papers_u_blueberry" to 2,
                    "sesh_papers_rare" to 2, "sesh_papers_r_rose" to 1, "sesh_papers_heady" to 1,
                    "sesh_lighter_common" to 4, "sesh_lighter_c_lime" to 2,
                    "sesh_lighter_uncommon" to 3, "sesh_lighter_r_plasma" to 3,
                    "sesh_lighter_h_opal_plasma" to 1, "sesh_lighter_u_jet_soft" to 1,
                    "sesh_env_car" to 2, "sesh_env_van" to 1, "sesh_env_closet" to 2, "sesh_env_hammock" to 1,
                    "sesh_acc_wind_shield" to 2, "sesh_acc_wind_tip" to 1, "sesh_acc_moisture_pack" to 2,
                    "sesh_eff_put_out_joint" to 2, "sesh_eff_dead_weed" to 1
                )
            )
        ),
        PreMadeDeck(
            id = "premade_terp_connoisseur",
            name = "Terp Connoisseur",
            archetypeTag = "Pure Hash & Rosin • Rigs & Quartz",
            tagline = "Piatella, 6* Full-Melt & Live Rosin paired with Klein Rigs, Control Towers & Big Shots.",
            cardIds = buildDeckList(
                listOf(
                    "stash_exotic_persy_diamonds" to 1, "stash_exotic_papaya_rosin" to 1,
                    "stash_exotic_piatella_z" to 1, "stash_exotic_6star_gmo_melt" to 1,
                    "stash_exotic_fresh_press_honey_banana" to 1, "stash_exotic_guava_jam" to 1,
                    "stash_top_gmo_resin" to 1, "stash_top_mac_badder" to 1,
                    "stash_top_wedding_cake_rosin" to 1, "stash_mids_og_shatter" to 1,
                    "sesh_rig_common" to 1, "sesh_rig_c_puck" to 1,
                    "sesh_rig_uncommon" to 2, "sesh_rig_u_rbr" to 1,
                    "sesh_rig_rare" to 1, "sesh_rig_heady" to 1,
                    "sesh_banger_common" to 1, "sesh_banger_u_bevel" to 1, "sesh_banger_rare" to 2,
                    "sesh_slurper_common" to 1, "sesh_slurper_uncommon" to 1, "sesh_slurper_r_control_tower" to 1,
                    "sesh_torch_common" to 4, "sesh_torch_u_culinary" to 3,
                    "sesh_torch_rare" to 3, "sesh_torch_r_blazer_neon" to 2, "sesh_torch_h_24k_blazer" to 1,
                    "sesh_butane_common" to 2, "sesh_butane_u_14x" to 1,
                    "sesh_env_dab_mat" to 2, "sesh_env_rooftop" to 1,
                    "sesh_acc_carb_cap" to 2, "sesh_acc_spinner_cap" to 1, "sesh_acc_silicone_bumper" to 1,
                    "sesh_eff_forgot_torch" to 2, "sesh_eff_table_hazard" to 1
                )
            )
        ),
        PreMadeDeck(
            id = "premade_nectar_speed",
            name = "Nectar Speed-Dab",
            archetypeTag = "Pure Concentrates • 2-Turn Rush",
            tagline = "Fast 2-turn Glycerin & Heady Nectar Collectors backed by 14 Torches & Rooftops.",
            cardIds = buildDeckList(
                listOf(
                    "stash_exotic_papaya_rosin" to 1, "stash_exotic_persy_diamonds" to 1,
                    "stash_exotic_strawguava_jam" to 1, "stash_top_gmo_resin" to 1,
                    "stash_top_mac_badder" to 1, "stash_top_blueberry_sugar" to 1,
                    "stash_top_sour_d_diamonds" to 1, "stash_mids_og_shatter" to 1,
                    "stash_mids_nl_crumble" to 1, "stash_mids_blue_dream_wax" to 1,
                    "sesh_nectar_common" to 2, "sesh_nectar_c_silicone" to 1,
                    "sesh_nectar_uncommon" to 2, "sesh_nectar_rare" to 2, "sesh_nectar_heady" to 1,
                    "sesh_torch_common" to 5, "sesh_torch_c_mini_red" to 2,
                    "sesh_torch_u_neon_blue" to 3, "sesh_torch_rare" to 2, "sesh_torch_r_vector" to 2,
                    "sesh_butane_common" to 3, "sesh_butane_r_zero" to 1,
                    "sesh_env_dab_mat" to 2, "sesh_env_rooftop" to 2,
                    "sesh_acc_carb_cap" to 3, "sesh_acc_silicone_bumper" to 2,
                    "sesh_eff_forgot_torch" to 2, "sesh_eff_table_hazard" to 2, "sesh_eff_break_glass" to 1
                )
            )
        ),
        PreMadeDeck(
            id = "premade_pocket_control",
            name = "Pocket Pipe Control",
            archetypeTag = "Pure Flower • Pipes & Sabotage",
            tagline = "Sherlocks, Hammers & Steamrollers paired with Plasma Lighters & disruption.",
            cardIds = buildDeckList(
                listOf(
                    "stash_exotic_permanent_marker" to 1, "stash_exotic_lcg" to 1,
                    "stash_exotic_pink_runtz" to 1, "stash_exotic_hash_burger" to 1,
                    "stash_top_sour_diesel" to 1, "stash_top_gary_payton" to 1,
                    "stash_top_kosher_kush" to 1, "stash_top_motorbreath" to 1,
                    "stash_mids_jack_herer" to 1, "stash_mids_white_widow" to 1,
                    "sesh_pipe_common" to 1, "sesh_pipe_c_steamroller" to 1,
                    "sesh_pipe_uncommon" to 2, "sesh_pipe_u_sidecar" to 1,
                    "sesh_pipe_rare" to 1, "sesh_pipe_r_dichro_sherlock" to 1, "sesh_pipe_heady" to 1,
                    "sesh_papers_uncommon" to 2, "sesh_papers_rare" to 1,
                    "sesh_lighter_common" to 5, "sesh_lighter_uncommon" to 4,
                    "sesh_lighter_rare" to 2, "sesh_lighter_r_quartz_wand" to 2,
                    "sesh_env_hammock" to 2, "sesh_env_basement" to 2,
                    "sesh_acc_moisture_pack" to 2, "sesh_acc_silicone_bumper" to 2,
                    "sesh_eff_break_glass" to 3, "sesh_eff_dead_weed" to 2,
                    "sesh_eff_put_out_joint" to 2, "sesh_eff_forgot_torch" to 1
                )
            )
        ),
        PreMadeDeck(
            id = "premade_master_lounge",
            name = "Master Lounge Hybrid",
            archetypeTag = "5 Flower / 5 Hash • Dual Threat",
            tagline = "Dual-lane Flower + Concentrates across Zong tubes, RBR rigs, Slurpers & Plasma arcs.",
            cardIds = buildDeckList(
                listOf(
                    "stash_exotic_blue_zushi" to 1, "stash_exotic_permanent_marker" to 1,
                    "stash_top_gary_payton" to 1, "stash_top_gelato41" to 1, "stash_top_mac1" to 1,
                    "stash_exotic_persy_diamonds" to 1, "stash_exotic_papaya_rosin" to 1,
                    "stash_exotic_piatella_z" to 1, "stash_top_gmo_resin" to 1, "stash_top_mac_badder" to 1,
                    "sesh_bong_u_zong" to 2, "sesh_bong_heady" to 1,
                    "sesh_papers_r_palm" to 2,
                    "sesh_rig_u_rbr" to 2, "sesh_banger_heady" to 1, "sesh_slurper_uncommon" to 2,
                    "sesh_lighter_common" to 4, "sesh_lighter_uncommon" to 2, "sesh_lighter_r_plasma" to 2,
                    "sesh_torch_common" to 4, "sesh_torch_u_slime" to 2, "sesh_torch_rare" to 2,
                    "sesh_butane_u_14x" to 2,
                    "sesh_env_living_room" to 2, "sesh_env_arcade" to 2,
                    "sesh_acc_silicone_bumper" to 2, "sesh_acc_moisture_pack" to 1, "sesh_acc_carb_cap" to 1,
                    "sesh_eff_break_glass" to 2, "sesh_eff_table_hazard" to 1, "sesh_eff_dead_weed" to 1
                )
            )
        ),
        PreMadeDeck(
            id = "premade_slurper_scientist",
            name = "Slurper Scientist",
            archetypeTag = "Pure Hash • Control Towers & Blenders",
            tagline = "High-risk exposed Terp Slurper & Blender setups protected by Carb Caps & Heady Quartz.",
            cardIds = buildDeckList(
                listOf(
                    "stash_exotic_papaya_pie_piatella" to 1, "stash_exotic_6star_gmo_melt" to 1,
                    "stash_exotic_tallymon_melt" to 1, "stash_exotic_static_sift_lcg" to 1,
                    "stash_exotic_dulce_de_uva_rosin" to 1, "stash_top_wedding_cake_rosin" to 1,
                    "stash_top_mimosa_diamonds" to 1, "stash_top_strawberry_melt" to 1,
                    "stash_mids_durban_resin" to 1, "stash_mids_lemon_haze_sugar" to 1,
                    "sesh_rig_common" to 2, "sesh_rig_u_torus" to 2, "sesh_rig_rare" to 2, "sesh_rig_h_emerald_klein" to 1,
                    "sesh_slurper_common" to 2, "sesh_slurper_uncommon" to 2,
                    "sesh_slurper_rare" to 2, "sesh_slurper_h_opal_tower" to 1,
                    "sesh_torch_common" to 4, "sesh_torch_u_purple" to 3,
                    "sesh_torch_r_carbon" to 3, "sesh_torch_h_twin_turbine" to 1,
                    "sesh_torch_u_slime" to 2,
                    "sesh_butane_r_zero" to 3,
                    "sesh_env_dab_mat" to 1, "sesh_env_lab_mat" to 1, "sesh_env_skybar" to 1,
                    "sesh_acc_carb_cap" to 3, "sesh_acc_spinner_cap" to 1,
                    "sesh_eff_table_hazard" to 2, "sesh_eff_forgot_torch" to 1
                )
            )
        ),
        PreMadeDeck(
            id = "premade_festival_smoke",
            name = "Festival Cloud Crew",
            archetypeTag = "Pure Flower • Cones, Chillums & Lawns",
            tagline = "Party-size cones, Zongs, Festival Lawns & Wind-Guarded joints built to outlast everyone.",
            cardIds = buildDeckList(
                listOf(
                    "stash_exotic_super_boof" to 1, "stash_exotic_white_runtz" to 1,
                    "stash_exotic_zkittlez" to 1, "stash_exotic_cereal_milk" to 1,
                    "stash_top_mimosa" to 1, "stash_top_tropicana_cookies" to 1,
                    "stash_top_strawberries_cream" to 1, "stash_mids_maui_wowie" to 1,
                    "stash_mids_pineapple_express" to 1, "stash_mids_bubblegum" to 1,
                    "sesh_bong_u_rasta" to 2, "sesh_bong_u_zong" to 1, "sesh_pipe_u_rasta_steam" to 2,
                    "sesh_papers_u_pineapple" to 3, "sesh_papers_r_rose" to 3, "sesh_papers_h_hash_hole" to 1,
                    "sesh_lighter_c_lime" to 4, "sesh_lighter_u_rasta" to 4,
                    "sesh_lighter_r_plasma" to 4, "sesh_lighter_h_glass_wand" to 1,
                    "sesh_env_festival" to 2, "sesh_env_vip_tent" to 1, "sesh_env_hammock" to 2,
                    "sesh_acc_wind_shield" to 3, "sesh_acc_moisture_pack" to 2,
                    "sesh_eff_put_out_joint" to 3, "sesh_eff_ac_blast" to 2
                )
            )
        ),
        PreMadeDeck(
            id = "premade_budget_gremlin",
            name = "Bargain Bin Gremlin",
            archetypeTag = "Boof & Sabotage • Break & Curse",
            tagline = "Outlast fancy setups with cheap brick weed & crumble while shattering every glass piece.",
            cardIds = buildDeckList(
                listOf(
                    "stash_boof_brick_weed" to 2, "stash_boof_reggie_shake" to 2,
                    "stash_boof_budget_eighth" to 2, "stash_boof_dark_shatter" to 2,
                    "stash_boof_reclaim_glop" to 1, "stash_boof_mystery_jam" to 1,
                    "sesh_bong_common" to 3, "sesh_pipe_common" to 2, "sesh_nectar_common" to 2,
                    "sesh_lighter_common" to 6, "sesh_lighter_c_white" to 3,
                    "sesh_torch_common" to 5, "sesh_butane_c_5x" to 2,
                    "sesh_env_closet" to 2, "sesh_env_basement" to 2,
                    "sesh_acc_cork_mat" to 2, "sesh_acc_hydro_stone" to 2,
                    "sesh_eff_break_glass" to 3, "sesh_eff_elbow_knock" to 2,
                    "sesh_eff_dead_weed" to 2, "sesh_eff_carpet_drop" to 2
                )
            )
        ),
        PreMadeDeck(
            id = "premade_heady_vault",
            name = "Museum Heady Vault",
            archetypeTag = "Collector Hybrid • Unbreakable Flex",
            tagline = "Features custom Kraken Beaker, Opal Slurper Set, Gold Big Shot & Exotic Piatella.",
            cardIds = buildDeckList(
                listOf(
                    "stash_exotic_blue_zushi" to 1, "stash_exotic_yellow_zushi" to 1,
                    "stash_exotic_candy_fumez" to 1, "stash_exotic_hash_burger" to 1,
                    "stash_exotic_blue_lobster" to 1, "stash_exotic_piatella_z" to 1,
                    "stash_exotic_persy_diamonds" to 1, "stash_exotic_blue_zushi_rosin" to 1,
                    "stash_exotic_rs11_rosin" to 1, "stash_exotic_chem_d_dry_sift" to 1,
                    "sesh_bong_h_kraken" to 1, "sesh_nectar_h_opal" to 1,
                    "sesh_slurper_h_rainbow_set" to 1, "sesh_papers_h_platinum" to 1,
                    "sesh_bong_r_roor_gold" to 2, "sesh_rig_r_torus_opal" to 2,
                    "sesh_banger_rare" to 2, "sesh_papers_rare" to 2,
                    "sesh_lighter_rare" to 4, "sesh_lighter_h_dragon" to 1, "sesh_lighter_uncommon" to 3,
                    "sesh_torch_rare" to 4, "sesh_torch_h_24k_blazer" to 1, "sesh_torch_u_culinary" to 3,
                    "sesh_butane_r_blazer" to 2,
                    "sesh_env_penthouse" to 2, "sesh_env_skybar" to 1,
                    "sesh_acc_kevlar_sleeve" to 2, "sesh_acc_uv_vault" to 2, "sesh_acc_spinner_cap" to 2,
                    "sesh_eff_break_glass" to 1
                )
            )
        )
    )

    fun starterCollectionCounts(): Map<String, Int> {
        val counts = mutableMapOf<String, Int>()
        allCards.forEach { card ->
            val qty = when (card) {
                is StashCard -> when (card.rarity) {
                    StrainRarity.BOOF -> 4
                    StrainRarity.MIDS -> 3
                    StrainRarity.TOP_SHELF -> 2
                    StrainRarity.EXOTIC -> 0
                }
                is SeshCard -> when (card.rarity) {
                    SeshRarity.COMMON -> 6
                    SeshRarity.UNCOMMON -> 3
                    SeshRarity.RARE -> 2
                    SeshRarity.HEADY -> 0
                }
            }
            if (qty > 0) counts[card.id] = qty
        }
        return counts
    }

    fun openBoosterPack(random: Random = Random.Default): List<SmokeOffCard> =
        ShopCatalog.openPack(PackSku.SMOKE_RESERVE, emptyMap(), random)
}
