package dev.mangamesyt.modernterrain;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.util.math.ChunkSectionPos;

/**
 * Holds the sections the server sent. Sections expire when the server stops
 * refreshing them, for example after a teleport.
 */
public final class SectionStore {

    private static final long TTL_MS = 15_000L;

    private final Map<Long, Section> sections = new ConcurrentHashMap<>();

    public void put(Section section) {
        sections.put(ChunkSectionPos.asLong(section.chunkX, section.sectionY, section.chunkZ), section);
    }

    public int size() {
        return sections.size();
    }

    public Collection<Section> snapshot() {
        long now = System.currentTimeMillis();
        sections.entrySet().removeIf(entry -> now - entry.getValue().receivedAt > TTL_MS);
        List<Section> copy = new ArrayList<>(sections.size());
        for (Section section : sections.values()) {
            copy.add(section);
        }
        return copy;
    }

    public void clear() {
        sections.clear();
    }
}
