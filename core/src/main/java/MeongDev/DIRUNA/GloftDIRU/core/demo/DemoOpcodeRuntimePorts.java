package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Explicit side-effect boundary for audited semantic commands.
 * Implementations may publish controller coordinates or submit a draw request.
 */
public interface DemoOpcodeRuntimePorts {
    interface CoordinatePort {
        void publishScriptCoordinates(short x, short y, int sourceOpcode, int scriptTick);
    }

    interface SpriteFramePort {
        void drawSpriteFrame(short spriteIndex, short frameIndex,
                             short x, short y, int sourceOpcode, int scriptTick);
    }
}
