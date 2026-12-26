# v0.2.0-alpha.1 verification — 26 Dec 2026

Fresh Gradle 8.12.1, Java 21, official mappings, Fabric Loader 0.16.14 and Fabric API 0.116.6+1.21.1. The cloud sandbox denies Unix-domain sockets; its temporary build-only Loom adapter reported that unavailable capability as false. This did not alter the repository toolchain or ship in the mod.

Final command (on normal computer): `./gradlew generateIncursionResources clean build runGameTestServer --warning-mode all`. Cloud run used the same tasks offline after dependency caching. Compile reports deprecated API usage; Minecraft GameTest logs show a non-fatal unavailable authlib network request. No normal online dedicated player connections were tested.

22 JUnit assertions suites/testcases (22 tests, zero failures), three required Fabric GameTests (all passed), 19 custom dimensions loaded and all dimensions saved. Registration GameTest checks five distinct project blocks/items. Existing model tests cover season/roles/clock; new tests cover plans, voting, cancellation, shields, treasury, elections, trial, and model JSON roundtrip. These do not prove every mechanic works in live multiplayer. No real human-client or 15-Earth concurrent stress test.
