# Italian's Delight — Minecraft 1.20.1 (Forge / NeoForge candidate)

Native 1.20.1 port of Italian's Delight 1.3.0 (Christmas Update), an independent Farmer's Delight add-on. Cook customizable pizzas, prepare cheeses and Italian dishes, grow orchards, vineyards and chilies, and ferment juices into wines and other beverages.

**Development candidate, not yet published.** The 1.2.0 predecessor completed manual Forge gameplay checks and packaged server startup on Forge and NeoForge. The new 1.3.0 candidate must pass its own CI and gameplay checks before release. See [the 1.3.0 port report](docs/FORGE_1.20.1_1.3.0_PORT.md). Do not downgrade newer Minecraft worlds.

## Requirements

- Minecraft 1.20.1, Java 17.
- Forge 47.4.10 (tested) or NeoForge 47.1.106 (server startup tested; client validation pending).
- Original Farmer's Delight 1.3.4, file [8765179](https://www.curseforge.com/minecraft/mc-mods/farmers-delight/files/8765179).
- Optional: JEI 15.20.0.134 and Serene Seasons 9.1.0.2 (Serene Seasons itself needs GlitchCore).
- Additional optional profiles for Create and thirst mods are being verified; none is a mandatory IDR dependency. No Fabric API or Sinytra Connector required.

## Development

Use Java 17 with Gradle 8.8. Build with `./gradlew clean build` (Windows: `.\gradlew.bat clean build`). The distributable is `italiansdelight-1.3.0-mc1.20.1-forge.jar` under `build/libs` (Windows: `build-forge/libs`). Do not install the sources JAR. `runClient -Pwith_jei=true -Pwith_serene_seasons=true` enables optional JEI/seasons. See the [release checklist](docs/FORGE_1.20.1_RELEASE.md) for all test profiles and the [porting log](docs/FORGE_1.20.1_PORTING.md) for development history.

Historical NeoForge 1.21.1 documentation and Fabric design references are retained for parity. See [LICENSE](LICENSE), [NOTICE](NOTICE), [CREDIT](CREDIT.md), [THIRD_PARTY_NOTICES](THIRD_PARTY_NOTICES.md) and [documentation index](docs/README.md).
