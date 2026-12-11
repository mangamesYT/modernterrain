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
 * A name that is not in the table and not in 1.16.5 becomes stone.
 */
public final class BlockMapper {

    public static final BlockState AIR = Blocks.AIR.getDefaultState();

    private static final Map<String, BlockState> ALIASES = new HashMap<>();
    private static final Map<String, BlockState> CACHE = new HashMap<>();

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
        alias("sculk_sensor", Blocks.DARK_PRISMARINE);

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

    public static BlockState get(String name) {
        BlockState cached = CACHE.get(name);
        if (cached != null) {
            return cached;
        }
        BlockState state = ALIASES.get(name);
        if (state == null) {
            Block block = Registry.BLOCK.get(new Identifier(name));
            state = block.getDefaultState();
            boolean airName = "minecraft:air".equals(name)
                    || "minecraft:cave_air".equals(name)
                    || "minecraft:void_air".equals(name);
            if (state.isAir() && !airName) {
                state = Blocks.STONE.getDefaultState();
            }
        }
        CACHE.put(name, state);
        return state;
    }
}
