# DEV-003W10.43S — Logical viewport integration

## Purpose

Apply the renderer-neutral logical game dimensions to an Android Canvas without stretching the game image. This stage uses the configured logical dimensions and does not silently change the project's initial orientation.

## Implementation

Added `AndroidLogicalViewport`:
- computes a uniform FIT_CENTER scale using the smaller surface-to-logical dimension ratio;
- centers the logical game surface in the device Canvas;
- exposes the scale, offsets, and resulting content dimensions for diagnostics;
- clips drawing to the device surface;
- scopes the temporary Canvas transform in an AutoCloseable frame, restoring the prior Canvas state on close;
- rejects null inputs and non-positive Canvas dimensions.

For a 240x320 logical viewport on an 800x480 surface, the expected result is scale 1.5, content 360x480, and horizontal side bars of 220 pixels on each side.

The viewport is applied by wrapping existing renderer draw calls in a frame:
```java
try (AndroidLogicalViewport.Frame frame = viewport.beginFrame(canvas)) {
    renderSession.draw(canvas, drawPlan);
}
```

## Tests

Added Robolectric coverage for:
- exact scale and offsets on a 2x portrait surface;
- centered letterboxing on a landscape surface;
- pixel output inside and outside the logical game area;
- Canvas state restoration and idempotent frame close;
- invalid constructor and Canvas inputs.

## Scope and limitations

This stage provides a Canvas transform adapter; it does not yet attach a surface lifecycle or input-coordinate mapping to MainActivity. The current application shell remains a temporary status screen. Portrait 240x320 is retained as the initial logical configuration until source-game orientation is confirmed for the target game build. No playable game is claimed.

## Validation gate

Require Core JVM tests, Android unit tests, and debug APK assembly to pass on the final commit before marking this stage validated.


## CI finding and corrective change

The first Android test run exposed one failing assertion in the landscape letterbox pixel test (the right-hand content edge was not where the test expected). The chained Canvas translate/scale calls were replaced by one explicit affine matrix with scale and surface-space centering offsets. The regression test now also checks that logical corners (0,0) and (240,320) map to device coordinates (220,0) and (580,480) for an 800x480 surface. CI must pass on this correction before this stage is accepted.
