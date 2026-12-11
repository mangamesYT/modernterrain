# 1.1.0

First public release.

- Sends the terrain above y=255 and below y=0 to clients that run the
  ModernTerrain mod.
- Built for the Paper 26.3 API and Java 25.
- Skips chunks that are not loaded, so joining does not freeze the server.
- Waits 3 seconds after a player joins before the first section is sent.
- Logs what it sends, and warns once when a player has no mod.
- Config for sections per pass, pass interval and view distance.
