# DEV-003W10.72A — Hero Selector, Animation Cadence & Camera Source Trace

## Pinned source and method

Read-only source candidate: `kubikaugustyn/DiamondRushSource`, commit `215c71d04057d66a1b08419b1a4b1043ae3e0881`.
Primary source: `src/main/java/i.java`; animator implementation: `src/main/java/b_SpriteAnimator.java`.

Static-source tracing only. No original handset/emulator runtime was executed and no proprietary source/assets were copied.

## 1. Hero selector caller map

The central selector is `gVoid(int)` at `i.java:9132`. Confirmed gameplay call sites in the inspected source include:

| Source line | Caller context | Requested selector input |
|---|---|---:|
| 792, 795 | damage handler `hurtHero`; auxiliary/fire state then hurt state | 1000, then 10 |
| 1253 | `cInt()` after animator completion / life-state handling | computed state |
| 1508, 1523 | death/retry branch | 19 |
| 10699 | directional movement state, based on `lByte` | direction index 0–3 |
| 10714, 10718, 10721 | movement/collision state branch | 4–7, 8, or 9 |
| 10727 | adjacent object/action branch | 20 or 22 |
| 10742 | state 5 transition | direction + 12 |
| 10776 | idle/reset branch | direction - 1 |
| 10804 | falling/unsupported-underfoot branch | 11 |
| 10830 | terminal/death condition | 19 |
| 10853 | state transition after movement probe | direction + 3 |
| 11304 | interaction completion | 47 |
| 11578 | successful interaction/object action | direction + 40 |
| 11716 | central animator state-machine result | computed state |
| 11797 | moving entity/player collision transition | 21 or 23 |
| 12298, 12409, 12425, 12431 | secondary movement/collision helper | 0–9 depending on direction and state |
| 15143 | foreground interaction branch | 40 or 48 |

This is a confirmed partial caller map, not yet a proof that every call site across the whole class or every indirect state transition has been captured.

### Selector guard and precedence

The source selector returns without changing the hero animator when:
- the current hero animation is 19;
- auxiliary animator flag `0x4000` is already set;
- movement/state flag `0x800` is set.

Otherwise:
1. The special environment test is evaluated only when the player is strictly inside the stage border.
2. If environment metadata resolves to value 8 or 7, requested IDs 0–9, 11, 24–27 map to `36 + (kInt & 7) - 1`.
3. Otherwise, if the player-object cell below is empty or code 14, the documented 12-entry remapping table is applied.
4. Sentinel 1000 starts auxiliary animator slot 3 at animation 0 and sets `kInt |= 0x4000`; it does not call `setAnimation(1000)` on hero slot 0.
5. Other results call `setAnimation` on hero slot 0.
6. If the pre-selection hero animation differs from the final requested value, `axInt` is set to 70.

The selector in DIRU-NA previously stored sentinel 1000 as its selected hero animation ID even though it correctly left the timeline untouched. This was corrected in commits `26195e7a7b4cef90f53b2e9e8931adce1acbd264` and `98f41ffe5d8f1853caaa951fdb9d2d8d16d2a985`.

A second source-fidelity defect was then found: the native selector did not implement the three early-return guards visible in source lines 9132–9134. It now rejects selection while the current hero animation is 19, while flag `0x4000` is active, or while flag `0x0800` is active. The selector returns the unchanged current hero ID and emits no timeline update, auxiliary request, flags or timer. Implemented in `d438aabe8b1a72cbaeb1cb2a85d258d7f6e53002`, with regression tests in `dd4c3b0b7b22296dfc0071ba85f9595f51167ca8`. CI for these commits is still pending.

## 2. Animation tick cadence

The animator implementation `b_SpriteAnimator.tick()`:
- returns if sprite is null or `crtTime < 0`;
- reads frame duration from sprite metadata;
- does not advance when duration is 0;
- increments elapsed frame time once per call;
- advances one frame when elapsed time reaches the frame duration;
- wraps to frame 0 at the end of the animation.

`b_SpriteAnimator.setAnimation(id)` resets frame index, elapsed time and frame offsets only when the requested ID differs from the current ID.

