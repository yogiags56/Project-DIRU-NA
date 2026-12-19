# DEV-003W10.72 — Runtime Provider Integration Readiness Audit

## Purpose

W10.71 connected one deterministic ordinary-movement tick, one supplied hero-animation tick, and immutable Android scene publication. W10.72 was proposed as the provider-integration milestone. Before adding runtime adapters, this audit checks whether each provider has enough source-backed inputs to avoid invented game behavior.

Evidence reviewed on this branch:
- `GameSession.java`, `GameplayRenderSnapshot.java`
- `HeroAnimationSelector.java`, `HeroAnimationSession.java`, `HeroSceneDrawPlanFactory.java`
- `DemoHeroSpriteResourceManifest.java`, `DemoStageTextureResourceManifest.java`, `DemoTextureSceneBridge.java`
- `AndroidGameplayRuntimeCoordinator.java`, `AndroidGameplayScenePublisher.java`, `AndroidGameplaySceneView.java`, `MainActivity.java`
- `DIRU-NA-AUDIT-008`, `DIRU-NA-AUDIT-012`, `DIRU-NA-AUDIT-013`, and `DEV-003W10.43T`.

This is a repository/source-readiness audit, not a claim of original-device validation.

## 1. Current integration facts

### Simulation and hero animation
- `GameSession` owns only the first ordinary-movement slice. It advances a simulation tick and publishes player tile/interpolation state.
- Its movement acceptance policy is injected and fail-closed. The current session does not own the complete legacy collision, object, scripted movement, damage, or stage initialization state.
- `HeroAnimationSelector` encodes the audited numeric override table, including the special 1000 auxiliary-animator branch.
- `HeroAnimationSession.select(...)` requires caller-supplied requested animation, `kInt`, special-environment predicate, and below-tile predicate. No authoritative provider for those inputs is connected to `GameSession`.
- `AndroidGameplayRuntimeCoordinator.tickAndPublish(...)` currently ticks the supplied hero animation session once, but does not select an animation from gameplay state. The selected animation can therefore remain at its initial value unless an upstream caller explicitly selects it.

### Stage geometry and camera
- Static-source audit evidence establishes 24-pixel tiles, a 240×320 logical viewport, player anchor offsets, camera offset pairs, and camera-follow threshold regions.
- Camera-follow and scripted camera transitions are separate source paths.
- The Android scene host accepts camera offsets, but no source-backed camera controller is wired into the runtime coordinator.
- Camera update cadence, complete threshold transition details, the meaning of spawn field `ayInt`, and small-stage clamp policy remain open. A guessed easing speed or clamping rule would not be source-compatible evidence.

### World textures and sprite layers
- The current Angkor texture manifest identifies one audited binding: `/0.f`, chunk 3, palette 0, image 0, texture slot 8.
- `DemoTextureSceneBridge` creates a draw plan only after successful decode, but the caller must provide explicit world coordinates.
- The manifest does not yet enumerate all qualifying cells, repeated placement rules, other world textures, or stage-specific layout.
- Existing sprite resource mappings and the foreground render bridge do not yet amount to a complete stage-world sprite provider. The scene publisher accepts pre-resolved world and foreground plans from its caller.

### Android application lifecycle
- `MainActivity` still installs a centered status `TextView`. It does not create the gameplay scene view, own the coordinator/publisher, connect touch input to the simulation, or handle a gameplay surface lifecycle.
- W10.71's Robolectric test constructs the runtime pieces directly. It verifies the coordinator seam, not Activity integration or an end-to-end playable game.

## 2. Readiness decision

**W10.72 must not be implemented as one broad provider-wiring change yet.** The present APIs are intentionally explicit, and several required inputs remain unknown or incomplete in the source audit. Wiring guessed values would create a green build with incorrect gameplay.

Split the work into evidence-backed gates:

### W10.72A — Provider input contracts and source trace
- [ ] Trace every `gVoid(int)` call site and derive the requested-animation state inputs from caller context.
- [ ] Trace the exact hero animator tick call site and its cadence relative to the main simulation loop.
- [ ] Complete camera-follow threshold/step behavior and enumerate scripted transition entry points.
- [ ] Trace all reads/writes of spawn-associated `ayInt` before naming or repurposing it.
- [ ] Derive the exact stage geometry/placement inputs for Angkor texture slot 8 from source-controlled layer data.
- [ ] Map the source load-mask and resource lifecycle needed for all visible world/foreground sprite slots.
- [ ] Define immutable provider contracts only after each input has a provenance record.

### W10.72B — Deterministic provider implementations
- [ ] Implement the hero selector input provider from audited state, retaining opaque animation IDs.
- [ ] Implement a camera controller with separate normal-follow and scripted-transition state.
- [ ] Implement stage layout and texture placement from source-derived stage data; do not hardcode unverified coordinates.
- [ ] Implement world/foreground sprite providers with context-scoped resource ownership.
- [ ] Add tests for one-tick ownership, animation reset semantics, camera bounds/thresholds, stage transitions, painter order, and decode-failure atomicity.

### W10.72C — Android host integration
- [ ] Replace the temporary launcher shell only after stage/session ownership is defined.
- [ ] Connect one input state source to the GameSession owner thread.
- [ ] Own scene publisher, texture/sprite resources, and frame scheduler through explicit Activity lifecycle boundaries.
- [ ] Ensure pause/resume cannot double-tick simulation or animation.
- [ ] Verify rendering and touch coordinates on emulator/device using legally usable fixtures.

## 3. Acceptance criteria

W10.72 is complete only when:
1. Every provider input is source-backed or explicitly identified as configurable demo data.
2. Simulation and animation tick ownership is singular and deterministic.
3. Camera-follow and scripted transitions are separate and tested.
4. Stage texture/sprite placement comes from parsed stage data or a documented source-derived manifest.
5. Stage switch, pause, resume, decode failure, and teardown release resources safely.
6. Activity-to-render-to-input integration is exercised by tests and device validation.
7. No claim of retail visual parity is made without original asset/runtime evidence.

## 4. Explicit non-claims

- W10.71 CI success does not establish an integrated Activity gameplay loop.
- A generated debug APK is not evidence that the game is playable.
- The current Angkor texture binding does not prove a complete Angkor scene.
- The current hero selector does not prove the complete hero state-to-animation mapping.
- No source assets or decompiled implementation are copied into the native project by this audit.

## 5. Status

**Readiness audit complete. Runtime provider integration remains blocked on W10.72A source tracing.** The safest next implementation is the first provider whose inputs can be completely tied to audited source behavior, not a speculative all-in-one game loop.
