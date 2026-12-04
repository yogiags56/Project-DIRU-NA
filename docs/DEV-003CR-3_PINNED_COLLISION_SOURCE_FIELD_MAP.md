# DEV-003CR-3 — Pinned Collision Source Field Map

**Status:** Partial source map; typed runtime context remains gated  
**Date:** 2026-12-04  
**Repository branch:** `dev-003cr-snapshot-provider-boundary`  
**Repository base:** `482a249e13edb882d60836d7dcdb5faf673b70a4`  
**Reference source:** `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`  
**Reference file:** `src/main/java/i.java`  
**Target method:** `private boolean aBoolean(int n, int n2, final boolean b)`

## 1. Purpose and boundary

This document maps names and types that are directly visible in the pinned helper.
It does not claim that all caller-side state has been mapped, nor that the
repository's existing `ContextField` enum is complete or correctly named.
No production code or movement policy is changed by this audit.

## 2. Confirmed helper parameters and captured player state

| Source symbol | Declared/observed type | Use in helper | Mapping status |
|---|---|---|---|
| `n` | `int` parameter | Requested horizontal delta; selects direction and target x | Confirmed |
| `n2` | `int` parameter | Requested vertical delta; selects direction and target y | Confirmed |
| `b` | `boolean` parameter | Probe mode; suppresses state writes and scripted effects | Confirmed |
| `this.kInt` | `int` field | Packed player movement/direction flags; copied to local `kInt` | Confirmed |
| `this.crtPlayerX` | `int` field | Player tile x | Confirmed |
| `this.crtPlayerY` | `int` field | Player tile y | Confirmed |
| `this.lByte` | `byte` field | Player movement/action byte, copied to local `lByte` | Confirmed |
| `this.xBoolean` | `boolean` field | Player state copied locally and possibly updated | Confirmed |
| `this.aXInt` | `int` field | Movement counter decremented in two-cell branches | Confirmed |
| `this.jInt` | `int` field | Player state copied locally and restored after non-probe evaluation | Confirmed |
| `this.aWInt` | `int` field | Captured as `awInt`; gates coordinate update and is restored after non-probe evaluation | Confirmed |

The helper calculates target coordinates as current player coordinates plus
requested deltas. It returns a boolean branch result, but that return value is
not equivalent to a complete movement commit decision.

## 3. Confirmed stage/runtime arrays and indexed values

| Source symbol | Declared/observed type | Use in helper | Mapping status |
|---|---|---|---|
| `this.crtStageWidth`, `this.crtStageHeight` | `int` fields | Target bounds checks | Confirmed |
| `i.crtStageForegrondLayer` | `static int[][]` | Foreground raw cell values and branch type/high-byte checks | Confirmed |
| `i.crtStagePlayerLayer` | `static byte[][]` | Player-layer values, including special two-cell and empty-cell cases | Confirmed |
| `i.bIntArrArr` | `static int[][]` | Packed per-cell metadata; read and written by several branches | Confirmed |
| `i.bByteArrArr` | `static byte[][]` | Per-cell byte state; written by special movement branches | Confirmed |
| `i.cByteArrArr` | `static byte[][]` | Per-cell auxiliary byte state; written by type-48 branch | Confirmed |
| `i.eIntArrArr` | `static int[][]` | Optional auxiliary grid; helper checks null before use, then reads target value | Confirmed; null is meaningful |
| `i.iByteArr[9]` | `byte` element of `static byte[]` | Inventory threshold in foreground type 2 | Confirmed |
| `i.iByteArr[10]` | `byte` element of `static byte[]` | Auxiliary-grid gate | Confirmed |

A missing `eIntArrArr` and a present array whose target value is zero are
different runtime states. A typed context must preserve this distinction.

## 4. Additional fields directly used in specific branches

| Source symbol | Declared/observed type | Branch/use | Mapping status |
|---|---|---|---|
| `this.lBoolean` | `boolean` field | Foreground type 19 scripted branch | Confirmed |
| `this.aCInt` | `int` field | Foreground type 4 checkpoint progression threshold | Confirmed |
| `i.aSInt` | `static int` field | Checkpoint timer value | Confirmed |
| `this.xByte` | `byte` field | Player layer type 10 marker initialization gate | Confirmed |
| `this.kByte` | `byte` field | Special movement/action gate in player layers 0/8/9/47 | Confirmed |
| `this.aNInt` | `int` field | Empty player-layer vertical-neighbor condition | Confirmed |
| `this.aPInt` | `int` field | Empty player-layer vertical-neighbor condition | Confirmed |

## 5. Existing validator tokens that still need source mapping

The checked-in `LegacyCollisionBranchInputValidator.ContextField` currently
contains these tokens. The following must not be silently treated as mapped:

| Validator token | Audit result |
|---|---|
| `PROBE_MODE` | Maps to helper parameter `b` |
| `A_W_INT` | Maps to `this.aWInt` |
| `A_X_INT` | Maps to `this.aXInt` |
| `A_N_INT` | Maps to `this.aNInt` |
| `A_P_INT` | Maps to `this.aPInt` |
| `A_C_INT` | Maps to `this.aCInt` |
| `A_S_INT` | Maps to static `i.aSInt` |
| `K_BYTE` | Maps to `this.kByte` |
| `X_BYTE` | Maps to `this.xByte` |
| `I_BYTE_ARR_9` | Maps to `i.iByteArr[9]` |
| `I_BYTE_ARR_10` | Maps to `i.iByteArr[10]` |
| `L_BOOLEAN` | Maps to `this.lBoolean` |
| `AR_INT` | Not read in the inspected helper body; possible caller/other-branch input remains unproven |
| `SPRITE_ANIMATOR_FRAME_DATA` | Not read in the inspected helper body; caller/animation dependency remains unproven |
| `PLAYER_B_INT` | No exact source field mapping established; do not alias to a guessed field |

The helper also directly captures `kInt`, `lByte`, `xBoolean`,
`crtPlayerX`, `crtPlayerY`, `jInt`, and stage dimensions. These are not
currently represented as individually named entries in the validator enum.
A complete runtime context must carry them as typed values regardless of
whether they are validation requirements for every branch.

## 6. Important semantic observations

1. Probe mode is not merely a read-only return mode: it changes branch flow.
   Foreground type 19 is skipped in probe mode; several mutations are guarded
   by `!b`; player-layer 34/35 copies `b` into the local result.
2. Foreground and player-layer evaluation are ordered. Foreground type 7 can
   skip the player-layer switch; type 3 can set a local flag and either continue
   into or skip player-layer evaluation depending on its packed high byte.
3. Player-layer types 0/8/9/47 and 48 can inspect cells beyond the immediate
   target and may mutate multiple grids.
4. Player-layer `-1` checks stage edges and vertical neighbors, and reads
   `aNInt`/`aPInt`.
5. At the end, the helper's boolean result, local state changes, and write-back
   of player fields are separate effects. Non-probe write-back is guarded by
   `!b`; coordinate updates additionally depend on `b2` and `aWInt`.

## 7. Gate before typed-context implementation

Do not implement aliases for `AR_INT`, `SPRITE_ANIMATOR_FRAME_DATA`, or
`PLAYER_B_INT` until the caller path and any referenced animation/actor
structures have been traced. Also map all local branch inputs and write targets
for the full helper before constructing the production context.

Next step: trace the exact movement caller(s) and prove which values are
captured before and after this helper. Then design one immutable request with
typed scalar state, stage revision, array-presence facts, and coordinate-bound
samples. Missing values must remain missing and force UNSUPPORTED.
