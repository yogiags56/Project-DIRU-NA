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
}
