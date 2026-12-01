# DEV-003W10.31 — Timed-gate selected-buffer frame executor

## Purpose

Add an opt-in executor for the audited timed-gate opcode subset that follows the legacy selected-buffer frame clock. This is separate from the one-record dry-run `DemoExecutionSession` and does not replace the default dry-run registry.

## Implementation

Added `DemoTimedGateBufferExecutor`:

- Captures the selected buffer index and current frame tick once.
- Traverses every leaf slot in packed order.
- Supplies the identical frame tick and caller-provided coordinate snapshot to each record.
- Uses `DemoOpcodeTimedGateTransitionPlanner` and `DemoTimedGateMutationAdapter` for each record.
- Advances the selected-buffer tick exactly once, only after all records succeed.
- Returns immutable per-record results and frame-level tick metadata.

The executor supports only opcodes 1, 4, 6, and 13 through the existing audited planner. Unsupported opcodes fail closed.

## Mutation and failure semantics

Mutation is atomic per record, not per entire buffer. Records are planned and applied sequentially so later packed siblings retain the legacy shared-backing read-after-write behavior. If a later record fails, earlier completed record writes remain; the buffer tick does not advance and no successful frame result is returned.

This is intentional and explicit. The implementation does not claim whole-buffer rollback. Retrying a failed frame may revisit earlier idempotent sentinel/completion writes; a future full interpreter must define retry/abort policy at the scheduler boundary.

## Coordinate and opcode boundary

Player and interpolation coordinates are supplied as one caller-owned snapshot for the frame. The executor does not update interpolation state, perform opcode-13 movement, animate opcode 4, implement opcode-6 gameplay behavior, run non-timed opcodes, or integrate dialogue/render/audio systems.

## Tests

`DemoTimedGateBufferExecutorTest` covers:
1. Same frame tick across siblings, including strict equality behavior.
2. Unsigned opcode-6 limit handling.
3. Later unsupported child failure without frame-tick advancement, while documenting earlier per-record commit retention.
4. Tick reset on next-buffer selection.
5. Empty group traversal consuming one frame tick.

## Acceptance

Run Core JVM tests, Android storage unit tests, and Android debug APK assembly on the exact branch head. This milestone is not accepted until all required CI jobs pass.
