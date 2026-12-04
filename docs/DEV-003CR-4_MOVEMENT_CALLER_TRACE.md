# DEV-003CR-4 — Movement Caller Trace for Collision Helper

**Status:** Caller trace documented; full runtime integration still gated  
**Date:** 2026-12-04  
**Reference:** `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`  
**File:** `src/main/java/i.java`  
**Helper:** `private boolean aBoolean(int n, int n2, final boolean b)`

## 1. Ordinary movement call site

The ordinary movement/update path invokes:

```java
aBoolean = this.aBoolean(
    -i.gByteArr[this.lByte],
    -i.gByteArr[this.lByte + 8],
    false);
b = this.isPlayerWithinStageBounds();
if (!aBoolean) {
    break;
}
```

Observed preconditions immediately surrounding the call include:
- `lByte` is selected from the active movement/action state;
- the branch checks the current animation and packed player flags;
- the ordinary call uses `probe=false`;
- the caller separately refreshes `isPlayerWithinStageBounds()` after the helper;
- the caller uses the helper return value to decide whether to continue the movement animation/update path.

Therefore, helper return value and post-call bounds state are separate caller inputs. Do not reduce this call to a single `canMove` flag.

## 2. Probe call site

A separate caller performs directional probes:

```java
boolean b14 = i.crtStagePlayerLayer[this.crtPlayerX][this.crtPlayerY - 1] == 0;
for (int n54 = 1; !b14 && n54 <= 4;
     b14 |= this.aBoolean(i.gByteArr[n54], i.gByteArr[n54 + 8], true), ++n54) {
}
```

Observed semantics:
- The caller probes up to four directions until a condition succeeds.
- These calls use `probe=true`.
- The probe results are accumulated into `b14`; they are not ordinary movement commits.
- The helper itself suppresses multiple write-back and scripted side effects when probe mode is true, but still has branch-specific probe behavior.

The probe caller also has a separate immediate check of the player layer above the player. This means the probe result is not the only source of the final `b14` condition.

## 3. Caller-side state not represented by the current validator enum

The ordinary call uses the current instance fields and static direction arrays:
- `this.lByte` to select the direction vector;
- `i.gByteArr` for x/y direction deltas;
- current animation state from `i.aClassbArr[0].crtAnimationI`;
- packed player flags `this.kInt`;
- helper return value followed by a separate bounds refresh.

The probe caller uses:
- current player coordinates;
- `i.gByteArr` directional deltas;
- current player-layer value directly above the player;
- a maximum of four directional probes;
- `i.aSInt` timer gate before entering the probe loop.

These are caller-context dependencies, not all helper branch requirements. The future runtime request must capture the appropriate call-site context and identify whether it represents ordinary movement or a probe sequence.

## 4. Required orchestration distinction

Do not wire the raw helper boolean directly to `GameSession.MoveAcceptancePolicy`.

A faithful adapter needs at least two explicit operations:
1. **Probe evaluation:** evaluate the probe call with its direction and caller context; do not commit movement or world mutations.
2. **Ordinary movement evaluation:** evaluate the non-probe call, preserve the helper's return channels and mutation intents, refresh/validate bounds as the caller does, then apply only the source-supported state transition.

The probe sequence itself is a caller loop with short-circuit behavior. It must not be represented as one ordinary movement request.

## 5. Remaining trace requirements

Before implementation:
- map the exact declaration and contents of `gByteArr`;
- map the animation fields used by the ordinary caller;
- identify all writes performed by helper callees such as `arVoid`, `aByte`, `mVoid`, `bVoid`, and `gVoid`;
- determine which writes are part of the helper's observable transaction versus unrelated animation/audio/UI effects;
- identify whether caller bounds refresh can differ from helper target bounds;
- add tests for ordinary call, probe call, probe short-circuit, and post-helper bounds refresh.

## 6. Evidence boundary

This trace is based on the pinned source text and confirms the visible call patterns.
It does not prove that every transitive callee side effect has been mapped or that
the Android runtime currently reproduces this behavior. No production policy
or gameplay code is changed in this document.
