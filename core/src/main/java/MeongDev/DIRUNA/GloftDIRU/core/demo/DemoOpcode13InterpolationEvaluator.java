package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Pure reproduction of the pinned legacy opcode-13 script-coordinate interpolation.
 *
 * This is deliberately separate from timed-gate evaluation: it computes the
 * script controller's current interpolated coordinate pair from the opcode's
 * signed-short operands and the caller-supplied script frame counter.
 */
public final class DemoOpcode13InterpolationEvaluator {
    public static final class Result {
        private final int effectiveTick;
        private final short duration;
        private final short x;
        private final short y;

        private Result(int effectiveTick, short duration, short x, short y) {
            this.effectiveTick = effectiveTick;
            this.duration = duration;
            this.x = x;
            this.y = y;
        }

        public int effectiveTick() { return effectiveTick; }
        public short duration() { return duration; }
        public short x() { return x; }
        public short y() { return y; }
    }

    /**
     * Operand layout from c.java opcode 13:
     * +2 startX, +4 startY, +6 duration, +8 targetX, +10 targetY.
     * Every operand is read as little-endian u16 then narrowed to signed short.
     */
    public Result evaluate(DemoLegacyBufferLayout.RecordSlot slot, int scriptFrameTick) {
        if (slot == null) throw new IllegalArgumentException("record slot is required");
        if (slot.opcode() != 13)
            throw new IllegalArgumentException("opcode 13 record is required");

        short startX = (short) slot.readBackingU16(2);
        short startY = (short) slot.readBackingU16(4);
        short duration = (short) slot.readBackingU16(6);
        short targetX = (short) slot.readBackingU16(8);
        short targetY = (short) slot.readBackingU16(10);

        int effectiveTick = scriptFrameTick;
        if (effectiveTick > duration) effectiveTick = duration;

        // Keep Java int arithmetic and signed-short narrowing identical to source.
        short x = (short) ((startX * effectiveTick
                + targetX * (duration - effectiveTick)) / duration);
        short y = (short) ((startY * effectiveTick
                + targetY * (duration - effectiveTick)) / duration);
        return new Result(effectiveTick, duration, x, y);
    }
}
