# DEV-003W10.49 — Context-scoped sprite resource binding

## Source evidence

This milestone models only bindings explicitly supported by the static source audits pinned to `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`.

Confirmed examples:
- Hero: `/o.f`, chunk 0, animator slot 0; palette selector is save byte 8 minus 4 (AUDIT-006 and AUDIT-008).
- Great Anaconda secondary animator: `/gen1.f`, chunk 0, slot 4, animation 0 (AUDIT-039).
- Encounter slot 5 is reused with different backing resources in different contexts; the context must therefore be part of the key (AUDIT-032).

These are code-provenance bindings, not visual asset labels.

## Implementation

Added `DemoSpriteResourceBinding`:
- records context ID, absolute source resource path, chunk index, legacy slot, palette policy, and optional initial animation index;
- supports no palette, fixed palette, and the audited hero save-byte-minus-four rule;
- rejects invalid identifiers, paths, indices, and negative derived hero palette values;
- represents unknown initial animation as -1 rather than inventing one.

Added `DemoSpriteResourceManifest`:
- immutable manifest keyed by context ID plus legacy slot;
- allows the same numeric slot in different contexts;
- rejects duplicate bindings for the same context/slot;
- fails closed when a required binding is missing.

## Tests

Tests cover hero palette derivation, invalid palette selection, Great Anaconda slot-4 provenance, context-scoped slot reuse, duplicate detection, missing binding behavior, and invalid descriptor construction.

## Explicit non-goals

This is a manifest and identity layer only. It does not open resource files, load archives, decode or cache pixels, infer visual names, decide load masks, implement world selection, or own resource lifecycle. Complete conditional load-mask and unload mapping remain separate audit work.

## Validation

Run Core JVM tests and Android debug APK assembly on the exact commit. CI must pass before marking W10.49 validated.
