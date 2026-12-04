# DEV-003CR-2 — Runtime Context Completeness Audit

**Status:** Audit complete; no evaluator integration performed  
**Date:** 2026-12-04  
**Branch at audit:** `dev-003cr-snapshot-provider-boundary`  
**Base commit:** `37c5895d1dd736fab0397c0cabc431c483004db1`  
**Pinned source baseline:** `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`

## 1. Result

The repository has useful pieces for a future runtime request, but it does not yet have one complete, typed runtime context that can prove all branch inputs are actually present.

Do not construct a production collision request by passing an arbitrary
`Set<ContextField>` alongside an unrelated scalar snapshot. The set records
claims of availability; it does not carry or verify the corresponding values.

## 2. Concrete contract gaps

### 2.1 Context availability is detached from values

`LegacyCollisionBranchInputValidator.validate(..., availableContext)`
accepts an enum set. It can report a branch complete if the caller marks a
field present, even when no typed value for that field is carried by
`LegacyCollisionInputSnapshot`.

Examples:
- `A_W_INT` is required by every branch, but the current input snapshot has
  `globalGateValue`, not an explicitly source-mapped `aWInt` field.
- `A_X_INT`, `A_N_INT`, `A_P_INT`, `A_C_INT`, `A_S_INT`, `AR_INT`,
  `K_BYTE`, `X_BYTE`, `I_BYTE_ARR_9`, `I_BYTE_ARR_10`,
  `L_BOOLEAN`, `SPRITE_ANIMATOR_FRAME_DATA`, and `PLAYER_B_INT`
  are availability tokens, not actual typed context values in that snapshot.
- `LegacyCollisionInputSnapshot` contains several source-oriented fields, but
  their names and semantics must not be assumed to be aliases for those
  missing fields without a source-use audit.

### 2.2 Branch validation does not validate cross-object consistency

The validator checks required sample roles and context-token presence. It does
not prove that:
- the target sample coordinate equals player coordinate plus requested delta;
- the branch identity matches the actual raw foreground/player-layer value;
- all samples were captured from the same stage revision as the scalar inputs;
- packed metadata and auxiliary values correspond to the same cell coordinates;
- a supplied animation frame or inventory value is from the same runtime tick.

### 2.3 Stage data and collision runtime state are separate

`StageGrid` carries player, background and foreground layers only.
`LegacyCollisionGridView` requires packed metadata explicitly and allows the
auxiliary layer to be absent.

`LegacyCollisionStageStateSeed` currently requires concrete metadata,
auxiliary, foreground-cache and byte-state arrays. Its compatibility constructor
zero-seeds the two byte-state arrays. This is useful for isolated tests, but a
production import must not silently use that constructor unless the original
runtime state is proven to be zero at the import boundary.

An all-zero auxiliary array is not the same fact as an absent auxiliary grid.
The runtime provider must preserve that distinction where the source path does.

### 2.4 A mutation target is not yet a complete runtime adapter

`LegacyCollisionMutationApplier` and
`LegacyCollisionStageStateStore` provide owner-thread preflight and atomic
copy-on-write commits for their modeled channels. They do not by themselves
supply a complete collision input request, orchestrate the source branch order,
or translate every evaluator output into a full write-set.

## 3. Required next contract

Create a typed immutable `LegacyCollisionRuntimeContext` only after mapping
each required source field to:
1. its exact source declaration and type;
2. every read site used by the collision helper/caller path;
3. whether the value is scalar, indexed array data, sprite/animation data,
   or a presence/availability fact;
4. whether it is read-only input or a value that may be changed by the helper;
5. the tick/snapshot boundary at which it is captured.

The runtime request should then bind together:
- the immutable scalar context;
- the branch identity;
- the stage/grid revision;
- the captured neighborhood;
- explicit packed metadata and auxiliary-grid presence;
- the source call mode (probe or non-probe).

Construction must validate coordinate and revision consistency. A branch may
be evaluated only when its required typed inputs and samples are present.

## 4. Test gate

Before writing an orchestrator:
- a context field marked available must have a corresponding typed value;
- missing values must produce a validation failure, not a default zero;
- auxiliary-grid absence must remain distinguishable from a present zero-filled grid;
- all neighborhood samples and scalar inputs must share one stage/tick revision;
- raw cell values must agree with the selected branch identity;
- probe requests must not produce mutation plans;
- unsupported and special caller paths must remain `UNSUPPORTED`.

## 5. Next work item

**DEV-003CR-3 — Source field mapping and typed runtime context.**

Start by producing a source-field mapping table from the pinned source revision.
Do not add guessed aliases to `LegacyCollisionInputSnapshot`. Only after the
mapping table is reviewed should typed context fields and constructor tests be
implemented.

## 6. Evidence boundary

This audit establishes an API-contract gap from the checked-in Java types and
the existing validator. It does not claim that any current collision evaluator
is wrong. It also does not establish runtime parity with original game assets
or make the Android build playable.
