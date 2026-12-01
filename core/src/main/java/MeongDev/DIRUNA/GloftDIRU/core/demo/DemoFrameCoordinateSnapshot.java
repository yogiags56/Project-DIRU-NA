package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Immutable per-frame coordinate sample shared by every timed-gate record.
 * Values retain the legacy signed-short representation; conversion from
 * camera-follow and script-interpolation state remains the session owner's responsibility.
 */
public final class DemoFrameCoordinateSnapshot {
    private final short cameraOffsetX;
    private final short cameraOffsetY;
    private final short scriptInterpolationX;
    private final short scriptInterpolationY;

    public DemoFrameCoordinateSnapshot(short cameraOffsetX, short cameraOffsetY,
                                        short scriptInterpolationX, short scriptInterpolationY) {
        this.cameraOffsetX = cameraOffsetX;
        this.cameraOffsetY = cameraOffsetY;
        this.scriptInterpolationX = scriptInterpolationX;
        this.scriptInterpolationY = scriptInterpolationY;
    }

    public short cameraOffsetX() { return cameraOffsetX; }
    public short cameraOffsetY() { return cameraOffsetY; }
    public short scriptInterpolationX() { return scriptInterpolationX; }
    public short scriptInterpolationY() { return scriptInterpolationY; }
}
