package com.example.worthgui;

import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

/** Creative-inventory style categories. Works on lowercase item ids, e.g. "oak_planks". */
enum Category {
    BUILDING("Building Blocks", "bricks"),
    COLORED("Colored Blocks", "cyan_wool"),
    NATURAL("Natural Blocks", "grass_block"),
    FUNCTIONAL("Functional Blocks", "crafting_table"),
    REDSTONE("Redstone Blocks", "redstone"),
    TOOLS("Tools & Utilities", "diamond_pickaxe"),
    COMBAT("Combat", "netherite_sword"),
    FOOD("Food & Drinks", "golden_apple"),
    INGREDIENTS("Ingredients", "iron_ingot"),
    SPAWN_EGGS("Spawn Eggs", "creeper_spawn_egg"),
    UNCATEGORIZED("Uncategorized", "chest");

    final String title;
    final String icon;

    Category(String title, String icon) {
        this.title = title;
        this.icon = icon;
    }

    private static final String COLOR =
            "(white|light_gray|gray|black|brown|red|orange|yellow|lime|green|cyan|light_blue|blue|purple|magenta|pink)";

    private static final Pattern COLORED_ITEMS = Pattern.compile(
            COLOR + "_(wool|carpet|terracotta|concrete|concrete_powder|glazed_terracotta|stained_glass|"
            + "stained_glass_pane|shulker_box|bed|candle|banner|cushion)"
            + "|terracotta|shulker_box|candle|glass|glass_pane|tinted_glass");

    private static final Pattern SPAWN = Pattern.compile(".*_spawn_egg");

    private static final Pattern FOODS = Pattern.compile(
            "apple|golden_apple|enchanted_golden_apple|melon_slice|sweet_berries|glow_berries|chorus_fruit|"
            + "carrot|golden_carrot|potato|baked_potato|poisonous_potato|beetroot|dried_kelp|"
            + "(cooked_)?(beef|porkchop|mutton|chicken|rabbit|cod|salmon)|tropical_fish|pufferfish|"
            + "bread|cookie|cake|pumpkin_pie|rotten_flesh|spider_eye|honey_bottle|milk_bucket|"
            + ".*_stew|.*_soup|potion|splash_potion|lingering_potion|ominous_bottle");

    private static final Pattern COMBAT_ITEMS = Pattern.compile(
            ".*_(sword|spear|helmet|chestplate|leggings|boots|horse_armor|nautilus_armor)|wolf_armor|mace|trident|"
            + ".*_axe|shield|bow|crossbow|arrow|spectral_arrow|tipped_arrow|totem_of_undying|"
            + "tnt|end_crystal|snowball|egg|blue_egg|brown_egg|wind_charge");

    private static final Pattern TOOL_ITEMS = Pattern.compile(
            ".*_(shovel|pickaxe|hoe)|(?!water|lava|powder).*_bucket|bucket|water_bucket|lava_bucket|powder_snow_bucket|"
            + "flint_and_steel|fire_charge|bone_meal|shears|brush|name_tag|lead|bundle|.*_bundle|"
            + "compass|recovery_compass|clock|spyglass|map|.*_map|writable_book|written_book|"
            + "fishing_rod|.*_on_a_stick|ender_pearl|ender_eye|elytra|firework_rocket|saddle|.*_harness|"
            + ".*_boat|.*_raft|.*minecart|goat_horn|music_disc_.*");

    private static final Pattern REDSTONE_ITEMS = Pattern.compile(
            "redstone|redstone_(torch|block|lamp)|repeater|comparator|.*piston|slime_block|honey_block|"
            + "observer|hopper|dispenser|dropper|crafter|.*lever|.*_button|.*_pressure_plate|"
            + "tripwire_hook|string|target|.*daylight_detector|.*sculk_sensor|note_block|.*rail|"
            + ".*lightning_rod|trapped_chest");

