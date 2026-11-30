# DEV-003W10.43I — Bounded sprite module-data reader

## Source audit

Pinned reference: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `f_Sprite.java`.

The source defines six module encoding tags:
- `0x5602` I256
- `0x1600` I16
- `0x0400` I4
- `0x0200` I2
- `0x56F2` I256RLE
- `0x27F1` I127RLE

After palette colors, the source reads a little-endian 16-bit encoding tag, then one little-endian 16-bit byte length per module, followed by each module's encoded byte payload in module order.

## Implementation

- Added `DemoSpriteModuleDataReader`.
- Starts at `DemoSpritePaletteReader.dataOffset()`, not at an assumed constant.
- Requires the module count to come from the parsed metadata.
- Validates encoding tag, complete length table, summed payload size, and every bounded copy.
- Exposes cloned module byte arrays and lengths; caller mutation cannot alter reader state.
- Does not decode pixel indices or RLE.

## Tests

Added `DemoSpriteModuleDataReaderTest` for all six source-defined tags, module order and lengths, truncated length table/data, unknown tags, oversized lengths, null inputs, defensive copies, and index bounds.

## Validation

Implementation and tests committed; CI pending.

## Next

1. Verify CI.
2. Implement exact source-compatible pixel-index decoding for I2, I4, I16, I256, I256RLE and I127RLE.
3. Bound every read and output write; require exactly width × height output indices.
4. Keep palette lookup and decoded ARGB module image creation as separate stages.
