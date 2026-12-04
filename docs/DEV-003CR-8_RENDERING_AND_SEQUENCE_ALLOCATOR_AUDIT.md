# DEV-003CR-8 — Rendering Boundary and Sequence Allocator Audit

**Status:** Rendering path classified; sequence allocator field writes mapped  
**Date:** 2026-12-05  
**Repository base:** `d6f4ac38acd5a1df319500f43490d76d383620dd`  
**Pinned source:** `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`  
**Source file:** `src/main/java/i.java`

## 1. Rendering overload clarified

The collision helper's two-argument `bVoid(int,int)` is a renderer operation:

- Computes the visible tile bounds from camera offsets `aInt`/`bInt` and viewport dimensions `cCInt`/`cDInt`.
- Checks whether the target tile is within the visible region.
- Reads foreground/player layers to select the visual path.
- For foreground types 4, 16, and 15, calls `cVoid(int,int)`.
- Otherwise draws `textures[8][0]` directly through `bClassGraphics` when the player-layer value is below 80.

The `cVoid(int,int)` overload is also rendering-only in the inspected body: it performs the same visible-tile bounds check, converts tile coordinates to pixel coordinates (24 px per tile), and calls the graphics `aVoid(..., false)` tile-region drawing routine.

**Boundary:** neither method belongs in a pure collision evaluator. Their inputs can be emitted as a render invalidation/draw request after the deterministic state transaction is committed. Do not invoke them during probe evaluation.

## 2. Collision branch 3x3 auxiliary writer

The static `kVoid(int,int)` overload writes value 48 to exactly nine cells in `cByteArrArr`, covering x-1..x+1 and y-1..y+1 around the supplied coordinate.

This is a world-state mutation, not rendering. It must remain distinct from the instance `kVoid()` overload and must preserve the exact center coordinate and neighbor ordering.

No bounds checks occur inside this helper body. The caller's coordinate guarantees and stage dimensions therefore must be proven before translating this to a safe Android mutation.

## 3. Four-argument sequence-slot allocator

The helper `aByte(byte b, byte b2, byte b3, byte b4)` searches slot indices 0 through 14:

- For each candidate, it reads packed field `aInt(slot, 0, 4)`.
- The first slot with value zero is selected.
- If a slot is available, it writes six packed fields through the `aVoid(slot, value, bitOffset, bitWidth)` helper:
  - slot state at offset 0, width 4 = 1;
  - `b4` at offset 4, width 2;
  - `b` at offset 6, width 7;
  - `b` at offset 27, width 7;
  - `b2` at offset 13, width 7;
  - `b3` at offset 20, width 7.
- Returns the selected slot index, or -1 if all 15 slots are occupied.

The packed write helper updates `eIntArrArr[slot]` by masking the target field and inserting the new value at the requested bit offset. This is not an ordinary array-of-structs layout; preserving bit offsets and widths is mandatory.

## 4. Six-argument sequence writer

The six-argument `aByte(int x, int y, byte type, byte value, byte aux, byte direction)` is a different overload. It allocates a slot in the 15-entry long-array sequence store by finding a free 3-bit state field at offset 28.

It resets the selected `aLongArr[slot-1]` before writing. For `type == 7`, it records the special type-7 state and calls the three-argument `cVoid(x,y,aux)` helper. Otherwise it writes a set of packed values into the selected long slot and into the per-cell `aLongArrArr` data. It then records x/y, auxiliary value, and a normalized direction (negative direction becomes 2).

This overload is not the same as the four-byte allocator. It uses a different storage structure and has a different caller contract. Keep both as distinct typed operations.

## 5. Sequence mutation model implications

The type-19 collision path involves multiple storage layers:
- `eIntArrArr`: per-cell packed integer fields used by the four-argument allocator;
- `aLongArr`: fixed 15-slot sequence records;
- `aLongArrArr`: per-cell packed long values used by the six-argument writer;
- `cByteArrArr`: 3x3 auxiliary state written by the static `kVoid(int,int)` path;
- `crtStageForegrondLayer` and `crtStagePlayerLayer`: tile state modified by the collision branch and its callees.

A future immutable collision plan must preserve which storage layer is being changed, the selected slot, packed field masks, and operation order. A generic `SequenceMutation` without typed target and field metadata would be too ambiguous.

## 6. Safe implementation boundary

This audit supports a clean architecture boundary, but not yet a production mutation applier:

1. Pure collision evaluation may inspect immutable, validated snapshots and return a typed outcome.
2. A state transaction may apply proven tile/packed-state changes in source order.
3. Sequence slot allocation must be deterministic and performed against the same stage revision.
4. Renderer invalidations are emitted separately and consumed only after state commit.
5. Probe evaluation must not allocate sequence slots, write arrays, or invoke rendering.

## 7. Remaining blockers

- Trace the three-argument `cVoid(int,int,byte)` sequence bookkeeping helper called by the six-argument writer.
- Trace every `aLongArrArr` packed accessor and establish its allocation dimensions and coordinate bounds.
- Confirm the lifecycle/reset point for all 15 sequence slots.
- Prove that the type-19 branch's selected coordinates are always valid for all neighbor writes.
- Build source-derived tests for slot-full, first-free-slot, packed-field preservation, type-7 special path, and out-of-bounds rejection.
- Confirm renderer invalidation semantics for every visual branch.

## 8. Decision

No production code changed. The renderer can be cleanly separated from the evaluator, but sequence mutations span multiple packed stores and remain unsupported until their full write-set and bounds contracts are verified.

Next: **DEV-003CR-9 — sequence storage accessors, allocation lifecycle, and coordinate safety audit.**
