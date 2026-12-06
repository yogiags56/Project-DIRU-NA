# DEV-003W10.58 — Texture image resource boundary

## Source audit

Pinned reference: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`.

The legacy game initializes a 33-entry texture table separately from its sprite
registry. During stage setup it loads `/0.f`, chunk 3, and assigns the first
decoded image from palette 0 to texture slot 8. Stage drawing uses this image as
a repeated base-water/background image under qualifying player-layer cells.
This is not the same operation as resolving a foreground code to a sprite frame.

The source also uses texture slots 22 and 23 as optional direct-image overrides
in other rendering paths. Their presence and palette/resource setup are context
dependent; this milestone does not claim those paths are loaded or rendered.

## Implementation

Added `DemoTextureImage`, an immutable platform-neutral image wrapper that keeps
the source context, resource path, archive chunk, legacy texture slot, palette,
image index, and decoded ARGB pixels together.

Added `DemoTextureDrawPlan`, a minimal immutable positioned image-layer request.
The existing decoded pixel buffer is reused without copying its immutable object;
callers receive defensive pixel-array copies.

## Tests

Tests cover provenance retention, stable resource identity, pixel immutability,
positioned draw-plan behavior, and invalid input rejection.

## Explicit limits

This milestone establishes the resource and draw-command boundary only. It does
not yet:
- read `/0.f` from an installed game asset source;
- parse/decode a retail texture chunk as a texture-set loader;
- install texture images into a live texture registry;
- submit texture draw plans to Android Canvas;
- reproduce the full 264x264 offscreen water/background composition.

Next: implement a context-scoped texture resource registry and a source-backed
texture-set loader, then connect texture plans to the Android scene renderer.
