package dev.mangamesyt.modernterrain;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.zip.InflaterInputStream;

import net.minecraft.block.BlockState;

/**
 * Decodes the payload written by the ModernTerrainBridge plugin.
 *
 * Wire format:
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
public final class SectionDecoder {

    private static final int MAGIC = 0x4D543031;

    private SectionDecoder() {
    }

    public static Section decode(byte[] data) {
        if (data.length < 8) {
            return null;
        }
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(data));
            if (in.readInt() != MAGIC) {
                return null;
            }
            DataInputStream body = new DataInputStream(new InflaterInputStream(in));

            int chunkX = body.readInt();
            int chunkZ = body.readInt();
            int sectionY = body.readInt();

            int paletteSize = readVarInt(body);
            if (paletteSize < 0 || paletteSize > 4096) {
                return null;
            }
            String[] palette = new String[paletteSize];
            for (int i = 0; i < paletteSize; i++) {
                palette[i] = body.readUTF();
            }

            BlockState[] states = new BlockState[4096];
            for (int i = 0; i < states.length; i++) {
                int index = readVarInt(body);
                if (index <= 0 || index > paletteSize) {
                    states[i] = BlockMapper.AIR;
                } else {
                    states[i] = BlockMapper.get(palette[index - 1]);
                }
            }
            return new Section(chunkX, chunkZ, sectionY, states);
        } catch (IOException | RuntimeException e) {
            return null;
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
