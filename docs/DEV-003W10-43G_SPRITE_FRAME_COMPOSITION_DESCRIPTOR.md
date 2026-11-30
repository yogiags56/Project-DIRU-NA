# DEV-003W10.43G — Immutable sprite frame composition descriptor

## Prior validation

Workflows #1087, #1088, #1089, #1090, and #1091 completed successfully for the bounded sprite metadata parser, including Core JVM tests and Android debug build.

## Added

- `DemoSpriteFrameDescriptor`: immutable renderer-neutral composition of one frame's bounding box and ordered module placements.
- `ModulePlacement`: module ID, signed local X/Y offsets, and flags.
- `DemoSpriteFrameDescriptorTest`: verifies first-module indexing, module counts, signed offsets, frame box values, range checks, and encapsulation.

## Semantics and boundaries

- The descriptor uses the frame's first-module index and module count to select contiguous frame-module records.
- Each selected record resolves to an already validated module ID and preserves its signed local offsets and flags.
- Bounding-box coordinates and dimensions are exposed as metadata, not interpreted as screen coordinates.
- No pixel decoding, palette interpretation, blending, transform, clipping, camera offset, or Android drawing is performed.
- The descriptor does not infer sprite IDs from opcode fields; archive-level sprite selection remains a distinct mapping problem.

## Validation

Descriptor and tests are committed. CI for these commits is pending.

## Next

1. Verify Core JVM and Android debug CI.
2. Cross-check sprite archive ID-to-game-slot mapping and palette/module payload encoding from pinned source and real binary fixtures.
3. Implement palette/pixel decoder behind bounded interfaces only after confirming the exact source format.
4. Build renderer-neutral decoded module image data, then compose frames from descriptor placements.
