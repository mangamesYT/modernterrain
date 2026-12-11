package dev.mangamesyt.modernterrain;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

/**
 * Stand-in blocks for blocks that 1.16.5 does not have.
 *
 * The table copies what ViaBackwards shows on a 1.16.5 client, so the drawn
 * overlay looks the same as the terrain around it. Sources:
 * ViaVersion/Mappings, mappings/diff/mapping-1.17to1.16.2.json ("blockstates")
 * and mappings/diff/mapping-1.19to1.18.json ("blockstates").
 *
 * Names from newer versions are handled in three steps:
 * 1. An exact name in the table below.
 * 2. The block exists in 1.16.5, so it is used as it is.
 * 3. Rules: "waxed_" is dropped, new wood types become oak, new stone
 *    families become old blocks, and shapes (slab, stairs, wall, ...) use the
 *    block under them. A name that no rule matches becomes stone.
 */
public final class BlockMapper {

    public static final BlockState AIR = Blocks.AIR.getDefaultState();

    private static final Map<String, BlockState> ALIASES = new HashMap<>();
    private static final Map<String, BlockState> CACHE = new HashMap<>();

    /** Wood types that 1.16.5 does not have. They are drawn as oak. */
    private static final String[] NEW_WOODS = {
            "pale_oak", "poplar", "cherry", "mangrove", "bamboo"
    };

    /** Shape suffixes, longest first. Each one is removed to find the base block. */
    private static final String[] SHAPES = {
            "wall_hanging_sign", "hanging_sign", "pressure_plate", "fence_gate",
            "trapdoor", "stairs", "button", "slab", "wall", "fence", "door", "sign"
    };

