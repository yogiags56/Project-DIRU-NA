# DEV-003W10.43N — Animator offset and parent transform

## Pinned source

`kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `src/main/java/b_SpriteAnimator.java`.

Audited methods: `applyFrameOffset()`, `setAnimation()`, `tick()`, and `draw()`.

## Exact behavior captured

- `applyFrameOffset()` reads signed X/Y from the current animation-frame record.
- Each offset is negated independently when its matching flip flag is set.
- The stored current frame offsets are replaced with the newly calculated values.
- The calculated offsets are added to the animator's local x/y.
- `setAnimation()` and animation wrap clear stored frame offsets; they do not move local x/y back.
- `draw()` starts with local x/y and adds every ancestor's x/y up the parent chain.
- Draw routing depends on crtTime, animation index, and animation frame; this is intentionally not folded into the transform helper.

## Implementation

Added `DemoSpriteAnimatorTransform`:
- immutable local position plus current frame offsets;
- source-compatible `applyFrameOffset()`;
- offset-field reset preserving local coordinates;
- renderer-neutral parent-coordinate accumulation.

Parent coordinate arrays are explicitly root-to-leaf. The local animator position is added first, then every parent position, matching the commutative integer sum of the source's leaf-to-root traversal.

## Tests

Added `DemoSpriteAnimatorTransformTest` for signed offsets, independent X/Y flips, offset replacement and accumulation, reset semantics, parent coordinate sums, and invalid input.

## Boundaries

This stage does not draw pixels, choose drawModule/drawFrame/drawAnimationFrame, apply camera transforms, or infer a parent graph. It accepts already-resolved parent coordinates to keep this class deterministic and independently testable.

## Validation

Do not mark W10.43N validated until the Core JVM and Android debug CI workflows complete successfully.

## Next

Integrate the animation timeline, animation-frame resolver, frame descriptor, compositor, and animator transform into an immutable draw-command builder. Preserve source draw routing and do not silently conflate frame-local and world coordinates.
