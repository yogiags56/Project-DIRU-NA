# DEV-003W10.26 — Timed opcode gate evaluator

## Source baseline

Pinned legacy source: `kubikaugustyn/DiamondRushSource` revision `215c71d04057d66a1b08419b1a4b1043ae3e0881`, especially `src/main/java/c.java` update switch around labels 11–13 and 1/4/6.

## Audited semantics

This slice models only the time-limit comparison and coordinate sentinel resolution for entry opcodes 1, 4, 6, and 13. The source uses a strict `tick > limit` comparison; equality does not complete the record.

- Opcode 1: signed-short limit at +6; signed-short x/y at +8/+10. A coordinate equal to 10000 resolves from current player x/y.
- Opcode 4: signed-short limit at +14.
- Opcode 6: unsigned little-endian u32 limit at +2.
- Opcode 13: signed-short limit at +6; signed-short x/y at +8/+10. A coordinate equal to 10000 resolves from the current interpolation x/y state.

When the comparison succeeds, the legacy routine sets the record completion byte and returns from that update path. This evaluator reports the decision but does not mutate completion bytes or normalized source records.

## Implementation

Added `DemoOpcodeTimedGateEvaluator` as a pure-Java opt-in evaluator. It requires the existing operand descriptor and `DemoOperandAccessReader`, preserving signed-short and unsigned-u32 interpretations. Unsupported opcodes and negative ticks fail closed.

Added explicit opcode-13 operand descriptor for standalone entry (the earlier table only represented opcode 13 as a fall-through label from opcode 11).

## Tests

`DemoOpcodeTimedGateEvaluatorTest` covers:
1. Opcode-1 signed-short gate and player-coordinate sentinel resolution.
2. Opcode-13 strict boundary and interpolation-coordinate sentinel resolution.
3. Opcode-4 limit at offset +14.
4. Opcode-6 unsigned u32 limit.
5. Unsupported opcode and negative tick rejection.
6. Input record bytes remain unchanged.

## Acceptance boundary

This does not implement opcode-1 or opcode-13 interpolation movement, opcode-4 sprite animation, opcode-6 gameplay behavior, record completion mutation, or the full interpreter tick loop. It only isolates the audited gate and sentinel rules. CI must pass on the exact branch head before this slice is accepted.
