# Max FPS booster 26.4 release checkpoint

Goal: port existing 26.3 client mod to Minecraft 26.4, build Fabric/Forge/NeoForge artifacts, document support and publish source/assets to GitHub.

Baseline: clean main, commit 210ec52; origin modclaim/max-fps-booster. Existing JUnit suite has six tests. Java 25 installed. Disk/RAM constrained; builds run sequentially.

Completed: verified Mojang/loader metadata; research in docs/MINECRAFT_26_4_RESEARCH.md. Updated Fabric toolchain/dependencies and Screen extraction signature. Added shared loader-independent config path and Forge/NeoForge adapters/builds with native config-screen entrypoints. Existing client-only mixins shared, no server simulation patches.

Pending: dependency resolution, compilation-driven API/mixin corrections, all loader tests, runtime client probes, release artifact inspection/checksums, documentation/changelog, GitHub push/release. No passing builds or runtime acceptance claimed yet. Quilt final 26.4 not confirmed by official metadata.

Logs: /tmp/max-fps-264-build.log; /tmp/max-fps-gradle-download.log. Root Gradle 9.8 distribution downloading. Forge official 26.4-67.0.4 MDK inspected at /tmp/max-fps-forge-mdk.zip.

2026-12-12 build milestone: Fabric build (Gradle 9.8/Java25) and all 8 tests passed; JAR inspection passed. NeoForge binary pipeline build and all 8 shared tests passed; JAR inspection passed. Plain JUnit runtime was corrected to include the loader plugin compile classpath (Minecraft/Gson). Forge build resolving via official Mavenizer. Fabric integration test source added but not run yet; final build must include its configuration. Logs /tmp/max-fps-264-fabric.log and /tmp/max-fps-264-neoforge-final.log. CI workflow includes real Fabric client test on virtual display; it is not a performance benchmark.
