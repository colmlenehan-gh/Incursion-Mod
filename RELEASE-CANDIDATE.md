# Incursion Mod — 1.0.0-rc.1

This is a release candidate built from the independently verified 0.2 alpha. It must not be described as a completed 1.0 or a public Modrinth listing. Use a fresh world and matching server/client JAR. Existing 0.1 and 0.2 artifacts remain available.

## Install

Import the `Incursion-Mod-1.0.0-rc.1.mrpack` in the Modrinth App, which includes the matching Incursion JAR and official Fabric API. Minecraft Java 1.21.1, Fabric Loader 0.16.14, Java 21. For a dedicated server, install the same loader and two JARs, select the Incursion preset in server.properties (`level-type=incursion_mod:incursion`) before first world generation. Every client must use the matching candidate, not an earlier preview.

At least three players are required to start a season. A 15-Earth game with only three humans will leave 12 worlds unpopulated, so choose the number of Earths appropriate to your roster.

## New changes since 0.2

### Complete research and crafting flow

At the home core, use `/incursion tech`. Upgrade from tier 1 to 4 using copper/redstone, iron/essence or diamonds, then obsidian plus three distinct essence shards or netherite. Ships, shields, scanners, and meteor projects require tier 3. Core Bomb, final projects, Concord and Anchor require tier 4. In a testing world the `techProgression` config can be false. The field guide advancement unlocks all recipe-book entries. Each of six Earth themes now has a generated resource ore; Uru is rare in the lower layers and must be forged at an outdoor furnace in a thunderstorm (or with Allfather Force). A glass bottle on an outdoor lightning rod during a storm acquires the Heart of the Storm with a cooldown. Living Worldwood has a rare log variant and an alternate crafting recipe. All additional art is generated deterministically by the Python script.

### Structures and survival projects

Use `/incursion blueprint <concord|anchor|missile|ark|merger|banishment|bargain|shield|ship>` to see the centre and 8-cell ring of material requirements. Each complete 3×3 structure is required for activation. Damage to a loaded structure can interrupt its project.

- Concord: each surviving Earth passes its vote, builds and charges a full terminal. Empty-hand click or `/incursion align` on each Earth within the configurable 10-second window. If every surviving Earth is charged and fires too late to synchronize, a glancing collision damages the impact side and prevents full Throneworld formation.
- Anchor: charge the completed pylon after its vote; renew it with a cell before the configured maintenance period expires. Cutting a loaded anchor invalidates it.
- Missile War: declare war and vote on target, use the completed Meteor Silo and fictional Meteor Charge. Shield, ceasefire or destroyed infrastructure can prevent the pending operation. Three successful meteor operations logically destroy an Earth; there is no real-world weapon simulation.
- Core Bomb: vote on the target Earth, arm the fictional item at the enemy core after midpoint, and defend until the 30-second timer finishes. Defenders can disarm near the core. Use a dedicated test world.
- Ark: complete the project to add evacuation capacity; construct a full Ship Dock and use an Orbit Drive to commission a crewed ark.
- Controlled Merger: reciprocal votes, merger structure, matching item. Must include all surviving Earths to resolve to Council Merger.
- Banishment: voted exile gate project; own Earth is cut off from normal landing and travel.
- Tyrant Bargain: approved Earth vote plus the revealed Tyrant's explicit `/incursion bargain <earth>` signature, then build and activate the altar.

All eight are distinct playable rules, but several still simplify the original design (see limitations below).

### Spacecraft

A real registered `incursion_mod:spacecraft` entity supports invited passengers and an original block-built spacecraft silhouette. The server persists crew, orbit, target, hull, fuel, oxygen, supplies, transit timer and landing permissions. There is no client authority over navigation.

