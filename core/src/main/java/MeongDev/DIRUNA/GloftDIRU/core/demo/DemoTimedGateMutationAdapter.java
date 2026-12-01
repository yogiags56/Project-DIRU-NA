package MeongDev.DIRUNA.GloftDIRU.core.demo;

import java.util.List;

/**
 * Applies a detached timed-gate write plan to its owning logical record.
 * Every write is range-checked before the first byte is changed, preventing
 * partial writes and sibling-record corruption.
 */
public final class DemoTimedGateMutationAdapter {
    public static final class ApplyResult {
        private final int opcode;
        private final int writesApplied;
        private final boolean completionWritten;
        private ApplyResult(int opcode, int writesApplied, boolean completionWritten) {
            this.opcode = opcode;
            this.writesApplied = writesApplied;
            this.completionWritten = completionWritten;
        }
        public int opcode() { return opcode; }
        public int writesApplied() { return writesApplied; }
        public boolean completionWritten() { return completionWritten; }
    }

    public ApplyResult apply(DemoLegacyBufferLayout.RecordSlot slot,
                             DemoOpcodeTimedGateTransitionPlanner.Plan plan) {
        if (slot == null || plan == null)
            throw new IllegalArgumentException("record slot and transition plan are required");
        if (slot.opcode() != plan.opcode())
            throw new IllegalArgumentException("transition plan opcode does not match record slot");

        List<DemoOpcodeTimedGateTransitionPlanner.ByteWrite> writes = plan.writes();
        // Preflight all offsets and values before applying any mutation.
        for (DemoOpcodeTimedGateTransitionPlanner.ByteWrite write : writes) {
            if (write == null) throw new IllegalArgumentException("transition plan contains null write");
            if (!slot.isWithinLogicalRecord(write.offset(), 1))
                throw new IllegalArgumentException("transition write exceeds logical record boundary at "
                        + write.offset());
            if (write.value() < 0 || write.value() > 255)
                throw new IllegalArgumentException("transition write is not an unsigned byte");
        }

        boolean completionWritten = false;
        for (DemoOpcodeTimedGateTransitionPlanner.ByteWrite write : writes) {
            slot.writeLogicalU8(write.offset(), write.value());
            if (write.offset() == 1 && write.value() == 1) completionWritten = true;
        }
        return new ApplyResult(plan.opcode(), writes.size(), completionWritten);
    }
}
