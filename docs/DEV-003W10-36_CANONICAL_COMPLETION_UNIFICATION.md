# DEV-003W10.36 — Canonical completion unification

## Status

Implementation and focused regression tests are committed. CI is required before this milestone can be marked passed. The timed-gate executor remains disconnected from the live interpreter.

## Canonical owner

`DemoInterpreterRuntimeController` now owns a private immutable list of runtime compatibility layouts aligned to `DemoInterpreterRuntimeState.buffers()`. Layouts are constructed once from normalized top-level record copies. They are not exposed for mutation.

The controller exposes canonical completion operations:
- `isRecordComplete(bufferIndex, slotIndex)`
- `isBufferComplete(bufferIndex)`
- `markRecordComplete(bufferIndex, slotIndex)`

These methods read/write only `RecordState` completion. The legacy `DemoBufferCompletionState` remains separate and is not dual-written.

## Construction-time validation

For each top-level buffer, the controller builds a leaf or packed-group `DemoLegacyBufferLayout` and validates:
- layout slot count equals the canonical runtime tree's slot count;
- each slot's opcode equals its corresponding leaf/child RecordState opcode.

A mismatch fails construction. Packed group physical backing remains private to the controller-owned layout; normalized source records and RecordState normalized bytes remain defensive copies.

## Completion semantics

- A leaf exposes exactly slot 0.
- A packed group exposes ordered child slots.
- Ordinary record completion is true only after the canonical child/leaf is marked complete.
- Group completion is derived from all children.
- Empty group completion is vacuously true.
- Reset clears all canonical child completion through the existing recursive RecordState reset.
- Invalid buffer and slot indices fail closed.

## Tests added

Controller tests now cover:
1. packed-group completion becoming visible through the same canonical completion API;
2. top-level leaf slot-0 mapping and invalid slot rejection;
3. empty group completion and zero slots;
4. reset clearing all packed child completion while preserving layout availability;
5. invalid buffer index rejection.

Existing runtime-state tests continue to prove normalized bytes are defensive copies and completion/reset does not mutate them.

## Scope limits

This is completion unification plus layout/tree alignment validation only. No timed-gate executor adapter is wired, no frame tick ownership changes, no coordinate snapshot is introduced, and no interpreter dispatch behavior is modified. The dry-run/legacy completion sidecar remains in place for existing tests until its consumers are migrated in a separately reviewed change.

## Acceptance

Require Core JVM tests, Android storage unit tests, and debug APK assembly on the exact branch head. If CI fails, fix the failing test or source contract before beginning W10.37.

## Next milestone

**W10.37 — Canonical Timed-Gate Runtime Adapter Design/Implementation**, starting with a package-private read-only runtime layout view and a narrowly scoped completion publication path. Preserve one canonical completion owner and do not expose raw backing arrays.
