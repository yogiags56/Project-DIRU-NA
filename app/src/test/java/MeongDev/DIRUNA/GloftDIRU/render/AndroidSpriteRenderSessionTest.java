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
public final class AndroidSpriteRenderSessionTest {
    @Test public void closeReleasesCachedBitmapsAndIsIdempotent() {
        AndroidSpriteRenderSession session = new AndroidSpriteRenderSession();
        DemoSpriteModuleImage image = DemoSpriteModuleImage.of(1, 1,
                new int[]{Color.MAGENTA});
        DemoSpriteAnimatorDrawPlan plan = DemoSpriteAnimatorDrawPlan.module(image, 1, 1, 0);
        Bitmap target = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888);

        session.draw(new Canvas(target), plan);
        assertEquals(Color.MAGENTA, target.getPixel(1, 1));
        assertEquals(1, session.cachedBitmapCount());

        session.close();
        assertTrue(session.isClosed());
        session.close();
        assertEquals(0, target.getPixel(0, 0));
        target.recycle();
    }

    @Test public void closedSessionRejectsDrawAndCacheInspection() {
        AndroidSpriteRenderSession session = new AndroidSpriteRenderSession();
        session.close();

        try {
            session.draw(new Canvas(Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888)),
                    DemoSpriteAnimatorDrawPlan.module(
                            DemoSpriteModuleImage.of(1, 1, new int[]{Color.WHITE}), 0, 0, 0));
            fail("draw after close must fail");
        } catch (IllegalStateException expected) {
            assertEquals("sprite render session is closed", expected.getMessage());
        }

        try {
            session.cachedBitmapCount();
            fail("cache inspection after close must fail");
        } catch (IllegalStateException expected) {
            assertEquals("sprite render session is closed", expected.getMessage());
        }
    }
}
