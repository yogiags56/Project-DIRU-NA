# DEV-003W10.45 — Source-compatible animator timeline

## Pinned source evidence

Source: `kubikaugustyn/DiamondRushSource/src/main/java/b_SpriteAnimator.java` at commit `215c71d04057d66a1b08419b1a4b1043ae3e0881`.

Directly inspected methods: `setAnimation(int)`, `tick()`, and `animationEnded()`.

## Source behavior reproduced

- Java-zero-initialized animator fields begin with animation index 0, frame 0, elapsed tick 0, and frame offsets 0.
- `setAnimation` resets frame, timer and stored offsets only when the requested animation index differs from the current index.
- `tick` is a no-op when the sprite is absent or the current time is negative.
- A frame duration of zero does not advance.
- For positive duration, elapsed time increments by one; when the incremented time reaches the duration, time resets to zero and the next frame is selected.
- Advancing beyond the final frame wraps to frame zero and clears stored frame offsets.
- `animationEnded` is true only on the final frame's final tick; a zero-duration final frame is considered ended.

## Implementation

Added `DemoSpriteAnimatorTimeline`, an immutable pure-Java model. Each `tick` call represents one source simulation update, not an Android display callback. It reads duration and frame-count data from the bounded `DemoSpriteMetadataReader`.

The timeline also exposes `withFrameOffsets` to retain the animator's stored offset fields while leaving their position application to `DemoSpriteAnimatorTransform`.

## Tests

Added synthetic metadata tests for initial fields, conditional animation reset, exact duration boundary, zero-duration hold, absent sprite no-op, loop/reset behavior, animation-ended semantics, and invalid metadata/index handling.

## Compatibility note

The source's negative `crtTime` is also used by draw routing to select static module/frame rendering. This timeline API models non-negative animation time only; it does not provide a public constructor for the negative static-render sentinel. Static draw routing remains owned by `DemoSpriteAnimatorDrawCommand`. The source constructor's position/parent argument discrepancy remains separately documented in W10.43N.

## Non-goals

No Android frame scheduler, wall-clock timing, interpolation, rendering, asset decoding, animation-state selection, or parent graph is introduced. Callers must invoke `tick` at the source simulation cadence and must not tie it to display refresh rate.

## Validation gate

Core JVM tests and Android debug APK assembly must pass on the exact branch head. No playable status is claimed by this milestone.
