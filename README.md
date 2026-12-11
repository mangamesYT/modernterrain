# Modern Terrain for 1.16.5

A client mod for Minecraft **1.16.5 Fabric** that draws the parts of a modern
world that a 1.16.5 client cannot show: the terrain above **y=255** and below
**y=0**. A small server plugin sends that terrain to the mod.

This does not change the 1.16.5 client world. It adds a second path for the
terrain that ViaBackwards throws away.

```
server (26.3 Paper)              client (1.16.5)
  ViaBackwards  -> old packet  ->  only y 0..255
  ModernTerrainBridge          ->  y < 0 and y > 255 -> mod draws it
```

## What is in this folder

| Folder   | What it is |
| -------- | ---------- |
| `mod/`   | Fabric mod for Minecraft 1.16.5. Client only. |
| `plugin/`| Paper plugin for the server. Java 25. |

## Build the mod

You need JDK 8 or newer (JDK 17 works), and **Gradle 7.6** (Fabric Loom 0.10
does not run on Gradle 8).

```bash
cd mod
gradle build
```

The jar lands in `mod/build/libs/modernterrain-1.0.0.jar`. Put it in `.minecraft/mods`
with Fabric Loader and **Fabric API 0.42.0+1.16**. Also put **ViaFabric** and
**ViaBackwards** there, so the client can join a newer server.

## Build the plugin

You need **JDK 25** and **Gradle 9** (Paper 26.x runs on Java 25). The jar from
the GitHub Actions tab works too, so you do not need these on your own computer.

```bash
cd plugin
gradle build
```

The jar lands in `plugin/build/libs/modernterrain-bridge-1.1.0.jar`. Put it in
`plugins/` on a Paper server **26.3 or newer** that already runs ViaVersion and
ViaBackwards for old clients. The plugin only reads the terrain that lies
outside y 0..255, so any world height works.

## Settings (`plugin/config.yml`)

| Key | Default | Meaning |
| --- | ------- | ------- |
| `sections-per-tick` | 8 | Sections one player gets per pass. Lower is lighter. |
| `interval-ticks` | 20 | Time between passes, in ticks. |
| `view-distance-chunks` | 4 | How far around a player the plugin sends. |

## How it works

1. The plugin reads the blocks of each section outside y 0..255.
2. It writes a palette of block names and 4096 block indices, zlib-compresses
   them, and sends one plugin message per section on `modernterrain:sections`.
3. The mod inflates the message, maps each block name to the same stand-in
   block ViaBackwards uses, and keeps the section for 15 seconds.
4. The mod draws each section as textured cubes, full bright, up to 8 chunks
   away.

The full wire format is in `plugin/.../SectionPayload.java` and
`mod/.../SectionDecoder.java`. They must stay the same.

## Limits (read this)

- **Blocks the 1.16.5 client does not have are swapped.** The mod uses the same
  stand-in blocks as ViaBackwards, so the overlay looks like the normal world:
  deepslate becomes blackstone, tuff becomes cobblestone, calcite becomes
  polished diorite, copper becomes bricks, sulfur becomes yellow concrete,
  cinnabar becomes red concrete, and so on. New wood types (pale oak, poplar,
  cherry, mangrove, bamboo) become oak. Slabs, stairs and walls use the block
  under them. See `mod/.../BlockMapper.java`.
- **The terrain is drawn, not simulated.** You cannot stand on it, mine it, or
  hit mobs there. It is a visual overlay. This is a 1.16.5 client limit.
- No smooth lighting, no biome colours, no entities, no block updates. Sections
  refresh about once a second.
- The mod draws at most 1024 sections per frame. Use a small
  `view-distance-chunks` value for a slow computer.
- The plugin sends nothing when the world is inside y 0..255, because there is
  nothing extra to send.

## Why a normal mod alone cannot do this

ViaBackwards removes everything outside y 0..255 before the packet reaches the
client, and 1.16.5 stores exactly 16 sections per chunk. The mod can only draw
data that the server sends on its own channel, so the plugin is required.

## Checking it works

Read the client log (`.minecraft/logs/latest.log`) and look for lines that start
with `[modernterrain]`:

| Line | Meaning |
| ---- | ------- |
| `client ready, listening on` | The mod loaded. |
| `first message received on` | The server reached the mod. |
| `first section decoded` | A section arrived and parsed. |
| `drawing N section(s)` | The mod draws sections, about every 5 seconds. |
| `draw failed` | Drawing threw an error. Send me that line and the stack trace. |

On the server, the plugin prints `sent N section(s) to <player>` every 10 seconds.
If it prints `has no ModernTerrain mod`, the client did not register the channel.

## License

MIT.
