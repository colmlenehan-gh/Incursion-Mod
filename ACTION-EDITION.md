# Incursion Mod: Action Edition 1.1.0-action.1

A new Java-only edition for Colm and friends, built from the full Fabric release candidate. **Start a new world.** The previous Aternos server and its backups are separate and do not need to be restored. Console Bedrock cannot use this client-required mod.

## Install (everyone)
1. Extract the outside delivery ZIP. Import **Incursion-Mod-Action-Edition.mrpack** into the Modrinth App. It installs Java Minecraft 1.21.1, Fabric Loader 0.16.14, Fabric API 0.116.6+1.21.1, Incursion and Essential 1.5.3 from its official Modrinth CDN. No paid Realm or Aternos needed.
2. All friends must use the exact same instance/mod versions and sign into their own legitimate Java Minecraft accounts.
3. Host creates a NEW singleplayer world. In the World tab select the **Incursion Mod** world type, enable Allow Commands, create the world. In the pause menu choose Essential Host World and invite friends. Keep the session invite-only; leave the host game running.
4. Once three or more players are present, press **I**, choose Host controls, and Start season. The default has three Earths, five players per Earth and 15 total. First contact automatically opens after 90 seconds. Start incursion from Host controls when everyone is ready. Countdown defaults to 30 minutes (choose other durations in the lobby).
5. **I** opens the action menu for every player; **M** is the planet map. Click Votes and diplomacy, Travel and landing, Fleet, Role abilities, Aid, and Project blueprints. No typing commands required for these main actions. Right-click the field guide to reopen it. Some advanced legacy features still have command-only controls.

## Roles
- Thor: hold Mjolnir or Stormaxe, double-tap Jump while airborne for a finite steered glide; land before using again. It launches upward then descends, no stationary creative flight. Right-click hammer/axe for lightning, sneak-right-click to throw. Use role menu for storm, protection, fertility, prayer and recall.
- Secret Titan: hidden resistance/damage before midpoint; after awakening grows to twice normal scale and gains more health until snap. Right-click gauntlet or use private role menu to select Earth. Titan and Thor cannot be dusted.
- Ashen Tyrant: initially secret, midpoint reveals a 150-heart boss with increased damage, armour, knockback resistance and speed. Still damageable and capturable. Role menu includes ward, seizure and ritual.
- Aid hungry nearby citizens with bread, bless crops (Thor), participate in votes and research to earn honour. Cooldowns prevent repeated farming. Initial kit includes food, tools, bed, saplings, crafting table and one spacecraft kit with fuel and oxygen.

## Spacecraft and plans
Craft a Spacecraft Hull (four iron ingots, four oak planks and copper ingot), Orbit Drive (six iron ingots, two redstone dust and copper ingot), fuel cells and oxygen canisters. Place the Hull, stand near it and choose Build spacecraft in Fleet. A physical model spawns; right-click to board. Invite nearby crew from the Fleet menu, load fuel/oxygen, launch, select orbit, and land. Unapproved visits use emergency landing (extra fuel/hull). Earth leaders may grant permits. Right-click the Hull for Fleet. The cheaper recipes and skip-research fast defaults are intended for a 30-minute game.
- In the vote menu choose a plan and target where applicable. Vote yes/no; 20-second vote expiry in the fast defaults. Use Project blueprints (actual 3x3 patterns) and Survival projects to build/activate authorized operations. The core bomb recipe is four obsidian, four redstone and gunpowder. After midpoint with a matching core vote, travel to target Earth and interact with its central altar near X=0, Z=0 using the Core Bomb.
- Stormaxe: recipe book. Three Uru, Heart of the Storm, one iron block, one Living Worldwood. Uru crafted using an amethyst shard surrounded by iron; Heart using four amethyst around redstone; Worldwood using four oak logs around gold. Thor-only forging enforced by the existing craft guard.
- Earth 3 now uses woodland rather than the previous fixed ocean biome, helping players gather resources. The actual Fabric world has custom items/blocks, original sky textures, registered dimensions, map, spacecraft entities and a real season state machine.

## Hosting and verification
Essential officially supports modded worlds where every player installs identical mods: https://essential.gg/wiki/start-hosting . Essential version: https://modrinth.com/mod/essential/version/oGgO8Mlk . Aternos custom uploads are not needed. This is Java-only. Private launch sessions through Essential require each player's account and the host's network; real friend-to-friend connection, render controls and live balance need your playtest. Do not mix the Aternos crossplay datapack with this mod. 
