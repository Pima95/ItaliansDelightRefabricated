# Minecraft 26.4 port — technical review

Status: unreleased, branch feature/mc-26.4. No changes to main or 2.0.0.

## Evidence
- User reported successful clean build, client smoke test and dedicated server reaching Done on 20 December 2026. Latest server log had no missing fluid tags or chili loot validation errors; untranslated-tag warning remained before localization changes.
- Toolchain: Java 25, Gradle 9.8.1, Loom 1.19.7, Loader 0.20.1, Fabric API 0.169.4+26.4, FDR 26.4-3.6.32+refabricated. JEI 32.5.0.10 and MezzConfig 0.7.4 in development.
- Comparison against 26.3 main (7f5d433f): 51 changed files before this documentation commit. Recipe/model/texture/blockstate files unchanged; only two chili loot tables and two fluid tags changed in those resource categories. This is a diff review, not exhaustive semantic validation.
- Six block entities use update tags and packets. Cheese Vat, Pizza Oven and Brewing Barrel menus synchronize 5, 4 and 9 data fields respectively; multiplayer behavior untested. Cheese Vat now rejects out-of-range shift-click indices.
- Legacy tank IDs normalized; migration of placed flowing fluids in old chunks is not certified. Back up worlds first.

## Release gates
- [ ] Run `./gradlew clean build -PportingLint --warning-mode all` and review actual compiler and Gradle warnings. Do not remove deprecated APIs blindly.
- [ ] Verify all JSON parses and resource references; inspect client log for missing models/textures; reload datapacks and review server log.
- [ ] Test machine progress, inventory, shift-click, preview, fluid amounts and persistence with two clients on dedicated server.
- [ ] Test rope restoration, pizza slicing and chili drops; ensure immature plants do not drop mature peppers.
- [ ] Upgrade a disposable copy of a 26.3 world including placed liquids and filled machines; save, restart and compare quantities.
- [ ] Test exported JAR with mandatory dependencies only, then JEI/MezzConfig and optionally Serene Seasons/GlitchCore.
- [ ] Confirm latest commit builds; verify jar contents and metadata, then approve release notes and publish manually.

No release has been published and no final artifact has been certified. Earlier smoke tests do not certify subsequent commits.
