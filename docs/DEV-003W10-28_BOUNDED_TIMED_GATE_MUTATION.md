# DEV-003W10.28 — Bounded timed-gate mutation adapter

## Source baseline

Pinned source: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`. This slice consumes the detached transition plan from W10.27; it does not widen the set of opcodes or infer new gameplay semantics.

## Implementation

Added a package-private logical-record byte-write primitive to `DemoLegacyBufferLayout.RecordSlot` and added `DemoTimedGateMutationAdapter`.

Application is deliberately two-phase:
1. Validate plan opcode against target record.
2. Preflight every write for non-null entry and logical-record bounds.
3. Only after all writes pass, apply bytes in original plan order.

This preserves shared backing-array read semantics while preventing writes from crossing a child-record boundary. It also prevents partial application when a later write is invalid. The adapter is an opt-in utility and is not wired into the production/demo interpreter tick loop.

## Tests

`DemoTimedGateMutationAdapterTest` covers:
- applying opcode-1 sentinel and completion writes to a top-level record;
- applying opcode-6 completion byte inside a packed child without changing sibling bytes;
- rejecting opcode-1 sentinel writes that are visible through shared backing reads but lie outside the target logical child, with no partial mutation;
- rejecting a plan whose opcode differs from the target record.

## Safety boundary

Legacy packed groups expose sibling bytes to reads because they share one backing array. This adapter intentionally does not permit writes to sibling bytes. If future source evidence demonstrates an intentional cross-record write, it requires a separate explicitly modeled mutation route and tests; it must not weaken this default.

## Acceptance

Run core JVM tests and Android debug build on the exact branch head. Do not mark W10.28 accepted until both CI workflows pass.
