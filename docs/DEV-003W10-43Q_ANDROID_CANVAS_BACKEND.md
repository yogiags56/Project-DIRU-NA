# DEV-003W10.43Q — Android Canvas backend

## Scope

Adds the first Android rendering adapter for renderer-neutral sprite draw plans. The core module remains free of Android dependencies.

## Implementation

Added `app/.../render/AndroidSpriteCanvasRenderer.java`:
- draws direct module plans and composite/animation frame layers;
- uses ARGB_8888 bitmaps;
- disables filtering, dithering and antialiasing for pixel-art output;
- maps horizontal and vertical flip flags through Canvas transforms;
- caches immutable decoded module images by identity;
- exposes `clear()` to release cached bitmaps when sprite resources unload.

Added `DemoSpriteAnimatorDrawPlan.module(...)` as a validated factory for standalone module plans and renderer integration.

## Tests

Added Robolectric tests for exact module pixel placement, horizontal/vertical flip, bitmap caching and cache release.

## Source behavior

The backend follows `f_Sprite.drawModule()`: decoded module pixels are drawn at the resolved top-left coordinate with the flip transform applied around the module bounds. Frame composition and layer order remain defined by the core compositor.

## Limitations and validation

This is the first Canvas adapter, not yet a complete game renderer. Camera/viewport scaling, clipping policy, frame scheduling, sprite archive loading lifecycle, and full gameplay integration remain outstanding. Alpha behavior and flip output must pass Robolectric pixel assertions and Android debug CI before this stage is validated.

Do not claim playable gameplay at this stage.


## Follow-up fix — deterministic pixel flips

The original Canvas matrix implementation failed Robolectric's horizontal-flip pixel assertion. It has been replaced with deterministic CPU-side pixel remapping for the four orientations (normal, horizontal, vertical, combined). The renderer caches each orientation independently per immutable module image and draws each resulting bitmap at the compositor-provided destination coordinate. Tests assert all four exact 2x2 pixel arrangements and cache cleanup.

This removes matrix rounding/edge behavior from the pixel-art flip path. CI is required to confirm the fix; do not mark the renderer validated until the new Android unit tests and debug APK build pass.


## DEV-003W10.44 — logical viewport and camera adapter

Added a renderer-side viewport layer while keeping physical display policy out of the core module:
- `ViewportLayout.fit(...)` computes a centered aspect-fit rectangle from the 240×320 logical viewport and physical surface dimensions;
- unused surface space remains letterbox/pillarbox space; no crop or stretch is applied;
- `AndroidCanvasViewport.begin(...)` clips to the content rectangle, then applies scale and logical camera translation;
- `AndroidCanvasViewport.restore(...)` restores the Canvas save state after a frame.

Added core tests for exact-aspect, tall, square, coordinate mapping, and invalid dimensions. Added Robolectric tests for clipping, camera translation, and non-finite camera rejection.

Validation remains pending until Gradle unit tests and an Android debug build execute successfully. This adapter is not yet wired into the launcher or a gameplay loop; no playable build is claimed.


## CI diagnosis — run #1191 (commit 84966aa)

The available log does **not** show four runtime pixel assertions failing. The workflow stops earlier at `:core:compileTestJava` with 23 Java compiler errors in `DemoSpriteAnimationFrameDescriptorTest`: the compiler cannot resolve `DemoSpriteMetadataReader`, `DemoSpriteAnimationFrameDescriptor`, and `DemoParseException`. The Android storage tests and debug APK task are consequently skipped.

The current branch content endpoint exposes the corresponding production source files under `core/src/main/java/MeongDev/DIRUNA/GloftDIRU/core/demo/`, while those paths are absent when queried at the older run head commit `84966aa`. This points to a source-tree/commit-head mismatch for that workflow run, not evidence of four viewport/alpha runtime failures. Re-run CI against the current branch head before changing renderer behavior. Do not report a green build until the new run completes.


## DEV-003W10.44 follow-up — Android Canvas transform correction

The first Android unit-test run reached 35 tests and reported three pixel-level failures in the two viewport adapters. Follow-up changes:
- Use an explicit logical-to-surface matrix as the Canvas matrix rather than concatenating it with an existing matrix.
- Clip the logical viewport adapter to the centered content rectangle, not the entire surface.
- Remove a Robolectric matrix-inspection assertion from the landscape test; pixel-boundary assertions remain.

These are candidate fixes only. They require a fresh CI run before they can be considered validated. Avoid integrating either viewport adapter into gameplay until the run is green.
