package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawCommand;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteFrameCompositor;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleImage;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Android Canvas backend for renderer-neutral DIRU-NA sprite draw plans.
 *
 * Create and use on the render thread. Bitmap instances are cached by immutable
 * module-image identity; call clear() when the owning sprite resource is released.
 */
public final class AndroidSpriteCanvasRenderer {
    private final Map<DemoSpriteModuleImage, Bitmap[]> bitmapCache = new IdentityHashMap<>();
    private final Paint paint = new Paint();

    public AndroidSpriteCanvasRenderer() {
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
        Bitmap bitmap = bitmapFor(image, flags);
        canvas.drawBitmap(bitmap, (float) x, (float) y, paint);
    }

    /**
     * Materializes the four J2ME module orientations as exact ARGB pixel arrays.
     * This avoids backend-dependent Canvas matrix edge behavior for 1px sprites.
     */
    private Bitmap bitmapFor(DemoSpriteModuleImage image, int flags) {
        boolean flipX = (flags & DemoSpriteFrameCompositor.FLAG_FLIP_X) != 0;
        boolean flipY = (flags & DemoSpriteFrameCompositor.FLAG_FLIP_Y) != 0;
        int variant = (flipX ? 1 : 0) | (flipY ? 2 : 0);

        Bitmap[] variants = bitmapCache.get(image);
        if (variants == null) {
            variants = new Bitmap[4];
            bitmapCache.put(image, variants);
        }
        Bitmap cached = variants[variant];
        if (cached != null && !cached.isRecycled()) return cached;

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
        variants[variant] = bitmap;
        return bitmap;
    }

    /** Release cached Android bitmaps when the sprite resource is unloaded. */
    public void clear() {
        for (Bitmap[] variants : bitmapCache.values()) {
            for (Bitmap bitmap : variants) {
                if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
            }
        }
        bitmapCache.clear();
    }

    public int cachedBitmapCount() {
        int count = 0;
        for (Bitmap[] variants : bitmapCache.values()) {
            for (Bitmap bitmap : variants) if (bitmap != null && !bitmap.isRecycled()) count++;
        }
        return count;
    }
}
