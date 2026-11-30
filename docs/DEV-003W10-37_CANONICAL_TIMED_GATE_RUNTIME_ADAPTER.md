# DEV-003W10.37 — Canonical timed-gate runtime adapter

## Status

The first canonical adapter implementation and focused tests are committed. CI must pass before this milestone is accepted.

## Implementation

- `DemoTimedGateRuntimePort` is package-private and delegates selected-buffer, frame-tick, layout-slot, completion, and frame-advance operations to `DemoInterpreterRuntimeController`.
- The port captures a frame snapshot (buffer index, tick, slot count) and rejects stale snapshots before reads, completion publication, or frame completion.
- The controller exposes package-private access to its owned compatibility record slots and a guarded `completeFrame(expectedBuffer, expectedTick)`.
- `DemoTimedGateBufferExecutor` now has an overload accepting `DemoInterpreterRuntimeController`. It plans/applies each record in order, publishes completion into canonical `RecordState` only after the per-record mutation succeeds, and advances the canonical tick exactly once after full traversal.
- The existing `DemoBufferSelectionState` overload remains unchanged as a compatibility test harness; it is not used by the canonical overload.

## Failure behavior

A failed record produces the existing structured `ExecutionException`, leaves canonical frame tick unchanged, and does not publish completion for the failing record. Earlier record commits remain; no whole-buffer rollback or automatic retry is claimed.

A stale frame/buffer guard rejects frame completion if selected buffer or tick changes after capture.

## Tests

`DemoTimedGateRuntimePortTest` covers:
1. Successful opcode-4 execution advances the controller-owned tick and publishes completion through canonical queries.
2. Unsupported opcode failure leaves tick and completion unchanged.
3. Stale frame snapshots cannot advance the canonical tick.
4. Mutating the owned compatibility layout leaves normalized source bytes unchanged.

## Scope limits

This remains an opt-in timed-gate subset executor, not the full legacy interpreter dispatcher. Coordinate values are caller-supplied; this milestone does not yet define authoritative player/interpolation coordinate ownership. Existing legacy/sidecar execution remains for compatibility tests and has not been removed.

## Acceptance

Require all GitHub Actions workflows on the exact branch head, including Core JVM tests, Android unit tests, and debug APK assembly. Resolve failures before claiming the milestone passed.

## Next

**W10.38 — Canonical Frame Tick and Coordinate Snapshot Integration.** Add one immutable per-frame coordinate snapshot sourced by the runtime owner and ensure selection/reset/tick advancement all use the same controller lifecycle.
