package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;

import android.graphics.Canvas;

/**
 * Owns one renderer/cache lifetime for a sprite resource set.
 *
 * Create, draw, and close this session on the same render thread. Closing is
 * idempotent and releases all cached Android bitmaps. A closed session cannot
 * be reused; create a new session after loading a new sprite resource set.
 */
public final class AndroidSpriteRenderSession implements AutoCloseable {
    private final AndroidSpriteCanvasRenderer renderer;
    private boolean closed;

    public AndroidSpriteRenderSession() {
        this(new AndroidSpriteCanvasRenderer());
    }

    AndroidSpriteRenderSession(AndroidSpriteCanvasRenderer renderer) {
        if (renderer == null) throw new IllegalArgumentException("renderer is required");
        this.renderer = renderer;
    }

    public void draw(Canvas canvas, DemoSpriteAnimatorDrawPlan plan) {
        ensureOpen();
        renderer.draw(canvas, plan);
    }

    public int cachedBitmapCount() {
        ensureOpen();
        return renderer.cachedBitmapCount();
    }

    public boolean isClosed() {
        return closed;
    }

    @Override public void close() {
        if (closed) return;
        renderer.clear();
        closed = true;
    }

    private void ensureOpen() {
        if (closed) throw new IllegalStateException("sprite render session is closed");
    }
}
