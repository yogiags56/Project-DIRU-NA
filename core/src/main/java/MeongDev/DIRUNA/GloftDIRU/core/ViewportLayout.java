package MeongDev.DIRUNA.GloftDIRU.core;

/**
 * Immutable mapping from a logical game viewport to a physical surface.
 *
 * Uses aspect-fit scaling: the complete logical frame remains visible and any
 * unused physical area becomes letterbox/pillarbox space.
 */
public record ViewportLayout(
        int surfaceWidth,
        int surfaceHeight,
        float scale,
        float left,
        float top,
        float right,
        float bottom) {

    public ViewportLayout {
        if (surfaceWidth <= 0 || surfaceHeight <= 0) {
            throw new IllegalArgumentException("surface dimensions must be positive");
        }
        if (!Float.isFinite(scale) || scale <= 0f
                || !Float.isFinite(left) || !Float.isFinite(top)
                || !Float.isFinite(right) || !Float.isFinite(bottom)
                || right <= left || bottom <= top) {
            throw new IllegalArgumentException("viewport bounds and scale must be finite and positive");
        }
    }

    public static ViewportLayout fit(LogicalViewport logical, int surfaceWidth, int surfaceHeight) {
        if (logical == null) {
            throw new IllegalArgumentException("logical viewport is required");
        }
        if (surfaceWidth <= 0 || surfaceHeight <= 0) {
            throw new IllegalArgumentException("surface dimensions must be positive");
        }

        float scale = Math.min(
                (float) surfaceWidth / logical.width(),
                (float) surfaceHeight / logical.height());
        float contentWidth = logical.width() * scale;
        float contentHeight = logical.height() * scale;
        float left = (surfaceWidth - contentWidth) * 0.5f;
        float top = (surfaceHeight - contentHeight) * 0.5f;

        return new ViewportLayout(surfaceWidth, surfaceHeight, scale,
                left, top, left + contentWidth, top + contentHeight);
    }

    public float physicalX(float logicalX) {
        return left + logicalX * scale;
    }

    public float physicalY(float logicalY) {
        return top + logicalY * scale;
    }
}
