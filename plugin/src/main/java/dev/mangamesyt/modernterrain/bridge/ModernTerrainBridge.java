package dev.mangamesyt.modernterrain.bridge;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Sends the terrain outside y 0..255 to clients that run the ModernTerrain mod.
 * ViaBackwards drops that terrain for older clients. This plugin sends it on a
 * second, mod-only channel, and the mod draws it.
 */
public final class ModernTerrainBridge extends JavaPlugin {

    public static final String CHANNEL = "modernterrain:sections";

    /** Do not send to a player for this long after first seeing them. */
    private static final long JOIN_GRACE_MS = 3_000L;
    private static final long LOG_INTERVAL_MS = 10_000L;

    private final Map<UUID, Integer> cursors = new ConcurrentHashMap<>();
    private final Map<UUID, Long> firstSeen = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastLog = new ConcurrentHashMap<>();
    private final Set<UUID> warnedNoChannel = new HashSet<>();

    private int sectionsPerTick;
    private int viewDistanceChunks;
    private int intervalTicks;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        sectionsPerTick = Math.max(1, getConfig().getInt("sections-per-tick", 8));
        viewDistanceChunks = Math.max(1, getConfig().getInt("view-distance-chunks", 4));
        intervalTicks = Math.max(1, getConfig().getInt("interval-ticks", 20));

        getServer().getMessenger().registerOutgoingPluginChannel(this, CHANNEL);
        getServer().getScheduler().runTaskTimer(this, this::tick, 20L, intervalTicks);

        getLogger().info("ModernTerrainBridge enabled on channel " + CHANNEL);
    }

    @Override
    public void onDisable() {
        getServer().getMessenger().unregisterOutgoingPluginChannel(this, CHANNEL);
        cursors.clear();
        firstSeen.clear();
        lastLog.clear();
        warnedNoChannel.clear();
    }

    private void tick() {
        // An exception here would cancel the timer for good, so catch everything.
        for (Player player : Bukkit.getOnlinePlayers()) {
            try {
                sendAround(player);
            } catch (RuntimeException e) {
                getLogger().warning("Skip " + player.getName() + ": " + e);
            }
        }
    }

    private void sendAround(Player player) {
        World world = player.getWorld();
        int minSection = world.getMinHeight() >> 4;
        int maxSection = (world.getMaxHeight() >> 4) - 1;
        if (minSection >= 0 && maxSection <= 15) {
            return;
        }

        long now = System.currentTimeMillis();
        Long seen = firstSeen.get(player.getUniqueId());
        if (seen == null) {
            firstSeen.put(player.getUniqueId(), now);
            return;
        }
        if (now - seen < JOIN_GRACE_MS) {
            // Let the client finish the loading screen first.
            return;
        }

        if (!player.getListeningPluginChannels().contains(CHANNEL)) {
            if (warnedNoChannel.add(player.getUniqueId())) {
                getLogger().info(player.getName() + " has no ModernTerrain mod, not sending terrain");
            }
            return;
        }
        warnedNoChannel.remove(player.getUniqueId());

        List<int[]> positions = new ArrayList<>();
        int chunkX = player.getLocation().getBlockX() >> 4;
        int chunkZ = player.getLocation().getBlockZ() >> 4;
        for (int dx = -viewDistanceChunks; dx <= viewDistanceChunks; dx++) {
            for (int dz = -viewDistanceChunks; dz <= viewDistanceChunks; dz++) {
                // getBlockAt would load and generate a missing chunk on the main
                // thread and freeze the server, so skip chunks that are not loaded.
                if (!world.isChunkLoaded(chunkX + dx, chunkZ + dz)) {
                    continue;
                }
                for (int sectionY = minSection; sectionY < 0; sectionY++) {
                    positions.add(new int[] {chunkX + dx, chunkZ + dz, sectionY});
                }
                for (int sectionY = 16; sectionY <= maxSection; sectionY++) {
                    positions.add(new int[] {chunkX + dx, chunkZ + dz, sectionY});
                }
            }
        }
        if (positions.isEmpty()) {
            return;
        }

        int cursor = cursors.getOrDefault(player.getUniqueId(), 0);
        if (cursor < 0 || cursor >= positions.size()) {
            cursor = 0;
        }

        int budget = sectionsPerTick;
        int scanned = 0;
        int sent = 0;
        int index = cursor;
        while (scanned < positions.size() && budget > 0) {
            int[] position = positions.get(index);
            byte[] payload = SectionPayload.encode(world, position[0], position[1], position[2]);
            if (payload != null) {
                player.sendPluginMessage(this, CHANNEL, payload);
                budget--;
                sent++;
            }
            scanned++;
            index = (index + 1) % positions.size();
        }
        cursors.put(player.getUniqueId(), index);

        Long logged = lastLog.get(player.getUniqueId());
        if (logged == null || now - logged > LOG_INTERVAL_MS) {
            lastLog.put(player.getUniqueId(), now);
            getLogger().info("sent " + sent + " section(s) to " + player.getName()
                    + ", " + positions.size() + " section(s) in view");
        }
    }
}
