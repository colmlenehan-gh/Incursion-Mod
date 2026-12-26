# Release candidate verification — 26 Dec 2026

Exact final build: `./gradlew generateIncursionResources clean build runGameTestServer --warning-mode all` (cached/offline in the build environment). Java 21, Gradle 8.12.1, Fabric Loader 0.16.14, Fabric API 0.116.6+1.21.1. A temporary cloud-only Loom adapter reported unsupported Unix-domain sockets as unsupported; no modified build tool or Minecraft binaries are distributed.

**BUILD SUCCESSFUL**, 31 JUnit cases with zero failures/errors, all seven required Minecraft GameTests passed, 19 custom dimensions loaded and all dimensions saved. 15 actual Earth spawn chunks loaded/generated in 26.182 seconds in the synchronous smoke. Three embedded (local simulated) game players were placed onto assigned Earths, role health and authentic Titan gauntlet verified, weapon-only flight toggled, paused season saved/reloaded, and Harmony resolved and saved. The mock harness hardcodes creative in its overridden accessor; game-mode logic now uses the server's actual game-mode state, so this test exercised the survival flight path.

GameTests also verified complete multiblock matching and invalidation, custom spacecraft and thrown relic entity registration/NBT, five project structure/item registrations, midpoint once, and dimension/core placement. Earlier iterations caught an invalid copied axis property for Worldwood, compile errors and the mock flight accessor issue; all were corrected before this final run.

Warnings: deprecated APIs including the pinned Minecraft GameTest mock player accessor, authlib could not resolve external Minecraft services in headless test, initial server tick lag around chunk preparation and synchronous 15-Earth smoke. This is not a real 15-Earth simultaneous multiplayer stress benchmark. No live human clients, networked dedicated restart, client visuals or screenshot were verified. Do not mark the full 1.0 acceptance criteria complete.

The artifact checksums are in `artifacts/v1.0-rc.1/SHA256SUMS.txt`; the Modrinth pack contains the exact candidate JAR and unmodified official Fabric API copied from the verified earlier pack.
