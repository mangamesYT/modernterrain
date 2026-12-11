package dev.mangamesyt.modernterrain;

import net.minecraft.block.BlockState;

/**
 * One 16x16x16 chunk section that lives outside the normal 1.16.5 world.
 */
public final class Section {

    public final int chunkX;
    public final int chunkZ;
    public final int sectionY;
    public final BlockState[] states;
    public final long receivedAt;

    public Section(int chunkX, int chunkZ, int sectionY, BlockState[] states) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.sectionY = sectionY;
        this.states = states;
        this.receivedAt = System.currentTimeMillis();
    }

    public static int index(int x, int y, int z) {
        return (y << 8) | (z << 4) | x;
    }

    /** Number of blocks that are not air. Used by the log lines. */
    public int blockCount() {
        int count = 0;
        for (BlockState state : states) {
            if (state != null && !state.isAir()) {
                count++;
            }
        }
        return count;
    }
}
