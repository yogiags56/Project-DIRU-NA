# DEV-003W10.46 — Animator timeline to draw-command adapter

## Purpose

Connect the source-compatible `DemoSpriteAnimatorTimeline` and parent-aware transform to the existing `DemoSpriteAnimatorDrawCommand` routing without advancing animation state or resolving resources.

## Implementation

Added `DemoSpriteAnimatorDrawCommandBuilder`.

The builder:
- accepts one immutable timeline snapshot;
- returns `NONE` immediately when the sprite is absent;
- resolves world position from one local position and root-to-leaf parent coordinate arrays;
- forwards `crtTime`, animation index, animation-frame index, world coordinates, and flags to the source-compatible draw-command selector;
- does not tick, apply frame offsets, decode metadata, or choose asset IDs.

This preserves the source routing priority: animated frame when `crtTime >= 0`, otherwise module when animation index is nonnegative, otherwise composite frame when animation-frame index is nonnegative.

## Offset ownership

The caller owns frame-offset application through `DemoSpriteAnimatorTransform`. The builder accepts the resulting position and never applies offsets again. This is an explicit guard against double-applying animation-frame offsets.

## Tests

Added tests for absent sprite, active animation routing, negative-time module routing, negative-time composite-frame routing, and invalid inputs.

## Boundaries

The adapter does not own a sprite resource, timeline scheduler, animator parent graph, or Android renderer. It does not claim that the native gameplay runtime currently produces authoritative animator state for every actor.

## Validation

Run Core JVM tests and Android debug APK assembly on the exact branch head. No playable status is claimed.
