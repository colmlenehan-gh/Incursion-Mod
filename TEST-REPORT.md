# Historical v0.1 test evidence

The original evidence below is for 0.1.0-alpha.1 only. New v0.2 test evidence is stored separately after verification.

# Incursion Mod test report — 26 Dec 2026
Version 0.1.0-alpha.1 for Minecraft 1.21.1, Fabric Loader 0.16.14, API 0.116.6+1.21.1, Java 21.

**PASS**: deterministic resource generation (19 dimension data definitions, 20 item/block models and pixel-art assets, 12 recipes, advancement, complete world preset); clean compilation/remap; standalone 3/15-Earth model smoke; final Gradle build and official headless Fabric GameTest server startup/shutdown. **11 JUnit tests, 0 failures** and **2 required Minecraft GameTests, 0 failures**. Actual Minecraft server loaded all 19 custom dimensions and saved every dimension, placed the registered core altar and ran season lifecycle assertions. Initial failed test uncovered the official harness's hard-coded flat preset; actual test now uses an explicit Incursion world preset. A Fabric XML report error caused by a filename without parent was fixed by setting reports/incursion-gametest.xml; final full run succeeded.

Exact developer command: `./gradlew generateIncursionResources clean build runGameTestServer` (normal computer with JDK 21, internet and Python 3 for deterministic generated resources). In this cloud environment a build-only Loom capability fallback returns false for unsupported Unix-domain sockets; normal checkout uses official Loom. The release neither contains Loom nor bundled Minecraft code. The built distribution JAR was checked as a valid ZIP, mod metadata, 19 world definitions, and refmap. Dedicated Fabric **production launcher** detected Incursion Mod and Fabric API and initialized Mixin subsystem, then reached normal Minecraft EULA gate; no agreement was accepted on the user's behalf. Therefore normal online dedicated runtime and 3 real-player end-to-end sessions, actual sky visuals, 15-Earth multiplayer load and restart while live remain **not verified**.

Evidence:
- Gradle final successful build and GameTest: 19 custom worlds present, both required tests passed, all dimensions saved.
- Unit-test report: 11 tests, no failures or errors.
- Production load: game and Fabric modules detected; stopped at EULA gate.
- No fake screenshots, no real client gameplay claim.

JAR SHA-256: 1cccfe4779c65dacd552ebd1fdf6397ae7a37c54361d54ad57983cbffa651c13
Modrinth App import pack SHA-256: d9a5a69f9db98aee2d5a974ab0b4933708548900ecb7202a4f76a43d6ed67314

## Candidate verification

See [test-evidence/v1.0-rc.1](test-evidence/v1.0-rc.1) for the actual candidate results. The historical reports below are for earlier versions only.
