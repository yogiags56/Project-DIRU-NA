# DEV-003CR-5 — Collision Helper Side-Effect Classification

**Status:** Direct-call side effects classified; transitive callee audit incomplete  
**Date:** 2026-12-04  
**Pinned source:** `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`  
**File:** `src/main/java/i.java`  
**Method:** `private boolean aBoolean(int n, int n2, final boolean b)`  
**Repository branch:** `dev-003cr-snapshot-provider-boundary`

## 1. Scope

This document distinguishes calls that occur inside the collision helper from
same-named methods called elsewhere in the game loop. Overloads are identified
by their signatures and call context. This is a source audit only; it does not
add a runtime adapter or change gameplay code.

## 2. Calls directly made by the collision helper

| Call in helper | Confirmed behavior from pinned source | Classification |
|---|---|---|
| `arVoid()` | Resets four long arrays and several instance fields used by the type-19 foreground/rail-like sequence, including `xByte`, `alBoolean`, `dqInt`, `drInt`, `dsInt`, `dvInt`, `dwInt`, `dxInt`, `dyInt`, `dzInt`, `dtInt`, and `duInt` | Player/sequence state initialization; not a simple collision flag |
| `aByte(byte, byte, byte, byte)` | Allocates a free slot in `eIntArrArr`-backed sequence state and writes packed fields; initializes two `cByteArrArr` cells to 24 | Stage-associated sequence metadata mutation |
| `mVoid(int, int)` | Finds a sequence slot, clears its packed slot state, clears a player-layer cell, sets `xByte`, and invokes a second overloaded `aByte(...)` | Player-layer and sequence metadata mutation |
| `bVoid(int, int, int)` | Updates packed metadata in `bIntArrArr`; for a specific type-43 case it may clear the player-layer cell and invoke `jVoid(int,int)` | Stage metadata/player-layer mutation |
| `gVoid(int)` | Chooses/sets player animation based on animation state, packed flags, bounds, optional auxiliary-grid value and player-layer below; may set a packed player flag and reset animation timing | Player animation and player-state side effect |

Important overload distinction:
- The collision helper's `bVoid(n6, n7, (byte) 1)` resolves to the
  three-integer overload `bVoid(int,int,int)`. It is not the unrelated
  `bVoid(boolean)` save/state method or the static graphics overload.
- The helper's `aByte(byte,byte,byte,byte)` is not the many-argument
  terrain/metadata overload used by other stage routines.
- `gVoid(int)` is called directly inside the helper in non-probe branches.
  It is therefore not purely an outer caller animation concern.

## 3. Side-effect channels

A correct future evaluation result must keep at least these channels separate:

1. **Movement decision:** helper boolean return and local branch flags.
2. **Player coordinate/packed-state write-back:** `kInt`, `crtPlayerX`,
   `crtPlayerY`, `jInt`, `aWInt`, with probe-specific suppression and
   additional coordinate-update conditions.
3. **Stage grid mutation:** `crtStagePlayerLayer`, `bIntArrArr`,
   `cByteArrArr`, `eIntArrArr`, and foreground cells cleared by branch code.
4. **Sequence/rail state:** long arrays and fields initialized by `arVoid`,
   slot metadata allocated by `aByte`, and state cleared by `mVoid`.
5. **Animation side effects:** `gVoid(int)` and its animation/flag/timing
   updates. These can be triggered by collision branch results and must not
   be dropped if source behavior is to be preserved.
6. **Auxiliary branch result:** the helper's separate local auxiliary flag
   (the caller-visible secondary result channel in the source audit) remains
   distinct from the helper's boolean return.

Do not collapse these channels into one `canMove` boolean or one generic
stage mutation list without preserving ordering and conditions.

## 4. Probe-mode observations

The helper contains direct calls to `arVoid`, `aByte`, `mVoid`, and
`bVoid` in branch bodies guarded by non-probe conditions or reached through
branch-specific flow. `gVoid(int)` calls inside the helper are also guarded
by non-probe conditions in the inspected call sites.

This does not justify treating probe mode as a simple execution of the same
branch with all writes removed: some branches explicitly alter their return
flow based on `b`, and some state is captured/restored locally. The evaluator
must model probe semantics explicitly.

## 5. Transitive call still to audit

`bVoid(int,int,int)` can invoke `jVoid(int,int)` in its type-43 special case.
The body of `jVoid` and any callees it invokes have not yet been fully traced.
Likewise, the helper's many direct array writes and the called sequence methods
need a complete ordered write-set before an atomic Android commit adapter can
be specified.

The next audit must trace:
- `jVoid(int,int)` and its callees;
- all writes made by `gVoid(int)` to animator and player flags/timers;
- exact order of type-19 sequence initialization and slot allocation;
- helper branch writes to foreground, player, packed metadata and auxiliary
  arrays;
- whether each write is reversible, caller-visible, or externally observable.

## 6. Implementation gate

Do not implement a mutation applier for this helper yet. The write-set is not
complete, and sequence/animation state is not represented by the current
stage-state store. Keep unsupported branches fail-closed. The next safe work
item is **DEV-003CR-6 — transitive write-set and ordering audit**.
