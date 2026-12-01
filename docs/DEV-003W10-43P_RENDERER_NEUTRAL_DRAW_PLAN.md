# DEV-003W10.43P — Renderer-neutral animator draw plan

## Purpose

Connect the already separated animator command selector to decoded module images and frame composition data without introducing Android rendering dependencies.

## Implementation

Added `DemoSpriteAnimatorDrawPlan`:
- `NONE`: produces an empty plan.
- `MODULE`: resolves the command's module index to an existing decoded `DemoSpriteModuleImage`.
- `COMPOSITE_FRAME`: builds a `DemoSpriteFrameDescriptor` and passes it to `DemoSpriteFrameCompositor`.
- `ANIMATION_FRAME`: resolves `DemoSpriteAnimationFrameDescriptor`, obtains its frame descriptor, and composes the referenced modules using the descriptor's draw base and flags.

The command's world coordinates and flags are preserved. The animation descriptor's calculated draw base and combined flags are passed to the compositor, following the existing separation between animation-frame metadata resolution and frame composition.

## Tests

Added `DemoSpriteAnimatorDrawPlanTest` for no-op, module, composite-frame, animation-frame and missing-dependency paths.

## Important limitation

This is a data-plan integration, not a pixel renderer. It does not draw onto Android Canvas, allocate a framebuffer, apply camera transforms, or decode archives. It also does not itself advance animation time. The caller remains responsible for updating the timeline and resolving the command with the current animator state.

The interaction between `applyFrameOffset()` and `FLAG_OFFSET_AF` must be verified against real source fixtures before declaring the full animator integration complete. Avoid applying the same animation offset twice.

## Validation

Await CI for Core JVM tests and Android debug build. Do not mark this stage validated until both required jobs pass on the final commit.

## Next

1. Validate the draw-plan integration.
2. Build an end-to-end fixture from an actual sprite archive and palette/module pixel data.
3. Verify layer order, transparency, flip flags, offsets, and animation timing against the source renderer.
4. Implement the Android rendering adapter only after deterministic core output is verified.
