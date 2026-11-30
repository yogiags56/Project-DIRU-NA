# DEV-003W10.39 — Coordinate provenance and integration test gate

## Current source evidence

The canonical timed-gate executor has four legacy short inputs: playerX, playerY, currentX, currentY. Existing movement code separately models tile position and ordinary movement interpolation progress (18, 12, 6, 0). The camera anchor calculation is a separate projection. These names alone do not prove units or equivalence.

## Required provenance trace

Before binding `PlayerMotionState` into the timed-gate provider, locate and record the original legacy call site that invokes the timed-gate evaluation and answer:

1. Exact source file, method, and call expression for each of the four values.
2. Coordinate domain and units (tile, sub-tile, pixel, or fixed-point).
3. Signedness, narrowing/casting, overflow and rounding behavior.
4. Whether `playerX/playerY` are logical tile coordinates, current interpolated coordinates, or another player anchor.
5. Whether `currentX/currentY` are gate-local coordinates, camera-relative coordinates, or another current object position.
6. Sampling order relative to movement update, interpolation step, camera update, and frame tick.
7. Whether all records in a packed group observe the same sampled values.

## Acceptance tests

- Source-level provenance fixture or documented exact call-site trace.
- Conversion tests covering positive, negative, boundary, and interpolation-step values.
- Same-frame packed-child consistency.
- Snapshot invalidation after movement update, buffer change, and reset.
- No normalized source byte mutation.
- No coordinate reads from mutable movement state after frame capture.

## Current CI correction

W10.38 CI exposed a stale-frame test fixture that called `beginFrame()` without publishing the now-required coordinate snapshot. The production guard behaved as designed. The test has been corrected to publish coordinates before capturing the frame. Commit: `288434f9cdc41af788684da9bca6449bb30066be`.

## Scope

Do not guess the four-parameter mapping from the PlayerMotionState names or camera projection. W10.39 remains an audit and integration-test gate until original legacy provenance is demonstrated. Do not change opcode behavior to make tests pass.
