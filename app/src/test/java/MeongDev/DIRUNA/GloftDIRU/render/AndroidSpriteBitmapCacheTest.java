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
public final class AndroidSpriteBitmapCacheTest {
    private static Bitmap bitmap(int width, int height) {
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
    }

    @Test public void usesAccessOrderAndEvictsLeastRecentlyUsedEntry() {
        AndroidSpriteBitmapCache cache = new AndroidSpriteBitmapCache(32);
        DemoSpriteModuleImage a = DemoSpriteModuleImage.of(2, 2, new int[4]);
        DemoSpriteModuleImage b = DemoSpriteModuleImage.of(2, 2, new int[4]);
        DemoSpriteModuleImage c = DemoSpriteModuleImage.of(2, 2, new int[4]);
        Bitmap ba = bitmap(2, 2), bb = bitmap(2, 2), bc = bitmap(2, 2);

        assertTrue(cache.put(a, 0, ba));
        assertTrue(cache.put(b, 0, bb));
        assertSame(ba, cache.get(a, 0));
        assertTrue(cache.put(c, 0, bc));

        assertSame(ba, cache.get(a, 0));
        assertNull(cache.get(b, 0));
        assertSame(bc, cache.get(c, 0));
        assertTrue(bb.isRecycled());
        assertFalse(ba.isRecycled());
        assertEquals(32, cache.cachedBytes());
        cache.clear();
        assertTrue(ba.isRecycled());
        assertTrue(bc.isRecycled());
        assertEquals(0, cache.cachedBytes());
    }

    @Test public void keysUseImageIdentityAndOrientation() {
        AndroidSpriteBitmapCache cache = new AndroidSpriteBitmapCache(128);
        DemoSpriteModuleImage first = DemoSpriteModuleImage.of(1, 1, new int[]{Color.RED});
        DemoSpriteModuleImage second = DemoSpriteModuleImage.of(1, 1, new int[]{Color.RED});
        Bitmap a = bitmap(1, 1), b = bitmap(1, 1), c = bitmap(1, 1);

        assertTrue(cache.put(first, 0, a));
        assertTrue(cache.put(first, 1, b));
        assertTrue(cache.put(second, 0, c));
        assertSame(a, cache.get(first, 0));
        assertSame(b, cache.get(first, 1));
        assertSame(c, cache.get(second, 0));
        assertEquals(3, cache.entryCount());
        cache.clear();
    }

    @Test public void oversizedBitmapIsNotRetainedAndCanBeReleased() {
        AndroidSpriteBitmapCache cache = new AndroidSpriteBitmapCache(8);
        DemoSpriteModuleImage image = DemoSpriteModuleImage.of(2, 2, new int[4]);
        Bitmap oversized = bitmap(2, 2);
        assertFalse(cache.put(image, 0, oversized));
        assertEquals(0, cache.entryCount());
        assertFalse(oversized.isRecycled());
        cache.releaseTransient(oversized);
        assertTrue(oversized.isRecycled());
        assertEquals(0, cache.cachedBytes());
    }

    @Test public void removesOnlyTheRequestedImageAndItsOrientations() {
        AndroidSpriteBitmapCache cache = new AndroidSpriteBitmapCache(128);
        DemoSpriteModuleImage first = DemoSpriteModuleImage.of(1, 1, new int[]{1});
        DemoSpriteModuleImage second = DemoSpriteModuleImage.of(1, 1, new int[]{2});
        Bitmap a = bitmap(1, 1), b = bitmap(1, 1), c = bitmap(1, 1);
        cache.put(first, 0, a);
        cache.put(first, 1, b);
        cache.put(second, 0, c);

        cache.remove(first);
        assertTrue(a.isRecycled());
        assertTrue(b.isRecycled());
        assertFalse(c.isRecycled());
        assertEquals(1, cache.entryCount());
        assertEquals(4, cache.cachedBytes());
        cache.clear();
    }

    @Test public void rejectsInvalidBudgetKeysAndBitmapValues() {
        try { new AndroidSpriteBitmapCache(-1); fail("negative budget"); }
        catch (IllegalArgumentException expected) { }
        AndroidSpriteBitmapCache cache = new AndroidSpriteBitmapCache(32);
        try { cache.put(null, 0, bitmap(1, 1)); fail("null image"); }
        catch (IllegalArgumentException expected) { }
        try { cache.put(DemoSpriteModuleImage.of(1, 1, new int[]{1}), 4, bitmap(1, 1)); fail("bad orientation"); }
        catch (IllegalArgumentException expected) { }
        try { cache.put(DemoSpriteModuleImage.of(1, 1, new int[]{1}), 0, null); fail("null bitmap"); }
        catch (IllegalArgumentException expected) { }
        cache.clear();
    }

    @Test public void rendererRespectsBudgetAndRecreatesEvictedBitmap() {
        AndroidSpriteBitmapCache cache = new AndroidSpriteBitmapCache(16);
        AndroidSpriteCanvasRenderer renderer = new AndroidSpriteCanvasRenderer(cache);
        DemoSpriteModuleImage first = DemoSpriteModuleImage.of(2, 2, new int[]{
                Color.RED, Color.GREEN, Color.BLUE, Color.WHITE
        });
        DemoSpriteModuleImage second = DemoSpriteModuleImage.of(2, 2, new int[]{
                Color.YELLOW, Color.CYAN, Color.MAGENTA, Color.BLACK
        });
        Bitmap target = bitmap(8, 4);
        Canvas canvas = new Canvas(target);

        renderer.draw(canvas, DemoSpriteAnimatorDrawPlan.module(first, 0, 0, 0));
        assertEquals(16, renderer.cachedBitmapBytes());
        renderer.draw(canvas, DemoSpriteAnimatorDrawPlan.module(second, 2, 0, 0));
        assertEquals(16, renderer.cachedBitmapBytes());
        assertEquals(1, renderer.cachedBitmapCount());
        renderer.draw(canvas, DemoSpriteAnimatorDrawPlan.module(first, 4, 0, 0));
        assertEquals(Color.RED, target.getPixel(4, 0));
        assertEquals(1, renderer.cachedBitmapCount());
        assertEquals(16, renderer.cachedBitmapBytes());

        renderer.release(first);
        assertEquals(0, renderer.cachedBitmapCount());
        renderer.clear();
        target.recycle();
    }
}
