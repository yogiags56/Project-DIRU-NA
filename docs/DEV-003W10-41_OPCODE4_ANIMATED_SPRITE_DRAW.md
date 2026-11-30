# DEV-003W10.41 — Opcode 4 animated-sprite draw operand evaluator

## Source evidence

Pinned reference: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `src/main/java/c.java`, opcode-4 branch inside the script render method.

The branch reads:
- +2: start X, little-endian u16 narrowed to signed short
- +4: start Y, same
- +6: one shared target coordinate, read for both X and Y
- +10: sprite-array index, signed-short narrowing
- +12: frame index, signed-short narrowing
- +14: duration, signed-short narrowing

The script controller tick is upper-clamped only (`if tick > duration then tick = duration`). Both draw coordinates use Java integer arithmetic and signed-short narrowing:
`(sharedTarget * tick + startAxis * (duration - tick)) / duration`.

The legacy source resolves `spriteArray[spriteIndex].drawFrame(graphics, frameIndex, x, y, 0)`. This is an animated-sprite draw operation, not merely an animation-state mutation.

The unusual shared +6 operand for both axes is retained exactly as observed. Do not replace it with separate targetX/targetY without evidence from the original binary or runtime.

## Implementation

- Added pure `DemoOpcode4AnimationEvaluator` for decoded opcode-4 draw operands.
- Added tests for sprite/frame selection, start/mid/end coordinates, upper clamp, signed-short operands, zero-duration failure, and opcode validation.
- The evaluator does not render, mutate buffers, or resolve sprite assets. A renderer adapter and asset-index validation remain separate work.

## Integration boundary

The caller must provide the script controller's own frame tick, not the gameplay session tick. Renderer integration must resolve the sprite index against the same ordered sprite array as the original game, preserve frame index narrowing, and call the equivalent draw-frame operation at the calculated coordinates.

## Acceptance

Core JVM test workflow must pass. Then add a renderer-facing command object/adapter with tests proving the sprite and frame indices and calculated coordinates are forwarded unchanged, while no rendering occurs in the pure evaluator.
