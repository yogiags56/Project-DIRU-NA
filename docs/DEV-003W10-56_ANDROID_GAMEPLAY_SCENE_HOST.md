# DEV-003W10.56 — Android gameplay scene host

## Existing foundation

The app already contains a 240×320 logical viewport adapter, a bounded sprite Bitmap cache, a Canvas sprite renderer, and immutable renderer-neutral `DemoGameplayRenderFrame`. Core `GameSession` publishes movement snapshots, but it does not yet supply authoritative animation/resource resolution or a validated collision policy by default. MainActivity remains a launcher status shell.

## Implementation

Added `AndroidGameplaySceneFrame`, an immutable scene envelope containing one logical render frame and finite camera coordinates.

Added `AndroidGameplaySceneView`:
- accepts immutable frames from an external producer via `submitFrame`;
- draws every supplied draw plan in painter order through `AndroidLogicalViewport` and `AndroidSpriteCanvasRenderer`;
- applies camera translation in logical coordinate space;
- maps MotionEvent coordinates back into logical space;
- marks touches in letterbox/pillarbox bars as outside the logical viewport;
- exposes input through a narrow listener rather than mutating GameSession directly;
- drops the last frame and clears owned bitmap cache on scene clear/detach.

The view is a renderer host, not the simulation owner. Frame publication is safe for a producer thread because the scene envelope and draw-frame graph are immutable; Android View invalidation schedules the display update.

## Tests

Robolectric tests cover actual Canvas pixels, logical camera translation, touch coordinate inversion and bar rejection, scene/cache clear, and invalid frame/camera values.

## Explicit integration boundary

This milestone deliberately does not replace MainActivity's status-only launcher with fabricated graphics. There is no audited production stage-to-sprite tile mapping or authoritative animation projection wired from GameSession yet. The view becomes the scene surface once that producer exists. No placeholder tile IDs, player sprites, collision policy, or stage asset is invented.

## Next required work

- W10.57: source-backed stage data/renderer bridge and authoritative actor frame producer.
- W10.58: input controller wiring to a validated movement/collision policy.
- W10.59: first stage fixture and visual parity validation.
- W10.60: first playable vertical slice only after real source-backed data and behavior are available.

## Validation

Run Core JVM tests, Android unit tests, and debug APK assembly on this commit. Device input/render validation remains separate from Robolectric.
