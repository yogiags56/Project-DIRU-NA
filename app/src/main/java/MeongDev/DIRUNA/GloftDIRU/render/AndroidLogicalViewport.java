package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;

import android.graphics.Canvas;
import android.graphics.Matrix;

/**
 * Applies a centered, aspect-preserving logical viewport to an Android Canvas.
 *
 * The full device surface is clipped; the logical game area is uniformly
 * scaled using FIT_CENTER semantics. Call beginFrame before drawing logical
 * game coordinates and close the returned frame to restore the Canvas.
 * Create and use this adapter on the render thread.
 */
public final class AndroidLogicalViewport {
    private final LogicalViewport logicalViewport;

    public AndroidLogicalViewport(LogicalViewport logicalViewport) {
        if (logicalViewport == null) {
            throw new IllegalArgumentException("logical viewport is required");
        }
        this.logicalViewport = logicalViewport;
    }

    public Frame beginFrame(Canvas canvas) {
        return beginFrame(canvas, 0f, 0f);
    }

    /** Begins a frame with camera translation expressed in logical game units. */
    public Frame beginFrame(Canvas canvas, float cameraX, float cameraY) {
        if (!Float.isFinite(cameraX) || !Float.isFinite(cameraY)) {
            throw new IllegalArgumentException("camera coordinates must be finite");
        }
        if (canvas == null) {
            throw new IllegalArgumentException("canvas is required");
        }
        int surfaceWidth = canvas.getWidth();
        int surfaceHeight = canvas.getHeight();
        if (surfaceWidth <= 0 || surfaceHeight <= 0) {
            throw new IllegalArgumentException("canvas dimensions must be positive");
        }

        float scale = Math.min(
                surfaceWidth / (float) logicalViewport.width(),
                surfaceHeight / (float) logicalViewport.height());
        float contentWidth = logicalViewport.width() * scale;
        float contentHeight = logicalViewport.height() * scale;
        float offsetX = (surfaceWidth - contentWidth) / 2f;
        float offsetY = (surfaceHeight - contentHeight) / 2f;

        int saveCount = canvas.save();

        // Clip in surface coordinates before applying the game transform.
        // This keeps letterbox/pillarbox regions excluded independently of camera.
        canvas.clipRect(offsetX, offsetY,
                offsetX + contentWidth, offsetY + contentHeight);

        // Map logical game coordinates directly to the centered device viewport.
        // A single matrix avoids order-dependent Canvas translate/scale behavior.
        Matrix logicalToSurface = new Matrix();
        logicalToSurface.setValues(new float[]{
                scale, 0f, offsetX - scale * cameraX,
                0f, scale, offsetY - scale * cameraY,
                0f, 0f, 1f
        });
        canvas.concat(logicalToSurface);

        return new Frame(canvas, saveCount, scale, offsetX, offsetY,
                contentWidth, contentHeight);
    }

    public LogicalViewport logicalViewport() {
        return logicalViewport;
    }

    /** Owns the temporary Canvas transform and restores it exactly once. */
    public static final class Frame implements AutoCloseable {
        private final Canvas canvas;
        private final int saveCount;
        private final float scale;
        private final float offsetX;
        private final float offsetY;
        private final float contentWidth;
        private final float contentHeight;
        private boolean closed;

        private Frame(Canvas canvas, int saveCount, float scale,
                float offsetX, float offsetY, float contentWidth, float contentHeight) {
            this.canvas = canvas;
            this.saveCount = saveCount;
            this.scale = scale;
            this.offsetX = offsetX;
            this.offsetY = offsetY;
            this.contentWidth = contentWidth;
            this.contentHeight = contentHeight;
        }

        public float scale() { return scale; }
        public float offsetX() { return offsetX; }
        public float offsetY() { return offsetY; }
        public float contentWidth() { return contentWidth; }
        public float contentHeight() { return contentHeight; }
        public boolean isClosed() { return closed; }

        @Override public void close() {
            if (closed) return;
            canvas.restoreToCount(saveCount);
            closed = true;
        }
    }
}
