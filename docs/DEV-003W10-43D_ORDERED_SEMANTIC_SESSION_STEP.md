# DEV-003W10.43D — Ordered semantic session stepping

## Evidence reviewed

- CI runs #1074, #1075, and #1076 passed after the interpolation expectation correction.
- `DemoExecutionSession` owns selected buffer, packed-group child cursor, and per-record script tick.
- Tick advances after a successful dry-run step and resets when selection advances to the next top-level buffer.
- The runtime controller separately owns frame coordinates, overlay fields, text reveal clock, and completion sidecars.
- Normalized opcode-14/15 records are two-byte records, while their legacy update switch falls through into opcode 12 reads. They cannot be sent through a leaf-isolated semantic pipeline without reproducing packed backing-buffer behavior. This stage intentionally does not add them.

## Changes

- Added `DemoExecutionSession.stepSemantic(pipeline)` for exactly one current opcode-4 or opcode-13 record.
- Uses the session's authoritative current tick and cursor.
- Calls the pipeline before advancing tick/cursor.
- Port exceptions propagate; session cursor and tick remain unchanged on failure.
- Rejects unsupported opcodes and skip-requested state before any side effect.
- Added session tests for successful one-step coordinate publication, port failure rollback of session progression, and unsupported opcode rejection.

## Explicit limitations

- This is an opt-in semantic stepping path, not a replacement for `step()` or the dry-run engine.
- It supports only opcode 4 and opcode 13.
- It does not yet implement a full frame scheduler or mix semantic and dry-run opcodes automatically.
- The coordinate port receives evaluated script coordinates, not camera-adjusted screen coordinates.
- The sprite port receives indices and evaluated coordinates; asset resolution, camera transform, clipping, and drawing remain adapter responsibilities.
- No Android renderer is connected by this change.

## Validation

The new commits trigger Core JVM and Android debug CI. Await those runs before declaring this stage passed.

## Next

1. Verify the session tests and Android build on the new commits.
2. Inspect source-faithful coordinate publication and renderer asset-index mapping.
3. Add a concrete controller adapter only where semantics are proven; keep camera and screen transforms separate.
4. Expand semantic dispatch to further opcodes only after their actual backing-array/fall-through semantics are modeled.
