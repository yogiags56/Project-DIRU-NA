# DEV-003W10.34 — Timed-gate integration readiness audit

## Status

**NOT READY — integration remains blocked.** This milestone records a source-backed boundary audit. It intentionally makes no production runtime wiring changes.

## CI evidence

The W10.33 head `aad1014d2b4d3eedc92b7bc186939e65875a2585` passed the latest GitHub Actions workflows #974, #975, and #976. The branch is still `dev-003cr-snapshot-provider-boundary`; PR #1 remains open as Draft.

## Confirmed source contract

Pinned decompiled source: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`, `src/main/java/c.java`.

The W10.11 audit distinguishes:
- reset all records and interpreter-local fields;
- select the next buffer and reset its frame tick;
- traverse the complete selected buffer once per frame and increment the frame tick once;
- query record/group completion independently;
- process text reveal on its separate 1000 ms clock;
- render in a separate traversal.

The timed-gate evaluator/plan covers only entry opcodes 1, 4, 6, and 13, including strict `tick > limit`, signed-short limits, unsigned-u32 opcode-6 limit, and sentinel coordinate source.

## Current implementation boundary

Three runtime representations currently coexist and are not connected:

1. `DemoInterpreterRuntimeState` owns normalized-record copies and boolean completion/reveal/scroll fields. It owns the controller's global tick and selected-buffer index.
2. `DemoBufferSelectionState` owns `DemoLegacyBufferLayout` instances, per-buffer completion sidecars, and a separate selected-buffer tick.
3. `DemoTimedGateBufferExecutor` consumes only `DemoBufferSelectionState`; its mutation adapter writes completion byte +1 into the layout's private backing array and advances that selection object's tick.

The production-facing aggregate `DemoInterpreterRuntimeController` delegates selection/tick to `DemoInterpreterRuntimeState`; it does not own or expose a `DemoBufferSelectionState`. The timed-gate executor is therefore not callable through the current aggregate lifecycle without introducing a second, unsynchronized owner.

## Blocking findings

### B1 — Split lifecycle ownership

The controller/runtime state and timed-gate selection state can diverge in selected buffer and tick. A bridge that copies counters between them would create two authorities and risks off-by-one frame boundaries. Integration needs one canonical selected-buffer/tick owner.

### B2 — Split completion representation

The legacy source completion byte is represented by:
- a byte in `DemoLegacyBufferLayout` backing storage;
- a boolean in `DemoInterpreterRuntimeState.RecordState`;
- a byte in `DemoBufferCompletionState` sidecar.

The timed-gate adapter currently updates only the layout backing byte. It does not update either completion sidecar. The dry-run trace executor updates the selection sidecar, not the runtime-state booleans. Therefore completion queries can disagree after mixed execution.

### B3 — Immutable normalized record contract

`DemoInterpreterRuntimeState.RecordState` exposes defensive copies of normalized bytes and stores completion as mutable runtime state. The timed-gate mutation adapter currently mutates the layout's private copy. Integration must preserve immutable decoded/normalized source records and publish runtime completion through a single authoritative runtime-state port; do not make normalized bytes mutable to avoid writing a bridge.

### B4 — Physical packed reads versus logical writes

The legacy group uses one shared backing byte array. Operand reads may legally observe adjacent sibling bytes when the legacy source does so; writes must remain constrained to the owning logical record. A replacement state port must preserve physical read semantics and logical write preflight, not flatten children into unrelated arrays.

### B5 — Frame-wide failure semantics

W10.33 intentionally provides per-record atomicity, not whole-buffer rollback. If a later child fails, earlier record writes remain while the frame tick does not advance. Re-running the same frame is only demonstrated repeatable for the current timed-gate sentinel/completion writes. Do not generalize exactly-once or idempotence to future opcodes with side effects.

### B6 — Incomplete dispatcher coverage

The timed-gate executor is not the complete `bVoid()` switch. The source audit documents skip allow-list and fall-through sequences for opcodes 5/9/10/25/26 and downstream labels 27/2, as well as other state mutations. A timed-gate-only executor must never be presented as a full frame interpreter or connected as a replacement for the legacy frame traversal.

### B7 — Coordinate state is caller-supplied but not owned

The caller supplies player and interpolation coordinates as four shorts. There is no validated adapter from `DemoInterpreterRuntimeController.OverlayState` or game/player state yet. Opcode-13 sentinel resolution must use the current interpolation state; opcode-1 must use player coordinates. The frame snapshot and ownership contract must be explicit before integration.

## Required integration design

Before any live wiring, implement and test the following in a separate milestone:

1. Choose one canonical runtime owner for selected buffer, frame tick, completion, and interpreter-local mutable fields. Prefer extending the existing aggregate lifecycle rather than synchronizing two independent counters.
2. Introduce a narrow runtime mutation/read port for timed-gate execution. It must resolve packed record slots against one shared physical backing layout, expose legacy-compatible reads, and publish completion to the canonical runtime sidecar.
3. Ensure completion query semantics are single-source: ordinary record complete iff its authoritative completion value is exactly 1; group complete iff all children are complete; empty group remains vacuously complete.
4. Keep decoded/normalized source data immutable. Any mutable compatibility backing must be an explicitly owned runtime copy, not an escaped normalized source array.
5. Capture player and interpolation coordinates once per frame from their authoritative owners and pass an immutable snapshot to all children in that frame.
6. Define abort/retry policy for partial per-record commits. Do not auto-retry a failed frame. Do not claim whole-buffer atomicity.
7. Preserve the distinct reset, select-next, frame traversal, completion query, 1000 ms reveal, and render operations.
8. Keep timed-gate execution opt-in behind a dedicated test harness until all integration tests and CI pass.

## Required tests before readiness can change to READY

- One owner controls selected buffer and tick; no counter mirroring.
- Every packed child receives the same frame tick; the tick increments once after successful traversal.
- A later child failure leaves the tick unchanged and reports exact committed-prefix metadata.
- Completion mutation is visible through the same API used by ordinary/group completion queries.
- Empty group completion remains true; reset clears every buffer and child completion state.
- Packed sibling cross-boundary reads remain source-compatible while writes cannot cross logical record bounds.
- Opcode-1 sentinel reads player coordinates; opcode-13 sentinel reads interpolation coordinates from one immutable frame snapshot.
- Reset and next-buffer selection update only the canonical tick owner.
- Text reveal's 1000 ms clock remains independent from frame ticks.
- Skip allow-list and fall-through dispatcher behavior are not accidentally replaced by the timed-gate subset.

## Next milestone

**W10.35 — Canonical Timed-Gate Runtime Port Design.** First define the shared ownership and completion API, then add adapters and tests. Do not modify `DemoInterpreterRuntimeController` or the dry-run registry until the contract and migration sequence are reviewed.

## Non-claims

This audit does not claim live interpreter integration, full opcode execution, opcode-13 interpolation movement, opcode-4 animation, gameplay parity, rendering, audio, or a playable retail/demo build.
