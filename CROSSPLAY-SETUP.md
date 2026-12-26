# Incursion Mod — free multiplayer hosting

Choose **one** of these editions. Neither requires a Realm or paid hosting.

| | Essential Java (full RC1) | Aternos Crossplay (server-only preview) |
|---|---|---|
| Download | `Incursion-Essential-1.0-rc.1.mrpack` | `Incursion-Crossplay-1.0-preview.zip` |
| Hosting | A player's Java world, free through Essential | Free Aternos Paper server |
| Friends install Incursion | Yes, each imports the pack | No |
| Java edition | 1.21.1 Fabric 0.16.14 | Paper 1.21.1, compatible protocol via ViaVersion |
| Bedrock/console | No | Designed for Geyser/Floodgate, not live-device verified |
| Gameplay | Existing full-feature RC1 (see RELEASE-CANDIDATE.md) | Reduced vanilla sector-based game |

The custom Incursion JAR has client-side blocks, items, entities, networking, screens and rendering. Essential cannot magically supply them to vanilla clients. Aternos does not accept a custom mod absent from its approved catalogue. Geyser does not translate arbitrary client-required mods, and BedrockConnect only helps consoles select a server. Consequently these are **two separate editions**, not identical gameplay or interchangeable worlds.

## Option A: Essential (recommended for Java friends)

1. Download `artifacts/crossplay/Incursion-Essential-1.0-rc.1.mrpack` and import it into the Modrinth App. It includes the existing RC1 JAR and Fabric API and pins Essential 1.5.3 using the official Modrinth download and SHA checks. Each Java friend imports the same pack.
2. Launch that instance, create a **new** world, open the world creation World tab, and select **Incursion Mod** as the world type. Allow commands. Standard world creation with a default world type does not provide the intended lobby.
3. In the pause menu, use Essential's Host World option. Invite friends from its social menu, or use `/einvite <Java username>` in an open hosting session. Keep the session private/invite-only.
4. Once at least three players including the host are online, run:
   - `/incursion admin setup 3 6 2 300`
   - `/incursion admin start`
   - Later, `/incursion admin contact` and `/incursion admin incursion 300`.
5. Use M for the Incursion map and `/incursion admin` for the host panel. Read README.md and RELEASE-CANDIDATE.md for RC1 commands, functions and limitations.

The host must keep Minecraft running and connected. This package does not run an Essential relay on a dedicated server. Essential hosting itself has not been tested with a real friend in this build. If the existing RC1 instance is already installed, you can instead add Essential 1.5.3 for Fabric 1.21.1 via Modrinth; match every player's mods.

