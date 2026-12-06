# DEV-003CR-12 — Allocator Domain Correction and Safe Test Scope

**Status:** Source-domain discrepancy identified; implementation intentionally not started  
**Supersedes:** The allocator-domain interpretation in DEV-003CR-11 where it conflicts with the pinned source audit  
**Pinned source:** `kubikaugustyn/DiamondRushSource@215c71d04057d66a1b08419b1a4b1043ae3e0881`  
**Primary evidence:** DIRU-NA-DEV-003AL, DEV-003BY, DEV-003AC, DEV-003Y

## 1. Critical correction

DEV-003CR-11 incorrectly classified the four-argument allocator `aByte(byte, byte, byte, byte)` as a per-cell allocator over `eIntArrArr[x][y]`.

The pinned-source audit in DEV-003AL identifies this exact overload at source lines 15863–15884 as an **instance allocator over the separate `bLongArr` 15-entry long-record array**. It scans zero-based slots 0–14, checks the low four-bit type field, initializes the first free record, and returns its zero-based slot or -1.

Therefore:
- It does not allocate one of 15 nine-bit groups inside a tile's 32-bit `eIntArrArr[x][y]` word.
- It does not write the paired `cByteArrArr[x][y]` and `cByteArrArr[x][y+1]` side effects.
- Its backing store is `bLongArr`, not `eIntArrArr`.
- The 15-slot record domain and the three 9-bit tile groups are separate storage domains.

## 2. Correct storage-domain map

| Domain | Backing store | Indexing | Established role |
|---|---|---|---|
| Packed tile metadata | `eIntArrArr[x][y]` | Stage row/column; three 9-bit groups per cell | Tile metadata fields |
| Auxiliary per-cell state | `cByteArrArr[x][y]` | Stage row/column | Byte side effects of specific tile helpers |
| Object/segment records | `aLongArr[15]` | Source IDs 1–15; converted to array indices | Separate packed object/segment records |
| Controller/movement records | `bLongArr[15]` | Zero-based slots 0–14 | Four-argument allocator's record store |

Do not reuse the tile metadata codec or its field offsets for either long-record table.

## 3. Correct four-argument allocator contract

The audited four-argument overload:
1. Scans `bLongArr` from slot 0 through 14.
2. Reads the low four-bit type at offset 0.
3. Selects the first slot whose type is zero.
4. Writes type 1 at offset 0, width 4.
5. Writes subtype at offset 4, width 2.
6. Writes movement value at offset 6, width 7.
7. Writes the same movement value at offset 27, width 7.
8. Writes the two coordinate values at offsets 13 and 20, width 7 each.
9. Returns the selected zero-based slot; returns -1 if all 15 slots are occupied.

The inspected body does not establish a whole-word clear before writing. Do not add one without further source evidence.

The allocator's call sites include the foreground interaction path, `afVoid()` player-layer-38 scan, and a movement transition. `afVoid()` creates a `bLongArr` record for each selected player-layer-38 cell and increments `duInt`; this count is the number of selected cells, not proof that every allocation succeeded.

## 4. Keep tile helpers separate

Two other helpers have distinct contracts:

- The six-argument `LegacyPackedTileMetadata.write` helper writes a selected field in `eIntArrArr`, then sets `cByteArrArr[x][y]` and `cByteArrArr[x][y+1]` to 24. It validates both cells before mutation.
- The static three-argument packed-group clear helper clears one 9-bit group in `eIntArrArr` and refreshes only `cByteArrArr[x][y]`; it does not update the next cell.

These must not be combined with the four-argument `bLongArr` allocator.

## 5. Checkpoint work remains a separate concern

The checkpoint copy/restore paths for `eIntArrArr`, `aLongArr`, and `bLongArr` should be modeled as one atomic snapshot contract, but their element layouts remain separate. Validate every array's presence, dimensions, and length before any restore write. Reject a malformed snapshot without partially applying it.

The checkpoint contract does not change the allocator's backing-store identity.

## 6. Revised DEV-003CR-12 test plan

Before wiring any allocator into gameplay, implement an isolated pure model for the `bLongArr` allocator and test:

- first-free selection for slots 0–14;
- exact field offsets and widths;
- preservation of unrelated bits in the selected long record;
- correct mirrored movement-value field at offset 27;
- full-capacity result of -1 with all records unchanged;
- no accidental mutation of `eIntArrArr` or `cByteArrArr`;
- zero-based returned slot identity;
- caller behavior when allocation fails, especially paths that discard the return value.

Do not add a `y+1` guard or adjacent-cell write to this allocator; those belong to a different helper.

## 7. Checkpoint and stage lifecycle tests to follow

After the allocator model is independently tested, add:
- checkpoint round-trip for all rows of `eIntArrArr`;
- exact round-trip of all 15 `aLongArr` and `bLongArr` records;
- rejection of missing or mismatched snapshots before mutation;
- stage reset ordering and `afVoid()` behavior;
- deterministic tests for the separate post-restore 3×3 auxiliary pass.

## 8. Decision

DEV-003CR-11 remains preserved as historical trace output, but its claim that the four-argument allocator owns per-cell metadata is superseded by this correction. No production code or gameplay collision behavior is changed in DEV-003CR-12. The next implementation must target `bLongArr`, while tile metadata remains owned by the existing dedicated tile helpers.
