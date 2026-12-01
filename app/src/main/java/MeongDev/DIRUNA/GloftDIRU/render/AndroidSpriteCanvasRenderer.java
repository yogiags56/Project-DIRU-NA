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
    private final Map<DemoSpriteModuleImage, Bitmap> bitmapCache = new IdentityHashMap<>();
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
        Bitmap bitmap = bitmapFor(image);
        boolean flipX = (flags & DemoSpriteFrameCompositor.FLAG_FLIP_X) != 0;
        boolean flipY = (flags & DemoSpriteFrameCompositor.FLAG_FLIP_Y) != 0;
        if (!flipX && !flipY) {
            canvas.drawBitmap(bitmap, (float) x, (float) y, paint);
            return;
        }

        // Scale around the module center. This keeps the top-left destination
        // stable for horizontal, vertical and combined flips on Android Canvas.
        int save = canvas.save();
        try {
            canvas.scale(flipX ? -1f : 1f, flipY ? -1f : 1f,
                    x + image.width() / 2f, y + image.height() / 2f);
            canvas.drawBitmap(bitmap, (float) x, (float) y, paint);
        } finally {
            canvas.restoreToCount(save);
        }
    }

    private Bitmap bitmapFor(DemoSpriteModuleImage image) {
        Bitmap cached = bitmapCache.get(image);
        if (cached != null && !cached.isRecycled()) return cached;
        Bitmap bitmap = Bitmap.createBitmap(image.width(), image.height(),
                Bitmap.Config.ARGB_8888);
        bitmap.setHasAlpha(true);
        bitmap.setPixels(image.copyArgb(), 0, image.width(),
                0, 0, image.width(), image.height());
        bitmapCache.put(image, bitmap);
        return bitmap;
    }

    /** Release cached Android bitmaps when the sprite resource is unloaded. */
    public void clear() {
        for (Bitmap bitmap : bitmapCache.values()) {
            if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
        }
        bitmapCache.clear();
    }

    public int cachedBitmapCount() {
        return bitmapCache.size();
    }
}
