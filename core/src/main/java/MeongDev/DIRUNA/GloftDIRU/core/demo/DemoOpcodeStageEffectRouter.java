package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Explicit opt-in router for the two source-audited immediate stage-cell
 * effect families. It does not replace the trace-only opcode registry and
 * does not claim to execute downstream completion/dialogue labels.
 */
public final class DemoOpcodeStageEffectRouter {
    public static final class Result {
        private final int entryOpcode;
        private final DemoStageCellCallbackExecutor.Result callbackResult;
        private final DemoStageCompositeCellExecutor.Result compositeResult;

        private Result(int entryOpcode,
                       DemoStageCellCallbackExecutor.Result callbackResult,
                       DemoStageCompositeCellExecutor.Result compositeResult) {
            this.entryOpcode = entryOpcode;
            this.callbackResult = callbackResult;
            this.compositeResult = compositeResult;
        }

        public int entryOpcode() { return entryOpcode; }
        public boolean isComposite() { return compositeResult != null; }
        public DemoStageCellCallbackExecutor.Result callbackResult() { return callbackResult; }
        public DemoStageCompositeCellExecutor.Result compositeResult() { return compositeResult; }
    }

    private final DemoStageCellCallbackExecutor callbackExecutor;
    private final DemoStageCompositeCellExecutor compositeExecutor;

    public DemoOpcodeStageEffectRouter(DemoStageMutationAdapter stage) {
        if (stage == null) throw new IllegalArgumentException("stage adapter is required");
        callbackExecutor = new DemoStageCellCallbackExecutor(stage);
        compositeExecutor = new DemoStageCompositeCellExecutor(stage);
    }

    /**
     * Executes only audited immediate stage writes for opcodes 5, 8, 9, 25,
     * and 26. Unsupported opcodes fail closed before any stage mutation.
     */
    public Result execute(DemoLegacyBufferLayout.RecordSlot slot) {
        if (slot == null) throw new IllegalArgumentException("record slot is required");
        int opcode = slot.opcode();
        if (opcode == 5 || opcode == 8 || opcode == 9) {
            return new Result(opcode, callbackExecutor.execute(slot), null);
        }
        if (opcode == 25 || opcode == 26) {
            return new Result(opcode, null, compositeExecutor.execute(slot));
        }
        throw new IllegalArgumentException(
                "no audited immediate stage-effect route for opcode " + opcode);
    }
}
