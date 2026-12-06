package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawCommand;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteFrameCompositor;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleImage;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteLoadedResource;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteResourceRegistry;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;


/**
 * Android Canvas backend for renderer-neutral DIRU-NA sprite draw plans.
 *
 * Create and use on the render thread. Bitmap memory is bounded by the configured
 * LRU cache budget; call clear() when rendering resources are released.
 */
public final class AndroidSpriteCanvasRenderer {
    private final AndroidSpriteBitmapCache bitmapCache;
    private final Paint paint = new Paint();

    public AndroidSpriteCanvasRenderer() {
        this(new AndroidSpriteBitmapCache());
    }

    public AndroidSpriteCanvasRenderer(AndroidSpriteBitmapCache bitmapCache) {
        if (bitmapCache == null) throw new IllegalArgumentException("bitmap cache is required");
        this.bitmapCache = bitmapCache;
        paint.setFilterBitmap(false);
        paint.setDither(false);
        paint.setAntiAlias(false);
    }

    public void draw(Canvas canvas, DemoSpriteAnimatorDrawPlan plan) {
        if (canvas == null || plan == null)
            throw new IllegalArgumentException("canvas and draw plan are required");
        if (plan.kind() == DemoSpriteAnimatorDrawCommand.Kind.NONE) return;

        if (plan.kind() == DemoSpriteAnimatorDrawCommand.Kind.MODULE) {
            drawModule(canvas, plan.module(), plan.x(), plan.y(), plan.flags());
            return;
        }

        DemoSpriteFrameCompositor.Composition composition = plan.composition();
        if (composition == null)
            throw new IllegalArgumentException("draw plan has no frame composition");
        for (int i = 0; i < composition.layerCount(); i++) {
            DemoSpriteFrameCompositor.Layer layer = composition.layer(i);
            drawModule(canvas, layer.image(), layer.x(), layer.y(), layer.flags());
        }
    }

    private void drawModule(Canvas canvas, DemoSpriteModuleImage image,
            int x, int y, int flags) {
        if (image == null || image.width() <= 0 || image.height() <= 0) return;
        int orientation = ((flags & DemoSpriteFrameCompositor.FLAG_FLIP_X) != 0 ? 1 : 0)
                | ((flags & DemoSpriteFrameCompositor.FLAG_FLIP_Y) != 0 ? 2 : 0);
        Bitmap bitmap = bitmapCache.get(image, orientation);
        boolean transientBitmap = false;
        if (bitmap == null) {
            bitmap = createBitmap(image, orientation);
            transientBitmap = !bitmapCache.put(image, orientation, bitmap);
        }
        try {
            canvas.drawBitmap(bitmap, (float) x, (float) y, paint);
        } finally {
            if (transientBitmap) bitmapCache.releaseTransient(bitmap);
        }
    }

    /**
     * Materializes the four J2ME module orientations as exact ARGB pixel arrays.
     * This avoids backend-dependent Canvas matrix edge behavior for 1px sprites.
     */
    private static Bitmap createBitmap(DemoSpriteModuleImage image, int orientation) {
        boolean flipX = (orientation & 1) != 0;
        boolean flipY = (orientation & 2) != 0;
        int width = image.width();
        int height = image.height();
        int[] source = image.copyArgb();
        int[] pixels = new int[source.length];
        for (int sourceY = 0; sourceY < height; sourceY++) {
            for (int sourceX = 0; sourceX < width; sourceX++) {
                int targetX = flipX ? width - 1 - sourceX : sourceX;
                int targetY = flipY ? height - 1 - sourceY : sourceY;
                pixels[targetY * width + targetX] = source[sourceY * width + sourceX];
            }
        }

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bitmap.setHasAlpha(true);
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
        return bitmap;
    }

    /** Release cached Android bitmaps when the sprite resource is unloaded. */
    public void clear() { bitmapCache.clear(); }

    public void release(DemoSpriteModuleImage image) { bitmapCache.remove(image); }

    /**
     * Prunes cached bitmaps that are no longer reachable from the current
     * registry snapshot. Call between frames on the render thread.
     *
     * @return number of cached bitmap orientations removed
     */
    public int reconcileResources(DemoSpriteResourceRegistry.Snapshot snapshot) {
        if (snapshot == null)
            throw new IllegalArgumentException("resource registry snapshot is required");
        Set<DemoSpriteModuleImage> liveImages =
                Collections.newSetFromMap(
                        new IdentityHashMap<DemoSpriteModuleImage, Boolean>());
        for (DemoSpriteLoadedResource resource : snapshot.resources().values()) {
            for (int i = 0; i < resource.moduleCount(); i++)
                liveImages.add(resource.moduleImage(i));
        }
        return bitmapCache.retainOnly(liveImages);
    }

    /** Evict cached orientations to a temporary memory target. */
    public int trimToBytes(long targetBytes) {
        return bitmapCache.trimToBytes(targetBytes);
    }

    public int cachedBitmapCount() { return bitmapCache.entryCount(); }
    public long cachedBitmapBytes() { return bitmapCache.cachedBytes(); }
    public long bitmapCacheBudgetBytes() { return bitmapCache.maxBytes(); }
}
