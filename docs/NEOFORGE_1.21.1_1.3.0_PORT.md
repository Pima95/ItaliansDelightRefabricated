# NeoForge 1.21.1 — Christmas Update 1.3.0

Source Fabric: 7f5d433fe7321f1c868cde564e1bbd58d0900f54. Native base: 5bc28b227f21461c892b5d2c8049fa8762a972d3.

## Port scope

- 90 new standalone items and 16 new blocks with native registry events, native Farmer's Delight feast and serving APIs, Christmas breads, antipasti boards, dishes, new food and drink items, translations and JEI support.
- Native pizza slice reassembly, preserving legacy mozzarella on each quarter and avoiding bowl refunds.
- 373 recipe JSONs, 185 loot tables, 473 item definitions, 189 blockstate files and 811 textures. Shared recipes, loot, item definitions and textures match source blobs; native sign and fluid blockstate adjustments remain.
- Existing vanilla exclusions retained: 10 pale oak/poplar entries and 3 shelves not present in the 1.21.1 base game; 9 related textures omitted.
- Java 21 and native NeoForge/Farmer's Delight; build-time recipe schema conversion including egg tag; original third-party notices and sandwich license in JAR.
- Existing CI matrix preserved and extended with Christmas bread model geometry audit and pizza reassembly GameTest.

## Validation

[CI run 48540280874](https://github.com/Pima95/ItaliansDelightRefabricated/actions/runs/48540280874) on source commit `a691c27d3fcf1544e57572ccc67bbd276af4c3d3`: **11/11 jobs passed**. Linux/Windows build, source and model audits, client with/without JEI (1,964 blockstates each), 16 required GameTests with/without Serene Seasons, three thirst profiles, Create endpoint and vanilla network codec checks succeeded. All 12 Christmas bread model stages passed geometry/UV checks. No actual multiplayer session or manual visual playtest was conducted. Publication requires author approval.

This documentation-only follow-up does not alter the tested code or resources.
