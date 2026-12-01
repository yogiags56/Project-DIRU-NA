# DIRU-NA — Progress baseline (2026-12-01)

## Overall estimate

**Working estimate: 22% toward the first playable Native Android build.** This is an engineering estimate, not a measured completion percentage. Use a 20–25% confidence band until the first end-to-end gameplay slice exists.

The estimate is weighted by deliverable work, not commit count or number of audit documents. A passing debug APK only proves the application can be assembled; it does not count as a playable game.

## Workstream assessment

| Workstream | Current evidence | Estimate |
|---|---|---:|
| Repository/toolchain/core foundation | Android project, JVM core, CI and debug APK assembly | 90% |
| Source and format research | Many static audits, stage/resource catalogs; several binary formats and full loop remain open | 45% |
| Gameplay runtime architecture | Input/state foundations, movement contracts, opcode plan/evaluator, timed-gate subset | 30% |
| Player movement/collision/interactions | Contracts and partial classifiers; no complete playable movement loop | 15% |
| Resource loading/rendering/animation | Static mapping and animation audits; native runtime pipeline incomplete | 10% |
| Audio, persistence and full lifecycle | Interfaces/planning and source findings; end-to-end integration incomplete | 5% |
| End-to-end gameplay validation/release | No reproducible first playable build or original-runtime parity evidence | 0% |

## What has actually passed

- Core JVM and Android debug APK workflows have passed repeatedly on earlier foundation commits.
- W10.37 timed-gate runtime adapter passed CI on commit `288434f9cdc41af788684da9bca6449bb30066be`.
- W10.38 coordinate snapshot implementation passed workflow #1013 on commit `1eaa1e114684809ba7fda5d4107410831ac8fccf`.
- Latest coordinate-provenance naming changes are committed, but their CI runs are still pending at the time this report was written.

## Critical newly confirmed source provenance

Pinned audit input: `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`.

- Opcode 1 sentinel coordinates come from `i.cInt/dInt`, which are camera-follow offsets. They are not player tile coordinates.
- Opcode 13 sentinel coordinates come from `c.cInt/dInt`, the script controller's own interpolated coordinates.
- The snapshot API now uses `cameraOffsetX/Y` and `scriptInterpolationX/Y` names to preserve that distinction.
- A native session-owned provider that captures both owners in the correct simulation order is still missing.

## Main blockers to first playable build

1. Complete coordinate/session integration and timed script behavior.
2. Complete movement state machine, collision matrix, and entity interactions.
3. Bounded parsers/loaders for stage and visual resources with legally usable fixtures.
4. Native renderer, player/entity animation, camera, and input-to-gameplay loop.
5. Audio, save/checkpoint, death/retry, stage transitions and menus.
6. End-to-end deterministic test stage and device validation.

## Next milestones

- W10.39: coordinate provenance adapter and same-frame integration tests.
- W10.40: opcode 13 script interpolation behavior and lifecycle.
- W10.41: opcode 4 animation behavior and rendering bridge.
- W10.42: full interpreter dispatcher compatibility audit; timed-gate subset must not be mistaken for a full interpreter.
- Then prioritize one end-to-end stage slice rather than expanding isolated opcode coverage indefinitely.

## Progress policy

Raise the overall percentage only when a deliverable is integrated and has reproducible tests. Do not count planned modules, static notes, or APK compilation as gameplay completion.
