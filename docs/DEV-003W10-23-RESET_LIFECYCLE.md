# DEV-003W10.23 — Reset lifecycle regression slice

## Scope

This slice strengthens regression coverage for reset semantics already represented by the runtime state containers. It does not add a gameplay executor or claim full legacy reset equivalence.

## Audited reset contract

Based on `docs/DEV-003W10-11_DEMO_INTERPRETER_TICK_COMPLETION_AUDIT.md` and pinned decompiled source revision `215c71d04057d66a1b08419b1a4b1043ae3e0881`:

- Reset visits all buffers, including buffers that are not currently selected.
- Ordinary completion state is cleared.
- Group child runtime state is cleared recursively.
- Opcode 27 reveal/scroll state and opcode 2 dialogue scroll/position state are reset.
- Interpreter tick and skip state are reset.
- Selection returns to the first buffer, or no selection for an empty script.
- Runtime state is kept separate from immutable normalized record bytes.

## Regression addition

`DemoInterpreterRuntimeStateTest.resetClearsNestedChildRuntimeFieldsWithoutChangingNormalizedBytes` now checks:

1. Both children of a group receive completion, reveal-counter, and scroll-position mutations.
2. Reset clears the parent-derived completion state and each child's mutable fields.
3. Skip flag and tick return to their reset values.
4. Normalized bytes for both children remain byte-for-byte unchanged.

The fixture uses the same compact two-child group encoding already exercised by the existing group completion test.

## Validation boundary

This is a focused JVM regression addition. CI must pass on the resulting commit before this slice is considered validated. It does not yet test wall-clock baseline reset for the one-second text reveal gate because that clock is not part of `DemoInterpreterRuntimeState`; it must be implemented and tested in a separate time-gate component.

## Next gate

Before claiming complete reset compatibility, add an explicit runtime aggregate that owns buffer completion sidecars, selection/tick state, interpreter overlay state, skip state, and the text-reveal time baseline. Its reset operation must reset every owned component atomically and preserve immutable decoded source bytes.
