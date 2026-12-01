# DEV-003W10.43M — Legacy sprite animation timeline

## Source of truth

Pinned source: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `src/main/java/b_SpriteAnimator.java`.

Audited methods: `setAnimation()`, `animationEnded()`, and `tick()`.

## Behavior reproduced

- Initial state starts at local animation frame 0 with elapsed frame time 0.
- Selecting the already active animation is a no-op.
- Selecting a different animation resets frame index and elapsed time.
- Negative `crtTime` pauses ticking.
- A zero-duration frame does not advance.
- For positive duration, each explicit tick increments elapsed time; when duration is no longer greater than the incremented time, the frame advances and elapsed time resets to zero.
- Advancing beyond the last animation frame wraps to frame 0.
- Accumulated frame offsets are reset only when wrapping.
- `animationEnded()` is true only on the last animation frame and when its duration is zero or elapsed time equals duration minus one.

## Implementation

Added `DemoSpriteAnimationTimeline`, a pure deterministic state evaluator. It does not use wall-clock time, Android classes, or rendering. One call to `tick()` equals one legacy animator tick.

## Tests

Added `DemoSpriteAnimationTimelineTest` for duration boundaries, frame transitions, looping, offset-reset signal, last-frame end predicate, same-animation selection, and invalid inputs.

## Validation

CI is required before this stage can be marked validated. The previous animation-frame resolver fix was validated by workflow runs #1141 and #1142 on commit `24be3a07586cd3fcfb3200b59b2b261db6c761d4`.

## State restoration

Added `restoreState(metadata, animationIndex, frameIndex, frameTime)` so legacy caller state can be reconstituted exactly, including negative `crtTime` pause values. The signed frame time is intentionally not clamped. Invalid animation and frame indices are rejected.

## Regression coverage

Additional tests cover negative-time pause behavior, zero-duration no-advance behavior, zero-duration last-frame completion, exact signed-time restoration, and invalid restored indices.

## Known boundaries

Frame-offset application and parent animator transforms remain separate concerns. CI must pass before this stage is marked validated.

## Next

1. Validate Core JVM tests and Android debug build.
2. Audit `applyFrameOffset()` and parent-chain position accumulation from `b_SpriteAnimator.draw()`.
3. Integrate animation state, resolved animation-frame descriptor, and frame compositor into a renderer-neutral draw command.
