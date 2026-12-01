# DEV-003W10.24 — Runtime state aggregation

## Goal

Introduce one orchestration owner for interpreter lifecycle state without coupling the state model to opcode execution, Android, stage mutation, or rendering.

## Implementation

Added `DemoInterpreterRuntimeController`:

- Owns a `DemoInterpreterRuntimeState` for immutable normalized records plus mutable record lifecycle fields.
- Owns interpreter-local overlay fields: enabled flag, x/y position, sprite/frame, control icon, and line-boundary count.
- Owns an explicit text-reveal time baseline.
- Coordinates full reset across runtime state and overlay state.
- Exposes the separate one-second reveal interval as deterministic caller-supplied time operations.
- Delegates tick advancement, skip flag, and buffer selection to the runtime state.
- Rejects negative timestamps and does not consume a reveal interval when the supplied clock moves backwards.

## Clock separation

The legacy audit distinguishes per-frame tick execution from a one-second text/line reveal update. The controller therefore keeps the reveal clock independent from the frame counter. It does not perform reveal work; it only reports and consumes elapsed intervals. The caller remains responsible for invoking a future reveal adapter.

## Tests

`DemoInterpreterRuntimeControllerTest` covers:
1. Reset of record completion, tick, selection, skip flag, overlay fields, and time baseline.
2. Exact one-second boundary behavior and interval consumption.
3. Backwards-clock behavior.
4. Independence of frame ticks and reveal clock.
5. Negative timestamp rejection.

## Scope boundary

This is a lifecycle aggregate, not a complete source-faithful interpreter. It does not implement opcode effects, stage/game callbacks, dialogue reveal content, rendering, or Android integration. The legacy audit still requires callback and operand tracing before those adapters are designed.

CI must pass on the resulting commits before this milestone is considered validated.
