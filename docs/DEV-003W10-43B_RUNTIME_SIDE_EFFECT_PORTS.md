# DEV-003W10.43B — Runtime side-effect ports and command applier

## Purpose

Introduce an explicit, testable boundary between pure semantic command creation and runtime side effects. This is a core integration seam, not yet a concrete Android renderer or a complete gameplay interpreter.

## Added

- `DemoOpcodeRuntimePorts`
  - `CoordinatePort`: publishes script coordinates with source opcode and script tick.
  - `SpriteFramePort`: submits sprite/frame draw operands with source opcode and script tick.
- `DemoOpcodeSemanticCommandApplier`
  - Applies coordinate commands only to the coordinate port.
  - Applies sprite draw commands only to the sprite-frame port.
  - Requires both ports at construction and rejects null commands before side effects.
- `DemoOpcodeSemanticCommandApplierTest`
  - Verifies routing, operand preservation, caller-provided order, required ports, and null-command fail-closed behavior.

## CI correction

The first semantic adapter test attempted to call a nonexistent `DemoLegacyBufferLayout.copyBytes()`. The layout intentionally exposes bounded record reads instead of raw storage. The test was corrected to snapshot relevant u16 operands through `RecordSlot.readBackingU16` and compare them after adapter execution. The production buffer API was not widened.

## Boundaries and remaining work

- Ports are interfaces only. No Android Canvas, sprite bank, or live controller is wired here.
- Caller order is preserved; the applier does not reorder or batch commands.
- Tick values come from the command and are not advanced by the applier.
- No implicit coordinate transform, camera offset, asset lookup, or frame clamping is introduced.
- Integration must prove source update order and sprite-bank indexing before wiring concrete implementations.

## Next

1. Validate the corrected adapter and new applier through Core JVM CI.
2. Add a controller-backed coordinate port only after verifying coordinate ownership and update cadence.
3. Add a renderer-facing sprite port only after validating sprite array/frame semantics against the pinned source.
4. Integrate the ports into a frame executor with explicit per-frame snapshot and stale-frame rejection.
