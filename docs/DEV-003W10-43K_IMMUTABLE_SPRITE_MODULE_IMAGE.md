# DEV-003W10.43K — Immutable decoded module image

## CI correction

The W10.43J fixture declared 255 colors per palette (one unsigned byte) but wrote 256 color entries. The extra entry shifted the module encoding tag by four bytes. The fixture now writes exactly 255 entries; this was a test-data defect, not a decoder format change.

## Implementation

Added `DemoSpriteModuleImage`:
- Immutable width and height.
- Detached ARGB buffer on construction.
- Defensive copy on pixel-buffer access.
- Coordinate-checked pixel lookup.
- Exact width × height buffer validation.
- 16-megapixel allocation ceiling.
- Factory to decode directly from the existing bounded readers.

The class remains renderer-neutral and does not compose frames, apply flips, or depend on Android graphics APIs.

## Tests

Added `DemoSpriteModuleImageTest` for dimensions, defensive copies, buffer mismatch, invalid dimensions, null pixels, and coordinate bounds.

## Next

1. Confirm the pixel decoder fixture correction and module-image tests in CI.
2. Audit source frame composition flags and signed offsets.
3. Implement a pure-Java frame compositor with deterministic clipping and flip semantics.
4. Add reference fixtures before connecting to Android rendering.