At a complete Ship Dock, with Orbit Drive:
- `/incursion ship build false` for standard ship; `true` for an ark after a successful ark project. Use `/incursion ship` for fleet GUI.
- Captain invites nearby online citizens with `/incursion ship invite <player>`; invitee accepts near the ship with `/incursion ship board <id>`. Crew may leave while docked.
- Load matching inventory supplies via `/incursion ship supply fuel|oxygen|food|repair <amount>`. Fuel Cells, Oxygen Canisters, bread, iron ingots.
- `/incursion ship launch` requires all crew online at the dock and enough fuel/oxygen. Earth evacuation seats remain capped during an incursion.
- In orbit, select a destination with `/incursion ship plot <earth>`; transit consumes fuel. Oxygen is consumed for living crew, supplies slowly depleted, and oxygen depletion damages hull. Failure kills post-midpoint crew permanently.
- `/incursion ship permit <id>` by the destination Earth leader grants landing. Own Earth/trade/defence treaty also permits landing. `/incursion ship land false` uses normal landing; `true` makes an unapproved emergency landing at fuel/hull cost. Refugees retain citizenship.
- `/incursion ship distress` sends an in-game public signal. `/incursion ship list` shows stages and orbits.
- Gravitation is lowered in Space. This is orbit-to-orbit navigation with physical boardable entities, not arbitrary player-piloted six-axis block-ship physics.

### Roles and relics

Sneak-right-click with Mjolnir or Stormaxe throws the actual inventory item as a registered projectile. Impact returns the same item to ground. Eligible Thor can recall a nearby dropped or airborne hammer, but not seize it from a worthy holder. Mjolnir item frames and common slot swaps have additional worthiness checks. Thor receives swim/fall bonuses, more exact dual-wield boost, flight only while eligible weapons are held. Titan gauntlet has a server serial and distinct active/cracked art. Scanner detects nearby suspicious citizens with explicit false-positive/negative behaviour and a cooldown.

### Interface, incursion and aftermath

M opens the real client map with public Earth population, status and countdown. The screen also provides an effects toggle (stored in local configuration). Planet rendering tracks living worlds, late-incursion colour, and a gentle late-stage screen tint. Countdown now issues explicit stage alerts and impact-side warnings.

Impact scars are bounded, defaults radius 32 blocks, with per-tick block limit and unloaded chunks skipped. Far hemisphere remains playable; collision rules use positive-X impact side. Prison and Throneworld receive original built-in cell/throne hall structures plus themed district platforms. Throneworld ruler can set a decree/tax value, and resistance contributions plus voted rebellion can vacate the throne; elected leader and succession vote can claim it. Normal war projects and Core Bombs can continue post-incursion with war/disarmament rules, and pure Concord disarms offensive arsenals. Archive GUI after resolution (operator can inspect earlier).

State snapshots are automatically taken before midpoint and resolution, or `/incursion admin snapshot`. Dedicated console can `/incursion admin reset RESET_STATE` with all players offline; this resets **only season state**, not terrain/inventories. `/incursion admin restore <filename> RESTORE_STATE` restores a saved season JSON and creates a safety snapshot first; it does not restore chunks. Use full world backups for terrain rollback.

## Known limitations and release gates

- Actual three-human-client dedicated-server session, real reconnects after process restart, live rendering/screenshots and 15-Earth concurrent player stress tests are not verified. The embedded mock ServerPlayer GameTest is not a networked human-client test.
- Independent configurable biome seeds/world generation for every individual Earth, full physically simulated orbital distances/impact hemispheres, detailed ruined cities and sampled chunk merging remain incomplete. Earth themes use fixed biomes and unique resource placement by dimension.
- Some plans are intentionally reduced: abstract timed meteor/entity damage instead of physical guided projectiles; ship travel is orbital transitions, not freeform flight; banishment uses Earth exile state; merger uses themed districts rather than spliced builds; bargains and throne tax values lack a full automatic tribute economy. Ark lives in Space rather than a separate neutral planet.
- More sophisticated honour context (treaties, real-need shelter, infrastructure, mercy), anti-farming, Mjolnir full remote container recall/conflict resolution, full Tyrant ability roster and sentinel AI, and comprehensive combat/power suppression details remain incomplete.
- No true universal anti-grief/anti-information-leak guarantee. Creative/OP, vanilla commands, external chat, other mods, offline role transitions and unexpected inventory paths require more testing. The 1.0 specification is therefore not yet fully accepted.
