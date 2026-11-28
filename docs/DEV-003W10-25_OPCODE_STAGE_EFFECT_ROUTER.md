# DEV-003W10.25 — Audited opcode stage-effect router

## Source baseline

Pinned legacy source revision:
`kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`.

Primary evidence:
- `docs/DEV-003W10-11_DEMO_INTERPRETER_TICK_COMPLETION_AUDIT.md`
- `docs/DEV-003W10-12_OPCODE_CALLBACK_STAGE_MUTATION_AUDIT.md`
- `docs/DEV-003W10-22_OPCODE_SEMANTIC_HANDLER_READINESS.md`

## Implementation

Added `DemoOpcodeStageEffectRouter`, an explicit opt-in router for the two already-audited immediate stage mutation executors:

- Opcodes 5, 8, and 9 route to `DemoStageCellCallbackExecutor`.
- Opcodes 25 and 26 route to `DemoStageCompositeCellExecutor`.
- Every other opcode fails closed before a stage write.

The router does not replace `DemoOpcodeHandlerRegistry.dryRunRegistry()`, does not modify the dispatch plan, and is not wired to production stage state.

## Preserved semantics

- Callback family retains source ordered player-layer then background writes.
- Opcode 5 retains both callback invocations.
- Opcode 25/26 retain the ordered foreground/background/callback effects and opcode-27 gate already covered by their executor tests.
- Signed-short coordinate interpretation and adapter bounds validation remain in force.
- Normalized source bytes remain immutable.
- The composite executor reports downstream completion/dialogue boundary information; it does not yet perform actual dialogue or runtime completion mutations.

## Tests

`DemoOpcodeStageEffectRouterTest` covers callback-family routing, composite-family routing, and fail-closed unsupported opcode behavior using an in-memory fake stage.

## Acceptance boundary

CI must pass on the exact branch head. Passing tests establish the router's routing contract and the synthetic executor contracts; they do not establish full gameplay parity or retail-stage correctness.

## Next

Audit and implement source-backed state transitions for opcodes 1, 4, 6, and 13 in a separate semantic adapter family. Do not route these through the stage-cell router without evidence of their precise effects and operands.

## CI follow-up: packed opcode-26 fixture

The first router regression fixture incorrectly built the opcode-26 record with a synthetic packed-group header whose sibling-byte layout did not match the established composite-executor fixture. CI #914–#917 exposed this as an `IllegalArgumentException` in `routesCompositeFamilyThroughOrderedCompositeExecutor`; this was a test-fixture construction error, not a production executor failure.

The router test helper now uses the same physically packed record layout as `DemoStageCompositeCellExecutorTest`, including the two sibling bytes consumed by the legacy u32 read at offset +6. The updated exact branch head is commit `771dbfc78c20292c2c3a49d477be39ac62c9ff71`; workflow #918 is the validation gate. Do not mark W10.25 validated until it passes.

## Second CI diagnosis: shared-buffer u32 expectation

The corrected fixture made CI reach the assertion phase. The remaining failure was the router test's expected background value: the composite executor correctly reads a little-endian u32 at entry offset +6 from the shared packed backing array. For the fixture bytes `[26,0,1,0,2,0,7,0,52,0]`, the value is `3,407,879`, not `7`. The existing `DemoStageCompositeCellExecutorTest` already asserts this same value.

Updated the router assertion to expect `B:1:2:3407879`. This changes only the test expectation; production behavior and fixture layout remain unchanged. New commit: `166de9525e2c50d438e0607977936eec84a20602`. A fresh CI run is required.
