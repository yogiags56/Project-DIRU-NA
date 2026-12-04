# DEV-003CR-6 — Transitive Collision Write-Set Audit

**Status:** Partial transitive path traced; integration remains blocked  
**Date:** 2026-12-05  
**Repository base:** `080ec40f9396300c99999c52ed4e0928ca4664a1`  
**Pinned source:** `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`  
**Source file:** `src/main/java/i.java`

## 1. Newly confirmed transitive path

The collision helper can call:

```
collision helper
  -> bVoid(int x, int y, int value)
      -> jVoid(int x, int y)   [type 43 special case]
          -> alVoid()
  -> gVoid(int animation)
```

The `bVoid(int,int,int)` overload is called from the collision helper for
specific branch outcomes. When its first argument is 43 and the packed metadata
low-byte mask satisfies the source condition, it can clear the player-layer
cell and call `jVoid(x,y)`.

## 2. Exact behavior of jVoid(int,int)

The pinned source body performs these operations in order:

1. Reads `crtStageForegrondLayer[x][y]`.
2. Preserves the low 28 bits and sets bit 28 (`0x10000000`).
3. Calls `alVoid()`.

This is not merely a local foreground-cell update because `alVoid()` has
additional global stage effects.

## 3. Exact behavior of alVoid()

The inspected method:

1. Returns immediately when `kByte` is 3, 4, or 5 and `aqInt > 0`.
2. Otherwise, if global `cmInt >= 0`, decrements `mByteArr[cmInt]`.
3. If that counter reaches zero:
   - calls `playSound(8)`;
   - scans the interior of the entire stage;
   - finds foreground cells whose low byte is type 17 and whose packed high
     value matches the completed counter slot;
   - inspects the foreground cell above each match;
   - for type 7 above, updates its packed high byte and sets the matching
     `cByteArrArr` cell to 24 when its high nibble is zero;
   - for types 14 and 33 above, rewrites that foreground cell to its low-byte
     type value.

Thus a collision branch can indirectly decrement a global counter and trigger
a full-stage scan that changes multiple foreground and auxiliary cells. This
write-set is not represented by a local two-cell collision mutation plan.

## 4. gVoid(int) behavior relevant to the transaction

The inspected `gVoid(int)` method reads:
- current player animation;
- packed player flags `kInt`;
- player bounds and coordinates;
- optional `eIntArrArr` value at the current player cell;
- player-layer value below the player.

It may:
- choose a different animation based on auxiliary/player-layer state;
- set a separate actor animation and set packed player flag `0x4000` for
  animation 1000;
- call `setAnimation` on the player actor;
- reset animation timing `axInt` when the animation changes.

This confirms that collision evaluation can produce animation/player-state
effects dependent on a runtime snapshot. These effects need an explicit ordered
intent or an owner-thread action; they cannot be silently omitted.

## 5. Updated transaction boundary

A future collision transaction must model, in source order:

- local collision branch outputs and helper return channels;
- direct player coordinate/packed-state writes;
- direct stage grid writes;
- sequence/rail allocation and reset;
- the conditional `bVoid -> jVoid -> alVoid` global timer and stage-scan path;
- animation selection and timing effects from `gVoid`;
- audio/event intents separately from deterministic state mutation.

A stage-wide scan must either be represented as an explicit deterministic
operation over a single immutable stage revision, or be translated into a
fully captured write-set. It must not be executed halfway through evaluating a
request against mutable live arrays.

## 6. Remaining blockers

This is not yet a complete transitive audit. Still required:
- enumerate every branch call to `bVoid`, `aByte`, `mVoid`, and `gVoid`
  with its exact argument values and guard;
- inspect all helper methods called by `aByte` and `mVoid`;
- map every field/array read and write performed by `alVoid` and its caller
  context, including timer-slot bounds and null/availability assumptions;
- inspect every write in `gVoid` and its actor animation effects;
- identify whether any called methods throw, swallow exceptions, or partially
  mutate arrays before failure;
- preserve the order of writes and events for the source-supported branches.

## 7. Decision

Do not implement or connect a production collision mutation applier yet.
The transitive `alVoid()` path can mutate stage-wide state and emit audio;
the current collision transaction model is not broad enough to represent it.
Keep these branches `UNSUPPORTED` in gameplay until the complete state model,
ordered write-set, and regression tests exist.

Next work item: **DEV-003CR-7 — enumerate direct call sites and argument/guard matrix.**