Official instructions: [Essential hosting](https://essential.gg/wiki/start-hosting), [host settings](https://essential.gg/wiki/host-settings), [chat commands](https://essential.gg/wiki/chat-commands).

## Option B: Aternos (no Incursion download for friends)

1. Create a free **Java** server on [Aternos](https://aternos.org/). Select Paper 1.21.1. Use a fresh world and keep account authentication enabled. Use an allowlist and grant operator permissions only to the host.
2. For Bedrock players, install Geyser, Floodgate and any compatible ViaVersion required for the currently supported Bedrock/Java protocol, using the Aternos catalogue. Follow the [Aternos Geyser instructions](https://support.aternos.org/en/1060-allow-bedrock-players-on-your-java-server-with-geyser). Supported versions change; check [Geyser's version table](https://geysermc.org/wiki/geyser/supported-versions/). If the selected server/plugin combinations are unavailable in Aternos, use Essential for Java rather than bypassing the catalogue.
3. Download **only** `Incursion-Crossplay-1.0-preview.zip`. Upload it as a data pack (Content → Installed → Upload, or Files → world → datapacks, depending on the Aternos UI). Do not unzip or upload the Java mod JAR. Restart and check `/datapack list` and the server log for errors.
4. Java players use the server's Java address. Bedrock players use the Bedrock address and port displayed by Aternos. For consoles, follow [Aternos' console guide](https://support.aternos.org/en/1071-connect-to-your-server-from-a-playstation-or-xbox) or the [BedrockConnect project](https://github.com/Pugmatt/BedrockConnect) instructions. BedrockConnect belongs on the console connection side, not in the server's mods folder. If multiplayer/cross-network play is restricted by a family account, the family organizer must manage those permissions. Do not disable authentication.
5. The host can run the following in Java chat (with operator rights) or the Aternos console (omit the slash):
   - `/function incx:host/setup_3` (or setup_4 through setup_15)
   - `/function incx:host/test_timer` for a five-minute test, otherwise seven days of running server time
   - With all players online: `/function incx:host/start`
   - Stay online during the brief distribution phase. Gather materials and settle Earth sectors. The host starts the event with `/function incx:host/incursion`.
   - `/function incx:host/pause`, `resume`, `midpoint` or `resolve` control the simulation. `/function incx:host/reset_state` resets season state only, not building or inventories. Back up the entire world before resets.
6. Each player types `/trigger incx_action set 1` for the help menu. Players do not need operator rights, Incursion, Fabric or Essential. On Bedrock, type exact commands manually if command completion is unavailable. Test this with one Java and one Bedrock client before inviting the entire group.

Aternos servers stop when empty; the timer tracks server ticks and freezes when offline. This is intentionally not an always-on server or a Realm.

Official sources: [Aternos data pack upload](https://support.aternos.org/en/1035-install-data-packs-minecraft-java-edition), [mod upload policy](https://support.aternos.org/en/1047-install-mods-minecraft-java-edition), [Geyser FAQ](https://geysermc.org/wiki/geyser/faq/).

### Crossplay commands and mechanics

Set your target first: `/trigger incx_target set 2` selects Earth 2. `/trigger incx_action set N` performs action N.

- 1 help, 2 travel/land (one ender pearl unless in evacuation or post-season), 3 escape (one ender eye), 4 Thor protection during second half, 5 Titan snap during second half, 6 status, 7 Tyrant ritual (one Nether Star).
- 10–17 vote for Meteor War (one redstone block; three hits logically destroy a sector), Concord (four amethyst shards), Core (eight obsidian; target visit; 30-second arm timer), Ark (16 iron ingots), Anchor (two iron blocks), Merger (two diamonds and majority from both sides), Banishment (four ender pearls), Bargain (eight gold ingots and Tyrant agreement).
- 20 activate majority-approved plan. The activating citizen pays the stated cost. Select another Earth for Meteor, Core and Merger; set target 0 for local projects. Majority uses living online citizens in each Earth. 
- 21 disarm a core on your own Earth, 22 Tyrant signs a pact for chosen Earth, 23 oxygen refill (one glass bottle).
- Default cap: 60 total, 20 per Earth; 3–15 Earths. Each sector is a distant region of the vanilla Overworld, with vanilla materials. Escape capacity is four per Earth, expanded to 16 by Ark; oxygen lasts 180 seconds in the escape sector during a running, unpaused countdown.
- The second half enables permanent season spectator on death; Titan gets a one-use snap targeting online living citizens, half the population rounded down and capped to eligible players, excluding Titan and Thor. Thor is announced, Tyrant/Titan role cards are private except the scripted reveals. Role effects are vanilla status effects and therefore may be visible.
- Endings are announced via titles and the scoreboard. Destruction, merge, exile, Throneworld and damage are **logical state**, not physically transformed terrain. No custom dimensions, custom sky, novel items, ships, GUIs, custom sounds, full governance or exact parity with the Java mod. Offline deaths/votes and deliberate evasion of sector boundaries are not exhaustively tested; keep players online during the season. Do not use valuable existing worlds.
- This edition is experimental and needs a real Aternos and Bedrock session test. No public release to Modrinth is made. Neither Aternos account creation nor server installation is performed for you.

## Reproduction
`python3 compat/generate_crossplay.py` generates the vanilla ZIP. `python3 compat/package_essential.py` rebuilds the Essential pack from the original RC1 artifact and pinned Essential metadata. The test-only Gradle overlay (`INCX_DATAPACK_TEST=1`) injects the data pack into the Minecraft GameTest environment; do not distribute its mixed test JAR. Distribution artifacts are in `artifacts/crossplay/`.

## Verification
Local build passed: 31 JUnit tests and 8 GameTests, including a real Minecraft function parser and scoreboard-driven crossplay setup, midpoint, resolution and reset smoke test. Both archives passed integrity checks. See `test-evidence/crossplay/RESULTS.md`. This is not a real Essential, Paper/Aternos or Bedrock device certification.
