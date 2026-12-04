# DEV-003CR-10 — Sequence Slot Initialization, Reset, Checkpoint, and Stage Lifecycle

**Status:** Lifecycle call sites mapped; runtime contract still requires parity tests  
**Date:** 2026-12-05  
**Repository base:** `7889e542b9e7f4d3a0e23381f28c3c424001ca43`  
**Pinned source:** `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`  
**Source file:** `src/main/java/i.java`

## 1. Confirmed allocation and reset paths

### Static initialization

The class static initializer allocates:
- `aLongArr = new long[15]`;
- `bLongArr = new long[15]`.

The companion arrays `cLongArr` and `dLongArr` are not allocated there.

### Sequence mode reset: arVoid()

`arVoid()` only performs its reset when `lBoolean == true`. Under that guard it replaces all four 15-entry arrays:
- `aLongArr`;
- `cLongArr`;
- `bLongArr`;
- `dLongArr`.

It also resets the associated sequence state fields, including `xByte`, `alBoolean`, `dqInt`, `drInt`, `dsInt`, `vByte`, `dvInt`, `dwInt`, `dxInt`, `wByte`, `dyInt`, `dzInt`, `dtInt`, and `duInt`.

This is a mode-level reset, not a single-slot reset.

### Single-slot reset: fVoid(byte)

`fVoid(slot)` clears only `aLongArr[slot - 1]`. The caller must supply a valid one-based slot number. It does not itself update the other three arrays or the sequence state fields.

Observed callers include sequence state-machine paths for completed/cancelled records. Some callers also update global sequence state before or after the slot clear.

## 2. Stage setup path

During stage setup, the stage arrays are allocated using the current stage width and height. In the stage setup switch:
- case 3 checks `lBoolean`;
- when true, calls `arVoid()`;
- allocates a new `eIntArrArr[stageWidth][stageHeight]`;
- calls `afVoid()`.

This confirms that entering this setup case while sequence mode is active resets the 15-slot sequence stores and reinitializes the per-cell sequence metadata grid.

A separate world setup helper `awVoid()` allocates `aLongArrArr = new long[12][12]` and `cIntArr = new int[20]`. This is separate from the 15-slot `aLongArr` sequence store.

## 3. Checkpoint save/restore lifecycle

When checkpoint state is captured while `lBoolean` is true:
- `fIntArrArr` snapshots `eIntArrArr`;
- `cLongArr` is allocated if needed and receives a copy of `aLongArr`;
- `dLongArr` is allocated if needed and receives a copy of `bLongArr`;
- associated sequence mode fields are copied into checkpoint fields.

On checkpoint restore while `lBoolean` is true:
- `eIntArrArr` is restored from `fIntArrArr`;
- `aLongArr` is restored from `cLongArr`;
- `bLongArr` is restored from `dLongArr`;
- the corresponding sequence mode fields are restored.

Notably, the shown checkpoint path snapshots `aLongArr` and `bLongArr`, not `cLongArr`/ `dLongArr` as live state. The latter are checkpoint copies. Do not invert these roles in the Android port.

The restore path also restores stage grids and then scans interior stage cells to invoke the auxiliary update helper for qualifying player/foreground values. Checkpoint restoration therefore has broader stage effects than restoring just the 15 slots.

## 4. Mode-entry nuance

The type-19 collision branch calls `arVoid()` only when `lBoolean` is false, then sets `lBoolean = true`. However, `arVoid()` itself is guarded by `if (lBoolean)`, so this particular call does not perform the four-array reset when the mode was false.

This is an important source quirk. Do not simplify it into “arVoid always resets on mode entry.” The initial static allocation and the later active-mode stage setup are distinct lifecycle paths.

## 5. Full object cleanup

The object/resource cleanup path nulls:
- `aLongArr`, `bLongArr`, `cLongArr`, `dLongArr`;
- `eIntArrArr` and other stage grids;
- and resets associated sequence mode fields.

This is object teardown/resource cleanup, not a normal stage transition. The Android implementation should represent teardown as a separate lifecycle operation and must not reuse it as a normal retry/reset.

## 6. Lifecycle contract supported by source

The evidence supports these separate operations:

1. **Process/class initialization:** create the base 15-slot live arrays.
2. **Sequence mode active-stage reset:** when the source setup guard is satisfied, replace all four slot arrays and reset associated mode fields.
3. **Single-slot completion/cancellation:** clear only the selected `aLongArr` slot and apply caller-specific state updates.
4. **Checkpoint capture:** snapshot live sequence arrays and sequence fields when mode is active.
5. **Checkpoint restore:** restore snapshots and stage grids, then perform the source's post-restore auxiliary scan.
6. **Object teardown:** release all arrays and reset mode state.

The source does not support treating pause/resume as a sequence reset. A normal pause/resume should preserve state unless a separate source path explicitly changes it.

## 7. Remaining verification gates

- Identify every stage setup entry into case 3 and its preceding mode transitions.
- Trace `afVoid()` and confirm exactly which sequence-related per-cell fields it initializes.
- Verify that checkpoint arrays always have matching lengths before `System.arraycopy`.
- Establish behavior when checkpoint capture/restore is requested while `lBoolean` changes.
- Add tests for initialization, active-mode reset, single-slot clear, checkpoint round-trip, stage setup, and teardown.
- Ensure the Android model does not use static mutable arrays across independent game sessions.

## 8. Decision

No production code changed. The source lifecycle is now sufficiently mapped to specify separate initialization, reset, checkpoint, and teardown operations, but implementation remains gated on `afVoid()` and source-order regression tests.

Next: **DEV-003CR-11 — afVoid() per-cell initialization and checkpoint invariant audit.**
