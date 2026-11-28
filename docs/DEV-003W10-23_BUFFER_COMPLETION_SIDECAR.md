# DEV-003W10.23 — Buffer completion sidecar

## Scope

Introduce isolated runtime completion state without mutating decoded legacy record bytes. This is a compatibility primitive, not yet a complete interpreter tick or buffer scheduler.

## Source contract

Pinned static audit: `docs/DEV-003W10-11_DEMO_INTERPRETER_TICK_COMPLETION_AUDIT.md`.

- An ordinary record is complete only when its runtime completion byte is exactly 1.
- A packed group is complete only when every child completion byte is 1.
- An empty group is vacuously complete.
- Reset clears every runtime completion byte.
- Completion does not implicitly select the next buffer.
- Skip/abort allow-list and opcode-specific completion transitions remain responsibilities of the future tick executor.

## Implementation

`DemoBufferCompletionState` allocates one private byte per record slot in a `DemoLegacyBufferLayout`.

- `isRecordComplete(index)` tests exact value 1.
- `markRecordComplete(index)` writes 1 to the sidecar only.
- `isBufferComplete()` requires every sidecar entry to equal 1.
- `reset()` clears all sidecar entries.
- Invalid indices fail closed.
- The immutable decoded group/leaf backing bytes are never exposed or modified by this class.

## Tests

`DemoBufferCompletionStateTest` covers:
1. ordinary record completion;
2. all-children group completion;
3. empty-group completion;
4. reset and caller-owned source-byte immutability;
5. invalid-index failure.

## Integration gate

Do not wire this sidecar into `DemoOpcodeDryRunEngine` or a gameplay loop until the next integration slice proves:
- one frame tick increments exactly once after all records in the selected buffer are visited;
- group child execution preserves packed slot order;
- skip/abort behavior follows the audited allow-list;
- opcode 27 and opcode 2 update only their private runtime fields;
- buffer selection remains a separate lifecycle operation;
- reset covers all buffers and interpreter overlay state.

No Android renderer, stage resource loader, audio, or playable gameplay integration is claimed by this milestone.

## Follow-up: buffer selection lifecycle

Added `DemoBufferSelectionState` as a separate orchestration primitive.

- Owns an ordered immutable list of buffer layouts and one completion sidecar per buffer.
- `resetAndSelectFirst()` resets every sidecar, clears the tick counter, and selects buffer zero (or no selection for an empty list).
- `selectNext()` advances exactly one buffer, resets the per-buffer tick counter, and returns null after the final buffer.
- `completeTick()` increments only when a buffer is selected; it does not execute records.
- `currentBuffer()` and `currentCompletionState()` expose only the current selection; `completionStateAt(index)` supports reset/orchestration tests.
- Selection never automatically follows completion. The caller must explicitly request the next buffer.

Regression coverage: `DemoBufferSelectionStateTest` checks reset across all sidecars, one-step selection, tick reset, end-of-sequence behavior, empty sequences, invalid tick use, and null input rejection.

This still does not implement a frame traversal, skip/abort dispatch, timing, or Android/gameplay integration.

## Follow-up: multi-record tick trace executor

Added `DemoBufferTickTraceExecutor` as a deliberately dry-run scheduling slice.

- Requires an explicitly selected buffer.
- Traverses each physical leaf slot in packed order; ordinary buffers naturally contain one slot.
- Uses the existing audited `DemoOpcodeDryRunEngine` and registry for each child.
- Captures immutable per-record traces (slot index, opcode, skip result, reached labels).
- Advances the selected buffer tick exactly once, and only after every child dispatch succeeds.
- If an unsupported opcode or handler fails mid-traversal, the tick counter is not advanced.
- Does not mark record completion, mutate stage/dialogue state, run time gates, or select the next buffer.

Regression coverage in `DemoBufferTickTraceExecutorTest` includes ordered group traversal, ordinary leaf traversal, skip allow-list behavior, partial traversal failure atomicity, empty groups, and no-selection rejection.

This milestone validates scheduling and trace order only. It is not yet the source-faithful gameplay tick executor: opcode side effects and completion transitions still need explicit runtime adapters and tests.

## Follow-up: skip/abort completion semantics

The tick trace executor now applies the audited legacy skip rule to the private completion sidecar.

- Skip allow-list remains exactly opcodes 5, 9, 10, 25, and 26.
- A non-allow-listed opcode is skipped by the dispatch plan and its corresponding runtime completion sidecar entry is marked complete immediately.
- Allow-listed opcodes continue through their normal ordered dry-run dispatch and are not marked complete by the skip shortcut.
- Decoded wire bytes and packed group backing arrays remain unchanged.
- The selected buffer tick still advances once only after the complete record traversal succeeds.

Regression coverage asserts that opcode 4 is completed by skip mode while opcodes 5 and 9 remain active, and that the group is therefore not yet complete.

This remains a dispatch/sidecar compatibility slice. Allow-listed opcode gameplay effects and their normal completion transitions are not implemented here.

## Follow-up: transactional tick completion publication

The tick trace executor now stages skipped slot indexes locally during traversal. It publishes those completion bits to the selected buffer's runtime sidecar only after every record has completed dry-run dispatch successfully, immediately before the single tick increment.

This prevents a malformed or unsupported later child from leaving earlier skipped records partially completed. The decoded backing bytes remain immutable. A regression test covers a skipped first child followed by an unsupported child and asserts both completion bits and the tick counter remain unchanged.

CI note: workflow #888 failed only in Android storage dependency resolution because Maven Central returned HTTP 429 for Robolectric's `nativeruntime-dist-compat:1.0.16`. Workflow #889 subsequently passed core JVM tests, Android storage tests, debug APK assembly, and artifact upload on the same source head before this transactional follow-up. The new source/test commits require their own CI result.
