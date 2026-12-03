package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.LogicalViewport;
import MeongDev.DIRUNA.GloftDIRU.core.ViewportLayout;

import android.graphics.Canvas;
import android.graphics.Matrix;

/**
 * Applies a centered aspect-fit logical viewport to an Android Canvas.
 *
 * Call begin() before drawing a frame and restore() with its returned save
 * count afterward. The content clip is established in physical coordinates
 * before logical scaling and camera translation are applied.
 */
public final class AndroidCanvasViewport {
    private AndroidCanvasViewport() { }

    public static ViewportLayout begin(Canvas canvas, LogicalViewport logical,
            int surfaceWidth, int surfaceHeight, float cameraX, float cameraY) {
        if (canvas == null) {
            throw new IllegalArgumentException("canvas is required");
        }
        if (!Float.isFinite(cameraX) || !Float.isFinite(cameraY)) {
            throw new IllegalArgumentException("camera coordinates must be finite");
        }

        ViewportLayout layout = ViewportLayout.fit(logical, surfaceWidth, surfaceHeight);
        canvas.save();
        canvas.clipRect(layout.left(), layout.top(), layout.right(), layout.bottom());
        Matrix logicalToSurface = new Matrix();
        logicalToSurface.setValues(new float[]{
                layout.scale(), 0f, layout.left() - layout.scale() * cameraX,
                0f, layout.scale(), layout.top() - layout.scale() * cameraY,
                0f, 0f, 1f
        });
        canvas.setMatrix(logicalToSurface);
        return layout;
    }

    public static void restore(Canvas canvas) {
        if (canvas == null) {
            throw new IllegalArgumentException("canvas is required");
        }
        canvas.restore();
    }
}
