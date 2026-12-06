# DEV-003W10.57 — Source-backed stage foreground render bridge

## CI recovery prerequisite

W10.56 CI recovery is recorded separately. Run #1327 on commit
`5cd3fc231a1151b257e4eb6eb19ccbaf7a2b12f1` completed successfully:
Core JVM tests, Android unit tests, debug APK assembly, and artifact upload all passed.
Run #1326 on the prior source/test head failed and is superseded by the successful
Run #1327.

## Source evidence

Pinned candidate: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`.

The source renderer iterates stage rows then columns, reads the foreground low byte,
and places each cell at 24-pixel tile coordinates. The audited renderer branches
establish these mappings:

| Foreground code | Sprite slot | Draw selection |
|---|---:|---|
| 7 | 56 | Direct frame `max(0, ((packed >> 8 & 0xF0) >> 4) - 1)`; suppressed if above cell is code 8/9 |
| 14 | 8 | Animation 0, frame = upper packed metadata; 255 normalizes to 0 |
| 33 | 22 | Animation 0, frame = upper packed metadata; 255 normalizes to 0 |
| 34, 37 | 27 | Animation 2, frame 0 |
| 5, 28 | 11 | Direct frame 1 for source-audited world/stage combinations; otherwise frame 0 |

The source-specific transition-frame combinations are:
- World 0: stages 4 and 7
- World 1: stage 8
- World 2: stages 1, 2, 6 and 7

The code-8/9 branch in stage preprocessing marks water/current behavior and
resource loading; it does not establish a foreground draw command for sprite
slot 45. The source's generic texture fallback helper maps texture slots 22/23
to sprite 45, but that helper is used by other draw paths and cannot be assigned
to foreground codes 8/9 without evidence. Accordingly, codes 8/9 remain
unsupported as foreground overlays. The base water image is loaded separately
through `textures[8][0]` from `/0.f` chunk 3 and is drawn as a background layer
under qualifying player-layer cells. That direct image layer requires its own
texture-image representation and is not part of this foreground bridge.

## Implementation

Added `StageForegroundRenderResolver`:
- consumes the immutable `LegacyStagePreprocessingResult`;
- emits only the five source-backed foreground branch families above;
- preserves row-major painter order;
- uses the 24-pixel tile coordinate observed in source;
- reports empty, unsupported, and suppressed door cells independently;
- avoids the source's top-row `y-1` access by suppressing that door draw.

Added `StageForegroundRenderBridge`:
- takes one atomic resource registry snapshot;
- resolves the required context-scoped sprite slots;
- converts direct frames and animation frames through existing draw-command,
  metadata, compositor and immutable render-frame APIs;
- caches module-array copies per sprite slot for the duration of one build;
- fails closed if a mapped sprite slot is missing or a frame/animation reference
  is invalid; no partial render frame is returned.

## Tests

Synthetic source-structure fixture tests cover each mapped foreground branch,
metadata frame extraction, transition-frame world/stage selection, door suppression,
row-major painter order, explicit unsupported codes, registry integration,
missing resource failure, invalid context, tick retention, and input immutability.

No retail map or sprite payload is included.

## Scope limits

This is a foreground-cell bridge, not the complete stage renderer. It does not yet
render:
- the base water background image `textures[8][0]` loaded from `/0.f` chunk 3;
- texture override paths and palette-aware direct texture image import;
- foreground dynamic/effect branches 3, 6, 15, 16 and other unmapped codes;
- player/object layer, multi-cell entities, hero, enemies, or moving objects;
- background runtime metadata as decorative tiles;
- tile collision, camera following, visibility culling, or gameplay simulation.

The next stage must add a distinct immutable texture-image resource and renderer
for the source-backed water background, complete the remaining resource-slot
mapping, and add an authorized stage fixture for visual parity before any
playable-stage claim.

## Validation

Run Core JVM tests and Android debug APK assembly on the exact commit.
Device rendering and authentic asset validation are separate gates.
