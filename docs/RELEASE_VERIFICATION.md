# 1.2.0 verification — Minecraft 26.4

Date: 2026-12-12. This file is updated from actual command results before release.

## Current evidence

- Fabric: Java 25 + Gradle 9.8.0 `build` exited 0. Eight JUnit tests passed (seven configuration/statistics tests plus one bytecode-contract test covering six mixins and their shadow fields).
- Fabric JAR inspection exited 0: game `=26.4`, client environment, version 1.2.0, icon, MIT license and six mixin classes present; Java class target 69 (Java 25).
- NeoForge: Java 25 + Gradle 9.8.0 `build` exited 0; all eight shared tests passed against its resolved game classes. JAR inspection exited 0, including absence of Fabric API/loader class references.
- Forge: local official Mavenizer preparation stopped in Minecraft decompilation (child exit 143, Gradle exit 1) before mod compilation. CI build on a separate runner is pending; no Forge JAR is validated yet.
- Real client integration: pending. Test implementation alone is not passing evidence.

## Required acceptance boundaries

A passing build or bytecode contract cannot prove rendering, mixin application, shader compatibility, multiplayer correctness or FPS improvement. Verify settings opening/closing, F1/F3, HUD scale/positions, normal/third-person/spectator cameras, mounts/passengers, named/glowing entities/bosses, distant particles/block entities, world switching and disconnect on the matching loader.

Benchmark the same world/camera/graphics settings/render distance/backend with and without the mod. Compare frame-time distributions as well as average FPS. Vulkan/OpenGL, Sodium, Iris, shader packs and other modpacks remain separate compatibility cases unless explicitly recorded as tested here.
