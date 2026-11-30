# DEV-003W10.40 — Opcode 13 interpolation: CI correction

The first CI run caught two incorrect test expectations, not an evaluator implementation failure.

The pinned legacy expression is:

`(start * tick + target * (duration - tick)) / duration`

Therefore tick 0 yields the target operand, while tick == duration yields the start operand. The native evaluator had preserved the expression correctly; the tests had assumed the conventional forward direction and were wrong.

Corrected:
- Tick 0 expected (targetX, targetY).
- Midpoint remains the arithmetic midpoint.
- Tick == duration expected (startX, startY).
- Upper-clamped tick expected the start pair.

The test names and documentation must describe the exact source behavior rather than reinterpret operand labels. Re-run Core JVM tests and full Android CI before accepting W10.40.
