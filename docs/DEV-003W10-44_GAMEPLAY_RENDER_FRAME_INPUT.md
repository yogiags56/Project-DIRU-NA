# DEV-003W10.44 — Immutable gameplay render-frame input contract

## Parent and audit basis

Parent: DEV-003W10.43T — Android gameplay render integration audit.

The audit established that Android viewport, Canvas renderer, bitmap cache session, renderer-neutral animator draw command, and draw-plan composition exist independently. MainActivity is still a status-only shell; there is no gameplay surface or integrated input/simulation/render path.

## Implementation

Added `DemoGameplayRenderFrame` in the platform-independent core demo package.

The frame contract contains:
- a non-negative simulation tick identifying the immutable simulation projection used to build the frame;
- an ordered list of already-resolved `DemoSpriteAnimatorDrawPlan` values in painter order.

The constructor validates the list and every entry, copies the list structure, and exposes it as unmodifiable. Draw plans and their referenced module images/compositions are immutable value objects, so the frame does not expose mutable pixel or plan storage.

An empty frame is valid. Explicit `NONE` draw plans remain in the sequence rather than being silently removed; the renderer already defines their no-op behavior.

## Tests

Added `DemoGameplayRenderFrameTest` for:
- tick retention and painter-order preservation;
- defensive copy of the caller's list;
- unmodifiable exposed plan list;
- valid empty frames;
- negative tick rejection;
- null list and null entry rejection.

## Boundaries

This contract does not:
- capture or advance `GameSession`;
- resolve animator timelines or sprite metadata;
- infer animation/resource identifiers;
- create an Android View, SurfaceView, or render loop;
- apply camera or logical viewport transforms;
- perform stage mutation or collision work.

The producer must build all plans from one coherent published simulation/animation snapshot and supply them in source-backed painter order. This milestone does not claim that such a complete authoritative producer exists.

## Validation

Core JVM tests and Android debug APK assembly must pass on the exact branch head before this milestone is marked validated. Emulator/device rendering and playable status remain separate acceptance gates.

## Next

W10.45 should audit and implement a source-backed adapter from authoritative animator state/resource projection to `DemoSpriteAnimatorDrawCommand`. Do not fabricate animation indices, resource IDs, or draw ordering to make the Android shell appear playable.