    static {
        // 1.17 deepslate: ViaBackwards sends blackstone to 1.16 clients.
        alias("deepslate", Blocks.BLACKSTONE);
        alias("cobbled_deepslate", Blocks.POLISHED_BLACKSTONE);
        alias("polished_deepslate", Blocks.POLISHED_BLACKSTONE);
        alias("deepslate_bricks", Blocks.BLACKSTONE);
        alias("deepslate_tiles", Blocks.BLACKSTONE);
        alias("chiseled_deepslate", Blocks.BLACKSTONE);
        alias("cracked_deepslate_bricks", Blocks.BLACKSTONE);
        alias("cracked_deepslate_tiles", Blocks.BLACKSTONE);
        alias("reinforced_deepslate", Blocks.OBSIDIAN);
        alias("infested_deepslate", Blocks.COAL_ORE);

        // Deepslate ores keep the ore look.
        alias("deepslate_coal_ore", Blocks.COAL_ORE);
        alias("deepslate_iron_ore", Blocks.IRON_ORE);
        alias("deepslate_copper_ore", Blocks.IRON_ORE);
        alias("deepslate_gold_ore", Blocks.GOLD_ORE);
        alias("deepslate_redstone_ore", Blocks.REDSTONE_ORE);
        alias("deepslate_emerald_ore", Blocks.EMERALD_ORE);
        alias("deepslate_lapis_ore", Blocks.LAPIS_ORE);
        alias("deepslate_diamond_ore", Blocks.DIAMOND_ORE);

        // 1.17 stone family.
        alias("tuff", Blocks.COBBLESTONE);
        alias("calcite", Blocks.POLISHED_DIORITE);
        alias("smooth_basalt", Blocks.BASALT);
        alias("dripstone_block", Blocks.GRANITE);
        alias("pointed_dripstone", Blocks.GRANITE);
        alias("copper_ore", Blocks.IRON_ORE);
        alias("raw_copper_block", Blocks.IRON_BLOCK);
        alias("raw_iron_block", Blocks.IRON_BLOCK);
        alias("raw_gold_block", Blocks.GOLD_BLOCK);
        alias("amethyst_block", Blocks.PURPUR_BLOCK);
        alias("budding_amethyst", Blocks.PURPUR_PILLAR);
        alias("amethyst_cluster", Blocks.BUBBLE_CORAL_FAN);
        alias("large_amethyst_bud", Blocks.BUBBLE_CORAL_FAN);
        alias("medium_amethyst_bud", Blocks.BUBBLE_CORAL_FAN);
        alias("small_amethyst_bud", Blocks.BUBBLE_CORAL_FAN);
        alias("tinted_glass", Blocks.BLACK_STAINED_GLASS);
        alias("powder_snow", Blocks.SNOW_BLOCK);
        alias("lightning_rod", Blocks.END_ROD);

        // 1.17 plants.
        alias("moss_block", Blocks.GRASS_BLOCK);
        alias("moss_carpet", Blocks.GREEN_CARPET);
        alias("rooted_dirt", Blocks.COARSE_DIRT);
        alias("hanging_roots", Blocks.FERN);
        alias("azalea", Blocks.OAK_LEAVES);
        alias("flowering_azalea", Blocks.OAK_LEAVES);
        alias("azalea_leaves", Blocks.OAK_LEAVES);
        alias("flowering_azalea_leaves", Blocks.OAK_LEAVES);
        alias("spore_blossom", Blocks.PEONY);
        alias("cave_vines", Blocks.FERN);
        alias("cave_vines_plant", Blocks.FERN);
        alias("big_dripleaf", Blocks.TALL_GRASS);
        alias("small_dripleaf", Blocks.LARGE_FERN);
        alias("glow_lichen", Blocks.AIR);
        alias("light", Blocks.AIR);

        // 1.19 deep dark.
        alias("sculk", Blocks.BLACK_CONCRETE_POWDER);
        alias("sculk_vein", Blocks.AIR);
        alias("sculk_catalyst", Blocks.END_STONE);
        alias("sculk_shrieker", Blocks.END_PORTAL_FRAME);
        alias("sculk_sensor", Blocks.DARK_PRISMARINE);
        alias("calibrated_sculk_sensor", Blocks.DARK_PRISMARINE);

        // 1.19 mangrove and mud.
        alias("mud", Blocks.COARSE_DIRT);
        alias("muddy_mangrove_roots", Blocks.COARSE_DIRT);
        alias("mangrove_roots", Blocks.OAK_LOG);
        alias("mud_bricks", Blocks.BRICKS);
        alias("packed_mud", Blocks.BRICKS);
        alias("frogspawn", Blocks.AIR);
        alias("ochre_froglight", Blocks.SEA_LANTERN);
        alias("verdant_froglight", Blocks.SEA_LANTERN);
        alias("pearlescent_froglight", Blocks.SEA_LANTERN);

        // 1.21 trial chambers.
        alias("trial_spawner", Blocks.SPAWNER);
        alias("vault", Blocks.OBSIDIAN);
        alias("crafter", Blocks.CRAFTING_TABLE);
        alias("heavy_core", Blocks.IRON_BLOCK);

        // 1.21.2 pale garden.
        alias("creaking_heart", Blocks.OAK_LOG);
        alias("pale_hanging_moss", Blocks.AIR);

        // 1.21.4 to 1.21.9 plants and small blocks.
        alias("short_grass", Blocks.GRASS);
        alias("bush", Blocks.OAK_LEAVES);
        alias("firefly_bush", Blocks.OAK_LEAVES);
        alias("leaf_litter", Blocks.AIR);
        alias("wildflowers", Blocks.POPPY);
        alias("cactus_flower", Blocks.POPPY);
        alias("shelf_mushroom", Blocks.BROWN_MUSHROOM);
        alias("short_dry_grass", Blocks.DEAD_BUSH);
        alias("tall_dry_grass", Blocks.DEAD_BUSH);
        alias("red_shrub", Blocks.DEAD_BUSH);
        alias("open_eyeblossom", Blocks.POPPY);
        alias("closed_eyeblossom", Blocks.POPPY);
        alias("golden_dandelion", Blocks.DANDELION);

        // 26.x blocks.
        alias("dried_ghast", Blocks.BONE_BLOCK);
        alias("straw_bed", Blocks.HAY_BLOCK);
        alias("iron_chain", Blocks.IRON_BARS);
        alias("potent_sulfur", Blocks.YELLOW_CONCRETE);
    }

    static {
        // Copper: ViaBackwards shows bricks for every copper block.
        String[] copper = {
                "copper_block", "exposed_copper", "weathered_copper", "oxidized_copper",
                "cut_copper", "exposed_cut_copper", "weathered_cut_copper", "oxidized_cut_copper",
                "waxed_copper_block", "waxed_exposed_copper", "waxed_weathered_copper", "waxed_oxidized_copper",
                "waxed_cut_copper", "waxed_exposed_cut_copper", "waxed_weathered_cut_copper",
                "waxed_oxidized_cut_copper", "copper_grate", "copper_bulb"
        };
        for (String name : copper) {
            alias(name, Blocks.BRICKS);
        }

        // 1.21 tuff family follows tuff.
        String[] tuff = {
                "tuff_bricks", "chiseled_tuff", "chiseled_tuff_bricks", "polished_tuff"
        };
        for (String name : tuff) {
            alias(name, Blocks.COBBLESTONE);
        }
    }

