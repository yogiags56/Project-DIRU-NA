# DEV-003W10.43E — Controller coordinate publication adapter

## Prior validation

The ordered session stepping implementation passed both required CI workflows:
- #1080 — Core JVM tests and Android debug build: success.
- #1081 — Core JVM tests and Android debug build: success.

## Added

- `DemoInterpreterControllerCoordinatePort`: implements the opcode coordinate port and publishes opcode-13 interpolation values to `DemoInterpreterRuntimeController.updateFrameCoordinates`.
- `DemoInterpreterControllerCoordinatePortTest`: verifies default camera offsets, preservation of existing camera offsets, rejection of wrong opcodes, rejection of negative ticks, and null dependency handling.

## Coordinate semantics

- Script interpolation X/Y are published separately from camera offset X/Y.
- Existing camera offsets are preserved; absent frame state uses zero offsets.
- No world-to-screen conversion, camera-follow calculation, sprite placement, or Android rendering occurs here.
- Opcode 4 is not accepted by this coordinate port.

## Validation status

The new implementation and tests are committed. Their CI is pending and must pass before this stage is marked validated.

## Next

1. Confirm CI for W10.43E.
2. Inspect the actual sprite archive payload format and renderer coordinate contract.
3. Add a bounded sprite-frame resolver only after the archive's internal image/frame layout is established.
4. Keep asset IDs, animation frame indices, and screen coordinates distinct.
