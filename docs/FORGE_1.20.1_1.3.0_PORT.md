# 1.3.0 Forge / legacy NeoForge port candidate

Source: `7f5d433fe7321f1c868cde564e1bbd58d0900f54` (main); prior tested port: `61f11341772fde891d3cb407a892190ff1600c60`.

- Preserve ForgeGradle, Java 17, native Forge event registration, NBT, Forge capabilities, JEI 15 and the existing dual-loader CI matrix.
- Transfer the main content delta by Git blob, adapting the Java registry, foods, feasts, Christmas breads, paintings, pizza reassembly, JEI and thirst bridge. Keep loader-specific legacy resource normalization, add egg/salt aliases and retain the prior creative icon.
- Add GameTests for pizza reassembly and Christmas food states, expand recipe reload and client model smoke checks. No existing test disabled.
- This commit is a candidate, not a release. CI and manual gameplay must pass; local compilation unavailable in the connector environment. Legacy NeoForge client remains a separate manual test.

## Follow-up validation

- CI run 34 found 13 unsupported newer-version creative-tab block references. Removed only those references; all previous Forge creative entries retained.
- Bridge native Forge knife tags to the common tag used by in-world cake cutting, with a GameTest assertion.
