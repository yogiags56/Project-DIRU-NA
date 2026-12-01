# DEV-003W10.43L — Renderer-neutral sprite frame composition

## Source audit

Pinned reference: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `f_Sprite.java`, `drawFrame()` and `drawModule()`.

Confirmed source behavior:
- Frame modules are visited in stored order.
- Base placement is base + signed module offset normally.
- Under global X/Y flip, placement is base - signed offset, then subtract module width/height.
- Effective module transform flags are `globalFlags ^ (frameModuleFlags & 0xF)`.
- Low flag bits 1 and 2 represent horizontal and vertical flip; source maps these to J2ME drawRegion transform values.

## Implementation

Added `DemoSpriteFrameCompositor`, a pure-Java placement builder:
- Produces immutable ordered layers referencing decoded module images.
- Applies the source-compatible placement and XOR transform rules.
- Rejects missing module images and invalid arguments.
- Does not rasterize, clip, or depend on Android Canvas.

## Tests

Added `DemoSpriteFrameCompositorTest` for normal placement, signed offsets, both global flips, module flag XOR, source order, and missing images.

## Current verification caveat

W10.43J's initial CI failures traced to the pixel test fixture writing 256 ARGB colors while its one-byte palette-size field declared 255. The fixture was corrected in commit `f4925a43364a5434d47f6e0795a3afb71fd79f19`. The new image and compositor commits must pass CI before these stages are marked validated.

## Next

1. Confirm CI for the corrected fixture and module image.
2. Run compositor tests.
3. Add animation-frame selection and duration sequencing, then renderer adapter.
