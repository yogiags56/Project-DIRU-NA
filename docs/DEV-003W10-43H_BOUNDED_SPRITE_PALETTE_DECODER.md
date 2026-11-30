# DEV-003W10.43H — Bounded sprite palette decoder

## Prior validation

- W10.43G frame composition descriptor: workflows #1092–#1096 all passed.
- Core JVM tests and Android debug build passed for those commits.

## Source evidence

Pinned reference: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `f_Sprite.java`, `parseSprite()`.

Palette section starts immediately after the parsed animation tables:
- pixel format: unsigned LE 16-bit
- palette count: unsigned byte (source stores palette array capacity 16)
- colors per palette: unsigned byte
- color values, palette-major order

Supported source pixel formats and conversions:
- `0x8888`: four little-endian bytes form ARGB int.
- `0x4444`: four 4-bit channels expanded by nibble replication.
- `0x5515`: A1R5G5B5; bit 15 controls alpha, RGB channels use source-compatible left shifts.
- `0x6505`: R5G6B5; source treats `0xF81F` as transparent key, all other values opaque.

## Implementation

- Added `DemoSpritePaletteReader`, bounded at metadata.imageDataOffset().
- Supports only the four source-defined palette formats.
- Validates palette count against source table capacity and payload remaining length before reading.
- Exposes immutable color lookup, format/count metadata, transparency presence, and the next byte offset (start of module data format field).
- Rejects unsupported formats and truncated palette data.
- Added regression tests for all four formats, channel conversion, transparency, unsupported format, truncation, null input, and index bounds.

## Boundaries

This stage does not parse the module data format field or module payload lengths, does not decode I2/I4/I16/I256/RLE pixels, and does not render images. Pixel decoder and module-data parser remain separate.

## Validation

New parser and tests are committed. Await CI before marking validated.

## Next

1. Verify palette tests and Android build.
2. Parse module-data format and bounded per-module payload records.
3. Implement source-compatible pixel decoding with strict input/output bounds and exact pixel-count checks.
4. Compose decoded module images using the frame descriptor.
