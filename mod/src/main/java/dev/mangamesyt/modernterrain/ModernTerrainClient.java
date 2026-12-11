package dev.mangamesyt.modernterrain;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.network.ClientSidePacketRegistry;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.World;

/**
 * Client entry point.
 *
 * Receives one compressed 16x16x16 section per plugin message on the
 * "modernterrain:sections" channel and draws those sections in the world.
 */
public class ModernTerrainClient implements ClientModInitializer {

    public static final Identifier CHANNEL = new Identifier("modernterrain", "sections");
    public static final SectionStore STORE = new SectionStore();

    @Override
    public void onInitializeClient() {
        ClientSidePacketRegistry.INSTANCE.register(CHANNEL, (context, buffer) -> {
            byte[] data = new byte[buffer.readableBytes()];
            buffer.readBytes(data);
            // Never parse packets on the network thread.
            context.getTaskQueue().execute(() -> {
                Section section = SectionDecoder.decode(data);
                if (section != null) {
                    STORE.put(section);
                }
            });
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(TerrainRenderer::render);

        // Sections belong to one dimension, so drop them after a portal.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            RegistryKey<World> key = client.world == null ? null : client.world.getRegistryKey();
            if (key != dimensionKey) {
                dimensionKey = key;
                STORE.clear();
            }
        });
    }

    private static RegistryKey<World> dimensionKey;
}
