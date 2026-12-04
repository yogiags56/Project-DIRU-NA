# DEV-003CR-9 — Sequence Storage Ownership and Lifecycle Correction

**Status:** Storage ownership corrected from pinned source; runtime integration still blocked  
**Date:** 2026-12-05  
**Repository base:** `18f385b61189475c4f9e427ef4c960d917846cfe`  
**Pinned source:** `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`  
**Source file:** `src/main/java/i.java`

## 1. Correction to DEV-003CR-8

The earlier statement that the six-argument sequence writer stores per-cell sequence data in `aLongArrArr` was too broad and is not supported by the inspected method body.

The pinned source shows:
- The six-argument `aByte(int x, int y, byte type, byte value, byte aux, byte direction)` allocates a slot in the 15-entry `aLongArr` store.
- It writes slot fields through the `aVoid(int slot, ...)` packed-long accessor.
- Its per-cell writes route through the integer-grid helpers, including `eIntArrArr` and `cByteArrArr`, not through a demonstrated write to `aLongArrArr`.
- `aLongArrArr` is separately initialized as a 12×12 array in the world/map setup path and is accessed by world/stage-map routines.

Therefore, do not describe `aLongArrArr` as the six-argument sequence writer's per-cell storage. The earlier DEV-003CR-8 wording should be read as superseded by this correction.

## 2. Confirmed six-argument allocator behavior

The pinned method searches slot indices 1 through 15 for the first slot whose 3-bit state at offset 28 is zero. It then clears the selected `aLongArr[slot - 1]` record before writing.

For `type == 7`:
- calls `cVoid(x,y,aux)`, which clears the selected 9-bit field in `eIntArrArr[x][y]` and sets `cByteArrArr[x][y] = 24`;
- writes state 7 into the selected slot's 3-bit field at offset 28.

For other types:
- writes state 1 at offset 28;
- writes the supplied direction-related field at offset 54;
- writes per-cell sequence metadata via the integer-grid overload;
- writes the type into a 4-bit field in the selected `eIntArrArr` cell.

It then writes x, y, auxiliary selector, and normalized direction into the selected long record. A negative direction is normalized to 2.

**Important:** the allocator has no explicit full-capacity branch in the inspected body. If every slot is occupied, the loop can advance beyond the 15-slot range before indexing `aLongArr[slot - 1]`. The Android port must not copy this unchecked behavior. It should return an explicit capacity error/unsupported result before any write.

## 3. Lifecycle evidence and remaining uncertainty

The source declares:
- `aLongArr` as a static long array;
- `aLongArrArr` as a static 12×12 long array;
- `eIntArrArr` as a separate static integer grid.

The inspected world/map setup path initializes `aLongArrArr = new long[12][12]`. A separate reset helper `fVoid(byte slot)` clears `aLongArr[slot - 1]`.

This confirms a slot reset primitive but does not yet prove every lifecycle point where all 15 slots are reset, nor whether all stage transitions clear the store. Do not infer a full lifecycle from one reset helper.

## 4. Coordinate and bounds contract

The six-argument allocator indexes `eIntArrArr[x][y]` and `cByteArrArr[x][y]` through helper calls. The type-19 caller also performs neighboring-cell access and a vertical scan. The original code relies on caller/world invariants and does not provide a complete defensive bounds contract inside these helpers.

For Android:
- validate dimensions and all touched coordinates before allocating or mutating;
- validate the full neighbor/scan range, not just the initial x/y;
- validate slot availability before clearing or writing any slot;
- preserve the original source order after validation;
- reject the entire transaction on invalid dimensions, missing auxiliary grids, or capacity exhaustion.

No partial writes are allowed on rejection.

## 5. Required tests before implementation

1. First-free slot selected in deterministic ascending order.
2. All 15 slots occupied => clean capacity failure with no mutation.
3. Type-7 branch clears exactly the selected 9-bit cell field and sets auxiliary value 24.
4. Non-type-7 branch writes the documented packed fields without disturbing neighboring bits.
5. Negative direction normalizes to 2.
6. Invalid x/y, missing grid, and edge-neighbor scan reject atomically.
7. Reset of a single slot does not alter other slot records.
8. Stage transition lifecycle tests establish whether the complete slot store is cleared or retained.

## 6. Decision

This audit corrects the storage ownership model and identifies an unsafe full-slot behavior in the legacy allocator. No production code was changed. The Android implementation must use a checked allocator with explicit failure and atomic prevalidation rather than reproducing an out-of-bounds write.

Next: **DEV-003CR-10 — map all slot reset/initialization call sites and derive the stage-transition lifecycle contract.**
