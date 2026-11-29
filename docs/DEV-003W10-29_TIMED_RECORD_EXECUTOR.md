# DEV-003W10.29 — Timed record executor

## Purpose

Compose the already audited timed gate evaluator, immutable transition planner, and bounded mutation adapter into one opt-in execution call for a single record.

## Source baseline

Pinned legacy source: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `src/main/java/c.java`, switch cases 1, 4, 6, and 13.

Important semantic correction: opcode 13 does not implement interpolation in this audited path. It resolves sentinel coordinates from the current runtime coordinate pair and then performs the strict tick comparison. This executor does not invent interpolation movement.

## Execution sequence

1. Validate the target slot.
2. Build an immutable ordered transition plan.
3. Preflight and apply every write through the bounded mutation adapter.
4. Return an immutable result containing opcode, tick, limit, completion decision, number of writes, and whether completion byte was written.

The planner preserves source ordering: opcode 1/13 sentinel coordinate resolution occurs before the completion-byte write. Opcodes 4/6 only write completion when the strict gate passes.

## Implementation

Added `DemoTimedGateRecordExecutor`. It executes exactly one caller-selected record. It does not iterate packed groups, schedule ticks, dispatch arbitrary opcodes, or integrate with the global interpreter loop.

## Tests

`DemoTimedGateRecordExecutorTest` covers:
- opcode-1 sentinel resolution and completion in a single call;
- equality boundary for opcode 13, including sentinel resolution while not completing;
- packed sibling record isolation;
- unsupported opcode fail-closed behavior without mutation.

## Acceptance boundary

This slice is opt-in and isolated. CI must pass on the exact branch head before acceptance. It is not yet the production gameplay interpreter and does not claim full demo playback.
