package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Pure evaluator for source-audited time-gated opcode entries 1, 4, 6, and 13.
 * It reports the legacy gate decision and sentinel-resolved coordinates; it
 * never mutates record bytes or runtime/game state.
 */
public final class DemoOpcodeTimedGateEvaluator {
    public static final int UNRESOLVED_COORDINATE_SENTINEL = 10000;

    public static final class Result {
        private final int opcode;
        private final long elapsedTick;
        private final long limit;
        private final boolean completionRequired;
        private final boolean hasResolvedCoordinates;
        private final short resolvedX;
        private final short resolvedY;

        private Result(int opcode, long elapsedTick, long limit,
                       boolean completionRequired, boolean hasResolvedCoordinates,
                       short resolvedX, short resolvedY) {
            this.opcode = opcode;
            this.elapsedTick = elapsedTick;
            this.limit = limit;
            this.completionRequired = completionRequired;
            this.hasResolvedCoordinates = hasResolvedCoordinates;
            this.resolvedX = resolvedX;
            this.resolvedY = resolvedY;
        }

        public int opcode() { return opcode; }
        public long elapsedTick() { return elapsedTick; }
        public long limit() { return limit; }
        public boolean completionRequired() { return completionRequired; }
        public boolean hasResolvedCoordinates() { return hasResolvedCoordinates; }
        public short resolvedX() {
            if (!hasResolvedCoordinates) throw new IllegalStateException("opcode has no coordinate pair");
            return resolvedX;
        }
        public short resolvedY() {
            if (!hasResolvedCoordinates) throw new IllegalStateException("opcode has no coordinate pair");
            return resolvedY;
        }
    }

    /**
     * Evaluates one entry using the same signed-short/u32 reads as the pinned
     * legacy source. scriptInterpolationX/scriptInterpolationY are used only for opcode-13 sentinels;
     * cameraOffsetX/cameraOffsetY are used only for opcode-1 sentinels.
     */
    public Result evaluate(DemoLegacyBufferLayout.RecordSlot slot, int tick,
                           short cameraOffsetX, short cameraOffsetY,
                           short scriptInterpolationX, short scriptInterpolationY) {
        if (slot == null) throw new IllegalArgumentException("record slot is required");
        if (tick < 0) throw new IllegalArgumentException("tick must be non-negative");
        int opcode = slot.opcode();
        DemoOpcodeOperandDescriptor descriptor = DemoOpcodeOperandDescriptor.forOpcode(opcode);
        if (opcode != 1 && opcode != 4 && opcode != 6 && opcode != 13)
            throw new IllegalArgumentException("timed gate evaluator supports only opcodes 1, 4, 6, and 13");

        DemoOperandAccessReader operands = new DemoOperandAccessReader(slot, descriptor);
        long limit;
        boolean hasCoordinates = false;
        short x = 0;
        short y = 0;

        if (opcode == 1) {
            limit = (short) operands.readU16LE(6);
            x = (short) operands.readU16LE(8);
            y = (short) operands.readU16LE(10);
            if (x == UNRESOLVED_COORDINATE_SENTINEL) x = cameraOffsetX;
            if (y == UNRESOLVED_COORDINATE_SENTINEL) y = cameraOffsetY;
            hasCoordinates = true;
        } else if (opcode == 4) {
            limit = (short) operands.readU16LE(14);
        } else if (opcode == 6) {
            limit = operands.readU32LE(2);
        } else {
            limit = (short) operands.readU16LE(6);
            x = (short) operands.readU16LE(8);
            y = (short) operands.readU16LE(10);
            if (x == UNRESOLVED_COORDINATE_SENTINEL) x = scriptInterpolationX;
            if (y == UNRESOLVED_COORDINATE_SENTINEL) y = scriptInterpolationY;
            hasCoordinates = true;
        }

        return new Result(opcode, tick, limit, tick > limit,
                hasCoordinates, x, y);
    }
}
