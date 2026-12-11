package dev.mangamesyt.modernterrain;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.systems.RenderSystem;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.Vec3d;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Draws the received sections as simple textured cubes.
 *
 * Limits: no smooth lighting, no biome colours, no entities, and the draw
 * distance is fixed at RENDER_DISTANCE_CHUNKS.
 */
public final class TerrainRenderer {

    private static final Logger LOGGER = LogManager.getLogger("modernterrain");

    private static final int RENDER_DISTANCE_CHUNKS = 8;
    private static final int MAX_SECTIONS = 1024;
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final long LOG_INTERVAL_MS = 5_000L;

    /** Cube corners for the 6 faces, in outside-facing order. */
    private static final int[][] VERTICES = {
            {1, 0, 1, 1, 0, 0, 1, 1, 0, 1, 1, 1}, // +X
            {0, 0, 0, 0, 0, 1, 0, 1, 1, 0, 1, 0}, // -X
            {0, 1, 1, 1, 1, 1, 1, 1, 0, 0, 1, 0}, // +Y
            {0, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 1}, // -Y
            {0, 0, 1, 1, 0, 1, 1, 1, 1, 0, 1, 1}, // +Z
            {1, 0, 0, 0, 0, 0, 0, 1, 0, 1, 1, 0}  // -Z
    };

    private static final int[][] DIRECTIONS = {
            {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
    };

    private static final float[][] UV = {
            {0, 1}, {1, 1}, {1, 0}, {0, 0}
    };

    private static final Map<Block, Sprite> SPRITES = new HashMap<>();

    private static long lastLog;
    private static long lastDrawn = -1;
    private static int errors;

    private TerrainRenderer() {
    }

    public static void render(WorldRenderContext context) {
        try {
            renderSections(context);
        } catch (Throwable t) {
            if (errors++ < 3) {
                LOGGER.error("[modernterrain] draw failed, overlay is off", t);
            }
        }
    }

    private static void renderSections(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || context.camera() == null) {
            return;
        }
        VertexConsumerProvider consumers = context.consumers();
        if (consumers == null) {
            return;
        }
        Collection<Section> sections = ModernTerrainClient.STORE.snapshot();
        if (sections.isEmpty()) {
            return;
        }

        Vec3d camera = context.camera().getPos();
        client.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE);
        VertexConsumer buffer = consumers.getBuffer(RenderLayer.getSolid());

        MatrixStack matrices = context.matrixStack();
        matrices.push();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        Matrix4f matrix = matrices.peek().getModel();

        double maxDistance = RENDER_DISTANCE_CHUNKS * 16.0 + 16.0;
        double maxDistanceSquared = maxDistance * maxDistance;
        long drawn = 0;
        try {
            for (Section section : sections) {
                if (drawn >= MAX_SECTIONS) {
                    break;
                }
                double dx = (section.chunkX << 4) + 8.0 - camera.x;
                double dz = (section.chunkZ << 4) + 8.0 - camera.z;
                if (dx * dx + dz * dz > maxDistanceSquared) {
                    continue;
                }
                drawSection(section, buffer, matrix);
                drawn++;
            }
        } finally {
            matrices.pop();
        }

        RenderSystem.enableDepthTest();
        ((VertexConsumerProvider.Immediate) consumers).draw(RenderLayer.getSolid());

        long now = System.currentTimeMillis();
        if (drawn > 0 && (lastDrawn < 0 || now - lastLog > LOG_INTERVAL_MS)) {
            lastLog = now;
            lastDrawn = drawn;
            LOGGER.info("[modernterrain] drawing {} section(s), {} in store", drawn, sections.size());
        }
    }

    private static void drawSection(Section section, VertexConsumer buffer, Matrix4f matrix) {
        int baseX = section.chunkX << 4;
        int baseY = section.sectionY << 4;
        int baseZ = section.chunkZ << 4;
        BlockState[] states = section.states;

        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    BlockState state = states[Section.index(x, y, z)];
                    if (state == null || state.isAir()) {
                        continue;
                    }
                    for (int face = 0; face < 6; face++) {
                        int nx = x + DIRECTIONS[face][0];
                        int ny = y + DIRECTIONS[face][1];
                        int nz = z + DIRECTIONS[face][2];
                        if (nx >= 0 && nx < 16 && ny >= 0 && ny < 16 && nz >= 0 && nz < 16) {
                            BlockState neighbour = states[Section.index(nx, ny, nz)];
                            if (neighbour != null && neighbour.getMaterial().isSolid()) {
                                continue;
                            }
                        }
                        addFace(buffer, matrix, state, baseX + x, baseY + y, baseZ + z, face);
                    }
                }
            }
        }
    }

    private static void addFace(VertexConsumer buffer, Matrix4f matrix, BlockState state,
                                int x, int y, int z, int face) {
        Sprite sprite = sprite(state);
        float minU = sprite.getMinU();
        float maxU = sprite.getMaxU();
        float minV = sprite.getMinV();
        float maxV = sprite.getMaxV();

        int[] corners = VERTICES[face];
        float normalX = DIRECTIONS[face][0];
        float normalY = DIRECTIONS[face][1];
        float normalZ = DIRECTIONS[face][2];

        for (int i = 0; i < 4; i++) {
            float px = x + corners[i * 3];
            float py = y + corners[i * 3 + 1];
            float pz = z + corners[i * 3 + 2];
            float u = minU + (maxU - minU) * UV[i][0];
            float v = minV + (maxV - minV) * UV[i][1];
            buffer.vertex(matrix, px, py, pz)
                    .color(255, 255, 255, 255)
                    .texture(u, v)
                    .light(FULL_BRIGHT, FULL_BRIGHT)
                    .normal(normalX, normalY, normalZ)
                    .next();
        }
    }

    private static Sprite sprite(BlockState state) {
        Block block = state.getBlock();
        Sprite sprite = SPRITES.get(block);
        if (sprite == null) {
            sprite = MinecraftClient.getInstance().getBlockRenderManager()
                    .getModel(block.getDefaultState()).getSprite();
            SPRITES.put(block, sprite);
        }
        return sprite;
    }
}
