# DEV-003W10.30 — Timed gate tick ownership and buffer traversal contract

## Status

Audit/contract only. No production interpreter wiring is introduced by this document.

## Evidence baseline

- Pinned legacy source: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`.
- `DEV-003W10-11_DEMO_INTERPRETER_TICK_COMPLETION_AUDIT.md`: legacy per-frame `bVoid()` traverses the current buffer (including every child of a packed group) and increments the frame tick once after that traversal.
- `DEV-003W10-14_INTERPRETER_RUNTIME_STATE.md`: tick and selected-buffer lifecycle are distinct; selecting the next buffer resets the tick.
- `DEV-003W10-20_INTERPRETER_LIFECYCLE.md`: `DemoExecutionSession.step()` is a one-record dry-run cursor API and advances its session tick after each successful step.
- `DEV-003W10-26` through `W10-29`: timed gate evaluation, transition planning, bounded mutation, and one-record execution accept an explicit caller-supplied tick.

## Finding: two different traversal clocks currently coexist

The repository intentionally contains two different execution abstractions:

1. `DemoExecutionSession` steps one record at a time. Its cursor and tick advance together for each successful record.
2. `DemoBufferTickTraceExecutor` traverses every record in the selected buffer using one frame traversal, then advances the tick exactly once after the complete traversal succeeds.

The legacy source audit describes the second behavior for the per-frame interpreter update. Therefore the session's per-record tick is useful for incremental dry-run inspection, but it must not be treated as the authoritative frame clock when timed opcode effects are integrated.

## Timed-gate consequence

`DemoTimedGateRecordExecutor` is correct only when its caller supplies the tick belonging to the active legacy frame. For one selected-buffer frame:

- every record/child evaluated during that traversal receives the same frame tick;
- record order remains the normalized top-level/packed-child order;
- the selected-buffer frame tick advances once after successful completion of the traversal;
- selecting the next top-level buffer follows the existing reset-to-zero rule;
- the one-second text/line reveal clock remains separate and must not be substituted for the frame tick.

Do not call the timed record executor from `DemoExecutionSession.step()` while relying on that session's per-record tick. Doing so would shift strict `tick > limit` boundaries for later siblings in the same packed group.

## Mutation and failure boundary

The current timed record executor applies one record's complete preflighted write plan at a time. The adapter prevents partial writes within that record and prevents writes crossing its logical record boundary. It does not provide whole-buffer transactional rollback.

A future buffer-level semantic executor must explicitly choose and test its failure behavior before it is connected to a live interpreter. It must not silently claim whole-buffer atomicity, and it must not weaken the current per-record bounds checks. Any cross-record read behavior must continue to follow the physical shared backing layout where the source requires it.

## Required tests before timed-gate buffer integration

1. A packed group with multiple timed records receives one identical frame tick for every child.
2. Strict equality (`tick == limit`) remains incomplete for every child; the next frame (`tick > limit`) completes only the eligible records.
3. The frame tick increments once after the full selected-buffer traversal, not once per child.
4. A subsequent selected buffer starts at tick zero according to the runtime lifecycle contract.
5. An unsupported/malformed later child does not advance the frame tick or falsely report a completed traversal.
6. Per-record write preflight still prevents sibling-byte mutation, including sentinel writes exposed by shared backing reads.
7. Dry-run session stepping remains unchanged and is clearly distinguished from source-faithful frame execution.
8. The one-second reveal clock remains independent from the frame tick.

## Explicit non-goals

This audit does not implement opcode-13 interpolation, opcode-4 animation, opcode-6 gameplay behavior, dialogue reveal, the full legacy switch, rendering, audio, or retail-stage integration. It does not replace the dry-run registry or claim playable demo parity.

## Next implementation gate

Create a separate opt-in selected-buffer timed-gate executor only after the tests above define frame ownership and failure semantics. Keep it separate from `DemoExecutionSession` and from the dry-run default registry. Run core JVM tests, Android storage tests, and debug APK assembly on the exact branch head before acceptance.
