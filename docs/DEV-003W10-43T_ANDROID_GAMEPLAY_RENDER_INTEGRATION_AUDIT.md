# DEV-003W10.43T — Android gameplay render integration audit

## Audit basis

Audited the repository tree and the following files on branch `dev-003cr-snapshot-provider-boundary` at commit `55cc7fb83135f778134ee18fcd114dfab7f6fba3`:

- `app/src/main/java/MeongDev/DIRUNA/GloftDIRU/MainActivity.java`
- `app/src/main/java/MeongDev/DIRUNA/GloftDIRU/render/AndroidLogicalViewport.java`
- `app/src/main/java/MeongDev/DIRUNA/GloftDIRU/render/AndroidSpriteCanvasRenderer.java`
- `app/src/main/java/MeongDev/DIRUNA/GloftDIRU/render/AndroidSpriteRenderSession.java`
- `core/src/main/java/MeongDev/DIRUNA/GloftDIRU/core/movement/GameSession.java`
- `core/src/main/java/MeongDev/DIRUNA/GloftDIRU/core/movement/GameplayRenderSnapshot.java`
- `core/src/main/java/MeongDev/DIRUNA/GloftDIRU/core/demo/DemoSpriteAnimatorDrawCommand.java`
- `core/src/main/java/MeongDev/DIRUNA/GloftDIRU/core/demo/DemoSpriteAnimatorDrawPlan.java`
- Related Android renderer and viewport unit tests.

## Verified current state

### Existing foundations

- `AndroidLogicalViewport` computes a centered, uniform FIT_CENTER transform and scopes Canvas state restoration through an AutoCloseable frame.
- `AndroidSpriteCanvasRenderer` draws resolved module/composite sprite plans and caches bitmap orientation variants by immutable module-image identity.
- `AndroidSpriteRenderSession` owns renderer/cache lifetime and releases cached bitmaps on close.
- `DemoSpriteAnimatorDrawCommand` and `DemoSpriteAnimatorDrawPlan` provide a renderer-neutral command/plan boundary.
- `GameSession` owns a narrow ordinary-movement slice and publishes immutable `GameplayRenderSnapshot` projections.

### Missing integration

- `MainActivity` still installs a centered `TextView`; it does not create a gameplay `SurfaceView`, `TextureView`, or custom rendering view.
- No Android render loop is wired to the Activity lifecycle.
- No app-layer adapter currently connects a `GameplayRenderSnapshot` or sprite animation state to `DemoSpriteAnimatorDrawCommand`.
- The Android sprite renderer accepts a draw plan, but the Activity does not invoke it.
- No integrated input-to-GameSession-to-render path is present in the Android shell.
- The current `GameSession` projection is explicitly limited to ordinary movement and is not a complete gameplay model. Its collision policy can be absent and fail closed.

These findings mean the renderer and viewport are independently testable foundations, not an integrated playable game.

## Integration constraints

1. Keep simulation mutation on the GameSession owner thread. The render thread must consume immutable published projections and must not advance simulation.
2. Do not invent a production collision policy or bypass the existing fail-closed behavior.
3. Do not treat a player position snapshot as sufficient to reconstruct all legacy animation, stage, object, or interaction state.
4. Keep logical coordinates at the project baseline of 240×320 portrait. Apply `AndroidLogicalViewport` around the complete logical frame, not separately to individual sprite draws.
5. Create and close `AndroidSpriteRenderSession` with an explicit resource/lifecycle owner; do not recycle cached bitmaps while a frame may still use them.
6. Keep Activity lifecycle, surface availability, pause/resume, and renderer teardown explicit.

## Recommended next implementation sequence

- [ ] Define a minimal render-frame input contract that contains only immutable, validated data needed by the renderer.
- [ ] Trace and implement a source-backed adapter from the authoritative animation projection to `DemoSpriteAnimatorDrawCommand`; do not fabricate animation indices or resource IDs.
- [ ] Add a dedicated Android gameplay surface/view with explicit surface lifecycle.
- [ ] Add a single-owner frame scheduler and document how simulation snapshots are published to rendering.
- [ ] Wrap the complete draw pass in `AndroidLogicalViewport.Frame`.
- [ ] Add integration tests for snapshot-to-draw-plan mapping, viewport-wrapped sprite output, surface teardown, and cache release.
- [ ] Run core tests, Android unit tests, debug APK assembly, and artifact upload on the final code head.
- [ ] Perform emulator/device verification before claiming playable status.

## Acceptance boundary

This audit does not implement gameplay rendering integration and does not claim a playable build. The viewport and renderer component tests passing is necessary but not sufficient. Integration may begin only when the authoritative animation/resource inputs and lifecycle ownership are defined well enough to avoid guessed state or unsafe cache lifetime.

## Validation reference

Viewport and Android renderer foundations passed GitHub Actions run [47169615645](https://github.com/yogiags56/Project-DIRU-NA/actions/runs/47169615645), commit `55cc7fb83135f778134ee18fcd114dfab7f6fba3`. That run validates unit tests and debug APK assembly/upload; it does not validate an integrated gameplay surface.
