package dev.mangamesyt.modernterrain;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

/**
 * Maps modern block names to blocks that exist in 1.16.5.
 * 1.16.5 has no deepslate, tuff or calcite, so those become the closest
 * vanilla block. Unknown names become stone.
 */
public final class BlockMapper {

    public static final BlockState AIR = Blocks.AIR.getDefaultState();

    private static final Map<String, String> ALIASES = new HashMap<>();
    private static final Map<String, BlockState> CACHE = new HashMap<>();

    static {
        // 1.18 deepslate layer
        alias("deepslate", Blocks.STONE);
        alias("cobbled_deepslate", Blocks.COBBLESTONE);
        alias("polished_deepslate", Blocks.POLISHED_ANDESITE);
        alias("deepslate_bricks", Blocks.STONE_BRICKS);
        alias("deepslate_tiles", Blocks.STONE_BRICKS);
        alias("chiseled_deepslate", Blocks.CHISELED_STONE_BRICKS);
        alias("cracked_deepslate_bricks", Blocks.CRACKED_STONE_BRICKS);
        alias("cracked_deepslate_tiles", Blocks.CRACKED_STONE_BRICKS);

        alias("tuff", Blocks.ANDESITE);
        alias("calcite", Blocks.DIORITE);
        alias("smooth_basalt", Blocks.BASALT);
        alias("dripstone_block", Blocks.TERRACOTTA);
        alias("pointed_dripstone", Blocks.TERRACOTTA);
        alias("moss_block", Blocks.MOSSY_COBBLESTONE);
        alias("mud", Blocks.DIRT);
        alias("muddy_mangrove_roots", Blocks.DIRT);
        alias("rooted_dirt", Blocks.DIRT);
        alias("mud_bricks", Blocks.BRICKS);
        alias("packed_mud", Blocks.DIRT);

        // 1.17 stone family
        alias("copper_ore", Blocks.IRON_ORE);
        alias("deepslate_copper_ore", Blocks.IRON_ORE);
        alias("raw_copper_block", Blocks.IRON_BLOCK);
        alias("copper_block", Blocks.IRON_BLOCK);
        alias("amethyst_block", Blocks.PURPUR_BLOCK);
        alias("budding_amethyst", Blocks.PURPUR_BLOCK);

        // 1.19 sculk family
        alias("sculk", Blocks.OBSIDIAN);
        alias("sculk_catalyst", Blocks.OBSIDIAN);
        alias("sculk_vein", Blocks.OBSIDIAN);
        alias("sculk_shrieker", Blocks.OBSIDIAN);
    }

    private BlockMapper() {
    }

    private static void alias(String name, Block block) {
        ALIASES.put("minecraft:" + name, Registry.BLOCK.getId(block).toString());
    }

    public static BlockState get(String name) {
        BlockState cached = CACHE.get(name);
        if (cached != null) {
            return cached;
        }
        String mapped = ALIASES.getOrDefault(name, name);
        Block block = Registry.BLOCK.get(new Identifier(mapped));
        BlockState state = block.getDefaultState();
        if (state.isAir() && !"minecraft:air".equals(name)) {
            state = Blocks.STONE.getDefaultState();
        }
        CACHE.put(name, state);
        return state;
    }
}
