package dev.mangamesyt.modernterrain.smoke;

import dev.mangamesyt.modernterrain.bridge.SectionPayload;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.zip.InflaterInputStream;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Test-only plugin. It runs on a real Paper 26.3 server next to
 * ModernTerrainBridge and checks the section encoder.
 * Prints SMOKE TEST PASSED or SMOKE TEST FAILED in the server log.
 */
public final class SmokeTest extends JavaPlugin {

    private static final int MAGIC = 0x4D543031;
    private static final int MAX_MESSAGE_BYTES = 30_000;

    @Override
    public void onEnable() {
        // Wait a bit so the server is fully up before the checks.
        getServer().getScheduler().runTaskLater(this, this::run, 40L);
    }

    private void run() {
        try {
            World world = Bukkit.getWorlds().get(0);
            int cx = 4;
            int cz = 4;
            int sy = 10; // section y 160..175, high in the sky

            // 1. An air-only section must give no payload.
            byte[] empty = SectionPayload.encode(world, cx, cz, sy);
            if (empty != null) {
                throw new AssertionError("air-only section returned " + empty.length + " bytes, expected null");
            }

            // 2. Place three blocks in that section.
            world.getBlockAt(cx * 16 + 1, sy * 16 + 6, cz * 16 + 1).setType(Material.STONE);
            world.getBlockAt(cx * 16 + 2, sy * 16 + 6, cz * 16 + 1).setType(Material.DIRT);
            world.getBlockAt(cx * 16 + 1, sy * 16 + 7, cz * 16 + 1).setType(Material.GLASS);

            // 3. Encode it and check the bytes.
            byte[] payload = SectionPayload.encode(world, cx, cz, sy);
            if (payload == null) {
                throw new AssertionError("encode returned null for a section with 3 blocks");
            }
            if (payload.length > MAX_MESSAGE_BYTES) {
                throw new AssertionError("payload too big: " + payload.length + " bytes");
            }
            checkPayload(world, payload, cx, cz, sy);

            getLogger().info("SMOKE TEST PASSED");
        } catch (Throwable t) {
            getLogger().severe("SMOKE TEST FAILED: " + t);
            t.printStackTrace();
        } finally {
            Bukkit.shutdown();
        }
    }

    private static void checkPayload(World world, byte[] payload, int cx, int cz, int sy) throws IOException {
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(payload));
        int magic = in.readInt();
        if (magic != MAGIC) {
            throw new AssertionError("bad magic 0x" + Integer.toHexString(magic));
        }

        DataInputStream body = new DataInputStream(new InflaterInputStream(in));
        int gotX = body.readInt();
        int gotZ = body.readInt();
        int gotY = body.readInt();
        if (gotX != cx || gotZ != cz || gotY != sy) {
            throw new AssertionError("bad position " + gotX + " " + gotZ + " " + gotY);
        }

        int paletteSize = readVarInt(body);
        if (paletteSize < 1 || paletteSize > 4096) {
            throw new AssertionError("bad palette size " + paletteSize);
        }
        String[] palette = new String[paletteSize];
        for (int i = 0; i < paletteSize; i++) {
            palette[i] = body.readUTF();
        }

        int baseX = cx << 4;
        int baseY = sy << 4;
        int baseZ = cz << 4;
        int nonAir = 0;
        for (int i = 0; i < 4096; i++) {
            int index = readVarInt(body);
            int x = i & 15;
            int z = (i >> 4) & 15;
            int y = (i >> 8) & 15;
            String expected = world.getBlockAt(baseX + x, baseY + y, baseZ + z).getType().getKey().toString();
            if (expected.equals("minecraft:air") || expected.equals("minecraft:cave_air") || expected.equals("minecraft:void_air")) {
                if (index != 0) {
                    throw new AssertionError("expected air at " + i + " but got index " + index);
                }
            } else {
                if (index <= 0 || index > paletteSize) {
                    throw new AssertionError("bad index " + index + " for " + expected + " at " + i);
                }
                if (!palette[index - 1].equals(expected)) {
                    throw new AssertionError("palette has " + palette[index - 1] + " but world has " + expected + " at " + i);
                }
                nonAir++;
            }
        }
        if (nonAir != 3) {
            throw new AssertionError("expected 3 non-air blocks, got " + nonAir);
        }
        if (body.read() != -1) {
            throw new AssertionError("extra bytes after the section");
        }
    }

    private static int readVarInt(DataInputStream in) throws IOException {
        int value = 0;
        int shift = 0;
        while (true) {
            int b = in.readUnsignedByte();
            value |= (b & 0x7F) << shift;
            if ((b & 0x80) == 0) {
                return value;
            }
            shift += 7;
            if (shift > 28) {
                throw new IOException("varint too long");
            }
        }
    }
}
