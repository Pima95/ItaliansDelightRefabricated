# Fabric 1.21.1 — Christmas Update port (WIP)
Source: main 7f5d433fe7321f1c868cde564e1bbd58d0900f54. Branch: feature/mc-1.21.1.
Reference for vanilla 1.21.1 APIs and shared resource compatibility: native NeoForge d98f0d280d91267fa8f436113e59b7aa1e39e34b. No NeoForge runtime dependency or entrypoint is allowed.

## Stage 1
- Minecraft 1.21.1, Java 21, official Mojang mappings, remapping Loom 1.16.3, Gradle 9.6.1.
- Fabric Loader 0.20.1, Fabric API 0.116.19+1.21.1, Farmer's Delight Refabricated 1.21.1-3.3.5, optional JEI 19.51.0.418 and Serene Seasons 10.1.0.3 + GlitchCore.
- Reuse shared resource adjustments from the native 1.21.1 port (exclude NeoForge-only metadata, biome modifiers and test structure). Unsupported vanilla pale oak/poplar derivatives and shelves are removed from resources, and must also be removed from registrations and references. All supported Christmas and original IDR content must remain.
- Build-time legacy recipe, advancement and loot codecs; preserve counts, results and component payloads. Validate against native Fabric API and FDR at runtime.
- Initial common Java conversions: ResourceLocation, registry-aware NBT helper, Christmas bread and antipasti/cake blocks, pizza payloads and serializers, worldgen feature types. Remaining 26.3 APIs are not yet ported.
- Dedicated branch CI records full compiler errors; this is not a release workflow.

## Remaining
- Finish Fabric registries, block entity/menu persistence, food effects, loader events, native transfer API (81000 droplets per bucket), signs/boats, biome modifications and mixes.
- Finish client (1.21.1 BER/GUI/model overrides, dynamic pizza/peel), JEI 19 and optional seasons. Review every shared reference against FDR Fabric.
- Run clean remapped build, dedicated server twice, data-pack audits, client with/without JEI, actual manual playtest. Do not publish, tag, or merge into main.
- Do not claim compatibility with worlds from newer Minecraft.

Status: initial migration; NOT build/runtime validated.

## Stage 2
Native Fabric registry initialization for blocks/items, recipe types, data components, signs, block entities, menu types, composting, worldgen features and creative inventory. Unsupported pale oak/poplar derivatives and shelves removed from the registry/catalogue; client/JEI references still need review. Compilation and initialization order must be tested.

## Stage 3
Adopt the JEI 19 recipe/category API and the 1.21.1 tree placer signatures, keeping Fabric fluid quantities in droplet units (bucket 81000). Pizza slice nutrition uses the vanilla FoodProperties API. JEI integration and client remain unvalidated; review the loader-specific glue during compilation.

## Stage 4
Previous CI: 753 Java errors (down from 1,415). Apply tested vanilla 1.21.1 block interactions, crop growth, block entity NBT, menu and screen signatures, pizza/food APIs and renderer changes. Fabric tanks keep the 81-droplet-per-mB conversion, component-aware transactions and saved FluidVariant; use registry-aware CompoundTag persistence. These changes are not yet build/runtime verified.

## Stage 5
Native Fabric callbacks for server ticks, chunk load, resource reload and interactions. Backport client registrations, tint, fluid render handlers, pizza preset properties and actual cargo rendering using the Fabric built-in item renderer. Boat entities keep individual stable IDs and custom render textures; vanilla boat movement model is reused rather than extending a vanilla enum. Verify orchard boat drops and visuals in playtest. Build and runtime remain pending.

CI after stage 4: 190 Java diagnostics, down from 753. Adapt remaining loader-specific fuel and recipe-remainder calls, use Fabric creative-tab API and Fabric block-entity load callback, replace NeoForge destruction hook with the existing rope restoration path, and add compile-time optional Serene Seasons config API. No runtime test yet.

CI after stage 5: only six compiler diagnostics, all in three areas (wood type registration, extra model lookup, reload callback). Corrected with 1.21.1 FabricBakedModelManager, early WoodTypeBuilder registration and explicit reload method qualification. Added a build-gated dedicated-server smoke job: boot, place Christmas/workstation blocks, save, reopen same world, verify persistence and check resource loading. Actual execution is pending.

## Stage 6: runtime initialization
152ccca build/remap successful; dedicated server failed before data loading because Fabric invoked IDR before FDR had initialized its eager block/item suppliers. Register IDR from a required tail injection in FDR's common initializer, before registry freeze. No duplicate main entrypoint. This keeps FDR cabinets and all addon content enabled. Boat data-fixer diagnostics are nonfatal; no existing-world migration guarantee. Runtime test pending.
