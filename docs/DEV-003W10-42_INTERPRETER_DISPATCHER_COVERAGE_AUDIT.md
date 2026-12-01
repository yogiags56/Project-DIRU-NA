# DEV-003W10.42 — Interpreter dispatcher coverage audit

## Purpose

Separate three concepts that must not be conflated:
1. A source-backed control-flow dispatch plan.
2. A source-backed operand descriptor.
3. An executable semantic/runtime handler.

The current dry-run registry is trace-only. It records switch labels and does not execute opcode side effects. It is not a full interpreter.

## Coverage snapshot

From the current branch:
- Dispatch plans exist for opcodes: 1, 2, 4, 5, 6, 7, 8, 9, 10, 11, 13, 14, 15, 16, 17, 18, 25, 26, 27.
- Operand descriptors exist for: 1, 2, 4, 5, 6, 8, 9, 11, 13, 16, 17, 18, 25, 26, 27.
- The dry-run registry is the intersection: 1, 2, 4, 5, 6, 8, 9, 11, 13, 16, 17, 18, 25, 26, 27.
- Explicitly unsupported dispatch families remain 3, 19, 20, 21, 22, 23, 24.

A dispatch plan without an operand descriptor is not registered for dry-run. A descriptor plus trace-only handler still does not mean that semantic behavior is implemented.

## Implementation

Added `DemoOpcodeDispatcherCoverageAuditTest` to lock the above sets and ensure future changes explicitly update coverage expectations. This test deliberately verifies the current boundaries rather than pretending unsupported opcodes are complete.

## Next audit actions

1. Inspect source switch labels 7, 10, 14, and 15; add operand descriptors only after their complete fall-through read paths and branch conditions are established.
2. Audit source labels 3 and 19–24 to determine whether they are valid records, dead/legacy code, or currently missing runtime contracts.
3. Build an immutable dispatch command model for already implemented semantics (timed-gate, opcode 13 interpolation, opcode 4 draw request) and keep side effects behind explicit ports.
4. Only then build the session executor; do not replace dry-run trace with a misleading "full interpreter" facade.

## CI

Core JVM tests are the decisive validation for this test. Android app unit-test dependency resolution has separately encountered Maven Central HTTP 429 for Robolectric's `nativeruntime-dist-compat:1.0.16`; report this as infrastructure/network failure, not source failure.
