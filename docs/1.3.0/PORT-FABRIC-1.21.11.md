# Fabric Minecraft 1.21.11 backport (in progress)

Target branch: `feature/mc-1.21.11`. Starting point: main `7f5d433fe7321f1c868cde564e1bbd58d0900f54`.
No release or tag is created.

## Build baseline

- Java 21 target and toolchain (Gradle runs with Java 25).
- Loom 1.18.3 remapping plugin with official Mojang mappings.
- Fabric Loader 0.20.1 and Fabric API 0.141.4+1.21.11.
- Farmer's Delight Refabricated 1.21.11-3.6.16 (Modrinth z70iEKnH).
- JEI 27.54.0.115 (CurseForge 9362742).
- Serene Seasons 21.11.0.4 (CurseForge 7774492), optional.

Reused the 26.2 source and datapack adaptations where applicable: pre-26.3 loot/advancement codec, configured features, earlier block/entity APIs and no Poplar. This does not imply 1.21.11 compatibility.

## Remaining work

- [ ] Resolve dependencies and compile Java 21, adapt recipe serializer interfaces, recipe queries, client renderer and fluid API.
- [ ] Verify FDR and JEI API compatibility, and optional season integration.
- [ ] Validate registries, loot, crafting, world generation, tags, item models and atlases at runtime.
- [ ] Dedicated server boot, clean reload, persistence and regression tests.
- [ ] Manual client, JEI, rendering, food and multiplayer tests.
- [ ] Verify remapped JAR before release.

Do not remove Christmas content or change crafting balance just to make the build pass.

## Current backport progress

The compiler reached one remaining diagnostic after the GUI, fluid, overlay, rendering and Serene Seasons changes. GlitchCore and Night Config 3.6.7 (compile-only, as used by upstream GlitchCore) are now declared. Dedicated server smoke checks boot, data loading and reopening a fresh test world; gameplay and client rendering still need independent validation.
