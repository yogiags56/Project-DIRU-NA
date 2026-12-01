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

The original Canvas matrix implementation failed Robolectric's horizontal-flip pixel assertion. It has been replaced with deterministic CPU-side pixel remapping for the four orientations (normal, horizontal, vertical, combined). The renderer caches each orientation independently per immutable module image and draws each resulting bitmap at the compositor-provided destination coordinate. Tests now assert all four exact 2x2 pixel arrangements and cache cleanup.

This removes matrix rounding/edge behavior from the pixel-art flip path. CI is required to confirm the fix; do not mark the renderer validated until the new Android unit tests and debug APK build pass.
