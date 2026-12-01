# DEV-003W10.43K–L — Decoded module images and frame composition

## Module image

`DemoSpriteModuleImage` is an immutable renderer-neutral ARGB image. It validates dimensions and exact width × height buffer size, applies a 16-megapixel ceiling, and detaches buffers on construction and access. It can be created directly from the bounded sprite readers.

## Frame composition source audit

Pinned reference: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `f_Sprite.java`, `drawFrame()` and `drawModule()`.

The pure-Java `DemoSpriteFrameCompositor` preserves source module order. For global X/Y flip, source placement uses base minus signed offset and then subtracts module width/height. Effective flags are `globalFlags ^ (frameModuleFlags & 0xF)`. Bits 1 and 2 represent X/Y flips. Rasterization remains a platform renderer responsibility.

## Validation caveat

The initial pixel decoder CI failure was caused by a test fixture declaring 255 palette colors but writing 256. The fixture correction was committed separately. Both the module image and compositor additions require green CI before being marked validated.

## Next

1. Verify corrected pixel decoder, module image, and compositor tests.
2. Add animation timeline selection and frame-duration handling.
3. Add a renderer adapter and end-to-end real sprite archive fixture.
