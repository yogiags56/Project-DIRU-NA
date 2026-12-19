# Project DIRU-NA Roadmap

This roadmap belongs exclusively to the new source lineage. Previous RVC milestones and build numbers are not carried forward. See [Development Isolation](DEVELOPMENT_ISOLATION.md).

## DIRU-NA-AUDIT-001 — Candidate source audit

- [x] Inventory candidate source tree and dependencies
- [x] Map resource-loading call sites (initial catalog recorded; further binary validation remains open)
- [ ] Identify binary resource formats (`.f`, `.bin`, map data)
- [x] Inventory all language resource filenames (14 locale resources + `lang.xx` fallback; see [LANGUAGE_RESOURCE_CATALOG.md](LANGUAGE_RESOURCE_CATALOG.md))
- [ ] Map game loop, input, collision, animation, and level flow
- [ ] Map persistence/save behavior (including RMS usage)
- [ ] Audit MIDP, Nokia, Siemens, Mascot Micro3D, and M3G APIs actually used
- [x] Set DIRU-NA initial logical viewport baseline to 240×320 portrait (project decision; separate from the archived project's 320×240 target)
- [x] Classify components as retain, adapt, or rewrite (initial classification; see DIRU-NA-AUDIT-001 findings)
- [x] Record licensing/provenance risks (rights remain unresolved; see DIRU-NA-AUDIT-001 findings)
- [ ] Reproduce the desktop build only if dependencies and rights permit

## DIRU-NA-AUDIT-002 — Gameplay and resource specification

**Working document:** [DIRU-NA-AUDIT-002 Gameplay and Resource Specification](DIRU-NA-AUDIT-002_GAMEPLAY_RESOURCE_SPEC.md)

- [ ] Write a complete resource catalog with offsets, dimensions, encoding, and call sites (initial resource call-site catalog exists; binary validation remains open)
- [x] Document sprite and animation decoding at static-source level (binary fixtures and decoder tests remain open)
- [x] Document stage-package outer structure and three tile layers at static-source level (field dictionary and binary validation remain open)
- [ ] Document player state, movement, collision, and interaction rules (spawn marker, direction states, action gating, checkpoint snapshot/restore arrays, partial occupancy predicates, and moving-object code 48 behavior recorded; full state/physics map and semantic tile dictionary remain open)
- [x] Document audio event IDs and priority mapping (container header/payload validation remains open)
- [ ] Define test fixtures from legally usable material
- [x] Record partial entity/foreground initialization effects and generated sprite-chunk slot mappings (semantic entity identities remain unresolved)
- [x] Record logical viewport evidence (candidate source repeatedly uses 240×320; original Nokia orientation still requires confirmation)

### Language-resource scope decision

Language payload changes are deferred until a Native Android APK is verified playable. Keep the existing candidate language inventory as documentation only. Do not import files from the previous Android build. After playable status, audit original Nokia Diamond Rush language resources read-only, subject to provenance and licensing review, then design language selection.

## DIRU-NA-DEV-001 — Native Android foundation

- [ ] Establish Android Gradle project and supported SDK/toolchain
- [ ] Add a platform-independent core module
- [ ] Add application lifecycle and 240×320 portrait presentation shell
- [ ] Add renderer abstraction and logical viewport
- [ ] Add input abstraction
- [ ] Add audio and persistence interfaces
- [ ] Add automated tests and CI checks

## DIRU-NA-DEV-002 — First gameplay reconstruction

- [ ] Implement verified game-state model
- [ ] Implement movement and collision behavior
- [ ] Implement animation/state transitions
- [ ] Load a legally usable test level/resource set
- [ ] Validate behavior against documented reference observations

## Later release direction

- **v1.0:** first playable Native Android release with basic touchscreen controls, retaining the 240×320 portrait logical viewport.
- **v1.1:** About screen, appropriate game attribution, and “Porting by MeongDev” credit, subject to rights review.
- **v1.2:** language selection.
- **v2.0-alpha:** touchscreen UI adaptation while preserving the original visual identity.
- **v2.0:** adaptive aspect ratios and full-screen presentation without stretching gameplay, while preserving the 240×320 logical coordinate system and adapting the viewport/layout around it.

**DIRU-NA baseline decision:** the first implementation and first playable build retain a 240×320 portrait logical resolution. This is an explicit decision for this independent project, informed by the candidate source's repeated 240×320 drawing/camera constants. It does not inherit the archived Native Android project's 320×240 target or build lineage. Future adaptive aspect-ratio support is a later enhancement: preserve the 240×320 gameplay coordinate system, maintain sprite/collision proportions, and adapt viewport/camera/UI for 1:1, 2:1, 3:2, 4:3, 5:4, 16:9, 18:9, and other screen ratios without stretching gameplay.

## DIRU-NA-AUDIT-003 — Nokia MIDlet identity and platform metadata

**Working document:** [DIRU-NA-AUDIT-003 Nokia MIDlet Identity](DIRU-NA-AUDIT-003_NOKIA_MIDLET_IDENTITY.md)

- [x] Inspect candidate resource manifest and compiled-output manifest
- [x] Confirm MIDlet name, vendor, version, profile/configuration, and Nokia-specific attributes
- [x] Inspect MIDlet entry point and Nokia API compatibility namespaces
- [x] Record evidence-based classification as a Nokia-identified J2ME MIDlet package, version 1.1.7
- [ ] Obtain independently sourced original JAR/JAD and compare hashes/manifest for provenance authentication
- [ ] Trace actual Nokia-specific API call sites and determine whether any are required by gameplay
- [ ] Confirm original handset model, physical display characteristics, and distribution channel (not established by manifest alone)





























## DIRU-NA-AUDIT-033 — Sprite animation tables and frame metadata

**Working document:** [DIRU-NA-AUDIT-033 Sprite Animation & Frame Metadata](DIRU-NA-AUDIT-033_SPRITE_ANIMATION_FRAME_METADATA.md)

- [x] Reconstruct f_Sprite metadata section order
- [x] Parse animation metadata for all five encounter chunks
- [x] Extract frame counts and selected animation frame/duration sequences
- [x] Trace b_SpriteAnimator tick, loop, and setAnimation semantics
- [x] Record Great Anaconda constructor-default animation state
- [ ] Trace every encounter animation-selection call site
- [ ] Decode bounding boxes and establish collision semantics
- [ ] Establish game-loop tick frequency and time conversion
- [ ] Resolve sprite slot 7 and its animation resource
- [ ] Add bounded parser and deterministic animation tests
- [ ] Validate sequences against original runtime


## DIRU-NA-AUDIT-032 — Special encounter sprite and animation resource mapping

**Working document:** [DIRU-NA-AUDIT-032 Special Encounter Sprite & Animation Mapping](DIRU-NA-AUDIT-032_SPECIAL_ENCOUNTER_SPRITE_ANIMATION_MAPPING.md)

- [x] Map Falling Torches sprite animator and texture resources
- [x] Map Great Anaconda encounter resource chunks and runtime slots
- [x] Map Evil Teutonic Knight encounter resource chunks and runtime slots
- [x] Map Yetti encounter resource chunks and runtime slots
- [x] Record confirmed initial animation selections
- [x] Identify reused runtime slots and context-dependent asset identities
- [ ] Extract frame counts, durations, offsets, bounding boxes, and animation tables
- [ ] Resolve sprite slot 7 resource origin and complete draw-call map
- [ ] Visually verify encounter entities/effects after provenance review
- [ ] Add asset-manifest consistency tests
- [ ] Validate encounter animation behavior against original runtime


## DIRU-NA-AUDIT-031 — Special-stage mechanics and gameplay configuration

**Working document:** [DIRU-NA-AUDIT-031 Special Stage Mechanics](DIRU-NA-AUDIT-031_SPECIAL_STAGE_MECHANICS.md)

- [x] Extract Falling Torches stage initialization and hazard/update behavior
- [x] Extract Great Anaconda encounter parameters and state-machine behavior
- [x] Extract Evil Teutonic Knight encounter parameters and state-machine behavior
- [x] Extract Yetti encounter parameters and timed stage-layout mutation
- [x] Keep Angkor demo mode separate from regular special encounters
- [ ] Map encounter sprite slots and animation tables
- [ ] Trace exact encounter completion/failure and save-progression effects
- [ ] Resolve undocumented counters and trigger conditions
- [ ] Add deterministic state-machine and collision tests
- [ ] Validate against original runtime and exact target JAR variant


## DIRU-NA-AUDIT-030 — Special-stage identification and cross-resource reconciliation

**Working document:** [DIRU-NA-AUDIT-030 Special Stage Identification & Cross-Resource Reconciliation](DIRU-NA-AUDIT-030_SPECIAL_STAGE_IDENTIFICATION_CROSS_RESOURCE.md)

- [x] Identify source-declared special-stage constants
- [x] Confirm Angkor stage index 13 is a demo stage via constant, launch flow, and dedicated initialization
- [x] Reconcile Angkor stage stream (14) against map/title catalog (13)
- [x] Confirm named special gameplay stages within normal stage ranges
- [x] Keep Siberia/Tibet title mapping entry 14 unresolved; do not synthesize a stage
- [x] Define Native catalog handling for demo-only and special gameplay metadata
- [ ] Verify demo-stage presence/role in the exact target Nokia JAR variant
- [ ] Resolve Siberia stage-index-14 mapping against independent package/runtime evidence
- [ ] Trace world-specific save bounds and demo-stage inclusion
- [ ] Build stage-specific mechanic profiles and runtime validation


## DIRU-NA-AUDIT-029 — World stage-stream binary extraction and inventory

**Working document:** [DIRU-NA-AUDIT-029 World Stage-Stream Binary Inventory](DIRU-NA-AUDIT-029_WORLD_STAGE_STREAM_BINARY_INVENTORY.md)

- [x] Decode /w0.bin, /w1.bin, and /w2.bin
- [x] Reconstruct container prefix, stage count, dimensions, and three-layer payload format
- [x] Inventory all 41 stage records and dimensions
- [x] Verify exact byte consumption with no truncation or trailing bytes
- [x] Reconcile stage-stream counts against map-node and title-mapping counts
- [x] Isolate Angkor extra stage record index 13
- [x] Isolate Tibet/Siberia extra title mapping entry index 14
- [ ] Determine semantic meaning of the leading 0x01 byte
- [ ] Resolve both cross-resource count anomalies
- [ ] Add bounded native parser and malformed-input tests
- [ ] Validate selected stages against original runtime evidence


## DIRU-NA-AUDIT-028 — Secret-node availability and progression flags

**Working document:** [DIRU-NA-AUDIT-028 Secret Node Availability & Progression Flags](DIRU-NA-AUDIT-028_SECRET_NODE_AVAILABILITY_PROGRESSION_FLAGS.md)

- [x] Separate secret-node classification from runtime availability
- [x] Trace node availability initialization from stage flag 0x40
- [x] Trace active route advancement writer of flag 0x40
- [x] Distinguish flag 0x02 from flag 0x40 and result-condition flags
- [x] Trace stage-stream loading structure and its separation from map/title data
- [ ] Decode /w0.bin, /w1.bin, and /w2.bin stage inventories
- [ ] Resolve Tibet/Siberia stage-index-14 mapping anomaly
- [ ] Enumerate all active readers/writers and clear paths for flags 0x40 and 0x02
- [ ] Determine exact prerequisites for every secret node
- [ ] Add progression and stage-stream validation tests
- [ ] Validate against original runtime evidence


## DIRU-NA-AUDIT-027 — Stage ID, title mapping and secret-route correlation

**Working document:** [DIRU-NA-AUDIT-027 Stage Title & Secret Route Correlation](DIRU-NA-AUDIT-027_STAGE_TITLE_SECRET_ROUTE_CORRELATION.md)

- [x] Trace generated normal, secret, and intro title ranges
- [x] Extract per-world stage-title mapping arrays
- [x] Cross-reference all 40 map nodes with generated localized title numbers
- [x] Confirm secondary field value 1 maps to Secret stage titles in all three maps
- [x] Record the unresolved extra Tibet/Siberia mapping entry at stage index 14
- [ ] Trace exact secret-stage unlock prerequisites and stage flag lifecycle
- [ ] Reconcile map/title arrays with /w0.bin, /w1.bin, /w2.bin stage streams
- [ ] Verify localized text indices 66, 62, and 31 against language resources
- [ ] Validate secret-stage availability and navigation against original runtime


## DIRU-NA-AUDIT-026 — Binary world-map extraction and topology validation

**Working document:** [DIRU-NA-AUDIT-026 Binary World Map Extraction & Topology](DIRU-NA-AUDIT-026_BINARY_WORLD_MAP_EXTRACTION_TOPOLOGY.md)

- [x] Decode all three map resources from the pinned read-only source candidate
- [x] Confirm exact payload lengths and record counts
- [x] Reconstruct per-world node coordinates, stage IDs, and neighbor lists
- [x] Validate unique node coordinates and 12×12 grid bounds
- [x] Validate neighbor references, reciprocal edges, and graph connectivity
- [x] Correct AUDIT-025 record layout: five fixed bytes per node, not six
- [ ] Determine semantic meaning of secondary field values, especially value 1
- [ ] Correlate stage IDs with title mappings and actual stage streams
- [ ] Complete directional tie-break analysis using real neighbor ordering
- [ ] Identify node sprite frames and validate visual classes
- [ ] Add automated parser and topology fixtures/tests
- [ ] Validate map navigation against original runtime evidence


## DIRU-NA-AUDIT-025 — World-map resource records and node construction

**Working document:** [DIRU-NA-AUDIT-025 World Map Resource & Node Construction](DIRU-NA-AUDIT-025_WORLD_MAP_RESOURCE_NODE_CONSTRUCTION.md)

- [x] Identify three world-map resource paths
- [x] Trace binary envelope: 16-bit little-endian payload length and 1-byte record count
- [x] Reconstruct node record field order and widths
- [x] Trace record fields into packed-long node bits
- [x] Confirm 12×12 grid allocation and direct X/Y indexing
- [x] Separate map topology from stage gameplay resources and save records
- [ ] Decode each binary map resource and publish node/edge inventories
- [ ] Validate coordinates, neighbor counts, graph references, duplicates, and connectivity
- [ ] Determine full semantics of packed classification fields
- [ ] Identify secret-stage nodes and prerequisites
- [ ] Add robust map parser tests
- [ ] Validate against original runtime evidence


## DIRU-NA-AUDIT-024 — World-map node states, directional selection and route animation

**Working document:** [DIRU-NA-AUDIT-024 Node States, Directional Selection & Route Animation](DIRU-NA-AUDIT-024_NODE_STATES_DIRECTIONAL_SELECTION_ROUTE_ANIMATION.md)

- [x] Record observed values and uses of packed node field bits 0–2
- [x] Record observed values and uses of secondary field bits 3–5
- [x] Trace directional candidate filtering over explicit neighbor coordinates
- [x] Record partial multiple-candidate selection behavior
- [x] Trace qualifying higher-index neighbor progression and flag 0x40 writes
- [x] Separate route marker animation state from persistent graph state
- [ ] Complete semantics for every low-field value
- [ ] Reconstruct exact directional tie-break algorithm
- [ ] Trace full lifecycle of stage flag 0x40
- [ ] Establish secret-stage node encoding and prerequisites
- [ ] Identify node sprite frames from legally usable resources
- [ ] Add deterministic direction, graph, and progression tests
- [ ] Validate against original runtime evidence


## DIRU-NA-AUDIT-023 — Packed world-map format and route graph reconstruction

**Working document:** [DIRU-NA-AUDIT-023 Packed World Map & Route Graph](DIRU-NA-AUDIT-023_PACKED_WORLD_MAP_ROUTE_GRAPH.md)

- [x] Confirm 12×12 packed-long node grid and empty-cell convention
- [x] Identify stage-index field at bits 6–10
- [x] Identify neighbor-count field at bits 11–13
- [x] Trace repeated 4-bit neighbor x/y coordinate pairs from bit 14
- [x] Trace graph-based neighbor traversal and route advancement
- [x] Record partial low-field state uses and 240×320 map coordinate constants
- [ ] Determine complete semantics of low fields 0–2 and 3–5
- [ ] Validate maximum neighbor count and 64-bit packing boundary
- [ ] Complete directional neighbor selection and tie-breaking analysis
- [ ] Decode secret-stage node encoding and prerequisites
- [ ] Identify source/provenance of generated 12×12 node array
- [ ] Add packed-node parser and graph-validation tests
- [ ] Validate topology and route rendering against original runtime


## DIRU-NA-AUDIT-022 — Stage result flags, route advancement and secret-stage evidence

**Working document:** [DIRU-NA-AUDIT-022 Stage Result Flags, Route & Secret Stages](DIRU-NA-AUDIT-022_STAGE_RESULT_FLAGS_ROUTE_SECRET_STAGES.md)

- [x] Trace stage result flag snapshot and one-time award checks
- [x] Record result-condition bits 0x04, 0x08, 0x10, and 0x20
- [x] Trace bit 0x02 use in result commit and stage/map state
- [x] Trace bit 0x40 writes during progression advancement
- [x] Distinguish coordinate collectible persistence from result flags
- [x] Confirm secret-stage title generation
- [ ] Enumerate all readers/writers of stage flag bits
- [ ] Decode packed node state and relate it to stage flags
- [ ] Trace all progression-index transitions and branching paths
- [ ] Establish exact secret-stage prerequisites
- [ ] Add deterministic progression and persistence tests
- [ ] Validate against original runtime evidence


## DIRU-NA-AUDIT-021 — World map, stage selection and stage unlock conditions

**Working document:** [DIRU-NA-AUDIT-021 World Map, Stage Selection & Unlocks](DIRU-NA-AUDIT-021_WORLD_MAP_STAGE_SELECTION_UNLOCKS.md)

- [x] Record per-world stage-title mapping entries and indices
- [x] Trace regular, secret, and intro-stage title generation
- [x] Identify 12×12 packed world-map node grid
- [x] Trace selected node title and current/target counter display
- [x] Record per-world save offsets and stage-record structure
- [x] Trace coordinate-pair collection persistence
- [x] Record observed stage-result flag writes and world-specific stage-index clamping
- [ ] Decode complete packed world-map node schema
- [ ] Trace all stage flag bit semantics and secret-stage prerequisites
- [ ] Reconcile stage-title indices with actual world stage counts
- [ ] Extract map node coordinates, routes, and marker animation
- [ ] Add deterministic map, unlock, and persistence tests
- [ ] Validate against original runtime evidence


## DIRU-NA-AUDIT-020 — World seal menu, unlock conditions and world entry

**Working document:** [DIRU-NA-AUDIT-020 World Seal, Unlock & Stage Progression](DIRU-NA-AUDIT-020_WORLD_SEAL_UNLOCK_STAGE_PROGRESSION.md)

- [x] Record four seal-menu destinations
- [x] Confirm red-gem requirements: Angkor 0, Bavaria 10, Siberia 25
- [x] Trace unlock eligibility helper and locked/unlocked prompts
- [x] Reconstruct directional navigation graph
- [x] Trace world-entry state transitions and stage reset behavior
- [x] Record save-byte-1 Bavaria/Siberia unlock flag writes
- [x] Confirm world entry does not deduct red gems in inspected path
- [ ] Complete save-byte-1 and per-world stage progression semantics
- [ ] Confirm Angkor selected-stage retention behavior
- [ ] Map exact seal menu assets and localization strings
- [ ] Add deterministic menu/unlock/world-entry tests
- [ ] Validate against original runtime evidence


## DIRU-NA-AUDIT-019 — Gem counters, jacket palette state and world progression

**Working document:** [DIRU-NA-AUDIT-019 Gem Counters, Jacket Palette & World Progression](DIRU-NA-AUDIT-019_GEM_COUNTERS_JACKET_PALETTE_WORLD_PROGRESSION.md)

- [x] Confirm separate violet-gem and red-gem balances
- [x] Trace code-2 counter into red-gem balance
- [x] Trace code-41 quantity counter into violet-gem balance
- [x] Trace shop and world-price configuration
- [x] Trace save-byte-8 into jacket progression and hero palette
- [x] Trace save-byte-9 world/story progression thresholds
- [ ] Decode and identify visible jacket palette variants
- [ ] Distinguish jacket ownership from equipped selection
- [ ] Complete save-byte-9 state mapping and special-object semantics
- [ ] Identify exact pickup visuals and remaining collectible counters
- [ ] Add deterministic economy, jacket and progression tests
- [ ] Validate against original runtime evidence


## DIRU-NA-AUDIT-018 — Shop jackets, hero palette and progression-item state

**Working document:** [DIRU-NA-AUDIT-018 Shop Jackets, Hero Palette & Progression](DIRU-NA-AUDIT-018_SHOP_JACKETS_HERO_PALETTE_PROGRESSION.md)

- [x] Confirm four shop entries are documented as jackets
- [x] Record configured violet-gem prices: 150, 400, 1,000, 3,000
- [x] Trace ownership threshold written to save byte 8
- [x] Trace save byte 8 into hero palette selection
- [x] Distinguish jacket currency from red-gem world-unlock currency
- [x] Record save-byte-9 ambiguity and progression writes
- [ ] Identify visible colors/names of all four jacket palettes
- [ ] Complete save-byte-8 and save-byte-9 reader/writer trace
- [ ] Trace potion pickup, consumption, duration, and effect
- [ ] Map violet-gem pickup IDs and counter increments
- [ ] Add deterministic shop, palette, and persistence tests
- [ ] Validate against original runtime evidence


## DIRU-NA-AUDIT-017 — Collectibles, currency, shop and item progression

**Working document:** [DIRU-NA-AUDIT-017 Collectibles, Currency, Shop & Items](DIRU-NA-AUDIT-017_COLLECTIBLES_CURRENCY_SHOP_ITEMS.md)

- [x] Trace stage-result counters and target comparisons
- [x] Record selected pickup-to-counter effects
- [x] Identify red-diamond world-unlock balance at save offsets 6–7
- [x] Distinguish shop balance at save offsets 4–5
- [x] Trace four-entry shop selection, affordability, ownership check, and purchase persistence
- [x] Record unresolved save-byte-9 / blue-potion interpretation
- [ ] Verify collectible category labels from language resources
- [ ] Trace all counter writers/readers and pickup visual mappings
- [ ] Identify all shop items and gameplay effects
- [ ] Trace potion pickup, inventory, consumption, and effect
- [ ] Add deterministic inventory, currency, shop, and persistence tests
- [ ] Validate against original runtime evidence


## DIRU-NA-AUDIT-016 — Water-related tiles, potion resource flags and environmental damage

**Working document:** [DIRU-NA-AUDIT-016 Water, Potion & Environmental Hazards](DIRU-NA-AUDIT-016_WATER_POTION_ENVIRONMENTAL_HAZARDS.md)

- [x] Trace foreground code-8/code-9 preprocessing distinction
- [x] Trace water-related stage feature flags
- [x] Trace conditional chunk-28 loading and texture slots 24/25
- [x] Record confirmed environmental damage call examples
- [x] Document unsupported assumptions about swimming, oxygen, and drowning
- [ ] Trace all feature-flag and texture-slot references
- [ ] Trace potion pickup, inventory, consumption, and gameplay effect
- [ ] Trace player movement/collision on foreground codes 8 and 9
- [ ] Determine whether breathing/underwater timers exist
- [ ] Validate water tile and potion semantics against original runtime evidence


## DIRU-NA-AUDIT-015 — Object pushing, falling entities and environmental interaction

**Working document:** [DIRU-NA-AUDIT-015 Object Pushing, Falling & Environment](DIRU-NA-AUDIT-015_OBJECT_PUSHING_FALLING_ENVIRONMENT.md)

- [x] Trace code-48 multi-cell object initialization
- [x] Record selected ordinary object push branches
- [x] Trace two-cell code-48 push destination and occupancy checks
- [x] Record code-46 timed downward movement and state transitions
- [x] Record foreground code-3 timed interaction with player/entities
- [x] Document native atomic multi-cell movement requirements
- [ ] Trace code-48 helper methods and complete lifecycle
- [ ] Complete movable/falling entity update catalog
- [ ] Map per-cell timer arrays and metadata semantics
- [ ] Build complete pushability/support/collision matrix
- [ ] Add deterministic object-physics tests and runtime validation


## DIRU-NA-AUDIT-014 — Player movement, collision and tile interaction

**Working document:** [DIRU-NA-AUDIT-014 Player Movement, Collision & Tile Interaction](DIRU-NA-AUDIT-014_PLAYER_MOVEMENT_COLLISION_TILE_INTERACTION.md)

- [x] Record directional input mapping and committed movement direction
- [x] Document separation of tile coordinates and sub-tile movement progress
- [x] Record movement eligibility gates and direction-vector use
- [x] Document examples of metadata-dependent collision behavior
- [x] Trace checkpoint confirm action and selected context-sensitive interactions
- [x] Record camera synchronization with interpolated player position
- [ ] Complete movement helper and all movement-progress transitions
- [ ] Build full collision and interaction matrix
- [ ] Trace pushing, climbing, swimming, doors, ladders, and hazards
- [ ] Add deterministic movement/collision/action tests
- [ ] Validate against original runtime evidence


## DIRU-NA-AUDIT-013 — Player spawn, camera system and movement initialization

**Working document:** [DIRU-NA-AUDIT-013 Player Spawn, Camera & Movement](DIRU-NA-AUDIT-013_PLAYER_SPAWN_CAMERA_MOVEMENT.md)

- [x] Trace player-start marker 79 and initial logical coordinates
- [x] Record the 24-pixel tile coordinate model
- [x] Trace normal camera-follow offsets, thresholds, and bounds
- [x] Trace scripted camera transition interpolation
- [x] Identify shared keyboard input bitmask
- [ ] Trace all uses of the spawn marker's retained X coordinate
- [ ] Complete movement interpolation and key-to-action mapping
- [ ] Trace camera update cadence and all scripted camera entry points
- [ ] Define and test small-stage camera bounds
- [ ] Add deterministic spawn, camera, and input-equivalence tests
- [ ] Validate against original runtime evidence


## DIRU-NA-AUDIT-012 — Stage loading, gameplay initialization and resource lifecycle

**Working document:** [DIRU-NA-AUDIT-012 Stage Loading & Gameplay Initialization](DIRU-NA-AUDIT-012_STAGE_LOADING_GAMEPLAY_INITIALIZATION.md)

- [x] Trace incremental initialization steps 7–10
- [x] Record world stage-file selection and binary stage header
- [x] Document extraction of player/object, background, and foreground layers
- [x] Record selected tile preprocessing transformations
- [x] Record selected resource loading and world-map cleanup paths
- [x] Identify parser robustness risks in single read/skip calls and unchecked dimensions
- [ ] Complete all initialization steps and conditional branches
- [ ] Complete tile preprocessing and spawn/camera ordering
- [ ] Map resource load masks, ownership, and all unload paths
- [ ] Add synthetic parser and lifecycle tests
- [ ] Validate stage entry against original runtime evidence


## DIRU-NA-AUDIT-011 — Main menu, world selection and stage selection

**Working document:** [DIRU-NA-AUDIT-011 Main Menu, World & Stage Selection](DIRU-NA-AUDIT-011_MAIN_MENU_WORLD_STAGE_SELECTION.md)

- [x] Trace title/menu input routine and confirm/cancel behavior
- [x] Identify three world indices and corresponding map resource filenames
- [x] Trace seal/world unlock threshold checks
- [x] Trace transition into world-map preparation states 15 and 21
- [x] Record map-node and stage-progress reconciliation fields
- [ ] Complete menu layout/options and cursor movement
- [ ] Trace exact map-node selection and stage-launch route
- [ ] Resolve world seal names versus map resource names
- [ ] Decode stage flag bits and progression helper semantics
- [ ] Add deterministic selection/unlock tests and runtime validation


## DIRU-NA-AUDIT-010 — Game state machine and screen transitions

**Working document:** [DIRU-NA-AUDIT-010 Game State & Screen Transitions](DIRU-NA-AUDIT-010_GAME_STATE_SCREEN_TRANSITIONS.md)

- [x] Identify the global game-flow state field and initialization
- [x] Record partial state roles supported by inspected update/input/paint paths
- [x] Trace the incremental world-map/resource preparation state
- [x] Trace credits screen loading, scrolling, and return path
- [x] Record selected input and lifecycle state routing
- [ ] Enumerate all state writes and map every state value
- [ ] Complete title, world-selection, and stage-selection navigation
- [ ] Trace terminal game-over presentation and retry transitions
- [ ] Complete pause/resume and lifecycle behavior
- [ ] Build deterministic state-transition tests and validate against runtime evidence


## DIRU-NA-AUDIT-009 — Damage, death, retry and checkpoint reconstruction

**Working document:** [DIRU-NA-AUDIT-009 Damage, Death, Retry & Checkpoint](DIRU-NA-AUDIT-009_DAMAGE_DEATH_RETRY_CHECKPOINT.md)

- [x] Inspect damage-handler gates, state-bit updates, and animation requests
- [x] Record observed damage argument patterns without assigning unsupported meanings
- [x] Trace checkpoint snapshot contents and in-memory persistence boundary
- [x] Trace checkpoint activation and restore sequence
- [x] Trace retry-count decrement and exhausted-retry state branch
- [ ] Trace all writers/readers for damage, retry, and counter fields
- [ ] Complete death animation and global state-transition graph
- [ ] Identify exact checkpoint-save trigger conditions
- [ ] Build deterministic damage/checkpoint/retry tests
- [ ] Validate behavior against original runtime evidence


## DIRU-NA-AUDIT-008 — Hero animation and movement state reconstruction

**Working document:** [DIRU-NA-AUDIT-008 Hero Animation & Movement State](DIRU-NA-AUDIT-008_HERO_ANIMATION_MOVEMENT_STATE.md)

- [x] Trace hero sprite resource, chunk, and palette selection
- [x] Inspect central hero animation selector and environment-dependent overrides
- [x] Record special auxiliary animator path
- [x] Separate hero animator timeline from nearby entity update logic
- [ ] Trace all callers of the hero animation selector and assign state names only where proven
- [ ] Complete hero movement and scripted-state mapping
- [ ] Trace damage, death, retry, and checkpoint animation transitions
- [ ] Complete hero draw/tick lifecycle and offset behavior
- [ ] Create deterministic hero state-transition fixtures
- [ ] Validate animation behavior against original runtime evidence


## DIRU-NA-AUDIT-007 — Entity animation and state mapping

**Working document:** [DIRU-NA-AUDIT-007 Entity Animation & State Mapping](DIRU-NA-AUDIT-007_ENTITY_ANIMATION_STATE_MAPPING.md)

- [x] Record multi-pass stage rendering structure at static-source level
- [x] Map selected foreground codes to sprite slots and animation/frame selection
- [x] Map selected object-layer codes to sprite slots and animation/frame selection
- [x] Record examples of per-cell animation progression and completion side effects
- [ ] Complete hero animation state mapping
- [ ] Complete enemy AI and animation mapping
- [ ] Complete object/entity codes 0–79 state and animation mapping
- [ ] Trace all per-cell state arrays and reset/restore behavior
- [ ] Create deterministic synthetic animation/state tests
- [ ] Validate render ordering and behavior against original runtime evidence


## DIRU-NA-AUDIT-006 — Sprite resource mapping and animation reconstruction

**Working document:** [DIRU-NA-AUDIT-006 Sprite Resource Mapping](DIRU-NA-AUDIT-006_SPRITE_RESOURCE_MAPPING.md)

- [x] Document sprite parser sections, palette formats, and encoded module formats at static-source level
- [x] Document module-to-frame composition and animation timing behavior
- [x] Map selected generated-resource chunks to runtime sprite slots and texture arrays
- [x] Map selected `cm.f`, UI, hero, and other directly loaded sprite resources
- [ ] Complete conditional load-mask, palette, world, and resource-lifetime mapping
- [ ] Identify visual meaning of sprite slots and animation indices using legally usable fixtures
- [ ] Validate decoder formats, offsets, flips, frame bounds, and animation timing with synthetic fixtures
- [ ] Trace hero/enemy/object state-to-animation transitions
- [ ] Confirm unresolved chunk boundaries and compare with original handset/runtime evidence


## DIRU-NA-AUDIT-004 — Gameplay state machine and movement reconstruction

**Working document:** [DIRU-NA-AUDIT-004 Gameplay State & Movement](DIRU-NA-AUDIT-004_GAMEPLAY_STATE_MOVEMENT.md)

- [x] Document main loop timing and input bitmask capture at static-source level
- [x] Document four-direction input mapping and 24-unit tile coordinate model
- [x] Trace movement interpolation and animation selection paths
- [x] Record partial foreground/object-layer collision and push behavior
- [x] Trace damage handler, manual respawn, retry transition, and checkpoint snapshot boundary
- [x] Record camera-follow coordinate relationship
- [ ] Complete direction vector and animation-index dictionary
- [ ] Trace status/retry counters to UI and save/load call sites before assigning semantic labels
- [ ] Complete tile-code dictionary using legally usable visual/resource fixtures
- [ ] Trace all damage sources, scripted exits, and special movement states
- [ ] Create deterministic movement/collision/checkpoint test fixtures
- [ ] Validate gameplay timing and behavior against original handset/runtime evidence


## DIRU-NA-AUDIT-005 — Tile and entity dictionary reconstruction

**Working document:** [DIRU-NA-AUDIT-005 Tile & Entity Dictionary](DIRU-NA-AUDIT-005_TILE_ENTITY_DICTIONARY.md)

- [x] Confirm three world map resources and stage header/layer layout
- [x] Document player/object, background, and foreground layer roles
- [x] Record partial foreground code catalog from initialization, collision, and rendering branches
- [x] Record partial object/entity code catalog and confirmed player-start/checkpoint/door/multi-cell behaviors
- [x] Document sprite parser structure and animation composition model
- [x] Record partial sprite-slot to file/chunk/palette mapping (see AUDIT-006; visual identities and conditional paths remain open)
- [ ] Validate all image decoder formats and malformed-input behavior
- [ ] Correlate tile/entity codes with visual sprite frames using permitted fixtures
- [ ] Trace dynamic entity updates and remaining puzzle/hazard/collectible behaviors
- [ ] Build synthetic map and sprite parser fixtures
- [ ] Validate against original Nokia package/runtime evidence



## Proposed next milestone — DEV-003CS

**Proposal:** [DEV-003CS — Gameplay State Snapshot Model & Provider Foundation](DEV-003CS_GAMEPLAY_STATE_SNAPSHOT_PROVIDER_FOUNDATION.md)

This proposal follows the DEV-003CR source-level exit gate. It is not marked approved or complete. Its purpose is to connect the checkpoint boundary to a real gameplay-owned state model only after an authoritative gameplay owner and its thread are implemented. It defines evidence-backed persisted-field mapping, immutable capture, owner-thread restore, deterministic tests, and safe lifecycle save requests. The README still marks the first reproducible gameplay milestone incomplete, so production provider integration is gated on that prerequisite.

Project-owner approval is required before treating this proposal as the official DEV-003CS scope.


### DEV-003CS progress

- [x] CS-1 — Gameplay state ownership and lifecycle boundary documented (architecture/evidence only; no production owner implemented).
- [~] CS-2 — Evidence-backed persisted-field matrix (initial evidence draft committed; field-by-field source trace and review remain).
- [ ] CS-3 — Native gameplay state model seam (depends on first reproducible gameplay owner in DEV-002).
- [ ] CS-4 — Immutable snapshot provider.
- [ ] CS-5 — Provider and restore tests.
- [ ] CS-6 — Lifecycle request integration.
- [ ] CS-7 — CI and documentation acceptance.



## DIRU-NA-DEV-002D — First Playable Vertical Slice Contract

**Working document:** [First Playable Vertical Slice Contract](DIRU-NA-DEV-002D_FIRST_PLAYABLE_VERTICAL_SLICE_CONTRACT.md)

- [x] Define single-writer gameplay owner boundary and immutable render projection
- [x] Define minimum player/stage state and deterministic tick responsibilities
- [x] Record audited direction priority, tile deltas, and ordinary interpolation contract
- [x] Define unsupported-branch fail-closed behavior and atomic no-mutation rule
- [x] Define synthetic-stage vertical-slice acceptance tests and exit evidence
- [ ] Implement platform-independent gameplay owner and validated stage model
- [ ] Implement the first explicitly supported collision subset and typed outcomes
- [ ] Add deterministic end-to-end simulation tests and synthetic fixture
- [ ] Integrate the gameplay shell and record manual device/emulator verification

**Status:** Contract committed; implementation not started. This does not mark DEV-002 complete and does not change the README playable milestone status.




## DEV-002E — Stage Model & Ordinary Movement Primitive (implementation increment)

- [x] Add immutable validated three-layer StageGrid with defensive copies and checked bounds
- [x] Add isolated ordinary movement interpolation clock (18→12→6→0)
- [x] Add JVM tests for layer validation/copying, bounds, overflow and movement clock
- [ ] Add platform-independent single-writer GameSession owner
- [ ] Add player logical state and immutable render projection
- [ ] Integrate input dispatcher with owner tick without bypassing state gates
- [ ] Add explicitly supported collision gate and typed no-commit outcomes
- [ ] Add deterministic synthetic-stage movement integration tests

**Status:** First core primitives committed; no gameplay owner or playable stage yet.




## DEV-002F — Single-writer GameSession foundation (implementation increment)

- [x] Add immutable PlayerMotionState projection
- [x] Add immutable GameplayRenderSnapshot
- [x] Add platform-independent GameSession owner-thread boundary
- [x] Connect LegacyInputDispatcher to deterministic session ticks
- [x] Reject out-of-bounds targets before collision policy invocation
- [x] Fail closed when collision policy is missing or unsupported
- [x] Commit logical tile coordinates only after explicit ACCEPTED policy result
- [x] Add unit tests for blocked/unsupported no-mutation, accepted movement, interpolation, bounds, and thread ownership
- [ ] Implement a source-derived collision policy; do not use the test double as production behavior
- [ ] Integrate supported player-layer/foreground branch evaluation and typed outcomes
- [ ] Add deterministic synthetic-stage end-to-end tests with actual collision fixtures
- [ ] Connect render snapshot to Android gameplay shell

**Status:** GameSession foundation committed; production collision evaluator and playable stage remain incomplete.




## DEV-002G — Collision Grid Capture Bridge

- [x] Add read-only LegacyCollisionGridView adapter for StageGrid
- [x] Require explicit packed-metadata layer; never infer it from background values
- [x] Preserve optional auxiliary-layer absence distinctly from zero-valued data
- [x] Defensively copy metadata/auxiliary data and guard all reads by stage bounds
- [x] Add six adapter tests for layer mapping, missing metadata, optional data, copies and bounds
- [ ] Add a branch-capture facade that validates context and required samples as one request
- [ ] Add source-derived typed collision outcome composer without reducing b2/b3/probe/writeback to one boolean
- [ ] Add transactional application of only fully supported collision decisions
- [ ] Connect production collision policy to GameSession after golden fixtures pass

**Status:** Collision data bridge committed; collision outcome evaluation remains incomplete.


## DIRU-NA-DEV-003W10.4 — Demo archive parser contract

**Working document:** [Demo Archive Parser Contract](DEV-003W10-4_DEMO_ARCHIVE_PARSER_CONTRACT.md)

- [x] Define bounded `demo.f` tagged-chunk reader contract
- [x] Define bounded `demoSpr.bin` sprite-archive reader contract
- [x] Specify fail-closed parse outcomes and overflow-safe bounds rules
- [x] Define synthetic binary fixture matrix and parser ownership boundary
- [x] Verify exact source byte order and signedness for archive fields against pinned decompiled source
- [x] Implement bounded inner `demo.f` tagged-chunk reader with first-match compatibility
- [x] Implement bounded `demoSpr.bin` reader with duplicate/missing-ID handling
- [x] Add synthetic malformed-input, ordering, and defensive-copy tests
- [x] Parse selected payload sprite-ID header with signed-short index validation
- [x] Preserve script-record tail as opaque bounded bytes
- [x] Add synthetic tests for count, IDs, duplicates, ordering, truncation, and immutability
- [ ] Validate core tests and Android build in GitHub Actions

**Status:** Inner archive readers and selected-payload header reader committed; CI verification is pending. Outer resource-directory parsing, script-record decoding, interpreter execution, shared sprite cache ownership, and gameplay integration remain deferred.


## DIRU-NA-DEV-003W10.7 — Demo script record layout audit

- [x] Trace top-level script buffer count and framing
- [x] Enumerate observed fixed-size opcode operands and wire sizes
- [x] Identify variable-length text and 24-bit integer forms
- [x] Document opcode 0 group packing and child length table
- [x] Record unsupported opcode and malformed-input fail-closed policy
- [x] Separate source-proven one-level group behavior from unproven recursive nesting
- [ ] Implement bounded wire-record decoder and synthetic fixtures (DEV-003W10.8)

**Status:** Static source audit committed. No record decoder, interpreter execution, stage mutation, or rendering integration is included.


## DIRU-NA-DEV-003W10.8 — Bounded demo script record decoder

- [x] Implement bounded top-level record count parsing
- [x] Decode verified fixed-width opcodes and little-endian operands
- [x] Decode opcode 2 and opcode 27 variable-length payloads
- [x] Decode opcode 18 24-bit little-endian integer
- [x] Decode one-level opcode 0 groups
- [x] Preserve raw wire bytes, typed operands, data, and offsets
- [x] Reject unknown opcodes, nested groups, truncation, invalid counts, and trailing bytes
- [x] Add synthetic fixtures for opcode coverage, groups, malformed input, and defensive copies
- [ ] Run core JVM tests and Android build in CI

**Status:** Bounded decoder and synthetic tests committed. Semantic opcode mapping, legacy normalized-record reconstruction, interpreter execution, and gameplay integration remain deferred. CI/build verification is pending.


## DIRU-NA-DEV-003W10.9 — Legacy script normalization layer

- [x] Reconstruct normalized layouts for all currently decoded opcodes
- [x] Reproduce opcode 1 coordinate scaling and sentinel coordinates
- [x] Reproduce opcode 2 and 27 variable-payload layouts and legacy signed-short length boundary
- [x] Reproduce opcode 0 packed group header, u32 child-length table, and concatenated normalized children
- [x] Reproduce opcode 18 overlapping 32-bit write quirk byte-for-byte
- [x] Add synthetic golden-byte tests for representative layouts and malformed legacy length boundary
- [ ] Run core JVM tests and Android build in GitHub Actions
- [ ] Compare normalized records against a captured demo payload / legacy runtime trace

**Status:** Source-derived normalizer and synthetic byte-layout tests committed. No interpreter execution, stage mutation, sprite allocation, or rendering integration. CI and retail-fixture verification remain pending.


### DEV-003W10.9 CI follow-up — 2026-11-27

- [x] Inspect failed GitHub Actions run #639 (run ID 45971114514)
- [x] Identify failure as Java test-source compilation: `DemoScriptNormalizerTest.java:70`, integer literal 255 cannot be narrowed into a byte array initializer
- [x] Correct fixture to use explicit `(byte) 255` cast; fix committed as `73260e0559e05c7820daf513a490b9bbb087d26a`
- [ ] Verify a workflow run for the corrected branch head and obtain passing core JVM tests
- [ ] Verify Android storage tests and debug APK assembly

**CI finding:** The prior run compiled `:core:compileJava` successfully, then failed at `:core:compileTestJava` on the test fixture literal. The remaining test and APK steps were skipped. The corrected commit is the current PR #1 head, but a completed workflow result for that exact head has not yet been exposed by the available run lookup. Do not mark CI green.


### DEV-003CS-3A — Stable GameSession capture seam

- [x] Add owner-thread-only `GameSession.captureStableView()`
- [x] Reject capture while ordinary movement interpolation is active
- [x] Verify settled capture before and after an accepted move completes
- [x] Verify cross-thread capture rejection
- [x] Document the exact limited projection and non-persistence boundary
- [ ] Complete CS-2 field/invariant closure and production mutable gameplay-state owner
- [ ] Implement complete atomic gameplay checkpoint provider only after the authoritative owner exists
- [ ] Verify current-head CI: core tests, Android storage tests, and debug APK assembly

**Status:** Stable projection seam committed. This is not a complete checkpoint/provider and does not mark DEV-003CS complete. Workflow verification for the latest head remains pending.


### DEV-003CS-2A / 2B — Checkpoint evidence closure increment

- [x] Record exact scalar save/restore assignments from the pinned `saveCheckpoint()` and `restoreCheckpoint()` bodies
- [x] Record four always-copied grid/layer arrays and their exact row-copy directions
- [x] Record the conditional `lBoolean` metadata/object/auxiliary group and separate nullable `mByteArr` copy
- [x] Preserve mode-specific restore semantics for `kByte == 1` and `kByte == 5`
- [x] Trace restore helper bodies `kVoid(int,int)`, `dVoid(byte)`, `aiVoid()`, and `yVoid()`
- [x] Document code-48 reconstruction, derived span tuple writes, and 3×3 `cByteArrArr` writes
- [ ] Trace `hVoid(int)` and transitive door writes
- [ ] Complete `cByteArrArr` and `eByteArr` writers/consumers/allocation lifecycle
- [ ] Close opaque scalar ownership, mode invariants, and runtime/retail vectors
- [ ] Implement detached aggregate candidate and atomic restore only after schema closure

**Status:** Static assignment and selected transitive helper evidence substantially expanded. CS-2 remains in progress; no production checkpoint provider or runtime compatibility claim. See `DEV-003CS-2A_EXACT_CHECKPOINT_COPY_RESTORE_ASSIGNMENT_LEDGER.md` and `DEV-003CS-2B_RESTORE_HELPER_TRANSITIVE_SIDE_EFFECT_AUDIT.md`.

### CI — run #656

- [x] Corrected test fixture was picked up by a new PR workflow run for commit `e74acd1b16ef955ea2d901579c766ac035ccd583`
- [x] Checkout, JDK 17, Android SDK setup, and SDK package installation completed
- [ ] Core JVM tests
- [ ] Android storage tests
- [ ] Debug APK assembly and artifact upload

Do not mark the workflow green until all required steps finish successfully.


### DEV-003CS-2B follow-up — door restore branch

- [x] Trace `hVoid(int)` reached by the code-48 restore continuation
- [x] Trace five-argument `aVoid` horizontal propagation through foreground codes 8/9
- [x] Record door countdown nibble, high-metadata updates, cByteArrArr write, and sound side effect
- [ ] Confirm door-index construction and restore-time reachability
- [ ] Add deterministic golden fixtures for door countdown and propagation boundaries

**Status:** Door helper's direct and transitive grid write set documented; runtime reachability and complete door lifecycle remain open.


### DEV-003CS-2B follow-up — derived span lifecycle

- [x] Confirm `eByteArr` allocation as `awInt * 3` bytes
- [x] Trace initial code-48 span population from stage preprocessing and packed slot metadata
- [x] Identify observed renderer, updater, and collision/interaction consumers
- [x] Record that span records are derived state, not an independent checkpoint payload
- [ ] Close all endpoint sentinel and slot lifecycle cases with fixtures

**Status:** Major `eByteArr` lifecycle consumers identified from static source; runtime and full slot invariants remain open.


### CI result — Android Build and Core Tests #656 (2026-11-27)

- [x] Core JVM tests — passed
- [x] Android storage unit tests — passed
- [x] Assemble Android debug APK — passed
- [x] Upload debug APK artifact — passed
- [x] Download and inspect artifact ZIP; it contains `app-debug.apk` (991,170 bytes)
- [x] Verify APK ZIP integrity; no corrupt entries found

**Tested source commit:** `e74acd1b16ef955ea2d901579c766ac035ccd583`. Later commits in this increment update documentation only; no source or test code changed after the tested commit. Artifact SHA-256: `4c896862b969567c4b20fa2e0368162cc71f60dcd5a61fbfcd6fc963c109aac2`. This is a successful debug build, not a release-signing or on-device gameplay validation result.


### DEV-003CS-3B — Immutable moving-object span view

- [x] Add platform-independent `MovingObjectSpanTable` with exact three-byte signed record preservation
- [x] Validate triple alignment and slot bounds
- [x] Defensively copy source and exported raw arrays
- [x] Add synthetic tests for ordering, sentinel preservation, invalid input, and copying
- [ ] Implement stage-preprocessing reconstruction only after full slot lifecycle and mutable stage ownership are closed
- [ ] Re-run CI on the new code/test commits

**Status:** Immutable derived-state view implemented; no renderer, collision, restore, or persistence integration. CI for this latest code increment is pending.


### DEV-003CS-3C — Detached initial moving-object span reconstruction

- [x] Rebuild fixed-width span slots in row-major stage scan order
- [x] Apply candidate-X direction from below-cell metadata bit `0x10`
- [x] Preserve recognized-occupant endpoint and negative-row sentinel rules
- [x] Rebuild packed slot high-byte metadata in a detached array
- [x] Reject invalid grid geometry without out-of-bounds reads
- [x] Add synthetic fixtures for direction, slot order, recognized/unknown occupants, detached output, and invalid edges
- [ ] Add full-source golden vectors from stage preprocessing
- [ ] Implement and test runtime span updater separately from initial reconstruction
- [ ] Close slot removal/reuse and restore-time reconstruction lifecycle

**Status:** Initial stage-preprocessing projection implemented. Runtime moving-object lifecycle remains out of scope.


### CI #685 — Initial span reconstruction

- [x] Core JVM tests passed
- [x] Android storage tests passed
- [x] Android debug APK assembled
- [x] Debug APK artifact uploaded

**Tested head:** `8289aee0b3dcecacb3a136df9345af903fb94321`. The later commits introducing the pure runtime updater are separate and require their own CI run.

### DEV-003CS-3D — Pure runtime span endpoint updater

- [x] Trace legacy `VVoid()` endpoint update and `aByte(...)` directional scan
- [x] Implement detached left/right endpoint recalculation over immutable StageGrid
- [x] Preserve source traversability set: empty, code 31, and recognized `dInt` occupants
- [x] Add tests for both directions, stop boundaries, sentinels, and invalid coordinates
- [ ] Add golden fixtures captured from actual legacy stage states
- [ ] Implement the separate per-cell gameplay mutation performed by legacy `aBoolean()`
- [ ] Reconcile updater and checkpoint/restore publication order

**Important scope:** `VVoid()` calls `aBoolean()` for every cell in the recomputed inclusive span. That helper can transform eligible occupants into code 9, update packed background metadata, invoke `cVoid(...,1)`, and hurt the hero. The new updater intentionally computes only the endpoint projection; it does not claim to reproduce those gameplay side effects.


### DEV-003CS-3D follow-up — signed-byte and side-effect audit

- [x] Guard legacy signed-byte coordinate capacity (maximum dimension 128)
- [x] Add a regression test for oversized stage dimensions
- [x] Document the separate `aBoolean()` mutation/collision side effects
- [ ] Capture source-derived golden vectors from real stage states
- [ ] Implement gameplay mutation transaction with hero collision preconditions
- [ ] Run CI against the complete updater increment


### DEV-003CS-3E — Detached moving-span interaction mutation plan

- [x] Plan recognized occupant conversion to player code 9
- [x] Preserve source packed-metadata mask and encoded object type
- [x] Preserve special snake-code-43 flag
- [x] Plan 3×3 value-48 marker writes and interaction queue event
- [x] Validate active interval and marker bounds
- [x] Add immutable-plan tests for recognized, unrecognized, inactive, and boundary cases
- [ ] Implement atomic application against a mutable stage transaction
- [ ] Model hero collision/damage preconditions and interaction ring-buffer semantics
- [ ] Add golden vectors from real stage snapshots

**Status:** Detached mutation plan implemented. No live gameplay state is changed; collision and queue execution remain explicit follow-up work.


### DEV-003CS-3F — Atomic detached moving-span mutation transaction

- [x] Capture expected player/background values in each planned cell mutation
- [x] Simulate sequential source mutation when spans overlap
- [x] Preserve byte-valued 3×3 marker grid
- [x] Model eight-slot x/y/type/status interaction ring buffer
- [x] Preserve queue status reset and `(index + 1) & 7` wraparound
- [x] Preflight all cell, marker, and event bounds before publishing output
- [x] Reject stale cell preconditions without mutating source objects
- [x] Add tests for overlap, queue wrap, atomic publication, and stale input
- [ ] Integrate transaction result with authoritative mutable GameSession owner
- [ ] Implement hero collision/damage using player position, cooldown, and animator context
- [ ] Implement interaction queue consumer and validate runtime ordering
- [ ] Add golden fixtures from actual stage snapshots and full-source trace

**Status:** Immutable transaction result implemented. No live gameplay-owner integration or hero-damage behavior is claimed. Latest source/test increment requires its own CI result.


### DEV-003CS-3F CI correction — ring-buffer wrap expectation

- [x] Inspect failed workflow #725 (run ID `46058777495`)
- [x] Confirm all 493 core tests compiled and executed; one new transaction test failed
- [x] Identify the fixture error: queue index 7 advances by `(7 + 1) & 7 = 0`, not 1
- [x] Correct the expected next index to zero while retaining the event at slot 7
- [ ] Verify the corrected current head with Core JVM tests, Android storage tests, and APK assembly

**CI status:** Workflow #725 failed on a test expectation only. The implementation's ring-buffer wrap rule matches the source; the test assertion was wrong. Do not mark the new head green until its own CI completes.

## DIRU-NA-DEV-003 — Rendering and runtime integration milestones

The following W10 milestones track native rendering integration. A milestone is complete only when implementation and stated tests are present; source audit, CI success, retail-asset validation, and physical-device validation are separate evidence levels.

| Milestone | Scope | Status |
|---|---|---|
| W10.58 | Audit texture image resource boundary and legacy source usage | Complete — static source audit |
| W10.59 | Context-scoped texture registry and archive resource provider | Complete — CI passed, merged |
| W10.60 | Android texture bitmap cache and Canvas renderer | Implemented — unit/Robolectric coverage |
| W10.61 | Texture resource-to-scene bridge | Implemented — CI passed; PR #3 open |
| W10.62 | Angkor /0.f chunk 3, palette 0, first image, texture slot 8 manifest and bridge | Implemented — CI passed |
| W10.63 | Pure hero animation selector from AUDIT-008 | Implemented — CI passed |
| W10.64 | Hero resource loading and animator-slot lifecycle integration | Implemented — CI passed |
| W10.65 | Hero animation session and timeline lifecycle | Implemented — CI passed |
| W10.66 | Hero scene draw-plan integration from gameplay snapshot and animation session | Implemented — 5 focused tests and full 869-test core suite passed in #1392 |
| W10.67 | Camera/viewport touch-coordinate integration audit | Implemented — camera-offset touch regression included in Android unit tests; CI #1395 passed |
| W10.68 | First integrated gameplay scene frame factory and painter-order composition | Implemented — CI #1398 passed |
| W10.69 | Stage publication and context-scoped resource lifecycle | Implemented — CI #1401 passed; 869 core tests, Android unit tests and debug APK succeeded |
| W10.70 | Hero animation snapshot to stage-aware Android publisher integration | In progress — `publishWithHero` and Robolectric coverage added; CI #1402 pending |
| W10.72B-6 | Android multitouch pointer snapshot foundation | Implemented — immutable per-event pointer snapshots, stable IDs, all-pointer MOVE coordinates, pointer-up/cancel cleanup; CI #1497 passed |
| W10.72B-6A | Touch pointer lifecycle hardening and roadmap audit | In progress — final-UP/focus-loss/letterbox/observer-order regressions added; CI pending |

### Current evidence boundaries

- Hero source audit identifies /o.f chunk 0, hero animator slot 0, and palette selection iByteArr[8] - 4. Optional /o.f chunk 1 is a separate auxiliary animator in slot 3.
- The hero selector is a pure reconstruction of the observed gVoid(int) numeric override table. Animation IDs remain opaque; no semantic names or visual matches are inferred.
- The Android scene host paints texture plans before foreground sprite plans and applies camera/viewport transforms. W10.66 now provides a renderer-neutral hero plan factory, but the production gameplay-session-to-Android-frame publication path is still not connected.
- The Angkor texture manifest records resource provenance only. It does not establish stage-specific placement coordinates, qualifying player-layer cells, or full repeated 264x264 composition.
- CI success does not prove retail asset availability or visual parity on a physical device. Those require separate lawful fixtures and runtime checks.

### Branch and pull-request policy

Continue the active work on dev-003w10-61-texture-scene-integration and existing PR #3. Do not create a branch or pull request for each W10 milestone. Do not merge PR #3 without explicit user authorization.

## CI failure remediation — W10.63/W10.65

- Runs #1368 and #1369 completed with `:core:test` failures. They were not Maven Central HTTP 429 failures; Gradle reports failing tests.
- The workflow did not preserve `core/build/reports/tests/test` or `core/build/test-results/test` on failure, so the exact failing test names were not available from the retained job log/artifacts.
- The Android workflow now uploads those two report directories with `if: always()` immediately after `:core:test`, so subsequent failures retain actionable diagnostics.
- Runs #1364/#1367 also had a separate dependency/infrastructure failure class. Keep those distinct from assertion failures.
- Run #1374 produced retained JUnit XML for 864 tests: 864 passed, 0 failures, 0 errors, 0 skipped. The W10.63 selector (8 tests), W10.65 session (6 tests), and W10.64 hero manifest (5 tests) all passed. The earlier #1368/#1369 failures are not reproduced on this newer commit; their original exact failing test names remain unavailable because those runs predated report retention.

## CI retry diagnosis — runs #1376/#1377

- Both runs failed during dependency resolution, not during compilation or assertions.
- #1376 was blocked while downloading `org.robolectric:nativeruntime-dist-compat:1.0.16` from Maven Central (HTTP 429).
- #1377 was blocked while resolving Android Gradle Plugin transitive dependencies, including `org.bouncycastle:bc-jdk18on-bom:1.80.2`, also due to Maven Central HTTP 429.
- Workflow now has a concurrency group keyed by pull-request head ref or branch name, with `cancel-in-progress: true`, to avoid duplicate push/PR builds downloading the same dependency graph simultaneously.
- Gradle invocations are limited to two workers to reduce concurrent dependency pressure.
- Runs #1378/#1379 are the first verification of this mitigation. Do not classify them as passing until completed.

## W10.66 — Hero scene draw-plan integration

- Added `HeroSceneDrawPlanFactory` to join `GameplayRenderSnapshot`, `HeroAnimationSession.Snapshot`, decoded `DemoSpriteResource`, and `DemoSpriteAnimatorFrameResolver`.
- The factory derives ordinary movement pixel projection from `PlayerMotionState` and the existing 18 -> 12 -> 6 -> 0 progress clock.
- Stage origin and tile width/height are explicit inputs. No retail tile size, map origin, or stage-specific coordinates are guessed.
- Hierarchy offsets and animation-frame composition remain delegated to the existing resolver.
- Added tests for stationary placement, right/up interpolation, hierarchy offsets, and invalid inputs.
- W10.66 is implementation-present but not complete until CI passes. This is a renderer-neutral draw plan; it is not yet proof of a live Android gameplay session or visual parity.


### W10.66 verification — GitHub Actions #1392

- [x] Core JVM suite: 869 tests passed, 0 failures, 0 errors, 0 skipped (verified from retained JUnit XML artifact)
- [x] HeroSceneDrawPlanFactoryTest: all 5 focused tests passed
- [x] HeroAnimationSelectorTest: all 8 tests passed
- [x] HeroAnimationSessionTest: all 6 tests passed
- [x] Android storage unit tests and debug APK artifact upload completed successfully
- [x] Gradle dependency cache and bounded retry workflow completed successfully on this run

### W10.67 audit finding — camera-aware touch coordinates

- [x] Found a coordinate-space bug in AndroidGameplaySceneView: insideViewport was tested using world coordinates after camera offset, incorrectly marking visible touches outside the viewport when the camera was nonzero.
- [x] Changed hit classification to test viewport-local coordinates before adding camera translation; event coordinates remain world-space for gameplay input.
- [x] Added Robolectric regression test for a nonzero camera offset.
- [ ] Validate the W10.67 correction with the current PR workflow before marking this milestone complete.


### W10.67 verification — GitHub Actions #1395

- [x] Core JVM tests: 869 passed, 0 failures, 0 skipped.
- [x] Android unit tests passed, including `cameraOffsetDoesNotMakeVisibleViewportTouchAnOutsideTouch`.
- [x] Debug APK assembled and uploaded.
- [x] Confirmed this validates viewport hit classification and camera translation as separate coordinate spaces; it does not validate retail camera-follow behavior.

### W10.68 — Android gameplay scene frame factory

- Added `AndroidGameplaySceneFrameFactory` to publish one `GameplayRenderSnapshot` as an immutable `AndroidGameplaySceneFrame`.
- Supports a resolved hero plan or resolves it directly through `HeroSceneDrawPlanFactory` using the supplied animation snapshot and decoded hero resource.
- Defines painter order as texture layers (rendered by the scene host first), world sprites behind hero, hero, then foreground sprites.
- Snapshots mutable input list structures and rejects null plans / invalid scene inputs.
- Added tests for tick/camera preservation, painter order, defensive list snapshot, and invalid inputs.
- [ ] CI verification for W10.68 source and tests is pending; this is scene-frame composition, not yet a production stage/game-session owner or retail-asset proof.


### W10.68 verification — GitHub Actions #1398

- [x] Core JVM tests and Android unit tests passed.
- [x] Debug APK assembled and uploaded (`diamond-rush-debug`, artifact ID `16804008969`, 1,073,164 bytes).
- [x] `AndroidGameplaySceneFrameFactory` and its tests are included in the Android unit-test source set; workflow completed successfully.
- [ ] Current report artifact contains core test diagnostics only; do not infer an exact Android test count from this run.

### W10.69 — Stage-aware scene publisher

- Added `AndroidGameplayScenePublisher` to atomically build and publish a scene frame, track the active stage context, and clear the prior frame/release its texture context when switching stages.
- Added `endStage()` / `close()` cleanup.
- Added tests for stage switch, scoped cleanup, and invalid-frame preservation.
- [ ] CI verification pending. This does not yet own the actual game simulation loop or decode stage assets itself.


### W10.69 verification — GitHub Actions #1401

- [x] Core JVM: 869 tests across 141 JUnit XML suites; 0 failures, 0 errors, 0 skipped.
- [x] Android unit tests passed.
- [x] Debug APK assembled and uploaded (artifact `diamond-rush-debug`, ID `16896513984`, 1,073,773 bytes).
- [x] Stage publisher tests are included in the Android unit-test task and the workflow succeeded.

### W10.70 — Hero snapshot publication path

- Added `AndroidGameplayScenePublisher.publishWithHero(...)`: takes the immutable gameplay snapshot, hero animation snapshot and decoded hero resource; resolves the hero plan using explicit stage origin/tile geometry; then publishes through the existing stage-aware cleanup path.
- Added Robolectric coverage for hero resolution, frame publication, stage identity and camera preservation.
- [ ] CI #1402 verification pending.
- Scope remains intentionally explicit: the game loop must still supply snapshots, decoded resources, world/foreground plans, camera values and source-verified geometry. This does not yet automate the entire simulation loop or prove retail stage placement.


## DEV-003 W10.71 — GameSession-to-scene orchestration

- [x] Add Android runtime coordinator that advances one `GameSession` tick and captures its immutable `GameplayRenderSnapshot`.
- [x] Advance the supplied `HeroAnimationSession` once for that coordinator update.
- [x] Resolve the hero draw plan and publish it through the stage-aware scene publisher.
- [x] Assert that the published frame simulation tick matches the gameplay snapshot tick.
- [x] Add Robolectric integration coverage for movement start, movement advancement, snapshot/frame tick consistency, and submitted-frame identity.
- [x] GitHub Actions run #1407 passed on branch head `56fe0773e27749419fc43931bfda0360b4d6a580`: Core JVM tests, Android storage unit tests, debug APK assembly, and artifact upload all succeeded.
- [ ] Integrate source-verified animation selection/cadence, stage geometry, camera tracking, and world/foreground providers; these remain explicit caller inputs.
- [ ] Validate against legally usable original assets and original-runtime observations; no retail visual-parity claim is made at this stage.

### W10.71 verification — GitHub Actions #1407

- [x] Core JVM test task completed successfully.
- [x] Android storage unit tests completed successfully.
- [x] Android debug APK assembled and uploaded (`diamond-rush-debug`, artifact ID `16911323030`, 1,075,218 bytes; SHA-256 `c83df736343a2850b1d3ff6a9b5d63fb3c1d719425c6a2d56936a4660e27104f`).
- [x] Workflow run completed with `success` on 2026-12-15.
- [ ] Physical-device runtime validation and source-verified animation cadence, stage geometry, camera tracking, and world/foreground providers remain outstanding.

## DEV-003 W10.72 — Runtime provider integration readiness

- [x] Audit the current runtime coordinator, GameSession, hero selector/session, texture manifest/bridge, camera evidence, and Android launcher.
- [x] Confirm W10.71 ticks a supplied hero animation session but does not derive selector inputs from gameplay state.
- [x] Confirm camera-follow and scripted transitions still lack a wired source-backed controller; small-stage clamp policy and update cadence remain open.
- [x] Confirm the Angkor texture binding has provenance but no audited full-stage coordinate/placement provider.
- [x] Confirm MainActivity remains a status TextView; no Activity-to-gameplay lifecycle loop is wired.
- [ ] W10.72A: complete source call-site and cadence tracing before defining provider inputs.
- [ ] W10.72B: implement deterministic source-backed hero, camera, stage-layout, world and foreground providers.
- [ ] W10.72C: integrate Activity lifecycle, input, scheduler, and device validation.
- [ ] Do not claim a playable game or retail visual parity from CI/APK assembly alone.

**Readiness report:** [DEV-003W10.72 Runtime Provider Integration Readiness Audit](DEV-003W10-72_RUNTIME_PROVIDER_READINESS_AUDIT.md). W10.72 remains in audit/provider-contract stage; no speculative runtime behavior has been added.

### W10.72A — Hero animation and camera source trace

- [x] Trace the central hero selector and record confirmed gameplay caller contexts.
- [x] Confirm selector guard/precedence, environment overrides, below-tile mapping and auxiliary sentinel 1000 behavior.
- [x] Trace sprite animator frame-duration, frame reset and loop semantics.
- [x] Trace normal camera-follow anchor, threshold, smoothing and bounds.
- [x] Trace the separate scripted camera interpolation path and one interaction transition target.
- [x] Correct HeroAnimationSession so sentinel 1000 does not replace the hero animation ID; add a regression assertion.
- [ ] Exhaustively map selector call sites, YVoid tick suppression, and top-level update cadence.
- [ ] Add selector/camera synthetic tests and validate against original runtime evidence.

**Evidence report:** [W10.72A Hero Animation & Camera Source Trace](DEV-003W10-72A_HERO_ANIMATION_CAMERA_SOURCE_TRACE.md). The code fix is committed; CI verification remains pending.

### W10.72A follow-up — selector guard fidelity

- [x] Implement the three source early-return guards: current hero animation 19, `kInt & 0x4000`, and `kInt & 0x0800`.
- [x] Add regression tests proving a rejected selector request has no hero timeline, auxiliary animator, flag, or timer side effects.
- [ ] Verify CI for selector implementation and test commits.

**Fix:** `d438aabe8b1a72cbaeb1cb2a85d258d7f6e53002`; **tests:** `dd4c3b0b7b22296dfc0071ba85f9595f51167ca8`.

### W10.72A-2 — YVoid animation cadence gate

- [x] Confirm player update invokes `YVoid()` after movement/state update and independently of rendering.
- [x] Confirm animator slot selection: slot 0 normally, slot 3 while `kInt & 0x4000` is active.
- [x] Confirm completed-animation branches for IDs 19, 20–23, and 30–33 suppress the animator tick for that update.
- [x] Add `HeroAnimationSession.tick(boolean eligible)` so a false source gate preserves the timeline.
- [x] Pass explicit tick eligibility through Android runtime coordinator and add Robolectric coverage for a held animation timeline.
- [ ] Derive eligibility from a complete native hero state machine rather than a caller-supplied boolean.
- [ ] Implement and test auxiliary slot-3 lifecycle and state handoff.
- [ ] Verify CI for commits `9815b7f`, `801ce49`, and `538276d`.

**Source trace:** [W10.72A Hero Animation & Camera Source Trace](DEV-003W10-72A_HERO_ANIMATION_CAMERA_SOURCE_TRACE.md). This is a cadence-control seam, not a claim that the full legacy state machine is ported.

### W10.72A-3 — Auxiliary animator lifecycle

- [x] Confirm source constructs hero slot 0 and fire slot 3 from separate sprite resources (`i.java:4695–4715`).
- [x] Add independent auxiliary animation timeline and active/completion-pending states.
- [x] Add explicit state-machine handoff API; caller supplies the next hero animation derived from source `cInt()`.
- [x] Keep slot-3 frame timing bound to its own metadata and add a differing-duration regression fixture.
- [x] Represent optional fire-resource availability and reject sentinel 1000 when slot 3 is unavailable.
- [ ] Derive the complete YVoid state transition and `cInt()` result natively.
- [ ] Wire the separately decoded fire sprite into the production Android resource provider.
- [ ] Verify CI and all call sites before promoting this milestone.

**Implementation:** `db203529`, `c18df355`, `dd0ffbe`; **tests:** `7e55c1e`, `ee63be9`.

### W10.72A-4 — Source cInt handoff resolver

- [x] Distinguish no-argument player `cInt()` from unrelated static world-index helper.
- [x] Model `nByte <= 0`: animation 12, sound 2, `aWInt=80`, preserve `kInt` flags, reset `lByte`.
- [x] Model `nByte > 0`: direction minus one, clear `kInt & 0x70`, `bLong=40L`, reset `lByte`.
- [x] Preserve selector invocation for zero direction result (-1).
- [x] Add pure resolver and regression tests; expose side effects as data from `HeroAnimationSession`.
- [ ] Apply returned flags, timers and sound effects atomically in a source-equivalent gameplay owner.
- [ ] Add source life-count and full YVoid state to GameSession.
- [ ] Verify CI for this milestone and audit remaining YVoid branches.

**Implementation:** `4a7cf78`, `fd3d709`, `c300180`; **tests:** `4f28a67`, `9368589`, `461d289`.

### W10.72A-4 follow-up — auxiliary resource safety

- [x] Treat the separately decoded fire sprite as optional, matching the source's conditional slot-3 construction.
- [x] Reject sentinel 1000 before mutating hero/auxiliary state if fire metadata is unavailable.
- [x] Reject a new selector request while slot 3 owns the animation lifecycle or awaits handoff.
- [x] Add regression tests for missing resource and duplicate selection.
- [ ] Confirm latest GitHub Actions run and investigate any Android/Robolectric dependency-resolution failures.

**Implementation:** `81ec568`; **tests:** `205ec10`.

### W10.72A-4 follow-up — zero-direction sentinel safety

- [x] Identify source positive-lives direction result `-1` when `kInt & 7 == 0`.
- [x] Prevent negative timeline index access and preserve slot-3 ownership on unresolved sentinel.
- [x] Add regression coverage for failure atomicity.
- [ ] Trace legacy `gVoid(-1)` and `setAnimation(-1)` behavior before implementing a native sentinel state.

**Fix:** `59841da`; **test:** `1970008`.

### W10.72A-5 — Correct zero-direction handoff sentinel

- [x] Re-trace `YVoid()` common tail and verify it calls `gVoid(n2)` only when `n2 != -1`.
- [x] Correct the prior mistaken interpretation: `-1` is a no-animation sentinel, not an invalid animation index passed to the animator.
- [x] Resolver still applies source side effects (clear `kInt & 0x70`, reset `lByte`, set `bLong=40`) while marking hero-animation application false.
- [x] Complete auxiliary slot handoff without replacing hero animation or starting the animation-change timer.
- [x] Add regression coverage for zero-direction handoff.
- [ ] Verify the newest CI run and investigate any unrelated Android/Robolectric dependency-resolution issues.

**Resolver:** `cb6854b`; **session:** `5abffdb`; **test:** `fc2a41e`; **source audit:** `a21e7cb`.

### W10.72A-6 — Attached legacy hero handoff state

- [x] Add immutable `HeroLegacyState` projection for lives, `kInt`, `lByte`, hero animation, `aWInt`, and `bLong`.
- [x] Add atomic handoff application that returns audio as an effect instead of playing it inside core.
- [x] Attach legacy state to `HeroAnimationSession` and provide an attached-state auxiliary completion path.
- [x] Make attached state authoritative: reject the deprecated explicit lives/flags adapter when state is attached.
- [x] Add tests for positive lives, depleted lives, zero direction, and handoff preconditions.
- [x] Fix CI compile error where legacy tests read `pendingHandoff()` from `Snapshot` rather than from `HeroAnimationSession`.
- [ ] Confirm latest CI run #1459 on commit `825dd0d`; verify core tests, Android storage tests, and debug APK assembly.
- [ ] Integrate this projection into `GameSession` with one owner-thread update and atomic flag/timer/effect consumption.

**Implementation:** `26f5d6b`, `a87a2c0`, `bc79eb1`; **tests:** `21ca71e`, `df22d45`, `bf5d27b`, `825dd0d`.

### W10.72A-7 — GameSession-owned hero handoff

- [x] Add owner-thread attachment/access for the immutable `HeroLegacyState` projection in `GameSession`.
- [x] Add a single GameSession-owned auxiliary completion entry point that attaches the authoritative state to `HeroAnimationSession`, consumes the cInt handoff once, and commits the returned state.
- [x] Return sound ID as an immutable effect result; keep playback outside the core.
- [x] Cover positive-lives handoff, depleted-lives/death handoff, missing-state fail-closed behavior, and owner-thread enforcement.
- [x] Verify repeated completion is rejected after the auxiliary animator is consumed.
- [ ] Verify CI for the latest commit; add coordinator integration only after the source tick/cadence and pause lifecycle are explicit.

**Implementation:** `e5182da`; **tests:** `ef31c7d`.

**Boundary:** this attaches only the audited hero handoff projection. It is not yet a complete player state machine, does not derive the source YVoid eligibility gate, and does not establish original tick frequency or audio playback timing.

### W10.72A-8 — Complete hero/auxiliary animator snapshot restore

- [x] Extend immutable hero animation snapshots to retain auxiliary timeline, active/completion-pending state, selector flags/timer, attached legacy state, pending handoff result, and pending sound ID.
- [x] Add full-snapshot restore with validation of hero and auxiliary metadata/frame state before committing any fields.
- [x] Preserve active auxiliary animation clock across snapshot/restore.
- [x] Preserve completion-pending boundary and deferred handoff/audio effect across snapshot/restore.
- [x] Reject restoration of an auxiliary snapshot when the target session lacks auxiliary metadata, without partially changing target state.
- [ ] Integrate the restored hero state with a complete GameSession checkpoint; current GameSession snapshot remains a narrow ordinary-movement projection.
- [ ] Trace exact source pause/resume lifecycle and determine whether pause is represented by negative frame time or a separate state-machine gate at each call site.
- [ ] Verify CI for implementation `da81662` and tests `ef0d253`.

**Boundary:** this is animator-session snapshot restoration, not a durable save format, process-death recovery, or complete game checkpoint. The older three-integer restore overload remains a hero-only compatibility path and intentionally discards auxiliary state.

### W10.72A-9 — Exactly-once hero handoff audio effect

- [x] Add an explicit consume-once API for pending hero handoff sound ID.
- [x] Move consumption to the GameSession handoff boundary; core returns an effect token rather than playing audio.
- [x] Make the returned GameSession handoff result expose a consume-once sound accessor.
- [x] Add regression test proving first consumption returns the sound ID and subsequent consumption returns `NO_SOUND`.
- [ ] Verify CI for the latest implementation and test commits.

**Implementation:** `cb0be29`, `660e6d9`; **test:** `cddc95d`.

**Boundary:** consume-once is enforced within the in-memory handoff result/session. It is not yet durable across process death; a future persisted effect outbox would be required for that guarantee.

### W10.72B-1 — Deterministic pause/resume lifecycle seam

- [x] Verify CI #1470 on commit `47458f2`: Core JVM tests, Android storage tests, debug APK assembly and artifact upload all succeeded.
- [x] Add owner-thread `GameSession.pause()/resume()/isPaused()` lifecycle state.
- [x] Return `TickKind.PAUSED` without incrementing simulation tick or advancing movement interpolation while paused.
- [x] Coordinate pause/resume from `AndroidGameplayRuntimeCoordinator` and suppress hero animator tick while GameSession is paused.
- [x] Add core tests for frozen simulation/interpolation, idempotent pause/resume and owner-thread enforcement.
- [x] Add Robolectric coordinator test that pauses during movement, verifies unchanged simulation/hero timeline and matching published frame tick, then resumes with exactly one movement/eligible-animation update.
- [ ] Verify CI for latest implementation/test commits.
- [ ] Wire Android Activity lifecycle callbacks only after app lifecycle owner and update-loop scheduling are inspected.
- [ ] Verify pause behavior against source gameplay pause/menu path; host lifecycle pause is not the same as source YVoid suppression.

**Implementation:** `28be4ca`, `6e31d14`; **tests:** `3bcdd15`, `7a80db6`.

**Boundary:** current pause flag freezes calls routed through GameSession/coordinator. It does not yet cancel an external scheduler, pause audio hardware, persist state across process death, or implement the game's in-game pause menu.

### W10.72B-1 — Pause/resume lifecycle (CI correction)

- [x] CI #1470 passed on prior W10.72A-9 commit `47458f2`.
- [x] Implement GameSession pause flag; paused tick returns PAUSED without incrementing simulation tick or movement interpolation.
- [x] Coordinate pause/resume in AndroidGameplayRuntimeCoordinator and suppress hero animator tick while paused.
- [x] Add GameSession and Robolectric coordinator pause/resume tests.
- [x] Inspect CI #1475 failure: core JVM tests passed; Android unit tests had 1 failure out of 67. Failure was an incorrect test expectation at coordinator test line 122: it asserted hero timeline object identity remained the same after resume even though the test passed `heroAnimationTickEligible=true`, so the hero timeline is expected to advance on the first resumed update.
- [x] Correct the test to assert the timeline advances after resume; no production code change was needed for this specific failure.
- [ ] Verify the rerun after correction; do not mark W10.72B-1 complete until all CI stages pass.

**Implementation:** `28be4ca`, `6e31d14`; **tests:** `3bcdd15`, `7a80db6`, correction `d5edb8a`.

**Boundary:** Activity is still a temporary TextView launcher shell; it does not instantiate a gameplay runtime. W10.72B-1 tests the lifecycle seam at GameSession/coordinator level only. Activity callbacks and update-loop scheduling must wait until a real game loop owner is introduced. The source game's in-game pause/menu path remains a separate audit.

### W10.72B-2 — Single-owner Android frame-loop lifecycle

- [x] Verify CI #1477 on commit `0ed53ca`: workflow succeeded after correcting the coordinator resume assertion.
- [x] Add `AndroidGameLoop` backed by Android `Choreographer` with an injectable scheduler seam for deterministic tests.
- [x] Enforce at most one outstanding frame callback; repeated start/resume cannot enqueue duplicates.
- [x] Pause removes the outstanding callback; resume schedules exactly one callback; stop is terminal and removes pending work.
- [x] Keep the loop owner-thread confined and ensure listener exceptions do not strand the loop without a successor callback.
- [x] Add six unit tests covering duplicate start, one successor per frame, pause/resume, terminal stop, callback exception and owner-thread enforcement.
- [x] Add coordinator close() to pause simulation and release stage-scoped scene resources.
- [ ] Verify CI for loop implementation `3f8fde8`, tests `c2392ad`, and coordinator close `c30a1b7`.
- [ ] Introduce an Activity/View lifecycle owner that creates and closes the loop on the main thread.
- [ ] Wire the frame listener to a concrete gameplay update configuration; current MainActivity remains a placeholder TextView.

**Boundary:** this adds a scheduler primitive, not a playable game loop. It does not select source cadence, build input/scene parameters, own audio, or create GameSession/HeroAnimationSession. Activity integration is intentionally deferred until the actual gameplay view and frame driver exist.

### W10.72B-3 — Android lifecycle owner seam

- [x] Verify CI #1481 passed for the AndroidGameLoop implementation and coordinator cleanup.
- [x] Add `AndroidGameplayLifecycleOwner` to map host resume/pause/destroy events to loop and runtime lifecycle in a defined order.
- [x] On resume: resume runtime before scheduling the loop.
- [x] On pause: remove scheduled frames before pausing runtime.
- [x] On destroy: terminally stop loop before closing runtime resources; duplicate destroy is idempotent.
- [x] Reject resume after destroy and enforce owner-thread use.
- [x] Add lifecycle ordering, destroy-before-resume, and owner-thread tests.
- [ ] Verify CI for lifecycle owner `327a94b` and tests `de49833`.
- [ ] Attach this owner to MainActivity only after a real gameplay frame driver exists; MainActivity remains a placeholder TextView.

**Boundary:** lifecycle bridge is implemented and independently testable, but not yet wired to Activity. No gameplay session is instantiated and no real gameplay frames are produced by the current launcher.

### W10.72B-4 — Explicit Android gameplay frame driver

- [x] Verify CI #1481 passed for AndroidGameLoop and coordinator cleanup.
- [x] Add `AndroidGameplayFrameDriver` implementing the game-loop frame listener and lifecycle runtime contract.
- [x] Require an explicit frame-input provider for stage context, input snapshot, hero resource, stage geometry, hierarchy offsets, world/foreground/texture plans, camera and source animation eligibility; do not infer missing source values.
- [x] Defensively snapshot hierarchy arrays and scene layer lists at the frame-input boundary.
- [x] Skip a display frame when provider returns null without advancing simulation or publishing a frame.
- [x] Route each valid frame input through exactly one coordinator update and retain the resulting immutable update.
- [x] Coordinate pause/resume/close with GameSession and stage-scoped scene cleanup; ignore late frames after close.
- [x] Add Robolectric tests for one-update publication, null-input no-op, defensive copies, lifecycle pause/resume and terminal close.
- [ ] Verify CI for driver `f32f60c` and tests `5fd7dac`.
- [ ] Supply a source-backed production FrameInputProvider and decoded retail hero resource; current tests use synthetic fixtures.
- [ ] Connect AndroidGameplayLifecycleOwner to this driver and actual Activity/View only after the production provider and gameplay surface exist.

**Boundary:** this creates the explicit update-to-render seam, not the production source-data provider. No retail stage geometry, camera tracking, input policy, sprite flags or cadence are invented. MainActivity remains a temporary TextView launcher; this driver is not yet instantiated by the app.

### W10.72B-4 verification and frame-callback hardening

- [x] CI #1487 passed on commit `1820ed7`: Core JVM tests, Android unit tests and debug APK assembly/upload all succeeded.
- [x] Harden `AndroidGameplayFrameDriver.onFrame` against reentrant frame callbacks; reject nested callbacks rather than allowing a second simulation tick.
- [x] Re-check lifecycle state after the input provider returns so a synchronous pause/close during input collection cannot advance gameplay afterward.
- [x] Add regression tests for reentrant callbacks and pause-during-provider behavior.
- [ ] Verify CI for hardening commit `8f99485` and tests `bad3e54`.

**Production integration gate:** repository currently contains no checked-in retail game payloads (no `.f`, `.bin`, `.dat`, or image assets found in the tracked tree). The production `FrameInputProvider` must remain blocked until the user supplies legally usable source assets or the project has a verifiable extraction path and source-backed manifest entries. Do not connect a synthetic fixture provider to MainActivity and label it gameplay.

**Next safe work:** build a deterministic, source-independent Android input adapter and lifecycle wiring tests around the existing scene view; keep retail resource, stage geometry and camera configuration injected and unconfigured until provenance exists.

### W10.72B-5 — Android physical input adapter

- [x] Verify CI #1490 succeeded; this validates the frame-driver hardening and documentation commit, not later input changes.
- [x] Add `AndroidLegacyInputAdapter` mapping Android D-pad, center, Enter/Numpad Enter and Star key codes to source-audited legacy masks.
- [x] Track held physical key codes and rebuild the combined legacy mask on release, preserving bits shared by simultaneous physical keys.
- [x] Ignore unmapped Android keys and make repeated key-down/release idempotent.
- [x] Clear held state on explicit clear/focus loss.
- [x] Wire `AndroidGameplaySceneView` key events to the adapter, make the view focusable and expose held mask/state for the input dispatcher.
- [x] Add Robolectric coverage for physical key dispatch and focus-loss cleanup; existing adapter tests cover mapping, overlaps and clear behavior.
- [ ] Verify CI for adapter `3c3478f`, scene-view wiring `dcd3c36`, and tests `a36be70`.
- [ ] Add a source-backed touch-to-action policy; current touch event only reports logical/world coordinates and must not invent virtual buttons or action zones.
- [ ] Connect Android adapter snapshots to a production FrameInputProvider after stage/source data and frame cadence are verified.

**Boundary:** physical key input is mapped and held-state tracked; this is not yet a complete playable input path. Touch zones, on-screen controls, action semantics, Activity wiring and production gameplay provider remain open.


### W10.72B-6 — Android multitouch pointer snapshot foundation

- [x] Preserve the existing `InputListener` callback and legacy single-pointer accessors for compatibility.
- [x] Extend immutable `Touch` snapshots with every pointer ID, logical/world coordinate pair, and per-pointer viewport classification.
- [x] Forward all active pointer coordinates on `ACTION_MOVE`, not only pointer index zero.
- [x] Track pointer IDs across down/move/up and remove only the pointer identified by `ACTION_POINTER_UP`.
- [x] Clear all tracked pointers on `ACTION_UP`, `ACTION_CANCEL`, window focus loss, and View detach.
- [x] Preserve letterbox rejection and camera-to-world coordinate conversion independently for every pointer.
- [x] Add Robolectric coverage for multitouch, pointer identity, pointer-up, cancellation and coordinate snapshots.
- [x] Verify CI #1497 passed on commit `54dc4ea`.

### W10.72B-6A — Touch pointer lifecycle hardening

- [x] Update pointer bookkeeping before notifying listener code so callback exceptions cannot strand released pointers.
- [x] Add final ACTION_UP cleanup coverage.
- [x] Add focus-loss cleanup coverage with multiple active pointers.
- [x] Add per-pointer letterbox classification coverage.
- [x] Assert cancellation state is already cleared when the listener receives ACTION_CANCEL.
- [x] Diagnose CI #1500 failure: the new letterbox fixture used x=400, which is inside the 800×480 content viewport, and expected the wrong logical Y coordinate.
- [x] Correct the fixture to place pointer 8 in the right letterbox bar (x=600); assert world/logical conversion values independently.
- [x] Verify CI #1502 passed on commit `cbd40ace`; corrected letterbox fixture and all hardening tests passed.
- [ ] Validate MotionEvent behavior on a physical Android device.

**Boundary:** this milestone transports raw pointer identity and coordinates only. It does not infer tap meaning, gesture semantics, virtual controls, movement/action mappings, or gameplay hit zones. Those require independently verified source/runtime evidence.


### W10.72B-6A — Touch pointer lifecycle hardening (verification correction)

- [x] Verify CI #1502 passed on commit `cbd40ace`: Core JVM tests, Android unit tests, debug APK assembly and artifact upload all succeeded.
- [x] Keep CI #1500 recorded as a test-fixture failure, not a production pointer implementation failure; corrected fixture passed in #1502.
- [ ] Validate MotionEvent behavior on a physical Android device.

### W10.72B-6B — Touch observer contract and teardown cleanup

- [x] Clear active pointer bookkeeping when the input listener is removed or replaced; the new observer must not inherit an unobserved DOWN stream.
- [x] Ignore events when no listener is installed and ensure stale pointer state is not retained.
- [x] Add regression coverage for listener removal during multitouch, listener replacement during an active stream, and View detach cleanup.
- [x] Verify CI #1505 passed on commit `6be2853`; Core JVM tests, Android unit tests, debug APK assembly and artifact upload succeeded.

**Boundary:** listener replacement intentionally resets only the view's observation bookkeeping. It does not synthesize CANCEL or infer gesture meaning for either listener. Touch-to-gameplay action mapping remains blocked on source evidence.


### W10.72B-7 — Activity integration audit (safe boundary)

- [x] Inspect `MainActivity`: it remains an informational `TextView` launcher and does not construct a gameplay runtime, frame driver, loop, lifecycle owner or scene view.
- [x] Inspect `AndroidManifest.xml`: launcher Activity is exported and has no declared orientation or configuration-change policy; do not infer a gameplay orientation requirement from the initial logical viewport.
- [x] Confirm the lifecycle owner and frame driver are independently testable seams, but no production `FrameInputProvider` or source-backed retail scene is available to instantiate.
- [x] Add a Robolectric guard test that verifies the launcher remains a placeholder and displays the initial 240×320 logical viewport; this prevents accidentally presenting a synthetic demo as playable retail gameplay.
- [ ] Verify CI for launcher boundary test and roadmap update.
- [ ] Implement actual Activity/View lifecycle wiring only after a production frame provider, scene view ownership, and source-backed input policy are available.

**Integration decision:** do not connect `AndroidGameplayLifecycleOwner` to `MainActivity` yet. Wiring a loop without a legitimate production provider would create an empty or synthetic gameplay shell and imply a level of integration that the repository does not have. Keep Activity lifecycle callbacks, Choreographer scheduling, scene view ownership, and runtime close order as an explicit future integration task.

**Current app truth:** the debug APK builds, but the launcher is not a playable Diamond Rush port. The source-independent render/input seams are implemented and tested separately.


### W10.72B-7 CI correction

- [x] Inspect CI #1507 failure: the launcher guard test called `getChildAt(int)` on a value statically typed as `View`; the Android API exposes that method on `ViewGroup`.
- [x] Correct the test by explicitly casting the content root to `ViewGroup` before inspecting its child.
- [x] Verify CI #1509 passed on commit `950ff5d`; launcher guard, unit tests, debug APK and artifact upload succeeded.


### W10.72B-8 — Host input-state handoff contract

- [x] Audit the scene View's existing key/touch reset behavior: focus loss and detach clear state, but the host had no explicit public reset seam for Activity pause.
- [x] Add `clearInputState()` to clear physical held keys and active touch pointer bookkeeping as one idempotent operation.
- [x] Route window-focus loss and View detach through the same reset method to keep teardown behavior consistent.
- [x] Add tests for clearing simultaneous physical-key and multitouch state and repeated reset calls.
- [ ] Verify CI for input-state handoff implementation and roadmap update.

**Host contract:** when a future Activity integration receives `onPause()`, it must call `sceneView.clearInputState()` before pausing the runtime/frame driver. This prevents held directions or stale pointers from surviving a host interruption. This milestone does not invent touch actions or connect a synthetic frame provider.


### W10.72B-9 — Runtime ownership and terminal teardown audit

- [x] Audit ownership chain: `AndroidGameLoop` owns callback scheduling; `AndroidGameplayFrameDriver` owns frame provisioning and driver lifecycle; `AndroidGameplayRuntimeCoordinator` owns GameSession/hero-animation coordination; `AndroidGameplayScenePublisher` owns stage-context publication and texture release; `AndroidGameplaySceneView` owns Android bitmap caches and visible frame reference.
- [x] Confirm the loop is stopped before runtime close in `AndroidGameplayLifecycleOwner.onDestroy()`; the frame driver independently rejects late frames after close.
- [x] Identify missing terminal guard in the runtime coordinator: direct callers could previously call `tickAndPublish()` or `resume()` after close, and repeated close was not explicitly guarded.
- [x] Add terminal closed state; make close idempotent, reject resume and updates after close, and make pause after close a no-op.
- [x] Add regression test for repeated close, frame/resource clearing, and rejection of late runtime updates.
- [ ] Verify CI for runtime ownership hardening and roadmap update.

**Ownership boundary:** coordinator close releases publisher-owned stage textures and clears the scene view through publisher teardown. View detach independently clears view-owned input state, frame reference and renderer caches. Activity must stop the loop before closing the frame driver/runtime; no Activity wiring is added until a production frame provider and source-backed scene exist.


### W10.72B-10 — Scene resource teardown audit

- [x] Audit stage-switch behavior: publisher clears the visible frame and View-owned bitmap caches before releasing the previous stage's texture context.
- [x] Audit View detach: it clears held input, submitted frame, sprite bitmap cache and texture bitmap cache.
- [x] Identify missing publisher terminal state: after `close()`, direct callers could previously publish another scene frame.
- [x] Add terminal closed state to publisher; both ordinary and hero publication reject after close.
- [x] Make publisher close idempotent and verify active stage context is released while unrelated registry contexts remain intact.
- [x] Add regression tests for repeated close and rejection of both publication APIs after teardown.
- [ ] Verify CI for publisher teardown hardening and roadmap update.

**Resource ownership:** publisher releases stage-scoped texture registry entries; scene View clears renderer-owned bitmap caches and the submitted frame; renderer caches own/recycle their retained Android bitmaps. Publisher close is now terminal, while View detach remains an independent terminal cleanup path for View-owned resources.


### W10.72B-11 — Android renderer memory-pressure handling

- [x] Audit bounded sprite and texture LRU caches and their transient-bitmap ownership paths.
- [x] Add texture-renderer trimming to complement existing sprite-cache trimming.
- [x] Add a scene View memory-pressure entry point for the host's `ComponentCallbacks2.onTrimMemory()` callback.
- [x] Apply conservative cache-retention targets by Android trim severity; complete pressure clears both renderer caches.
- [x] Verify evicted immutable source images can be rasterized again on the next draw without reusing recycled bitmaps.
- [x] Add Robolectric coverage for trimming both caches, subsequent redraw/repopulation, and complete cache release.
- [x] Verify CI #1522 passed on commit `d6b9c5d`; the initial fixture budget mismatch was corrected and all Android unit tests plus debug APK build succeeded.

**Host integration boundary:** this exposes a deterministic View API; application callback registration is covered by W10.72B-12. No source asset or gameplay policy is inferred.


### W10.72B-12 — Android application memory callback registration

- [x] Add an application-context `ComponentCallbacks2` adapter that registers against Android memory callbacks and forwards trim levels to `AndroidGameplaySceneView.trimRenderCaches()`.
- [x] Route legacy `onLowMemory()` to the strongest cache trim; configuration changes do not discard immutable source images.
- [x] Enforce registration-thread use and make callback unregistration idempotent through `close()`.
- [x] Add Robolectric coverage for trim forwarding, bitmap repopulation, low-memory clearing, callback close, and thread enforcement.
- [ ] Verify CI for callback registration and roadmap update.

**Host integration boundary:** the adapter is ready for a future scene host to own. It is not instantiated by `MainActivity`, which remains a placeholder because a production frame provider and source-backed gameplay scene are not available. The owner must close the adapter when the scene host is permanently released. No Activity lifecycle or synthetic gameplay wiring is introduced.

### W10.72B-14 — Renderer recovery and lifecycle stress tests

- [x] Add a repeated renderer recovery scenario using immutable synthetic source images: submit frame, render, apply complete memory trim, redraw from source, replace frame, clear scene, and verify no stale pixels reappear.
- [x] Repeat the trim/redraw/replacement/clear sequence across multiple cycles to exercise cache eviction and repopulation rather than a single happy path.
- [x] Verify scene detach after a final populated frame clears the submitted frame, renderer cache accounting, and active input pointers.
- [ ] Run Android unit tests and debug APK build in CI; record the exact successful run before marking this milestone verified.
- [ ] Extend lifecycle stress coverage to a composed Activity/frame-loop host only when a production FrameInputProvider and real gameplay host are available.

**Evidence boundary:** these are renderer/View resource-recovery tests using synthetic immutable fixtures. They do not establish retail asset correctness, source gameplay cadence, Activity integration, or a playable Diamond Rush build. MainActivity remains a placeholder launcher.

