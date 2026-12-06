# DEV-003W10.52 — Archive sprite resource provider

## Design boundary

The provider consumes a `SpriteChunkSource` abstraction that returns one sprite payload for a resource path and local chunk index. This avoids assuming that the generated `.f` resource containers and `demoSpr.bin` sprite-ID catalog share the same binary format or identifier namespace. The source-specific container adapter remains a separate implementation task pending complete container-format evidence.

## Implemented pipeline

`DemoSpriteResourceBinding` → `SpriteChunkSource.readSpritePayload(path, chunk)` → `DemoSpriteMetadataReader` → `DemoSpritePaletteReader` → `DemoSpriteModuleDataReader` → `DemoSpritePixelDecoder` → `DemoSpriteModuleImage` → `DemoSpriteLoadedResource` → `DemoSpriteResourceRegistry.install`.

The provider decodes every module using the explicitly selected palette. It publishes only after the complete immutable resource validates; a missing or malformed payload leaves an existing registry entry untouched.

A request overload resolves a planned sprite-slot request through the context-scoped manifest and rejects texture-slot requests or path/chunk identity mismatches.

## Palette identity

`DemoSpriteLoadedResource` now retains `selectedPaletteIndex`. The compatibility factory still selects palette zero; the explicit overload validates and records another palette.

## Mapping correction

The conditional fan-pot request for generated chunk 24 is corrected to the source-audited sprite slot 57 (not slot 0). Chunk 24 is `/gen2.f`, local chunk 4.

## Tests

Synthetic fixture tests cover successful decode/install, explicit palette selection, missing source payload, malformed zero-module payload, no partial registry publication, planned request/manifest matching, texture-request rejection, and mismatched source path rejection.

## Evidence boundary / remaining work

This is the provider core and its test seam, not yet a concrete `.f` container adapter. The provider intentionally does not reinterpret `DemoChunkReader`'s tagged demo-event records as a generic generated-sprite archive. Nor does it treat generated chunk numbers as `demoSpr.bin` sprite IDs. A concrete source adapter must be implemented only after the respective container layouts are independently established.

No retail assets are included. Run Core JVM tests and Android debug APK assembly on the exact commit before marking W10.52 validated.
