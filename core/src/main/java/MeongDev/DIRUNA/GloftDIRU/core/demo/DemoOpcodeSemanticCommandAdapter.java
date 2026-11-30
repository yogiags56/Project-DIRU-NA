package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Bridges audited pure evaluators to immutable semantic commands.
 * It does not mutate controller, stage, renderer, or record-buffer state.
 */
public final class DemoOpcodeSemanticCommandAdapter {
    private final DemoOpcode13InterpolationEvaluator coordinateEvaluator;
    private final DemoOpcode4AnimationEvaluator spriteEvaluator;

    public DemoOpcodeSemanticCommandAdapter() {
        this(new DemoOpcode13InterpolationEvaluator(),
                new DemoOpcode4AnimationEvaluator());
    }

    DemoOpcodeSemanticCommandAdapter(DemoOpcode13InterpolationEvaluator coordinateEvaluator,
                                     DemoOpcode4AnimationEvaluator spriteEvaluator) {
        if (coordinateEvaluator == null || spriteEvaluator == null)
            throw new IllegalArgumentException("opcode evaluators are required");
        this.coordinateEvaluator = coordinateEvaluator;
        this.spriteEvaluator = spriteEvaluator;
    }

    public DemoOpcodeSemanticCommand create(DemoLegacyBufferLayout.RecordSlot slot,
                                            int scriptFrameTick) {
        if (slot == null) throw new IllegalArgumentException("record slot is required");
        if (slot.opcode() == 13) {
            DemoOpcode13InterpolationEvaluator.Result result =
                    coordinateEvaluator.evaluate(slot, scriptFrameTick);
            return DemoOpcodeSemanticCommand.coordinateUpdate(
                    result.effectiveTick(), result.duration(), result.x(), result.y());
        }
        if (slot.opcode() == 4) {
            DemoOpcode4AnimationEvaluator.Result result =
                    spriteEvaluator.evaluate(slot, scriptFrameTick);
            return DemoOpcodeSemanticCommand.spriteFrameDraw(
                    result.effectiveTick(), result.duration(), result.x(), result.y(),
                    result.spriteIndex(), result.frameIndex());
        }
        throw new IllegalArgumentException(
                "no semantic command adapter for opcode " + slot.opcode());
    }
}
