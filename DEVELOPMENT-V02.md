# Incursion Mod 0.2.0-alpha.1 — development checkpoint

This is a new development branch based on the verified 0.1.0-alpha.1 repository. It is not a finished 1.0 or a claim that the full design brief is implemented. The original JAR and import pack under artifacts remain the old alpha.

## New gameplay in this branch

Configure the Incursion world preset and server as described in README. Every participant needs a matching version of the JAR. Use a disposable world. Do not mix the v0.2 client and v0.1 server; the snapshot payload changed.

### Survival projects

Craft a project-specific structure (Meteor Silo, Ark Dock, Merger Pylon, Exile Gate or Bargain Altar) and its matching item. Place it on your own Earth and right-click with an empty hand to open the project menu (or open /incursion guide → Survival projects). Activate while standing near the matching structure; if its loaded block is destroyed while pending, the project fails. The generic Project Terminal is an interface for browsing and cancellation. The corresponding proposal must pass before activation. Votes require a majority of living, non-cuffed assigned citizens, and expire after 60 seconds. Projects take 60 seconds by default; local citizens near a terminal can cancel with /incursion cancelproject <id>. /incursion projects shows IDs and progress.

| Project | Preparation | Effect |
|---|---|---|
| Missile War (fictional Meteor Charge) | Declare war via /incursion propose war <earth>, then /incursion propose missile <earth>, wait for both votes. After midpoint craft Meteor Charge. Select target. | The target is warned about the pending operation. A Shield Terminal with a Shield Cell and successful shield vote, activated via /incursion shield, can stop it. A completed charge scars the target; three successful hits logically destroy it. This is a timed abstract Minecraft gameplay rule, not a physical missile simulation. |
| Ark | /incursion propose ark 0; craft Ark Kit | Adds configurable evacuation seats (default 12). Escape pods still required. |
| Controlled Merger | /incursion propose merger <other-earth>, both Earths vote for the reciprocal merger; craft Merger Crystal | Both worlds are marked for merger; all surviving worlds must approve merger to reach Council Merger. Shared flat destination with small generated themed district platforms, not copied chunks or a fully merged world. |
| Banishment | /incursion propose banishment 0; craft Banishment Key | Exiles own Earth from travel targets, removes it from some ending calculations, and enables Exodus ending. It does not create physical dead-universe terrain. |
| Tyrant Bargain | /incursion propose bargain 0; craft Bargain Seal after midpoint while the Tyrant remains alive and free | Establishes a province outcome at impact. No full tribute economy or explicit Tyrant signature yet. |

Core Bomb, Concord and Anchor remain available. No plan is a claim of real-world engineering.

### Roles and society

- /incursion storm true or false makes Thor start or clear a storm on an Earth; 120-second cooldown.
- /incursion bless grows up to 16 nearby bonemealable blocks; 60 seconds.
- /incursion protect provides temporary resistance to nearby non-warring living citizens; 120 seconds.
- Prayer now requires five seconds outdoors and can be interrupted by damage, loss of open sky, pause or expiration.
- /incursion recall lets worthy Thor recall an unattended dropped hammer within 64 blocks; it will not take a hammer from the inventory of an online worthy holder. Container and cross-dimensional recall are not implemented.
- /incursion reputation displays Thor's reputation tier.
- /incursion tyrant ward grants a resistance ward; /incursion tyrant seize concord or anchor disables a charged matching terminal when nearby after midpoint.
- /incursion capture requires a weakened nearby revealed Tyrant and vanilla chain; capture transports the Tyrant to Prison and suppresses travel. Surviving Earths may vote /incursion propose execute 0 or jail 0; operator /incursion admin trial execute|jail requires majority of surviving Earths to pass that verdict.
- /incursion admin replace tyrant|titan|thor <player> substitutes a living ordinary citizen for a role. Inventory duplicates from offline former holders remain a known risk.
- /incursion elect <player> nominates a living citizen as Earth leader; members approve with /incursion vote. /incursion treasury deposit <amount>, withdraw <amount> and bare treasury use emeralds; only local leader can withdraw.
- Reciprocal nonaggression, trade and defence votes create treaty records. Nonaggression blocks direct player damage; declare war breaks it. Trade and defence records do not yet create a full economy or automatic defence obligations.
- Normal signed chat is scoped to an Earth, or to the Summit Station when both citizens are there. The server preserves Minecraft recipient text filtering. External voice/chat, tab lists, vanilla commands, and other mods remain possible information leaks.
- Oxygen Canisters restore 60 seconds up to the 180-second capacity in Space.
- The second incursion now resets hardcore until midpoint. Pausing shifts pending project and core timers. An active project completing after the deadline does not count. Old core timers and unfinished projects are cleared/failed when resolution finishes.
- Config adds `projectSeconds`, `arkSeats`, `shieldSeconds`, `firstContactSeconds`, `difficulty`. Difficulty can be selected in the lobby with /incursion admin difficulty normal; automatic first contact defaults to 24 real hours (unless noComms). Host settings save while in lobby. `doubleIncursion` now schedules a second incursion after `secondIncursionDelaySeconds` (default 300).
- Sky snapshot now includes surviving and damaged Earth bitmasks; the renderer draws up to 14 planets and tints damage/late incursion. No realistic orbital physics or tested client visuals.

## Outstanding work against the original brief

* Need real human multiplayer sessions, reconnect/restart testing, 15-Earth simultaneous load profiling, and client rendering validation.
* Need true silo, cannon, ship, anchor, pylon and portal multi-block structures, entity/GUI/crew systems, sync minigame, actual ark ship inventories/fuel/oxygen/hull, interception entities, evacuation failures, repair/rescue, individual independent world seeds and custom structures.
* Need complete original eight plan gameplay rather than the reduced shared terminal/timer versions above. Need substantial merged terrain beyond the small generated district platforms, stable Solar System, diplomacy/tribute, post-incursion arsenals and treaties, archive GUI, succession, rebellion and trial/breakout gameplay.
* Need full Thor weapons (throw, handedness-specific boosts, all container/item frame constraints, recall conflict handling, unique weapon identities), more robust soulbound Titan and scanner, cracked-gauntlet visuals, all Tyrant sabotage/sentinels, power suppression, full honour actions and context.
* Need more localization, true title-card design, audio/subtitles and accessible toggles, user-facing manual; user-controlled reset/snapshot with backups; full tests of all hooks and world changes.

The next version is still an alpha. Do not label it 1.0 without satisfying the original acceptance criteria.
