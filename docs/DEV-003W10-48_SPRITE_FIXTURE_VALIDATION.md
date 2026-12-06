# DEV-003W10.48 — End-to-end sprite fixture validation

## Goal

Validate the complete sprite data path using deterministic, synthetic fixture bytes generated from the pinned source-audited structure. This milestone does not claim validation against original retail asset payloads.

## Fixture structure

The test constructs one archive containing sprite ID 0x1234:
- one 2×2 module;
- one frame-module placement with signed offset (-1,+2);
- one frame and one animation-frame record with duration 2;
- one 0x8888 palette containing four opaque ARGB colors;
- one encoded module payload.

The archive wrapper, metadata prefix, palette, module encoding/length table and encoded bytes are written into one byte array. No copied proprietary game asset data is used.

## Pipeline under test

`DemoSpriteArchiveReader` → `DemoSpriteMetadataReader` → `DemoSpritePaletteReader` → `DemoSpriteModuleDataReader` → `DemoSpritePixelDecoder` → `DemoSpriteModuleImage` → `DemoSpriteAnimatorDrawCommandBuilder` → `DemoSpriteAnimatorDrawPlan` → `DemoSpriteFrameCompositor`.

The integration fixture executes all six source-defined module encodings:
- I256 (0x5602)
- I16 (0x1600)
- I4 (0x0400)
- I2 (0x0200)
- I256RLE (0x56F2)
- I127RLE (0x27F1)

For each encoding, the test verifies the exact decoded ARGB pixels, one resolved animation frame, one composed module layer, and parent-plus-frame placement coordinates.

Additional coverage verifies truncated archive rejection before parsing later stages and defensive payload/pixel copies.

## Evidence boundary

The byte fixture is generated in the test from field layouts already documented against `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`. It proves the internal parsers and adapters agree with one another for the constructed case. It is not an extracted `demoSpr.bin`, not a retail sprite payload, and not a visual parity comparison.

Real asset validation remains blocked until a lawfully usable original fixture or a capture from an authorized runtime is supplied and its provenance recorded.

## Validation gate

Require Core JVM tests and Android debug APK assembly on the exact commit. CI success must be checked before marking W10.48 validated. Device rendering remains a separate milestone.