The hero state-machine method `YVoid()` selects slot 0 or slot 3 depending on `kInt & 0x4000`. It evaluates animation completion and state transitions, and invokes `b.tick()` once at its common tail when its local `b2` gate remains true. Several branches intentionally suppress this tick or exit early. Thus cadence is **one animator tick per eligible YVoid update**, not one tick per Android draw callback and not proven to be every global game update.

`YVoid()` is called from the player update path after movement/state handling. This gives the native port an important ownership rule: the hero timeline must advance in the player simulation update at the equivalent state-machine cadence. The current DIRU-NA coordinator advances its hero timeline unconditionally once per coordinator call; that is a temporary seam, not yet source-equivalent for suppressed branches or auxiliary slot switching.

## 3. Camera-follow source behavior

Normal camera-follow is `aVoid()` at `i.java:11981`. It uses:
- tile size 24 pixels;
- hero X anchor: `crtPlayerX * 24 + jInt * directionX`;
- hero Y anchor: `crtPlayerY * 24 + jInt * directionY + 40`;
- horizontal viewport thresholds: 96 px left and 120 px right of current camera offset;
- vertical thresholds: 96 px above and 160 px below;
- half-delta smoothing via integer shift `>> 1`;
- horizontal maximum: `stageWidth * 24 - 240`;
- vertical maximum: `stageHeight * 24 - 240`;
- rendered camera offsets `aInt/bInt` are synchronized from follow offsets `cInt/dInt` at the end of the normal follow update.

The normal camera follow method is called from the ordinary player update when scripted camera transition is not active and the player is not under a camera-locking interaction object. If a scene controller is active, rendered camera offsets are copied from follow offsets instead.

### Scripted camera transition

