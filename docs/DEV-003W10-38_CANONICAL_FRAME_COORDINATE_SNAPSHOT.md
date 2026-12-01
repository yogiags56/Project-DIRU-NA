# DEV-003W10.38 — Canonical frame coordinate snapshot

## Status

The immutable coordinate value, controller publication point, timed-gate port binding, and regression tests are committed. CI is required before acceptance. No conversion from PlayerMotionState to legacy short coordinates is claimed.

## Source audit findings

The pinned Diamond Rush source contract distinguishes logical tile coordinates from sub-tile interpolation progress. The ordinary movement contract records a common progress sequence of 18 -> 12 -> 6 -> 0, while the camera anchor uses tile coordinates plus a direction-vector/progress term. `PlayerMotionState` separately models tile position, pending/active direction, and progress. `OrdinaryMovementInterpolation` advances only the ordinary movement clock.

These facts do not establish that the timed-gate `playerX/playerY/currentX/currentY` parameters are interchangeable with tile coordinates or camera pixel coordinates. Their conversion and ownership remain explicit open work.

## Implementation

- Added immutable `DemoFrameCoordinateSnapshot` containing the four legacy signed-short coordinate inputs.
- `DemoInterpreterRuntimeController` now owns the currently published snapshot and clears it on reset.
- `DemoTimedGateRuntimePort.beginFrame()` requires a published snapshot and captures its object identity alongside selected buffer, frame tick, and slot count.
- Port access and frame completion reject a replaced coordinate snapshot as stale.
- `DemoTimedGateBufferExecutor.executeCurrentBufferTick(controller)` consumes the already-published snapshot. The previous overload accepting four shorts remains as a compatibility/session convenience: it publishes one snapshot, then delegates to the canonical overload.
- Every record in a packed buffer receives the same four immutable values and the same frame tick.

## Regression coverage

Added tests for:
1. Refusing canonical execution when no coordinate snapshot has been published.
2. Capturing and reading the four signed-short values.
3. Invalidating a frame when its coordinate snapshot is replaced.
4. Executing from the published snapshot and advancing the canonical tick once.
5. Clearing coordinate state on controller reset.

Existing tests continue to cover stale tick/buffer snapshots, completion publication, failure behavior, and normalized source byte immutability.

## Boundaries

This milestone does not derive pixel/world coordinates from `PlayerMotionState`, does not mutate interpolation, and does not introduce camera coordinates into timed-gate execution. The session owner must supply values in the exact legacy coordinate domain. The older selection-state executor overload remains a compatibility harness.

## Acceptance

Run Core JVM tests, Android storage unit tests, and debug APK assembly on the exact branch head. Inspect failures before marking this milestone passed.

## Next

**W10.39 — Coordinate Provenance and Interpreter Integration Tests.** Trace the exact legacy call sites that supply the four timed-gate coordinate arguments, document units/sign/rounding and when they are sampled, then build a session-owned provider from the correct state. Do not infer the mapping from tile coordinates or camera formulas alone.
