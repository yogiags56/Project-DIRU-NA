package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Applies one immutable semantic command to explicitly supplied runtime ports.
 * No Android or renderer implementation is coupled to this core class.
 */
public final class DemoOpcodeSemanticCommandApplier {
    private final DemoOpcodeRuntimePorts.CoordinatePort coordinatePort;
    private final DemoOpcodeRuntimePorts.SpriteFramePort spriteFramePort;

    public DemoOpcodeSemanticCommandApplier(
            DemoOpcodeRuntimePorts.CoordinatePort coordinatePort,
            DemoOpcodeRuntimePorts.SpriteFramePort spriteFramePort) {
        if (coordinatePort == null || spriteFramePort == null)
            throw new IllegalArgumentException("both runtime ports are required");
        this.coordinatePort = coordinatePort;
        this.spriteFramePort = spriteFramePort;
    }

    public void apply(DemoOpcodeSemanticCommand command) {
        if (command == null) throw new IllegalArgumentException("semantic command is required");
        switch (command.kind()) {
            case SCRIPT_COORDINATE_UPDATE:
                coordinatePort.publishScriptCoordinates(command.x(), command.y(),
                        command.sourceOpcode(), command.effectiveScriptTick());
                return;
            case SPRITE_FRAME_DRAW:
                spriteFramePort.drawSpriteFrame(command.spriteIndex(), command.frameIndex(),
                        command.x(), command.y(), command.sourceOpcode(),
                        command.effectiveScriptTick());
                return;
            default:
                throw new IllegalArgumentException("unsupported semantic command kind "
                        + command.kind());
        }
    }
}
