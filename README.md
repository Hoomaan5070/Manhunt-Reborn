# Manhunt: Reborn

**Manhunt: Reborn** is a Minecraft Fabric mod that brings the classic Manhunt challenge to Minecraft, featuring competitive Runner vs. Hunter gameplay, random teleportation, player tracking, and an automated lobby system.

Designed for multiplayer gameplay, the mod automates key parts of a Manhunt match while keeping the experience simple and accessible.

## Features

- **Runner vs. Hunter Gameplay** – Play the classic Manhunt challenge with dedicated player roles.
- **Hunter Tracker** – Hunters receive a compass to track the Runner.
- **Random Teleportation** – Players are randomly spread across the world before the match begins.
- **Dedicated Lobby** – A custom lobby for players before and after matches.
- **Adventure Mode Lobby** – Players are kept in Adventure Mode while in the lobby.
- **Automatic First-Join Spawn** – New players are automatically sent to the lobby.
- **Automatic Match Detection** – Detects Runner elimination and Ender Dragon victories.
- **Automatic Lobby Return** – Players return to the lobby when a match ends.
- **Leave Command** – Use `/leave` to return to the lobby.
- **Standalone Mod** – Fabric API is bundled with the mod.

## Requirements

- Minecraft **26.3**
- Fabric Loader **0.20.1 or newer**
- Java **25**

## Compatibility

| Property | Support |
|---|---|
| Mod Loader | Fabric |
| Environment | Server-side |
| Vanilla Clients | Supported |
| Singleplayer | Supported |

## Installation

### Dedicated Server

1. Install Fabric Loader compatible with Minecraft 26.3.
2. Download the latest Manhunt: Reborn JAR from the [Releases](../../releases) page.
3. Place the JAR file into your server's `mods` folder.
4. Start your server.
5. Players can join using vanilla clients without installing the mod.

### Singleplayer

1. Install Fabric Loader for Minecraft 26.3.
2. Place the Manhunt: Reborn JAR into your Minecraft `mods` folder.
3. Launch Minecraft using your Fabric profile.

## Commands

| Command | Description |
|---|---|
| `/leave` | Return to the lobby. |

## Building from Source

Java 25 is required to build this project.

**Windows:**

```powershell
.\gradlew.bat build
```

**Linux and macOS:**

```bash
./gradlew build
```

The compiled JAR will be available in:

```text
build/libs/
```

## Source Code

[GitHub Repository](https://github.com/Hoomaan5070/Manhunt)

## Developer

**Hoomaan5070**

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.