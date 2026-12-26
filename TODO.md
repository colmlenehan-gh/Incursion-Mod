# Historical development status

For the v0.2 checkpoint, see [DEVELOPMENT-V02.md](DEVELOPMENT-V02.md). The following is the historical v0.1 feature inventory, retained as a baseline rather than a description of current v0.2 code.

# Honest feature matrix
This is an alpha preview, not v1.0. "Implemented" means source is present; runtime verification is separately documented in TEST-REPORT.md.

## MVP
- Implemented: fixed 19 dimension JSON definitions; 15 configurable named Earths; six fixed biome themes; server-owned distribution/caps, random distinct roles, private Tyrant knowledge, public Thor, persistent JSON, countdown + pause + resume + adjust, one-shot midpoint/hardcore, Titan server damage modifier + snap, Earth map/host menus, basic role stats, original pixel textures/models, core altar, armed core/disarm timer and logical destruction, limited escape pods/oxygen/landing, majority votes, basic Earth chat, end state.
- Partial: true sky planets rendered with client world-render callback, client visual testing outstanding; one-shot snapshot 1/s; player-facing text includes English hardcoded messages as well as item/block lang; no fully configurable independent worldgen seeds, only vanilla shared seed and per-Earth fixed biome; lobby is Overworld; late join assignments available but full refugee quotas not implemented; no full hardcore role succession.
- Partial: core destruction scars loaded spawn blocks only; destroyed dimension is not erased (intentional safety). No full landscape/hemisphere simulation, no asynchronous off-thread terrain edits; bounded main-thread changes. Impact half uses sign of last X position, not physical collision model. Dedicated worlds still exist when inactive.
- Partial: Titan soulbound through common inventory/drop hooks; hostile transfer via other mods/hoppers/creative not exhaustively audited. Hidden damage pool implemented as multiplier, not extra visible hearts. No scanner; no full cracked-gauntlet visual.
- Partial: Thor Mjolnir/Stormaxe item use, attributes, flight, prayer, honour for bread aid and killings, common pickup/container guards and one Stormaxe recipe. No throw/recall, storm weather, crop aura, dome, actual ore/charged mob generation, fully interruptible prayer or extensive context/anti-grief honour. Recipes are deliberately simplified. Non-Thor Stormaxe partial boost. No global chest movement guarantee under other mods.
- Partial: Tyrant reveal, travel and ritual; no extensive subtle sabotage / sentinel constructs / imprisonment / trial or full mega powers.
## Alpha
- Implemented in simplified form: Concord and Anchor charge mechanics with actual block/items and votes, all surviving Earths to resolve Harmony; treaty state for war/ceasefire, basic travel and summit, per-theme attunement resources and trade-based alternate recipe.
- Not implemented: Missile War silo/projectile/shield/interception system. Cannon synchronization, betrayal/fake readings, crews, power suppression, scanner, full spaceships, independent tech unlock epochs, complete ore worldgen and diplomacy effects, prisoner gameplay. No claim these are done.
## Beta / 1.0
- Not implemented: Ark ships with inventories, Controlled Merger, Banishment, Tyrant Bargain, full trial/escape/permission system, post-game offensive arsenal/dismantling, inspections/decrees/rebellion/succession, multiple playable worlds with independent logs and district generation. Core Bomb and simple Concord/Anchor are only three of eight plans with actual mechanics; remaining five are not implemented. Ending enums are not additional playable plans.
- Partial: Exodus/Victor/Harmony/Throneworld/Shattered resolution states (basic warp into flat Throneworld); no bespoke merged-world terrain, prison gameplay, full Solar System travel physics.
- Not implemented: user-facing season archive GUI; archive stored server-side. No accessibility flash/shake effects (there are no shake or strobe effects to disable); accessibility UI preferences, custom subtitles and full cinematic presentation not implemented. 15-Earth distribution tested in model, actual 15-Earth server load and simultaneous players not benchmarked.