    private static final Pattern FUNCTIONAL_ITEMS = Pattern.compile(
            ".*bookshelf|straw_bed|.*torch|.*lantern|.*campfire|.*chain|end_rod|glowstone|shroomlight|.*froglight|jack_o_lantern|"
            + "crafting_table|stonecutter|cartography_table|fletching_table|smithing_table|grindstone|loom|"
            + "furnace|smoker|blast_furnace|anvil|chipped_anvil|damaged_anvil|composter|barrel|.*chest|"
            + "jukebox|enchanting_table|end_portal_frame|brewing_stand|.*cauldron|bell|beacon|conduit|"
            + "lodestone|respawn_anchor|bee_nest|beehive|.*_shelf|bookshelf|lectern|flower_pot|"
            + "decorated_pot|armor_stand|.*item_frame|painting|ladder|scaffolding|.*_sign|"
            + ".*_head|.*_skull|.*copper_bulb|.*golem_statue|spawner|trial_spawner|vault|.*_infested.*|infested_.*");

    private static final Pattern NATURAL_ITEMS = Pattern.compile(
            "grass_block|podzol|mycelium|dirt|coarse_dirt|rooted_dirt|mud|clay|gravel|sand|red_sand|farmland|"
            + "dirt_path|snow|snow_block|powder_snow|ice|packed_ice|blue_ice|moss_block|moss_carpet|"
            + "pale_moss.*|pale_hanging_moss|stone|deepslate|granite|diorite|andesite|calcite|tuff|"
            + "dripstone_block|pointed_dripstone|netherrack|.*_nylium|soul_sand|soul_soil|basalt|"
            + "smooth_basalt|blackstone|end_stone|obsidian|crying_obsidian|magma_block|bedrock|"
            + ".*_ore|ancient_debris|raw_.*_block|.*amethyst.*|(?!stripped_).*_log|(?!stripped_).*_stem|nether_sprouts|chorus_plant|chorus_flower|suspicious_(sand|gravel)|red_shrub|.*_leaves|.*_sapling|"
            + "mangrove_propagule|mangrove_roots|muddy_mangrove_roots|.*azalea|.*mushroom|.*mushroom_block|"
            + ".*fungus|.*_roots|.*wart_block|.*_vines.*|vine|glow_lichen|.*grass|fern|large_fern|dead_bush|"
            + ".*bush|firefly_bush|leaf_litter|wildflowers|pink_petals|cactus_flower|cactus|sugar_cane|bamboo|"
            + "dandelion|golden_dandelion|poppy|blue_orchid|allium|azure_bluet|.*_tulip|oxeye_daisy|cornflower|"
            + "lily_of_the_valley|torchflower|wither_rose|sunflower|lilac|rose_bush|peony|pitcher_plant|"
            + ".*eyeblossom|spore_blossom|.*dripleaf|hanging_roots|lily_pad|seagrass|sea_pickle|kelp|"
            + ".*coral.*|sponge|wet_sponge|turtle_egg|sniffer_egg|dried_ghast|frogspawn|.*_seeds|pitcher_pod|"
            + "cocoa_beans|nether_wart|wheat|pumpkin|carved_pumpkin|melon|hay_block|bone_block|cobweb|"
            + "honeycomb_block|sculk|sculk_vein|sculk_catalyst|sculk_shrieker|.*_froglight|resin_clump|"
            + "creaking_heart|sulfur|cinnabar|potent_sulfur|sulfur_spike");

    private static final Pattern BUILDING_ITEMS = Pattern.compile(
            ".*_(planks|wood|hyphae|stairs|slab|wall|fence|fence_gate|door|trapdoor|bricks|tiles|pillar)|"
            + ".*bricks|.*cobblestone|.*sandstone.*|polished_.*|smooth_.*|chiseled_.*|cut_.*|.*prismarine.*|"
            + "purpur.*|.*quartz_block|quartz_pillar|.*copper|.*copper_(grate|bars)|iron_bars|"
            + "(coal|iron|gold|diamond|emerald|lapis|netherite|resin)_block|packed_mud|bamboo_block|"
            + "bamboo_mosaic.*|stripped_.*|(waxed_)?copper_block|cobbled_deepslate|reinforced_deepslate|gilded_blackstone|dried_kelp_block|.*sulfur.*|.*cinnabar.*");

