# DEV-003W10.45 — Source-compatible animator timeline

## Pinned source evidence

Source: `kubikaugustyn/DiamondRushSource/src/main/java/b_SpriteAnimator.java` at commit `215c71d04057d66a1b08419b1a4b1043ae3e0881`.

Directly inspected methods: `setAnimation(int)`, `tick()`, and `animationEnded()`.

## Source behavior reproduced

- Java-zero-initialized fields begin with animation index 0, frame 0, `crtTime=0`, and frame offsets 0.
- `setAnimation` accepts the requested integer and resets frame, timer and stored offsets only when the index differs.
- `tick` is a no-op when the sprite is absent or `crtTime < 0`.
- Duration zero does not advance.
- For positive duration, time increments by one; when the incremented time reaches duration, time resets and the next frame is selected.
- Advancing beyond the final frame wraps to frame zero and clears stored frame offsets.
- `animationEnded` is true only on the final frame's final tick; a zero-duration final frame is considered ended.

## Implementation

Added immutable pure-Java `DemoSpriteAnimatorTimeline`. Each `tick` represents one source simulation update, not an Android display callback. It reads duration and frame-count data from `DemoSpriteMetadataReader`.

The state exposes `withCrtTime` to represent the negative static-draw sentinel used by the original draw routing. `withFrameOffsets` preserves the source animator's stored offset fields; position application remains in `DemoSpriteAnimatorTransform`.

## Tests

Synthetic metadata tests cover zero-initialized fields, conditional animation reset, exact duration boundary, zero-duration hold, absent-sprite and negative-time no-ops, loop/reset behavior, final-tick completion, zero-duration completion, and invalid metadata/index handling.

## Non-goals

No Android frame scheduler, wall-clock timing, interpolation, rendering, asset decoding, animation-state selection, or parent graph. Callers must tick at the source simulation cadence, independent of display refresh rate.

## Validation gate

Core JVM tests and Android debug APK assembly must pass on the exact branch head. No playable status is claimed by this milestone.
