# DEV-003CR-7 — Collision Helper Call-Site and Overload Matrix

**Status:** Direct call-site matrix added; transitive audit still partial  
**Date:** 2026-12-05  
**Repository base:** `e72553be8fd56c90986897024b8442d95c1c2f16`  
**Pinned source:** `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`  
**Source file:** `src/main/java/i.java`  
**Method:** `private boolean aBoolean(int n, int n2, final boolean b)`

## 1. Important overload correction

The helper contains two calls spelled `this.bVoid(...)` with different arity:

- `bVoid(int,int,int)`: mutates packed metadata and may enter the
  `jVoid -> alVoid` path for player-layer type 43.
- `bVoid(int,int)`: a rendering helper. It checks camera/viewport bounds,
  inspects the two stage layers, and draws the fallback tile texture or
  delegates to `cVoid`.

These overloads must never be conflated. The two-argument overload is not a
stage mutation API. It is a graphics side effect invoked from the movement
helper's special two-cell branch. A future pure evaluator must emit a typed
render request or move that rendering responsibility to the renderer boundary.

## 2. Direct call-site matrix

| Call | Helper branch/context | Guard | Direct effect | Probe behavior |
|---|---|---|---|---|
| `arVoid()` | Foreground type 19 sequence branch | Reached only after `if (b) break`; additionally only when `!lBoolean` | Resets sequence arrays and sequence/player fields | Not called in probe |
| `aByte(byte,byte,byte,byte)` | Same type 19 branch | Non-probe path after optional `arVoid` | Allocates packed sequence slot in `eIntArrArr`; updates adjacent `cByteArrArr` cells | Not called in probe |
| `mVoid(int,int)` | Same type 19 branch | Non-probe path after slot allocation | May clear player-layer cell and allocate/update sequence data | Not called in probe |
| `bVoid(int,int,int)` | Foreground type 1 branch | `!b` | Updates packed metadata; type-43 case may clear player layer and call `jVoid` | Not called in probe |
| `gVoid(int)` | Player-layer 0/8/9/47 special gate | `kByte == 4` and destination/tile-height conditions | Selects player animation and may update packed player flags/timing | Guarded by non-probe branch in this path |
| `kVoid(int,int)` static | Player-layer 0/8/9/47 two-cell path | Nested under `!b` and the successful two-cell condition | Writes value 48 to a 3x3 neighborhood in `cByteArrArr` | Not called in probe |
| `bVoid(int,int)` | Same two-cell path | Same successful `!b` branch, after metadata write and `kVoid` | Draws a tile texture or calls `cVoid`; graphics/camera side effect, not collision-state mutation | Not called in probe |
| `gVoid(int)` | End-of-helper animation selection | `!b` on all direct calls | Selects animation; may update `kInt` and `axInt` | Not called in probe |

## 3. Ordered two-cell write path

The player-layer 0/8/9/47 successful branch has the following observed order
inside its non-probe block:

1. Writes `bByteArrArr[x][y] = 18` for the selected neighbor.
2. Computes and writes packed metadata to `bIntArrArr[x][y]`.
3. Calls `kVoid(x,y)`, which writes `48` into the surrounding 3x3
   `cByteArrArr` neighborhood.
4. Calls the two-argument `bVoid(x,y)`, which draws a texture or delegates to
   the rendering helper.
5. Sets local movement/result flags after the non-probe block.

The exact coordinate pair passed to the two calls is derived from the local
branch coordinates (`n19,n17` for the selected cell), not necessarily the
original requested destination. Preserve this coordinate provenance in a typed
intent if this branch is ever integrated.

## 4. Ordered type-19 sequence path

For the foreground type 19 path:

1. Probe mode exits this branch before sequence mutation.
2. If `lBoolean` is false, call `arVoid()`.
3. Set `lBoolean = true` and `alBoolean = false`.
4. Allocate `eIntArrArr` if it is null.
5. Call `aByte(...)` with packed metadata and the located sequence cell.
6. Call `mVoid(x,y)`.
7. Scan upward along the foreground column and clear consecutive type-19
   foreground cells to `-1` until the first non-type-19 cell.

The sequence allocation and cell-clearing order is observable. It must not be
reordered or partially committed.

## 5. Branch result and animation calls

The helper contains four direct `gVoid(int)` call sites:
- the player-layer 0/8/9/47 special gate;
- the default player-layer branch when the original movement byte is 4 or 2;
- the successful movement result when packed flag `0x8` is not set;
- the final `0x8` packed-flag branch.

The last two occur after branch evaluation and before non-probe player-state
write-back. They are mutually conditioned by the evolving local packed flags
and must remain in source order.

## 6. Updated side-effect categories

The previous broad classification is refined into:
- **State mutation:** `arVoid`, four-argument `aByte`, `mVoid`,
  three-argument `bVoid`, and static `kVoid`.
- **Rendering side effect:** two-argument `bVoid`.
- **Animation/player-state side effect:** `gVoid`.
- **Global stage side effect:** `jVoid -> alVoid` reached through the
  three-argument `bVoid` type-43 case.
- **Event/audio side effects:** emitted by transitive methods and requiring a
  separate ordered event channel.

## 7. Remaining integration gates

This matrix covers direct call sites in the collision helper, not every callee
or every source branch. Before integration:
- trace `cVoid` reached by two-argument `bVoid` and determine whether it can
  mutate state or only draw;
- complete the `aByte -> aVoid` sequence allocator write-set and
  `mVoid -> aByte` overload path;
- trace all effects of `gVoid` and animation actor callbacks;
- audit the helper's direct array writes and their bounds/exception behavior;
- prove rendering calls can be removed from evaluation without changing
  movement/state semantics;
- add source-order regression tests for each supported branch.

## 8. Decision

No production collision policy or mutation applier is connected in this step.
The call matrix reveals both world-state mutation and rendering work inside
the legacy helper. Until these responsibilities are separated and the
transitive write-set is complete, affected branches remain unsupported in
Android gameplay.
