# DEV-003W10.43A — Immutable semantic commands for opcodes 4 and 13

## Objective

Create an explicit boundary between pure source-faithful opcode evaluation and future runtime side effects. This is not yet a live interpreter executor.

## Added types

- `DemoOpcodeSemanticCommand`: immutable typed intent with kind, source opcode, effective script tick, duration, coordinates, and optional sprite/frame identifiers.
- `DemoOpcodeSemanticCommandAdapter`: converts opcode 13 evaluator results into `SCRIPT_COORDINATE_UPDATE`, and opcode 4 evaluator results into `SPRITE_FRAME_DRAW`.
- `DemoOpcodeSemanticCommandAdapterTest`: verifies command kind and fields, evaluator integration, source record immutability, null rejection, and fail-closed behavior for unsupported opcodes.

## Safety boundary

The adapter:
- does not mutate script controller state;
- does not mutate stage or gameplay session;
- does not call renderer or resolve sprite assets;
- does not advance script ticks;
- does not consume or rewrite packed record buffers.

Callers must supply the authoritative script-buffer tick. The runtime integration must establish exact source update order before applying coordinate updates or draw commands.

## Validation

CI workflows #1051 and #1052 passed for the prior descriptor expansion. New semantic-command changes are committed and awaiting their own CI. Do not claim their tests pass until the new workflow reports success.

## Next

1. Inspect the runtime controller/session tick ownership and prove the correct source-buffer tick is available.
2. Add a narrow runtime port interface for coordinate publication and sprite-frame drawing.
3. Add a command applier with explicit side-effect ordering and tests using fake ports.
4. Integrate only after proving source update cadence; do not substitute gameplay simulation tick for script-buffer tick.

## CI correction note

Runs #1057–#1059 exposed a test compilation error: the adapter immutability test called a nonexistent `DemoLegacyBufferLayout.copyBytes()` API. The production layout intentionally exposes bounded reads rather than a raw byte-array copy. The test now snapshots the five relevant opcode-13 operands using `RecordSlot.readBackingU16`, invokes the adapter, and verifies those operands are unchanged. This keeps the production API narrow and tests the actual immutability contract.