The separate transition path is `gBoolean()`, advanced by `agVoid()`:
- moves each axis toward its target by fixed `ckInt) pixels per call, snapping to target on overshoot;
- clamps horizontal offset to [0, stageWidth*24-240];
- clamps vertical offset to [0, stageHeight*24-320+80], equal to stageHeight*24-240;
- when both axes have reached target or a boundary, copies rendered offsets back to follow offsets, sets `axInt=70`, and reports completion.

The inspected door/interaction transition sets target to `playerTile * 24 - 108` on both axes, with speed 5 in that phase; another phase uses speed 8. This is a specific scripted interaction, not a universal camera easing setting.

### Small-stage policy

The original formulas can yield negative maxima for maps smaller than the viewport. The code's ordering may clamp to 0 and then encounter a negative upper bound. The native implementation must define a safe explicit policy (normally zero camera offset for an undersized axis) and test it; do not blindly port the negative maximum.

## 4. Implementation consequences

- Add a source-derived hero-state input provider only after caller state variables and the exact `YVoid()` suppression gate are represented.
- Separate hero slot 0 and auxiliary slot 3. Do not treat 1000 as a real hero animation.
- Expose an explicit animation tick decision from the simulation update. Drawing must never advance it.
- Implement normal camera follow and scripted camera transition as separate deterministic controllers.
- Keep 96/120 and 96/160 threshold asymmetry, 24 px tiles, +40 px Y anchor and per-axis maxima in tests.
- Implement undersized-stage camera bounds as an explicit documented native safety policy.
- Do not yet wire any of these controllers into the Android Activity: full game-state inputs and stage-data providers remain incomplete.

## 5. Test gates and remaining gaps

- [x] Central selector call sites found and grouped by source context (partial inventory).
- [x] Special selector guard, precedence, mapping, and sentinel behavior confirmed.
- [x] Animator frame-time, frame-reset, and looping semantics confirmed.
- [x] Normal camera-follow thresholds, smoothing and bounds confirmed.
- [x] Scripted camera interpolation and one inspected interaction target confirmed.
- [ ] Exhaustively enumerate every selector caller and all indirect paths.
- [ ] Trace `YVoid()` call cadence through the full top-level game update loop and enumerate every tick-suppression branch.
- [ ] Derive a typed native state model for `kInt`, `lByte`, `jInt`, `axInt`, and environment metadata without guessing semantic names.
- [ ] Add synthetic tests for selector guards, every mapping, animation suppression, auxiliary slot lifecycle, frame durations and camera boundaries.
- [ ] Verify camera and animator cadence against original runtime evidence.

**Status:** source tracing has established enough detail to implement isolated selector and camera unit tests, but not enough to claim full gameplay-equivalent animation scheduling or a complete runtime provider.


## 6. Follow-up native selector fidelity fix

- [x] Add the source early-return guard for current hero animation 19.
- [x] Add the source early-return guard for `kInt & 0x4000`.
- [x] Add the source early-return guard for `kInt & 0x0800`.
- [x] Add unit tests asserting rejected requests preserve current hero animation and emit no timer/auxiliary side effects.
- [ ] Verify CI and inspect any test failures before moving to the next provider.

These guards were confirmed directly at source lines 9132–9134. The native selector remains a pure function; it does not mutate the caller's flags or environment.

## 7. YVoid cadence gate and native integration

Pinned source: `i.java` at `215c71d04057d66a1b08419b1a4b1043ae3e0881`, method `YVoid()` lines 11107–11721; player update invokes it at line 10892. Animator implementation: `b_SpriteAnimator.java`, `tick()` lines 96–115.

Confirmed behavior:
- The player update calls `YVoid()` after the ordinary movement/state update path; it is not a render callback.
- `YVoid()` chooses animator slot 0 when `kInt & 0x4000` is clear and slot 3 when it is set.
- `b2` begins true. It becomes false in the completed-animation branches for IDs 20–23 and 30–33, and for completed ID 19 before the death/terminal handler. Those paths skip `b.tick()` for that update.
- The auxiliary slot 3 path returns early while its animation has not ended. Once it ends, the source clears `0x4000` and `0x0800`, derives the next hero state via `cInt()`, and proceeds through the common tick gate for the selected animator.
- In the common tail, `gVoid(n2)` is invoked when a next animation was selected, then `b.tick()` is invoked only when `b2` remains true. The timer `mInt` is decremented independently.
- `b_SpriteAnimator.tick()` itself does nothing for null sprite, negative `crtTime`, or frame duration zero; otherwise it increments elapsed time and advances/wraps the frame when duration is reached.

Native integration committed:
- `HeroAnimationSession.tick(boolean eligible)` now leaves its immutable timeline unchanged when the source gate is false (`9815b7f8a664a64b0668df390d03cf8dae7a93f6`).
- `AndroidGameplayRuntimeCoordinator.tickAndPublish(..., boolean heroAnimationTickEligible)` accepts the explicit decision instead of unconditionally ticking (`801ce497b91a88d928b26c2f637d28dd9daebbb7`).
- Robolectric coordinator test now submits an eligible first tick and an ineligible second tick, asserting the animation state object is unchanged while simulation/frame ticks advance (`538276d120a16f056db355a06da021f45b68348c`).

Important limitation: this is an explicit gate seam, not yet a fully derived source state machine. The caller still supplies the eligibility decision. A native implementation must model all relevant `YVoid()` states and slot-3 lifecycle before it can calculate this boolean itself. The current GameSession does not yet model those legacy states.

## 8. Auxiliary animator resource separation and lifecycle seam

Further source inspection at `i.java:4695–4715` confirms that animator slot 0 and slot 3 do **not** share one sprite resource:
- slot 0 is constructed from the separately decoded `hero` sprite;
- slot 3 is constructed from a separately decoded `fireAnimation` sprite when the optional fire chunk is loaded;
- `YVoid()` selects between these two animator objects using `kInt & 0x4000`.

This exposed an invalid assumption in the first native auxiliary-lifecycle draft: it reused hero metadata for slot 3. Corrected in `c18df355d23421e2a087758ed46d4cbf57aee11e` by adding a constructor that accepts distinct hero and auxiliary metadata. The two-argument constructor remains only as a synthetic-fixture convenience; production integration must pass the independently decoded auxiliary sprite metadata. A regression test using different frame durations was added in `ee63be933a9c24d826e3e28780c6ed8551bb0e0a`.

The native lifecycle currently models:
- independent slot-3 timeline creation at auxiliary animation 0;
- slot-3 ticking only when the explicit YVoid eligibility input is true;
- animation-ended detection before advancing the slot-3 timeline;
- a pending handoff state and requested clear mask `0x4800`;
- explicit `completeAuxiliary(nextHeroAnimation)` handoff, leaving selection of the next hero animation to the caller's state-machine result.

Remaining limitation: optional fire-resource availability is not yet represented as a typed capability; caller must not request sentinel 1000 unless slot 3 has been decoded. The complete source state machine, `cInt()` decision, and production resource wiring remain outstanding. No claim of full runtime equivalence is made.

## 9. Exact auxiliary handoff resolver — cInt()

Pinned source remains `i.java` at `215c71d04057d66a1b08419b1a4b1043ae3e0881`. The no-argument player method `cInt()` is at lines 11724–11736 and is distinct from the unrelated static world-index helper also named `cInt(int)`.

Confirmed behavior after the auxiliary animator finishes:
- If `nByte <= 0`: return hero animation 12, play sound 2, set `aWInt=80`; do not clear `kInt & 0x70`; then reset `lByte=0`.
- If `nByte > 0`: return `(kInt & 0x7) - 1`, clear `kInt & 0x70`, set `bLong=40L`; then reset `lByte=0`.
- The returned animation is passed into `gVoid(n2)` by the common `YVoid()` tail, including the zero-direction result `-1`. The selector call is not skipped merely because the computed direction result is -1; that call can still be meaningful for selector-side state/timer semantics.

Native implementation:
- Added pure `HeroAnimationHandoffResolver.resolve(lives, kInt)` with explicit animation, flag, sound and timer effects (`4a7cf78355a3f587ea997e1e650db9304dbd1251`).
- Added branch tests for depleted lives, positive lives, zero direction and preservation of movement flags in the depleted-lives branch (`4f28a6775b7ae57e6b5a4b771f257e06c6a3a613`, `c300180316eba293d9711f5a509a1237bc8d0b4a`, `461d289301cb283749f2b8c9575dedc7cb416ac1`).
- Added `HeroAnimationSession.completeAuxiliaryFromSource(lives, kInt)` to apply the returned animation and retain side effects as a data result for the gameplay owner (`fd3d70973d8086d671fa8c695b06ca76eed198d7`, `9368589cbf07e2ba9e5e424e4336043318010e28`).

Important boundaries: the resolver does not play sound or mutate GameSession. The caller must apply `kIntAfter`, `lByteAfter`, sound and timer effects atomically in the owning gameplay state. The full legacy `YVoid()` state machine and source-equivalent player life field are not yet represented by GameSession. The auxiliary metadata must still be supplied from the separately decoded fire chunk.

## 10. Optional auxiliary resource guard and lifecycle ownership

Source `gVoid(int)` accesses slot 3 directly when selector result is 1000 (`i.java:9219–9222`). Slot 3 is only constructed when the optional fire chunk is loaded (`i.java:4705–4715`). The native session therefore now accepts a nullable auxiliary metadata resource and rejects a sentinel-1000 request before changing hero state if the fire resource is unavailable (`81ec568607c4d31155116dbcc4bd80ffb47c129f`). It also rejects a new hero selection while the auxiliary animator is active or awaiting handoff, avoiding accidental replacement of slot 3's ownership. Regression tests cover both cases (`205ec1013d33ba0984eff2b4bbd820975f697118`).

The source's slot-3 completion gate is evaluated before the slot-3 tick. Native tests use a synthetic metadata fixture with distinct frame durations to ensure the auxiliary clock uses its own resource metadata. The handoff resolver returns effects as immutable data; sound playback, `aWInt`, `bLong`, `kInt`, and `lByte` remain the responsibility of a future source-equivalent gameplay state owner.

## 11. Zero-direction handoff sentinel limitation

The positive-lives branch of player `cInt()` can return `-1` when `kInt & 0x7 == 0`. Source `YVoid()` still passes this value to `gVoid(-1)`. The current `DemoSpriteAnimationTimeline` represents only non-negative animation-table indices, so directly applying -1 would cause invalid metadata indexing and is not a valid native implementation.

A defensive guard was added to `HeroAnimationSession.completeAuxiliaryFromSource()`: when the resolver returns -1, it throws an explicit `UnsupportedOperationException` **before** changing hero or auxiliary ownership. Regression coverage verifies that slot 3 remains active and completion-pending, and the hero timeline is unchanged (`59841da0ffaa7bb51355b227787606dc105e8af5`, `1970008a8e07e2beb826b681e74036414db983b2`).

This is deliberately a fail-closed boundary, not full source parity. Next work must inspect the selector's default branch for input -1 and decide whether the native model needs a separate invalid/no-animation state or must reproduce the legacy animator's handling of a negative animation ID. Do not clamp -1 to 0 or silently suppress the selector call.