    private BlockMapper() {
    }

    private static void alias(String name, Block block) {
        ALIASES.put("minecraft:" + name, block.getDefaultState());
    }

    private static boolean isAirName(String name) {
        return "minecraft:air".equals(name)
                || "minecraft:cave_air".equals(name)
                || "minecraft:void_air".equals(name);
    }

    public static BlockState get(String name) {
        BlockState cached = CACHE.get(name);
        if (cached != null) {
            return cached;
        }
        BlockState state = resolve(name);
        if (state == null) {
            state = isAirName(name) ? AIR : Blocks.STONE.getDefaultState();
        }
        CACHE.put(name, state);
        return state;
    }

    /** Returns null when no rule matches. */
    private static BlockState resolve(String name) {
        if (isAirName(name)) {
            return AIR;
        }

        BlockState alias = ALIASES.get(name);
        if (alias != null) {
            return alias;
        }

        BlockState vanilla = vanilla(name);
        if (vanilla != null) {
            return vanilla;
        }

        String path = name.startsWith("minecraft:") ? name.substring("minecraft:".length()) : name;

        if (path.startsWith("waxed_")) {
            BlockState state = resolve("minecraft:" + path.substring("waxed_".length()));
            if (state != null) {
                return state;
            }
        }

        // 1.21 to 26.x stone and metal families.
        if (path.contains("copper")) {
            if (path.endsWith("_bars") || path.endsWith("_chain")) {
                return Blocks.IRON_BARS.getDefaultState();
            }
            if (path.endsWith("_lantern") || path.endsWith("_torch")) {
                return Blocks.SEA_LANTERN.getDefaultState();
            }
            return Blocks.BRICKS.getDefaultState();
        }
        if (path.contains("tuff")) {
            return Blocks.COBBLESTONE.getDefaultState();
        }
        if (path.contains("cinnabar")) {
            return Blocks.RED_CONCRETE.getDefaultState();
        }
        if (path.contains("sulfur")) {
            return Blocks.YELLOW_CONCRETE.getDefaultState();
        }
        if (path.contains("resin")) {
            return Blocks.ORANGE_TERRACOTTA.getDefaultState();
        }

        // New wood types.
        for (String wood : NEW_WOODS) {
            if (path.startsWith(wood + "_")) {
                String rest = path.substring(wood.length() + 1);
                BlockState state = resolve("minecraft:oak_" + rest);
                return state != null ? state : Blocks.OAK_PLANKS.getDefaultState();
            }
        }

        if (path.endsWith("_leaves")) {
            return Blocks.OAK_LEAVES.getDefaultState();
        }
        if (path.endsWith("_sapling")) {
            return Blocks.OAK_SAPLING.getDefaultState();
        }

        // Shelves are from 1.21.9. They are drawn as the planks of their wood.
        if (path.endsWith("_shelf")) {
            String base = path.substring(0, path.length() - "_shelf".length());
            BlockState state = resolve("minecraft:" + base + "_planks");
            return state != null ? state : Blocks.OAK_PLANKS.getDefaultState();
        }

        // Slabs, stairs, walls and the other shapes use the block under them.
        for (String shape : SHAPES) {
            if (path.endsWith("_" + shape)) {
                String base = path.substring(0, path.length() - shape.length() - 1);
                return resolve("minecraft:" + base);
            }
        }

        if (path.contains("moss")) {
            return path.contains("carpet") ? Blocks.GREEN_CARPET.getDefaultState() : Blocks.GRASS_BLOCK.getDefaultState();
        }

        return null;
    }

    /** The block in 1.16.5, or null when the game does not have it. */
    private static BlockState vanilla(String name) {
        try {
            Block block = Registry.BLOCK.get(new Identifier(name));
            BlockState state = block.getDefaultState();
            return state.isAir() ? null : state;
        } catch (RuntimeException e) {
            return null;
        }
    }
}
