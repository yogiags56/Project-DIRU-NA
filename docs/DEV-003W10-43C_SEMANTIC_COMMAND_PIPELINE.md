# DEV-003W10.43C — One-record semantic command pipeline

## Objective

Connect the source-faithful evaluators, immutable semantic command model, and explicit runtime side-effect ports for one record at a time.

## Added

- `DemoOpcodeSemanticCommandPipeline`: calls the semantic adapter, then the command applier, and returns the command.
- `DemoOpcodeSemanticCommandPipelineTest`: exercises opcode 13 coordinate publication and opcode 4 sprite-frame submission end-to-end with fake ports.

## Guarantees

- Exactly one record is evaluated per call.
- Unsupported opcode fails before any side effect.
- Port exceptions propagate to the caller and are not swallowed.
- The caller supplies script tick and record order.
- The pipeline does not advance execution session, select buffers, mark records complete, mutate normalized bytes, or infer timing from gameplay frames.
- Only opcodes 4 and 13 are supported by this pipeline today.

## CI evidence

Branch CI runs #1061–#1068 completed successfully before this addition. #1067 and #1068 each report the combined Core JVM tests and Android debug build job as successful. The new pipeline files have their own CI run pending; do not count them as passed until verified.

## Next

1. Validate the new pipeline with Core JVM tests and Android debug build.
2. Add a batch coordinator only after source ordering and script tick ownership are proven for the actual interpreter.
3. Integrate controller coordinate publication and renderer sprite lookup through concrete adapters.
4. Do not call this a playable interpreter until script traversal, stage side effects, and rendering are connected and exercised with a real stage payload.

## CI correction: interpolation expectations

Runs #1069–#1073 show the pipeline test compiled but one ordering test asserted incorrect interpolated coordinates. The evaluator uses the legacy weighted interpolation formula; the test had expected values from linear progress in the opposite direction. Corrected expected opcode-13 output at tick 3/duration 4 to (20,80), and opcode-4 output at tick 1/duration 4 to (30,45). Production evaluator logic was not changed. New CI must confirm this correction.
