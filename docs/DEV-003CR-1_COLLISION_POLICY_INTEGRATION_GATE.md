# DEV-003CR-1 — Collision Policy Integration Gate

**Status:** Audit complete; production policy integration intentionally blocked  
**Branch:** `dev-003cr-snapshot-provider-boundary`  
**Audited head:** `09bedf4426261104ff59a920c0ae016544c568de`  
**Date:** 2026-12-04

## 1. Decision

Do not connect the existing player-layer evaluators directly to
`GameSession.MoveAcceptancePolicy` yet.

The current `GameSession` policy contract receives only:
- the immutable `StageGrid`;
- source tile coordinates;
- destination tile coordinates.

The source-derived collision helper is not a two-cell boolean predicate. Its
observed branches also depend on packed per-cell metadata, packed player state,
probe mode, movement counters, foreground packed values, auxiliary-grid
presence/data, and branch-specific neighboring cells. Several branches request
world mutations or local state changes in addition to returning a flag.

A policy that accepts or rejects movement from `StageGrid` alone would silently
discard those inputs and could misclassify special cells. That would violate the
existing fail-closed contract.

## 2. Existing verified components

The following components are present at the audited head:

| Component | Responsibility | Integration status |
|---|---|---|
| `StageGrid` | Immutable player, background and foreground layers | Available |
| `LegacyCollisionGridView` | Read-only bridge requiring explicit packed metadata; auxiliary grid remains optional/observable | Capture bridge only |
| `LegacyCollisionBranchCaptureFacade` | Bounds-checked branch capture followed by required-sample/context validation | Capture/validation only |
| `LegacyCollisionNeighborhoodSnapshot` | Immutable raw role-labelled samples | Data only |
| `LegacyCollisionInputSnapshot` | Immutable source-oriented scalar inputs | Data only |
| `LegacyForegroundBranchEvaluator` | Foreground type 3 and 7 player-layer flow | Partial branch evaluator |
| `LegacyForegroundType2Evaluator` | Foreground type 2 outcomes and auxiliary flag intents | Partial branch evaluator |
| `LegacyForegroundType156Evaluator` | Foreground types 1, 5 and 6 | Partial branch evaluator |
| `LegacyForegroundType428Evaluator` | Foreground types 4 and 28 | Partial branch evaluator |
| `LegacyPlayerLayerEvaluator` | Simple player-layer branches; complex values remain NOT_HANDLED | Partial branch evaluator |
| `LegacyPlayerLayer48Evaluator` | Player-layer 48 two-cell decision and mutation intents | Dedicated evaluator |
| `LegacyTwoCellMovementEvaluator` | Player-layer 0/8/9/47 two-cell decision | Dedicated evaluator |
| `LegacyPlayerLayerMinusOneEvaluator` | Empty-cell edge/door conditions | Dedicated evaluator |
| `LegacyCollisionOutcomeComposer` | Composes a captured trace into distinct result channels | Outcome composition only |
| `GameSession` | Deterministic ordinary movement; policy injection; fail-closed when absent | No production collision policy wired |

The evaluators are pure decision models. Their presence and unit tests do not
prove that a complete legacy collision request is sampled, evaluated, committed,
and replayed by the Android gameplay loop.

## 3. Non-equivalent result channels

The source audit distinguishes at least these channels:
- helper return flag (`b2`), consumed by the movement caller;
- auxiliary foreground branch flag (`b3`);
- local collision/movement flags;
- player-layer evaluation flow (evaluate versus skip);
- state write-back suppression in probe mode;
- world mutation and metadata-write intents.

Do not rename the raw helper return flag to `canMove`. The caller uses it for
subsequent state/animation behavior, while coordinate commit has additional
conditions. A single boolean policy result cannot represent these effects.

## 4. Required integration boundary

Before a production adapter is introduced, define an immutable request/context
that carries, at minimum:

1. player tile coordinate and requested delta;
2. probe mode and source movement/caller state;
3. packed player state and relevant counters;
4. raw foreground and player-layer values;
5. explicit packed metadata layer and auxiliary-grid availability/data;
6. all branch-specific neighborhood samples;
7. a validated branch identity and its required context fields.

The evaluator output must preserve the separate result channels and express
side effects as intents. A separate owner-thread commit phase must apply only
validated intents. Probe requests must never commit world or player state.

The integration adapter must return one of:
- `ACCEPTED`: source-derived normal move branch has been fully evaluated and
  its caller/commit conditions permit the ordinary tile transition;
- `BLOCKED`: a fully evaluated supported branch rejects the ordinary move;
- `UNSUPPORTED`: required inputs are missing, branch semantics are not
  implemented, or the source path is special/scripted rather than ordinary.

Missing metadata, absent required auxiliary data, unknown branch values, and
unhandled evaluator results must never default to ACCEPTED.

## 5. Required tests before wiring into GameSession

- Exact source-cell sampling for each supported branch, including stage edges.
- Foreground/player-layer precedence and skip/evaluate flow.
- Probe versus non-probe behavior, including zero state mutations in probe mode.
- Distinct return flag, auxiliary flag, and coordinate-commit behavior.
- Missing packed metadata and missing auxiliary-grid fail-closed behavior.
- All unsupported and special movement paths return UNSUPPORTED.
- Accepted movement commits exactly once; blocked/unsupported movement does not
  alter logical tile coordinates or world state.
- Owner-thread enforcement for mutation application.
- Regression tests for the existing simple, type-48, two-cell, and empty-cell
  evaluators.

## 6. Next implementation sequence

1. Define the complete immutable collision request and runtime-context provider.
2. Add a source-ordered foreground/player-layer orchestration evaluator.
3. Compose a typed outcome with explicit commit eligibility and mutation intents.
4. Add an owner-thread mutation applier for the supported ordinary subset.
5. Implement the `GameSession.MoveAcceptancePolicy` adapter only after the
   preceding tests pass.
6. Keep scripted movement, pushing, checkpoint, door, and interaction paths
   unsupported until their state transitions are integrated separately.

## 7. Evidence boundary

The current evaluators and tests establish isolated branch contracts using
synthetic inputs. They do not establish runtime parity with the original game,
a complete collision matrix, or a playable Android stage. No production
collision policy is wired into `GameSession` at this audit point.
