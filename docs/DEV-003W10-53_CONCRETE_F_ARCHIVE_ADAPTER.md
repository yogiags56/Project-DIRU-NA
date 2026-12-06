# DEV-003W10.53 — Concrete .f resource archive adapter

## Pinned source evidence

Source: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `src/main/java/i.java`, especially `readChunk(String,int)` and the generated-resource loading loop.

The readChunk method establishes this container layout:
1. Read one unsigned byte for chunk count.
2. Read `count * 8` bytes of directory records.
3. Each record contains two little-endian unsigned 32-bit values: a data-relative address and a chunk payload length.
4. The method then skips the recorded address from the position immediately after the directory and reads exactly the recorded chunk length.

The generated-resource loader independently confirms the one-byte count and eight-byte directory table, then uses per-chunk lengths while advancing through generated chunk data. The adapter preserves the readChunk address semantics rather than relying on sequential skip state.

## Implementation

Added `DemoFChunkFileReader`:
- parses the unsigned one-byte chunk count;
- validates the complete 8-byte-per-chunk directory before use;
- reads unsigned little-endian 32-bit relative offsets and lengths;
- verifies every range lies entirely inside the data section using long arithmetic;
- returns detached payload copies and reports missing chunk indexes explicitly.

Added `DemoFResourceSpriteChunkSource`:
- resolves absolute resource paths through an injected `ResourceFileSource`;
- parses the actual .f container and returns the requested local chunk;
- implements `DemoSpriteArchiveResourceProvider.SpriteChunkSource`;
- remains platform-neutral and does not confuse .f chunk indexes with demoSpr.bin sprite IDs.

## Tests

Synthetic container tests verify directory base offsets, zero-length chunks, multiple chunks, defensive copies, truncated directory, invalid ranges, missing chunk indexes, missing files, invalid paths, and a complete `.f -> chunk 8 -> sprite payload -> provider -> registry` flow.

## Boundaries

This adapter does not pack proprietary retail assets, infer sprite names, or implement world/stage load-mask policy. The generated-resource planner still controls which resource path and chunk are requested. It does not replace the independent demoSpr.bin ID catalog reader used by the demo/event system.

## Validation

Run Core JVM tests and Android debug APK assembly on the exact commit. CI must pass before marking W10.53 validated.
