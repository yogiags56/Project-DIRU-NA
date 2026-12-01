package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Publishes audited opcode-13 script interpolation coordinates to the
 * interpreter controller while preserving the current camera offsets.
 *
 * This adapter deliberately does not convert world coordinates to screen
 * coordinates. That transform belongs to the renderer/camera boundary.
 */
public final class DemoInterpreterControllerCoordinatePort
        implements DemoOpcodeRuntimePorts.CoordinatePort {
    private final DemoInterpreterRuntimeController controller;

    public DemoInterpreterControllerCoordinatePort(
            DemoInterpreterRuntimeController controller) {
        if (controller == null)
            throw new IllegalArgumentException("interpreter controller is required");
        this.controller = controller;
    }

    @Override
    public void publishScriptCoordinates(short x, short y,
                                         int sourceOpcode, int scriptTick) {
        if (sourceOpcode != 13)
            throw new IllegalArgumentException("coordinate publication requires opcode 13");
        if (scriptTick < 0)
            throw new IllegalArgumentException("script tick must be non-negative");

        DemoFrameCoordinateSnapshot current = controller.frameCoordinateSnapshot();
        short cameraX = current == null ? 0 : current.cameraOffsetX();
        short cameraY = current == null ? 0 : current.cameraOffsetY();
        controller.updateFrameCoordinates(cameraX, cameraY, x, y);
    }
}
