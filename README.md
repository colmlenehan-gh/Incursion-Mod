# Incursion Mod

**1.0.0-rc.1 release candidate • Minecraft Java 1.21.1 • Fabric 0.16.14 • Fabric API 0.116.6+1.21.1 • Java 21**

A multiplayer survival season across independent themed Earth dimensions. Build civilisations, negotiate, prepare for collision, and decide the fate of the surviving worlds.

**Status:** development release candidate, not a fully accepted 1.0. [Candidate guide and release gates](RELEASE-CANDIDATE.md). The earlier [0.2 checkpoint](DEVELOPMENT-V02.md) and its verified artifacts remain available. No public Modrinth listing is planned.

## Install

1. Download the matching `.mrpack` from the candidate artifact directory and import it into the Modrinth App. It includes the Incursion JAR and official Fabric API.
2. Create a **fresh** world using the **Incursion Mod** world preset. Do not mix earlier versions or reuse an important world without a backup.
3. Dedicated servers: install Fabric Loader 0.16.14 and place the Incursion JAR plus Fabric API in `mods`. Set `level-type=incursion_mod:incursion` in server.properties before creating your world. All peers must use the exact same version.
4. Invite at least three players. The vanilla Overworld is the lobby.

## Host quick start

As server operator (permission level 2):

- `/incursion admin`: host panel.
- `/incursion admin setup 3 6 2 300`: three Earths, six total seats, two citizens maximum per Earth, five-minute test countdown. Default configuration is 3 Earths, 60 total, 20 per Earth, seven real days.
- `/incursion admin difficulty normal`: lobby difficulty.
- `/incursion admin start`: evenly distribute logged-in players, assign three distinct roles.
- `/incursion admin contact`: first contact; otherwise the configured delay applies.
- `/incursion admin incursion 300`: start countdown.
- `/incursion admin pause`, `resume`, `adjust <seconds>`, `midpoint`, `resolve`: control the season.
- `/incursion admin testgrant`: test-only supplies. `/incursion admin honour <amount>`: test-only adjustment.
- `/incursion admin snapshot`: save the season state separately from terrain. `/incursion admin reset RESET_STATE` and `restore <file> RESTORE_STATE` require all players offline; they affect only state, not terrain. Always use whole-world backups if you want to restore chunks.
- `/incursion admin replace <tyrant|titan|thor> <username>`: substitute a living citizen. `/incursion admin trial <execute|jail>`: apply a passed trial vote.

The configuration file is `config/incursion_mod.json`, with Earth count, player caps, duration, tech research, role balances, project timers, ship capacities and other options. On the host, keep `<world>/data/incursion_mod-season.json` private because it contains secret identities and honour. Never edit it while the server is running.

## Player quick start

- `/incursion` and `/incursion guide`: handbook and menus.
- Press **M** for the public Earth map; `/incursion map` also opens a server-side map.
- `/incursion role`: private role. `/incursion status`: season and worlds.
- `/incursion tech`: research and advance your Earth's era at the home core.
- `/incursion propose <type> <targetEarth>` and `/incursion vote <id> true|false`: majority voting. Use 0 for projects targeting your own Earth.
- `/incursion blueprint <concord|anchor|missile|ark|merger|banishment|bargain|shield|ship>`: exact build pattern for each multiblock.
- `/incursion project <missile|ark|merger|banishment|bargain> <target>`, `/incursion projects`, `/incursion cancelproject <id>`: project controls. The five plans have distinct items, structures and effects.
- `/incursion align`: synchronized Concord pulse after vote, structure and charge.
- `/incursion ship`: fleet menu. See the [candidate guide](RELEASE-CANDIDATE.md) for supplies, invitations, boarding, travel and landing.
- `/incursion elect <username>`, `/incursion treasury`, `/incursion summit`, `/incursion earthchat <message>`: governance and communication.
- `/incursion archive`: season history after impact.
- Thor may `/incursion storm true|false`, `bless`, `protect`, `pray`, `recall`; crouch-right-click relic to throw. The Titan may snap once after midpoint using the genuine gauntlet. The Tyrant can seize charged infrastructure, raise a ward, sign a bargain and conduct the ritual after midpoint.
- Midpoint enables permanent spectator death. Seek evacuation, cooperation or protection before impact. Role secrecy is best-effort; do not reveal private data outside the game.

## Build and verification

With Java 21, internet access and Python 3:

```sh
./gradlew generateIncursionResources clean build runGameTestServer
```

The playable artifact is `build/libs/Incursion-Mod-1.0.0-rc.1.jar`; the sources JAR is not a mod. Automated tests include model unit tests and the official headless Fabric GameTest harness. See the candidate's test evidence for the actual results, warnings and limitations. Do not interpret embedded test players as real human clients.

MIT licence; original procedural game art and vanilla material references. No telemetry or external services in the mod.
