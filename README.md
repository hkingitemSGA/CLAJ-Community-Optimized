# CLaJ Community Build

A community-maintained optimized build of **CLaJ (Copy Link and Join)** for Mindustry. It keeps the familiar room-link workflow while adding transport robustness improvements and a clearly versioned community compatibility identity.

## Features

- Copy Link and Join room hosting and joining, powered by CLaJ.
- Bounded decompressed streams to avoid compressed-stream memory amplification.
- Cleaner stream lifecycle with automatic removal of abandoned partial streams.
- Lower per-chunk inflater overhead on large transfers.
- Visible community build version so matching builds can be identified reliably.

## Compatibility

This build uses the following mod identity:

```hjson
name: claj
displayName: CLaJ Community Build
version: 2.4.5
hidden: false
author: Ethan Brooks
```

Use the same community build on the host and on every joining client. Upstream CLaJ is marked hidden and uses a different visible mod identity, so mixing upstream and community builds is not supported.

## Installation

1. Download a release JAR from the **Releases** page.
2. Close Mindustry.
3. Remove or disable the old CLaJ jar from the client mods directory.
4. Place the downloaded JAR in the client mods directory.
5. Start Mindustry and confirm **CLaJ Community Build** is listed as an enabled mod.

## Playing with CLaJ

1. The host opens the CLaJ room dialog and selects **Create Room**.
2. Copy the generated room link and send it to the other players.
3. Each joining player selects **Join via CLaJ** and pastes the same link.
4. All players must be using the same community build.

## Build from source

Requirements:

- Java 25
- A compatible Gradle installation, or the wrapper included in this repository

Build the client release artifact:

```powershell
./gradlew.bat client:release
```

The release JAR is written to:

```text
build/release/claj-client.jar
```

## Repository layout

```text
.github/             GitHub Actions build workflow and repository templates
.gitignore           Files and build outputs excluded from Git
api/                 Public CLaJ API, room objects and network serializers
bench/               Benchmark utilities for relay and protocol testing
build.gradle         Root Gradle build configuration for all subprojects
client/              Mindustry desktop and Android client mod
common/              Shared packets, framework code and stream handling
gradle/              Gradle wrapper configuration and wrapper files
gradlew, gradlew.bat Gradle wrapper launchers for Unix and Windows
icon.png             Mod icon bundled into the client JAR
LICENSE              GNU General Public License v3.0
mod.hjson            Mod name, version, author and release metadata
public-servers.hjson Default public relay server entries
README.md            Project overview, installation and build instructions
server/              CLaJ relay server and server-side plugins
settings.gradle      Gradle subproject declaration
TODO.txt             Small collection of upstream development notes
```

## Credits

CLaJ was originally created by ZetaMap and xzxADIxzx. This community build continues the upstream project with transport robustness improvements and independent community versioning.

## License

GNU General Public License v3.0. See [LICENSE](LICENSE).
