package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteModuleImage;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public final class AndroidSpriteCanvasRendererTest {
    private DemoSpriteAnimatorDrawPlan modulePlan(DemoSpriteModuleImage image, int flags) {
        return DemoSpriteAnimatorDrawPlan.module(image, 2, 3, flags);
    }

    @Test public void drawsModulePixelsAtRequestedLocation() {
        DemoSpriteModuleImage image = DemoSpriteModuleImage.of(2, 2, new int[]{
                Color.RED, Color.GREEN, Color.BLUE, Color.WHITE
        });
        AndroidSpriteCanvasRenderer renderer = new AndroidSpriteCanvasRenderer();
        Bitmap target = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888);
        renderer.draw(new Canvas(target), modulePlan(image, 0));
        assertEquals("top-left pixel", Color.RED, target.getPixel(2, 3));
        assertEquals("top-right pixel", Color.GREEN, target.getPixel(3, 3));
        assertEquals("bottom-left pixel", Color.BLUE, target.getPixel(2, 4));
        assertEquals("bottom-right pixel", Color.WHITE, target.getPixel(3, 4));
        assertEquals(1, renderer.cachedBitmapCount());
        renderer.clear();
        assertEquals(0, renderer.cachedBitmapCount());
        target.recycle();
    }

    @Test public void flipsPixelsHorizontallyAndVertically() {
        DemoSpriteModuleImage image = DemoSpriteModuleImage.of(2, 2, new int[]{
                Color.RED, Color.GREEN, Color.BLUE, Color.WHITE
        });
        AndroidSpriteCanvasRenderer renderer = new AndroidSpriteCanvasRenderer();
        Bitmap target = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888);
        renderer.draw(new Canvas(target), modulePlan(image, 1));
        assertEquals("horizontal flip left pixel", Color.GREEN, target.getPixel(2, 3));
        assertEquals("horizontal flip right pixel", Color.RED, target.getPixel(3, 3));
        renderer.draw(new Canvas(target), modulePlan(image, 2));
        assertEquals("vertical flip top pixel", Color.BLUE, target.getPixel(2, 3));
        assertEquals("vertical flip bottom pixel", Color.RED, target.getPixel(2, 4));
        renderer.draw(new Canvas(target), modulePlan(image, 3));
        assertEquals("combined flip top-left", Color.WHITE, target.getPixel(2, 3));
        assertEquals("combined flip top-right", Color.BLUE, target.getPixel(3, 3));
        assertEquals("combined flip bottom-left", Color.GREEN, target.getPixel(2, 4));
        assertEquals("combined flip bottom-right", Color.RED, target.getPixel(3, 4));
        assertEquals(3, renderer.cachedBitmapCount());
        renderer.clear();
        assertEquals(0, renderer.cachedBitmapCount());
        target.recycle();
    }

    @Test public void cachesEachOrientationPerImageIdentityAndClearIsIdempotent() {
        DemoSpriteModuleImage first = DemoSpriteModuleImage.of(1, 1, new int[]{Color.RED});
        DemoSpriteModuleImage second = DemoSpriteModuleImage.of(1, 1, new int[]{Color.RED});
        AndroidSpriteCanvasRenderer renderer = new AndroidSpriteCanvasRenderer();
        Bitmap target = Bitmap.createBitmap(16, 8, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(target);

        renderer.draw(canvas, DemoSpriteAnimatorDrawPlan.module(first, 0, 0, 0));
        renderer.draw(canvas, DemoSpriteAnimatorDrawPlan.module(first, 2, 0, 0));
        assertEquals("same image/orientation reuses bitmap", 1, renderer.cachedBitmapCount());

        renderer.draw(canvas, DemoSpriteAnimatorDrawPlan.module(first, 4, 0, 1));
        renderer.draw(canvas, DemoSpriteAnimatorDrawPlan.module(first, 6, 0, 2));
        renderer.draw(canvas, DemoSpriteAnimatorDrawPlan.module(first, 8, 0, 3));
        assertEquals("all four orientations cached once", 4, renderer.cachedBitmapCount());

        renderer.draw(canvas, DemoSpriteAnimatorDrawPlan.module(second, 10, 0, 0));
        assertEquals("distinct image identity has independent cache", 5, renderer.cachedBitmapCount());

        renderer.clear();
        assertEquals(0, renderer.cachedBitmapCount());
        renderer.clear();
        assertEquals("clear remains safe when repeated", 0, renderer.cachedBitmapCount());
        target.recycle();
    }

    @Test public void preservesTransparentSemiTransparentAndOpaqueArgbPixels() {
        DemoSpriteModuleImage image = DemoSpriteModuleImage.of(3, 1, new int[]{
                0x00406080, 0x80406080, 0xff123456
        });
        AndroidSpriteCanvasRenderer renderer = new AndroidSpriteCanvasRenderer();
        Bitmap target = Bitmap.createBitmap(3, 1, Bitmap.Config.ARGB_8888);

        renderer.draw(new Canvas(target), DemoSpriteAnimatorDrawPlan.module(image, 0, 0, 0));

        assertEquals("transparent pixel stays transparent", 0, Color.alpha(target.getPixel(0, 0)));
        assertEquals("semi-transparent alpha is retained", 128, Color.alpha(target.getPixel(1, 0)));
        assertEquals("semi-transparent RGB is retained", 0x80406080, target.getPixel(1, 0));
        assertEquals("opaque pixel is unchanged", 0xff123456, target.getPixel(2, 0));

        renderer.clear();
        target.recycle();
    }
}
