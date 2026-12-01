# DEV-003W10.27 — Timed opcode transition write plan

## Source baseline

Pinned source: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `src/main/java/c.java`, update switch labels 1, 4, 6, and 13 (source lines 506–544 in this revision).

## Exact source order

The source performs sentinel coordinate resolution before the strict completion check:

- Opcode 1: if signed-short +8 is 10000, write player X there; if +10 is 10000, write player Y there; then if `tick > signedShort(+6)`, write completion byte +1 = 1 and return.
- Opcode 13: same order, but sentinel values resolve from current interpolation X/Y fields; then compare `tick > signedShort(+6)`.
- Opcode 4: if `tick > signedShort(+14)`, write completion byte +1 = 1.
- Opcode 6: if `tick > unsignedU32(+2)`, write completion byte +1 = 1.

The two-byte coordinate writes are little-endian, matching the source helper `aVoid(byte[], int, short)`.

## Implementation

Added `DemoOpcodeTimedGateTransitionPlanner`. It delegates gate decisions to the existing pure evaluator and returns an immutable, ordered list of byte writes. It does not mutate the source record or shared backing bytes. For opcode 1/13, sentinel writes are emitted before the completion-byte write, preserving source ordering. Opcodes 4/6 only emit the completion-byte write when the strict gate passes.

## Tests

`DemoOpcodeTimedGateTransitionPlannerTest` covers:
- opcode-1 sentinel writes and write ordering before completion;
- opcode-13 current-interpolation sentinel source and equality boundary;
- opcode-4/6 completion gate plans;
- no writes for non-sentinel coordinates;
- immutable plans and source-byte immutability.

## Acceptance boundary

This is a detached write plan, not a live interpreter mutation. It does not update the legacy shared backing array, execute opcode-13 interpolation, update sprite animation, or implement the interpreter's complete switch/fall-through dispatcher. CI must pass on the exact head before acceptance.
