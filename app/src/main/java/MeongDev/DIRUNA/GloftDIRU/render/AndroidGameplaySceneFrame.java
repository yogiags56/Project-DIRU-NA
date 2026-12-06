package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoGameplayRenderFrame;

/** Immutable Android scene envelope around a platform-neutral logical render frame. */
public final class AndroidGameplaySceneFrame {
    private final DemoGameplayRenderFrame renderFrame;
    private final float cameraX;
    private final float cameraY;

    public AndroidGameplaySceneFrame(DemoGameplayRenderFrame renderFrame,
            float cameraX, float cameraY) {
        if (renderFrame == null)
            throw new IllegalArgumentException("logical render frame is required");
        if (!Float.isFinite(cameraX) || !Float.isFinite(cameraY))
            throw new IllegalArgumentException("camera coordinates must be finite");
        this.renderFrame = renderFrame;
        this.cameraX = cameraX;
        this.cameraY = cameraY;
    }

    public DemoGameplayRenderFrame renderFrame() { return renderFrame; }
    public long simulationTick() { return renderFrame.simulationTick(); }
    public float cameraX() { return cameraX; }
    public float cameraY() { return cameraY; }
}
