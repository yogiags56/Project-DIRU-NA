# DEV-003W10.47 — Animator-to-render-plan integration

## Purpose

Prove the deterministic core path from animator timeline state to the existing renderer-neutral sprite composition plan without adding Android dependencies or inventing production assets.

## Integrated path

Synthetic, legally authored metadata and one synthetic 1x1 ARGB module image exercise:

1. `DemoSpriteAnimatorTimeline` initial state.
2. `DemoSpriteAnimatorDrawCommandBuilder` source-compatible draw routing and world-position accumulation.
3. `DemoSpriteAnimatorDrawPlan.resolve` animation-frame descriptor resolution.
4. `DemoSpriteFrameCompositor` module placement and image binding.

The test verifies animation-frame selection, world coordinates, resolved frame index, layer count, module identity, layer position, and retained pixel value.

A second test verifies that a referenced but unavailable decoded module fails closed during plan resolution.

## Scope boundary

This is a synthetic core integration test, not a real demo archive fixture, Android Canvas test, gameplay scene, or playable build. It does not establish resource-slot identities or prove animation selection for actual hero/enemy states.

## Validation

Run Core JVM tests and Android debug APK assembly on the exact branch head. Do not claim device rendering or playable status from this test alone.
