# DEV-003W10.40 — Opcode 13 script interpolation evaluator

## Status

A pure source-faithful evaluator and JVM regression suite are implemented. This is an isolated semantic component, not yet connected to the live interpreter/session or renderer.

## Pinned source evidence

Audit input: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `src/main/java/c.java`.

The packed-buffer processing method resets `bInt = 0` when it selects a new script buffer, processes each top-level/packed child, and increments `bInt` once after the buffer update. The opcode-13 interpolation branch reads:
- +2 start X (u16 little-endian narrowed to signed short)
- +4 start Y (same)
- +6 duration (same)
- +8 target X (same)
- +10 target Y (same)

It clamps only the upper bound: `if (bInt > duration) bInt = duration`. It then calculates each axis with Java integer arithmetic:
`(start * effectiveTick + target * (duration - effectiveTick)) / duration`,
and narrows the result to signed short. Negative tick is not clamped by the legacy branch. Duration zero produces Java integer divide-by-zero. The native evaluator preserves these behaviors instead of silently inventing a fallback.

This interpolation is the script controller's `cInt/dInt) coordinate producer, which is the provenance source used by opcode-13 timed-gate sentinels. It is distinct from camera-follow offsets (`i.cInt/dInt`) used by opcode 1.

## Implementation

- Added `DemoOpcode13InterpolationEvaluator` as a pure function over a decoded opcode-13 record and supplied script-frame tick.
- Added tests for start/midpoint/end interpolation, upper clamp, negative signed coordinates, Java truncation toward zero, zero-duration arithmetic failure, and opcode validation.
- Does not mutate record bytes or controller state.
- Does not assume camera coordinates, tile coordinates, or ordinary movement progress are interchangeable with script interpolation.

## Integration boundary

The caller must still provide the authoritative per-buffer script frame tick at the correct point in the simulation update. The next integration step must also preserve source order: script buffer selection/reset, child processing, script tick increment, and publishing the resulting `cInt/dInt` for opcode-1/opcode-13 consumers. Do not wire this to the gameplay `GameSession.simulationTick` without proving they share the same cadence.

## Acceptance

Run Core JVM tests and the Android storage/debug build workflow. Inspect environmental Maven dependency-fetch failures separately from source/test failures. Then add a controller-owned integration test proving the source buffer tick is reset and advanced exactly once per legacy buffer update, and that the resolved coordinate snapshot is published only after the interpolation producer has run.
