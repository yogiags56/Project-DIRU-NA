# DEV-003W10.43F — Bounded sprite metadata parser

## Prior stage validation

- #1086: Core JVM tests and Android debug build passed for controller coordinate adapter.
- #1085: failed because Maven Central returned HTTP 429 for dependency POM/artifacts; this was dependency throttling, not a source compilation diagnostic.

## Source evidence

Reference source is pinned at `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `f_Sprite.java`, `parseSprite()`.

The new parser follows the audited metadata prefix:
1. Six-byte leading header/signature area.
2. Unsigned LE module count and width/height byte pairs.
3. Unsigned LE frame-module count and four-byte records: module index, signed X/Y offsets, flags.
4. Unsigned LE frame count and four-byte per-frame records: module count, reserved byte, unsigned LE first module index.
5. Four-byte frame boxes (signed X/Y, unsigned width/height).
6. Unsigned LE animation-frame record count and five-byte records: frame index, duration, signed X/Y offsets, flags.
7. Unsigned LE animation count and four-byte per-animation records: frame count, reserved byte, unsigned LE first animation-frame index.
8. Stops at the beginning of palette/image data; pixel decoding is not attempted.

## Implementation

- Added `DemoSpriteMetadataReader` with bounded cursor reads.
- Exposes detached primitive metadata values and image-data start offset.
- Validates module, frame, and animation references/ranges.
- Retains signed offsets and unsigned counts/durations.
- Rejects null/truncated payloads and does not retain caller-owned byte arrays.
- Added regression tests for metadata fields, signedness, truncation boundaries, invalid references, null input, and caller mutation.

## Explicit non-goals

This parser does not decode palettes, encoded module pixels, create images, resolve game-specific sprite slots, render frames, or claim visual correctness. The archive reader's per-ID payload indexing remains a separate outer layer.

## Validation

The parser and tests are committed. New CI must pass before marking this stage validated. Maven Central rate limiting should be distinguished from source/test failures.

## Next

1. Verify parser tests and Android build.
2. Cross-check offsets and field order against the pinned source and binary fixtures.
3. Add a renderer-neutral frame composition descriptor from validated frame/module metadata.
4. Only then implement pixel format and encoding decoders as separate bounded components.
