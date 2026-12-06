# DEV-003W10.54 — Bounded Android Resource Bitmap Cache

## Baseline finding

The Android Canvas renderer already materialized four exact flip orientations per immutable module image, but stored them in an unbounded identity map. Resource release depended on callers remembering to clear the entire renderer. This work introduces an explicit memory budget and per-image release.

## Implementation

### AndroidSpriteBitmapCache

- Access-ordered LRU cache keyed by module-image object identity and orientation 0..3.
- Default budget: 8 MiB of allocated bitmap memory.
- Tracks allocation bytes using Bitmap.getAllocationByteCount().
- Evicts and recycles least-recently-used entries before admitting a new bitmap.
- Does not retain an individual bitmap larger than the entire budget; callers release such transient bitmaps after drawing.
- Supports per-image removal, full clear, ownership inspection, and byte/count metrics.
- Render-thread confinement is explicit; no misleading synchronization is added.

### AndroidSpriteCanvasRenderer

- Delegates bitmap ownership and cache accounting to AndroidSpriteBitmapCache.
- Preserves pixel-exact flip remapping and nearest-neighbor Paint configuration.
- Adds a configurable cache constructor, per-module release, cache byte/budget metrics, and retains clear()/cachedBitmapCount() compatibility.
- Oversized transient bitmaps are recycled after Canvas draw completes.

## Tests

Robolectric tests cover LRU ordering, image identity and orientation keying, oversized transient lifecycle, targeted image release, invalid inputs, byte accounting, and renderer recreation after eviction. Existing rendering tests continue to cover exact orientation pixels and alpha preservation.

## Memory policy

The default 8 MiB budget is an initial conservative policy, not a measured device-specific optimum. It is configurable and should be tuned after profiling on target Android hardware. Core remains free of Android Bitmap types.

## Validation

Run the full core JVM suite, Android unit tests, and debug APK assembly on this exact change. Do not mark W10.54 CI-validated until the Actions run succeeds.
