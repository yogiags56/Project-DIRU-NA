# DEV-003W10.35 — Canonical runtime port design

## Decision

**Design-only milestone. No production wiring changes.**

The canonical owner remains `DemoInterpreterRuntimeController` and its contained `DemoInterpreterRuntimeState`. Do not introduce another selected-buffer index or frame tick. `DemoBufferSelectionState` remains a standalone compatibility/test harness until migration is complete; it must not be synchronized with the controller.

The runtime controller/state owns:
- selected top-level buffer index;
- per-buffer frame tick (the existing `tick` resets on selection);
- record completion values;
- reveal counters and scroll positions;
- skip-requested state;
- overlay state and independent text-reveal baseline.

## Source-backed object mapping

`DemoScriptNormalizer.NormalizedScript` stores defensive copies of normalized top-level records. A top-level opcode-0 group contains a length table and packed child payload. `DemoInterpreterRuntimeState.RecordState` currently reparses that normalized representation into a recursive logical tree and copies each child into an independent byte array.

Separately, `DemoLegacyBufferLayout` reparses a normalized top-level record into a legacy physical layout. For groups it retains one shared packed backing array so sibling reads can cross a logical child boundary while writes remain constrained to the owning child.

These representations must not be joined by copying mutable bytes into `RecordState` or by exposing its normalized byte array. The normalized bytes stay immutable. The physical compatibility backing is an explicitly owned runtime view created from the same normalized top-level record, and runtime completion is stored separately.

## Proposed narrow contracts

The following are design signatures, not yet committed production interfaces:

```java
interface RuntimeFramePort {
    int selectedBufferIndex();
    int frameTick();
    int bufferCount();
    int recordCount(int bufferIndex);
    void completeFrame(int expectedBufferIndex, int expectedFrameTick);
}

interface RuntimeCompletionPort {
    boolean isRecordComplete(int bufferIndex, int slotIndex);
    boolean isBufferComplete(int bufferIndex);
    void markRecordComplete(int bufferIndex, int slotIndex);
    void resetAllCompletion();
}

interface TimedGateRecordPort {
    int opcode();
    int readBackingU8(int relativeOffset);
    int readBackingU16(int relativeOffset);
    long readBackingU32(int relativeOffset);
    boolean isWithinLogicalRecord(int relativeOffset, int width);
    void writeLogicalU8(int relativeOffset, int value);
}

interface TimedGateRuntimePort
        extends RuntimeFramePort, RuntimeCompletionPort {
    TimedGateRecordPort record(int bufferIndex, int slotIndex);
}
```

The actual Java API may use concrete nested types instead of public interfaces if that reduces exposure. The essential constraint is one owner and one mutation path, not the exact type names.

## Canonical completion semantics

Completion belongs to `DemoInterpreterRuntimeState.RecordState` (or an equivalent private byte-valued state owned there), not to `DemoBufferCompletionState` and not to mutable normalized bytes.

Preserve the legacy rule exactly:
- ordinary record is complete only when its runtime completion byte/value is exactly 1;
- a group is complete iff all children are complete;
- an empty group is vacuously complete;
- reset clears every record, including children, to 0.

Current `RecordState.completed` is boolean. Before changing it to byte-valued state, verify whether any source path can write values other than 0 or 1. If not, boolean can remain canonical and the port may expose only mark-complete/query operations. Do not silently accept arbitrary nonzero values as complete.

The old `DemoBufferCompletionState` must remain test-only/legacy until all callers are migrated. Do not dual-write it.

## Physical layout ownership

Add one private runtime-layout list aligned by top-level index with `runtimeState.buffers()`. Construct each `DemoLegacyBufferLayout` from `script.copyRecord(i)` once in the controller/runtime aggregate. The layout owns a mutable compatibility copy; normalized source records remain unchanged.

For each top-level buffer:
- top-level leaf maps to one slot;
- opcode-0 group maps to ordered packed child slots;
- slot index maps to the corresponding child `RecordState` for completion;
- operand reads retain shared physical backing semantics;
- mutation writes are preflighted against logical record bounds.

Validate at construction that layout slot count and opcode order match the runtime RecordState tree. Fail closed on any mismatch. Do not infer correspondence solely from child count.

## Frame/tick protocol

1. The controller captures selected buffer index and frame tick once.
2. The controller captures one immutable coordinate snapshot from authoritative player/interpolation owners.
3. All packed children receive that same captured tick and coordinate snapshot.
4. Record transitions are planned and applied in packed order against the same owned runtime layout.
5. Completion is published to the canonical runtime state through the port.
6. Only after every record succeeds does the canonical controller advance the frame tick exactly once, verifying the expected buffer/tick to detect stale execution.
7. If a later record fails, preserve already committed per-record mutations, do not advance the tick, return no successful frame result, and report the committed prefix. No automatic retry is performed.

A failure after a committed prefix is not a whole-buffer transaction. Future opcodes with non-idempotent effects need their own recovery contract before they can use this executor.

## Lifecycle protocol

- reset: clear canonical completion, reveal/scroll state, skip state, overlay state, select first buffer, reset tick, reset independent text-reveal baseline;
- select-next: change canonical selected index and reset canonical frame tick; do not mirror state into a second selector;
- frame traversal: execute/trace current buffer and advance frame tick once on success;
- completion query: use canonical RecordState completion only;
- text reveal: keep its 1000 ms clock independent from frame tick;
- render: remain a separate traversal and must not mutate the frame tick.

## Migration sequence

1. Add construction-time layout/tree alignment checks and tests.
2. Add package-private canonical runtime port backed by controller/state and owned layouts.
3. Add a timed-gate executor overload that consumes the canonical port, retaining the old selection-based executor only for compatibility tests.
4. Add completion publication tests proving executor writes are visible through RecordState and group queries.
5. Add stale frame/buffer guard tests for `completeFrame(expectedBuffer, expectedTick)`.
6. Migrate trace execution only after dry-run semantics and skip completion are proven equivalent.
7. Deprecate/remove the old selector and completion sidecar only after all references and tests are migrated.

## Acceptance tests

- Controller is the sole owner of selected index and frame tick.
- No second selector or tick counter is created by the runtime port.
- Layout and RecordState top-level/child order, count, and opcode match at construction.
- NormalizedScript and RecordState normalized byte copies remain unchanged after timed-gate writes.
- Timed-gate completion is visible through ordinary record and group completion queries.
- Empty group completion remains true; reset clears all children.
- Sibling physical reads retain legacy shared-array behavior; writes cannot cross logical child boundaries.
- All siblings share one immutable coordinate/tick snapshot.
- A stale expected buffer/tick cannot advance the frame clock.
- Failed traversal preserves committed prefix, leaves tick unchanged, and reports exact failure metadata.
- Text reveal clock remains independent.
- Existing dry-run registry and default runtime behavior remain unchanged until explicit migration.

## Non-goals

This milestone does not implement the port, change runtime state, connect timed-gate execution to the controller, change opcode semantics, implement interpolation movement/animation, or claim full interpreter/gameplay parity.

## Next milestone

**W10.36 — Canonical Completion Unification.** Implement only the completion-state alignment and layout/tree validation first. Keep frame/tick integration for a later milestone after the completion tests pass.
