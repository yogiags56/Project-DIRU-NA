package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Opt-in one-record execution path for the audited timed opcodes.
 *
 * This composes the pure evaluator/planner with the bounded mutation adapter.
 * It intentionally does not walk record collections or own the interpreter
 * tick loop; callers remain responsible for scheduling and dispatch.
 */
public final class DemoTimedGateRecordExecutor {
    public static final class ExecutionResult {
        private final int opcode;
        private final int tick;
        private final long limit;
        private final boolean completionRequired;
        private final int writesApplied;
        private final boolean completionWritten;

        private ExecutionResult(DemoOpcodeTimedGateTransitionPlanner.Plan plan,
                                DemoTimedGateMutationAdapter.ApplyResult applied) {
            this.opcode = plan.opcode();
            this.tick = plan.tick();
            this.limit = plan.limit();
            this.completionRequired = plan.completionRequired();
            this.writesApplied = applied.writesApplied();
            this.completionWritten = applied.completionWritten();
        }

        public int opcode() { return opcode; }
        public int tick() { return tick; }
        public long limit() { return limit; }
        public boolean completionRequired() { return completionRequired; }
        public int writesApplied() { return writesApplied; }
        public boolean completionWritten() { return completionWritten; }
    }

    private final DemoOpcodeTimedGateTransitionPlanner planner =
            new DemoOpcodeTimedGateTransitionPlanner();
    private final DemoTimedGateMutationAdapter mutationAdapter =
            new DemoTimedGateMutationAdapter();

    public ExecutionResult execute(DemoLegacyBufferLayout.RecordSlot slot, int tick,
                                   short playerX, short playerY,
                                   short currentX, short currentY) {
        if (slot == null) throw new IllegalArgumentException("record slot is required");
        DemoOpcodeTimedGateTransitionPlanner.Plan plan = planner.plan(
                slot, tick, playerX, playerY, currentX, currentY);
        DemoTimedGateMutationAdapter.ApplyResult applied =
                mutationAdapter.apply(slot, plan);
        return new ExecutionResult(plan, applied);
    }
}
