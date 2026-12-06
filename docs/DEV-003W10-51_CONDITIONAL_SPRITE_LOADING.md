# DEV-003W10.51 — Conditional sprite resource loading plan

## Source pin and evidence

Static-source findings are pinned to `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`.

- AUDIT-016: foreground code 8 enables `ahBoolean`; code 9 sets `crtShouldLoadWaterBreathingPotion`. The common branch sets feature bit `0x10000000`. Generated chunk 28 is created only for potion-required stages and maps to sprite slot 45. Generated chunk 2 assigns `textures[24]` when potion loading is requested and `textures[25]` when the separate water-environment flag is enabled.
- AUDIT-006: flattened generated chunk indices use groups of ten: chunk 2 is `/gen0.f` local chunk 2; chunk 24 is `/gen2.f` local chunk 4; chunk 28 is `/gen2.f` local chunk 8.
- AUDIT-039: the Great Anaconda generic slot-4 binding remains a separate generic-loader path, not a boss-specific conditional asset.

These are resource-loading facts only. They do not establish swimming, oxygen, potion consumption, or exact visual identities.

## Implementation

Added `DemoStageResourceFeatures`:
- stores water-potion requirement, water-environment capability, and fan-pot requirement separately;
- derives the first two from foreground codes 8 and 9 without conflating their meanings.

Added `DemoConditionalSpriteLoadPlanner`:
- emits immutable resource requests only for the audited optional cases;
- maps flattened generated chunk IDs to resource path and local chunk index;
- keeps sprite-slot and texture-slot destinations distinct;
- accepts palette selectors as explicit inputs instead of guessing world-specific palette values;
- deliberately does not emit requests for unaudited chunks or infer semantic asset names.

## Tests

Covers distinct code-8/code-9 feature flags, potion chunk/texture requests, fan-pot request, combined requirements, empty plan behavior, immutability, and invalid input.

## Limitations

This milestone is a deterministic planning layer, not the incremental stage loader or archive I/O provider. World-specific palette selection is an explicit caller input and still needs full source mapping. The exact texture[25] palette selector and all other generated chunk load-mask conditions remain to be audited. No asset payloads are copied or decoded.

## Validation

Run Core JVM tests and Android debug APK assembly on the exact commit. CI must pass before marking W10.51 validated.
