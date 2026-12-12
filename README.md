# Max FPS booster

Client-side FPS HUD and optional distance culling for **Minecraft Java 26.4 / Java 25**.
Performance depends on hardware, graphics backend, world and other mods. This mod does not guarantee higher FPS or eliminate every source of lag.

## Downloads and loader support

Use exactly **one** JAR matching your loader. Sources JARs are for developers and must not be installed in `mods`.

| Loader | Required version | Runtime file |
| --- | --- | --- |
| Fabric | Loader 0.20.1+, Fabric API 0.169.3+26.4 | `max-fps-booster-26.4-fabric-1.2.0.jar` |
| Forge | 67.0.4 for Minecraft 26.4 | `max-fps-booster-26.4-forge-1.2.0.jar` |
| NeoForge | 26.4.0.21-beta | `max-fps-booster-26.4-neoforge-1.2.0.jar` |
| Quilt | Final 26.4 support not confirmed in official metadata | No Quilt release advertised |

Build/runtime evidence and remaining acceptance checks are recorded in [release verification](docs/RELEASE_VERIFICATION.md). Build targets and downloadable artifacts must not be interpreted as a benchmark or universal modpack compatibility claim.

Install Java 25 and the matching Minecraft 26.4 loader, then put its runtime JAR in that instance's `mods` directory. This is a **client mod**: do not install it on a dedicated server. It does not require other players or servers to install it. Snapshots, 26.3 and 26.4.1 are outside this release's exact Minecraft version constraint.

Fabric settings use optional [Mod Menu 22.0.0-rc.1](https://modrinth.com/mod/modmenu). Forge and NeoForge expose settings from their built-in Mods menus. All loaders use the same file name, `config/max-fps-booster.json`, under their instance's configuration directory. Back up the configuration when moving instances.

## Features and behavior

- FPS counter with color thresholds, four corners, scale, session minimum/maximum, frame interval and optional JVM heap usage.
- Optional distance culling for entities, block entities and newly spawned particles. Players, spectator cameras, named/glowing mobs, bosses and player/camera mounts are protected from entity culling.
- Native settings screen, 26.4 HUD extraction and native F3 debug columns.
- Malformed configurations are backed up before defaults are written; numeric and enum values are sanitized. Saves replace files atomically where supported.
- Optional debug chunk-cache cleanup stays on the client thread. The mod never forces garbage collection.

Distance culling deliberately removes some distant visuals; turn off individual culling options to restore them. Particle culling rejects distant newly spawned particles rather than doing occlusion tests. It does not replace Minecraft's renderer or change server ticking, chunk saving, texture animation or simulation. Sodium/Iris/shader and large modpack compatibility require their own matching-version tests.

Minecraft 26.4 changes rendering, GUI extraction and debug layout. It defaults to Vulkan and can fall back to OpenGL. See the cited [26.4 research](docs/MINECRAFT_26_4_RESEARCH.md) for official changes and loader status.

## Build and tests

Use **JDK 25**, Gradle wrapper **9.8.0**. The wrapper archive SHA256 is pinned. Builds share source rather than copying optimization classes between loaders.

```bash
# Fabric
./gradlew build
python3 tools/verify-release.py fabric

# Forge
./gradlew -p platforms/forge build
python3 tools/verify-release.py forge

# NeoForge
./gradlew -p platforms/neoforge build
python3 tools/verify-release.py neoforge

# Real Fabric client integration test; requires a graphics environment/assets
./gradlew runClientGameTest
```

JARs and sources are in `build/libs` for Fabric and `platforms/<loader>/build/libs` for the other loaders. The common JUnit suite tests configuration recovery, instance-specific paths, sanitization, saves, FPS statistics, and every mixin injection signature against the resolved Minecraft bytecode. The integration test uses a separate test mod and disposable singleplayer world; it is excluded from distributed JARs. It does not write an EULA acceptance.

GitHub Actions builds/tests the three loaders and inspects their JAR metadata. Published assets include SHA256 checksums; use release verification notes to assess which runtime scenarios were actually exercised.

## Links and license

- [Releases and downloads](https://github.com/modclaim/max-fps-booster/releases)
- [Modrinth](https://modrinth.com/mod/max-fps-booster)
- [Source and issues](https://github.com/modclaim/max-fps-booster)
- MIT; see [LICENSE](LICENSE).

AI assisted maintenance, tests and documentation. No AI service runs inside the mod.
