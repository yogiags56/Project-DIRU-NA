package MeongDev.DIRUNA.GloftDIRU.core.demo;

/**
 * Immutable per-frame coordinate sample shared by every timed-gate record.
 * Values retain the legacy signed-short representation; conversion from
 * gameplay tile/interpolation state remains the session owner's responsibility.
 */
public final class DemoFrameCoordinateSnapshot {
    private final short playerX;
    private final short playerY;
    private final short currentX;
    private final short currentY;

    public DemoFrameCoordinateSnapshot(short playerX, short playerY,
                                        short currentX, short currentY) {
        this.playerX = playerX;
        this.playerY = playerY;
        this.currentX = currentX;
        this.currentY = currentY;
    }

    public short playerX() { return playerX; }
    public short playerY() { return playerY; }
    public short currentX() { return currentX; }
    public short currentY() { return currentY; }
}
