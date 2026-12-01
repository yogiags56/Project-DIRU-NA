# DEV-003W10.43J — Bounded sprite pixel decoder

## Source audit

Pinned source: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `f_Sprite.java`, `parseImageData()`.

The decoder mirrors the source's packed bit order and RLE commands:
- I256: one unsigned palette index per byte.
- I16: high nibble first, then low nibble.
- I4: four 2-bit indices per byte, most-significant pair first.
- I2: eight 1-bit indices per byte, most-significant bit first.
- I256RLE: command >127 means (command - 128) literal indices; command <=127 means that many repetitions of the next index.
- I127RLE: command >127 means (command - 128) repetitions of the next index; command <=127 is a literal palette index.

## Implementation

- Added `DemoSpritePixelDecoder.decodeArgb(...)`.
- Uses module dimensions from metadata and the exact module payload selected by module index.
- Resolves each decoded palette index to an ARGB color using the selected palette.
- Enforces a 16-megapixel per-module ceiling.
- Bounds every byte read, palette lookup, and RLE output run.
- Rejects truncated input, zero-length RLE runs, runs exceeding remaining output, and invalid palette indices.
- Returns exactly width × height ARGB pixels.

## Tests

Added tests for all six source-defined encodings, bit order, literal/repeat RLE runs, truncation, invalid palette indices, zero-length runs, and output overruns.

Also repaired the module-data reader test fixture helper that had a compile-time `int[]` versus `int[][]` mismatch. The earlier RGB565 transparency test expectation was corrected to preserve source RGB bits with alpha zero.

## Boundaries

This stage decodes pixels to ARGB arrays but does not yet build immutable module image objects, compose frames, apply flips/transforms, or draw on Android Canvas. CI must pass before marking the stage validated.

## Next

1. Confirm Core JVM tests and Android debug build.
2. Add a decoded module image value object carrying width, height, and defensive ARGB pixels.
3. Compose module images using the frame descriptor, then add deterministic flip/offset semantics from the source.
4. Add renderer integration only after pure JVM composition tests pass.
