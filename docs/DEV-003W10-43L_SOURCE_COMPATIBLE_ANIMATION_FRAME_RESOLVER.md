# DEV-003W10.43L — Source-compatible animation-frame resolver

## Existing validated sprite stages

The bounded palette reader, module-data reader, pixel decoder, immutable module image, frame descriptor, and frame compositor already exist on this branch. Do not duplicate these components.

Latest prior validation before this change: workflow runs #1133 and #1134 completed successfully on commit `add3aa4e0a3d902f5ecca92a624fbfb5c732c828`.

## Source audit

Pinned reference: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `src/main/java/f_Sprite.java`, methods `drawAnimationFrame()` and `drawFrame()`.

The source behavior is:
1. Resolve the animation-frame record at (animation first record + local animation-frame index).
2. Read its referenced sprite frame ID, duration, signed X/Y offsets, and flags.
3. If caller flags contain `FLAG_OFFSET_AF (0x20)`, replace caller offsets:
   - X = record offset X when flip-X is set; otherwise negate record offset X.
   - Y = record offset Y when flip-Y is set; otherwise negate record offset Y.
4. Call drawFrame at base minus the resolved offsets.
5. XOR caller flags with the low four bits of the animation-frame flags.

## Implementation

Added `DemoSpriteAnimationFrameDescriptor.resolve(...)`. It returns immutable resolved values and can produce the referenced `DemoSpriteFrameDescriptor`. It deliberately does not advance animation clocks or render.

## Regression tests

Added tests for:
- Caller offsets when FLAG_OFFSET_AF is clear.
- Signed animation offsets with both flip flags.
- Signed offsets without flips.
- Animation frame to sprite frame descriptor linkage.
- Invalid animation/local-frame indices and null metadata.

## Validation

Run Core JVM tests and Android debug build. Do not mark this stage validated until CI completes successfully.

## Next

After validation, implement a separate animation timeline/state evaluator (elapsed time, duration boundaries, looping/hold behavior) only after auditing the game runtime's update method. Then connect the resolved animation frame to frame composition and renderer-neutral output.
