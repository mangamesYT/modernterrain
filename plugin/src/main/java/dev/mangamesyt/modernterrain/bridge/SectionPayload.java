package dev.mangamesyt.modernterrain.bridge;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;

import org.bukkit.Material;
import org.bukkit.World;

/**
 * Builds one plugin message for one 16x16x16 chunk section.
 *
 * Wire format (must match the mod's SectionDecoder):
 *   int    magic (0x4D543031)
 *   zlib(
 *     int    chunkX
 *     int    chunkZ
 *     int    sectionY
 *     varint paletteSize
 *     UTF    palette entry, paletteSize times
 *     4096 x varint block index (0 = air)
 *   )
 */
public final class SectionPayload {

    private static final int MAGIC = 0x4D543031;
    private static final int MAX_MESSAGE_BYTES = 30_000;

    private SectionPayload() {
    }

    /** Returns null when the section has no visible blocks or is too big. */
    public static byte[] encode(World world, int chunkX, int chunkZ, int sectionY) {
        int baseX = chunkX << 4;
        int baseY = sectionY << 4;
        int baseZ = chunkZ << 4;

        int[] indices = new int[4096];
        Map<String, Integer> paletteIndex = new HashMap<>();
        List<String> palette = new ArrayList<>();
        boolean anyBlock = false;

        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    Material material = world.getBlockAt(baseX + x, baseY + y, baseZ + z).getType();
                    if (material.isAir()) {
                        continue;
                    }
                    String name = material.getKey().toString();
                    Integer index = paletteIndex.get(name);
                    if (index == null) {
                        palette.add(name);
                        index = palette.size();
                        paletteIndex.put(name, index);
                    }
                    indices[(y << 8) | (z << 4) | x] = index;
                    anyBlock = true;
                }
            }
        }
        if (!anyBlock) {
            return null;
        }

        try {
            ByteArrayOutputStream rawBytes = new ByteArrayOutputStream(8192);
            DataOutputStream raw = new DataOutputStream(rawBytes);
            raw.writeInt(chunkX);
            raw.writeInt(chunkZ);
            raw.writeInt(sectionY);
            writeVarInt(raw, palette.size());
            for (String name : palette) {
                raw.writeUTF(name);
            }
            for (int index : indices) {
                writeVarInt(raw, index);
            }
            raw.flush();

            ByteArrayOutputStream compressed = new ByteArrayOutputStream(8192);
            DeflaterOutputStream deflater = new DeflaterOutputStream(compressed, new Deflater(Deflater.BEST_SPEED));
            deflater.write(rawBytes.toByteArray());
            deflater.close();

            byte[] body = compressed.toByteArray();
            ByteArrayOutputStream outBytes = new ByteArrayOutputStream(body.length + 4);
            DataOutputStream out = new DataOutputStream(outBytes);
            out.writeInt(MAGIC);
            out.write(body);
            out.flush();

            byte[] payload = outBytes.toByteArray();
            if (payload.length > MAX_MESSAGE_BYTES) {
                return null;
            }
            return payload;
        } catch (IOException e) {
            return null;
        }
    }

    private static void writeVarInt(DataOutputStream out, int value) throws IOException {
        while ((value & 0xFFFFFF80) != 0) {
            out.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        out.writeByte(value);
    }
}
