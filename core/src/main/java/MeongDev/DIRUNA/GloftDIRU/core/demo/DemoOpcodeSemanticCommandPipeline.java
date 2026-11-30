package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Executes one audited semantic opcode record from evaluation through its
 * explicit side-effect port. The caller owns record ordering and script ticks.
 *
 * This pipeline intentionally does not advance the session, consume a record,
 * mutate script buffers, or infer a tick from gameplay frame time.
 */
public final class DemoOpcodeSemanticCommandPipeline {
    private final DemoOpcodeSemanticCommandAdapter adapter;
    private final DemoOpcodeSemanticCommandApplier applier;

    public DemoOpcodeSemanticCommandPipeline(
            DemoOpcodeSemanticCommandAdapter adapter,
            DemoOpcodeSemanticCommandApplier applier) {
        if (adapter == null || applier == null)
            throw new IllegalArgumentException("adapter and applier are required");
        this.adapter = adapter;
        this.applier = applier;
    }

    /**
     * Evaluates and applies exactly one opcode-4 or opcode-13 record.
     * If evaluation rejects the record, no runtime port is invoked.
     * If a runtime port throws, its exception propagates to the caller.
     */
    public DemoOpcodeSemanticCommand execute(
            DemoLegacyBufferLayout.RecordSlot slot, int scriptFrameTick) {
        DemoOpcodeSemanticCommand command = adapter.create(slot, scriptFrameTick);
        applier.apply(command);
        return command;
    }
}
