# DEV-003W10.50 — Decoded sprite resource ownership and lifecycle

## Purpose

Introduce a pure-Java owner for decoded sprite resources, with explicit context-scoped installation, replacement, release, and teardown. Legacy slot IDs are not globally unique: encounter modes reuse the same slot number for different source resources.

## Implementation

Added `DemoSpriteLoadedResource`:
- binds one source-provenance descriptor to parsed metadata, palette and decoded module images;
- validates module count and every decoded module's dimensions against metadata;
- retains only immutable core objects, not archive payload byte arrays or Android Bitmap objects;
- returns detached module-image arrays.

Added `DemoSpriteResourceRegistry`:
- keys by context ID plus legacy slot;
- synchronized install, lookup, replace, release-one, release-context and clear operations;
- monotonic generation counter changes on install, replacement and successful removal;
- immutable point-in-time snapshot;
- missing lookup fails closed.

## Tests

Covers installation, context-separated reused slots, replacement, single-slot release, whole-context release, clear/idempotence, immutable stable snapshots, decoded image count/dimension validation, and invalid/missing lookups.

## Lifecycle boundary

This registry releases its own strong references. It does not forcibly dispose immutable Java pixel arrays, Android bitmaps, or caller-held snapshots. Android bitmap-cache cleanup remains the responsibility of the Android renderer's resource-unload integration. A caller retaining a snapshot or resource handle retains that object by design.

## Validation

Run Core JVM tests and Android debug APK assembly on the exact branch head. CI success is required before marking W10.50 validated.
