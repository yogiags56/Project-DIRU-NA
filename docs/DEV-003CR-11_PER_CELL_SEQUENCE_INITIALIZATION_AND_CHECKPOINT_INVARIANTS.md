# DEV-003CR-11 — Per-Cell Sequence Initialization and Checkpoint Invariants

**Status:** afVoid and per-cell allocator traced; checkpoint contract refined  
**Date:** 2026-12-05  
**Repository base:** `aef124ddd0a1267be4e29a701bf5294165f8ea53`  
**Pinned source:** `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`  
**Source file:** `src/main/java/i.java`

## 1. Important distinction: per-cell slots versus global sequence slots

There are two separate allocation domains:

- **Per-cell metadata allocator**: four-argument `aByte(byte,byte,byte,byte)`, which allocates one of 15 9-bit fields inside `eIntArrArr[x][y]). Its slot index is zero-based (0..14).
- **Global sequence record allocator**: six-argument `aByte(int,int,byte,byte,byte,byte)`, which allocates one of 15 records in `aLongArr[slot-1]`. Its slot index is one-based (1..15).

The per-cell allocator is not an allocator of `aLongArr` slots. Keep these domains distinct in names, types, tests, and state ownership.

## 2. Four-argument per-cell allocator behavior

The source scans bit-field slots 0 through 14 in the selected `eIntArrArr[x][y]` cell. It picks the first slot whose 4-bit state at offset 0 within that slot is zero.

For a free slot it writes, in order:
- state = 1, bit offset 0, width 4;
- supplied value `b4`, bit offset 4, width 2;
- `b`, bit offset 6, width 7;
- `b`, bit offset 27, width 7;
- `b2`, bit offset 13, width 7;
- `b3`, bit offset 20, width 7.

It returns the zero-based slot index. If no slot is free, it returns -1 without writing.

The packed-cell writer updates the selected 9-bit field in `eIntArrArr[x][y]`, then sets `cByteArrArr[x][y]` and `cByteArrArr[x][y+1]` to 24. This helper has a y+1 access; callers must prove that coordinate is valid before invoking it.

## 3. afVoid() per-cell initialization

`afVoid()`:
- returns immediately when `lBoolean` is false;
- scans the complete stage width × height;
- selects every cell where `crtStagePlayerLayer[x][y] == 38`;
- invokes the four-argument per-cell allocator with the cell's `bIntArrArr[x][y]` value, x, y, and zero;
- increments `duInt` for every selected cell, regardless of whether the allocator returned a valid slot.

The last point is an observed source behavior: `duInt` counts selected player-layer-38 cells, not necessarily successful per-cell allocations. A faithful model must preserve this distinction or explicitly document an intentional compatibility change.

The call passes `y` into a helper that writes `cByteArrArr[x][y+1]`; the source relies on stage data/coordinate invariants. Android must validate this before mutating, and must not partially update the cell if y+1 is outside the grid.

## 4. Stage setup order

In stage setup case 3, when `lBoolean` is true, the source order is:
1. call `arVoid()` (reinitializes four global 15-entry sequence arrays and mode fields);
2. allocate a fresh `eIntArrArr[stageWidth][stageHeight]`;
3. call `afVoid()` to repopulate per-cell metadata from player-layer-38 cells.

This order is important. `afVoid()` runs after the per-cell grid is recreated. It does not populate the global `aLongArr` records directly; it allocates packed metadata within each affected cell.

## 5. Checkpoint invariants

The source checkpoint capture path, when `lBoolean` is true:
- allocates `fIntArrArr` if null, then copies every `eIntArrArr[x]` row into it;
- allocates `cLongArr` if null and copies live `aLongArr` into it;
- allocates `dLongArr` if null and copies live `bLongArr` into it;
- captures associated mode fields.

Restore reverses those copies:
- `fIntArrArr -> eIntArrArr`;
- `cLongArr -> aLongArr`;
- `dLongArr -> bLongArr`.

The source assumes the live and snapshot grids have matching dimensions and the long arrays have matching lengths. A defensive Android implementation should check all shapes and capacities before any restore write. If a required snapshot is missing or mismatched, reject the restore atomically rather than copying a prefix or partially restoring state.

The checkpoint restore also restores ordinary stage layers and runs an interior scan that calls the 3×3 auxiliary writer for qualifying cells. That post-restore pass is a separate deterministic operation and should be tested separately from the raw snapshot copies.

## 6. Tests required

- Per-cell allocator chooses first free slot 0..14.
- Per-cell allocator returns -1 with all 15 per-cell fields occupied and leaves the cell unchanged.
- Per-cell packed field writes preserve all neighboring slot bits.
- Per-cell writer updates exactly the intended cell and y+1 auxiliary marker.
- `afVoid` selects only player-layer value 38 and increments count once per selected cell.
- `afVoid` is a no-op when `lBoolean` is false.
- Stage setup reset order: global reset, per-cell grid allocation, then per-cell population.
- Checkpoint round-trip restores all rows and all 15 global slots exactly.
- Missing/mismatched checkpoint snapshots reject atomically.
- Out-of-range y+1 rejects before any per-cell or auxiliary mutation.

## 7. Decision

The lifecycle is now split into two explicit allocation domains plus checkpoint lifecycle. No production code changed. The remaining safe step is to translate these source contracts into isolated, pure Java/Kotlin data structures and tests before wiring collision branches to live gameplay.

Next: **DEV-003CR-12 — design and test the checked per-cell packed allocator without touching production collision behavior.**
