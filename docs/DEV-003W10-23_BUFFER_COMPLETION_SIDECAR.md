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
