package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Immutable semantic output for the audited opcode-4 and opcode-13 producers.
 * Commands describe intent only; applying them belongs to explicit runtime ports.
 */
public final class DemoOpcodeSemanticCommand {
    public enum Kind {
        SCRIPT_COORDINATE_UPDATE,
        SPRITE_FRAME_DRAW
    }

    private final Kind kind;
    private final int sourceOpcode;
    private final int effectiveScriptTick;
    private final short duration;
    private final short x;
    private final short y;
    private final short spriteIndex;
    private final short frameIndex;

    private DemoOpcodeSemanticCommand(Kind kind, int sourceOpcode, int tick,
                                      short duration, short x, short y,
                                      short spriteIndex, short frameIndex) {
        this.kind = kind;
        this.sourceOpcode = sourceOpcode;
        this.effectiveScriptTick = tick;
        this.duration = duration;
        this.x = x;
        this.y = y;
        this.spriteIndex = spriteIndex;
        this.frameIndex = frameIndex;
    }

    static DemoOpcodeSemanticCommand coordinateUpdate(int tick, short duration,
                                                        short x, short y) {
        return new DemoOpcodeSemanticCommand(Kind.SCRIPT_COORDINATE_UPDATE,
                13, tick, duration, x, y, (short) 0, (short) 0);
    }

    static DemoOpcodeSemanticCommand spriteFrameDraw(int tick, short duration,
                                                       short x, short y,
                                                       short spriteIndex, short frameIndex) {
        return new DemoOpcodeSemanticCommand(Kind.SPRITE_FRAME_DRAW,
                4, tick, duration, x, y, spriteIndex, frameIndex);
    }

    public Kind kind() { return kind; }
    public int sourceOpcode() { return sourceOpcode; }
    public int effectiveScriptTick() { return effectiveScriptTick; }
    public short duration() { return duration; }
    public short x() { return x; }
    public short y() { return y; }
    public short spriteIndex() { return spriteIndex; }
    public short frameIndex() { return frameIndex; }
}
