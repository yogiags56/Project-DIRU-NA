# DEV-003W10.43O — Animator draw command routing

## Pinned source

`kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `src/main/java/b_SpriteAnimator.java`, method `draw(Graphics)`.

## Routing order reproduced

1. If sprite is absent, no draw command.
2. If `crtTime >= 0`, select animation-frame drawing and return.
3. Otherwise, if `crtAnimationI >= 0`, select module drawing and return.
4. Otherwise, if `crtAnimationFrame >= 0`, select composite-frame drawing.
5. Otherwise, no draw command.

World position is computed by the animator transform helper and supplied by the caller. Flags are preserved unchanged. Animation selectors are carried only for animation-frame commands; module/frame resource indices are carried for their respective command types.

## Implementation

Added `DemoSpriteAnimatorDrawCommand`, a renderer-neutral immutable command selector. It deliberately does not draw pixels or call Android APIs.

## Regression tests

Added `DemoSpriteAnimatorDrawCommandTest` for null sprite, routing priority, module fallback, composite-frame fallback, no-op selectors, parent-composed coordinates, flags, and required world position.

## Validation

Await CI before marking the stage validated. Earlier runs #1156–1160 passed. Runs #1155 and #1143 failed due to Maven Central HTTP 429 while downloading Robolectric `nativeruntime-dist-compat:1.0.16`, not due to Java compilation or assertion failures.

## Next

- Connect command kinds to the existing frame/module/composite rendering entry points.
- Verify animation-frame offsets and transform application are not applied twice.
- Add end-to-end fixture tests using real sprite metadata and pixel buffers.
- Keep Android rendering separate from deterministic core command resolution.
