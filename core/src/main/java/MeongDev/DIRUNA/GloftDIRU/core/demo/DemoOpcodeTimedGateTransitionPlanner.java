package MeongDev.DIRUNA.GloftDIRU.core.demo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Produces an ordered, immutable write plan for the source-audited timed
 * interpreter entries. It never mutates the shared legacy backing array.
 */
public final class DemoOpcodeTimedGateTransitionPlanner {
    public static final class ByteWrite {
        private final int offset;
        private final int value;
        private ByteWrite(int offset, int value) {
            this.offset = offset;
            this.value = value & 0xFF;
        }
        public int offset() { return offset; }
        public int value() { return value; }
    }

    public static final class Plan {
        private final int opcode;
        private final long limit;
        private final int tick;
        private final boolean completionRequired;
        private final List<ByteWrite> writes;
        private Plan(int opcode, long limit, int tick, boolean completionRequired,
                     List<ByteWrite> writes) {
            this.opcode = opcode;
            this.limit = limit;
            this.tick = tick;
            this.completionRequired = completionRequired;
            this.writes = Collections.unmodifiableList(new ArrayList<ByteWrite>(writes));
        }
        public int opcode() { return opcode; }
        public long limit() { return limit; }
        public int tick() { return tick; }
        public boolean completionRequired() { return completionRequired; }
        public List<ByteWrite> writes() { return writes; }
    }

    private final DemoOpcodeTimedGateEvaluator evaluator =
            new DemoOpcodeTimedGateEvaluator();

    public Plan plan(DemoLegacyBufferLayout.RecordSlot slot, int tick,
                     short cameraOffsetX, short cameraOffsetY, short scriptInterpolationX, short scriptInterpolationY) {
        if (slot == null) throw new IllegalArgumentException("record slot is required");
        int opcode = slot.opcode();
        DemoOpcodeTimedGateEvaluator.Result evaluation = evaluator.evaluate(
                slot, tick, cameraOffsetX, cameraOffsetY, scriptInterpolationX, scriptInterpolationY);

        List<ByteWrite> writes = new ArrayList<ByteWrite>();
        if (opcode == 1 || opcode == 13) {
            appendResolvedCoordinate(slot, writes, 8,
                    opcode == 1 ? cameraOffsetX : scriptInterpolationX);
            appendResolvedCoordinate(slot, writes, 10,
                    opcode == 1 ? cameraOffsetY : scriptInterpolationY);
        }
        // Legacy writes the completion byte only after sentinel resolution.
        if (evaluation.completionRequired()) writes.add(new ByteWrite(1, 1));
        return new Plan(opcode, evaluation.limit(), tick,
                evaluation.completionRequired(), writes);
    }

    private static void appendResolvedCoordinate(DemoLegacyBufferLayout.RecordSlot slot,
                                                 List<ByteWrite> writes,
                                                 int offset, short replacement) {
        if ((short) slot.readBackingU16(offset)
                != DemoOpcodeTimedGateEvaluator.UNRESOLVED_COORDINATE_SENTINEL) return;
        writes.add(new ByteWrite(offset, replacement));
        writes.add(new ByteWrite(offset + 1, replacement >> 8));
    }
}
