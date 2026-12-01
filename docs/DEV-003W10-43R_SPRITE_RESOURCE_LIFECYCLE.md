# DEV-003W10.43R — Sprite resource lifecycle

## CI baseline

The preceding renderer fix is validated by workflows #1188–#1193, all completed successfully. The earlier flip assertion failure is closed for this revision.

## Implementation

Added `AndroidSpriteRenderSession` as an explicit owner for one Android sprite renderer/cache lifetime.

- Creates and owns an `AndroidSpriteCanvasRenderer`.
- Routes draw calls through the owned renderer.
- Exposes cache count while the session is open.
- Implements idempotent `close()` and releases cached bitmaps.
- Rejects drawing and cache inspection after close.
- Requires a new session for a newly loaded sprite resource set.

The session and renderer are render-thread confined. They do not introduce synchronization or claim thread safety.

## Tests

Added Robolectric coverage for draw-and-cache behavior, resource release, idempotent close, and rejection of operations after close.

## Boundaries

This stage establishes Android bitmap cache ownership, not the complete sprite archive lifecycle. Archive parsing, decoded core image ownership, asynchronous loading, cancellation, and integration with the game activity remain separate tasks. The session must be closed by the future owner when a resource set is replaced or the renderer is shut down.

## Validation gate

Run Core JVM tests, Android unit tests, and assemble the debug APK. Mark this stage validated only when all required CI jobs pass on the final commit.
