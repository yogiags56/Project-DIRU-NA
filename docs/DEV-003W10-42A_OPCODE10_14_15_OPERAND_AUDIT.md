# DEV-003W10.42A — Operand descriptor expansion: opcodes 10, 14, 15

## Pinned source

Reference: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `src/main/java/c.java`, method `cVoid(byte[], int)`.

### Opcode 10
- Reads one byte at +2 as animation state.
- Falls through to opcode 13.
- The shared opcode-13 path reads signed-short sentinel operands at +8 and +10, and duration at +6.
- The exact semantic side effects also depend on global animation state and `c.aClassi`; descriptor records reads only.

### Opcode 14 and 15
- Both set `bBoolean` according to whether entry opcode is 14.
- Both set completion byte +1.
- Both fall through opcode 12.
- Opcode 12 reads signed-short script coordinates at +2 and +4 and publishes them to `cInt/dInt`.
- It also checks script buffer tick > 5, with early completion behavior.
- Descriptor records the two fixed coordinate reads; tick and state effects remain controller responsibilities.

## Changes

- Added descriptors for opcode 10, 14, and 15.
- Expanded coverage audit expectations to include the new descriptors and dry-run registry entries.
- Did not add opcode 7: it belongs to a separate script-text update method (`aVoid(byte[], int)`), not the `cVoid` interpreter update switch used by these descriptors. Its semantics must be modeled in its correct subsystem, not misclassified as a gameplay update opcode.

## Coverage update

Operand descriptor count: 18.
Dry-run registry coverage: 18.
Dispatch plan count remains 20.
Opcode 7 remains planned in the script text path but has no cVoid operand descriptor.

## Validation

Run Core JVM suite. The audit test asserts exact descriptor and dry-run coverage sets and ensures unsupported families remain explicit. Android storage test dependency rate limits are an external CI condition and should not be treated as source failures.
