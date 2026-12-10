# Christmas Update 1.3.0 – Fabric 1.20.1

Development branch only: feature/mc-1.20.1. Do not publish until build and runtime tests pass.

- Minecraft 1.20.1, Fabric Loader 0.20.1, Fabric API 0.92.11+1.20.1.
- FDR 2.5.8 (upstream Farmer's Delight 1.3.4), Modrinth version wz7CT6s9.
- JEI 15.20.0.134 optional runtime; Serene Seasons 9.1.0.3 and GlitchCore optional.
- Gradle 9.8.1 + Loom 1.18.3 run on Java 25; compile and game toolchain Java 17.
- Source baseline: immutable Fabric 1.21.1 snapshot 0fa10d7c16119da5370fab7bbdb322a7dd6fbcd6, carrying Christmas Update and initial pre-1.21.2 APIs. Do not write to the independently developed 1.21.1 branch. Native Forge 1.20.1 is a read-only reference, not a dependency.
- Keep approved textures, IDs, recipes, food values and mechanics. Adapt item components to legacy NBT, recipe serializers, resource paths, worldgen, networking, registry and renderer APIs, including optional integrations.
- Initial CI is a diagnostic build, not a release. Dedicated server, client, JEI, Serene Seasons and gameplay validation remain pending.
