# DEV-003W10.60 — Android texture renderer integration

## Verified baseline
Branch: `dev-003cr-snapshot-provider-boundary`
Base commit: `714674a4bd38964c50077ce78e6f5c56a1dea66a`
Latest Actions run for this commit: run 1332, completed successfully.
Core models `DemoTextureImage` and `DemoTextureDrawPlan` are present.

## Implementation
- Extend AndroidGameplaySceneFrame with immutable ordered texture layers; preserve old constructor.
- Add AndroidTextureBitmapCache, identity-keyed LRU with an 8 MiB default budget.
- Add AndroidTextureCanvasRenderer to materialize decoded ARGB pixels and repeat them at decoded native dimensions.
- Integrate texture layers into AndroidGameplaySceneView before foreground sprites, within existing viewport transform and clip.
- Clear both texture and sprite bitmap caches when scene is cleared or detached.

## Tests
Robolectric native-graphics tests cover native-size tiling, world-aligned camera phase,
texture-before-sprite painter order, cache population/cleanup, and defensive frame snapshot.

## Scope limits
This consumes an already-decoded DemoTextureImage. It does not implement retail archive
loading, does not assume a 24x24 retail tile, and does not claim visual parity with a
retail Angkor stage. Source-backed loading and real-stage validation remain separate gates.
