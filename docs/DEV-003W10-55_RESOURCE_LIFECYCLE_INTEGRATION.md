# DEV-003W10.55 — Resource Lifecycle Integration

## Implemented

### Registry snapshot
`DemoSpriteResourceRegistry.snapshotState()` captures registry generation and immutable resource membership atomically. Existing registry methods remain thread-safe.

### Renderer reconciliation
`AndroidSpriteCanvasRenderer.reconcileResources(snapshot)` builds an identity-based live module image set and delegates pruning to the bounded bitmap cache. Cache entries not referenced by any currently installed resource are recycled. Shared images remain cached while any installed context references them.

### Lifecycle coordinator
`AndroidSpriteResourceLifecycle` coordinates:
- generation-aware synchronization after installs and registry changes;
- release of one context-scoped slot;
- stage/encounter context release;
- memory-pressure trimming without discarding decoded Core resources;
- complete registry and bitmap cache cleanup at shutdown/reload.

All coordinator and renderer operations are render-thread confined and must run between frames. Registry mutation itself remains synchronized and may be performed by the resource-loading side. The render thread observes a single atomic snapshot.

## Ownership and safety

Core decoded module images remain immutable and Android-independent. Android Bitmap objects are owned only by the renderer cache. Reconciliation uses image identity to avoid accidental eviction of a visually identical but separately owned image. A shared module image remains live if any resource context still references it.

Memory pressure evicts Android Bitmap variants only; subsequent draws recreate them from retained Core ARGB pixels.

## Tests

Robolectric tests cover context-scoped release, shared-image retention, generation-aware idempotent synchronization, memory-pressure trim preserving Core resources, and full clear idempotence.

## Validation

Run Core JVM tests, Android unit tests, and debug APK assembly on this commit. Do not mark W10.55 CI-validated until the associated Actions run succeeds.
