# DEV-003W10.62 — Angkor texture scene binding

## Source provenance

The source audit in `DEV-003W10-58_TEXTURE_IMAGE_RESOURCE_BOUNDARY.md` records
that stage setup reads `/0.f`, archive chunk 3, and assigns the first decoded
image using palette 0 to legacy texture slot 8. The legacy texture table is
separate from the sprite registry.

The source audit describes this image as a repeated base-water/background
image under qualifying player-layer cells. It does not provide a validated
native stage-coordinate list in this milestone.

## Implementation

Added `DemoStageTextureResourceManifest.angkorBaseWater(contextId)` to encode
the audited resource tuple:

- resource path: `/0.f`
- chunk: `3`
- texture slot: `8`
- palette: `0`
- decoded image index: `0` (the first decoded image)

Added `DemoTextureSceneBridge.loadAngkorBaseWaterPlan(contextId, x, y)`.
This delegates to the source-backed archive provider and returns a positioned
immutable texture plan only after the resource has been loaded and decoded.

The caller must provide a stage-unique context and explicit world-space
coordinates. The bridge does not infer placement, draw repetition, or decide
which player-layer cells qualify.

## Validation

Unit tests verify manifest fields, context isolation, blank-context rejection,
and fail-closed behavior when the archive source cannot provide `/0.f`.
CI run 1350 completed successfully for commit
`0e678ea727ed017782dee36073f88c39832c4a5a`.

## Limits and next work

This milestone does not claim retail archive availability, stage-specific
coordinate validation, repeated 264x264 composition, or physical-device
visual parity. Next work is to trace the exact player-layer predicate and
stage draw coordinates from the pinned legacy source, then add a renderer
composition test using source-derived cells. Keep texture slot 8 distinct
from foreground sprite slot 8.
