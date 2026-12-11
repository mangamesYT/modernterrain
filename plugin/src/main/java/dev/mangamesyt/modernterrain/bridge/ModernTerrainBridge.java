package dev.mangamesyt.modernterrain.bridge;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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

    private final Map<UUID, Integer> cursors = new ConcurrentHashMap<>();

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
    }

    private void tick() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            sendAround(player);
        }
    }

    private void sendAround(Player player) {
        World world = player.getWorld();
        int minSection = world.getMinHeight() >> 4;
        int maxSection = (world.getMaxHeight() >> 4) - 1;
        if (minSection >= 0 && maxSection <= 15) {
            return;
        }
        if (!player.getListeningPluginChannels().contains(CHANNEL)) {
            return;
        }

        List<int[]> positions = new ArrayList<>();
        int chunkX = player.getLocation().getBlockX() >> 4;
        int chunkZ = player.getLocation().getBlockZ() >> 4;
        for (int dx = -viewDistanceChunks; dx <= viewDistanceChunks; dx++) {
            for (int dz = -viewDistanceChunks; dz <= viewDistanceChunks; dz++) {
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
        int index = cursor;
        while (scanned < positions.size() && budget > 0) {
            int[] position = positions.get(index);
            byte[] payload = SectionPayload.encode(world, position[0], position[1], position[2]);
            if (payload != null) {
                player.sendPluginMessage(this, CHANNEL, payload);
                budget--;
            }
            scanned++;
            index = (index + 1) % positions.size();
        }
        cursors.put(player.getUniqueId(), index);
    }
}
