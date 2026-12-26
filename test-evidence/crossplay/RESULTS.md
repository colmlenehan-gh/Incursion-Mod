# Crossplay preview verification — 2026-12-26
- Minecraft Java 1.21.1 / Fabric GameTest harness.
- `INCX_DATAPACK_TEST=1 ./gradlew build runGameTestServer` (offline cached Gradle equivalent in local dev): BUILD SUCCESSFUL; 31 JUnit tests, 8 GameTests passed.
- New gated GameTest observes at least 924 successfully parsed vanilla functions, initialises scoreboard state, executes setup_15, test timer, countdown start, midpoint, resolution and reset; asserts actual scoreboard transitions. No function parse errors logged. Existing tests also include simulated Java players and 15 Earth chunks for the original mod.
- Both distributed archives pass ZIP integrity and SHA-256 checks. Essential index pins exact official download metadata; the bundled original mod/API JARs are unchanged.
- Not verified: live Essential host/peer session, Aternos server deployment, Paper plugin combination, any Bedrock/console device, or complete gameplay of the server-only preview with real players. Test-only mixed Gradle output is not distributed.
- Expected harness warnings include legacy mocked player deprecation, custom entity data-fixer omissions from RC1, and blocked Mojang auth-key fetch in the offline environment.
