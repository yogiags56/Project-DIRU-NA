package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimationTimeline;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorFrameResolver;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorTransform;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResource;

import android.graphics.Canvas;

/**
 * Owns one decoded sprite resource, its logical viewport, and Android bitmap cache.
 *
 * Create, draw, and close on the render thread. The caller supplies immutable
 * animation and hierarchy snapshots; this class never advances gameplay state.
 */
public final class AndroidSpriteResourceSession implements AutoCloseable {
    private final DemoSpriteResource resource;
    private final AndroidLogicalViewport viewport;
    private final AndroidSpriteRenderSession renderer = new AndroidSpriteRenderSession();
    private boolean closed;

    public AndroidSpriteResourceSession(byte[] payload, int paletteIndex) {
        this(payload, paletteIndex, LogicalViewport.INITIAL_PORTRAIT);
    }

    public AndroidSpriteResourceSession(byte[] payload, int paletteIndex,
            LogicalViewport logicalViewport) {
        if (logicalViewport == null) {
            throw new IllegalArgumentException("logical viewport is required");
        }
        resource = DemoSpriteResource.decode(payload, paletteIndex);
        viewport = new AndroidLogicalViewport(logicalViewport);
    }

    /** Draw one decoded module in logical coordinates, useful for static sprites and probes. */
    public void drawModule(Canvas canvas, int moduleIndex, int x, int y, int flags,
            float cameraX, float cameraY) {
        ensureOpen();
        DemoSpriteAnimatorDrawPlan plan = DemoSpriteAnimatorDrawPlan.module(
                resource.moduleImage(moduleIndex), x, y, flags);
        drawPlan(canvas, plan, cameraX, cameraY);
    }

    /** Draw one immutable animator snapshot; simulation remains owned by its caller. */
    public void drawAnimatorFrame(Canvas canvas,
            DemoSpriteAnimationTimeline.State animation,
            int moduleIndexWhenNotAnimating, int compositeFrameIndexWhenNotAnimating,
            DemoSpriteAnimatorTransform.Position local,
            int[] parentX, int[] parentY, int flags,
            float cameraX, float cameraY) {
        ensureOpen();
        DemoSpriteAnimatorDrawPlan plan = DemoSpriteAnimatorFrameResolver.resolvePlan(
                true, animation, moduleIndexWhenNotAnimating,
                compositeFrameIndexWhenNotAnimating, local, parentX, parentY, flags, resource);
        drawPlan(canvas, plan, cameraX, cameraY);
    }

    public DemoSpriteResource resource() {
        ensureOpen();
        return resource;
    }

    public int cachedBitmapCount() {
        ensureOpen();
        return renderer.cachedBitmapCount();
    }

    public boolean isClosed() { return closed; }

    private void drawPlan(Canvas canvas, DemoSpriteAnimatorDrawPlan plan,
            float cameraX, float cameraY) {
        try (AndroidLogicalViewport.Frame ignored =
                     viewport.beginFrame(canvas, cameraX, cameraY)) {
            renderer.draw(canvas, plan);
        }
    }

    @Override public void close() {
        if (closed) return;
        renderer.close();
        closed = true;
    }

    private void ensureOpen() {
        if (closed) throw new IllegalStateException("sprite resource session is closed");
    }
}
