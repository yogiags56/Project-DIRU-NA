package MeongDev.DIRUNA.GloftDIRU.render;

import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawPlan;
import MeongDev.DIRUNA.GloftDIRU.core.demo.DemoSpriteAnimatorDrawCommand;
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
        // Build a minimal metadata-independent MODULE plan through the production resolver.
        // The helper below uses a package-private test fixture from core.
        return AndroidSpriteCanvasRendererTestFixtures.modulePlan(image, flags);
    }

    @Test public void drawsModulePixelsAtRequestedLocation() {
        DemoSpriteModuleImage image = DemoSpriteModuleImage.of(2, 2, new int[]{
                Color.RED, Color.GREEN, Color.BLUE, Color.WHITE
        });
        AndroidSpriteCanvasRenderer renderer = new AndroidSpriteCanvasRenderer();
        Bitmap target = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888);
        renderer.draw(new Canvas(target), modulePlan(image, 0));
        assertEquals(Color.RED, target.getPixel(2, 3));
        assertEquals(Color.GREEN, target.getPixel(3, 3));
        assertEquals(Color.BLUE, target.getPixel(2, 4));
        assertEquals(Color.WHITE, target.getPixel(3, 4));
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
        assertEquals(Color.GREEN, target.getPixel(2, 3));
        assertEquals(Color.RED, target.getPixel(3, 3));
        renderer.draw(new Canvas(target), modulePlan(image, 2));
        assertEquals(Color.BLUE, target.getPixel(2, 3));
        assertEquals(Color.RED, target.getPixel(2, 4));
        renderer.clear();
        target.recycle();
    }
}
