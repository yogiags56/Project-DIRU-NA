# DEV-003W10.33 — Timed-gate failure boundary and retry semantics

## Scope

Define observable failure semantics for the opt-in selected-buffer timed-gate executor. This milestone does not add whole-buffer rollback and does not connect the executor to the live interpreter.

## Failure contract

`DemoTimedGateBufferExecutor.ExecutionException` reports:

- selected buffer index;
- captured frame tick;
- failed packed slot index;
- number of preceding records whose per-record mutations committed;
- original runtime failure as the cause.

The failing record is not counted as committed. The selected-buffer tick is not advanced. The executor returns no successful `TickResult`.

## Commit and retry behavior

Each record continues to use the existing mutation adapter's preflight-before-write guarantee. A later failure does not roll back earlier record commits. A retry at the same frame tick re-traverses earlier records; current timed-gate sentinel/completion writes are idempotent for the covered cases. The failure remains deterministic until the malformed/unsupported record or caller state is corrected.

No general exactly-once guarantee is made for future handlers with non-idempotent side effects. Such handlers require an explicit scheduler-level abort/recovery policy before integration.

## Tests

Added regression cases verify:
1. Exact buffer/tick/failed-slot/committed-count metadata and original cause retention.
2. A repeated failed attempt keeps the same frame tick and does not duplicate/change the already-committed completion byte.

Existing per-record bounds and sibling isolation tests remain authoritative for byte mutation safety.

## Non-goals

No buffer-wide transaction, byte-array clone-and-swap, sidecar completion update, automatic retry, unsupported-opcode fallback, or live interpreter integration is introduced.
