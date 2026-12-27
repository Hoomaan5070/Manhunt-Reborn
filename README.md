# Manhunt: Reborn

**Manhunt: Reborn** is a server-side Fabric mod for the classic Runner vs. Hunter challenge in Minecraft. It provides a fixed lobby, role assignment, safe randomized match starts, Hunter tracking, disconnect handling, and automatic match results.

## Features

- **Runner vs. Hunter gameplay** – One living player is selected as the Runner; all other living participants become Hunters.
- **Individual role titles** – The Runner sees a green `RUNNER` title and the Ender Dragon objective. Hunters see a red `HUNTER` title and the selected Runner's name as their objective.
- **Hunter Tracker** – Hunters receive a compass that tracks the living Runner.
- Safe randomized match starts – Living participants are moved to safe ground between 20 and 100 blocks from the start command block. If no suitable positions are found, the search radius progressively expands to 150, 200, 300, 500, and up to 1000 blocks.
- **Fixed lobby spawn** – First join, rejoin, `/leave`, and match resets return players to the fixed lobby spawn point.
- **Lobby protection** – Players in the lobby receive continuous Regeneration and Resistance effects and are kept in Adventure Mode.
- **Disconnect handling** – A Runner disconnecting during a match is treated as eliminated. A disconnected Hunter is removed from that match.
- **Death-screen handling** – Dead players waiting to respawn are excluded from role selection, teleports, and match operations. Respawning Hunters can rejoin the active hunt; eliminated Runners return to the lobby.
- **Automatic match results** – Runner elimination gives the Hunters the win; defeating the Ender Dragon gives the Runner the win.
- **Full reset** – Returns living players to the lobby, restores lobby effects and Adventure Mode, and clears match roles and held equipment.
- **Vanilla-client compatible** – Players do not need the mod installed on their clients.

## Lobby controls

The supplied lobby structure contains command blocks for:

- `manhunt_reborn:assign_all_hunters` – Assigns every living online player as a Hunter and posts a chat message without displaying a title.
- `manhunt_reborn:assign_random_runner` – Selects one living Runner, assigns the remaining living players as Hunters, displays individual role titles, announces the Runner in chat, and starts the match.
- `manhunt_reborn:full_reset` – Resets the match and returns living players to the lobby.

The existing `start` command block is retained as a guarded compatibility control. The Random Runner action starts the match automatically; an additional start activation is ignored while the match is already running.

## Commands

| Command | Description |
|---|---|
| `/leave` | Leave the current match and return to the fixed lobby. Leaving as Runner during an active match counts as Runner elimination. |

## Requirements

- Minecraft **26.3**
- Fabric Loader **0.20.1 or newer**
- Java **25**
- Fabric API **0.170.0+26.3** (bundled in the mod JAR)

## Compatibility

| Property | Support |
|---|---|
| Mod Loader | Fabric |
| Environment | Server-side |
| Vanilla Clients | Supported |
| Singleplayer | Supported |

## Installation

1. Install Fabric Loader for Minecraft 26.3.
2. Place the Manhunt: Reborn JAR in the server or game `mods` folder.
3. Start the world/server. The lobby structure is placed automatically once.
4. Use the lobby controls to assign Hunters, select the Runner, and reset matches.

## Building from Source

Java 25 is required. Open the project in IntelliJ IDEA and run **Gradle → Tasks → build → build**. Alternatively, if Gradle is installed system-wide, run:

```powershell
gradle build
```

The JAR is generated in `build/libs/`.

## Source Code

[GitHub Repository](https://github.com/Hoomaan5070/Manhunt-Reborn)

## Developer

**Hoomaan5070**

## License

MIT. See [LICENSE](LICENSE).
