package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Pure reproduction of the pinned legacy opcode-4 animated-sprite draw operands.
 *
 * The original draw branch resolves a sprite and frame, then interpolates the
 * draw position using the script controller's buffer tick. This class computes
 * only those operands; it does not draw or mutate game state.
 */
public final class DemoOpcode4AnimationEvaluator {
    public static final class Result {
        private final int effectiveTick;
        private final short duration;
        private final short spriteIndex;
        private final short frameIndex;
        private final short x;
        private final short y;

        private Result(int effectiveTick, short duration, short spriteIndex,
                       short frameIndex, short x, short y) {
            this.effectiveTick = effectiveTick;
            this.duration = duration;
            this.spriteIndex = spriteIndex;
            this.frameIndex = frameIndex;
            this.x = x;
            this.y = y;
        }

        public int effectiveTick() { return effectiveTick; }
        public short duration() { return duration; }
        public short spriteIndex() { return spriteIndex; }
        public short frameIndex() { return frameIndex; }
        public short x() { return x; }
        public short y() { return y; }
    }

    /**
     * Operand layout from c.java's opcode-4 draw branch:
     * +2 startX, +4 startY, +6 shared target coordinate, +10 sprite index,
     * +12 frame index, +14 duration. Values are u16 little-endian narrowed
     * to signed short before use, matching the legacy source.
     *
     * The source reads +6 twice (once for each axis); this apparently unusual
     * shared target value is intentionally preserved pending stronger evidence.
     */
    public Result evaluate(DemoLegacyBufferLayout.RecordSlot slot, int scriptFrameTick) {
        if (slot == null) throw new IllegalArgumentException("record slot is required");
        if (slot.opcode() != 4)
            throw new IllegalArgumentException("opcode 4 record is required");

        short startX = (short) slot.readBackingU16(2);
        short startY = (short) slot.readBackingU16(4);
        short sharedTarget = (short) slot.readBackingU16(6);
        short spriteIndex = (short) slot.readBackingU16(10);
        short frameIndex = (short) slot.readBackingU16(12);
        short duration = (short) slot.readBackingU16(14);

        int effectiveTick = scriptFrameTick;
        if (effectiveTick > duration) effectiveTick = duration;

        // Keep source-level Java int arithmetic, division and short narrowing.
        short x = (short) ((sharedTarget * effectiveTick
                + startX * (duration - effectiveTick)) / duration);
        short y = (short) ((sharedTarget * effectiveTick
                + startY * (duration - effectiveTick)) / duration);

        return new Result(effectiveTick, duration, spriteIndex, frameIndex, x, y);
    }
}
