# Modern Terrain Bridge

Paper plugin for servers that run **newer worlds** (26.3 and up) and let **1.16.5
players** join through ViaVersion and ViaBackwards.

ViaBackwards stops a 1.16.5 client at the old world height. Everything above
**y=255** and below **y=0** is removed before the chunk reaches the old client,
so those players walk into empty space. This plugin sends those sections on a
separate channel, and a small client mod draws them.

```
server (Paper 26.3)                client (1.16.5)
  ViaBackwards  -> old chunk   ->  only y 0..255
  this plugin   -> extra part  ->  the mod draws y < 0 and y > 255
```

## Requirements

- Paper **26.3 or newer**. Java 25.
- ViaVersion and ViaBackwards installed, so old clients can join.
- The **ModernTerrain client mod** for Minecraft **1.16.5 Fabric**:
  https://github.com/mangamesYT/modernterrain
  Players without the mod are not affected. The plugin notices and sends
  nothing to them.

## Install

1. Stop the server.
2. Put `modernterrain-bridge-1.1.0.jar` in `plugins/`.
3. Start the server. The console prints
   `ModernTerrainBridge enabled on channel modernterrain:sections`.

## Settings

`plugins/ModernTerrainBridge/config.yml`:

| Key | Default | Meaning |
| --- | ------- | ------- |
| `sections-per-tick` | 8 | Sections one player gets per pass. Lower is lighter on the CPU. |
| `interval-ticks` | 20 | Time between passes, in ticks. 20 ticks = 1 second. |
| `view-distance-chunks` | 4 | How far around a player sections are sent, in chunks. |

## What it does

1. Every second it looks at the chunks around each player who has the mod.
2. It reads the blocks of each 16x16x16 section outside y 0..255.
3. It compresses the section and sends it on `modernterrain:sections`.

It only reads chunks that are already loaded. It never generates terrain, so it
does not add lag spikes when a player joins.

## Limits

- The plugin only sends data. All drawing happens in the client mod.
- The overlay is visual. Players cannot stand on it, mine it, or hit mobs there.
- A player must run the client mod to see the extra terrain. Vanilla 1.16.5
  players see exactly what ViaBackwards gives them.
- Sections refresh about once a second. There are no block updates in real time.

## Console output

| Line | Meaning |
| --- | ------- |
| `ModernTerrainBridge enabled on channel` | The plugin loaded. |
| `sent N section(s) to <player>` | Sending works. This prints every 10 seconds. |
| `has no ModernTerrain mod, not sending terrain` | That player does not run the client mod. |

## Support

Bugs and questions: https://github.com/mangamesYT/modernterrain/issues

## License

MIT.
