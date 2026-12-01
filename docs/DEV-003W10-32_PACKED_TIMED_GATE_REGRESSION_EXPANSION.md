# DEV-003W10.32 — Packed timed-gate traversal regression expansion

## Scope

Expand regression coverage for the opt-in `DemoTimedGateBufferExecutor`. This remains a test-only milestone; it does not widen the supported opcode set or connect the executor to the live interpreter.

## Added cases

1. Three packed siblings with mixed timed opcodes (4, 6, 4) receive the same captured frame tick. Their limits straddle that tick so completion decisions prove no per-record clock increment occurs.
2. A top-level leaf is traversed as a single-record selected buffer.
3. An unsupported first sibling fails closed, leaves the selected-buffer tick unchanged, and does not mutate the following sibling.

## Existing coverage retained

- Strict greater-than boundary at equality and one tick after.
- Unsigned little-endian U32 limit.
- Later sibling failure after an earlier per-record commit.
- Next-buffer tick reset.
- Empty packed group frame advancement.

## Evidence boundaries

Shared backing-array read visibility and physical-container bounds are separately covered by `DemoLegacyBufferLayoutTest.sharedGroupReadCanCrossChildBoundaryButNotContainerBoundary`. Logical write isolation is enforced by `DemoTimedGateMutationAdapter` preflight and its dedicated test suite. These behaviors are not inferred from the new executor tests.

## Acceptance

Run Core JVM tests, Android storage unit tests, and debug APK assembly on the exact branch head. Keep the executor opt-in until the full suite passes and a separate integration review is completed.