    private static final Pattern INGREDIENT_ITEMS = Pattern.compile(
            "coal|charcoal|raw_(iron|gold|copper)|(iron|gold)_nugget|copper_nugget|.*_ingot|netherite_scrap|diamond|"
            + "emerald|lapis_lazuli|quartz|.*_shard|stick|flint|bone|bowl|brick|nether_brick|resin_brick|clay_ball|"
            + "leather|rabbit_hide|rabbit_foot|feather|paper|book|enchanted_book|sugar|gunpowder|.*_dye|ink_sac|"
            + "glow_ink_sac|.*_dust|blaze_powder|blaze_rod|breeze_rod|magma_cream|ghast_tear|slime_ball|"
            + "fermented_spider_eye|glistering_melon_slice|glass_bottle|experience_bottle|dragon_breath|"
            + "phantom_membrane|nautilus_shell|heart_of_the_sea|heavy_core|honeycomb|nether_star|shulker_shell|"
            + "turtle_scute|armadillo_scute|popped_chorus_fruit|prismarine_crystals|disc_fragment_5|firework_star|"
            + ".*_pottery_sherd|.*_smithing_template|.*_banner_pattern|.*trial_key|dragon_egg");

    static Category of(String id) {
        if (SPAWN.matcher(id).matches()) return SPAWN_EGGS;
        if (id.equals("raw_copper") || id.startsWith("prismarine_crystal") || id.equals("prismarine_shard")) return INGREDIENTS;
        if (COLORED_ITEMS.matcher(id).matches()) return COLORED;
        if (FOODS.matcher(id).matches()) return FOOD;
        if (COMBAT_ITEMS.matcher(id).matches()) return COMBAT;
        if (TOOL_ITEMS.matcher(id).matches()) return TOOLS;
        if (REDSTONE_ITEMS.matcher(id).matches()) return REDSTONE;
        if (FUNCTIONAL_ITEMS.matcher(id).matches()) return FUNCTIONAL;
        if (NATURAL_ITEMS.matcher(id).matches()) return NATURAL;
        if (BUILDING_ITEMS.matcher(id).matches()) return BUILDING;
        return INGREDIENT_ITEMS.matcher(id).matches() ? INGREDIENTS : UNCATEGORIZED;
    }

    // ---- ordering inside a category: keep families together, like the creative menu ----

    private static final List<String> FAMILIES = List.of(
            "oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak",
            "bamboo", "crimson", "warped", "stone", "cobblestone", "mossy_cobblestone", "stone_brick",
            "mossy_stone_brick", "granite", "diorite", "andesite", "deepslate", "tuff", "brick", "mud",
            "resin", "sandstone", "red_sandstone", "prismarine", "nether_brick", "blackstone", "end_stone",
            "purpur", "quartz", "copper", "wooden", "leather", "chainmail", "iron", "golden", "gold",
            "diamond", "netherite");

    private static final List<String> COLORS = List.of(
            "white", "light_gray", "gray", "black", "brown", "red", "orange", "yellow", "lime", "green",
            "cyan", "light_blue", "blue", "purple", "magenta", "pink");

    private static final List<String> SHAPES = List.of(
            "log", "stem", "wood", "hyphae", "planks", "stairs", "slab", "fence", "fence_gate", "door",
            "trapdoor", "wall", "sword", "shovel", "pickaxe", "axe", "hoe",
            "helmet", "chestplate", "leggings", "boots");

    private static final List<String> COLORED_TYPES = List.of(
            "wool", "carpet", "terracotta", "concrete", "concrete_powder", "glazed_terracotta",
            "glass", "glass_pane", "shulker_box", "bed", "candle", "banner");

    /** Longest entry of the list found as whole words inside the id, or -1. */
    private static int find(String id, List<String> list) {
        String padded = "_" + id + "_";
        int best = -1;
        for (int i = 0; i < list.size(); i++) {
            if (padded.contains("_" + list.get(i) + "_")
                    && (best < 0 || list.get(i).length() > list.get(best).length())) best = i;
        }
        return best;
    }

    private static int last(int index) {
        return index < 0 ? Integer.MAX_VALUE : index;
    }

    Comparator<String> order() {
        if (this == COLORED) {
            return Comparator.<String>comparingInt(id -> last(find(id.replace("stained_", ""), COLORED_TYPES)))
                    .thenComparingInt(id -> find(id, COLORS))
                    .thenComparing(Comparator.naturalOrder());
        }
        return Comparator.<String>comparingInt(id -> last(find(id, FAMILIES)))
                .thenComparingInt(id -> last(find(id, SHAPES)))
                .thenComparing(Comparator.naturalOrder());
    }
}
