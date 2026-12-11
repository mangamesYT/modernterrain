# Modrinth form values

Copy these into the Modrinth project form.

## Project

| Field | Value |
| --- | --- |
| Project type | Plugin |
| Name | Modern Terrain Bridge |
| Slug | modernterrain-bridge |
| Summary | Sends the terrain above y=255 and below y=0 to 1.16.5 players who use the ModernTerrain mod. |
| Categories | Utility, World |
| Environment | Server side only (the client mod is a separate project) |
| License | MIT (add `LICENSE` from this repo) |
| Source | https://github.com/mangamesYT/modernterrain |
| Issues | https://github.com/mangamesYT/modernterrain/issues |
| Loaders | Paper, Purpur |
| Game versions | 26.3 |
| Icon | optional, 512x512 PNG or JPG, under 256 KB |

Body: paste `publishing/modrinth-description.md`.

## Version 1.1.0

| Field | Value |
| --- | --- |
| File | `modernterrain-bridge-1.1.0.jar` |
| Version number | 1.1.0 |
| Name | 1.1.0 |
| Channel | Release |
| Loaders | Paper |
| Game versions | 26.3 |
| Changelog | paste `publishing/changelog-1.1.0.md` |

## Notes

- Choose **Plugin**, not Mod. The jar is a server plugin.
- Set the environment to **server only**.
- If Modrinth asks for a required dependency, do not add one. The client mod is
  not on Modrinth yet.
